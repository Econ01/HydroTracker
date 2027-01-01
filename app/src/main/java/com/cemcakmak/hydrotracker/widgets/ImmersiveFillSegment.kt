package com.cemcakmak.hydrotracker.widgets

import com.cemcakmak.hydrotracker.data.database.entities.WaterIntakeEntry
import kotlinx.serialization.Serializable

/** One chronological beverage segment in the Immersive fill, measured in effective millilitres. */
@Serializable
data class ImmersiveFillSegment(
    val beverageName: String,
    val effectiveAmount: Double,
)

/**
 * Builds bottom-to-top segments from user-day entries. Only consecutive entries of the same
 * beverage are merged, preserving the order in which drinks were logged.
 */
internal fun buildImmersiveFillSegments(entries: List<WaterIntakeEntry>): List<ImmersiveFillSegment> {
    return entries
        .asSequence()
        .sortedBy { it.timestamp }
        .map { it.beverageType to it.getEffectiveHydrationAmount() }
        .filter { [_, amount] -> amount.isFinite() && amount > 0.0 }
        .fold(mutableListOf()) { segments, [beverageName, amount] ->
            val last = segments.lastOrNull()
            if (last?.beverageName == beverageName) {
                segments[segments.lastIndex] = last.copy(effectiveAmount = last.effectiveAmount + amount)
            } else {
                segments += ImmersiveFillSegment(beverageName, amount)
            }
            segments
        }
}
