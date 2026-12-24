package com.alaina.ai

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.URL
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import java.io.OutputStreamWriter
import javax.net.ssl.HttpsURLConnection
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val Purple = Color(0xFF7357D9)
private val Pale = Color(0xFFF5F2FF)
private val Ink = Color(0xFF27324B)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { AlainaApp() }
    }
}

private data class ChildResource(val title: String, val subtitle: String, val emoji: String, val url: String)
private data class Story(val title: String, val emoji: String, val lesson: String, val body: String)

@Composable
fun AlainaApp() {
    var tab by remember { mutableIntStateOf(0) }
    MaterialTheme(colorScheme = lightColorScheme(primary = Purple, background = Color(0xFFFAF9FF))) {
        Scaffold(
            containerColor = Color(0xFFFAF9FF),
            bottomBar = {
                NavigationBar(containerColor = Color.White) {
                    NavigationBarItem(tab == 0, { tab = 0 }, icon = { Icon(Icons.Default.ChildCare, null) }, label = { Text("আলাইনা") })
                    NavigationBarItem(tab == 1, { tab = 1 }, icon = { Icon(Icons.Default.AutoStories, null) }, label = { Text("গল্প") })
                    NavigationBarItem(tab == 2, { tab = 2 }, icon = { Icon(Icons.Default.Chat, null) }, label = { Text("সহকারী") })
                }
            }
        ) { p ->
            when (tab) {
                0 -> ChildHome(Modifier.padding(p))
                1 -> StoryHome(Modifier.padding(p))
                else -> AssistantHome(Modifier.padding(p))
            }
        }
    }
}

@Composable
private fun Header(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().background(Pale).padding(22.dp)) {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Color(0xFF68627A), fontSize = 14.sp)
    }
}

private fun openWeb(context: android.content.Context, url: String) {
    try {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
    } catch (_: ActivityNotFoundException) {
        // The app remains usable even if no browser is installed.
    }
}

@Composable
private fun ResourceCard(item: ChildResource, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(item.emoji, fontSize = 29.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(item.title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                Text(item.subtitle, color = Color.Gray, fontSize = 13.sp)
            }
            Icon(Icons.Default.OpenInNew, contentDescription = "খুলুন", tint = Purple)
        }
    }
}

@Composable
private fun ChildHome(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var pendingResource by remember { mutableStateOf<ChildResource?>(null) }
    val resources = listOf(
        ChildResource("নিরাপদ শিশুতোষ ভিডিও", "YouTube Kids খুলুন", "🎈", "https://www.youtubekids.com/"),
        ChildResource("বাংলা ছড়া ও গান", "অভিভাবক যাচাই করে চালাবেন", "🎵", "https://www.youtubekids.com/"),
        ChildResource("ইংরেজি শেখা", "British Council-এর শিশুদের শেখার পাতা", "🔤", "https://learnenglishkids.britishcouncil.org/"),
        ChildResource("বিজ্ঞান ও প্রকৃতি", "NASA Climate Kids—প্রকৃতি ও বিজ্ঞান", "🌱", "https://climatekids.nasa.gov/"),
        ChildResource("আঁকাআঁকি ও হাতের কাজ", "Khan Academy Kids-এর শেখার কার্যক্রম", "🎨", "https://learn.khanacademy.org/khan-academy-kids/")
    )
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { Header("হ্যালো, আলাইনা! 🌸", "শেখা, গল্প আর আনন্দের ছোট্ট জগৎ") }
        item { Text("আজ কী শিখবে বা দেখবে?", Modifier.padding(start = 18.dp, top = 18.dp, bottom = 10.dp), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink) }
        items(resources) { item ->
            ResourceCard(item) { pendingResource = item }
            Spacer(Modifier.height(10.dp))
        }
        item {
            Card(Modifier.fillMaxWidth().padding(16.dp), colors = CardDefaults.cardColors(containerColor = Pale)) {
                Text("অভিভাবকের জন্য: বাইরের সব কনটেন্ট এই অ্যাপ নিজে যাচাই করতে পারে না। YouTube Kids-এ Approved content only চালু রাখুন, সার্চ বন্ধ রাখুন এবং প্রতিটি লিংক অভিভাবক আগে খুলে যাচাই করুন।",
                    Modifier.padding(16.dp), color = Ink, fontSize = 12.sp)
            }
        }
    }
    pendingResource?.let { item ->
        AlertDialog(
            onDismissRequest = { pendingResource = null },
            title = { Text("অভিভাবকের অনুমতি প্রয়োজন") },
            text = {
                Text(
                    "“${item.title}” খুলতে যাচ্ছেন। বাইরের ভিডিও বা সার্চের সব ফলাফল শিশুদের জন্য উপযুক্ত নাও হতে পারে। আগে একজন অভিভাবক দেখে নিন।",
                    color = Ink
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    pendingResource = null
                    openWeb(ctx, item.url)
                }) { Text("আমি অভিভাবক—খুলুন") }
            },
            dismissButton = {
                TextButton(onClick = { pendingResource = null }) { Text("বাতিল") }
            },
            containerColor = Color.White
        )
    }
}

private val stories = listOf(
    Story("আলাইনা ও জাদুর বীজ", "🌱", "ধৈর্য ও যত্ন", "এক সকালে আলাইনা বাগানে ছোট্ট একটি বীজ খুঁজে পেল। সে বীজটি মাটিতে পুঁতে প্রতিদিন অল্প পানি দিত। প্রথম দিন কিছুই হলো না। দ্বিতীয় দিনও না। আলাইনা মন খারাপ করল, কিন্তু মা বললেন, “ভালো জিনিস বড় হতে সময় নেয়।”\n\nকয়েক দিন পর মাটি ফুঁড়ে সবুজ চারা বের হলো। আলাইনা আনন্দে হাততালি দিল। সে নিয়মিত চারাটির যত্ন নিল। কিছুদিন পর সেখানে ফুটল সুন্দর হলুদ ফুল।\n\nআলাইনা বুঝল, ধৈর্য আর যত্ন দিয়ে ছোট্ট কাজও সুন্দর হয়ে ওঠে।",),
    Story("সাহসী ছোট্ট পাখি", "🐦", "বিপদে সাহায্য করা", "একটি গাছে টুনটুনি পাখির বাসা ছিল। একদিন ঝড়ের বাতাসে তার ছোট বন্ধু পাখিটি নিচের ডালে আটকে গেল। টুনটুনি ভয় পেল, তবু সে কাছের বড় পাখিদের ডেকে আনল।\n\nসবাই মিলে সাবধানে ছোট পাখিটিকে নিরাপদ বাসায় ফিরিয়ে দিল। বন্ধুটি বলল, “তুমি সাহস করে সাহায্য চেয়েছ, তাই আমি বেঁচে গেলাম।”\n\nটুনটুনি শিখল, সাহস মানে ভয় না পাওয়া নয়; প্রয়োজনের সময় সঠিক সাহায্য চাওয়া।"),
    Story("সত্য কথা বলার পুরস্কার", "⭐", "সততা", "খেলতে গিয়ে আলাইনার হাত থেকে ফুলের টবটি পড়ে ভেঙে গেল। সে ভয় পেয়ে প্রথমে চুপ করে রইল। পরে নিজেই মায়ের কাছে গিয়ে সব খুলে বলল।\n\nমা আলাইনাকে বুকে জড়িয়ে বললেন, “ভুল হতেই পারে। সত্যি বলার জন্য ধন্যবাদ। এবার আমরা একসঙ্গে জায়গাটা পরিষ্কার করি।”\n\nআলাইনা বুঝল, সত্য কথা বললে মানুষ একে অপরকে বিশ্বাস করতে পারে।"),
    Story("রঙধনুর বন্ধুত্ব", "🌈", "বন্ধুত্ব ও সহযোগিতা", "লাল, নীল, হলুদ আর সবুজ রং ভাবত, তাদের মধ্যে কে সবচেয়ে সুন্দর। একদিন তারা একসঙ্গে কাগজে মিশে গেল। তৈরি হলো অপূর্ব রঙধনু।\n\nতারা বুঝল, একা একা প্রত্যেকেই সুন্দর, কিন্তু একসঙ্গে হলে সৌন্দর্য আরও বেড়ে যায়।\n\nসেদিন থেকে রংগুলো আর ঝগড়া করল না। তারা সবাই মিলে ছবি আঁকতে লাগল।"),
    Story("ছোট্ট হাতের বড় সাহায্য", "🤝", "পরিবারকে সাহায্য", "একদিন বাবা বাজার থেকে ফিরে অনেক ব্যাগ হাতে দাঁড়িয়ে ছিলেন। আলাইনা নিজের ছোট্ট হাত দিয়ে হালকা ব্যাগটি এগিয়ে নিতে চাইল। বাবা হাসিমুখে ধন্যবাদ দিলেন।\n\nতারপর আলাইনা খেলনা গুছিয়ে রাখল এবং গাছে পানি দিল। সে বুঝল, বয়স ছোট হলেও ভালো কাজে অংশ নেওয়া যায়।"),
    Story("দাঁত মাজা সুপারহিরো", "🪥", "পরিচ্ছন্নতা", "রাতে ঘুমানোর আগে আলাইনা দাঁত মাজতে ভুলে যেত। একদিন সে স্বপ্নে দেখল দাঁতের ছোট্ট রক্ষীরা সাহায্য চাইছে। খাবারের কণা তাদের বিরক্ত করছে।\n\nসকালে আলাইনা দুই মিনিট ধরে দাঁত মাজল। এরপর থেকে সকাল ও রাতে দাঁত মাজা তার সুপারহিরো অভ্যাস হয়ে গেল।"),
    Story("ভাগ করে খাওয়ার আনন্দ", "🍎", "ভাগাভাগি", "আলাইনার কাছে একটি লাল আপেল ছিল। বন্ধু এলে সে আপেলটি দুই ভাগ করে দিল। দুজন মিলে খেতে খেতে গল্প করল।\n\nআলাইনা দেখল, একা খাওয়ার চেয়ে বন্ধুর সঙ্গে ভাগ করে খেলে আনন্দ অনেক বেশি।"),
    Story("নদীকে পরিষ্কার রাখি", "💧", "পরিবেশের যত্ন", "আলাইনা নদীর ধারে বেড়াতে গিয়ে দেখল কিছু প্লাস্টিক পড়ে আছে। সে নিজে ময়লা হাতে না নিয়ে বাবাকে জানাল। বাবা গ্লাভস পরে নিরাপদে ময়লা ডাস্টবিনে ফেললেন।\n\nআলাইনা শিখল, নদী-গাছ-পাখি আমাদের বন্ধু। পরিবেশ পরিষ্কার রাখতে বড়দের সঙ্গে মিলে কাজ করতে হয়।")
)

@Composable
private fun StoryHome(modifier: Modifier = Modifier) {
    var selected by remember { mutableStateOf<Story?>(null) }
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { Header("গল্পের ঝুড়ি 📚", "ছোট গল্প, সুন্দর শিক্ষা ও ভালো অভ্যাস") }
        item { Text("একটি গল্প বেছে নাও", Modifier.padding(start = 18.dp, top = 16.dp), fontWeight = FontWeight.Bold, fontSize = 18.sp, color = Ink) }
        items(stories) { s ->
            Card(onClick = { selected = s }, modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp),
                shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(s.emoji, fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(s.title, fontWeight = FontWeight.Bold, color = Ink)
                        Text("শিক্ষা: ${s.lesson}", color = Color.Gray, fontSize = 13.sp)
                    }
                    Icon(Icons.Default.MenuBook, contentDescription = "গল্প পড়ুন", tint = Purple)
                }
            }
        }
    }
    selected?.let { s ->
        AlertDialog(onDismissRequest = { selected = null },
            title = { Text("${s.emoji}  ${s.title}", color = Ink, fontWeight = FontWeight.Bold) },
            text = { Text(s.body, color = Ink, lineHeight = 23.sp) },
            confirmButton = { TextButton(onClick = { selected = null }) { Text("শেষ") } },
            containerColor = Color.White)
    }
}

private object SecureKeyStore {
    private const val ALIAS = "alaina_api_secret"
    private const val PREFS = "alaina_settings"
    private fun key(): SecretKey {
        val store = java.security.KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (store.getKey(ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(KeyGenParameterSpec.Builder(ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM).setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setRandomizedEncryptionRequired(true).build())
        return generator.generateKey()
    }
    fun save(context: Context, secret: String) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        if (secret.isBlank()) { prefs.edit().remove("secret").apply(); return }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key())
        val encrypted = cipher.doFinal(secret.toByteArray(Charsets.UTF_8))
        prefs.edit().putString("secret", Base64.encodeToString(cipher.iv + encrypted, Base64.NO_WRAP)).apply()
    }
    fun read(context: Context): String {
        return try {
            val packed = Base64.decode(context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("secret", "") ?: "", Base64.NO_WRAP)
            if (packed.size < 13) "" else {
                val cipher = Cipher.getInstance("AES/GCM/NoPadding")
                cipher.init(Cipher.DECRYPT_MODE, key(), GCMParameterSpec(128, packed.copyOfRange(0, 12)))
                String(cipher.doFinal(packed.copyOfRange(12, packed.size)), Charsets.UTF_8)
            }
        } catch (_: Exception) { "" }
    }
}

private fun askOnline(endpoint: String, model: String, apiKey: String, prompt: String): String {
    require(endpoint.startsWith("https://")) { "নিরাপত্তার জন্য HTTPS ঠিকানা ব্যবহার করুন।" }
    val connection = (URL(endpoint).openConnection() as HttpsURLConnection).apply {
        requestMethod = "POST"; connectTimeout = 15000; readTimeout = 30000; doOutput = true
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Authorization", "Bearer $apiKey")
    }
    try {
        val body = JSONObject().put("model", model)
            .put("messages", JSONArray()
                .put(JSONObject().put("role", "system").put("content", "You are Alaina, a helpful Bengali family assistant. Reply clearly in Bengali. For medical, legal or financial issues, give general information and encourage qualified help; never claim certainty."))
                .put(JSONObject().put("role", "user").put("content", prompt)))
            .put("temperature", 0.5)
        OutputStreamWriter(connection.outputStream, Charsets.UTF_8).use { it.write(body.toString()) }
        val response = (if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream)
            .bufferedReader(Charsets.UTF_8).use { it.readText() }
        if (connection.responseCode !in 200..299) {
            val detail = try { JSONObject(response).optJSONObject("error")?.optString("message") } catch (_: Exception) { null }
            throw IllegalStateException(detail?.takeIf { it.isNotBlank() } ?: "সার্ভার উত্তর দেয়নি (${connection.responseCode})")
        }
        return JSONObject(response).getJSONArray("choices").getJSONObject(0).getJSONObject("message").getString("content").trim()
    } finally { connection.disconnect() }
}

@Composable
private fun AssistantHome(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("alaina_settings", Context.MODE_PRIVATE) }
    val scope = rememberCoroutineScope()
    var message by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("আসসালামু আলাইকুম! আমি আলাইনা। অনলাইন AI চালাতে অভিভাবক সেটিংসে Gemini API key দিন। ইন্টারনেট না থাকলে সীমিত অফলাইন সহায়তা পাবেন।") }
    var endpoint by remember { mutableStateOf(prefs.getString("endpoint", "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions") ?: "") }
    var model by remember { mutableStateOf(prefs.getString("model", "gemini-2.5-flash") ?: "") }
    var apiKey by remember { mutableStateOf(SecureKeyStore.read(ctx)) }
    var showSettings by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var modelReady by remember { mutableStateOf(LocalOfflineAI.isDownloaded(ctx)) }
    var downloading by remember { mutableStateOf(false) }
    var downloadProgress by remember { mutableFloatStateOf(0f) }
    var offlineStatus by remember { mutableStateOf(if (modelReady) "অফলাইন AI মডেল প্রস্তুত" else "অফলাইন AI মডেল এখনো ডাউনলোড হয়নি") }
    Column(modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().background(Pale).padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("পরিবারের সহকারী 🤖", fontSize = 23.sp, fontWeight = FontWeight.Bold, color = Ink)
                Text(if (apiKey.isNotBlank()) "অনলাইন AI সেটআপ করা আছে" else if (modelReady) "প্রকৃত অফলাইন AI প্রস্তুত" else "অফলাইন AI মডেল ডাউনলোড করুন", color = Color.Gray, fontSize = 12.sp)
            }
            IconButton(onClick = { showSettings = true }) { Icon(Icons.Default.Settings, "সেটিংস", tint = Purple) }
        }
        Column(Modifier.weight(1f).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Pale)) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("ফোনের ভেতরে অফলাইন AI", fontWeight = FontWeight.Bold, color = Ink)
                    Text(offlineStatus, color = Ink, fontSize = 13.sp)
                    if (downloading) {
                        LinearProgressIndicator(progress = { downloadProgress }, modifier = Modifier.fillMaxWidth())
                        Text("মডেল ডাউনলোড: " + (downloadProgress * 100).toInt() + "%", color = Ink, fontSize = 12.sp)
                    } else if (!modelReady) {
                        Text("প্রথমবার প্রায় ৬১৪ MB ডাউনলোড হবে। এরপর ইন্টারনেট ছাড়াই ব্যবহার করা যাবে।", color = Ink, fontSize = 12.sp)
                        Button(enabled = !busy, onClick = {
                            downloading = true; busy = true; offlineStatus = "অফলাইন AI মডেল ডাউনলোড হচ্ছে..."
                            scope.launch {
                                try {
                                    LocalOfflineAI.downloadAndInitialize(ctx) { done, total -> downloadProgress = (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) }
                                    modelReady = true; offlineStatus = "অফলাইন AI প্রস্তুত—ইন্টারনেট ছাড়াই প্রশ্ন করুন।"
                                } catch (e: Exception) { offlineStatus = "ডাউনলোড/চালু করা যায়নি: " + (e.message ?: "আবার চেষ্টা করুন") }
                                finally { downloading = false; busy = false }
                            }
                        }) { Text("অফলাইন AI ডাউনলোড ও চালু করুন") }
                    } else { Text("মডেল ফোনে সংরক্ষিত। অফলাইন প্রশ্নের জন্য প্রস্তুত।", color = Ink, fontSize = 12.sp) }
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Text(answer, Modifier.padding(16.dp), color = Ink, lineHeight = 22.sp)
            }
            if (busy) CircularProgressIndicator(Modifier.align(Alignment.CenterHorizontally))
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(10.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("এখানে লিখুন...") }, shape = RoundedCornerShape(16.dp), maxLines = 3)
            IconButton(enabled = !busy, onClick = {
                val q = message.trim()
                if (q.isNotEmpty()) {
                    message = ""
                    busy = true
                    scope.launch {
                        answer = try {
                            if (apiKey.isNotBlank()) {
                                try { withContext(Dispatchers.IO) { askOnline(endpoint, model, apiKey, q) } }
                                catch (onlineError: Exception) {
                                    if (modelReady) LocalOfflineAI.ask(ctx, q)
                                    else "অনলাইন AI পাওয়া যায়নি: " + (onlineError.message ?: "সংযোগ সমস্যা") + "\n\nঅফলাইন AI চালাতে আগে মডেলটি ডাউনলোড করুন।"
                                }
                            } else if (modelReady) LocalOfflineAI.ask(ctx, q)
                            else "প্রকৃত অফলাইন AI চালাতে আগে উপরের অফলাইন AI ডাউনলোড বোতামে চাপ দিন।"
                        } catch (e: Exception) { "AI চালাতে সমস্যা হয়েছে: " + (e.message ?: "আবার চেষ্টা করুন") }
                        busy = false
                    }
                }
            }) { Icon(Icons.Default.Send, "পাঠান", tint = Purple) }
        }
    }
    if (showSettings) {
        AlertDialog(onDismissRequest = { showSettings = false },
            title = { Text("অভিভাবক সেটিংস") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Google AI Studio থেকে নিজের Gemini API key তৈরি করুন।", fontSize = 12.sp, color = Color.Gray)
                    TextButton(onClick = {
                        endpoint = "https://generativelanguage.googleapis.com/v1beta/openai/chat/completions"
                        model = "gemini-2.5-flash"
                        openWeb(ctx, "https://aistudio.google.com/app/apikey")
                    }) { Text("১) Gemini API key তৈরি করুন") }
                    OutlinedTextField(endpoint, { endpoint = it }, label = { Text("API URL") }, singleLine = true)
                    OutlinedTextField(model, { model = it }, label = { Text("মডেল") }, singleLine = true)
                    OutlinedTextField(apiKey, { apiKey = it }, label = { Text("API key এখানে পেস্ট করুন") }, singleLine = true)
                }
            },
            confirmButton = { TextButton(onClick = {
                prefs.edit().putString("endpoint", endpoint.trim()).putString("model", model.trim()).apply()
                SecureKeyStore.save(ctx, apiKey.trim())
                showSettings = false
                answer = if (apiKey.isBlank()) "API key মুছে ফেলা হয়েছে। এখন সীমিত অফলাইন সহায়তা চালু।" else "সেটিংস নিরাপদে সংরক্ষণ করা হয়েছে। এখন অনলাইন AI ব্যবহার করতে পারবেন।"
            }) { Text("সংরক্ষণ") } },
            dismissButton = { TextButton(onClick = { showSettings = false }) { Text("বাতিল") } },
            containerColor = Color.White)
    }
}

private fun localReply(question: String): String {
    val q = question.lowercase()
    return when {
        q.contains("আসসালামু") || q.contains("সালাম") -> "ওয়ালাইকুম আসসালাম! আপনাকে স্বাগতম। কী বিষয়ে সাহায্য দরকার?"
        q.contains("সময়") || q.contains("কয়টা") -> "আমি এখন আপনার ফোনের স্থানীয় সময় সরাসরি পড়তে পারি না। ফোনের ঘড়ি দেখুন।"
        q.contains("গল্প") -> "গল্পের ট্যাবে আলাইনার জন্য কয়েকটি ছোট শিক্ষণীয় গল্প আছে। একটি গল্পে চাপ দিলে পুরো গল্প পড়তে পারবেন।"
        q.contains("ইন্টারনেট") || q.contains("ওয়াইফাই") -> "অনলাইন AI চালাতে স্থিতিশীল ইন্টারনেট এবং অভিভাবক সেটিংসে API তথ্য প্রয়োজন। ইন্টারনেট না থাকলে সীমিত অফলাইন উত্তর কাজ করবে।"
        q.contains("শিশু") || q.contains("ভিডিও") -> "শিশুদের জন্য YouTube Kids-এর Approved content only চালু রাখুন এবং প্রতিটি ভিডিও অভিভাবক আগে যাচাই করুন। সাধারণ YouTube সার্চের ফলাফল সম্পূর্ণ যাচাইকৃত নয়।"
        q.contains("জরুরি") || q.contains("বিপদ") -> "তাৎক্ষণিক বিপদে স্থানীয় জরুরি সেবা বা কাছের বিশ্বস্ত ব্যক্তির সাহায্য নিন।"
        q.contains("আলাইনা") -> "আলাইনার শেখা, গল্প ও বয়স-উপযোগী আনন্দের জন্য নিচের আলাইনা ট্যাবটি ব্যবহার করুন। ভিডিও চালানোর আগে অভিভাবক দেখে নেবেন।"
        q.contains("ধন্যবাদ") -> "আপনাকেও ধন্যবাদ! আবার প্রয়োজন হলে লিখবেন।"
        q.contains("পড়াশোনা") || q.contains("শেখা") -> "ছোট ছোট ধাপে শেখা সবচেয়ে ভালো। আজ ১০ মিনিট ছবি দেখে নতুন শব্দ শেখা, ১০ মিনিট গল্প পড়া এবং ১০ মিনিট আঁকার অনুশীলন করতে পারেন।"
        q.contains("খাবার") || q.contains("রান্না") -> "পরিবারের খাবারে শাকসবজি, ফল, ডাল/প্রোটিন ও পর্যাপ্ত পানি রাখুন। বয়স, অ্যালার্জি ও স্বাস্থ্য অনুযায়ী খাবার বেছে নিন।"
        q.contains("ব্যায়াম") || q.contains("হাঁটা") -> "সুস্থ থাকতে নিয়মিত হালকা হাঁটা ও শরীরচর্চা উপকারী। নিজের সামর্থ্য অনুযায়ী শুরু করুন; ব্যথা বা অসুস্থতা হলে থামুন।"
        q.contains("নিরাপত্তা") || q.contains("সেফটি") -> "শিশুকে একা অনলাইনে রাখবেন না। ব্যক্তিগত তথ্য, ছবি, ঠিকানা বা পাসওয়ার্ড অপরিচিত কারও সঙ্গে শেয়ার করবেন না।"
        q.contains("মন খারাপ") || q.contains("দুশ্চিন্তা") -> "আপনার অনুভূতিকে গুরুত্ব দিন। একটু বিরতি নিন, ধীরে শ্বাস নিন এবং বিশ্বস্ত কারও সঙ্গে কথা বলুন।"
        q.contains("বৃষ্টি") || q.contains("আবহাওয়া") -> "লাইভ আবহাওয়ার তথ্য পেতে ইন্টারনেট ও অনলাইন AI প্রয়োজন। স্থানীয় আবহাওয়ার নির্ভরযোগ্য পূর্বাভাস দেখুন।"
        else -> "আমি এখন অফলাইনে আছি, তাই এই প্রশ্নের নির্ভুল উত্তর দিতে পারছি না। ইন্টারনেট চালু করে অভিভাবক সেটিংসে API key সংরক্ষণ করলে অনলাইন AI-কে জিজ্ঞেস করতে পারবেন।"
    }
}
