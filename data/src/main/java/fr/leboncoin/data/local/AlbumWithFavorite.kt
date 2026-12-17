package fr.leboncoin.data.local

import androidx.room.Embedded

data class AlbumWithFavorite(
    @Embedded val album: AlbumEntity,
    val isFavorite: Boolean,
)