package com.example.tes.ai

import com.example.tes.data.Priority
import com.google.ai.client.generativeai.GenerativeModel
import com.google.ai.client.generativeai.type.content
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class AiResponse(
    val dueDate: String? = null,
    val dueTime: String? = null,
    val priority: String = "LOW"
)

class TaskAiRepository(apiKey: String) {
    private val generativeModel = GenerativeModel(
        modelName = "gemini-1.5-flash",
        apiKey = apiKey
    )

    private val json = Json { ignoreUnknownKeys = true }

    suspend fun parseTask(input: String): TaskAiInfo {
        val prompt = """
            You are a smart assistant. Parse the following task description and extract the due date, due time, and priority.
            Priority should be LOW, MEDIUM, or HIGH based on urgency and keywords like 'urgent', 'asap', 'meeting'.
            The current date is ${java.time.LocalDate.now()}.
            Return ONLY a valid JSON object with the following keys: "dueDate" (YYYY-MM-DD), "dueTime" (HH:mm), "priority" (LOW, MEDIUM, or HIGH).
            Task: "$input"
        """.trimIndent()

        return try {
            val response = generativeModel.generateContent(prompt)
            val responseText = response.text?.trim() ?: ""
            // Remove markdown code blocks if present
            val cleanedJson = responseText.removeSurrounding("```json", "```").trim()
            val aiResponse = json.decodeFromString<AiResponse>(cleanedJson)
            
            TaskAiInfo(
                dueDate = aiResponse.dueDate,
                dueTime = aiResponse.dueTime,
                priority = try { Priority.valueOf(aiResponse.priority.uppercase()) } catch (e: Exception) { Priority.LOW }
            )
        } catch (e: Exception) {
            TaskAiInfo()
        }
    }
}
