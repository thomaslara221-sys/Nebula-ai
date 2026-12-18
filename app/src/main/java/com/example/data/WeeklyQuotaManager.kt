package com.example.data

import android.content.Context
import com.example.model.QuotaSlotState
import com.example.model.WeeklyQuotaSnapshot

sealed interface QuotaConsumptionResult {
    data class Allowed(
        val usedSlot: QuotaSlotState,
        val justExhaustedSlotOne: Boolean,
        val justExhaustedAll: Boolean,
        val snapshot: WeeklyQuotaSnapshot
    ) : QuotaConsumptionResult

    data class Exhausted(
        val snapshot: WeeklyQuotaSnapshot
    ) : QuotaConsumptionResult
}

/**
 * Manages Nebula AI's two weekly free quota slots with automatic failover.
 * No raw API keys are stored in the client; slots track weekly usage locally
 * and automatically reset every 7 days.
 */
class WeeklyQuotaManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    fun loadSnapshot(nowMillis: Long = System.currentTimeMillis()): WeeklyQuotaSnapshot {
        val storedWeekStart = prefs.getLong(KEY_WEEK_START, 0L)
        if (storedWeekStart == 0L || nowMillis - storedWeekStart >= WEEK_DURATION_MS) {
            return resetInternal(nowMillis)
        }
        val slot1 = prefs.getInt(KEY_SLOT_1_REMAINING, DEFAULT_SLOT_CAPACITY)
            .coerceIn(0, DEFAULT_SLOT_CAPACITY)
        val slot2 = prefs.getInt(KEY_SLOT_2_REMAINING, DEFAULT_SLOT_CAPACITY)
            .coerceIn(0, DEFAULT_SLOT_CAPACITY)

        return WeeklyQuotaSnapshot(
            slot1Remaining = slot1,
            slot1Max = DEFAULT_SLOT_CAPACITY,
            slot2Remaining = slot2,
            slot2Max = DEFAULT_SLOT_CAPACITY,
            weekStartMillis = storedWeekStart,
            nextResetMillis = storedWeekStart + WEEK_DURATION_MS
        )
    }

    fun consumeAttempt(nowMillis: Long = System.currentTimeMillis()): QuotaConsumptionResult {
        val current = loadSnapshot(nowMillis)
        if (current.isExhausted) {
            return QuotaConsumptionResult.Exhausted(current)
        }

        return if (current.slot1Remaining > 0) {
            val nextSlot1 = (current.slot1Remaining - 1).coerceAtLeast(0)
            prefs.edit().putInt(KEY_SLOT_1_REMAINING, nextSlot1).apply()
            val updated = current.copy(slot1Remaining = nextSlot1)
            QuotaConsumptionResult.Allowed(
                usedSlot = QuotaSlotState.SLOT_ONE,
                justExhaustedSlotOne = nextSlot1 == 0 && updated.slot2Remaining > 0,
                justExhaustedAll = updated.isExhausted,
                snapshot = updated
            )
        } else {
            val nextSlot2 = (current.slot2Remaining - 1).coerceAtLeast(0)
            prefs.edit().putInt(KEY_SLOT_2_REMAINING, nextSlot2).apply()
            val updated = current.copy(slot2Remaining = nextSlot2)
            QuotaConsumptionResult.Allowed(
                usedSlot = QuotaSlotState.SLOT_TWO,
                justExhaustedSlotOne = false,
                justExhaustedAll = updated.isExhausted,
                snapshot = updated
            )
        }
    }

    fun resetForDemo(nowMillis: Long = System.currentTimeMillis()): WeeklyQuotaSnapshot {
        return resetInternal(nowMillis)
    }

    private fun resetInternal(nowMillis: Long): WeeklyQuotaSnapshot {
        prefs.edit()
            .putLong(KEY_WEEK_START, nowMillis)
            .putInt(KEY_SLOT_1_REMAINING, DEFAULT_SLOT_CAPACITY)
            .putInt(KEY_SLOT_2_REMAINING, DEFAULT_SLOT_CAPACITY)
            .apply()
        return WeeklyQuotaSnapshot(
            slot1Remaining = DEFAULT_SLOT_CAPACITY,
            slot1Max = DEFAULT_SLOT_CAPACITY,
            slot2Remaining = DEFAULT_SLOT_CAPACITY,
            slot2Max = DEFAULT_SLOT_CAPACITY,
            weekStartMillis = nowMillis,
            nextResetMillis = nowMillis + WEEK_DURATION_MS
        )
    }

    companion object {
        private const val PREFS_NAME = "nebula_ai_weekly_quota"
        private const val KEY_WEEK_START = "week_start_millis"
        private const val KEY_SLOT_1_REMAINING = "slot_1_remaining"
        private const val KEY_SLOT_2_REMAINING = "slot_2_remaining"

        const val DEFAULT_SLOT_CAPACITY = 5
        const val WEEK_DURATION_MS = 7L * 24L * 60L * 60L * 1000L
        const val SLOT_1_MASKED_ID = "NEB-FREE-WK1-••••"
        const val SLOT_2_MASKED_ID = "NEB-FREE-WK2-••••"
    }
}
