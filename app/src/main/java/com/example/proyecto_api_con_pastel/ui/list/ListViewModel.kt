package com.example.proyecto_api_con_pastel.ui.list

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

data class ListUiState(
    val giveaways: List<Giveaway> = emptyList(),
    val filteredGiveaways: List<Giveaway> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val selectedPlatform: String? = null,
    val searchQuery: String = ""
)

class ListViewModel(
    private val gamerPowerRepository: GamerPowerRepository,
    private val favoritosRepository: FavoritosRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _selectedPlatform = MutableStateFlow<String?>(null)
    private val _searchQuery = MutableStateFlow("")

    val uiState: StateFlow<ListUiState> = combine(
        gamerPowerRepository.observeGiveaways(),
        _isLoading,
        _errorMessage,
        _selectedPlatform,
        _searchQuery
    ) { giveaways, isLoading, errorMessage, selectedPlatform, searchQuery ->
        val filtered = giveaways.filter { giveaway ->
            val matchesPlat = selectedPlatform.isNullOrEmpty() ||
                    matchesPlatform(giveaway.platforms, selectedPlatform)

            val q = searchQuery.trim().lowercase()
            val matchesSearch = q.isEmpty() ||
                    giveaway.title.lowercase().contains(q) ||
                    giveaway.platforms.lowercase().contains(q) ||
                    giveaway.type.lowercase().contains(q)

            matchesPlat && matchesSearch
        }

        ListUiState(
            giveaways = giveaways,
            filteredGiveaways = filtered,
            isLoading = isLoading,
            errorMessage = errorMessage,
            selectedPlatform = selectedPlatform,
            searchQuery = searchQuery
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = ListUiState()
    )

    init {
        refresh()
    }

    fun loadGiveaways(platform: String? = _selectedPlatform.value) {
        if (platform != _selectedPlatform.value) {
            _selectedPlatform.value = platform
        }
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            val result = gamerPowerRepository.refresh()
            _isLoading.value = false
            if (result is Resource.Error) {
                _errorMessage.value = result.message
            }
        }
    }

    fun onSearchQueryChanged(query: String) {
        _searchQuery.value = query
    }

    fun onPlatformSelected(platform: String?) {
        val newPlatform = if (_selectedPlatform.value == platform) null else platform
        _selectedPlatform.value = newPlatform
    }

    fun toggleFavorite(giveaway: Giveaway) {
        viewModelScope.launch {
            favoritosRepository.toggleFavorito(giveaway)
        }
    }

    private fun matchesPlatform(giveawayPlatforms: String, selectedPlatform: String): Boolean {
        val normPlatforms = giveawayPlatforms.lowercase().replace("-", " ").replace("_", " ")
        val normSelected = selectedPlatform.lowercase().replace("-", " ").replace("_", " ")
        return when (normSelected) {
            "ps4" -> normPlatforms.contains("ps4") || normPlatforms.contains("playstation 4")
            "switch" -> normPlatforms.contains("switch")
            "xbox one" -> normPlatforms.contains("xbox one")
            else -> normPlatforms.contains(normSelected)
        }
    }

    class Factory(
        private val gamerPowerRepository: GamerPowerRepository,
        private val favoritosRepository: FavoritosRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return ListViewModel(gamerPowerRepository, favoritosRepository) as T
        }
    }
}
