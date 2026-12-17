package fr.leboncoin.data.repository

import fr.leboncoin.data.local.AlbumDao
import fr.leboncoin.data.local.FavoriteEntity
import fr.leboncoin.data.model.Album
import fr.leboncoin.data.network.api.AlbumApiService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultAlbumRepository @Inject constructor(
    private val albumApiService: AlbumApiService,
    private val albumDao: AlbumDao,
) : AlbumRepository {

    override val albums: Flow<List<Album>> =
        albumDao.observeAll().map { entities -> entities.map { it.toAlbum() } }

    override suspend fun refresh() {
        val remote = albumApiService.getAlbums()
        albumDao.replaceAll(remote.map { it.toEntity() })
    }

    override fun album(id: Int): Flow<Album?> =
        albumDao.observeById(id).map { it?.toAlbum() }

    override suspend fun setFavorite(id: Int, isFavorite: Boolean) {
        if (isFavorite) {
            albumDao.addFavorite(FavoriteEntity(id))
        } else {
            albumDao.removeFavorite(id)
        }
    }
}