package com.example.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface BookDao {

    // --- Book Operations ---
    @Query("SELECT * FROM books")
    fun getAllBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE id = :bookId")
    fun getBookById(bookId: String): Flow<BookEntity?>

    @Query("SELECT * FROM books WHERE id = :bookId")
    suspend fun getBookByIdSync(bookId: String): BookEntity?

    @Query("SELECT * FROM books WHERE isOwned = 1")
    fun getOwnedBooks(): Flow<List<BookEntity>>

    @Query("SELECT * FROM books WHERE isFavorite = 1")
    fun getFavoriteBooks(): Flow<List<BookEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBooks(books: List<BookEntity>)

    @Update
    suspend fun updateBook(book: BookEntity)

    @Query("UPDATE books SET isFavorite = :isFavorite WHERE id = :bookId")
    suspend fun setFavorite(bookId: String, isFavorite: Boolean)

    @Query("UPDATE books SET isOwned = :isOwned WHERE id = :bookId")
    suspend fun setOwned(bookId: String, isOwned: Boolean)

    @Query("UPDATE books SET progressPercent = :progress, lastReadTimestamp = :timestamp WHERE id = :bookId")
    suspend fun updateReadingProgress(bookId: String, progress: Int, timestamp: Long)

    // --- Note Operations ---
    @Query("SELECT * FROM book_notes WHERE bookId = :bookId ORDER BY timestamp DESC")
    fun getNotesForBook(bookId: String): Flow<List<BookNoteEntity>>

    @Query("SELECT * FROM book_notes ORDER BY timestamp DESC")
    fun getAllNotes(): Flow<List<BookNoteEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: BookNoteEntity)

    @Query("DELETE FROM book_notes WHERE id = :noteId")
    suspend fun deleteNote(noteId: Int)

    // --- Book Club Operations ---
    @Query("SELECT * FROM book_club_messages WHERE clubId = :clubId ORDER BY timestamp ASC")
    fun getMessagesForClub(clubId: String): Flow<List<BookClubMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertClubMessage(message: BookClubMessageEntity)

    // --- Journal / Article Operations ---
    @Query("SELECT * FROM author_articles ORDER BY id DESC")
    fun getAllArticles(): Flow<List<AuthorArticleEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertArticles(articles: List<AuthorArticleEntity>)

    // --- Event Operations ---
    @Query("SELECT * FROM author_events ORDER BY date ASC")
    fun getAllEvents(): Flow<List<AuthorEventEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<AuthorEventEntity>)

    @Query("UPDATE author_events SET isReserved = :isReserved, enrolledCount = enrolledCount + :diff WHERE id = :eventId")
    suspend fun updateEventReservation(eventId: String, isReserved: Boolean, diff: Int)
}
