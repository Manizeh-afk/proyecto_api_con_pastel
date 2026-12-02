package com.example.proyecto_api_con_pastel.ui.insult

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyecto_api_con_pastel.data.InsultRepository
import com.example.proyecto_api_con_pastel.model.ChatMessage
import com.example.proyecto_api_con_pastel.util.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class InsultChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class InsultChatViewModel(
    private val repository: InsultRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(false)
    private val _errorMessage = MutableStateFlow<String?>(null)

    private val welcomeMessage = listOf(
        ChatMessage(
            id = "welcome",
            text = "¡Hola! Presiona un botón abajo para generar un chiste o insulto en español.",
            isUser = false
        )
    )

    val uiState: StateFlow<InsultChatUiState> = combine(
        repository.observeMessages(),
        _isLoading,
        _errorMessage
    ) { dbMessages, loading, error ->
        InsultChatUiState(
            messages = if (dbMessages.isEmpty()) welcomeMessage else dbMessages,
            isLoading = loading,
            errorMessage = error
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = InsultChatUiState(messages = welcomeMessage)
    )

    fun generateInsult(isCorporate: Boolean) {
        if (_isLoading.value) return

        val userPrompt = if (isCorporate) {
            "Generar insulto corporativo"
        } else {
            "Generar insulto común"
        }

        val userMessage = ChatMessage(text = userPrompt, isUser = true, isCorporate = isCorporate)

        _isLoading.value = true
        _errorMessage.value = null

        viewModelScope.launch {
            repository.saveMessage(userMessage)

            repository.fetchInsult(isCorporate).onEach { result ->
                when (result) {
                    is Resource.Loading -> {
                        _isLoading.value = true
                    }
                    is Resource.Success -> {
                        val botText = result.data ?: "No se pudo obtener el insulto."
                        val botMessage = ChatMessage(text = botText, isUser = false, isCorporate = isCorporate)
                        repository.saveMessage(botMessage)
                        _isLoading.value = false
                        _errorMessage.value = null
                    }
                    is Resource.Error -> {
                        _isLoading.value = false
                        _errorMessage.value = result.message
                    }
                }
            }.launchIn(viewModelScope)
        }
    }

    fun clearChat() {
        _errorMessage.value = null
        viewModelScope.launch {
            repository.clearHistory()
        }
    }

    class Factory(
        private val repository: InsultRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return InsultChatViewModel(repository) as T
        }
    }
}
