package com.example.smartemotionjournal.data.repositories

import com.example.smartemotionjournal.data.database.DiaryDAO
import com.example.smartemotionjournal.data.database.DiaryEntry

class DiaryRepository(
    private val dao: DiaryDAO
) {
    suspend fun saveEntry(entry: DiaryEntry): Long {
        val id = dao.upsertEntry(entry)
        return if (id == -1L) entry.id else id
    }
}
