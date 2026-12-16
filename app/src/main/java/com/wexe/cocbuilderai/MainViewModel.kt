package com.wexe.cocbuilderai

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class UiState(
    val tab: String = "Home",
    val imageUri: Uri? = null,
    val backendUrl: String = "",
    val question: String = "",
    val analysis: String = "",
    val error: String = "",
    val loading: Boolean = false
)

class MainViewModel(app: Application) : AndroidViewModel(app) {
    private val _state = MutableStateFlow(UiState())
    val state = _state.asStateFlow()

    fun setTab(value: String) = _state.update { it.copy(tab = value) }
    fun setImage(uri: Uri?) = _state.update { it.copy(imageUri = uri, analysis = "", error = "") }
    fun setBackendUrl(value: String) = _state.update { it.copy(backendUrl = value.trimEnd('/')) }
    fun setQuestion(value: String) = _state.update { it.copy(question = value) }

    fun analyze() {
        val current = _state.value
        val uri = current.imageUri ?: return
        if (!current.backendUrl.startsWith("https://")) {
            _state.update { it.copy(error = "Enter a valid HTTPS backend URL.") }
            return
        }
        viewModelScope.launch {
            _state.update { it.copy(loading = true, error = "", analysis = "") }
            try {
                val result = BackendClient.analyze(
                    getApplication<Application>(), current.backendUrl, uri, current.question
                )
                _state.update { it.copy(analysis = result, loading = false) }
            } catch (e: Exception) {
                _state.update { it.copy(error = e.message ?: "Analysis failed.", loading = false) }
            }
        }
    }
}
