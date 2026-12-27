package com.tapvault.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.tapvault.data.model.Card
import com.tapvault.data.model.CardCapability
import com.tapvault.data.model.CardColor
import com.tapvault.data.model.CardDump

@Entity(tableName = "cards")
data class CardEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val techType: String,
    val uid: String,
    val atqa: String?,
    val sak: String?,
    val capability: String,
    val color: String,
    val favorite: Boolean,
    val createdAt: Long,
    val dumpJson: String
)

fun CardEntity.toDomain(): Card = Card(
    id = id,
    name = name,
    techType = techType,
    uid = uid,
    atqa = atqa,
    sak = sak,
    capability = runCatching { CardCapability.valueOf(capability) }.getOrDefault(CardCapability.READ_ONLY),
    color = runCatching { CardColor.valueOf(color) }.getOrDefault(CardColor.VIOLET),
    favorite = favorite,
    createdAt = createdAt,
    dump = CardDump.fromJson(dumpJson)
)

fun Card.toEntity(): CardEntity = CardEntity(
    id = id,
    name = name,
    techType = techType,
    uid = uid,
    atqa = atqa,
    sak = sak,
    capability = capability.name,
    color = color.name,
    favorite = favorite,
    createdAt = createdAt,
    dumpJson = dump.toJson()
)
