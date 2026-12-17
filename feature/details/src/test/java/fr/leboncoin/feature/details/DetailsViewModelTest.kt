package fr.leboncoin.feature.details

import androidx.lifecycle.SavedStateHandle
import fr.leboncoin.data.model.Album
import fr.leboncoin.data.repository.AlbumRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelTest {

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
    fun `shows the album from the route id`() = runTest {
        val repository = FakeRepository(listOf(album, album.copy(id = 2)))
        val viewModel = DetailsViewModel(SavedStateHandle(mapOf("albumId" to 1)), repository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.album.collect() }

        assertEquals(album, viewModel.album.value)
    }

    @Test
    fun `toggles the favorite`() = runTest {
        val viewModel =
            DetailsViewModel(SavedStateHandle(mapOf("albumId" to 1)), FakeRepository(listOf(album)))
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { viewModel.album.collect() }

        viewModel.toggleFavorite()

        assertTrue(viewModel.album.value!!.isFavorite)
    }

    private class FakeRepository(saved: List<Album>) : AlbumRepository {
        override val albums = MutableStateFlow(saved)
        override fun album(id: Int) = albums.map { list -> list.find { it.id == id } }
        override suspend fun refresh() = Unit
        override suspend fun setFavorite(id: Int, isFavorite: Boolean) {
            albums.value = albums.value.map { if (it.id == id) it.copy(isFavorite = isFavorite) else it }
        }
    }
}