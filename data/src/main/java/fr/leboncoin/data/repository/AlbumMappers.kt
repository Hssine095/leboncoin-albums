package fr.leboncoin.data.repository

import fr.leboncoin.data.local.AlbumEntity
import fr.leboncoin.data.model.Album
import fr.leboncoin.data.network.model.AlbumDto

internal fun AlbumDto.toEntity() = AlbumEntity(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)

internal fun AlbumEntity.toAlbum() = Album(
    id = id,
    albumId = albumId,
    title = title,
    url = url,
    thumbnailUrl = thumbnailUrl,
)