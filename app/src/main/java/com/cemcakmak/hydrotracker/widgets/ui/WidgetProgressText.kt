package com.cemcakmak.hydrotracker.widgets.ui

import android.content.Context
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.utils.VolumeUnitConverter
import com.cemcakmak.hydrotracker.widgets.HydroWidgetState

/** Current intake and daily goal, or the completion label used by progress presentations. */
internal fun hydrationGoalSubtitle(context: Context, state: HydroWidgetState): String {
    if (state.isGoalAchieved) return context.getString(R.string.widget_goal_reached)
    val goalDisplayUnit = VolumeUnitConverter.selectDisplayUnit(
        state.dailyGoal,
        state.volumeUnit,
    )
    return context.getString(
        R.string.widget_of_goal_format,
        VolumeUnitConverter.formatValue(state.currentIntake, goalDisplayUnit),
        VolumeUnitConverter.format(context, state.dailyGoal, state.volumeUnit),
    )
}

/** Current intake over the daily goal, including at completion, using a slash separator. */
internal fun hydrationGoalRatio(context: Context, state: HydroWidgetState): String {
    val goalDisplayUnit = VolumeUnitConverter.selectDisplayUnit(
        state.dailyGoal,
        state.volumeUnit,
    )
    val intake = VolumeUnitConverter.formatValue(state.currentIntake, goalDisplayUnit)
    val goal = VolumeUnitConverter.format(context, state.dailyGoal, state.volumeUnit)
    return "$intake / $goal"
}

/** Accessibility description shared by progress widgets. */
internal fun hydrationProgressDescription(context: Context, state: HydroWidgetState): String {
    val percent = (state.progress * 100).toInt().coerceIn(0, 100)
    val description = context.getString(R.string.widget_progress_cd, "$percent%")
    return if (state.isGoalAchieved) {
        "$description. ${context.getString(R.string.widget_goal_reached)}"
    } else {
        description
    }
}
