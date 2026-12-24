package com.example.smartemotionjournal.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        DiaryEntry::class,
        DiaryMedia::class,
        DayRecord::class,
        Tag::class,
        Person::class,
        Emotion::class,
        EntryTagCrossRef::class,
        EntryPersonCrossRef::class,
        EntryEmotionCrossRef::class,
        FormTemplate::class,
        TemplateVersion::class,
        GuidedQuestion::class,
        QuestionOption::class,
        GuidedAnswer::class,
        AnswerOptionCrossRef::class,
        UnlockedBadge::class
    ],
    version = 1
)
abstract class SmartEmotionJournalDatabase : RoomDatabase() {
    abstract fun diaryDAO(): DiaryDAO
}
