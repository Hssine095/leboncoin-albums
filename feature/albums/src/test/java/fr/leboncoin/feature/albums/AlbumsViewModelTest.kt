package fr.leboncoin.feature.albums

import fr.leboncoin.data.model.Album
import fr.leboncoin.data.repository.AlbumRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException
import kotlinx.coroutines.flow.map

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumsViewModelTest {

    private val album = Album(id = 1, albumId = 1, title = "t", url = "u", thumbnailUrl = "tu")

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `shows albums after refresh`() = runTest {
        val viewModel = AlbumsViewModel(FakeRepository { listOf(album) })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertEquals(AlbumsUiState.Success(listOf(album)), viewModel.uiState.value)
    }

    @Test
    fun `shows error when refresh fails and nothing is saved`() = runTest {
        val viewModel = AlbumsViewModel(FakeRepository { throw IOException() })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertEquals(AlbumsUiState.Error, viewModel.uiState.value)
    }

    @Test
    fun `keeps saved albums when refresh fails`() = runTest {
        val viewModel = AlbumsViewModel(FakeRepository(saved = listOf(album)) { throw IOException() })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        assertEquals(AlbumsUiState.Success(listOf(album), isOffline = true), viewModel.uiState.value)
    }

    @Test
    fun `toggling a favorite updates the list`() = runTest {
        val viewModel = AlbumsViewModel(FakeRepository { listOf(album) })
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.uiState.collect() }

        viewModel.toggleFavorite(album)

        assertEquals(AlbumsUiState.Success(listOf(album.copy(isFavorite = true))), viewModel.uiState.value)
    }

    private class FakeRepository(
        saved: List<Album> = emptyList(),
        private val remote: suspend () -> List<Album>,
    ) : AlbumRepository {
        override val albums = MutableStateFlow(saved)
        override suspend fun refresh() {
            albums.value = remote()
        }
        override fun album(id: Int) = albums.map { list -> list.find { it.id == id } }
        override suspend fun setFavorite(id: Int, isFavorite: Boolean) {
            albums.value = albums.value.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it }
        }
    }
}