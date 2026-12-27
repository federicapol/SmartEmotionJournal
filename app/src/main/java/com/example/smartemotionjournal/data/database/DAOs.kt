package com.example.smartemotionjournal.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface DiaryDAO {
    // Returns the new id when it inserts, -1 when it updates an existing entry
    @Upsert
    suspend fun upsertEntry(entry: DiaryEntry): Long

    @Query("SELECT * FROM DiaryMedia WHERE entryId = :entryId")
    suspend fun getMedia(entryId: Long): List<DiaryMedia>

    @Insert
    suspend fun insertMedia(media: List<DiaryMedia>)

    @Delete
    suspend fun deleteMedia(media: List<DiaryMedia>)
}
