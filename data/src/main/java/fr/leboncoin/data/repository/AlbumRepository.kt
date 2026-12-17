package fr.leboncoin.data.repository

import fr.leboncoin.data.model.Album
import kotlinx.coroutines.flow.Flow

interface AlbumRepository {
    val albums: Flow<List<Album>>
    suspend fun refresh()

    fun album(id: Int): Flow<Album?>

    suspend fun setFavorite(id: Int, isFavorite: Boolean)
}