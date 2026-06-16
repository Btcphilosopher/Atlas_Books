package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class BookFormat {
    PHYSICAL, EBOOK, AUDIOBOOK
}

@Entity(tableName = "books")
data class BookEntity(
    @PrimaryKey val id: String,
    val title: String,
    val author: String,
    val genre: String,
    val description: String,
    val coverResName: String, // e.g. "img_cover_1"
    val price: Double,
    val format: String, // String representation of BookFormat
    val rating: Double,
    val isFavorite: Boolean = false,
    val isOwned: Boolean = false,
    val progressPercent: Int = 0,
    val lastReadTimestamp: Long = 0L,
    val narrator: String? = null,
    val audioDuration: String? = null,
    val chapterContentHtml: String = "", // content sample for e-book reader
    val awards: String? = null,
    val publicationDetails: String? = null
)

@Entity(tableName = "book_notes")
data class BookNoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val bookId: String,
    val bookTitle: String,
    val chapterTitle: String,
    val noteContent: String,
    val highlightedText: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "book_club_messages")
data class BookClubMessageEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val clubId: String, // "general", "classics", "tech", "philosophy"
    val senderName: String,
    val senderAvatarResName: String,
    val messageContent: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "author_articles")
data class AuthorArticleEntity(
    @PrimaryKey val id: String,
    val title: String,
    val authorName: String,
    val category: String, // "essay", "review", "interview"
    val summary: String,
    val fullContent: String,
    val publishedDate: String,
    val articleImageResName: String
)

@Entity(tableName = "author_events")
data class AuthorEventEntity(
    @PrimaryKey val id: String,
    val title: String,
    val authorName: String,
    val eventType: String, // "talk", "launch", "festival", "lecture"
    val description: String,
    val date: String,
    val time: String,
    val location: String, // e.g. "The British Library" or "Online"
    val isReserved: Boolean = false,
    val capacity: Int = 100,
    val enrolledCount: Int = 45
)
