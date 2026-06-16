package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.gemini.GeminiClient
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BookViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: BookRepository

    init {
        val database = AppDatabase.getDatabase(application)
        repository = BookRepository(database.bookDao())
        
        // Seed database with beautiful curated collections if empty
        viewModelScope.launch {
            repository.seedDatabaseIfEmpty()
        }
    }

    // --- State Streams ---
    val books: StateFlow<List<BookEntity>> = repository.allBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ownedBooks: StateFlow<List<BookEntity>> = repository.ownedBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteBooks: StateFlow<List<BookEntity>> = repository.favoriteBooks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allNotes: StateFlow<List<BookNoteEntity>> = repository.allNotes
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val articles: StateFlow<List<AuthorArticleEntity>> = repository.allArticles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val events: StateFlow<List<AuthorEventEntity>> = repository.allEvents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Navigation & UI View States ---
    private val _activeScreen = MutableStateFlow("home") // home, bookstore, reader, player, library, tracker, clubs, events, journal, AI_librarian, membership, research
    val activeScreen: StateFlow<String> = _activeScreen.asStateFlow()

    private val _selectedBookId = MutableStateFlow<String?>(null)
    val selectedBookId: StateFlow<String?> = _selectedBookId.asStateFlow()

    private val _selectedArticleId = MutableStateFlow<String?>(null)
    val selectedArticleId: StateFlow<String?> = _selectedArticleId.asStateFlow()

    val selectedBook: StateFlow<BookEntity?> = _selectedBookId
        .flatMapLatest { id ->
            if (id != null) repository.getBookById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Digital Reader States ---
    private val _currentReaderBookId = MutableStateFlow<String?>(null)
    val currentReaderBookId: StateFlow<String?> = _currentReaderBookId.asStateFlow()

    val currentReaderBook: StateFlow<BookEntity?> = _currentReaderBookId
        .flatMapLatest { id ->
            if (id != null) repository.getBookById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _readerFontSize = MutableStateFlow(16) // Sp
    val readerFontSize: StateFlow<Int> = _readerFontSize.asStateFlow()

    private val _readerTheme = MutableStateFlow("cream") // cream, sepia, dark
    val readerTheme: StateFlow<String> = _readerTheme.asStateFlow()

    // --- Audiobook Player States ---
    private val _currentAudiobookId = MutableStateFlow<String?>(null)
    val currentAudiobookId: StateFlow<String?> = _currentAudiobookId.asStateFlow()

    val currentAudiobook: StateFlow<BookEntity?> = _currentAudiobookId
        .flatMapLatest { id ->
            if (id != null) repository.getBookById(id) else flowOf(null)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _isAudioPlaying = MutableStateFlow(false)
    val isAudioPlaying: StateFlow<Boolean> = _isAudioPlaying.asStateFlow()

    private val _audioPlaybackSpeed = MutableStateFlow(1.0f) // 0.75f, 1.0f, 1.25f, 1.5f, 2.0f
    val audioPlaybackSpeed: StateFlow<Float> = _audioPlaybackSpeed.asStateFlow()

    private val _audioProgress = MutableStateFlow(0.12f) // percent played
    val audioProgress: StateFlow<Float> = _audioProgress.asStateFlow()

    private val _sleepTimerMinutes = MutableStateFlow(0) // 0 means Off, or 15, 30, 60
    val sleepTimerMinutes: StateFlow<Int> = _sleepTimerMinutes.asStateFlow()

    // --- Book Clubs States ---
    private val _selectedClubId = MutableStateFlow("philosophy") // philosophy, classics, tech, economics
    val selectedClubId: StateFlow<String> = _selectedClubId.asStateFlow()

    val clubMessages: StateFlow<List<BookClubMessageEntity>> = _selectedClubId
        .flatMapLatest { clubId -> repository.getMessagesForClub(clubId) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- AI Librarian States ---
    private val _aiResponse = MutableStateFlow<String?>(null)
    val aiResponse: StateFlow<String?> = _aiResponse.asStateFlow()

    private val _aiLoading = MutableStateFlow(false)
    val aiLoading: StateFlow<Boolean> = _aiLoading.asStateFlow()

    private val _aiQueryInput = MutableStateFlow("")
    val aiQueryInput: StateFlow<String> = _aiQueryInput.asStateFlow()

    // --- Academic Citations Mode ---
    private val _citationFormat = MutableStateFlow("Oxford Harvard") // Oxford Harvard, Chicago, APA, MLA
    val citationFormat: StateFlow<String> = _citationFormat.asStateFlow()

    // --- Membership state ---
    private val _atlasMembershipLevel = MutableStateFlow("Guest of the Library") // Guest, Atlas Society Member
    val atlasMembershipLevel: StateFlow<String> = _atlasMembershipLevel.asStateFlow()

    // --- Operations ---

    fun navigateTo(screen: String) {
        _activeScreen.value = screen
    }

    fun selectBook(bookId: String?) {
        _selectedBookId.value = bookId
        if (bookId != null) {
            _activeScreen.value = "book_detail"
        }
    }

    fun selectArticle(articleId: String?) {
        _selectedArticleId.value = articleId
        if (articleId != null) {
            _activeScreen.value = "article_detail"
        }
    }

    val selectedArticle: StateFlow<AuthorArticleEntity?> = _selectedArticleId
        .flatMapLatest { id ->
            if (id != null) {
                articles.map { list -> list.find { it.id == id } }
            } else {
                flowOf(null)
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    fun toggleFavorite(bookId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            repository.toggleFavorite(bookId, isFavorite)
        }
    }

    fun purchaseOrBorrowBook(bookId: String) {
        viewModelScope.launch {
            repository.purchaseBook(bookId)
        }
    }

    fun openInReader(bookId: String) {
        _currentReaderBookId.value = bookId
        _activeScreen.value = "reader"
    }

    fun openInAudioPlayer(bookId: String) {
        _currentAudiobookId.value = bookId
        _isAudioPlaying.value = true
        _activeScreen.value = "player"
    }

    fun setReaderFontSize(size: Int) {
        _readerFontSize.value = size.coerceIn(12, 30)
    }

    fun setReaderTheme(theme: String) {
        _readerTheme.value = theme
    }

    // --- Audiobook controls ---
    fun toggleAudioPlaying() {
        _isAudioPlaying.value = !_isAudioPlaying.value
    }

    fun setAudioPlaybackSpeed(speed: Float) {
        _audioPlaybackSpeed.value = speed
    }

    fun setAudioProgress(progress: Float) {
        _audioProgress.value = progress.coerceIn(0f, 1f)
    }

    fun setSleepTimer(minutes: Int) {
        _sleepTimerMinutes.value = minutes
    }

    // --- Local Notes/Study System ---
    fun saveReaderNote(chapterTitle: String, noteContent: String, highlight: String?) {
        val currentBook = currentReaderBook.value ?: return
        viewModelScope.launch {
            repository.addNote(
                bookId = currentBook.id,
                bookTitle = currentBook.title,
                chapterTitle = chapterTitle,
                noteContent = noteContent,
                highlightedText = highlight
            )
        }
    }

    fun saveDirectNote(bookId: String, bookTitle: String, chapterTitle: String, noteContent: String) {
        viewModelScope.launch {
            repository.addNote(
                bookId = bookId,
                bookTitle = bookTitle,
                chapterTitle = chapterTitle,
                noteContent = noteContent,
                highlightedText = null
            )
        }
    }

    fun deleteStudyNote(noteId: Int) {
        viewModelScope.launch {
            repository.deleteNote(noteId)
        }
    }

    // --- Book Clubs operations ---
    fun setClub(clubId: String) {
        _selectedClubId.value = clubId
    }

    fun postClubChat(userName: String, message: String) {
        if (message.isBlank()) return
        viewModelScope.launch {
            repository.sendClubMessage(
                clubId = _selectedClubId.value,
                senderName = userName,
                avatarResName = "avatar_user",
                messageContent = message
            )
        }
    }

    // --- Author Events operations ---
    fun registerForEvent(eventId: String, reserve: Boolean) {
        viewModelScope.launch {
            repository.toggleEventReservation(eventId, reserve)
        }
    }

    // --- AI Librarian Recommendations ---
    fun updateAiQuery(query: String) {
        _aiQueryInput.value = query
    }

    fun askAiLibrarian(customQuery: String? = null) {
        val query = customQuery ?: _aiQueryInput.value
        if (query.isBlank()) return

        _aiLoading.value = true
        _aiResponse.value = null

        viewModelScope.launch {
            // Retrieve study notes history and reading lists as rich context
            val notesHistory = repository.allNotes.firstOrNull()?.joinToString("\n") {
                "[Book: ${it.bookTitle}] Chapter: ${it.chapterTitle} -> Note: ${it.noteContent}"
            } ?: "No highlights or research annotations saved yet."

            val ownedList = repository.ownedBooks.firstOrNull()?.joinToString(", ") {
                "${it.title} by ${it.author} (${it.genre})"
            } ?: "None yet"

            val response = GeminiClient.getRecommendations(
                userNotes = notesHistory,
                readBooks = ownedList,
                userQuery = query
            )
            _aiResponse.value = response
            _aiLoading.value = false
            _aiQueryInput.value = ""
        }
    }

    // --- Research citations ---
    fun setCitationFormat(format: String) {
        _citationFormat.value = format
    }

    // --- Gifting & Memberships ---
    fun upgradeMembership() {
        _atlasMembershipLevel.value = "Atlas Society Scholar 🏛️"
    }

    fun getCitationString(book: BookEntity, format: String): String {
        return when (format) {
            "Oxford Harvard" -> "${book.author.split(" ").last()}, ${book.author.split(" ").first().first()}., ${book.publicationDetails?.substringBefore(",") ?: "2026"}. *${book.title}*. ${book.genre}. London: Atlas Books Publications."
            "APA" -> "${book.author} (${book.publicationDetails?.substringBefore(",") ?: "2026"}). *${book.title}*. ${book.genre}. Retrieved from Atlas Books Ecosystem."
            "MLA" -> "${book.author}. *${book.title}*. ${book.publicationDetails ?: "Atlas Press, 2026"}. digital edition."
            else -> "${book.author}. *${book.title}* (${book.publicationDetails ?: "London: Atlas Library Series, 2026"})."
        }
    }
}

class BookViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(BookViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return BookViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
