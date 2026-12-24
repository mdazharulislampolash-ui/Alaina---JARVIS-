package com.alaina.ai

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

object OfflineAssistant {
    private const val MODEL_NAME = "qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm"
    private const val MODEL_URL = "https://huggingface.co/litert-community/Qwen3-0.6B-int4/resolve/main/qwen3_0.6b_nothink_q4_block32_ekv1280.litertlm"
    private const val MAX_MODEL_BYTES = 1_000_000_000L
    private val mutex = Mutex()
    @Volatile private var engine: Engine? = null
    @Volatile private var conversation: com.google.ai.edge.litertlm.Conversation? = null

    fun modelFile(context: Context) = File(context.filesDir, MODEL_NAME)
    fun isDownloaded(context: Context) = modelFile(context).let { it.exists() && it.length() in 250_000_000L..MAX_MODEL_BYTES }

    suspend fun download(context: Context, onProgress: (Int) -> Unit) = withContext(Dispatchers.IO) {
        val target = modelFile(context)
        if (isDownloaded(context)) { onProgress(100); return@withContext }
        val temp = File(context.filesDir, "$MODEL_NAME.part")
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 20000
                readTimeout = 60000
                instanceFollowRedirects = true
                requestMethod = "GET"
            }
            connection.connect()
            check(connection.responseCode in 200..299) { "মডেল ডাউনলোড করা যায়নি (" + connection.responseCode + ")" }
            val expected = connection.contentLengthLong
            check(expected in 250_000_000L..MAX_MODEL_BYTES) { "মডেল ফাইলের আকার যাচাই করা যায়নি; নিরাপত্তার জন্য ডাউনলোড বন্ধ।" }
            connection.inputStream.use { input ->
                temp.outputStream().buffered().use { output ->
                    val buffer = ByteArray(1024 * 1024)
                    var total = 0L
                    while (true) {
                        val count = input.read(buffer)
                        if (count < 0) break
                        total += count
                        check(total <= MAX_MODEL_BYTES) { "মডেল ১ GB সীমা ছাড়িয়েছে।" }
                        output.write(buffer, 0, count)
                        onProgress(((total * 100) / expected).toInt().coerceIn(0, 99))
                    }
                }
            }
            check(temp.length() == expected) { "ডাউনলোড অসম্পূর্ণ হয়েছে।" }
            check(temp.length() in 250_000_000L..MAX_MODEL_BYTES) { "মডেল ফাইলের আকার গ্রহণযোগ্য নয়।" }
            if (target.exists()) target.delete()
            check(temp.renameTo(target)) { "মডেল ফাইল সংরক্ষণ করা যায়নি।" }
            onProgress(100)
        } catch (e: Exception) {
            temp.delete()
            throw e
        } finally { connection?.disconnect() }
    }

    suspend fun load(context: Context) = withContext(Dispatchers.IO) {
        mutex.withLock {
            if (engine != null && conversation != null) return@withLock
            val file = modelFile(context)
            check(isDownloaded(context)) { "আগে অফলাইন মডেল ডাউনলোড করুন।" }
            val created = Engine(EngineConfig(
                modelPath = file.absolutePath,
                backend = Backend.CPU(),
                cacheDir = context.cacheDir.absolutePath
            ))
            try {
                created.initialize()
                val chat = created.createConversation(ConversationConfig(
                    systemInstruction = Contents.of("You are Alaina, a helpful and careful family assistant. Reply in clear, simple Bengali when the user writes Bengali. Keep answers concise. Do not invent facts. For medical, legal, or financial matters, provide general information and encourage professional advice when appropriate."),
                    samplerConfig = SamplerConfig(temperature = 0.7, topK = 40, topP = 0.9)
                ))
                engine = created
                conversation = chat
            } catch (e: Exception) {
                try { created.close() } catch (_: Exception) {}
                throw e
            }
        }
    }

    suspend fun reply(context: Context, prompt: String): String = withContext(Dispatchers.IO) {
        if (conversation == null) load(context)
        mutex.withLock {
            val chat = checkNotNull(conversation)
            val result = StringBuilder()
            chat.sendMessageAsync(prompt).collect { result.append(it.toString()) }
            result.toString().trim().ifBlank { "দুঃখিত, এবার উত্তর তৈরি করতে পারিনি। আবার চেষ্টা করুন।" }
        }
    }
}
