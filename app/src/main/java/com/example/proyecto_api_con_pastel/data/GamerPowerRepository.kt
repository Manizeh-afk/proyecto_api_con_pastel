package com.example.proyecto_api_con_pastel.data

import com.example.proyecto_api_con_pastel.data.local.FavoritoDao
import com.example.proyecto_api_con_pastel.data.local.GiveawayCacheDao
import com.example.proyecto_api_con_pastel.data.remote.GamerPowerApiService
import com.example.proyecto_api_con_pastel.model.Giveaway
import com.example.proyecto_api_con_pastel.util.Resource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class GamerPowerRepository(
    private val apiService: GamerPowerApiService,
    private val favoritoDao: FavoritoDao,
    private val cacheDao: GiveawayCacheDao
) {
    fun observeGiveaways(): Flow<List<Giveaway>> {
        return combine(
            cacheDao.getCachedGiveaways(),
            favoritoDao.getFavoritos()
        ) { cachedList, favoritoEntities ->
            val favoriteIds = favoritoEntities.map { it.id }.toSet()
            cachedList.map { entity ->
                entity.toDomain(isFavorite = favoriteIds.contains(entity.id))
            }
        }
    }

    suspend fun refresh(): Resource<Unit> {
        return try {
            val response = apiService.getGiveaways(platform = null)
            if (response.isSuccessful && response.body() != null) {
                val dtos = response.body()!!
                cacheDao.replaceAll(dtos.map { it.toCacheEntity() })
                Resource.Success(Unit)
            } else {
                Resource.Error("Error al cargar datos del servidor (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage ?: "Verifique su conexión a internet"}")
        }
    }

    fun observeGiveaway(id: Int): Flow<Giveaway?> {
        return observeGiveaways().map { list ->
            list.find { it.id == id }
        }
    }

    suspend fun refreshGiveaway(id: Int): Resource<Unit> {
        return try {
            val response = apiService.getGiveawayById(id)
            if (response.isSuccessful && response.body() != null) {
                val dto = response.body()!!
                cacheDao.insertAll(listOf(dto.toCacheEntity()))
                Resource.Success(Unit)
            } else {
                Resource.Error("Error al cargar detalle del servidor (${response.code()})")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage ?: "Verifique su conexión a internet"}")
        }
    }
}
