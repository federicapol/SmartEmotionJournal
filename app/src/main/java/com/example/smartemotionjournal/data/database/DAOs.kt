package com.example.smartemotionjournal.data.database

import androidx.room.Dao
import androidx.room.Upsert

@Dao
interface DiaryDAO {
    // Returns the new id when it inserts, -1 when it updates an existing entry
    @Upsert
    suspend fun upsertEntry(entry: DiaryEntry): Long
}
