package fr.leboncoin.data.repository

import fr.leboncoin.data.local.AlbumEntity
import fr.leboncoin.data.local.AlbumWithFavorite
import fr.leboncoin.data.model.Album
import fr.leboncoin.data.network.model.AlbumDto

internal fun AlbumDto.toEntity() = AlbumEntity(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)

internal fun AlbumWithFavorite.toAlbum() = Album(
    id = album.id,
    albumId = album.albumId,
    title = album.title,
    url = album.url,
    thumbnailUrl = album.thumbnailUrl,
    isFavorite = isFavorite,
)