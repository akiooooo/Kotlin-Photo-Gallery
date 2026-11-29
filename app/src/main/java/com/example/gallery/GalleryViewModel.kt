package com.example.gallery

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch
import org.json.JSONException
import java.io.IOException

data class GalleryState(
    val photos: List<Photo> = emptyList(),
    val loading: Boolean = false,
    val error: Boolean = false,
    val endReached: Boolean = false
)

class GalleryViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = PhotoRepository(application)
    private var nextPage = 1
    var state by mutableStateOf(GalleryState())
        private set

    init {
        loadPage()
    }

    fun loadPage() {
        if (state.loading || state.endReached) return
        state = state.copy(loading = true, error = false)
        viewModelScope.launch {
            try {
                val page = repository.getPage(nextPage)
                // после ошибки повторяем запрос с тем же номером страницы
                nextPage++
                state = GalleryState(
                    photos = state.photos + page,
                    endReached = page.size < repository.pageSize
                )
            } catch (e: IOException) {
                state = state.copy(loading = false, error = true)
            } catch (e: JSONException) {
                state = state.copy(loading = false, error = true)
            }
        }
    }
}
