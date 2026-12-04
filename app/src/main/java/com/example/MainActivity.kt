package com.example

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Keyboard
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.BrailleCompanionViewModel
import com.example.ui.ReferenceScreen
import com.example.ui.SettingsScreen
import com.example.ui.SetupAndTestScreen
import com.example.ui.theme.BrailleKeyboardTheme

private enum class CompanionTab(val label: String, val icon: ImageVector) {
    HOME("키보드/테스트", Icons.Filled.Keyboard),
    SETTINGS("설정", Icons.Filled.Settings),
    REFERENCE("점자표", Icons.AutoMirrored.Filled.MenuBook),
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BrailleKeyboardTheme {
                BrailleCompanionApp()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrailleCompanionApp(
    viewModel: BrailleCompanionViewModel = viewModel(),
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val windowInfo = LocalWindowInfo.current

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val imeStatus by viewModel.imeStatus.collectAsStateWithLifecycle()
    val sandboxText by viewModel.sandboxText.collectAsStateWithLifecycle()
    val sandboxKeyboardState by viewModel.sandboxKeyboardState.collectAsStateWithLifecycle()

    var currentTab by rememberSaveable { mutableStateOf(CompanionTab.HOME) }

    // Return to HOME tab on back press when on secondary tabs
    BackHandler(enabled = currentTab != CompanionTab.HOME) {
        currentTab = CompanionTab.HOME
    }

    // Refresh system IME registration status on resume and window focus changes
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.refreshImeStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(windowInfo.isWindowFocused) {
        if (windowInfo.isWindowFocused) {
            viewModel.refreshImeStatus()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 600.dp

        Scaffold(
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = { Text("점자 모아 키보드") },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                    ),
                )
            },
            bottomBar = {
                if (!isWideScreen) {
                    NavigationBar {
                        CompanionTab.entries.forEach { tab ->
                            NavigationBarItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("nav_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            ) {
                if (isWideScreen) {
                    NavigationRail {
                        CompanionTab.entries.forEach { tab ->
                            NavigationRailItem(
                                selected = currentTab == tab,
                                onClick = { currentTab = tab },
                                icon = { Icon(tab.icon, contentDescription = tab.label) },
                                label = { Text(tab.label) },
                                modifier = Modifier.testTag("rail_${tab.name.lowercase()}"),
                            )
                        }
                    }
                }

                when (currentTab) {
                    CompanionTab.HOME -> SetupAndTestScreen(
                        imeStatus = imeStatus,
                        settings = settings,
                        sandboxText = sandboxText,
                        sandboxKeyboardState = sandboxKeyboardState,
                        onOpenImeSettings = {
                            context.startActivity(
                                Intent(Settings.ACTION_INPUT_METHOD_SETTINGS).apply {
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                },
                            )
                        },
                        onShowImePicker = {
                            val imm = context.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            imm?.showInputMethodPicker()
                        },
                        onSandboxTextChange = viewModel::onSandboxTextEditedManually,
                        onClearSandbox = viewModel::clearSandboxText,
                        onToggleMirrorMode = { viewModel.setMirrorMode(!settings.mirrorMode) },
                        onSandboxToggleDot = viewModel::sandboxToggleDot,
                        onSandboxCommitDots = viewModel::sandboxCommitDots,
                        onSandboxClearDots = viewModel::sandboxClearDots,
                        onSandboxBackspace = viewModel::sandboxBackspace,
                        onSandboxSpace = viewModel::sandboxSpace,
                        onSandboxEnter = viewModel::sandboxEnter,
                        onSandboxSelectMode = viewModel::sandboxSelectMode,
                        onSandboxToggleShift = viewModel::sandboxToggleShift,
                        onSandboxDirectSymbol = viewModel::sandboxDirectSymbol,
                    )

                    CompanionTab.SETTINGS -> SettingsScreen(
                        settings = settings,
                        onMirrorModeChange = viewModel::setMirrorMode,
                        onShowDotNumbersChange = viewModel::setShowDotNumbers,
                        onHapticEnabledChange = viewModel::setHapticEnabled,
                        onShowLivePredictionChange = viewModel::setShowLivePrediction,
                        onDefaultModeChange = viewModel::setDefaultMode,
                    )

                    CompanionTab.REFERENCE -> ReferenceScreen(
                        mirrorMode = settings.mirrorMode,
                    )
                }
            }
        }
    }
}
