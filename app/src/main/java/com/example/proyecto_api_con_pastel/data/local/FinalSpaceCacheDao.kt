package com.example.proyecto_api_con_pastel.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FinalSpaceCacheDao {
    @Query("SELECT * FROM final_space_cache ORDER BY id ASC")
    fun observeAll(): Flow<List<FinalSpaceCacheEntity>>

    @Query("SELECT COUNT(*) FROM final_space_cache")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(list: List<FinalSpaceCacheEntity>)
}
