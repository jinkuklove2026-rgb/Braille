package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.braille.BrailleMask
import com.example.braille.BrailleReferenceItem
import com.example.braille.BrailleTables
import com.example.braille.InputMode
import com.example.data.BrailleSettings
import com.example.ime.BrailleKeyboardUiState
import com.example.ime.BrailleKeyboardView
import com.example.ui.theme.Amber400
import com.example.ui.theme.Amber500
import com.example.ui.theme.Emerald400
import com.example.ui.theme.JetBrainsMono
import com.example.ui.theme.Sky400
import com.example.ui.theme.Slate800
import com.example.ui.theme.Slate900

@Composable
fun SetupAndTestScreen(
    imeStatus: ImeStatus,
    settings: BrailleSettings,
    sandboxText: String,
    sandboxKeyboardState: BrailleKeyboardUiState,
    onOpenImeSettings: () -> Unit,
    onShowImePicker: () -> Unit,
    onSandboxTextChange: (String) -> Unit,
    onClearSandbox: () -> Unit,
    onToggleMirrorMode: () -> Unit,
    onSandboxToggleDot: (Int) -> Unit,
    onSandboxCommitDots: () -> Unit,
    onSandboxClearDots: () -> Unit,
    onSandboxBackspace: () -> Unit,
    onSandboxSpace: () -> Unit,
    onSandboxEnter: () -> Unit,
    onSandboxSelectMode: (InputMode) -> Unit,
    onSandboxToggleShift: () -> Unit,
    onSandboxDirectSymbol: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showEmbeddedPreview by rememberSaveable { mutableStateOf(true) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.widthIn(max = 680.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            // 1. System Keyboard Activation Card
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                ),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(42.dp)
                                .background(
                                    Brush.linearGradient(listOf(Amber500, Amber400)),
                                    RoundedCornerShape(12.dp),
                                ),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Keyboard,
                                contentDescription = null,
                                tint = Slate900,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "안드로이드 시스템 키보드 등록",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = "모든 앱에서 점자 모아 키보드를 사용할 수 있습니다.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StatusStepBadge(
                            title = "1. 키보드 활성화",
                            isDone = imeStatus.isEnabled,
                            modifier = Modifier.weight(1f),
                        )
                        StatusStepBadge(
                            title = "2. 기본 키보드 선택",
                            isDone = imeStatus.isSelected,
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Button(
                            onClick = onOpenImeSettings,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (!imeStatus.isEnabled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceVariant
                                },
                                contentColor = if (!imeStatus.isEnabled) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_open_ime_settings"),
                        ) {
                            Text(
                                text = if (imeStatus.isEnabled) "키보드 설정" else "1단계: 활성화",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }

                        Button(
                            onClick = onShowImePicker,
                            enabled = imeStatus.isEnabled,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("btn_select_ime"),
                        ) {
                            Text(
                                text = if (imeStatus.isSelected) "선택 완료 ✓" else "2단계: 키보드 선택",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            // 2. How to Type Banner
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "모아치기 입력 방식",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "• 점을 탭해 모은 뒤 손을 떼도 선택 상태가 유지됩니다.\n• 잘못 누른 점은 다시 한 번 누르면 즉시 해제됩니다.\n• 조합이 끝나면 가운데 [입력] 버튼을 눌러 글자를 확정하세요.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            // 3. Test Field & Interactive Keyboard Preview
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "입력 테스트 공간",
                                style = MaterialTheme.typography.titleMedium,
                            )
                            Text(
                                text = if (imeStatus.isSelected) {
                                    "입력창을 탭하면 시스템 점자 키보드가 열립니다."
                                } else {
                                    "아래 체험 키보드로 바로 입력하거나 시스템 키보드를 켜세요."
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }

                        IconButton(
                            onClick = onClearSandbox,
                            modifier = Modifier.testTag("btn_clear_sandbox"),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteOutline,
                                contentDescription = "테스트 입력창 비우기",
                            )
                        }
                    }

                    OutlinedTextField(
                        value = sandboxText,
                        onValueChange = onSandboxTextChange,
                        placeholder = { Text("여기에 점자로 한글, 영문, 기호를 입력해 보세요...") },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("sandbox_text_field"),
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Text(
                                text = "앱 내 체험 키보드 표시",
                                style = MaterialTheme.typography.labelLarge,
                            )
                            if (settings.mirrorMode) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = Sky400.copy(alpha = 0.16f),
                                ) {
                                    Text(
                                        text = "좌우반전 ON",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Sky400,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    )
                                }
                            }
                        }
                        Switch(
                            checked = showEmbeddedPreview,
                            onCheckedChange = { showEmbeddedPreview = it },
                            modifier = Modifier.testTag("switch_embedded_preview"),
                        )
                    }

                    AnimatedVisibility(visible = showEmbeddedPreview) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp)),
                        ) {
                            BrailleKeyboardView(
                                state = sandboxKeyboardState,
                                onToggleDot = onSandboxToggleDot,
                                onCommitDots = onSandboxCommitDots,
                                onClearDots = onSandboxClearDots,
                                onBackspace = onSandboxBackspace,
                                onSpace = onSandboxSpace,
                                onEnter = onSandboxEnter,
                                onSelectMode = onSandboxSelectMode,
                                onToggleMirrorMode = onToggleMirrorMode,
                                onToggleShift = onSandboxToggleShift,
                                onDirectSymbol = onSandboxDirectSymbol,
                                applyNavigationBarInsets = false,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SettingsScreen(
    settings: BrailleSettings,
    onMirrorModeChange: (Boolean) -> Unit,
    onShowDotNumbersChange: (Boolean) -> Unit,
    onHapticEnabledChange: (Boolean) -> Unit,
    onShowLivePredictionChange: (Boolean) -> Unit,
    onDefaultModeChange: (InputMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Column(
                modifier = Modifier.widthIn(max = 680.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // Mirror Mode Featured Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(
                        width = if (settings.mirrorMode) 1.5.dp else 1.dp,
                        color = if (settings.mirrorMode) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f),
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapHoriz,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.secondary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Column {
                                    Text(
                                        text = "입력 방식 좌우반전 모드",
                                        style = MaterialTheme.typography.titleMedium,
                                    )
                                    Text(
                                        text = "점자판 쓰기 방향 또는 왼손/오른손 습관에 맞춰 좌우 점 열을 반전합니다.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Switch(
                                checked = settings.mirrorMode,
                                onCheckedChange = onMirrorModeChange,
                                modifier = Modifier.testTag("setting_mirror_switch"),
                            )
                        }

                        // Visual Layout Diagram
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            LayoutDiagramBox(
                                title = "기본 배열",
                                leftColumn = listOf(1, 2, 3),
                                rightColumn = listOf(4, 5, 6),
                                isActive = !settings.mirrorMode,
                                onClick = { onMirrorModeChange(false) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_layout_standard"),
                            )
                            LayoutDiagramBox(
                                title = "좌우반전 배열",
                                leftColumn = listOf(4, 5, 6),
                                rightColumn = listOf(1, 2, 3),
                                isActive = settings.mirrorMode,
                                onClick = { onMirrorModeChange(true) },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_layout_mirrored"),
                            )
                        }
                    }
                }

                // General Toggles Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = "키보드 표시 및 피드백",
                            style = MaterialTheme.typography.titleMedium,
                            modifier = Modifier.padding(bottom = 8.dp),
                        )

                        SettingsToggleRow(
                            title = "점 번호 표시 (1~6)",
                            subtitle = "각 점 버튼에 점자 번호를 함께 표시합니다.",
                            checked = settings.showDotNumbers,
                            onCheckedChange = onShowDotNumbersChange,
                            testTag = "setting_dot_numbers_switch",
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        SettingsToggleRow(
                            title = "입력 예정 글자 미리보기",
                            subtitle = "[입력] 버튼을 누르기 전에 현재 점형에 해당하는 글자를 보여줍니다.",
                            checked = settings.showLivePrediction,
                            onCheckedChange = onShowLivePredictionChange,
                            testTag = "setting_live_preview_switch",
                        )
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

                        SettingsToggleRow(
                            title = "진동 피드백",
                            subtitle = "점을 선택/해제하거나 입력 확정 시 짧은 진동을 제공합니다.",
                            checked = settings.hapticEnabled,
                            onCheckedChange = onHapticEnabledChange,
                            testTag = "setting_haptic_switch",
                        )
                    }
                }

                // Default Start Mode Card
                Card(
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "기본 시작 입력 모드",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            InputMode.entries.forEach { mode ->
                                val selected = settings.defaultMode == mode
                                if (selected) {
                                    Button(
                                        onClick = { onDefaultModeChange(mode) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                    ) {
                                        Text(mode.labelKo)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { onDefaultModeChange(mode) },
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp),
                                    ) {
                                        Text(mode.labelKo)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReferenceScreen(
    mirrorMode: Boolean,
    modifier: Modifier = Modifier,
) {
    var selectedMode by rememberSaveable { mutableStateOf(InputMode.KOREAN) }
    val items = remember(selectedMode) {
        when (selectedMode) {
            InputMode.KOREAN -> BrailleTables.koreanReferenceItems
            InputMode.ENGLISH -> BrailleTables.englishReferenceItems
            InputMode.SYMBOLS -> BrailleTables.symbolReferenceItems
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 760.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                InputMode.entries.forEach { mode ->
                    FilterChip(
                        selected = selectedMode == mode,
                        onClick = { selectedMode = mode },
                        label = { Text(mode.labelKo) },
                        modifier = Modifier.testTag("ref_tab_${mode.name.lowercase()}"),
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                if (mirrorMode) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Sky400.copy(alpha = 0.16f),
                    ) {
                        Text(
                            text = "좌우반전 기준",
                            style = MaterialTheme.typography.labelSmall,
                            color = Sky400,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 156.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(items) { item ->
                    BrailleReferenceCard(item = item, mirrorMode = mirrorMode)
                }
            }
        }
    }
}

@Composable
private fun BrailleReferenceCard(
    item: BrailleReferenceItem,
    mirrorMode: Boolean,
) {
    val leftDots = if (mirrorMode) listOf(4, 5, 6) else listOf(1, 2, 3)
    val rightDots = if (mirrorMode) listOf(1, 2, 3) else listOf(4, 5, 6)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // Mini 6-dot tactile visual
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier
                    .background(Slate900, RoundedCornerShape(8.dp))
                    .padding(horizontal = 8.dp, vertical = 6.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    leftDots.forEach { dot ->
                        MiniDotCircle(active = BrailleMask.hasDot(item.mask, dot))
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rightDots.forEach { dot ->
                        MiniDotCircle(active = BrailleMask.hasDot(item.mask, dot))
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.label,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "점 ${item.dotNumbers}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MiniDotCircle(active: Boolean) {
    Box(
        modifier = Modifier
            .size(9.dp)
            .background(
                color = if (active) Amber400 else Slate800,
                shape = CircleShape,
            )
            .border(
                width = 0.8.dp,
                color = if (active) Amber400 else MaterialTheme.colorScheme.outline,
                shape = CircleShape,
            ),
    )
}

@Composable
private fun StatusStepBadge(
    title: String,
    isDone: Boolean,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (isDone) {
            Emerald400.copy(alpha = 0.14f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        border = BorderStroke(
            width = 1.dp,
            color = if (isDone) Emerald400 else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Icon(
                imageVector = if (isDone) Icons.Filled.CheckCircle else Icons.Filled.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (isDone) Emerald400 else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = title,
                style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun LayoutDiagramBox(
    title: String,
    leftColumn: List<Int>,
    rightColumn: List<Int>,
    isActive: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isActive) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f)
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        },
        border = BorderStroke(
            width = if (isActive) 2.dp else 1.dp,
            color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = if (isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    leftColumn.forEach { dot ->
                        DiagramDotBadge(dot = dot, highlighted = isActive)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    rightColumn.forEach { dot ->
                        DiagramDotBadge(dot = dot, highlighted = isActive)
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagramDotBadge(dot: Int, highlighted: Boolean) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .size(24.dp)
            .background(
                color = if (highlighted) Amber500 else Slate800,
                shape = CircleShape,
            ),
    ) {
        Text(
            text = dot.toString(),
            style = MaterialTheme.typography.labelSmall.copy(
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Bold,
            ),
            color = if (highlighted) Slate900 else Amber400,
        )
    }
}

@Composable
private fun SettingsToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 12.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag),
        )
    }
}
