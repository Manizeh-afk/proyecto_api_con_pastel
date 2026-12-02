package com.example.proyecto_api_con_pastel.data

import com.example.proyecto_api_con_pastel.data.local.FinalSpaceCacheDao
import com.example.proyecto_api_con_pastel.data.local.FinalSpaceCacheEntity
import com.example.proyecto_api_con_pastel.data.local.FinalSpaceFavoritoDao
import com.example.proyecto_api_con_pastel.data.remote.FinalSpaceApiService
import com.example.proyecto_api_con_pastel.model.FinalSpaceCharacter
import com.example.proyecto_api_con_pastel.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinalSpaceRepository(
    private val apiService: FinalSpaceApiService,
    private val cacheDao: FinalSpaceCacheDao,
    private val favoritoDao: FinalSpaceFavoritoDao
) {
    fun observeCharacters(): Flow<List<FinalSpaceCharacter>> {
        return cacheDao.observeAll().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun refresh(): Resource<Unit> {
        return try {
            val response = apiService.getCharacters()
            if (response.isSuccessful && response.body() != null) {
                val dtos = response.body()!!
                val cacheEntities = dtos.map { dto ->
                    FinalSpaceCacheEntity(
                        id = dto.id,
                        name = dto.name ?: "Unknown",
                        status = dto.status ?: "Unknown",
                        species = dto.species ?: "Unknown",
                        gender = dto.gender ?: "Unknown",
                        hair = dto.hair ?: "Unknown",
                        imgUrl = dto.imgUrl ?: ""
                    )
                }
                cacheDao.insertAll(cacheEntities)
                Resource.Success(Unit)
            } else {
                Resource.Error("Error al cargar personajes (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage ?: "Verifique su conexión"}")
        }
    }

    fun observeFavoriteIds(): Flow<Set<Int>> {
        return favoritoDao.observeIds().map { it.toSet() }
    }

    fun observeFavorites(): Flow<List<FinalSpaceCharacter>> {
        return favoritoDao.observeAll().map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun toggleFavorite(character: FinalSpaceCharacter, isFavorite: Boolean) {
        if (isFavorite) {
            favoritoDao.insert(character.toFavoritoEntity())
        } else {
            favoritoDao.deleteById(character.id)
        }
    }
}
