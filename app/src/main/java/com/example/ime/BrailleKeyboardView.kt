package com.example.ime

import android.view.HapticFeedbackConstants
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.KeyboardHide
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.SpaceBar
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.braille.BrailleMask
import com.example.braille.BraillePreview
import com.example.braille.BrailleTables
import com.example.braille.InputMode
import com.example.data.BrailleSettings
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Amber900
import com.example.ui.theme.Emerald400
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.Rose400
import com.example.ui.theme.Sky400
import com.example.ui.theme.Sky900
import com.example.ui.theme.Slate200
import com.example.ui.theme.Slate400
import com.example.ui.theme.Slate50
import com.example.ui.theme.Slate700
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900
import com.example.ui.theme.Slate950

data class BrailleKeyboardUiState(
    val mode: InputMode = InputMode.KOREAN,
    val activeMask: Int = 0,
    val preview: BraillePreview = BraillePreview(0, "\u2800", "점 선택 대기", "", null, false),
    val composingText: String = "",
    val isNumberSubMode: Boolean = false,
    val isShiftActive: Boolean = false,
    val isCapsLock: Boolean = false,
    val enterLabel: String = "줄바꿈",
    val settings: BrailleSettings = BrailleSettings(),
)

@Composable
fun BrailleKeyboardView(
    state: BrailleKeyboardUiState,
    onToggleDot: (Int) -> Unit,
    onCommitDots: () -> Unit,
    onClearDots: () -> Unit,
    onBackspace: () -> Unit,
    onSpace: () -> Unit,
    onEnter: () -> Unit,
    onSelectMode: (InputMode) -> Unit,
    onToggleMirrorMode: () -> Unit,
    onToggleShift: () -> Unit,
    onDirectSymbol: (String) -> Unit,
    onSwitchIme: (() -> Unit)? = null,
    onHideKeyboard: (() -> Unit)? = null,
    applyNavigationBarInsets: Boolean = true,
    modifier: Modifier = Modifier,
) {
    val view = LocalView.current
    val mirror = state.settings.mirrorMode
    val leftDots = if (mirror) listOf(4, 5, 6) else listOf(1, 2, 3)
    val rightDots = if (mirror) listOf(1, 2, 3) else listOf(4, 5, 6)

    val performHaptic: () -> Unit = {
        if (state.settings.hapticEnabled) {
            view.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        }
    }

    Surface(
        color = Slate950,
        contentColor = Slate50,
        modifier = modifier
            .fillMaxWidth()
            .then(if (applyNavigationBarInsets) Modifier.navigationBarsPadding() else Modifier),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            // 1. Top Toolbar: Mode Switcher + Mirror Toggle + IME Switch/Hide
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    InputMode.entries.forEach { mode ->
                        val selected = state.mode == mode
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) Amber500 else Slate800,
                            contentColor = if (selected) Slate950 else Slate200,
                            modifier = Modifier
                                .height(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    performHaptic()
                                    onSelectMode(mode)
                                }
                                .testTag("ime_mode_${mode.name.lowercase()}"),
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp),
                            ) {
                                Text(
                                    text = mode.labelKo,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                    ),
                                )
                            }
                        }
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (mirror) Sky900 else Slate800,
                        contentColor = if (mirror) Sky400 else Slate200,
                        border = if (mirror) BorderStroke(1.dp, Sky400.copy(alpha = 0.7f)) else null,
                        modifier = Modifier
                            .height(36.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                performHaptic()
                                onToggleMirrorMode()
                            }
                            .testTag("ime_mirror_toggle"),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(horizontal = 10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SwapHoriz,
                                contentDescription = "좌우반전 모드 전환",
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = if (mirror) "반전 ON" else "좌우반전",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                ),
                            )
                        }
                    }

                    if (onSwitchIme != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Slate800,
                            contentColor = Slate200,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    performHaptic()
                                    onSwitchIme()
                                }
                                .testTag("ime_switch_keyboard"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.Language,
                                    contentDescription = "다른 키보드 선택",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }

                    if (onHideKeyboard != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Slate800,
                            contentColor = Slate200,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    performHaptic()
                                    onHideKeyboard()
                                }
                                .testTag("ime_hide_keyboard"),
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Filled.KeyboardHide,
                                    contentDescription = "키보드 내리기",
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                        }
                    }
                }
            }

            // 2. Symbol quick strip (shown in SYMBOLS mode for easy lookup & tap)
            if (state.mode == InputMode.SYMBOLS) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    BrailleTables.symbolReferenceItems.forEach { item ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Slate800,
                            contentColor = Slate50,
                            border = BorderStroke(1.dp, Slate700),
                            modifier = Modifier
                                .height(34.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    performHaptic()
                                    onDirectSymbol(item.label)
                                },
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.padding(horizontal = 9.dp),
                            ) {
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        color = Amber400,
                                        fontWeight = FontWeight.Bold,
                                    ),
                                )
                                Text(
                                    text = item.dotNumbers,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Slate400,
                                        fontSize = 10.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
            }

            // 3. Live Braille Cell Status & Preview Strip
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Slate900,
                border = BorderStroke(1.dp, Slate800),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        // Mini 6-dot glyph box
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(34.dp)
                                .background(Slate800, RoundedCornerShape(8.dp))
                                .border(
                                    width = 1.dp,
                                    color = if (state.activeMask != 0) Amber400 else Slate700,
                                    shape = RoundedCornerShape(8.dp),
                                ),
                        ) {
                            Text(
                                text = state.preview.brailleUnicode,
                                fontSize = 22.sp,
                                color = if (state.activeMask != 0) Amber400 else Slate400,
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Text(
                                    text = if (state.activeMask == 0) {
                                        if (mirror) "반전배열 (4·5·6 | 1·2·3)" else "기본배열 (1·2·3 | 4·5·6)"
                                    } else {
                                        "선택 점: ${state.preview.dotNumbers}"
                                    },
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (state.activeMask == 0) Slate400 else Amber400,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (state.isNumberSubMode) {
                                    StatusPill(text = "숫자", color = Sky400)
                                }
                                if (state.mode == InputMode.ENGLISH && (state.isShiftActive || state.isCapsLock)) {
                                    StatusPill(
                                        text = if (state.isCapsLock) "CAPS" else "대문자",
                                        color = Sky400,
                                    )
                                }
                            }

                            val hintText = when {
                                state.activeMask != 0 && state.settings.showLivePrediction -> {
                                    if (state.preview.isValid) {
                                        val composed = state.preview.composedPreview
                                        if (composed != null && composed != state.preview.outputLabel) {
                                            "입력 예정: ${state.preview.outputLabel} → \"$composed\""
                                        } else {
                                            "입력 예정: ${state.preview.outputLabel}"
                                        }
                                    } else {
                                        "미등록 점형 (점을 다시 눌러 해제하세요)"
                                    }
                                }
                                state.composingText.isNotEmpty() -> "조합 중: ${state.composingText}"
                                else -> "점을 탭해 모은 뒤 [입력]을 누르세요"
                            }
                            Text(
                                text = hintText,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 12.sp,
                                    fontWeight = if (state.activeMask != 0) FontWeight.SemiBold else FontWeight.Normal,
                                ),
                                color = when {
                                    state.activeMask != 0 && !state.preview.isValid -> Rose400
                                    state.activeMask != 0 -> Emerald400
                                    else -> Slate400
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (state.activeMask != 0) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = Slate800,
                            contentColor = Slate200,
                            modifier = Modifier
                                .height(32.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .clickable {
                                    performHaptic()
                                    onClearDots()
                                }
                                .testTag("ime_clear_dots"),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                modifier = Modifier.padding(horizontal = 8.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Clear,
                                    contentDescription = "선택된 점 모두 해제",
                                    modifier = Modifier.size(14.dp),
                                )
                                Text(
                                    text = "해제",
                                    style = MaterialTheme.typography.labelSmall,
                                )
                            }
                        }
                    }
                }
            }

            // 4. Main 3-Column Braille Input Pad (Left Dots | Center Controls + Commit | Right Dots)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(214.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                // Left Dot Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(214.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    leftDots.forEach { dotNumber ->
                        BrailleDotPad(
                            dotNumber = dotNumber,
                            isSelected = BrailleMask.hasDot(state.activeMask, dotNumber),
                            showDotNumber = state.settings.showDotNumbers,
                            onPressToggle = {
                                performHaptic()
                                onToggleDot(dotNumber)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }
                }

                // Center Action Column
                Column(
                    modifier = Modifier
                        .weight(1.15f)
                        .height(214.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    // Top Aux Row (swaps Backspace/Enter order in mirror mode)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.85f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (mirror) {
                            ActionKeyButton(
                                label = state.enterLabel,
                                icon = Icons.AutoMirrored.Filled.KeyboardReturn,
                                containerColor = Slate800,
                                contentColor = Sky400,
                                onClick = {
                                    performHaptic()
                                    onEnter()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("ime_enter_button"),
                            )
                            ActionKeyButton(
                                label = "지우기",
                                icon = Icons.AutoMirrored.Filled.Backspace,
                                containerColor = Slate800,
                                contentColor = Slate200,
                                onClick = {
                                    performHaptic()
                                    onBackspace()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("ime_backspace_button"),
                            )
                        } else {
                            ActionKeyButton(
                                label = "지우기",
                                icon = Icons.AutoMirrored.Filled.Backspace,
                                containerColor = Slate800,
                                contentColor = Slate200,
                                onClick = {
                                    performHaptic()
                                    onBackspace()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("ime_backspace_button"),
                            )
                            ActionKeyButton(
                                label = state.enterLabel,
                                icon = Icons.AutoMirrored.Filled.KeyboardReturn,
                                containerColor = Slate800,
                                contentColor = Sky400,
                                onClick = {
                                    performHaptic()
                                    onEnter()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(54.dp)
                                    .testTag("ime_enter_button"),
                            )
                        }
                    }

                    // Primary Commit ("입력") Button — required after tapping & lifting dots!
                    val canCommitValid = state.activeMask != 0 && state.preview.isValid
                    val commitBg by animateColorAsState(
                        targetValue = when {
                            canCommitValid -> Amber500
                            state.activeMask != 0 -> Slate700
                            else -> Slate800
                        },
                        label = "commitBg",
                    )
                    val commitFg = if (canCommitValid) Slate950 else Slate200

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = commitBg,
                        contentColor = commitFg,
                        border = BorderStroke(
                            width = if (canCommitValid) 2.dp else 1.dp,
                            color = when {
                                canCommitValid -> Amber400
                                state.activeMask != 0 -> Rose400.copy(alpha = 0.7f)
                                else -> Slate700
                            },
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1.3f)
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(enabled = state.activeMask != 0) {
                                performHaptic()
                                onCommitDots()
                            }
                            .testTag("ime_commit_button"),
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                            modifier = Modifier.padding(horizontal = 8.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = "점자 입력 확정",
                                    modifier = Modifier.size(20.dp),
                                )
                                Text(
                                    text = if (canCommitValid && state.settings.showLivePrediction) {
                                        "입력 [${state.preview.outputLabel}]"
                                    } else {
                                        "입력"
                                    },
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                            if (state.activeMask == 0) {
                                Text(
                                    text = "점 선택 후 누름",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Slate400,
                                )
                            } else if (!state.preview.isValid) {
                                Text(
                                    text = "점 다시 눌러 수정",
                                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                    color = Rose400,
                                )
                            }
                        }
                    }

                    // Bottom Aux Row: Space (+ Shift in English mode)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(0.85f),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        if (state.mode == InputMode.ENGLISH) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (state.isShiftActive || state.isCapsLock) Sky900 else Slate800,
                                contentColor = if (state.isShiftActive || state.isCapsLock) Sky400 else Slate200,
                                border = if (state.isShiftActive || state.isCapsLock) {
                                    BorderStroke(1.dp, Sky400)
                                } else null,
                                modifier = Modifier
                                    .weight(0.75f)
                                    .height(54.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable {
                                        performHaptic()
                                        onToggleShift()
                                    }
                                    .testTag("ime_shift_button"),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (state.isCapsLock) "CAPS" else "⇧",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.Bold,
                                        ),
                                    )
                                }
                            }
                        }

                        ActionKeyButton(
                            label = "띄어쓰기",
                            icon = Icons.Filled.SpaceBar,
                            containerColor = Slate800,
                            contentColor = Slate50,
                            onClick = {
                                performHaptic()
                                onSpace()
                            },
                            modifier = Modifier
                                .weight(1.4f)
                                .height(54.dp)
                                .testTag("ime_space_button"),
                        )
                    }
                }

                // Right Dot Column
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .height(214.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    rightDots.forEach { dotNumber ->
                        BrailleDotPad(
                            dotNumber = dotNumber,
                            isSelected = BrailleMask.hasDot(state.activeMask, dotNumber),
                            showDotNumber = state.settings.showDotNumbers,
                            onPressToggle = {
                                performHaptic()
                                onToggleDot(dotNumber)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BrailleDotPad(
    dotNumber: Int,
    isSelected: Boolean,
    showDotNumber: Boolean,
    onPressToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val stateLabel = if (isSelected) {
        stringResource(R.string.state_selected)
    } else {
        stringResource(R.string.state_unselected)
    }
    val cdText = stringResource(R.string.cd_dot_button, dotNumber, stateLabel)

    val padColor by animateColorAsState(
        targetValue = if (isSelected) Amber900.copy(alpha = 0.85f) else Slate800,
        label = "dotPadColor",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) Amber400 else Slate700,
        label = "dotBorderColor",
    )
    val dotScale by animateFloatAsState(
        targetValue = if (isSelected) 1.15f else 0.92f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dotScale",
    )

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(padColor)
            .border(
                width = if (isSelected) 2.dp else 1.dp,
                color = borderColor,
                shape = RoundedCornerShape(16.dp),
            )
            // Multi-touch friendly immediate toggle on pointer down; stays selected on lift!
            .pointerInput(dotNumber) {
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    onPressToggle()
                    waitForUpOrCancellation()
                }
            }
            .semantics { contentDescription = cdText }
            .testTag("braille_dot_$dotNumber"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Tactile Raised Dot Circle
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(26.dp)
                    .scale(dotScale)
                    .background(
                        brush = if (isSelected) {
                            Brush.radialGradient(listOf(Amber400, Amber500))
                        } else {
                            Brush.radialGradient(listOf(Slate700, Slate900))
                        },
                        shape = CircleShape,
                    )
                    .border(
                        width = 1.5.dp,
                        color = if (isSelected) Color.White.copy(alpha = 0.7f) else Slate700,
                        shape = CircleShape,
                    ),
            ) {}

            if (showDotNumber) {
                Text(
                    text = dotNumber.toString(),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                    ),
                    color = if (isSelected) Amber400 else Slate200,
                )
            }
        }
    }
}

@Composable
private fun ActionKeyButton(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = containerColor,
        contentColor = contentColor,
        border = BorderStroke(1.dp, Slate700),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 4.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun StatusPill(text: String, color: Color) {
    Box(
        modifier = Modifier
            .background(color.copy(alpha = 0.18f), RoundedCornerShape(6.dp))
            .border(1.dp, color.copy(alpha = 0.5f), RoundedCornerShape(6.dp))
            .padding(horizontal = 6.dp, vertical = 1.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
            color = color,
        )
    }
}
