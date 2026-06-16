package com.example.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BookRepository(private val bookDao: BookDao) {

    val allBooks: Flow<List<BookEntity>> = bookDao.getAllBooks()
    val ownedBooks: Flow<List<BookEntity>> = bookDao.getOwnedBooks()
    val favoriteBooks: Flow<List<BookEntity>> = bookDao.getFavoriteBooks()
    val allNotes: Flow<List<BookNoteEntity>> = bookDao.getAllNotes()
    val allArticles: Flow<List<AuthorArticleEntity>> = bookDao.getAllArticles()
    val allEvents: Flow<List<AuthorEventEntity>> = bookDao.getAllEvents()

    fun getBookById(bookId: String): Flow<BookEntity?> = bookDao.getBookById(bookId)

    fun getNotesForBook(bookId: String): Flow<List<BookNoteEntity>> = bookDao.getNotesForBook(bookId)

    fun getMessagesForClub(clubId: String): Flow<List<BookClubMessageEntity>> = bookDao.getMessagesForClub(clubId)

    suspend fun toggleFavorite(bookId: String, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        bookDao.setFavorite(bookId, isFavorite)
    }

    suspend fun purchaseBook(bookId: String) = withContext(Dispatchers.IO) {
        bookDao.setOwned(bookId, true)
    }

    suspend fun updateReadingProgress(bookId: String, progressPercent: Int) = withContext(Dispatchers.IO) {
        bookDao.updateReadingProgress(bookId, progressPercent, System.currentTimeMillis())
    }

    suspend fun addNote(
        bookId: String,
        bookTitle: String,
        chapterTitle: String,
        noteContent: String,
        highlightedText: String? = null
    ) = withContext(Dispatchers.IO) {
        bookDao.insertNote(
            BookNoteEntity(
                bookId = bookId,
                bookTitle = bookTitle,
                chapterTitle = chapterTitle,
                noteContent = noteContent,
                highlightedText = highlightedText
            )
        )
    }

    suspend fun deleteNote(noteId: Int) = withContext(Dispatchers.IO) {
        bookDao.deleteNote(noteId)
    }

    suspend fun sendClubMessage(
        clubId: String,
        senderName: String,
        avatarResName: String,
        messageContent: String
    ) = withContext(Dispatchers.IO) {
        bookDao.insertClubMessage(
            BookClubMessageEntity(
                clubId = clubId,
                senderName = senderName,
                senderAvatarResName = avatarResName,
                messageContent = messageContent
            )
        )
    }

    suspend fun toggleEventReservation(eventId: String, reserve: Boolean) = withContext(Dispatchers.IO) {
        val diff = if (reserve) 1 else -1
        bookDao.updateEventReservation(eventId, reserve, diff)
    }

    // Seeder to populate initial data if database is empty
    suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        // We evaluate if books already exist. If empty, seed our highly curated lists
        val currentBooks = bookDao.getAllBooks().firstOrNull()
        if (currentBooks.isNullOrEmpty()) {
            // Seed books
            val booksToSeed = listOf(
                BookEntity(
                    id = "book_meditations",
                    title = "Meditations",
                    author = "Marcus Aurelius",
                    genre = "Philosophy Essentials",
                    description = "Written in Greek by the only Roman emperor who was also a philosopher, without any intention of publication, the Meditations has remained a spiritual guiding light for nearly two millennia. It offers a series of spiritual exercises designed to help us endure hardships, cultivate self-discipline, and achieve tranquility.",
                    coverResName = "img_cover_meditations",
                    price = 14.99,
                    format = "EBOOK",
                    rating = 4.8,
                    isFavorite = true,
                    isOwned = true, // start with one owned for e-book reader demo
                    progressPercent = 35,
                    lastReadTimestamp = System.currentTimeMillis(),
                    awards = "Stoa Classics Selection",
                    publicationDetails = "Imperial Rome Series, translated by Gregory Hays",
                    chapterContentHtml = """
                        <h3>BOOK II</h3>
                        <p>1. When you wake up in the morning, tell yourself: The people I deal with today will be meddling, ungrateful, arrogant, dishonest, jealous, and surly. They are like this because they can't distinguish good from evil. But I have seen the beauty of good, and the ugliness of evil, and have recognized that the wrongdoer has a nature related to my own...</p>
                        <p>2. Whatever this is that I am, it is a little flesh and breath, and the ruling part. Discard your books; no longer distract yourself; it is not allowed. But as if you were now dying, despise the flesh; it is naught but pooling blood and small bones and a network of nerves, veins, and arteries...</p>
                        <p>3. Do not wander any longer, for you are not likely to read your own memoirs, or the stories of the ancient Romans and Greeks, or the passages from books that you were laying up for your old age. Haste then to the end, and dismiss vain hopes, and come to your own aid, if you care at all for yourself...</p>
                    """.trimIndent()
                ),
                BookEntity(
                    id = "book_churchill",
                    title = "A History of the English-Speaking Peoples",
                    author = "Winston S. Churchill",
                    genre = "History of Civilisation",
                    description = "Sir Winston Churchill's masterwork is a sweeping, four-volume history that charts the evolution of the English-speaking world from Caesar's invasion of Britain to the start of the First World War. It is a stunning literary achievement that showcases the legendary Prime Minister's masterful prose and insight.",
                    coverResName = "img_cover_churchill",
                    price = 35.00,
                    format = "PHYSICAL",
                    rating = 4.9,
                    isFavorite = false,
                    isOwned = false,
                    awards = "Nobel Prize in Literature winning author",
                    publicationDetails = "Cassell & Co, 1956. Deluxe Hardback Cloth Bound."
                ),
                BookEntity(
                    id = "book_superintelligence",
                    title = "Superintelligence: Paths, Dangers, Strategies",
                    author = "Nick Bostrom",
                    genre = "Future Technology",
                    description = "What happens when machines surpass humans in general intelligence? Will artificial agents save us or destroy us? Nick Bostrom lays the foundation for understanding the future of humanity and intelligent life, mapping the technical, ethical, and strategic landscape of the coming intelligence explosion.",
                    coverResName = "img_cover_superintelligence",
                    price = 24.50,
                    format = "AUDIOBOOK",
                    rating = 4.7,
                    isFavorite = true,
                    isOwned = true, // seed audiobook progress
                    progressPercent = 12,
                    lastReadTimestamp = System.currentTimeMillis() - 86400000,
                    narrator = "Sir Jonathan Kent",
                    audioDuration = "15h 42m",
                    awards = "New York Times Bestseller",
                    publicationDetails = "Oxford University Press, Audiobook Edition"
                ),
                BookEntity(
                    id = "book_republic",
                    title = "The Republic",
                    author = "Plato",
                    genre = "Philosophy Essentials",
                    description = "An epoch-defining dialogue that forms the primary foundation of Western political theory and philosophy. Centered around a conversation with Socrates, Plato investigates the nature of justice, the ideal city-state, the role of the philosopher-king, and the famous Allegory of the Cave.",
                    coverResName = "img_cover_republic",
                    price = 12.99,
                    format = "EBOOK",
                    rating = 4.6,
                    isFavorite = false,
                    isOwned = false,
                    publicationDetails = "Cambridge Classics Press"
                ),
                BookEntity(
                    id = "book_gatsby",
                    title = "The Great Gatsby",
                    author = "F. Scott Fitzgerald",
                    genre = "Great British Literature", // categorized under classics
                    description = "The definitive portrait of the Jazz Age, F. Scott Fitzgerald's third book stands as the supreme novel of the American dream. Centered on the mysterious, self-made millionaire Jay Gatsby and his tragic passion for Daisy Buchanan, it is a lyrical masterpiece of literature.",
                    coverResName = "img_cover_gatsby",
                    price = 9.99,
                    format = "EBOOK",
                    rating = 4.7,
                    isFavorite = false,
                    isOwned = false,
                    publicationDetails = "Scribner's Literary Editions"
                ),
                BookEntity(
                    id = "book_modern_economics",
                    title = "Capital in the Twenty-First Century",
                    author = "Thomas Piketty",
                    genre = "Modern Economics",
                    description = "What are the grand dynamics that drive the accumulation and distribution of capital? Thomas Piketty analyzes a unique collection of data from twenty countries, going back as far as the eighteenth century, to uncover key economic and social patterns.",
                    coverResName = "img_cover_economics",
                    price = 39.99,
                    format = "PHYSICAL",
                    rating = 4.5,
                    isFavorite = false,
                    isOwned = false,
                    publicationDetails = "Harvard University Press, Hardcover edition"
                ),
                BookEntity(
                    id = "book_railways",
                    title = "Great British Railway Journeys",
                    author = "George Bradshaw",
                    genre = "Great Railways",
                    description = "Step back in time to the golden age of steam travel with Bradshaw's legendary 1863 guide. This collector's edition outlines the landscapes, history, and engineering achievements that built the modern railway network, mapping the journey through historic station houses, towns, and scenic valleys.",
                    coverResName = "img_cover_railways",
                    price = 18.00,
                    format = "PHYSICAL",
                    rating = 4.6,
                    isOwned = false,
                    publicationDetails = "Amberley Publishing, Facsimile Cloth Bound"
                ),
                BookEntity(
                    id = "book_classical_world",
                    title = "The Odyssey",
                    author = "Homer",
                    genre = "The Classical World",
                    description = "Homer's epic poem recounts the ten-year journey of Odysseus, King of Ithaca, returning home after the siege of Troy. Confronting sirens, cyclopes, and the wrath of gods, it stands as the majestic founding monument of Western literature and narrative craft.",
                    coverResName = "img_cover_odyssey",
                    price = 15.99,
                    format = "AUDIOBOOK",
                    narrator = "Ian McKellen",
                    audioDuration = "11h 20m",
                    rating = 4.9,
                    isOwned = true, // user owns this too!
                    progressPercent = 85,
                    lastReadTimestamp = System.currentTimeMillis() - 43200000,
                    publicationDetails = "Penguin Classics Audiobook Collection"
                )
            )
            bookDao.insertBooks(booksToSeed)

            // Seed index journal articles
            val articlesToSeed = listOf(
                AuthorArticleEntity(
                    id = "art_1",
                    title = "The Architecture of the Ideal Library",
                    authorName = "Prof. Alistair Vance",
                    category = "essay",
                    summary = "An exploration of how reading rooms shape intellectual community, examining spaces from the Bodleian to the modern digital commons.",
                    fullContent = """
                        The ancient reading rooms of Europe were not merely designed to hold books; they were architecturally structured to house conversation with the dead. In the Bodleian Library at Oxford, or the circular temple of the British Library Reading Room, the soaring dome above and the concentric desks below formed a cosmic geometry. 

                        Here, the student sits inside an echo-chamber of centuries. In modern book design, we often forget the silent discipline that physical space imposes. The paper texture, the angle of incoming northern light, and the gentle creak of oak floorboards all conspire to create what the Romans called *otium*—purposeful leisure, the necessary fertile soil for profound intellectual synthesis.

                        As we move into digital bookstore design, our primary goal must be the preservation of this sacred quietude. We must design digital interfaces that don't scream for clicking, but provide warm paper-inspired typography, restful layouts, and the expansive breathing room that a true scholar deserves.
                    """.trimIndent(),
                    publishedDate = "June 2026",
                    articleImageResName = "img_article_library"
                ),
                AuthorArticleEntity(
                    id = "art_2",
                    title = "A Conversation with Kazuo Ishiguro",
                    authorName = "Editorial Board",
                    category = "interview",
                    summary = "The Nobel Laureate discusses memory, artificial companionship, and the eternal craft of the English novel.",
                    fullContent = """
                        Editorial Board: Your latest work deals with memory and artificial consciousness. How do you see the digital world changing our narrative relationship with ourselves?

                        Ishiguro: I think we are at an inflection point. The novel has always been an extremely efficient medium for one mind to whisper directly into another mind, bypassing social filters. Now, we are training machines that can approximate that whisper. But can they feel the deep, heavy grief of time passing? That is the real essence of fiction.

                        Editorial Board: You've often spoken of your writing room. Is physical environment crucial to your process?

                        Ishiguro: Crucial indeed. I need a desk piled with papers and physical manuscripts. The physical layout represents the architecture of memory. When everything is tucked neatly behind a shiny glass screen, it can feel too clean, too sterile. We need the textures of thought.
                    """.trimIndent(),
                    publishedDate = "May 2026",
                    articleImageResName = "img_article_ishiguro"
                ),
                AuthorArticleEntity(
                    id = "art_3",
                    title = "The Classical Renaissance in Modern Economics",
                    authorName = "Dr. Clara Sterling",
                    category = "review",
                    summary = "A critical review of emerging treatises that apply ancient philosopher-king models to twenty-first-century wealth networks.",
                    fullContent = """
                        In the capital markets of the twenty-first century, a quiet return to classical ethics is occurring. After decades of hyper-mathematical algorithmic reduction, economists are turning back to Plato's *Republic* and Aristotle's *Politics* to explain why societies fracture. 

                        This review covers three major works published this spring that argue that economics cannot be severed from moral philosophy. The authors suggest that wealth distribution is fundamentally a question of the 'good life.' By re-reading classical texts alongside contemporary data engines, these scholars are forging a potent new synthesis that may well define public policy in the next decade.
                    """.trimIndent(),
                    publishedDate = "April 2026",
                    articleImageResName = "img_article_economics"
                )
            )
            bookDao.insertArticles(articlesToSeed)

            // Seed upcoming bookstore events
            val eventsToSeed = listOf(
                AuthorEventEntity(
                    id = "evt_1",
                    title = "Midsummer Literary Lecture & Gala",
                    authorName = "Writers of the Atlas Society",
                    eventType = "festival",
                    description = "Join us at the historic Reading Room for our annual gala celebrating British and international scholarship. Featuring keynotes on the future of books, poetry recitations under the vaulted cathedral ceiling, and an evening of classic classical music and conversation.",
                    date = "Friday, June 26, 2026",
                    time = "19:00 BTS",
                    location = "The British Library, King's Library Gallery",
                    isReserved = false,
                    capacity = 300,
                    enrolledCount = 224
                ),
                AuthorEventEntity(
                    id = "evt_2",
                    title = "Launch Event: Capital and Cohesion in 2026",
                    authorName = "Dr. Clara Sterling & Panels",
                    eventType = "launch",
                    description = "A panel discussion moderated by the editors of the Literary Journal, followed by an audience Q&A and a hardback signing reception. General admission includes a copy of the new quarterly journal issue.",
                    date = "Thursday, July 09, 2026",
                    time = "18:30 BTS",
                    location = "Atlas Books, Piccadilly Oxford Room",
                    isReserved = false,
                    capacity = 120,
                    enrolledCount = 89
                ),
                AuthorEventEntity(
                    id = "evt_3",
                    title = "Stoa Philosopher Circle: Live Q&A",
                    authorName = "Stoa Translators & Faculty",
                    eventType = "talk",
                    description = "An interactive lecture series exploring Marcus Aurelius' journals on military campaign, focusing on practical stoop exercises for overcoming contemporary executive stress.",
                    date = "Wednesday, July 22, 2026",
                    time = "17:00 BTS",
                    location = "Online Interactive Broadcast",
                    isReserved = true, // already enrolled!
                    capacity = 500,
                    enrolledCount = 412
                )
            )
            bookDao.insertEvents(eventsToSeed)

            // Seed initial book club conversation messages
            val messagesToSeed = listOf(
                BookClubMessageEntity(
                    clubId = "philosophy",
                    senderName = "Aurelius_Fan_99",
                    senderAvatarResName = "avatar_1",
                    messageContent = "I've been re-reading Book II of Meditations. The contrast between 'fleeting breath' and our larger obligations is so powerful. How do others apply this when dealing with difficult modern workloads?",
                    timestamp = System.currentTimeMillis() - 3600000 * 3
                ),
                BookClubMessageEntity(
                    clubId = "philosophy",
                    senderName = "Dr_Aris_88",
                    senderAvatarResName = "avatar_2",
                    messageContent = "Socrates argues that virtue is knowledge. Marcus Aurelius focuses more on control of the will. I find Aurelius much more comforting because it acknowledges our powerlessness over external forces.",
                    timestamp = System.currentTimeMillis() - 3600000 * 2
                ),
                BookClubMessageEntity(
                    clubId = "philosophy",
                    senderName = "Scholar_Jane",
                    senderAvatarResName = "avatar_3",
                    messageContent = "Totally agree. Applying this: When Outlook notifications are exploding, I literally take a deep breath and tell myself, 'Arrogant and dishonest people are part of the natural order of my afternoon. I must not let them corrupt my inner peace.'",
                    timestamp = System.currentTimeMillis() - 3600000 * 1
                )
            )
            for (msg in messagesToSeed) {
                bookDao.insertClubMessage(msg)
            }
        }
    }
}
