package com.tapvault.data.repo

import android.content.Context
import com.tapvault.data.local.VaultDatabase
import com.tapvault.data.local.toDomain
import com.tapvault.data.local.toEntity
import com.tapvault.data.model.Card
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class CardRepository(context: Context) {
    private val dao = VaultDatabase.get(context).cardDao()

    val cards: Flow<List<Card>> = dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun getById(id: Long): Card? = dao.getById(id)?.toDomain()

    suspend fun save(card: Card): Long = dao.insert(card.toEntity())

    suspend fun delete(card: Card) = dao.delete(card.toEntity())

    suspend fun setFavorite(id: Long, favorite: Boolean) = dao.setFavorite(id, favorite)
}
