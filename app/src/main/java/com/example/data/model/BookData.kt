package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class ContentType {
    COVER_TITLE,
    CHAPTER_TITLE,
    SUBTITLE,
    SECTION_HEADER,
    PARAGRAPH,
    QURAN_VERSE,
    HADITH,
    DEDICATION,
    CONCLUSION,
    AUTHOR_NOTE
}

data class ContentBlock(
    val type: ContentType,
    val text: String,
    val reference: String? = null,
    val highlightText: String? = null,
    val explanation: String? = null
)

data class BookPage(
    val pageNumber: Int,
    val title: String,
    val subtitle: String? = null,
    val chapter: String,
    val chapterIndex: Int,
    val blocks: List<ContentBlock>,
    val tags: List<String> = emptyList()
)

data class QuranVerse(
    val id: Int,
    val text: String,
    val surah: String,
    val ayahNumber: String,
    val topic: String,
    val pageNumber: Int,
    val reflection: String
)

data class HadithItem(
    val id: Int,
    val text: String,
    val narrator: String,
    val source: String,
    val topic: String,
    val pageNumber: Int,
    val reflection: String
)

data class RizqKey(
    val id: Int,
    val title: String,
    val arabicTitle: String,
    val description: String,
    val iconName: String,
    val quranProof: String,
    val surahReference: String,
    val practicalTip: String,
    val dhikrSuggested: String,
    val targetDhikrCount: Int = 100
)

@Entity(tableName = "bookmarks")
data class BookmarkEntity(
    @PrimaryKey val pageNumber: Int,
    val pageTitle: String,
    val snippet: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val id: String,
    val type: String, // "VERSE" or "HADITH"
    val text: String,
    val reference: String,
    val pageNumber: Int,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "tasbeeh_records")
data class TasbeehRecord(
    @PrimaryKey val dhikrId: String,
    val dhikrText: String,
    val currentCount: Int,
    val totalCount: Int,
    val targetCount: Int,
    val lastUpdated: Long = System.currentTimeMillis()
)
