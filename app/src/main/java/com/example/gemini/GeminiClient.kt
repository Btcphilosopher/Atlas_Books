package com.example.gemini

import android.util.Log
import com.example.BuildConfig
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class GeminiPart(
    @Json(name = "text") val text: String? = null
)

@JsonClass(generateAdapter = true)
data class GeminiContent(
    @Json(name = "parts") val parts: List<GeminiPart>
)

@JsonClass(generateAdapter = true)
data class GeminiRequest(
    @Json(name = "contents") val contents: List<GeminiContent>,
    @Json(name = "systemInstruction") val systemInstruction: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiCandidate(
    @Json(name = "content") val content: GeminiContent? = null
)

@JsonClass(generateAdapter = true)
data class GeminiResponse(
    @Json(name = "candidates") val candidates: List<GeminiCandidate>? = null
)

interface GeminiApiService {
    @POST("v1beta/models/gemini-3.5-flash:generateContent")
    suspend fun generateContent(
        @Query("key") apiKey: String,
        @Body request: GeminiRequest
    ): GeminiResponse
}

object GeminiClient {
    private const val TAG = "GeminiClient"
    private const val BASE_URL = "https://generativelanguage.googleapis.com/"

    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    private val apiService: GeminiApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(GeminiApiService::class.java)
    }

    suspend fun getRecommendations(
        userNotes: String,
        readBooks: String,
        userQuery: String
    ): String {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.w(TAG, "API Key is unspecified or default.")
            return generateMockResponse(userQuery, readBooks)
        }

        val systemPrompt = """
            You are the elite ATLAS LIBRARIAN, a master literatus, book guardian, and intellectual guide modeled after the great bibliophiles of Oxford, Cambridge, the British Library, and the classic independent booksellers.
            Your tone is learned, warmly encouraging, elegant, sophisticated, yet deeply accessible. Keep your prose polished and styling rich but direct.
            
            Based on the user's reading list, user research notes, and their direct query, you will offer 2 to 3 bespoke, premium literary recommendations that:
            1. Trace lineages of ideas (e.g. "If you enjoyed Marcus Aurelius, you are ready to examine Plato's Republic or Seneca's epistles").
            2. Match their selected thematic tastes (History, Philosophy, Future Tech, Economics, Railways).
            3. Use elegant serif-inspired or academic styling cues in your text.
            
            Respond in clean markdown, with bold headings, elegant text blocks, and structured lists. Do not use generic answers.
        """.trimIndent()

        val userPrompt = """
            User History of Owned/Read Books:
            $readBooks
            
            User's Highlighted Study Notes:
            $userNotes
            
            User's Current Query or Prompt to Librarian:
            "$userQuery"
            
            Please provide recommendations matching this profile in a structured, inspiring layout!
        """.trimIndent()

        val request = GeminiRequest(
            contents = listOf(
                GeminiContent(parts = listOf(GeminiPart(text = userPrompt)))
            ),
            systemInstruction = GeminiContent(parts = listOf(GeminiPart(text = systemPrompt)))
        )

        return try {
            val response = apiService.generateContent(apiKey, request)
            response.candidates?.firstOrNull()?.content?.parts?.firstOrNull()?.text
                ?: "I have scanned the modern libraries, but could not retrieve feedback at this moment. Let me offer a classical recommendation: Plato's Republic remains the foundation."
        } catch (e: Exception) {
            Log.e(TAG, "Error querying Gemini API: ", e)
            generateMockResponse(userQuery, readBooks)
        }
    }

    private fun generateMockResponse(userQuery: String, readBooks: String): String {
        // High quality fallback in case API key is missing or fails
        val lQuery = userQuery.lowercase()
        return when {
            lQuery.contains("churchill") || lQuery.contains("history") || lQuery.contains("biography") -> """
                ### 🏛️ Scholars Guild: Historical Inquiry
                
                *You enjoyed historical investigations and political life. Consider these classic publications:*
                
                1. **A History of the English-Speaking Peoples** by *Sir Winston S. Churchill* (History of Civilisation)
                   > "A sweeping, four-volume narrative tracing liberty's emergence in the common law countries."
                2. **The Decline and Fall of the Roman Empire** by *Edward Gibbon* (Scholarly Classics)
                   > "The unparalleled landmark study of civilizational collapse, prose style, and historical cycles."
                
                *Librarian's Note: "The study of history is a conversation with previous centuries. Churchill writes with the heavy presence of someone who did not merely record history, but wrestled with its tides in real time."*
            """.trimIndent()
            
            lQuery.contains("economic") || lQuery.contains("capital") || lQuery.contains("finance") -> """
                ### 📈 The Ledger of Society: Economic History
                
                *Based on your interest in economics, trade networks, and capital, we recommend:*
                
                1. **Capital in the Twenty-First Century** by *Thomas Piketty* (Modern Economics)
                   > "The defining modern dynamic study of wealth inequality, combining historical data with powerful sociological insights."
                2. **The Wealth of Nations** by *Adam Smith* (Classical Economics)
                   > "The foundational document outlining the 'invisible hand' of the marketplace, framed within eighteenth-century humanism."
                
                *Librarian's Note: "Wealth is not simply numerical; it represents energy, power, and human cooperation. Seek always the ethical substrate of monetary transaction."*
            """.trimIndent()

            lQuery.contains("technology") || lQuery.contains("ai") || lQuery.contains("future") -> """
                ### 🌌 Futurology & Advanced Technology
                
                *Based on your taste in systems architecture and coming revolutions, we recommend:*
                
                1. **Superintelligence: Paths, Dangers, Strategies** by *Nick Bostrom* (Future Technology)
                   > "The groundbreaking conceptual mapping of the coming artificial intelligence explosion, and the critical alignment challenge."
                2. **The Innovators** by *Walter Isaacson* (Science & Biography)
                   > "The collaborative, history-driven biography of the pioneers who designed the digital world."
                
                *Librarian's Note: "A machine that computes at lightspeed remains an empty chamber without human intent. Let us read to preserve our philosophical compass in the age of algorithms."*
            """.trimIndent()

            else -> """
                ### 📚 Curated Collections: Custom Search
                
                *I have searched the majestic halls of Atlas Books and suggest these fundamental works:*
                
                1. **Meditations** by *Marcus Aurelius* (Philosophy Essentials)
                   > "Perfect daily practice for maintaining inner peace, self-mastery, and clear judgment in complex times."
                2. **The Odyssey** by *Homer* (The Classical World)
                   > "The ultimate classic of journey and return, exploring the enduring resilience of the human mind."
                
                *Librarian's Note: "When you are unsure of which path to take, always return to the ancient stoic foundations. They have withstood the trial of two millennia."*
            """.trimIndent()
        }
    }
}
