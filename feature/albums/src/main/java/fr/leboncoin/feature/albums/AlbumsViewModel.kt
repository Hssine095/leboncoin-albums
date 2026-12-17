package fr.leboncoin.feature.albums

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import fr.leboncoin.data.model.Album
import fr.leboncoin.data.repository.AlbumRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface AlbumsUiState {
    data object Loading : AlbumsUiState
    data class Success(
        val albums: List<Album>,
        val isOffline: Boolean = false,
        val showFavoritesOnly: Boolean = false,
    ) : AlbumsUiState
    data object Error : AlbumsUiState
}

private enum class RefreshState { Refreshing, Failed, Done }

@HiltViewModel
class AlbumsViewModel @Inject constructor(
    private val repository: AlbumRepository,
) : ViewModel() {

    private val refreshState = MutableStateFlow(RefreshState.Refreshing)

    val uiState: StateFlow<AlbumsUiState> =
        combine(repository.albums, refreshState) { albums, refresh ->
            when {
                albums.isNotEmpty() -> AlbumsUiState.Success(
                    albums = albums,
                    isOffline = refresh == RefreshState.Failed,
                )
                refresh == RefreshState.Refreshing -> AlbumsUiState.Loading
                refresh == RefreshState.Failed -> AlbumsUiState.Error
                else -> AlbumsUiState.Success(emptyList())
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AlbumsUiState.Loading)

    init {
        refresh()
    }

    fun refresh() {
        refreshState.value = RefreshState.Refreshing
        viewModelScope.launch {
            refreshState.value = try {
                repository.refresh()
                RefreshState.Done
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                RefreshState.Failed
            }
        }
    }

    fun toggleFavorite(album: Album) {
        viewModelScope.launch {
            repository.setFavorite(album.id, !album.isFavorite)
        }
    }
}