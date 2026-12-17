package fr.leboncoin.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface AlbumDao {

    @Query(
        """
        SELECT albums.*, favorites.id IS NOT NULL AS isFavorite
        FROM albums
        LEFT JOIN favorites ON favorites.id = albums.id
        ORDER BY albums.id
        """
    )
    fun observeAll(): Flow<List<AlbumWithFavorite>>

    @Query(
        """
        SELECT albums.*, favorites.id IS NOT NULL AS isFavorite
        FROM albums
        LEFT JOIN favorites ON favorites.id = albums.id
        WHERE albums.id = :id
        """
    )
    fun observeById(id: Int): Flow<AlbumWithFavorite?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(albums: List<AlbumEntity>)

    @Query("DELETE FROM albums")
    suspend fun deleteAll()

    @Transaction
    suspend fun replaceAll(albums: List<AlbumEntity>) {
        deleteAll()
        insertAll(albums)
    }

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE id = :id")
    suspend fun removeFavorite(id: Int)
}