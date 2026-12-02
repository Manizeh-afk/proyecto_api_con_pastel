package com.example.proyecto_api_con_pastel.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyecto_api_con_pastel.data.FavoritosRepository
import com.example.proyecto_api_con_pastel.data.GamerPowerRepository
import com.example.proyecto_api_con_pastel.model.Giveaway
import com.example.proyecto_api_con_pastel.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailUiState(
    val giveaway: Giveaway? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class DetailViewModel(
    private val giveawayId: Int,
    private val gamerPowerRepository: GamerPowerRepository,
    private val favoritosRepository: FavoritosRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<DetailUiState> = combine(
        gamerPowerRepository.observeGiveaway(giveawayId),
        _isLoading,
        _errorMessage
    ) { giveaway, isLoading, errorMessage ->
        DetailUiState(
            giveaway = giveaway,
            isLoading = isLoading,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DetailUiState()
    )

    init {
        loadDetail()
    }

    fun loadDetail() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = gamerPowerRepository.refreshGiveaway(giveawayId)
            _isLoading.value = false
            if (result is Resource.Error) {
                _errorMessage.value = result.message
            }
        }
    }

    fun toggleFavorite() {
        val current = uiState.value.giveaway ?: return
        viewModelScope.launch {
            favoritosRepository.toggleFavorito(current)
        }
    }

    class Factory(
        private val giveawayId: Int,
        private val gamerPowerRepository: GamerPowerRepository,
        private val favoritosRepository: FavoritosRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return DetailViewModel(giveawayId, gamerPowerRepository, favoritosRepository) as T
        }
    }
}
