package com.example.ui

import android.app.Application
import android.content.Context
import android.provider.Settings
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.braille.BrailleInputSession
import com.example.braille.BrailleTextSink
import com.example.braille.InputMode
import com.example.data.BraillePreferencesRepository
import com.example.data.BrailleSettings
import com.example.ime.BrailleKeyboardUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ImeStatus(
    val isEnabled: Boolean = false,
    val isSelected: Boolean = false,
)

class BrailleCompanionViewModel(application: Application) : AndroidViewModel(application) {

    private val prefsRepo = BraillePreferencesRepository(application.applicationContext)

    private val _settings = MutableStateFlow(BrailleSettings())
    val settings: StateFlow<BrailleSettings> = _settings.asStateFlow()

    private val _imeStatus = MutableStateFlow(ImeStatus())
    val imeStatus: StateFlow<ImeStatus> = _imeStatus.asStateFlow()

    // In-app interactive sandbox state (mirrors the exact IME engine)
    private val sandboxSession = BrailleInputSession()
    private var committedTextBuffer = StringBuilder()
    private var composingTextBuffer = ""

    private val _sandboxText = MutableStateFlow("")
    val sandboxText: StateFlow<String> = _sandboxText.asStateFlow()

    private val _sandboxKeyboardState = MutableStateFlow(BrailleKeyboardUiState())
    val sandboxKeyboardState: StateFlow<BrailleKeyboardUiState> = _sandboxKeyboardState.asStateFlow()

    private val sandboxSink = object : BrailleTextSink {
        override fun setComposingText(text: String) {
            composingTextBuffer = text
            updateSandboxDisplay()
        }

        override fun commitText(text: String) {
            if (composingTextBuffer.isNotEmpty()) {
                committedTextBuffer.append(composingTextBuffer)
                composingTextBuffer = ""
            }
            committedTextBuffer.append(text)
            updateSandboxDisplay()
        }

        override fun finishComposingText() {
            if (composingTextBuffer.isNotEmpty()) {
                committedTextBuffer.append(composingTextBuffer)
                composingTextBuffer = ""
                updateSandboxDisplay()
            }
        }

        override fun deleteSurrounding(beforeLength: Int) {
            if (composingTextBuffer.isNotEmpty()) {
                composingTextBuffer = ""
            } else if (committedTextBuffer.isNotEmpty()) {
                val delCount = beforeLength.coerceAtMost(committedTextBuffer.length)
                committedTextBuffer.delete(
                    committedTextBuffer.length - delCount,
                    committedTextBuffer.length,
                )
            }
            updateSandboxDisplay()
        }

        override fun performEnter() {
            finishComposingText()
            committedTextBuffer.append('\n')
            updateSandboxDisplay()
        }
    }

    init {
        viewModelScope.launch {
            var initializedMode = false
            prefsRepo.settingsFlow.collect { loaded ->
                _settings.value = loaded
                if (!initializedMode) {
                    sandboxSession.setMode(loaded.defaultMode, null)
                    initializedMode = true
                }
                syncSandboxKeyboard(loaded)
            }
        }
        refreshImeStatus()
    }

    fun refreshImeStatus() {
        val ctx = getApplication<Application>().applicationContext
        val imm = ctx.getSystemService(Context.INPUT_METHOD_SERVICE) as? InputMethodManager
        val pkg = ctx.packageName
        val isEnabled = imm?.enabledInputMethodList?.any { it.packageName == pkg } == true
        val defaultIme = Settings.Secure.getString(
            ctx.contentResolver,
            Settings.Secure.DEFAULT_INPUT_METHOD,
        ) ?: ""
        val isSelected = defaultIme.startsWith("$pkg/")
        _imeStatus.value = ImeStatus(isEnabled = isEnabled, isSelected = isSelected)
    }

    fun setMirrorMode(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setMirrorMode(enabled) }
    }

    fun setShowDotNumbers(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowDotNumbers(enabled) }
    }

    fun setHapticEnabled(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setHapticEnabled(enabled) }
    }

    fun setShowLivePrediction(enabled: Boolean) {
        viewModelScope.launch { prefsRepo.setShowLivePrediction(enabled) }
    }

    fun setDefaultMode(mode: InputMode) {
        viewModelScope.launch { prefsRepo.setDefaultMode(mode) }
    }

    // Sandbox interactions
    fun onSandboxTextEditedManually(newValue: String) {
        sandboxSession.resetComposingStateOnly()
        composingTextBuffer = ""
        committedTextBuffer = StringBuilder(newValue)
        _sandboxText.value = newValue
        syncSandboxKeyboard()
    }

    fun clearSandboxText() {
        sandboxSession.resetComposingStateOnly()
        composingTextBuffer = ""
        committedTextBuffer.clear()
        _sandboxText.value = ""
        syncSandboxKeyboard()
    }

    fun sandboxToggleDot(dot: Int) {
        sandboxSession.toggleDot(dot)
        syncSandboxKeyboard()
    }

    fun sandboxCommitDots() {
        sandboxSession.commitActiveDots(sandboxSink)
        syncSandboxKeyboard()
    }

    fun sandboxClearDots() {
        sandboxSession.clearActiveDots()
        syncSandboxKeyboard()
    }

    fun sandboxBackspace() {
        sandboxSession.backspace(sandboxSink)
        syncSandboxKeyboard()
    }

    fun sandboxSpace() {
        sandboxSession.commitSpace(sandboxSink)
        syncSandboxKeyboard()
    }

    fun sandboxEnter() {
        sandboxSession.commitEnter(sandboxSink)
        syncSandboxKeyboard()
    }

    fun sandboxSelectMode(mode: InputMode) {
        sandboxSession.setMode(mode, sandboxSink)
        syncSandboxKeyboard()
    }

    fun sandboxToggleShift() {
        sandboxSession.toggleShift()
        syncSandboxKeyboard()
    }

    fun sandboxDirectSymbol(symbol: String) {
        sandboxSession.commitDirectText(symbol, sandboxSink)
        syncSandboxKeyboard()
    }

    private fun updateSandboxDisplay() {
        _sandboxText.value = committedTextBuffer.toString() + composingTextBuffer
    }

    private fun syncSandboxKeyboard(overrideSettings: BrailleSettings? = null) {
        val currentSettings = overrideSettings ?: _settings.value
        _sandboxKeyboardState.update {
            BrailleKeyboardUiState(
                mode = sandboxSession.mode,
                activeMask = sandboxSession.activeMask,
                preview = sandboxSession.previewActiveMask(),
                composingText = sandboxSession.getCurrentComposingDisplay(),
                isNumberSubMode = sandboxSession.isNumberSubMode,
                isShiftActive = sandboxSession.isShiftActive,
                isCapsLock = sandboxSession.isCapsLock,
                enterLabel = "줄바꿈",
                settings = currentSettings,
            )
        }
    }
}
