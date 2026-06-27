package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.BluetoothSearching
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Computer
import androidx.compose.material.icons.filled.WorkspacePremium
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Radar
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChatEntity
import com.example.data.local.NearbyUserEntity
import com.example.ui.viewmodel.ChatViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    viewModel: ChatViewModel,
    onNavigateToChat: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) } // 0=Chats, 1=Channels, 2=Mesh, 3=AI, 4=Profile, 5=Admin
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()
    val adminAdmobEnabled by viewModel.adminAdmobEnabled.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    Scaffold(
        topBar = {
            Surface(tonalElevation = 4.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Default.Chat, null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "LinkChat AI",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (userProfile?.isPremium == true) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Icon(Icons.Default.WorkspacePremium, "Premium", tint = Color(0xFFFFB300), modifier = Modifier.size(16.dp))
                        }
                    }

                    // Hybrid Connection Toggle in Header
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = if (isOfflineMode) "OFFLINE MESH" else "ONLINE CHAT",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isOfflineMode) Color(0xFFFF9800) else Color(0xFF4CAF50),
                            modifier = Modifier.padding(end = 8.dp)
                        )
                        Switch(
                            checked = isOfflineMode,
                            onCheckedChange = { viewModel.toggleOfflineMode() },
                            modifier = Modifier.testTag("mesh_offline_toggle")
                        )
                    }
                }
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    icon = { Icon(Icons.Default.ChatBubbleOutline, "Chats") },
                    label = { Text("Chats", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_chats")
                )
                NavigationBarItem(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    icon = { Icon(Icons.Default.Forum, "Channels") },
                    label = { Text("Feeds", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_channels")
                )
                NavigationBarItem(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    icon = { Icon(Icons.Default.Radar, "Mesh") },
                    label = { Text("Mesh", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_mesh")
                )
                NavigationBarItem(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    icon = { Icon(Icons.Default.AutoAwesome, "AI Space") },
                    label = { Text("AI Space", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_ai")
                )
                NavigationBarItem(
                    selected = selectedTab == 4,
                    onClick = { selectedTab = 4 },
                    icon = { Icon(Icons.Default.Person, "Profile") },
                    label = { Text("Profile", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_profile")
                )
                NavigationBarItem(
                    selected = selectedTab == 5,
                    onClick = { selectedTab = 5 },
                    icon = { Icon(Icons.Default.Computer, "Admin") },
                    label = { Text("Admin", fontSize = 11.sp) },
                    modifier = Modifier.testTag("nav_tab_admin")
                )
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                FloatingActionButton(
                    onClick = { /* Start new chat */ },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White,
                    modifier = Modifier.testTag("home_fab_new_chat")
                ) {
                    Icon(Icons.Default.Send, "New Chat")
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Google AdMob Mock banner if enabled and user is not premium
            if (adminAdmobEnabled && userProfile?.isPremium != true) {
                MockAdmobBanner()
            }

            Box(modifier = Modifier.weight(1f)) {
                when (selectedTab) {
                    0 -> ChatsTab(viewModel, onNavigateToChat)
                    1 -> FeedsTab(viewModel, onNavigateToChat)
                    2 -> MeshTab(viewModel, onNavigateToChat)
                    3 -> AiSpaceTab(viewModel)
                    4 -> ProfileTab(viewModel)
                    5 -> AdminConsoleScreen(viewModel = viewModel)
                }
            }
        }
    }
}

@Composable
fun MockAdmobBanner() {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = Color(0xFFECEFF1)
        ),
        shape = RoundedCornerShape(0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .height(50.dp)
            .testTag("admob_banner")
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .background(Color.Gray, RoundedCornerShape(3.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("Ad", fontSize = 9.sp, color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Upgrade to LinkChat Premium to remove ads and unlock smart features!",
                    fontSize = 11.sp,
                    color = Color.DarkGray,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// TAB 0: Chats (Direct & Groups)
@Composable
fun ChatsTab(
    viewModel: ChatViewModel,
    onNavigateToChat: () -> Unit
) {
    val chats by viewModel.chats.collectAsState()
    var searchQuery by remember { mutableStateOf("") }

    val filteredChats = chats.filter {
        it.type in listOf("DIRECT", "GROUP") &&
        (it.name.contains(searchQuery, ignoreCase = true) || it.lastMessageText.contains(searchQuery, ignoreCase = true))
    }

    Column(modifier = Modifier.fillMaxSize()) {
        // Search Bar
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search messages, groups, or people...") },
            leadingIcon = { Icon(Icons.Default.Search, null) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .testTag("chats_search_input")
        )

        if (filteredChats.isEmpty()) {
            EmptyStateView(
                title = "No Conversations Yet",
                desc = "Search for a user or start a new chat by hitting the Floating Action Button!"
            )
        } else {
            LazyColumn(
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                // Pinned Section Header
                val pinnedChats = filteredChats.filter { it.isPinned }
                val unpinnedChats = filteredChats.filter { !it.isPinned }

                if (pinnedChats.isNotEmpty()) {
                    item {
                        Text(
                            text = "PINNED CHATS",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(pinnedChats) { chat ->
                        ChatItemRow(chat = chat, isPinned = true) {
                            viewModel.selectChat(chat.id)
                            onNavigateToChat()
                        }
                    }
                    item { Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f), modifier = Modifier.padding(vertical = 8.dp)) }
                }

                if (unpinnedChats.isNotEmpty()) {
                    item {
                        Text(
                            text = "ALL MESSAGES",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                        )
                    }
                    items(unpinnedChats) { chat ->
                        ChatItemRow(chat = chat, isPinned = false) {
                            viewModel.selectChat(chat.id)
                            onNavigateToChat()
                        }
                    }
                }
            }
        }
    }
}

// TAB 1: Channels & Communities Feeds
@Composable
fun FeedsTab(
    viewModel: ChatViewModel,
    onNavigateToChat: () -> Unit
) {
    val chats by viewModel.chats.collectAsState()
    val channels = chats.filter { it.type == "CHANNEL" }
    val communities = chats.filter { it.type == "COMMUNITY" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        // Channels Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Forum, null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Broadcast Channels", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Text("Get real-time bulletins and updates from official organizations.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))

        Spacer(modifier = Modifier.height(12.dp))

        if (channels.isEmpty()) {
            Text("No Channels followed.", fontSize = 13.sp, color = Color.Gray)
        } else {
            channels.forEach { chan ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            viewModel.selectChat(chan.id)
                            onNavigateToChat()
                        }
                ) {
                    ChatItemRowContent(chat = chan)
                }
            }
        }

        Spacer(modifier = Modifier.height(28.dp))

        // Communities Section
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Groups, null, tint = Color(0xFF00BCD4))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Shared Communities", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        Text("Large collaborative discussion assemblies grouped by topics.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 2.dp))

        Spacer(modifier = Modifier.height(12.dp))

        if (communities.isEmpty()) {
            Text("No Communities joined.", fontSize = 13.sp, color = Color.Gray)
        } else {
            communities.forEach { comm ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clickable {
                            viewModel.selectChat(comm.id)
                            onNavigateToChat()
                        }
                ) {
                    ChatItemRowContent(chat = comm)
                }
            }
        }
    }
}

// TAB 2: Offline Mesh Scanner
@Composable
fun MeshTab(
    viewModel: ChatViewModel,
    onNavigateToChat: () -> Unit
) {
    val isScanning by viewModel.isScanning.collectAsState()
    val nearbyUsers by viewModel.nearbyUsers.collectAsState()
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()

    // Pulsating radar scanning circles
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val radarPulse by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "pulse"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Radar Visualization
        Box(
            modifier = Modifier
                .size(200.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.05f)),
            contentAlignment = Alignment.Center
        ) {
            if (isScanning) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        color = Color(0xFFFF9800).copy(alpha = 1f - radarPulse),
                        radius = (size.minDimension / 2) * radarPulse,
                        center = center
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(if (isOfflineMode) Color(0xFFFF9800) else MaterialTheme.colorScheme.primary),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.BluetoothSearching,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(36.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = if (isScanning) "Scanning for Nearby Mesh Nodes..." else "Offline Mesh Communication",
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "LinkChat automatically maps close-range nodes using Bluetooth and Wi-Fi Direct. No cellular tower or internet connection required.",
            fontSize = 12.sp,
            color = Color.Gray,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 16.dp).padding(top = 6.dp),
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Trigger scan button
        Button(
            onClick = { viewModel.startNearbyScan() },
            colors = ButtonDefaults.buttonColors(
                containerColor = if (isOfflineMode) Color(0xFFFF9800) else MaterialTheme.colorScheme.primary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("mesh_scan_button")
        ) {
            Text(if (isScanning) "Searching..." else "Scan for Nearby Peers", fontWeight = FontWeight.Bold)
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Nearby list
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Discovered Nearby Nodes", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text("${nearbyUsers.size} Peer(s) Found", fontSize = 11.sp, color = Color.Gray)
        }

        Spacer(modifier = Modifier.height(12.dp))

        if (nearbyUsers.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                contentAlignment = Alignment.Center
            ) {
                Text("No nodes found. Hit 'Scan' to discover peers.", fontSize = 12.sp, color = Color.Gray)
            }
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(nearbyUsers) { user ->
                    NearbyPeerRow(user = user) {
                        viewModel.selectChat(user.id)
                        onNavigateToChat()
                    }
                }
            }
        }
    }
}

// TAB 3: AI Assistant Space
@Composable
fun AiSpaceTab(viewModel: ChatViewModel) {
    val chatbotHistory by viewModel.chatbotHistory.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val aiUsageCount by viewModel.aiUsageCount.collectAsState()
    var question by remember { mutableStateOf("") }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        // AI Telemetry Dashboard Widget
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFFE91E63).copy(alpha = 0.05f)),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier.size(40.dp).clip(CircleShape).background(Color(0xFFE91E63).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFE91E63))
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("AI Space Telemetry", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
                    Text("Total successful local AI translations, rephrase operations, and summarizations.", fontSize = 11.sp, color = Color.Gray)
                }
                Text("$aiUsageCount Tokens", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFFC2185B))
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chats block
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
        ) {
            LazyColumn(
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(chatbotHistory) { turn ->
                    val isUser = turn.second
                    val align = if (isUser) Alignment.End else Alignment.Start
                    val bubbleBg = if (isUser) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
                    val textCol = if (isUser) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
                    
                    Column(modifier = Modifier.fillMaxWidth(), horizontalAlignment = align) {
                        Text(
                            text = if (isUser) "You" else "LinkChat AI Assistant",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.Gray,
                            modifier = Modifier.padding(bottom = 2.dp, start = 4.dp, end = 4.dp)
                        )
                        Card(
                            colors = CardDefaults.cardColors(containerColor = bubbleBg),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.widthIn(max = 260.dp)
                        ) {
                            Text(
                                text = turn.first,
                                fontSize = 13.sp,
                                color = textCol,
                                modifier = Modifier.padding(12.dp)
                            )
                        }
                    }
                }

                if (isAiLoading) {
                    item {
                        Text("Thinking...", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(6.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Presets row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AssistChip(
                onClick = { viewModel.askAiAssistant("Write a formal apology for missing a design meeting.") },
                label = { Text("Write Apology", fontSize = 10.sp) }
            )
            AssistChip(
                onClick = { viewModel.askAiAssistant("Explain in simple terms what hybrid Bluetooth mesh is.") },
                label = { Text("What is Mesh?", fontSize = 10.sp) }
            )
            AssistChip(
                onClick = { viewModel.clearAssistantChat() },
                label = { Text("Clear Chat", fontSize = 10.sp) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Input row
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                placeholder = { Text("Ask LinkChat AI...") },
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.weight(1f).testTag("ai_assistant_input")
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (question.isNotBlank()) {
                        viewModel.askAiAssistant(question)
                        question = ""
                    }
                },
                modifier = Modifier.size(48.dp).clip(CircleShape).background(Color(0xFFE91E63)).testTag("ai_assistant_send")
            ) {
                Icon(Icons.Default.Send, "Ask", tint = Color.White)
            }
        }
    }
}

// TAB 4: Profile Settings & Premium upgrade
@Composable
fun ProfileTab(viewModel: ChatViewModel) {
    val userProfile by viewModel.userProfile.collectAsState()
    var name by remember { mutableStateOf(userProfile?.name ?: "Sarah Miller") }
    var username by remember { mutableStateOf(userProfile?.username ?: "sarah_miller") }
    var bio by remember { mutableStateOf(userProfile?.bio ?: "Hey there!") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar Placeholder
        Box(
            modifier = Modifier
                .size(100.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Person, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(56.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(text = userProfile?.name ?: "Sarah Miller", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        Text(text = "@${userProfile?.username ?: "sarah_miller"}", fontSize = 13.sp, color = Color.Gray)

        Spacer(modifier = Modifier.height(24.dp))

        // Premium Promo Banner
        if (userProfile?.isPremium != true) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFD54F).copy(alpha = 0.2f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFFFFB300))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("LinkChat AI Premium", fontWeight = FontWeight.Bold, color = Color(0xFF8D6E63))
                    }
                    Text("Unlock unlimited direct Gemini translation, complete thread summaries, and zero ads.", fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { viewModel.buyPremium() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFB300)),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.fillMaxWidth().height(40.dp).testTag("premium_upgrade_button")
                    ) {
                        Text("Upgrade to Premium • $4.99/mo", fontWeight = FontWeight.Bold, color = Color.DarkGray)
                    }
                }
            }
        } else {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF4CAF50).copy(alpha = 0.15f)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.WorkspacePremium, null, tint = Color(0xFF4CAF50))
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text("Premium Member Active", fontWeight = FontWeight.Bold, color = Color(0xFF2E7D32))
                        Text("All smart AI capabilities are fully unlocked.", fontSize = 11.sp, color = Color.Gray)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Editable profile settings
        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Display Name") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("profile_edit_name")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("profile_edit_username")
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value = bio,
            onValueChange = { bio = it },
            label = { Text("Bio") },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("profile_edit_bio")
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = { viewModel.updateProfile(name, username, bio) },
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("profile_save_button")
        ) {
            Text("Save Profile Settings")
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logout
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { viewModel.logout() }
                .padding(vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(Icons.Default.Logout, null, tint = Color(0xFFD32F2F))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Sign Out", fontWeight = FontWeight.Bold, color = Color(0xFFD32F2F))
        }
    }
}

@Composable
fun ChatItemRow(
    chat: ChatEntity,
    isPinned: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = chat.name.take(1).uppercase(),
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                    fontSize = 18.sp
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = chat.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(chat.lastMessageTime)),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isPinned) {
                        Icon(Icons.Default.PushPin, "Pinned", tint = Color.Gray, modifier = Modifier.size(12.dp).padding(end = 4.dp))
                    }
                    Text(
                        text = chat.lastMessageText,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun ChatItemRowContent(chat: ChatEntity) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Text(chat.name.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(chat.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(chat.bio, fontSize = 11.sp, color = Color.Gray, maxLines = 1)
        }
    }
}

@Composable
fun NearbyPeerRow(
    user: NearbyUserEntity,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable { onClick() }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Color(0xFFFF9800).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text(user.name.take(1), fontWeight = FontWeight.Bold, color = Color(0xFFFF9800))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(user.name, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (user.connectionType == "BLUETOOTH") Icons.Default.Bluetooth else Icons.Default.Wifi,
                        contentDescription = null,
                        tint = Color(0xFFFF9800),
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "Peer via ${user.connectionType} • ${user.distanceMeters}m away",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }
            }
            Icon(Icons.Default.Send, "Chat", tint = Color(0xFFFF9800), modifier = Modifier.size(16.dp))
        }
    }
}

@Composable
fun EmptyStateView(title: String, desc: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.ChatBubbleOutline, null, modifier = Modifier.size(64.dp), tint = Color.LightGray)
            Spacer(modifier = Modifier.height(16.dp))
            Text(title, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onBackground)
            Text(
                desc,
                fontSize = 12.sp,
                color = Color.Gray,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 12.dp).padding(top = 4.dp)
            )
        }
    }
}
