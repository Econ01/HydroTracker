/*
 *
 *  * HydroTracker - A modern and private water intake tracking application
 *  * Copyright (c) 2026 Ali Cem Çakmak
 *  *
 *  * This program is free software: you can redistribute it and/or modify
 *  * it under the terms of the GNU General Public License as published by
 *  * the Free Software Foundation, either version 3 of the License, or
 *  * (at your option) any later version.
 *  *
 *  * This program is distributed in the hope that it will be useful,
 *  * but WITHOUT ANY WARRANTY; without even the implied warranty of
 *  * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *  * GNU General Public License for more details.
 *  *
 *  * You should have received a copy of the GNU General Public License
 *  * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package com.cemcakmak.hydrotracker.presentation.common.sheets

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroup
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextFieldLabelPosition
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.cemcakmak.hydrotracker.R
import com.cemcakmak.hydrotracker.data.models.ContainerPreset
import com.cemcakmak.hydrotracker.data.models.VolumeUnit
import com.cemcakmak.hydrotracker.presentation.common.shapes.PillShape
import com.cemcakmak.hydrotracker.presentation.common.shapes.SquircleShape
import com.cemcakmak.hydrotracker.ui.theme.HydroTrackerTheme
import com.cemcakmak.hydrotracker.utils.ContainerIcon
import com.cemcakmak.hydrotracker.utils.ContainerIconMapper
import com.cemcakmak.hydrotracker.utils.VolumeUnitConverter
import com.cemcakmak.hydrotracker.utils.parseLocaleNumber

@Composable
private fun EditContainerPresetSheetContent(
    preset: ContainerPreset,
    volumeUnit: VolumeUnit,
    onSave: (name: String, volume: Double, iconType: String, iconName: String) -> Unit,
    onDelete: () -> Unit
) {

    val minVolumeMl = 1.0
    val maxVolumeMl = 5000.0
    val minVolumeDisplay = VolumeUnitConverter.formatValue(minVolumeMl, volumeUnit)
    val maxVolumeDisplay = VolumeUnitConverter.formatValue(maxVolumeMl, volumeUnit)
    val unitShortLabel = stringResource(volumeUnit.shortLabelResId)

    val nameState = rememberTextFieldState(preset.name)
    val volumeState = rememberTextFieldState(VolumeUnitConverter.formatValue(preset.volume, volumeUnit))
    val name = nameState.text.toString()
    val volumeText = volumeState.text.toString()
    var showDeleteConfirmation by remember { mutableStateOf(false) }
    var nameError by remember { mutableStateOf(false) }
    var volumeError by remember { mutableStateOf(false) }

    LaunchedEffect(nameState) {
        snapshotFlow { nameState.text.toString() }.collect { nameError = false }
    }
    LaunchedEffect(volumeState) {
        snapshotFlow { volumeState.text.toString() }.collect { volumeError = false }
    }

    // Icon selection state. Initialize with the preset's stored icon if available,
    // otherwise fall back to the volume-based auto icon.
    var selectedIcon by remember {
        mutableStateOf(
            ContainerIconMapper.getIconByName(preset.iconType, preset.iconName)
                ?: ContainerIconMapper.getIconForVolume(preset.volume)
        )
    }
    var isIconManuallySelected by remember { mutableStateOf(false) }

    // Update the icon automatically when the volume changes, unless the user has
    // manually chosen one.
    LaunchedEffect(volumeText, volumeUnit) {
        if (!isIconManuallySelected) {
            val volumeInUserUnit = parseLocaleNumber(volumeText) ?: 0.0
            val volumeInMl = VolumeUnitConverter.toMillilitres(volumeInUserUnit, volumeUnit)
            selectedIcon = ContainerIconMapper.getIconForVolume(
                if (volumeInMl > 0) volumeInMl else preset.volume
            )
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.container_edit_title),
                style = MaterialTheme.typography.titleLargeEmphasized
            )

            // Icon preview
            Surface(
                shape = MaterialShapes.Cookie12Sided.toShape(),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(66.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ContainerIconImage(
                        icon = selectedIcon,
                        contentDescription = stringResource(R.string.container_icon_preview_description),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Name field
        TextField(
            state = nameState,
            labelPosition = TextFieldLabelPosition.Inside(),
            label = { Text(stringResource(R.string.container_name_label)) },
            contentPadding = PaddingValues(
                vertical = 10.dp,
                horizontal = 24.dp
            ),
            placeholder = { Text(stringResource(R.string.container_name_placeholder)) },
            isError = nameError,
            supportingText = if (nameError) {
                { Text(stringResource(R.string.error_name_required)) }
            } else null,
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = PillShape,
            colors = TextFieldDefaults.tonalColors(),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
        )

        // Volume field
        TextField(
            state = volumeState,
            labelPosition = TextFieldLabelPosition.Inside(),
            label = { Text(stringResource(R.string.container_volume_label, unitShortLabel)) },
            contentPadding = PaddingValues(
                vertical = 10.dp,
                horizontal = 24.dp
            ),
            placeholder = { Text(stringResource(R.string.container_volume_placeholder)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (volumeUnit == VolumeUnit.MILLILITRES) KeyboardType.Number else KeyboardType.Decimal
            ),
            isError = volumeError,
            supportingText = if (volumeError) {
                { Text(stringResource(R.string.container_volume_error, minVolumeDisplay, maxVolumeDisplay)) }
            } else {
                null
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = PillShape,
            colors = TextFieldDefaults.tonalColors(),
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 60.dp)
        )

        // Icon picker toggle group
        IconPickerToggleGroup(
            selectedIcon = selectedIcon,
            onIconSelected = { icon ->
                selectedIcon = icon
                isIconManuallySelected = true
            }
        )

        // Action buttons - Standard button group with press animations
        val haptics = LocalHapticFeedback.current
        val deleteInteractionSource = remember { MutableInteractionSource() }
        val saveInteractionSource = remember { MutableInteractionSource() }

        LaunchedEffect(deleteInteractionSource) {
            deleteInteractionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    is PressInteraction.Release -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    else -> {  }
                }
            }
        }

        LaunchedEffect(saveInteractionSource) {
            saveInteractionSource.interactions.collect { interaction ->
                when (interaction) {
                    is PressInteraction.Press -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    is PressInteraction.Release -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                    else -> {  }
                }
            }
        }

        ButtonGroup(
            modifier = Modifier.fillMaxWidth(),
            overflowIndicator = {}
        ) {
            val scope = this
            customItem(
                buttonGroupContent = {
                    FilledTonalButton(
                        onClick = {
                            showDeleteConfirmation = true
                        },
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer,
                            contentColor = MaterialTheme.colorScheme.onErrorContainer
                        ),
                        shapes = ButtonDefaults.shapes(),
                        interactionSource = deleteInteractionSource,
                        modifier = with(scope) {
                            Modifier
                                .weight(1f)
                                .height(56.dp)
                                .animateWidth(interactionSource = deleteInteractionSource)
                        }
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.delete_fill),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_delete),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                },
                menuContent = {}
            )

            customItem(
                buttonGroupContent = {
                    Button(
                        onClick = {
                            val trimmedName = name.trim()
                            val volumeInUserUnit = parseLocaleNumber(volumeText)

                            nameError = trimmedName.isEmpty()
                            val volumeInMl = volumeInUserUnit?.let {
                                VolumeUnitConverter.toMillilitres(it, volumeUnit)
                            }
                            volumeError = volumeInMl == null || volumeInMl <= 0 || volumeInMl > maxVolumeMl

                            if (!nameError && !volumeError && volumeInMl != null) {
                                onSave(trimmedName, volumeInMl, selectedIcon.type.name, selectedIcon.name)
                            }
                        },
                        shapes = ButtonDefaults.shapes(),
                        interactionSource = saveInteractionSource,
                        modifier = with(scope) {
                            Modifier
                                .weight(1f)
                                .height(56.dp)
                                .animateWidth(interactionSource = saveInteractionSource)
                        }
                    ) {
                        Icon(
                            imageVector = ImageVector.vectorResource(R.drawable.save_fill),
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_save),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                },
                menuContent = {}
            )
        }
    }

    // Delete confirmation dialogue
    if (showDeleteConfirmation) {
        AlertDialog(
            modifier = Modifier.fillMaxWidth(0.9f),
            onDismissRequest = { showDeleteConfirmation = false },
            icon = {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = { Text(stringResource(R.string.container_delete_title)) },
            text = {
                Text(stringResource(R.string.delete_confirm_message, preset.name))
            },
            confirmButton = {
                val haptics = LocalHapticFeedback.current
                val cancelInteractionSource = remember { MutableInteractionSource() }
                val confirmDeleteInteractionSource = remember { MutableInteractionSource() }

                LaunchedEffect(cancelInteractionSource) {
                    cancelInteractionSource.interactions.collect { interaction ->
                        when (interaction) {
                            is PressInteraction.Press -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            is PressInteraction.Release -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            else -> {  }
                        }
                    }
                }

                LaunchedEffect(confirmDeleteInteractionSource) {
                    confirmDeleteInteractionSource.interactions.collect { interaction ->
                        when (interaction) {
                            is PressInteraction.Press -> haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                            is PressInteraction.Release -> haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                            else -> {  }
                        }
                    }
                }

                ButtonGroup(
                    modifier = Modifier.fillMaxWidth(),
                    overflowIndicator = {}
                ) {
                    val scope = this
                    customItem(
                        buttonGroupContent = {
                            FilledTonalButton(
                                onClick = {
                                    showDeleteConfirmation = false
                                },
                                shapes = ButtonDefaults.shapes(),
                                interactionSource = cancelInteractionSource,
                                modifier = with(scope) {
                                    Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .animateWidth(interactionSource = cancelInteractionSource)
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.action_cancel),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        },
                        menuContent = {}
                    )

                    customItem(
                        buttonGroupContent = {
                            Button(
                                onClick = {
                                    showDeleteConfirmation = false
                                    onDelete()
                                },
                                colors = ButtonDefaults.filledTonalButtonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                shapes = ButtonDefaults.shapes(),
                                interactionSource = confirmDeleteInteractionSource,
                                modifier = with(scope) {
                                    Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                        .animateWidth(interactionSource = confirmDeleteInteractionSource)
                                }
                            ) {
                                Text(
                                    text = stringResource(R.string.action_delete),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        },
                        menuContent = {}
                    )
                }
            }
        )
    }
}

/**
 * Renders a [ContainerIcon] using its checked (filled) drawable resource.
 */
@Composable
private fun ContainerIconImage(
    icon: ContainerIcon,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = MaterialTheme.colorScheme.onPrimaryContainer
) {
    Icon(
        painter = painterResource(icon.checkedRes),
        contentDescription = contentDescription,
        tint = tint,
        modifier = modifier
    )
}

/**
 * Horizontally scrollable single-select connected toggle-button group for picking
 * a container icon. Shows the outlined icon when unchecked and the filled icon
 * when checked.
 */
@Composable
private fun IconPickerToggleGroup(
    selectedIcon: ContainerIcon,
    onIconSelected: (ContainerIcon) -> Unit,
    modifier: Modifier = Modifier
) {
    val icons = remember { ContainerIconMapper.getAllIcons() }
    val haptics = LocalHapticFeedback.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween)
    ) {
        icons.forEach { icon ->
            val isSelected = icon.name == selectedIcon.name && icon.type == selectedIcon.type

            ToggleButton(
                checked = isSelected,
                onCheckedChange = {
                    haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
                    onIconSelected(icon)
                },
                modifier = Modifier
                    .size(width = 64.dp, height = 56.dp)
                    .semantics { role = Role.RadioButton }
            ) {
                Icon(
                    painter = painterResource(
                        if (isSelected) icon.checkedRes else icon.uncheckedRes
                    ),
                    contentDescription = icon.name,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

/**
 * Bottom sheet for editing an existing container preset
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditContainerPresetBottomSheet(
    preset: ContainerPreset,
    volumeUnit: VolumeUnit,
    onDismiss: () -> Unit,
    onSave: (name: String, volume: Double, iconType: String, iconName: String) -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded
        )
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SquircleShape()
    ) {
        EditContainerPresetSheetContent(
            preset = preset,
            volumeUnit = volumeUnit,
            onSave = onSave,
            onDelete = onDelete
        )
    }
}

@Composable
private fun AddContainerPresetSheetContent(
    volumeUnit: VolumeUnit,
    onAdd: (name: String, volume: Double, iconType: String, iconName: String) -> Unit
) {

    val minVolumeMl = 1.0
    val maxVolumeMl = 5000.0
    val minVolumeDisplay = VolumeUnitConverter.formatValue(minVolumeMl, volumeUnit)
    val maxVolumeDisplay = VolumeUnitConverter.formatValue(maxVolumeMl, volumeUnit)
    val unitShortLabel = stringResource(volumeUnit.shortLabelResId)

    val nameState = rememberTextFieldState()
    val volumeState = rememberTextFieldState()
    val name = nameState.text.toString()
    val volumeText = volumeState.text.toString()
    var nameError by remember { mutableStateOf(false) }
    var volumeError by remember { mutableStateOf(false) }

    LaunchedEffect(nameState) {
        snapshotFlow { nameState.text.toString() }.collect { nameError = false }
    }
    LaunchedEffect(volumeState) {
        snapshotFlow { volumeState.text.toString() }.collect { volumeError = false }
    }

    // Icon selection state. Default to a medium glass icon until a volume is entered.
    var selectedIcon by remember {
        mutableStateOf(ContainerIconMapper.getIconForVolume(250.0))
    }
    var isIconManuallySelected by remember { mutableStateOf(false) }

    // Update the icon automatically when the volume changes, unless the user has
    // manually chosen one.
    LaunchedEffect(volumeText, volumeUnit) {
        if (!isIconManuallySelected) {
            val volumeInUserUnit = parseLocaleNumber(volumeText) ?: 250.0
            val volumeInMl = VolumeUnitConverter.toMillilitres(volumeInUserUnit, volumeUnit)
            selectedIcon = ContainerIconMapper.getIconForVolume(volumeInMl)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(24.dp)
            .padding(bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.container_add_title),
                style = MaterialTheme.typography.titleLargeEmphasized
            )

            // Icon preview
            Surface(
                shape = MaterialShapes.Cookie12Sided.toShape(),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(56.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ContainerIconImage(
                        icon = selectedIcon,
                        contentDescription = stringResource(R.string.container_icon_preview_description),
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        // Name field
        TextField(
            state = nameState,
            labelPosition = TextFieldLabelPosition.Inside(),
            label = { Text(stringResource(R.string.container_name_label)) },
            contentPadding = PaddingValues(
                vertical = 10.dp,
                horizontal = 24.dp
            ),
            placeholder = { Text(stringResource(R.string.container_name_placeholder)) },
            isError = nameError,
            supportingText = if (nameError) {
                { Text(stringResource(R.string.error_name_required)) }
            } else null,
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = PillShape,
            colors = TextFieldDefaults.tonalColors(),
            modifier = Modifier.fillMaxWidth()
        )

        // Volume field
        TextField(
            state = volumeState,
            labelPosition = TextFieldLabelPosition.Inside(),
            label = { Text(stringResource(R.string.container_volume_label, unitShortLabel)) },
            contentPadding = PaddingValues(
                vertical = 10.dp,
                horizontal = 24.dp
            ),
            placeholder = { Text(stringResource(R.string.container_volume_placeholder)) },
            keyboardOptions = KeyboardOptions(
                keyboardType = if (volumeUnit == VolumeUnit.MILLILITRES) KeyboardType.Number else KeyboardType.Decimal
            ),
            isError = volumeError,
            supportingText = if (volumeError) {
                { Text(stringResource(R.string.container_volume_error, minVolumeDisplay, maxVolumeDisplay)) }
            } else {
                { Text(stringResource(R.string.container_icon_picker_hint)) }
            },
            lineLimits = TextFieldLineLimits.SingleLine,
            shape = PillShape,
            colors = TextFieldDefaults.tonalColors(),
            modifier = Modifier.fillMaxWidth()
        )

        // Icon picker toggle group
        IconPickerToggleGroup(
            selectedIcon = selectedIcon,
            onIconSelected = { icon ->
                selectedIcon = icon
                isIconManuallySelected = true
            }
        )

        val haptics = LocalHapticFeedback.current
        val addInteractionSource = remember { MutableInteractionSource() }

        Button(
            onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                val trimmedName = name.trim()
                val volumeInUserUnit = parseLocaleNumber(volumeText)

                nameError = trimmedName.isEmpty()
                val volumeInMl = volumeInUserUnit?.let {
                    VolumeUnitConverter.toMillilitres(it, volumeUnit)
                }
                volumeError = volumeInMl == null || volumeInMl <= 0 || volumeInMl > maxVolumeMl

                if (!nameError && !volumeError && volumeInMl != null) {
                    onAdd(trimmedName, volumeInMl, selectedIcon.type.name, selectedIcon.name)
                }
            },
            colors = ButtonDefaults.filledTonalButtonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary
            ),
            shapes = ButtonDefaults.shapes(),
            interactionSource = addInteractionSource,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            Text(stringResource(R.string.container_add_title))
        }
    }
}

/**
 * Bottom sheet for adding a new container preset
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddContainerPresetBottomSheet(
    volumeUnit: VolumeUnit,
    onDismiss: () -> Unit,
    onAdd: (name: String, volume: Double, iconType: String, iconName: String) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(
            SheetValue.Hidden,
            SheetValue.Expanded
        )
    )
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SquircleShape()
    ) {
        AddContainerPresetSheetContent(volumeUnit = volumeUnit, onAdd = onAdd)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun EditContainerPresetBottomSheetPreview() {
    HydroTrackerTheme {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BottomSheetDefaults.DragHandle()
                EditContainerPresetSheetContent(
                    preset = ContainerPreset.getDefaultPresets().first(),
                    volumeUnit = VolumeUnit.MILLILITRES,
                    onSave = { _, _, _, _ -> },
                    onDelete = {}
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun AddContainerPresetBottomSheetPreview() {
    HydroTrackerTheme {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                BottomSheetDefaults.DragHandle()
                AddContainerPresetSheetContent(
                    volumeUnit = VolumeUnit.MILLILITRES,
                    onAdd = { _, _, _, _ -> }
                )
            }
        }
    }
}
