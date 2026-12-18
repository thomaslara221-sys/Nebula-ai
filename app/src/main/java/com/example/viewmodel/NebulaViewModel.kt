package com.example.viewmodel

import android.app.Application
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.R
import com.example.data.AiRepository
import com.example.data.ConversationTurn
import com.example.data.FirebaseNebulaAiRepository
import com.example.data.QuotaConsumptionResult
import com.example.data.WeeklyQuotaManager
import com.example.model.ChatMessage
import com.example.model.ChatRole
import com.example.model.NebulaModel
import com.example.model.NebulaUiState
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val TAG = "NebulaViewModel"

class NebulaViewModel(
    application: Application
) : AndroidViewModel(application) {

    private val quotaManager = WeeklyQuotaManager(application)
    private val aiRepository: AiRepository = FirebaseNebulaAiRepository(application)

    private val _uiState = MutableStateFlow(
        NebulaUiState(
            messages = emptyList(),
            quota = quotaManager.loadSnapshot()
        )
    )
    val uiState: StateFlow<NebulaUiState> = _uiState.asStateFlow()

    init {
        if (_uiState.value.quota.isExhausted) {
            appendExhaustedMessageIfNeeded()
        }
    }

    fun onPromptChanged(value: String) {
        _uiState.update { it.copy(promptText = value) }
    }

    fun onTogglePlusSheet(visible: Boolean) {
        _uiState.update { it.copy(showPlusSheet = visible) }
    }

    fun onToggleQuotaSheet(visible: Boolean) {
        val refreshedQuota = quotaManager.loadSnapshot()
        _uiState.update { it.copy(showQuotaSheet = visible, quota = refreshedQuota) }
    }

    fun onSelectModel(model: NebulaModel) {
        _uiState.update {
            it.copy(
                selectedModel = model,
                showPlusSheet = false,
                snackMessage = "Modelo activo: ${model.displayName}"
            )
        }
    }

    fun onAddAttachedImages(uris: List<Uri>) {
        if (uris.isEmpty()) return
        _uiState.update { state ->
            val merged = (state.attachedImages + uris).distinct().take(MAX_ATTACHED_IMAGES)
            state.copy(
                attachedImages = merged,
                showPlusSheet = false,
                snackMessage = if (merged.size == 1) {
                    "1 imagen adjunta"
                } else {
                    "${merged.size} imágenes adjuntas"
                }
            )
        }
    }

    fun onRemoveAttachedImage(uri: Uri) {
        _uiState.update { state ->
            state.copy(attachedImages = state.attachedImages.filterNot { it == uri })
        }
    }

    fun onClearSnackMessage() {
        _uiState.update { it.copy(snackMessage = null) }
    }

    fun onUseSuggestion(prompt: String) {
        if (_uiState.value.quota.isExhausted) {
            appendExhaustedMessageIfNeeded()
            return
        }
        _uiState.update { it.copy(promptText = prompt) }
        onSendPrompt()
    }

    fun onStartNewConversation() {
        val currentQuota = quotaManager.loadSnapshot()
        _uiState.update {
            it.copy(
                messages = emptyList(),
                promptText = "",
                attachedImages = emptyList(),
                quota = currentQuota
            )
        }
        if (currentQuota.isExhausted) {
            appendExhaustedMessageIfNeeded()
        }
    }

    fun onResetWeeklyQuotaDemo() {
        val resetQuota = quotaManager.resetForDemo()
        _uiState.update { state ->
            state.copy(
                quota = resetQuota,
                messages = state.messages.filterNot { it.role == ChatRole.SYSTEM_EXHAUSTED },
                showQuotaSheet = false,
                snackMessage = "Cuota semanal restablecida (${resetQuota.totalRemaining} intentos)"
            )
        }
    }

    fun onSendPrompt() {
        val snapshotState = _uiState.value
        val prompt = snapshotState.promptText.trim()
        val images = snapshotState.attachedImages

        if (snapshotState.isGenerating) return
        if (prompt.isEmpty() && images.isEmpty()) return

        when (val consumption = quotaManager.consumeAttempt()) {
            is QuotaConsumptionResult.Exhausted -> {
                _uiState.update { it.copy(quota = consumption.snapshot) }
                appendExhaustedMessageIfNeeded()
            }

            is QuotaConsumptionResult.Allowed -> {
                val effectivePrompt = prompt.ifEmpty {
                    "Analiza las imágenes adjuntas."
                }
                val priorHistory = snapshotState.messages
                    .filter { it.role == ChatRole.USER || it.role == ChatRole.ASSISTANT }
                    .map { msg ->
                        ConversationTurn(
                            isUser = msg.role == ChatRole.USER,
                            text = msg.text
                        )
                    }

                val userMessage = ChatMessage(
                    id = UUID.randomUUID().toString(),
                    role = ChatRole.USER,
                    text = effectivePrompt,
                    model = snapshotState.selectedModel,
                    attachedImages = images,
                    slotUsed = consumption.usedSlot
                )
                val assistantId = UUID.randomUUID().toString()

                _uiState.update { state ->
                    state.copy(
                        messages = state.messages + userMessage,
                        promptText = "",
                        attachedImages = emptyList(),
                        isGenerating = true,
                        quota = consumption.snapshot
                    )
                }

                viewModelScope.launch {
                    try {
                        var hasInsertedAssistantBubble = false
                        val fullText = aiRepository.streamReply(
                            history = priorHistory,
                            prompt = effectivePrompt,
                            model = snapshotState.selectedModel,
                            imageUris = images,
                            onChunk = { accumulated ->
                                _uiState.update { state ->
                                    if (!hasInsertedAssistantBubble) {
                                        hasInsertedAssistantBubble = true
                                        val assistantMsg = ChatMessage(
                                            id = assistantId,
                                            role = ChatRole.ASSISTANT,
                                            text = accumulated,
                                            model = snapshotState.selectedModel,
                                            slotUsed = consumption.usedSlot,
                                            isSampleResponse = false
                                        )
                                        state.copy(messages = state.messages + assistantMsg)
                                    } else {
                                        state.copy(
                                            messages = state.messages.map { msg ->
                                                if (msg.id == assistantId) {
                                                    msg.copy(text = accumulated)
                                                } else {
                                                    msg
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        )

                        if (fullText.isBlank()) {
                            appendErrorMessage("El modelo devolvió una respuesta vacía. Intenta de nuevo.")
                            return@launch
                        }

                        val extras = mutableListOf<ChatMessage>()
                        if (consumption.justExhaustedSlotOne) {
                            extras += ChatMessage(
                                id = UUID.randomUUID().toString(),
                                role = ChatRole.SYSTEM_SWITCH,
                                text = getApplication<Application>().getString(
                                    R.string.failover_switch_message
                                )
                            )
                        }
                        if (consumption.justExhaustedAll) {
                            extras += ChatMessage(
                                id = UUID.randomUUID().toString(),
                                role = ChatRole.SYSTEM_EXHAUSTED,
                                text = getApplication<Application>().getString(
                                    R.string.free_plan_exhausted_message
                                )
                            )
                        }

                        _uiState.update { state ->
                            val updatedMessages = if (!hasInsertedAssistantBubble) {
                                state.messages + ChatMessage(
                                    id = assistantId,
                                    role = ChatRole.ASSISTANT,
                                    text = fullText,
                                    model = snapshotState.selectedModel,
                                    slotUsed = consumption.usedSlot,
                                    isSampleResponse = false
                                ) + extras
                            } else {
                                state.messages + extras
                            }
                            state.copy(
                                messages = updatedMessages,
                                isGenerating = false
                            )
                        }
                    } catch (e: TimeoutCancellationException) {
                        Log.e(TAG, "Gemini streaming timed out", e)
                        appendErrorMessage(
                            "La respuesta tardó demasiado y superó el tiempo límite. Intenta de nuevo."
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        Log.e(TAG, "Firebase AI Logic generation failed", e)
                        appendErrorMessage(
                            e.localizedMessage
                                ?: "Error al comunicarse con Nebula AI."
                        )
                    }
                }
            }
        }
    }

    private fun appendErrorMessage(message: String) {
        val errorMsg = ChatMessage(
            id = UUID.randomUUID().toString(),
            role = ChatRole.SYSTEM_ERROR,
            text = message
        )
        _uiState.update { state ->
            state.copy(
                messages = state.messages + errorMsg,
                isGenerating = false
            )
        }
    }

    private fun appendExhaustedMessageIfNeeded() {
        val current = _uiState.value
        val alreadyShown = current.messages.any { it.role == ChatRole.SYSTEM_EXHAUSTED }
        if (!alreadyShown) {
            val exhaustedMsg = ChatMessage(
                id = UUID.randomUUID().toString(),
                role = ChatRole.SYSTEM_EXHAUSTED,
                text = getApplication<Application>().getString(
                    R.string.free_plan_exhausted_message
                )
            )
            _uiState.update { state ->
                state.copy(messages = state.messages + exhaustedMsg)
            }
        }
    }

    companion object {
        const val MAX_ATTACHED_IMAGES = 4
    }
}
