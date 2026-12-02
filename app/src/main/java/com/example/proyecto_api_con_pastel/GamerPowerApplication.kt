package com.example.proyecto_api_con_pastel

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import com.example.proyecto_api_con_pastel.data.FavoritosRepository
import com.example.proyecto_api_con_pastel.data.FinalSpaceRepository
import com.example.proyecto_api_con_pastel.data.GamerPowerRepository
import com.example.proyecto_api_con_pastel.data.InsultRepository
import com.example.proyecto_api_con_pastel.data.local.GamerPowerDatabase
import com.example.proyecto_api_con_pastel.data.remote.FinalSpaceRetrofitClient
import com.example.proyecto_api_con_pastel.data.remote.InsultRetrofitClient
import com.example.proyecto_api_con_pastel.data.remote.RetrofitClient

class GamerPowerApplication : Application(), ImageLoaderFactory {
    val database by lazy { GamerPowerDatabase.getDatabase(this) }
    val gamerPowerRepository by lazy {
        GamerPowerRepository(
            apiService = RetrofitClient.apiService,
            favoritoDao = database.favoritoDao(),
            cacheDao = database.giveawayCacheDao()
        )
    }
    val favoritosRepository by lazy {
        FavoritosRepository(
            favoritoDao = database.favoritoDao()
        )
    }
    val finalSpaceRepository by lazy {
        FinalSpaceRepository(
            apiService = FinalSpaceRetrofitClient.apiService,
            cacheDao = database.finalSpaceCacheDao(),
            favoritoDao = database.finalSpaceFavoritoDao()
        )
    }
    val insultRepository by lazy {
        InsultRepository(
            insultApiService = InsultRetrofitClient.insultApiService,
            translationApiService = InsultRetrofitClient.translationApiService,
            chatMessageDao = database.chatMessageDao()
        )
    }

    override fun newImageLoader(): ImageLoader {
        return ImageLoader.Builder(this)
            .respectCacheHeaders(false)
            .build()
    }
}
