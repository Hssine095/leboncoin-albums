package fr.leboncoin.androidrecruitmenttestapp

import fr.leboncoin.data.network.api.AlbumApiService
import fr.leboncoin.data.network.model.AlbumDto
import fr.leboncoin.data.repository.AlbumRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class AlbumsViewModelTest {

    @Before
    fun setUp() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `emits Success when albums load`() {
        val album = AlbumDto(id = 1, albumId = 1, title = "t", url = "u", thumbnailUrl = "tu")
        val viewModel = AlbumsViewModel(AlbumRepository(FakeApi { listOf(album) }))

        assertEquals(AlbumsUiState.Success(listOf(album)), viewModel.uiState.value)
    }

    @Test
    fun `emits Error when loading fails`() {
        val viewModel = AlbumsViewModel(AlbumRepository(FakeApi { throw IOException() }))

        assertEquals(AlbumsUiState.Error, viewModel.uiState.value)
    }

    private class FakeApi(
        private val result: suspend () -> List<AlbumDto>,
    ) : AlbumApiService {
        override suspend fun getAlbums() = result()
    }
}