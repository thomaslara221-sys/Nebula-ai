package com.example.model

import android.net.Uri
import androidx.compose.runtime.Immutable

enum class NebulaModel(
    val displayName: String,
    val tag: String,
    val description: String,
    val engineBadge: String
) {
    RHYSON_35(
        displayName = "RHYSON 3.5",
        tag = "PRO • VISIÓN",
        description = "Equilibrado para razonamiento, código y análisis de imágenes",
        engineBadge = "NÚCLEO RHYSON"
    ),
    JSS_11(
        displayName = "JSS 1.1",
        tag = "TURBO",
        description = "Ultrarrápido y creativo para respuestas ágiles",
        engineBadge = "NÚCLEO JSS"
    )
}

enum class QuotaSlotState(val badgeLabel: String) {
    SLOT_ONE("CLAVE #1"),
    SLOT_TWO("CLAVE #2"),
    EXHAUSTED("AGOTADO")
}

@Immutable
data class WeeklyQuotaSnapshot(
    val slot1Remaining: Int,
    val slot1Max: Int,
    val slot2Remaining: Int,
    val slot2Max: Int,
    val weekStartMillis: Long,
    val nextResetMillis: Long
) {
    val activeSlot: QuotaSlotState
        get() = when {
            slot1Remaining > 0 -> QuotaSlotState.SLOT_ONE
            slot2Remaining > 0 -> QuotaSlotState.SLOT_TWO
            else -> QuotaSlotState.EXHAUSTED
        }

    val isExhausted: Boolean
        get() = slot1Remaining <= 0 && slot2Remaining <= 0

    val totalRemaining: Int
        get() = (slot1Remaining + slot2Remaining).coerceAtLeast(0)

    val totalMax: Int
        get() = slot1Max + slot2Max
}

enum class ChatRole {
    USER,
    ASSISTANT,
    SYSTEM_SWITCH,
    SYSTEM_EXHAUSTED,
    SYSTEM_ERROR
}

@Immutable
data class ChatMessage(
    val id: String,
    val role: ChatRole,
    val text: String,
    val model: NebulaModel? = null,
    val attachedImages: List<Uri> = emptyList(),
    val slotUsed: QuotaSlotState? = null,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isSampleResponse: Boolean = false
)

@Immutable
data class NebulaUiState(
    val messages: List<ChatMessage> = emptyList(),
    val promptText: String = "",
    val selectedModel: NebulaModel = NebulaModel.RHYSON_35,
    val attachedImages: List<Uri> = emptyList(),
    val isGenerating: Boolean = false,
    val quota: WeeklyQuotaSnapshot,
    val showPlusSheet: Boolean = false,
    val showQuotaSheet: Boolean = false,
    val snackMessage: String? = null
)
