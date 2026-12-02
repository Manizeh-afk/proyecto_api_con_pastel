package com.example.proyecto_api_con_pastel.ui.finalspace

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyecto_api_con_pastel.data.FinalSpaceRepository
import com.example.proyecto_api_con_pastel.model.FinalSpaceCharacter
import com.example.proyecto_api_con_pastel.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FinalSpaceUiState(
    val characters: List<FinalSpaceCharacter> = emptyList(),
    val favoriteIds: Set<Int> = emptySet(),
    val showOnlyFavorites: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class FinalSpaceViewModel(
    private val repository: FinalSpaceRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)
    private val _showOnlyFavorites = MutableStateFlow(false)

    val uiState: StateFlow<FinalSpaceUiState> = combine(
        repository.observeCharacters(),
        repository.observeFavoriteIds(),
        _isLoading,
        _errorMessage,
        _showOnlyFavorites
    ) { characters, favoriteIds, isLoading, errorMessage, showOnlyFavorites ->
        val filteredList = if (showOnlyFavorites) {
            characters.filter { favoriteIds.contains(it.id) }
        } else {
            characters
        }
        FinalSpaceUiState(
            characters = filteredList,
            favoriteIds = favoriteIds,
            showOnlyFavorites = showOnlyFavorites,
            isLoading = isLoading,
            errorMessage = errorMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = FinalSpaceUiState()
    )

    init {
        loadCharacters()
    }

    fun loadCharacters() {
        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null
            when (val result = repository.refresh()) {
                is Resource.Success -> {
                    _isLoading.value = false
                    _errorMessage.value = null
                }
                is Resource.Error -> {
                    _isLoading.value = false
                    _errorMessage.value = result.message
                }
                is Resource.Loading -> {
                    // Handled above
                }
            }
        }
    }

    fun toggleFavorite(character: FinalSpaceCharacter) {
        viewModelScope.launch {
            val isCurrentlyFavorite = uiState.value.favoriteIds.contains(character.id)
            repository.toggleFavorite(character, !isCurrentlyFavorite)
        }
    }

    fun toggleShowOnlyFavorites() {
        _showOnlyFavorites.value = !_showOnlyFavorites.value
    }

    class Factory(
        private val repository: FinalSpaceRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinalSpaceViewModel(repository) as T
        }
    }
}
