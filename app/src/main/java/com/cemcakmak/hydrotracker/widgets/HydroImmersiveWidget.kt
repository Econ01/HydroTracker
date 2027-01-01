package com.cemcakmak.hydrotracker.widgets

import android.content.Context
import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.datastore.preferences.core.Preferences
import androidx.glance.GlanceId
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.PreviewSizeMode
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.currentState
import androidx.glance.preview.ExperimentalGlancePreviewApi
import androidx.glance.preview.Preview
import com.cemcakmak.hydrotracker.widgets.ui.ImmersiveWidgetContent

/** Receiver for the whole-container hydration progress widget. */
class HydroImmersiveWidget : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = HydroImmersiveGlanceWidget()
}

/** Adaptive Immersive widget, defaulting to a 2x1 placement. */
class HydroImmersiveGlanceWidget : GlanceAppWidget() {

    companion object {
        private const val TAG = "HydroImmersiveWidget"
        private val SIZES = setOf(
            DpSize(110.dp, 40.dp),
            DpSize(180.dp, 80.dp),
            DpSize(250.dp, 110.dp),
        )
    }

    override val sizeMode: SizeMode = SizeMode.Exact
    override val previewSizeMode: PreviewSizeMode = SizeMode.Responsive(SIZES)

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val initialState = initialiseHydroWidgetState(context, id)
        provideContent {
            val preferences = currentState<Preferences>()
            val state = if (initialState != null && !preferences.hasHydroWidgetState()) {
                initialState
            } else {
                preferences.toHydroWidgetState()
            }
            HydroWidgetTheme(forceHydroColors = !state.useDynamicColors) {
                ImmersiveWidgetContent(state)
            }
        }
    }

    override suspend fun providePreview(context: Context, widgetCategory: Int) {
        val state = HydroWidgetStateLoader.load(context)
        provideContent {
            HydroWidgetTheme(forceHydroColors = !state.useDynamicColors) {
                ImmersiveWidgetContent(state)
            }
        }
    }

    override fun onCompositionError(
        context: Context,
        glanceId: GlanceId,
        appWidgetId: Int,
        throwable: Throwable,
    ) {
        Log.e(TAG, "❌ Immersive widget composition failed", throwable)
        super.onCompositionError(context, glanceId, appWidgetId, throwable)
    }
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 180, heightDp = 80)
@Composable
private fun ImmersiveWidgetPreview() {
    HydroWidgetTheme {
        ImmersiveWidgetContent(hydrationPreviewState())
    }
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 180, heightDp = 80)
@Composable
private fun ImmersiveWidgetGoalPreview() {
    HydroWidgetTheme {
        ImmersiveWidgetContent(hydrationPreviewState(currentIntake = 3000.0))
    }
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 180, heightDp = 80)
@Composable
private fun ImmersiveWidgetTransparentPreview() {
    HydroWidgetTheme {
        ImmersiveWidgetContent(hydrationPreviewState().copy(useTransparentBackground = true))
    }
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 40, heightDp = 40)
@Composable
private fun ImmersiveWidgetSmallPreview() {
    HydroWidgetTheme {
        ImmersiveWidgetContent(hydrationPreviewState())
    }
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 330, heightDp = 180)
@Composable
private fun ImmersiveWidgetRoomyPreview() {
    HydroWidgetTheme {
        ImmersiveWidgetContent(hydrationPreviewState())
    }
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 180, heightDp = 80)
@Composable
private fun ImmersiveWidgetSystemShapePreview() {
    HydroWidgetTheme {
        ImmersiveWidgetContent(hydrationPreviewState().copy(useSquircleContainer = false))
    }
}

@Suppress("unused")
@OptIn(ExperimentalGlancePreviewApi::class)
@Preview(widthDp = 250, heightDp = 130)
@Composable
private fun ImmersiveWidgetSegmentsPreview() {
    HydroWidgetTheme {
        ImmersiveWidgetContent(
            hydrationPreviewState().copy(
                showBeverageSegments = true,
                showSuccessAtGoal = false,
                immersiveSegments = listOf(
                    ImmersiveFillSegment("WATER", 500.0),
                    ImmersiveFillSegment("TEA", 150.0),
                ),
            )
        )
    }
}

