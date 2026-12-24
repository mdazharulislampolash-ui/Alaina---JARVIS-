package com.alaina.ai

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
fun Header(title: String, subtitle: String) {
    Column(Modifier.fillMaxWidth().background(Pale).padding(22.dp)) {
        Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = Ink)
        Spacer(Modifier.height(5.dp))
        Text(subtitle, color = Color(0xFF68627A), fontSize = 14.sp)
    }
}

@Composable
fun ResourceCard(title: String, subtitle: String, emoji: String, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White), elevation = CardDefaults.cardElevation(2.dp)) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 29.sp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, color = Ink, fontSize = 16.sp)
                Text(subtitle, color = Color.Gray, fontSize = 13.sp)
            }
            Icon(Icons.Default.PlayCircle, contentDescription = "খুলুন", tint = Purple)
        }
    }
}

@Composable
fun ChildHome(modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    val resources = listOf(
        Triple("শিশুদের নিরাপদ ভিডিও", "YouTube Kids খুলুন", "🎈") to "https://www.youtubekids.com/",
        Triple("বাংলা ছড়া ও গান", "ছড়া ও শিশুতোষ গান", "🎵") to "https://www.youtube.com/results?search_query=বাংলা+শিশুদের+ছড়া",
        Triple("ইংরেজি শেখা", "অক্ষর, সংখ্যা ও শব্দ", "🔤") to "https://www.youtube.com/results?search_query=English+for+kids+learning",
        Triple("বিজ্ঞান ও আঁকাআঁকি", "মজার শেখার ভিডিও", "🪄") to "https://www.youtube.com/results?search_query=kids+science+and+drawing"
    )
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { Header("হ্যালো, আলাইনা! 🌸", "শেখা, গল্প আর আনন্দের ছোট্ট জগৎ") }
        item { Text("আজ কী দেখতে চাও?", Modifier.padding(start = 18.dp, top = 18.dp, bottom = 10.dp), fontSize = 19.sp, fontWeight = FontWeight.Bold, color = Ink) }
        items(resources) { item ->
            ResourceCard(item.first.first, item.first.second, item.first.third) {
                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(item.second)))
            }
            Spacer(Modifier.height(10.dp))
        }
        item { Text("অভিভাবক: ভিডিও চালানোর আগে বিষয়বস্তু দেখে নিন এবং বয়স-উপযোগী parental controls চালু রাখুন।", Modifier.padding(18.dp), color = Color.Gray, fontSize = 12.sp) }
    }
}

@Composable
fun StoryHome(modifier: Modifier = Modifier) {
    val stories = listOf(
        Triple("আলাইনা ও জাদুর বীজ", "একটি ছোট বীজ যত্ন পেয়ে বড় গাছে পরিণত হলো।", "🌱"),
        Triple("সাহসী ছোট্ট পাখি", "বন্ধুকে সাহায্য করতে পাখিটি সাহস দেখাল।", "🐦"),
        Triple("সত্য কথা বলার পুরস্কার", "সত্যবাদিতা যে কত সুন্দর গুণ, সেই গল্প।", "⭐"),
        Triple("রঙধনুর বন্ধুত্ব", "ভিন্ন রঙের বন্ধুরা মিলে সুন্দর পৃথিবী গড়ল।", "🌈")
    )
    LazyColumn(modifier.fillMaxSize(), contentPadding = PaddingValues(bottom = 20.dp)) {
        item { Header("গল্পের ঝুড়ি 📚", "ভালো অভ্যাস, বন্ধুত্ব ও শেখার ছোট গল্প") }
        items(stories) { s ->
            Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 7.dp), shape = RoundedCornerShape(18.dp), colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(s.third, fontSize = 30.sp)
                    Spacer(Modifier.width(12.dp))
                    Column { Text(s.first, fontWeight = FontWeight.Bold, color = Ink); Text(s.second, color = Color.Gray, fontSize = 13.sp) }
                }
            }
        }
    }
}

@Composable
fun AssistantHome(modifier: Modifier = Modifier) {
    var message by remember { mutableStateOf("") }
    var sent by remember { mutableStateOf("") }
    Column(modifier.fillMaxSize()) {
        Header("পরিবারের AI সহকারী 🤖", "বাংলায় প্রশ্ন লিখুন")
        Column(Modifier.weight(1f).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Card(colors = CardDefaults.cardColors(containerColor = Color.White)) {
                Text("আসসালামু আলাইকুম! আমি আলাইনা। কীভাবে সাহায্য করতে পারি?\n\nএটি প্রাথমিক সংস্করণ। লাইভ AI উত্তর চালু করতে নিরাপদ সার্ভার সংযোগ প্রয়োজন।", Modifier.padding(16.dp), color = Ink)
            }
            if (sent.isNotBlank()) Card(colors = CardDefaults.cardColors(containerColor = Pale)) {
                Text("আপনার প্রশ্ন: $sent\n\nএই ডেমোতে এখনো AI সার্ভার যুক্ত হয়নি।", Modifier.padding(16.dp), color = Ink)
            }
        }
        Row(Modifier.fillMaxWidth().background(Color.White).padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(message, { message = it }, Modifier.weight(1f), placeholder = { Text("এখানে লিখুন...") }, shape = RoundedCornerShape(16.dp), maxLines = 3)
            IconButton(onClick = { if (message.isNotBlank()) { sent = message; message = "" } }) { Icon(Icons.Default.Send, contentDescription = "পাঠান", tint = Purple) }
        }
    }
}
