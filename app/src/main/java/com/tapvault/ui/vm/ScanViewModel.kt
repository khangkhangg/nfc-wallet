package com.tapvault.ui.vm

import android.app.Application
import android.nfc.Tag
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tapvault.data.model.Card
import com.tapvault.data.model.CardColor
import com.tapvault.data.repo.CardRepository
import com.tapvault.nfc.NfcReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface ScanState {
    data object Scanning : ScanState
    data class Found(val card: Card) : ScanState
    data class Error(val message: String) : ScanState
}

class ScanViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = CardRepository(app)

    private val _state = MutableStateFlow<ScanState>(ScanState.Scanning)
    val state: StateFlow<ScanState> = _state.asStateFlow()

    /** Called by the screen when a tag arrives on the event bus. */
    fun onTag(tag: Tag) {
        if (_state.value !is ScanState.Scanning) return
        viewModelScope.launch {
            try {
                val card = withContext(Dispatchers.IO) { NfcReader.read(tag) }
                _state.value = ScanState.Found(card)
            } catch (e: Exception) {
                _state.value = ScanState.Error(e.message ?: "Couldn't read the tag — try again.")
            }
        }
    }

    fun reset() { _state.value = ScanState.Scanning }

    fun save(card: Card, name: String, color: CardColor, onSaved: () -> Unit) {
        viewModelScope.launch {
            repo.save(card.copy(name = name.ifBlank { card.name }, color = color))
            onSaved()
        }
    }
}
