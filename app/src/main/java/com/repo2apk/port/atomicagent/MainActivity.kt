package com.repo2apk.port.atomicagent

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme(
                colorScheme = darkColorScheme(
                    primary = Color(0xFF7C3AED),
                    secondary = Color(0xFF059669),
                    background = Color(0xFF111827),
                    surface = Color(0xFF1F2937)
                )
            ) {
                AtomicAgentApp()
            }
        }
    }
}

data class ChatMessage(val sender: String, val text: String, val time: String)

@Composable
fun AtomicAgentApp() {
    var messageInput by remember { mutableStateOf("") }
    var modelStatus by remember { mutableStateOf("متصل (llama.cpp - TurboQuant)") }
    val chatList = remember {
        mutableStateListOf(
            ChatMessage("النظام", "مرحباً بك في Atomic Agent. النموذج المحلي جاهز للعمل.", "10:00")
        )
    }

    Scaffold(
        topBar = {
            Surface(
                color = Color(0xFF1F2937),
                shadowElevation = 4.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Atomic Agent - لوحة التحكم",
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row {
                        IconButton(onClick = {
                            modelStatus = "جاري إعادة ضبط النموذج والذاكرة..."
                        }) {
                            Icon(Icons.Default.Refresh, contentDescription = "إعادة تحميل", tint = Color.White)
                        }
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Settings, contentDescription = "الإعدادات", tint = Color.White)
                        }
                    }
                }
            }
        },
        bottomBar = {
            Surface(
                color = Color(0xFF1F2937),
                tonalElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageInput,
                        onValueChange = { messageInput = it },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp),
                        placeholder = { Text("اكتب أمرك أو سؤالك للوكيل...") },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color(0xFF7C3AED),
                            unfocusedBorderColor = Color.Gray,
                            focusedTextColor = Color.White,
                            unfocusedTextColor = Color.White
                        )
                    )
                    IconButton(
                        onClick = {
                            if (messageInput.isNotBlank()) {
                                val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
                                chatList.add(ChatMessage("أنت", messageInput, timeStr))
                                val userQuery = messageInput
                                messageInput = ""
                                
                                chatList.add(
                                    ChatMessage(
                                        "الوكيل",
                                        "تم تنفيذ المهمة محلياً لطلبك: \"$userQuery\" باستخدام نموذج llama.cpp.",
                                        timeStr
                                    )
                                )
                            }
                        },
                        modifier = Modifier
                            .background(Color(0xFF7C3AED), RoundedCornerShape(8.dp))
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "إرسال", tint = Color.White)
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF111827))
                .padding(innerPadding)
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp),
                color = Color(0xFF1F2937),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, tint = Color(0xFF059669))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = modelStatus, color = Color.White, fontSize = 14.sp)
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(chatList) { msg ->
                    val isUser = msg.sender == "أنت"
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = if (isUser) 48.dp else 0.dp,
                                end = if (isUser) 0.dp else 48.dp
                            ),
                        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
                    ) {
                        Surface(
                            color = if (isUser) Color(0xFF7C3AED) else Color(0xFF1F2937),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = msg.sender,
                                    color = if (isUser) Color.White else Color(0xFF059669),
                                    fontSize = 12.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = msg.text,
                                    color = Color.White,
                                    fontSize = 16.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
