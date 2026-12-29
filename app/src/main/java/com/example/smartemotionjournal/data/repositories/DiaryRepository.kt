package com.example.smartemotionjournal.data.repositories
import android.content.Context
import android.net.Uri
import com.example.smartemotionjournal.data.database.DayRecord
import com.example.smartemotionjournal.data.database.DiaryDAO
import com.example.smartemotionjournal.data.database.DiaryEntry
import com.example.smartemotionjournal.data.database.DiaryMedia
import com.example.smartemotionjournal.data.database.EntryPersonCrossRef
import com.example.smartemotionjournal.data.database.EntryTagCrossRef
import com.example.smartemotionjournal.data.database.Person
import com.example.smartemotionjournal.data.database.Tag
import com.example.smartemotionjournal.utils.copyPhotoToFiles
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

private const val DEFAULT_TAG_COLOR = "#6750A4"

class DiaryRepository(private val dao: DiaryDAO, private val ctx: Context)
{
    suspend fun saveEntry(entry: DiaryEntry): Long {
        val id = dao.upsertEntry(entry)
        return if (id == -1L) entry.id else id
    }

    suspend fun savePhotos(entryId: Long, photos: List<Uri>): List<Uri> =
        withContext(Dispatchers.IO) {
            val saved = dao.getMedia(entryId)

            // Remove the photos the user deleted
            val removed = saved.filter { Uri.parse(it.uri) !in photos }
            dao.deleteMedia(removed)
            removed.forEach { media -> Uri.parse(media.uri).path?.let { File(it).delete() } }

            // Copy only the new ones
            val savedUris = saved.map { Uri.parse(it.uri) }
            val copies = (photos - savedUris.toSet()).associateWith { copyPhotoToFiles(ctx, it) }
            dao.insertMedia(copies.values.map {
                DiaryMedia(
                    entryId = entryId,
                    uri = it.toString(),
                    createdAt = System.currentTimeMillis()
                )
            })

            photos.map { copies[it] ?: it }
        }

    suspend fun getEntry(id: Long) = dao.getEntry(id)

    suspend fun getDayRating(date: String) = dao.getDayRecord(date)?.dayRating

    suspend fun saveMetadata(
        entry: DiaryEntry,
        dayRating: Int,
        tags: List<String>,
        people: List<String>
    ) {
        val tagRefs = tags.map { EntryTagCrossRef(entry.id, getOrCreateTag(it)) }
        val personRefs = people.map { EntryPersonCrossRef(entry.id, getOrCreatePerson(it)) }
        dao.saveMetadata(entry, DayRecord(entry.entryDate, dayRating), tagRefs, personRefs)
    }

    fun getVisibleTags() = dao.getVisibleTags()

    suspend fun getEntryTags(entryId: Long) = dao.getEntryTags(entryId)

    suspend fun getOrCreateTag(name: String) : Long {
        val tag = dao.getTagByName(name)
        if (tag == null) {
            return dao.upsertTag(Tag(0, name, DEFAULT_TAG_COLOR, false))
        }
        if (tag.isHidden) {
            dao.upsertTag(tag.copy(isHidden = false))
        }
        return tag.tagId
    }

    fun getVisiblePeople() = dao.getVisiblePeople()

    suspend fun getEntryPeople(entryId: Long) = dao.getEntryPeople(entryId)

    suspend fun getOrCreatePerson(name: String) : Long {
        val pers = dao.getPersonByName(name)
        if (pers == null) {
            return dao.upsertPerson(Person(name = name))
        }
        if (pers.isHidden) {
            dao.upsertPerson(pers.copy(isHidden = false))
        }
        return pers.personId
    }
}
