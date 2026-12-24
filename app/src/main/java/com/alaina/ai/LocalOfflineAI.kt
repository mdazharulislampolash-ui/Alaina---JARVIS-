package com.alaina.ai

import android.content.Context
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Conversation
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.asCoroutineDispatcher
import java.util.concurrent.Executors
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import java.security.MessageDigest

/** Qwen3-0.6B runs locally; its model is downloaded once, not bundled in the APK. */
object LocalOfflineAI {
    private const val MODEL_URL = "https://huggingface.co/litert-community/Qwen3-0.6B/resolve/main/Qwen3-0.6B.litertlm"
    private const val MODEL_SIZE = 613722264L
    private const val MODEL_SHA256 = "c5f39b4191926786c3e6668b62af4d6eb15248dfc7a5348252a9b406f33f2108"
    private val modelDispatcher = Executors.newSingleThreadExecutor().asCoroutineDispatcher()
    @Volatile private var engine: Engine? = null
    @Volatile private var conversation: Conversation? = null

    private fun modelFile(context: Context) = File(context.filesDir, "models/Qwen3-0.6B.litertlm")
    fun isDownloaded(context: Context): Boolean = modelFile(context).let { it.isFile && it.length() == MODEL_SIZE }

    suspend fun downloadAndInitialize(context: Context, onProgress: (Long, Long) -> Unit) = withContext(Dispatchers.IO) {
        val target = modelFile(context)
        target.parentFile?.mkdirs()
        if (!isDownloaded(context)) {
            target.delete()
            val partial = File(target.parentFile, target.name + ".part")
            partial.delete()
            val connection = (URL(MODEL_URL).openConnection() as HttpURLConnection).apply {
                connectTimeout = 30000
                readTimeout = 60000
                instanceFollowRedirects = true
                requestMethod = "GET"
                setRequestProperty("User-Agent", "Alaina-Android/1.0")
            }
            try {
                connection.connect()
                if (connection.responseCode !in 200..299) throw IllegalStateException("মডেল ডাউনলোড ব্যর্থ (${connection.responseCode})")
                val declared = connection.contentLengthLong
                if (declared > 0 && declared != MODEL_SIZE) throw IllegalStateException("মডেলের ফাইলের আকার প্রত্যাশিত নয়")
                var count = 0L
                connection.inputStream.buffered().use { input ->
                    partial.outputStream().buffered().use { output ->
                        val buffer = ByteArray(262144)
                        while (true) {
                            val n = input.read(buffer)
                            if (n < 0) break
                            output.write(buffer, 0, n)
                            count += n
                            onProgress(count, MODEL_SIZE)
                        }
                    }
                }
                if (count != MODEL_SIZE) {
                    partial.delete()
                    throw IllegalStateException("ডাউনলোড অসম্পূর্ণ হয়েছে। আবার চেষ্টা করুন।")
                }
                val digest = MessageDigest.getInstance("SHA-256")
                partial.inputStream().buffered().use { input ->
                    val buffer = ByteArray(262144)
                    while (true) {
                        val n = input.read(buffer)
                        if (n < 0) break
                        digest.update(buffer, 0, n)
                    }
                }
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                if (actual != MODEL_SHA256) {
                    partial.delete()
                    throw IllegalStateException("মডেল ফাইল যাচাই করা যায়নি; নিরাপত্তার জন্য বাতিল করা হয়েছে।")
                }
                if (!partial.renameTo(target)) {
                    partial.delete()
                    throw IllegalStateException("মডেল ফাইল সংরক্ষণ করা যায়নি।")
                }
            } finally { connection.disconnect() }
        }
        initialize(context)
    }

    suspend fun initialize(context: Context) = withContext(modelDispatcher) {
        if (conversation != null) return@withContext
        val file = modelFile(context)
        check(file.isFile && file.length() == MODEL_SIZE) { "আগে অফলাইন AI মডেল ডাউনলোড করুন।" }
        val newEngine = Engine(EngineConfig(
            modelPath = file.absolutePath,
            backend = Backend.CPU(),
            cacheDir = context.cacheDir.absolutePath
        ))
        // Store only after initialize() has returned successfully.
        newEngine.initialize()
        engine = newEngine
        try {
            val config = ConversationConfig(
                systemInstruction = com.google.ai.edge.litertlm.Contents.of(
                    "You are Alaina, a helpful and safe Bengali family assistant. Reply in clear natural Bengali. Keep answers concise and age-appropriate when discussing children. You are offline: do not claim to know live news, current weather, or current prices. For medical, legal, and financial topics provide general information, not a definitive professional decision."
                )
            )
            conversation = newEngine.createConversation(config)
        } catch (t: Throwable) {
            newEngine.close()
            engine = null
            throw t
        }
    }

    suspend fun ask(context: Context, prompt: String): String = withContext(modelDispatcher) {
        if (conversation == null) initialize(context)
        val active = conversation ?: error("অফলাইন AI চালু হয়নি।")
        val reply = StringBuilder()
        active.sendMessageAsync(prompt).collect { chunk -> reply.append(chunk.toString()) }
        reply.toString().trim().ifBlank { "অফলাইন AI উত্তর তৈরি করতে পারেনি। আবার চেষ্টা করুন।" }
    }

    suspend fun close() = withContext(modelDispatcher) {
        conversation?.close()
        conversation = null
        engine?.close()
        engine = null
    }
}
