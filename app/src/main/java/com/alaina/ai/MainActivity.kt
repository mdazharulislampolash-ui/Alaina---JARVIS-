package com.alaina.ai

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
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
        ChildResource("বাংলা ছড়া ও গান", "বাংলা ছড়া, বর্ণ ও শিশুতোষ গান", "🎵", "https://www.youtube.com/results?search_query=বাংলা+শিশুদের+ছড়া+নিরাপদ"),
        ChildResource("ইংরেজি শেখা", "ABC, সংখ্যা ও সহজ শব্দ", "🔤", "https://www.youtube.com/results?search_query=English+learning+for+preschool+kids"),
        ChildResource("বিজ্ঞান ও প্রকৃতি", "প্রকৃতি, প্রাণী ও সহজ বিজ্ঞান", "🌱", "https://www.youtube.com/results?search_query=science+for+preschool+kids"),
        ChildResource("আঁকাআঁকি ও হাতের কাজ", "রং, ছবি আঁকা ও সহজ craft", "🎨", "https://www.youtube.com/results?search_query=drawing+and+craft+for+preschool+kids")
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
                Text("অভিভাবকের জন্য: ভিডিও চালানোর আগে নিজে দেখে নিন। সম্ভব হলে YouTube Kids-এ Approved content only / বয়স-উপযোগী parental controls ব্যবহার করুন। সাধারণ YouTube সার্চে অনুপযুক্ত ভিডিও আসতে পারে।",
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

@Composable
private fun AssistantHome(modifier: Modifier = Modifier) {
    var message by remember { mutableStateOf("") }
    var answer by remember { mutableStateOf("আসসালামু আলাইকুম! আমি আলাইনা। সাধারণ কিছু বিষয়ে সাহায্য করতে পারি। তবে এই সংস্করণে ইন্টারনেটভিত্তিক AI এখনো যুক্ত হয়নি।") }
    Column(modifier.fillMaxSize()) {
        Header("পরিবারের সহকারী 🤖", "বাংলায় লিখুন—আমি পরিচিত কিছু বিষয়ে উত্তর দিতে পারি")
        Column(Modifier.weight(1f).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Text(answer, Modifier.padding(16.dp), color = Ink, lineHeight = 22.sp)
            }
            Text("নোট: এটি এখনো পূর্ণ AI চ্যাট নয়। জটিল বা নতুন তথ্যের জন্য লাইভ AI সার্ভার সংযোগ প্রয়োজন।", color = Color.Gray, fontSize = 12.sp)
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(value = message, onValueChange = { message = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("এখানে লিখুন...") }, shape = RoundedCornerShape(16.dp), maxLines = 3)
            IconButton(onClick = {
                if (message.isNotBlank()) {
                    answer = localReply(message.trim())
                    message = ""
                }
            }) { Icon(Icons.Default.Send, contentDescription = "পাঠান", tint = Purple) }
        }
    }
}

private fun localReply(question: String): String {
    val q = question.lowercase()
    return when {
        q.contains("আসসালামু") || q.contains("সালাম") -> "ওয়ালাইকুম আসসালাম! আপনাকে স্বাগতম। কী বিষয়ে সাহায্য দরকার?"
        q.contains("সময়") || q.contains("কয়টা") -> "আমি এখন আপনার ফোনের স্থানীয় সময় সরাসরি পড়তে পারি না। ফোনের ঘড়ি দেখুন।"
        q.contains("গল্প") -> "গল্পের ট্যাবে আলাইনার জন্য কয়েকটি ছোট শিক্ষণীয় গল্প আছে। একটি গল্পে চাপ দিলে পুরো গল্প পড়তে পারবেন।"
        q.contains("আলাইনা") -> "আলাইনার শেখা, গল্প ও বয়স-উপযোগী আনন্দের জন্য নিচের আলাইনা ট্যাবটি ব্যবহার করুন। ভিডিও চালানোর আগে অভিভাবক দেখে নেবেন।"
        q.contains("ধন্যবাদ") -> "আপনাকেও ধন্যবাদ! আবার প্রয়োজন হলে লিখবেন।"
        else -> "আপনার প্রশ্নটি পেয়েছি: “$question”। এই সংস্করণে এখনো লাইভ AI সংযোগ নেই, তাই নির্ভরযোগ্য উত্তর তৈরি করতে পারছি না। পূর্ণ AI সুবিধার জন্য নিরাপদ সার্ভার সংযোগ স্থাপন করতে হবে।"
    }
}
