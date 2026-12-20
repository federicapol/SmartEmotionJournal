package com.example.smartemotionjournal.data.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class EmotionGroup { POSITIVE, NEUTRAL, DIFFICULT }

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
