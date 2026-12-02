package com.example.proyecto_api_con_pastel.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "final_space_favoritos")
data class FinalSpaceFavoritoEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val status: String,
    val species: String,
    val gender: String,
    val hair: String,
    val imgUrl: String,
    val agregadoEn: Long = System.currentTimeMillis()
)
