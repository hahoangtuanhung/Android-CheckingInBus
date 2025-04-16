package com.devapp.xgame.presentation.screen.main.ghibli.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface ImageDao {
    @Insert
    suspend fun insert(image: ImageEntity)

    @Query("SELECT * FROM images ORDER BY timestamp DESC")
    suspend fun getAll(): List<ImageEntity>

    @Query("DELETE FROM images WHERE id = :imageId")
    suspend fun deleteById(imageId: Int)
}