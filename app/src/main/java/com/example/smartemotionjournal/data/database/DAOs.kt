package com.example.smartemotionjournal.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert

@Dao
interface DiaryDAO {
    // Editor
    // new id when it inserts| -1 when update an existing entry
    @Upsert
    suspend fun upsertEntry(entry: DiaryEntry): Long

    @Query("SELECT * FROM DiaryMedia WHERE entryId = :entryId")
    suspend fun getMedia(entryId: Long): List<DiaryMedia>

    @Insert
    suspend fun insertMedia(media: List<DiaryMedia>)

    @Delete
    suspend fun deleteMedia(media: List<DiaryMedia>)

    // Metadata
    @Query("SELECT * FROM DiaryEntry WHERE id = :id")
    suspend fun getEntry(id: Long): DiaryEntry?

    @Query("SELECT * FROM DayRecord WHERE date = :date")
    suspend fun getDayRecord(date: String): DayRecord?

    @Upsert
    suspend fun upsertDayRecord(record: DayRecord)
}
