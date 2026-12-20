package com.example.smartemotionjournal.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class WeatherCondition { SUNNY, PARTLY_CLOUDY, RAINY, STORMY }

enum class MediaType { PHOTO }

enum class EmotionGroup { POSITIVE, NEUTRAL, DIFFICULT }

enum class QuestionType { TEXT, SINGLE_CHOICE, MULTI_CHOICE }

// Tags, people, emotions

@Entity(indices = [Index(value = ["name"], unique = true)])
data class Tag(
    @PrimaryKey(autoGenerate = true)
    val tagId: Long = 0,

    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val name: String,

    @ColumnInfo
    val colorHex: String,

    @ColumnInfo
    val isHidden: Boolean = false
)

@Entity(indices = [Index(value = ["name"], unique = true)])
data class Person(
    @PrimaryKey(autoGenerate = true)
    val personId: Long = 0,

    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val name: String,

    @ColumnInfo
    val relation: String? = null,

    @ColumnInfo
    val avatarUri: String? = null,

    @ColumnInfo
    val isHidden: Boolean = false
)

@Entity(indices = [Index(value = ["name"], unique = true)])
data class Emotion(
    @PrimaryKey(autoGenerate = true)
    val emotionId: Long = 0,

    @ColumnInfo(collate = ColumnInfo.NOCASE)
    val name: String,

    @ColumnInfo
    val group: EmotionGroup,

    @ColumnInfo
    val isHidden: Boolean = false
)

// Guided writing

@Entity
data class FormTemplate(
    @PrimaryKey(autoGenerate = true)
    val templateId: Long = 0,

    @ColumnInfo
    val name: String,

    @ColumnInfo
    val isArchived: Boolean = false
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = FormTemplate::class,
            parentColumns = ["templateId"],
            childColumns = ["templateId"]
        )
    ],
    indices = [Index(value = ["templateId", "versionNumber"], unique = true)]
)
data class TemplateVersion(
    @PrimaryKey(autoGenerate = true)
    val versionId: Long = 0,

    @ColumnInfo
    val templateId: Long,

    @ColumnInfo
    val versionNumber: Int,

    @ColumnInfo
    val createdAt: Long
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = TemplateVersion::class,
            parentColumns = ["versionId"],
            childColumns = ["versionId"]
        )
    ],
    indices = [Index("versionId")]
)
data class GuidedQuestion(
    @PrimaryKey(autoGenerate = true)
    val questionId: Long = 0,

    @ColumnInfo
    val versionId: Long,

    @ColumnInfo
    val type: QuestionType,

    @ColumnInfo
    val title: String,

    @ColumnInfo
    val prompt: String,

    @ColumnInfo
    val orderIndex: Int
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = GuidedQuestion::class,
            parentColumns = ["questionId"],
            childColumns = ["questionId"]
        )
    ],
    indices = [Index("questionId")]
)
data class QuestionOption(
    @PrimaryKey(autoGenerate = true)
    val optionId: Long = 0,

    @ColumnInfo
    val questionId: Long,

    @ColumnInfo
    val label: String,

    @ColumnInfo
    val orderIndex: Int
)

// Diary entries

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = TemplateVersion::class,
            parentColumns = ["versionId"],
            childColumns = ["templateVersionId"]
        )
    ],
    indices = [
        Index("entryDate"),
        Index("moodRating"),
        Index("isFavorite"),
        Index("templateVersionId")
    ]
)
data class DiaryEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo
    val entryDate: String,

    @ColumnInfo
    val createdAt: Long,

    @ColumnInfo
    val title: String,

    @ColumnInfo
    val content: String?,

    @ColumnInfo
    val templateVersionId: Long? = null,

    @ColumnInfo
    val wakeTime: String? = null,

    @ColumnInfo
    val sleepHours: Float? = null,

    @ColumnInfo
    val moodRating: Int? = null,

    @ColumnInfo
    val weatherTemp: Double? = null,

    @ColumnInfo
    val weatherCondition: WeatherCondition? = null,

    @ColumnInfo
    val stepCount: Int? = null,

    @ColumnInfo
    val latitude: Double? = null,

    @ColumnInfo
    val longitude: Double? = null,

    @ColumnInfo
    val locationName: String? = null,

    @ColumnInfo
    val isFavorite: Boolean = false
)

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("entryId")]
)
data class DiaryMedia(
    @PrimaryKey(autoGenerate = true)
    val mediaId: Long = 0,

    @ColumnInfo
    val entryId: Long,

    @ColumnInfo
    val type: MediaType = MediaType.PHOTO,

    @ColumnInfo
    val uri: String,

    @ColumnInfo
    val createdAt: Long
)

@Entity
data class DayRecord(
    @PrimaryKey
    val date: String,

    @ColumnInfo
    val dayRating: Int
)

// Links between entries and tags, people, emotions

@Entity(
    primaryKeys = ["entryId", "tagId"],
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Tag::class,
            parentColumns = ["tagId"],
            childColumns = ["tagId"]
        )
    ],
    indices = [Index("tagId")]
)
data class EntryTagCrossRef(
    val entryId: Long,
    val tagId: Long
)

@Entity(
    primaryKeys = ["entryId", "personId"],
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Person::class,
            parentColumns = ["personId"],
            childColumns = ["personId"]
        )
    ],
    indices = [Index("personId")]
)
data class EntryPersonCrossRef(
    val entryId: Long,
    val personId: Long
)

@Entity(
    primaryKeys = ["entryId", "emotionId"],
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = Emotion::class,
            parentColumns = ["emotionId"],
            childColumns = ["emotionId"]
        )
    ],
    indices = [Index("emotionId")]
)
data class EntryEmotionCrossRef(
    val entryId: Long,
    val emotionId: Long
)

// Guided answers

@Entity(
    foreignKeys = [
        ForeignKey(
            entity = DiaryEntry::class,
            parentColumns = ["id"],
            childColumns = ["entryId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = GuidedQuestion::class,
            parentColumns = ["questionId"],
            childColumns = ["questionId"]
        )
    ],
    indices = [
        Index(value = ["entryId", "questionId"], unique = true),
        Index("questionId")
    ]
)
data class GuidedAnswer(
    @PrimaryKey(autoGenerate = true)
    val answerId: Long = 0,

    @ColumnInfo
    val entryId: Long,

    @ColumnInfo
    val questionId: Long,

    @ColumnInfo
    val textValue: String? = null
)

@Entity(
    primaryKeys = ["answerId", "optionId"],
    foreignKeys = [
        ForeignKey(
            entity = GuidedAnswer::class,
            parentColumns = ["answerId"],
            childColumns = ["answerId"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = QuestionOption::class,
            parentColumns = ["optionId"],
            childColumns = ["optionId"]
        )
    ],
    indices = [Index("optionId")]
)
data class AnswerOptionCrossRef(
    val answerId: Long,
    val optionId: Long
)

// Gamification

@Entity
data class UnlockedBadge(
    @PrimaryKey
    val badgeId: String,

    @ColumnInfo
    val unlockedAt: Long
)
