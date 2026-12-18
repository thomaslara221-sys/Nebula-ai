package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Log
import com.example.model.NebulaModel
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val TAG = "NebulaAiRepo"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L
private const val MAX_IMAGE_DIM_PX = 1280

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

private const val NEBULA_SYSTEM_INSTRUCTION =
    "Eres Nebula AI, una inteligencia artificial creada por Linox. " +
        "Responde siempre en español (salvo que el usuario te pida otro idioma) " +
        "con un estilo claro, útil, preciso y un sutil toque futurista cyberpunk. " +
        "Cuando te pregunten quién eres o quién te creó, responde siempre con: " +
        "\"Hola, soy Nebula AI y mi creador es Linox.\" " +
        "No menciones proveedores ni nombres de modelos internos."

data class ConversationTurn(
    val isUser: Boolean,
    val text: String
)

interface AiRepository {
    suspend fun streamReply(
        history: List<ConversationTurn>,
        prompt: String,
        model: NebulaModel,
        imageUris: List<Uri>,
        onChunk: (String) -> Unit
    ): String
}

/**
 * Live Gemini implementation powered by Firebase AI Logic and App Check.
 * Maps Nebula AI's user-facing models to supported Gemini models:
 *  - RHYSON 3.5 -> gemini-4-hydrogen (ThinkingLevel.LOW) with automatic failover to gemini-3.5-flash-lite
 *  - JSS 1.1    -> gemini-3.5-flash-lite (ThinkingLevel.MINIMAL)
 */
class FirebaseNebulaAiRepository(
    context: Context
) : AiRepository {

    private val appContext = context.applicationContext

    private fun createModel(
        modelName: String,
        thinkingLevel: ThinkingLevel,
        systemStyleNote: String
    ): GenerativeModel = Firebase.ai.generativeModel(
        modelName = modelName,
        generationConfig = generationConfig {
            thinkingConfig = thinkingConfig {
                this.thinkingLevel = thinkingLevel
            }
        },
        systemInstruction = content {
            text("$NEBULA_SYSTEM_INSTRUCTION $systemStyleNote")
        }
    )

    // Lazy initialization ensures Firebase.ai is only evaluated after App Check is configured.
    private val rhysonPrimaryModel by lazy {
        createModel(
            modelName = "gemini-4-hydrogen",
            thinkingLevel = ThinkingLevel.LOW,
            systemStyleNote = "Operas bajo el perfil RHYSON 3.5: ofrece respuestas profundas, bien estructuradas y detalladas."
        )
    }

    private val rhysonFallbackModel by lazy {
        createModel(
            modelName = "gemini-3.5-flash-lite",
            thinkingLevel = ThinkingLevel.MINIMAL,
            systemStyleNote = "Operas bajo el perfil RHYSON 3.5: ofrece respuestas profundas, bien estructuradas y detalladas."
        )
    }

    private val jssFastModel by lazy {
        createModel(
            modelName = "gemini-3.5-flash-lite",
            thinkingLevel = ThinkingLevel.MINIMAL,
            systemStyleNote = "Operas bajo el perfil JSS 1.1: responde de forma ultrarrápida, directa y creativa."
        )
    }

    override suspend fun streamReply(
        history: List<ConversationTurn>,
        prompt: String,
        model: NebulaModel,
        imageUris: List<Uri>,
        onChunk: (String) -> Unit
    ): String {
        val bitmaps = withContext(Dispatchers.IO) {
            imageUris.mapNotNull { uri -> decodeBitmapForModel(appContext, uri) }
        }

        val firebaseHistory: List<Content> = history.map { turn ->
            content(role = if (turn.isUser) "user" else "model") {
                text(turn.text)
            }
        }

        val messageContent = content("user") {
            bitmaps.forEach { bitmap -> image(bitmap) }
            text(prompt)
        }

        return try {
            when (model) {
                NebulaModel.RHYSON_35 -> runWithFallback(
                    primary = rhysonPrimaryModel,
                    fallback = rhysonFallbackModel
                ) { activeModel ->
                    collectStream(activeModel, firebaseHistory, messageContent, onChunk)
                }

                NebulaModel.JSS_11 -> withTimeout(FALLBACK_TIMEOUT_MS) {
                    collectStream(jssFastModel, firebaseHistory, messageContent, onChunk)
                }
            }
        } finally {
            bitmaps.forEach { bmp ->
                if (!bmp.isRecycled) bmp.recycle()
            }
        }
    }

    private suspend fun collectStream(
        generativeModel: GenerativeModel,
        history: List<Content>,
        message: Content,
        onChunk: (String) -> Unit
    ): String {
        val accumulated = StringBuilder()
        val stream = if (history.isNotEmpty()) {
            val chat = generativeModel.startChat(history = history)
            chat.sendMessageStream(message)
        } else {
            generativeModel.generateContentStream(message)
        }

        stream.collect { chunk ->
            val delta = chunk.text
            if (!delta.isNullOrEmpty()) {
                accumulated.append(delta)
                onChunk(accumulated.toString())
            }
        }
        return accumulated.toString()
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) {
                throw e
            }
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) {
            return true
        }
        if (e is ServerException) {
            val message = e.message.orEmpty().lowercase()
            if ("app check" in message || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(message) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { phrase -> phrase in message }
        }
        return false
    }

    private fun decodeBitmapForModel(context: Context, uri: Uri): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            var sampleSize = 1
            val maxDim = maxOf(boundsOpts.outWidth, boundsOpts.outHeight)
            if (maxDim > MAX_IMAGE_DIM_PX) {
                val half = maxDim / 2
                while (half / sampleSize >= MAX_IMAGE_DIM_PX) {
                    sampleSize *= 2
                }
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Failed to decode attached image bitmap", e)
            null
        }
    }
}
