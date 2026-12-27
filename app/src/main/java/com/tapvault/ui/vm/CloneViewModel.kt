package com.tapvault.ui.vm

import android.app.Application
import android.nfc.Tag
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tapvault.data.model.CardDump
import com.tapvault.nfc.TagWriter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed interface CloneState {
    data object WaitingForTag : CloneState
    data class Writing(val done: Int, val total: Int) : CloneState
    data object Success : CloneState
    data class Error(val message: String) : CloneState
}

class CloneViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow<CloneState>(CloneState.WaitingForTag)
    val state: StateFlow<CloneState> = _state.asStateFlow()

    private var dump: CardDump? = null

    fun arm(dump: CardDump) {
        this.dump = dump
        _state.value = CloneState.WaitingForTag
    }

    fun onTag(tag: Tag) {
        val d = dump ?: return
        if (_state.value !is CloneState.WaitingForTag) return
        _state.value = CloneState.Writing(0, 1)
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                TagWriter.write(tag, d) { done, total ->
                    _state.value = CloneState.Writing(done, total)
                }
            }
            _state.value = when (result) {
                is TagWriter.WriteResult.Success -> CloneState.Success
                is TagWriter.WriteResult.Error -> CloneState.Error(result.message)
            }
        }
    }

    fun reset() { _state.value = CloneState.WaitingForTag }
}
