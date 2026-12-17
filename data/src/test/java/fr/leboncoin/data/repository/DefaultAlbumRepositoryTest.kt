package fr.leboncoin.data.repository

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import fr.leboncoin.data.local.AlbumDatabase
import fr.leboncoin.data.model.Album
import fr.leboncoin.data.network.api.AlbumApiService
import fr.leboncoin.data.network.model.AlbumDto
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.IOException

@RunWith(RobolectricTestRunner::class)
class DefaultAlbumRepositoryTest {

    private val api = FakeApi()
    private lateinit var database: AlbumDatabase
    private lateinit var repository: DefaultAlbumRepository

    @Before
    fun setUp() {
        database = Room.inMemoryDatabaseBuilder(
            ApplicationProvider.getApplicationContext(),
            AlbumDatabase::class.java,
        ).build()
        repository = DefaultAlbumRepository(api, database.albumDao())
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `refresh saves the albums from the api`() = runTest {
        api.albums = listOf(dto(1), dto(2))

        repository.refresh()

        assertEquals(
            listOf(
                Album(id = 1, albumId = 1, title = "title 1", url = "url 1", thumbnailUrl = "thumb 1"),
                Album(id = 2, albumId = 1, title = "title 2", url = "url 2", thumbnailUrl = "thumb 2"),
            ),
            repository.albums.first(),
        )
    }

    @Test
    fun `refresh removes albums the api no longer returns`() = runTest {
        api.albums = listOf(dto(1), dto(2))
        repository.refresh()

        api.albums = listOf(dto(2))
        repository.refresh()

        assertEquals(listOf(2), repository.albums.first().map { it.id })
    }

    @Test
    fun `failed refresh keeps the saved albums`() = runTest {
        api.albums = listOf(dto(1))
        repository.refresh()

        api.error = IOException()
        runCatching { repository.refresh() }

        assertEquals(listOf(1), repository.albums.first().map { it.id })
    }

    @Test
    fun `favorites are kept after a refresh`() = runTest {
        api.albums = listOf(dto(1), dto(2))
        repository.refresh()
        repository.setFavorite(1, isFavorite = true)

        repository.refresh()

        assertTrue(repository.album(1).first()!!.isFavorite)
        assertFalse(repository.album(2).first()!!.isFavorite)
    }

    @Test
    fun `favorite can be removed`() = runTest {
        api.albums = listOf(dto(1))
        repository.refresh()
        repository.setFavorite(1, isFavorite = true)

        repository.setFavorite(1, isFavorite = false)

        assertFalse(repository.album(1).first()!!.isFavorite)
    }

    private class FakeApi : AlbumApiService {
        var albums: List<AlbumDto> = emptyList()
        var error: Exception? = null

        override suspend fun getAlbums(): List<AlbumDto> {
            error?.let { throw it }
            return albums
        }
    }

    private fun dto(id: Int) = AlbumDto(
        id = id,
        albumId = 1,
        title = "title $id",
        url = "url $id",
        thumbnailUrl = "thumb $id",
    )
}