package com.example.proyecto_api_con_pastel.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FinalSpaceFavoritoDao {
    @Query("SELECT * FROM final_space_favoritos ORDER BY agregadoEn DESC")
    fun observeAll(): Flow<List<FinalSpaceFavoritoEntity>>

    @Query("SELECT id FROM final_space_favoritos")
    fun observeIds(): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: FinalSpaceFavoritoEntity)

    @Query("DELETE FROM final_space_favoritos WHERE id = :id")
    suspend fun deleteById(id: Int)
}
