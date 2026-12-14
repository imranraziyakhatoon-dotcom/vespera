@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
package com.imranalam.vespera

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch

private val Bg = Color(0xFF090B14)
private val Panel = Color(0xFF171A2A)
private val Accent = Color(0xFF9B7BFF)
private val Muted = Color(0xFF9BA0B5)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val store = LocalStore(this)
        val api = TelegramApi()
        setContent { VesperaApp(store, api) }
    }
}

@Composable
private fun VesperaApp(store: LocalStore, api: TelegramApi) {
    var page by remember { mutableStateOf(if (store.username().isBlank()) "Welcome" else "Camera") }
    var currentUser by remember { mutableStateOf(store.username()) }
    var peer by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    MaterialTheme(colorScheme = darkColorScheme(primary = Accent, background = Bg, surface = Panel)) {
        Surface(Modifier.fillMaxSize(), color = Bg) {
            Column {
                Row(Modifier.fillMaxWidth().padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text("◈", color = Accent, fontSize = 30.sp, fontWeight = FontWeight.Black)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("VESPERA", color = Color.White, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
                        Text("Made by Imran Alam", color = Muted, fontSize = 11.sp)
                    }
                    Spacer(Modifier.weight(1f))
                    Text("●", color = Color(0xFF6FE0A5))
                }
                when (page) {
                    "Welcome" -> WelcomeScreen(onDone = { name, password ->
                        store.setUser(name, password); currentUser = name; page = "Camera"
                    })
                    "Camera" -> CameraScreen(status)
                    "Chats" -> ChatsScreen(store, onOpen = { peer = it; page = "Conversation" })
                    "Search" -> SearchScreen(store, onAdd = { name, id -> store.savePeer(name, id); status = "Saved $name" })
                    "Profile" -> ProfileScreen(currentUser, store, onLogout = {
                        store.signOut(); currentUser = ""; page = "Welcome"
                    }, onClear = { store.clearChats(); status = "Local chats cleared" })
                    "Conversation" -> ChatScreen(peer, store, api, onBack = { page = "Chats" }, onStatus = { status = it })
                }
                if (page != "Welcome" && page != "Conversation") {
                    Spacer(Modifier.weight(1f))
                    NavigationBar(containerColor = Panel) {
                        listOf("Camera", "Chats", "Search", "Profile").forEach { item ->
                            NavigationBarItem(selected = page == item, onClick = { page = item },
                                icon = { Icon(when(item) { "Camera" -> Icons.Default.CameraAlt; "Chats" -> Icons.Default.Chat; "Search" -> Icons.Default.Search; else -> Icons.Default.Person }, null) },
                                label = { Text(item) })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WelcomeScreen(onDone: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }; var pass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().padding(24.dp), verticalArrangement = Arrangement.Center) {
        Text("Your private little universe.", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
        Text("Create a local Vespera profile", color = Muted)
        Spacer(Modifier.height(24.dp))
        OutlinedTextField(name, { name = it }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pass, { pass = it }, label = { Text("Password") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            if (name.matches(Regex("[A-Za-z0-9_]{3,20}")) && pass.length >= 6) {
                // Local-only prototype credential marker; never use this for sensitive accounts.
                onDone(name, pass)
            } else confirm = true
        }, modifier = Modifier.fillMaxWidth()) { Text("Continue") }
        if (confirm) Text("Username: 3–20 letters/numbers/underscore; password: 6+ characters.", color = Color(0xFFFFB86B))
        Text("Personal prototype. Accounts are stored on this device only.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun CameraScreen(status: String) {
    Column(Modifier.fillMaxSize().padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("Your moment, your mood.", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(20.dp))
        Box(Modifier.fillMaxWidth().weight(1f).background(Panel, RoundedCornerShape(30.dp)), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Default.CameraAlt, null, tint = Accent, modifier = Modifier.size(64.dp))
                Text("Camera preview placeholder", color = Color.White)
                Text("Camera capture integration is not included in this starter build.", color = Muted, fontSize = 12.sp)
            }
        }
        Spacer(Modifier.height(16.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Warm", "Vintage", "B&W", "Neon").forEach { AssistChip(onClick = {}, label = { Text(it) }) }
        }
        if (status.isNotBlank()) Text(status, color = Muted)
    }
}

@Composable
private fun ChatsScreen(store: LocalStore, onOpen: (String) -> Unit) {
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Your chats", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Saved conversations on this device", color = Muted)
        Spacer(Modifier.height(14.dp))
        val names = store.peers()
        if (names.isEmpty()) Text("No chats yet. Add a friend from Search using their Telegram chat ID.", color = Muted)
        LazyColumn { items(names) { name ->
            Row(Modifier.fillMaxWidth().clickable { onOpen(name) }.padding(vertical = 14.dp), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(44.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) { Text(name.take(1).uppercase(), color = Color.White) }
                Spacer(Modifier.width(12.dp)); Text(name, color = Color.White, fontWeight = FontWeight.SemiBold)
            }
        } }
    }
}

@Composable
private fun SearchScreen(store: LocalStore, onAdd: (String, String) -> Unit) {
    var name by remember { mutableStateOf("") }; var chatId by remember { mutableStateOf("") }
    Column(Modifier.fillMaxSize().padding(20.dp)) {
        Text("Find your people", color = Color.White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("Telegram-only setup: friends must start your bot first.", color = Muted)
        Spacer(Modifier.height(18.dp))
        OutlinedTextField(name, { name = it }, label = { Text("Friend's Vespera username") }, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(chatId, { chatId = it }, label = { Text("Friend's Telegram chat ID") }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))
        Button(onClick = { if (name.isNotBlank() && chatId.matches(Regex("-?[0-9]+"))) onAdd(name, chatId) }, modifier = Modifier.fillMaxWidth()) { Text("Save friend") }
        Text("Username discovery is manual in this bot-only build; Telegram Bot API cannot search a bot's historical user records.", color = Muted, fontSize = 12.sp)
    }
}

@Composable
private fun ChatScreen(peer: String, store: LocalStore, api: TelegramApi, onBack: () -> Unit, onStatus: (String) -> Unit) {
    var message by remember { mutableStateOf("") }
    var refresh by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, null, tint = Color.White) }
            Text(peer, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 20.sp)
        }
        val history = remember(peer, refresh) { store.chat(peer) }
        LazyColumn(Modifier.weight(1f), reverseLayout = true) {
            items((0 until history.length()).map { history.getJSONObject(it) }.reversed()) { item ->
                Column(Modifier.fillMaxWidth().padding(vertical = 5.dp), horizontalAlignment = if (item.optString("from") == store.username()) Alignment.End else Alignment.Start) {
                    Surface(color = Panel, shape = RoundedCornerShape(16.dp)) {
                        Text(item.optString("text"), color = Color.White, modifier = Modifier.padding(12.dp))
                    }
                    Text(java.text.DateFormat.getTimeInstance(java.text.DateFormat.SHORT).format(java.util.Date(item.optLong("time"))), color = Muted, fontSize = 10.sp)
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(message, { message = it }, modifier = Modifier.weight(1f), placeholder = { Text("Message...") })
            IconButton(onClick = {
                val target = store.peerChatId(peer)
                if (message.isNotBlank() && target != null) {
                    val outgoing = message
                    store.saveChat(peer, outgoing); message = ""; refresh++
                    onStatus("Sending…")
                    scope.launch {
                        val result = api.sendText(target, outgoing)
                        onStatus(result.fold({ "Sent via Telegram" }, { "Send failed: ${it.message}" }))
                    }
                } else onStatus("Friend chat ID missing. Add it in Search.")
            }) { Icon(Icons.Default.Send, null, tint = Accent) }
        }
    }
}

@Composable
private fun ProfileScreen(user: String, store: LocalStore, onLogout: () -> Unit, onClear: () -> Unit) {
    Column(Modifier.fillMaxSize().padding(22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(90.dp).background(Accent, CircleShape), contentAlignment = Alignment.Center) {
            Text(user.take(1).uppercase(), color = Color.White, fontSize = 38.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.height(12.dp))
        Text(user, color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text("Made by Imran Alam", color = Accent)
        Spacer(Modifier.height(24.dp))
        Text("Private circle • Personal prototype", color = Muted)
        Spacer(Modifier.height(20.dp))
        OutlinedButton(onClick = onClear, modifier = Modifier.fillMaxWidth()) { Text("Clear Local Chats") }
        Button(onClick = onLogout, modifier = Modifier.fillMaxWidth()) { Text("Sign Out") }
        Text("Vespera 1.0 • About", color = Muted, fontSize = 12.sp)
    }
}
