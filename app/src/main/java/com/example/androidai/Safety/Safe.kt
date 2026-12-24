package com.example.androidai.Safety

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.*
import java.io.IOException
import kotlin.coroutines.cancellation.CancellationException
import kotlin.random.Random
import kotlinx.coroutines.delay

sealed interface AiError {
    val message: String
    val retry: Boolean
}

data class Temporary(
    override val message: String
) : AiError {
    override val retry = true
}

data class Permanent(
    override val message: String
) : AiError {
    override val retry = false
}

fun Throwable.toAiError(): AiError = when {
    this is IOException || cause is IOException ->
        Temporary("No internet. Connect and tap Retry.")
    this is QuotaExceededException ->
        Temporary("Lots of people here. Trying again…")
    this is ServerException ->
        Temporary("The AI is busy. Trying again…")
    this is RequestTimeoutException ->
        Temporary("Taking too long. Check your internet.")
    this is PromptBlockedException ->
        Permanent("That was blocked. Try other words.")
    this is ResponseStoppedException ->
        Permanent("The AI stopped early. Try again.")
    this is InvalidAPIKeyException ||
            this is ServiceDisabledException ->
        Permanent("App isn't set up right. Update it.")
    else -> Permanent("Something went wrong. Tap Retry.")
}

fun Context.isNetworkAvailable(): Boolean {
    val cm = getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
    val network = cm.activeNetwork ?: return false
    val caps = cm.getNetworkCapabilities(network) ?: return false
    return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
}

suspend fun <T> withRetry(
    times: Int = 3,
    block: suspend () -> T
): T {
    var wait = 1_000L
    repeat(times - 1) {
        try {
            return block()
        } catch (e: Throwable) {
            if (e is CancellationException ||
                !e.toAiError().retry) throw e
            delay(wait + Random.nextLong(250))
            wait *= 2
        }
    }
    return block()
}

val safeModel = Firebase
    .ai(backend = GenerativeBackend.googleAI())
    .generativeModel(
        modelName = "gemini-3.5-flash",
        requestOptions = RequestOptions(
            timeoutInMillis = 30_000
        )
    )

fun getSafeModel(
    modelName: String = "gemini-3.5-flash",
    systemInstruction: Content? = null,
    generationConfig: GenerationConfig? = null
): GenerativeModel = Firebase
    .ai(backend = GenerativeBackend.googleAI())
    .generativeModel(
        modelName = modelName,
        systemInstruction = systemInstruction,
        generationConfig = generationConfig,
        requestOptions = RequestOptions(timeoutInMillis = 30_000)
    )
