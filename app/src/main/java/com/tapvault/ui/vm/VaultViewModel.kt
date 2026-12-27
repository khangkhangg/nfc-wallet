package com.tapvault.ui.vm

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.tapvault.data.model.Card
import com.tapvault.data.repo.CardRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/** Single source of truth for the saved card list, shared across screens. */
class VaultViewModel(app: Application) : AndroidViewModel(app) {
    private val repo = CardRepository(app)

    val cards: StateFlow<List<Card>> =
        repo.cards.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun byId(id: Long): Card? = cards.value.firstOrNull { it.id == id }

    fun toggleFavorite(card: Card) = viewModelScope.launch {
        repo.setFavorite(card.id, !card.favorite)
    }

    fun delete(card: Card) = viewModelScope.launch { repo.delete(card) }
}
