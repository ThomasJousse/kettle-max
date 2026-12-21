package com.kettlemax.app.domain.engine

import com.kettlemax.app.data.local.WorkoutSessionEntity
import com.kettlemax.app.domain.model.BodyZone
import com.kettlemax.app.domain.model.MuscleRecoveryState

object MuscleFreshnessEngine {

    private const val HOURS_24_MS = 24L * 3600L * 1000L
    private const val HOURS_48_MS = 48L * 3600L * 1000L

    /**
     * Computes recovery status for each non-FullBody anatomical zone based on workouts
     * logged within the last 48 hours.
     */
    fun computeZoneFreshness(
        sessions: List<WorkoutSessionEntity>,
        nowMillis: Long = System.currentTimeMillis()
    ): Map<BodyZone, MuscleRecoveryState> {
        val targetZones = listOf(
            BodyZone.UPPER_BODY,
            BodyZone.LOWER_BODY,
            BodyZone.BACK_POSTERIOR,
            BodyZone.CORE
        )

        val result = targetZones.associateWith { MuscleRecoveryState.FRESH }.toMutableMap()

        for (session in sessions) {
            val ageMs = nowMillis - session.timestampMillis
            if (ageMs < 0 || ageMs > HOURS_48_MS) continue

            val severity = if (ageMs <= HOURS_24_MS) {
                MuscleRecoveryState.FATIGUED
            } else {
                MuscleRecoveryState.RECOVERING
            }

            val hitZones = session.zonesCsv.split(",")
                .mapNotNull { runCatching { BodyZone.valueOf(it.trim()) }.getOrNull() }

            val affected = if (BodyZone.FULL_BODY in hitZones) {
                targetZones
            } else {
                hitZones.filter { it != BodyZone.FULL_BODY }
            }

            for (zone in affected) {
                val current = result[zone] ?: MuscleRecoveryState.FRESH
                if (severity.ordinal > current.ordinal) {
                    result[zone] = severity
                }
            }
        }
        return result
    }

    /**
     * Recommends the freshest body zones for today's workout.
     */
    fun recommendedFreshZones(freshness: Map<BodyZone, MuscleRecoveryState>): Set<BodyZone> {
        val fresh = freshness.filterValues { it == MuscleRecoveryState.FRESH }.keys
        if (fresh.size >= 4) return setOf(BodyZone.FULL_BODY)
        if (fresh.isNotEmpty()) return fresh
        val recovering = freshness.filterValues { it == MuscleRecoveryState.RECOVERING }.keys
        return if (recovering.isNotEmpty()) recovering else setOf(BodyZone.CORE)
    }
}
