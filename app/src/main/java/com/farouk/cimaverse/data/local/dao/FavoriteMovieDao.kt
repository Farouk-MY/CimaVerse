package com.farouk.cimaverse.data.local.dao

import androidx.room.*
import com.farouk.cimaverse.data.local.entity.FavoriteMovie
import kotlinx.coroutines.flow.Flow

@Dao
interface FavoriteMovieDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(movie: FavoriteMovie)

    @Delete
    suspend fun deleteFavorite(movie: FavoriteMovie)

    @Query("DELETE FROM favorite_movies WHERE movieId = :movieId AND userId = :userId")
    suspend fun deleteFavoriteById(movieId: Int, userId: Int)

    @Query("SELECT * FROM favorite_movies WHERE userId = :userId ORDER BY addedAt DESC")
    fun getFavoritesByUser(userId: Int): Flow<List<FavoriteMovie>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorite_movies WHERE movieId = :movieId AND userId = :userId)")
    suspend fun isFavorite(movieId: Int, userId: Int): Boolean

    @Query("DELETE FROM favorite_movies WHERE userId = :userId")
    suspend fun deleteAllFavoritesByUser(userId: Int)
}