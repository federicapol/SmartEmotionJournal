package com.example.smartemotionjournal.data.database

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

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

    // Tags
    // Most used first
    @Query(
        "SELECT t.* FROM Tag t LEFT JOIN EntryTagCrossRef r ON r.tagId = t.tagId " +
            "WHERE t.isHidden = 0 GROUP BY t.tagId ORDER BY COUNT(r.entryId) DESC, t.name"
    )
    fun getVisibleTags(): Flow<List<Tag>>

    @Query("SELECT t.* FROM Tag t JOIN EntryTagCrossRef r ON r.tagId = t.tagId WHERE r.entryId = :entryId ORDER BY t.name")
    suspend fun getEntryTags(entryId: Long): List<Tag>

    @Query("SELECT * FROM Tag WHERE name = :name")
    suspend fun getTagByName(name: String): Tag?

    @Upsert
    suspend fun upsertTag(tag: Tag): Long

    @Query("DELETE FROM EntryTagCrossRef WHERE entryId = :entryId")
    suspend fun deleteEntryTags(entryId: Long)

    @Insert
    suspend fun insertEntryTags(refs: List<EntryTagCrossRef>)

    // All or nothing: a crash halfway must not lose the old tags
    @Transaction
    suspend fun saveMetadata(entry: DiaryEntry, day: DayRecord, tags: List<EntryTagCrossRef>) {
        upsertEntry(entry)
        upsertDayRecord(day)
        deleteEntryTags(entry.id)
        insertEntryTags(tags)
    }
}
