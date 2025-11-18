package com.example.mcqquiz.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject

private const val REMOTE_URL = "https://gist.githubusercontent.com/dr-samrat/53846277a8fcb034e482906ccc0d12b2/raw"
private const val MAX_QUESTIONS = 10

object QuizRepository {
    private val client = OkHttpClient()

    suspend fun fetchQuestions(): List<Question> = withContext(Dispatchers.IO) {
        val raw = runCatching { remoteJson() }.getOrElse { "" }
        val parsed = parseJson(raw).take(MAX_QUESTIONS)
        parsed.ifEmpty { fallbackQuestions() }
    }

    private fun remoteJson(): String {
        val req = Request.Builder()
            .url(REMOTE_URL)
            .header("Accept", "application/json,text/plain,*/*")
            .header("User-Agent", "MCQQuiz/1.0")
            .build()
        client.newCall(req).execute().use { resp ->
            if (!resp.isSuccessful) error("HTTP ${resp.code}")
            return resp.body?.string().orEmpty()
        }
    }

    private fun parseJson(json: String?): List<Question> {
        if (json.isNullOrBlank()) return emptyList()
        val cleaned = json.trim()
        return try {
            val arr = when {
                cleaned.startsWith("[") -> JSONArray(cleaned)
                cleaned.startsWith("{") -> {
                    val obj = JSONObject(cleaned)
                    // Try common container keys
                    obj.optJSONArray("questions")
                        ?: obj.optJSONArray("data")
                        ?: obj.optJSONArray("items")
                        ?: return emptyList()
                }
                else -> return emptyList()
            }
            List(arr.length()) { i ->
                val obj = arr.getJSONObject(i)
                val text = obj.optString("text", obj.optString("question", "")).trim()
                val optionsArray = obj.optJSONArray("options")
                val options = optionsArray?.let { a -> List(a.length()) { idx -> a.optString(idx).trim() } } ?: emptyList()

                // Derive answer index from multiple possible representations
                var answerIndex = when {
                    obj.has("answerIndex") -> obj.optInt("answerIndex")
                    obj.has("correctOptionIndex") -> obj.optInt("correctOptionIndex")
                    else -> -1
                }
                if (answerIndex !in options.indices) {
                    val answerText = obj.optString("correctAnswer", obj.optString("answer", "")).trim()
                    if (answerText.isNotBlank()) {
                        answerIndex = options.indexOfFirst { it.equals(answerText, ignoreCase = true) }
                    }
                }
                if (text.isBlank() || options.isEmpty() || answerIndex !in options.indices) return@List null
                Question(
                    id = obj.optInt("id", i + 1),
                    text = text,
                    options = options,
                    answerIndex = answerIndex
                )
            }.filterNotNull()
        } catch (_: Exception) { emptyList() }
    }

    private fun fallbackQuestions(): List<Question> = listOf(
        Question(1, "What is the capital of France?", listOf("Berlin", "Paris", "Madrid", "Rome"), 1),
        Question(2, "Which planet is known as the Red Planet?", listOf("Earth", "Mars", "Jupiter", "Venus"), 1),
        Question(3, "What is the largest mammal?", listOf("Elephant", "Blue Whale", "Giraffe", "Hippopotamus"), 1),
        Question(4, "Who wrote 'Romeo and Juliet'?", listOf("Mark Twain", "Jane Austen", "William Shakespeare", "Charles Dickens"), 2),
        Question(5, "What gas do plants absorb?", listOf("Oxygen", "Carbon Dioxide", "Nitrogen", "Hydrogen"), 1),
        Question(6, "Primary language of Brazil?", listOf("Spanish", "Portuguese", "French", "English"), 1),
        Question(7, "How many continents are there?", listOf("5", "6", "7", "8"), 2),
        Question(8, "H2O is commonly known as?", listOf("Salt", "Oxygen", "Water", "Hydrogen"), 2),
        Question(9, "Instrument with keys, pedals & strings?", listOf("Guitar", "Violin", "Piano", "Flute"), 2),
        Question(10, "Square root of 64?", listOf("6", "7", "8", "9"), 2)
    )
}
