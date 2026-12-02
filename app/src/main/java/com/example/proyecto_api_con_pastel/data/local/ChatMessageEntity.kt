package com.example.proyecto_api_con_pastel.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val text: String,
    val isUser: Boolean,
    val timestamp: String,
    val isCorporate: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
