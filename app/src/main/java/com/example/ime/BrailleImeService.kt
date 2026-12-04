package com.example.ime

import android.content.Context
import android.inputmethodservice.InputMethodService
import android.os.Build
import android.view.KeyEvent
import android.view.View
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputConnection
import android.view.inputmethod.InputMethodManager
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.braille.BrailleInputSession
import com.example.braille.BrailleTextSink
import com.example.braille.InputMode
import com.example.data.BraillePreferencesRepository
import com.example.data.BrailleSettings
import com.example.ui.theme.BrailleKeyboardTheme
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class BrailleImeService :
    InputMethodService(),
    LifecycleOwner,
    ViewModelStoreOwner,
    SavedStateRegistryOwner {

    private val lifecycleRegistry = LifecycleRegistry(this)
    private val store = ViewModelStore()
    private val savedStateRegistryController = SavedStateRegistryController.create(this)

    override val lifecycle: Lifecycle get() = lifecycleRegistry
    override val viewModelStore: ViewModelStore get() = store
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private lateinit var prefsRepository: BraillePreferencesRepository
    private val session = BrailleInputSession()
    private val uiState = MutableStateFlow(BrailleKeyboardUiState())
    private var currentImeAction: Int = EditorInfo.IME_ACTION_UNSPECIFIED

    private val textSink = object : BrailleTextSink {
        override fun setComposingText(text: String) {
            currentInputConnection?.setComposingText(text, 1)
        }

        override fun commitText(text: String) {
            currentInputConnection?.commitText(text, 1)
        }

        override fun finishComposingText() {
            currentInputConnection?.finishComposingText()
        }

        override fun deleteSurrounding(beforeLength: Int) {
            val ic = currentInputConnection ?: return
            val selected = ic.getSelectedText(0)
            if (!selected.isNullOrEmpty()) {
                ic.commitText("", 1)
            } else {
                ic.deleteSurroundingText(beforeLength, 0)
            }
        }

        override fun performEnter() {
            val ic = currentInputConnection ?: return
            val info = currentInputEditorInfo
            val action = info?.imeOptions?.and(EditorInfo.IME_MASK_ACTION) ?: EditorInfo.IME_ACTION_NONE
            val isMultiLine = (info?.inputType ?: 0) and EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE != 0
            if (!isMultiLine &&
                action != EditorInfo.IME_ACTION_NONE &&
                action != EditorInfo.IME_ACTION_UNSPECIFIED
            ) {
                ic.performEditorAction(action)
            } else {
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER))
                ic.sendKeyEvent(KeyEvent(KeyEvent.ACTION_UP, KeyEvent.KEYCODE_ENTER))
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.handleLifecycleEvent(Lifecycle.Event.ON_CREATE)

        prefsRepository = BraillePreferencesRepository(applicationContext)
        serviceScope.launch {
            var initializedDefaultMode = false
            prefsRepository.settingsFlow.collect { settings ->
                if (!initializedDefaultMode) {
                    session.setMode(settings.defaultMode, null)
                    initializedDefaultMode = true
                }
                syncUiState(settings)
            }
        }
    }

    override fun onCreateInputView(): View {
        window?.window?.decorView?.let { decor ->
            decor.setViewTreeLifecycleOwner(this)
            decor.setViewTreeViewModelStoreOwner(this)
            decor.setViewTreeSavedStateRegistryOwner(this)
        }

        return ComposeView(this).apply {
            setViewTreeLifecycleOwner(this@BrailleImeService)
            setViewTreeViewModelStoreOwner(this@BrailleImeService)
            setViewTreeSavedStateRegistryOwner(this@BrailleImeService)
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setContent {
                val state by uiState.collectAsState()
                BrailleKeyboardTheme(darkTheme = true) {
                    BrailleKeyboardView(
                        state = state,
                        onToggleDot = { dot ->
                            session.toggleDot(dot)
                            syncUiState()
                        },
                        onCommitDots = {
                            session.commitActiveDots(textSink)
                            syncUiState()
                        },
                        onClearDots = {
                            session.clearActiveDots()
                            syncUiState()
                        },
                        onBackspace = {
                            session.backspace(textSink)
                            syncUiState()
                        },
                        onSpace = {
                            session.commitSpace(textSink)
                            syncUiState()
                        },
                        onEnter = {
                            session.commitEnter(textSink)
                            syncUiState()
                        },
                        onSelectMode = { mode ->
                            session.setMode(mode, textSink)
                            syncUiState()
                        },
                        onToggleMirrorMode = {
                            val nextMirror = !uiState.value.settings.mirrorMode
                            serviceScope.launch {
                                prefsRepository.setMirrorMode(nextMirror)
                            }
                        },
                        onToggleShift = {
                            session.toggleShift()
                            syncUiState()
                        },
                        onDirectSymbol = { symbol ->
                            session.commitDirectText(symbol, textSink)
                            syncUiState()
                        },
                        onSwitchIme = {
                            val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                                if (!switchToNextInputMethod(false)) {
                                    imm?.showInputMethodPicker()
                                }
                            } else {
                                imm?.showInputMethodPicker()
                            }
                        },
                        onHideKeyboard = {
                            requestHideSelf(0)
                        },
                        applyNavigationBarInsets = true,
                    )
                }
            }
        }
    }

    override fun onStartInputView(editorInfo: EditorInfo?, restarting: Boolean) {
        super.onStartInputView(editorInfo, restarting)
        if (lifecycleRegistry.currentState != Lifecycle.State.RESUMED) {
            lifecycleRegistry.currentState = Lifecycle.State.RESUMED
        }

        session.resetComposingStateOnly()
        currentImeAction = editorInfo?.imeOptions?.and(EditorInfo.IME_MASK_ACTION)
            ?: EditorInfo.IME_ACTION_UNSPECIFIED
        syncUiState()
    }

    override fun onFinishInputView(finishingInput: Boolean) {
        super.onFinishInputView(finishingInput)
        session.flushComposing(textSink)
        syncUiState()
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.STARTED)) {
            lifecycleRegistry.currentState = Lifecycle.State.CREATED
        }
    }

    override fun onUpdateSelection(
        oldSelStart: Int,
        oldSelEnd: Int,
        newSelStart: Int,
        newSelEnd: Int,
        candidatesStart: Int,
        candidatesEnd: Int,
    ) {
        super.onUpdateSelection(
            oldSelStart,
            oldSelEnd,
            newSelStart,
            newSelEnd,
            candidatesStart,
            candidatesEnd,
        )
        // If cursor moved outside composing region externally, reset composing state safely
        if (candidatesStart == -1 && candidatesEnd == -1 && session.getCurrentComposingDisplay().isNotEmpty()) {
            session.resetComposingStateOnly()
            syncUiState()
        }
    }

    override fun onEvaluateFullscreenMode(): Boolean = false

    override fun onDestroy() {
        if (lifecycleRegistry.currentState.isAtLeast(Lifecycle.State.CREATED)) {
            lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        }
        store.clear()
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun resolveEnterLabel(action: Int, editorInfo: EditorInfo?): String {
        val isMultiLine = (editorInfo?.inputType ?: 0) and EditorInfo.TYPE_TEXT_FLAG_MULTI_LINE != 0
        if (isMultiLine) return "줄바꿈"
        return when (action) {
            EditorInfo.IME_ACTION_SEARCH -> "검색"
            EditorInfo.IME_ACTION_SEND -> "전송"
            EditorInfo.IME_ACTION_NEXT -> "다음"
            EditorInfo.IME_ACTION_GO -> "이동"
            EditorInfo.IME_ACTION_DONE -> "완료"
            else -> "줄바꿈"
        }
    }

    private fun syncUiState(overrideSettings: BrailleSettings? = null) {
        uiState.update { current ->
            val settings = overrideSettings ?: current.settings
            current.copy(
                mode = session.mode,
                activeMask = session.activeMask,
                preview = session.previewActiveMask(),
                composingText = session.getCurrentComposingDisplay(),
                isNumberSubMode = session.isNumberSubMode,
                isShiftActive = session.isShiftActive,
                isCapsLock = session.isCapsLock,
                enterLabel = resolveEnterLabel(currentImeAction, currentInputEditorInfo),
                settings = settings,
            )
        }
    }
}
