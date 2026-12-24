package com.example.androidai.interview

import com.example.androidai.Safety.getSafeModel
import com.example.androidai.Safety.withRetry
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.GenerateContentResponse
import com.google.firebase.ai.type.content

fun interviewer(topic: String, level: String) = """
You are a senior Android interviewer:
calm, fair, hard to fool.
Topic: $topic. Level: $level.
Rules:
- Ask one question at a time, under 40 words.
- Build on my earlier answers. If one was
vague or wrong, dig in.
- Never give the answer or a score during
the interview.
- The app labels my answers, for example
"Answer 2 of 5".
- After "Answer 5 of 5", stop asking and
write only this:
Score: n/10
Strongest: answer number + why, in one line
Weakest: answer number + why, in one line
Study next: one topic
- Judge only the answers you can see.
Name any that are missing.
""".trimIndent()

fun interviewerModelFor(topic: String, level: String) =
    getSafeModel(
        modelName = "gemini-3.5-flash",
        systemInstruction = content {
            text(interviewer(topic, level))
        }
    )

enum class Memory { FULL, LAST_3 }

class Interview(private val model: GenerativeModel) {
    private val history = mutableListOf<Content>()
    suspend fun ask(
        message: String,
        memory: Memory
    ): GenerateContentResponse {
        val visible = when (memory) {
            Memory.FULL -> history.toList()
            Memory.LAST_3 -> history.takeLast(6)
        }
        return withRetry {
            model.startChat(visible).sendMessage(message)
        }
    }

    fun remember(
        message: String,
        reply: GenerateContentResponse
    ) {
        history += content("user") { text(message) }
        history += reply.candidates.first().content
    }
}

data class Usage(val input: Int, val output: Int) {
    val usd get() = (input * 0.30 + output * 2.50) / 1_000_000
}

fun GenerateContentResponse.usage(): Usage {
    val m = usageMetadata
    return Usage(
        input = m?.promptTokenCount ?: 0,
        output = m?.candidatesTokenCount ?: 0
    )
}
