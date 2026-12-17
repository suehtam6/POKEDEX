package com.example.pokedex.service

import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.nl.translate.TranslateLanguage
import com.google.mlkit.nl.translate.Translation
import com.google.mlkit.nl.translate.TranslatorOptions
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume

class DescriptionTranslator {

    private val options = TranslatorOptions.Builder()
        .setSourceLanguage(TranslateLanguage.ENGLISH)
        .setTargetLanguage(TranslateLanguage.PORTUGUESE)
        .build()

    private val translator = Translation.getClient(options)
    private val cache = mutableMapOf<String, String>()
    private var isModelReady = false

    suspend fun translateToPortuguese(text: String): String {
        if (text.isBlank()) return text
        cache[text]?.let { return it }

        if (!isModelReady) {
            val downloaded = downloadModel()
            if (!downloaded) return text
            isModelReady = true
        }

        val translated = translateText(text) ?: text
        cache[text] = translated
        return translated
    }

    private suspend fun downloadModel(): Boolean = suspendCancellableCoroutine { cont ->
        val conditions = DownloadConditions.Builder().build()
        translator.downloadModelIfNeeded(conditions)
            .addOnSuccessListener {
                if (cont.isActive) cont.resume(true)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(false)
            }
    }

    private suspend fun translateText(text: String): String? = suspendCancellableCoroutine { cont ->
        translator.translate(text)
            .addOnSuccessListener { result ->
                if (cont.isActive) cont.resume(result)
            }
            .addOnFailureListener {
                if (cont.isActive) cont.resume(null)
            }
    }
}