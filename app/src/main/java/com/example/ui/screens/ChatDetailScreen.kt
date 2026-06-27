package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContactPage
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Photo
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.Wifi
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.ChatEntity
import com.example.data.local.MessageEntity
import com.example.ui.viewmodel.ChatViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatDetailScreen(
    viewModel: ChatViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val activeChatId by viewModel.activeChatId.collectAsState()
    val activeMessages by viewModel.activeMessages.collectAsState()
    val isOfflineMode by viewModel.isOfflineMode.collectAsState()
    val isAiLoading by viewModel.isAiLoading.collectAsState()
    val smartReplies by viewModel.smartReplies.collectAsState()
    val activeSummary by viewModel.activeSummary.collectAsState()
    val translationMap by viewModel.translationMap.collectAsState()
    val spamScamWarnings by viewModel.spamScamWarnings.collectAsState()

    var chatEntity by remember { mutableStateOf<ChatEntity?>(null) }
    var typedText by remember { mutableStateOf("") }
    var selectedMessageForMenu by remember { mutableStateOf<MessageEntity?>(null) }
    var showAttachmentMenu by remember { mutableStateOf(false) }
    var showRewriteDialog by remember { mutableStateOf(false) }
    var rewriteTextResult by remember { mutableStateOf("") }

    val listState = rememberLazyListState()

    // Retrieve active chat details
    LaunchedEffect(activeChatId) {
        if (activeChatId != null) {
            chatEntity = viewModel.getChatById(activeChatId!!)
        }
    }

    // Scroll to bottom when messages list size changes
    LaunchedEffect(activeMessages.size) {
        if (activeMessages.isNotEmpty()) {
            listState.animateScrollToItem(activeMessages.lastIndex)
        }
    }

    if (chatEntity == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Loading chat details...", color = MaterialTheme.colorScheme.onBackground)
        }
        return
    }

    val currentChat = chatEntity!!

    Scaffold(
        topBar = {
            Surface(
                tonalElevation = 4.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onBack, modifier = Modifier.testTag("chat_detail_back_button")) {
                            Icon(Icons.AutoMirrored.Default.ArrowBack, "Back")
                        }
                        
                        // Avatar
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = currentChat.name.take(1).uppercase(),
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = currentChat.name,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(8.dp)
                                        .clip(CircleShape)
                                        .background(if (isOfflineMode) Color(0xFFFF9800) else Color(0xFF4CAF50))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isOfflineMode) "Offline (Mesh Network)" else "Online",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            }
                        }

                        // Calls
                        IconButton(
                            onClick = { viewModel.initiateCall(currentChat.name, "VOICE") },
                            modifier = Modifier.testTag("chat_action_voice_call")
                        ) {
                            Icon(Icons.Default.Phone, "Voice Call", tint = MaterialTheme.colorScheme.primary)
                        }

                        IconButton(
                            onClick = { viewModel.initiateCall(currentChat.name, "VIDEO") },
                            modifier = Modifier.testTag("chat_action_video_call")
                        ) {
                            Icon(Icons.Default.Videocam, "Video Call", tint = MaterialTheme.colorScheme.primary)
                        }

                        IconButton(
                            onClick = { viewModel.summarizeActiveChat() },
                            modifier = Modifier.testTag("chat_action_summarize")
                        ) {
                            Icon(Icons.Default.AutoAwesome, "AI Summarize", tint = Color(0xFFE91E63))
                        }
                    }

                    // Display Thread Summary banner if available
                    AnimatedVisibility(visible = activeSummary != null) {
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = Color(0xFFE91E63).copy(alpha = 0.08f)
                            ),
                            shape = RoundedCornerShape(0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = null,
                                    tint = Color(0xFFE91E63),
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "AI Conversation Summary",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp,
                                        color = Color(0xFFC2185B)
                                    )
                                    Text(
                                        text = activeSummary ?: "",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                        modifier = Modifier.padding(top = 4.dp),
                                        lineHeight = 16.sp
                                    )
                                }
                                IconButton(
                                    onClick = { viewModel.selectChat(activeChatId) }, // Resets summary
                                    modifier = Modifier.size(24.dp)
                                ) {
                                    Icon(Icons.Default.Close, "Dismiss", tint = Color.Gray, modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        },
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Messages List
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(12.dp))
                        // End to End Encryption Notice
                        Card(
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 8.dp)
                        ) {
                            Text(
                                text = "🔒 Messages are encrypted end-to-end. No third party, not even LinkChat, can read them.",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    items(activeMessages) { message ->
                        MessageBubble(
                            message = message,
                            translatedText = translationMap[message.id],
                            spamReason = spamScamWarnings[message.id],
                            onLongClick = { selectedMessageForMenu = message },
                            onTranslate = { viewModel.translateMessage(message.id, message.text, "Spanish") },
                            onScanSpam = { viewModel.detectSpamScam(message.id, message.text) }
                        )
                    }

                    item { Spacer(modifier = Modifier.height(16.dp)) }
                }

                // Smart replies chips
                if (smartReplies.isNotEmpty() && typedText.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        smartReplies.forEach { reply ->
                            AssistChip(
                                onClick = { viewModel.sendMessage(reply) },
                                label = { Text(reply, fontSize = 12.sp) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                                ),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.testTag("smart_reply_chip_${reply.replace(" ", "_")}")
                            )
                        }
                    }
                }

                // Text Input Bar
                Surface(
                    tonalElevation = 8.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        // Attachment Panel
                        AnimatedVisibility(visible = showAttachmentMenu) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                                    .padding(vertical = 12.dp, horizontal = 16.dp),
                                horizontalArrangement = Arrangement.SpaceAround
                            ) {
                                AttachmentIcon(Icons.Default.Photo, "Photo") {
                                    viewModel.sendMessage("Shared a photo", "IMAGE", "https://images.unsplash.com/photo-1579202673506-ca3ce28943ef")
                                    showAttachmentMenu = false
                                }
                                AttachmentIcon(Icons.Default.Mic, "Audio") {
                                    viewModel.sendMessage("Voice message (0:12)", "VOICE", "mock_audio_url")
                                    showAttachmentMenu = false
                                }
                                AttachmentIcon(Icons.Default.LocationOn, "Location") {
                                    viewModel.sendMessage("Shared location: 37.7749° N, 122.4194° W", "LOCATION", "location_coords")
                                    showAttachmentMenu = false
                                }
                                AttachmentIcon(Icons.Default.Description, "Document") {
                                    viewModel.sendMessage("Project_Presentation.pdf (4.2 MB)", "DOCUMENT", "mock_doc_url")
                                    showAttachmentMenu = false
                                }
                                AttachmentIcon(Icons.Default.ContactPage, "Contact") {
                                    viewModel.sendMessage("Contact Card: Dave Vance (+1 555-0144)", "CONTACT", "contact_info")
                                    showAttachmentMenu = false
                                }
                            }
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            IconButton(onClick = { showAttachmentMenu = !showAttachmentMenu }) {
                                Icon(Icons.Default.AttachFile, "Attach")
                            }

                            // Input text field
                            OutlinedTextField(
                                value = typedText,
                                onValueChange = { typedText = it },
                                placeholder = { Text("Write a message...") },
                                maxLines = 4,
                                shape = RoundedCornerShape(24.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("chat_input_field"),
                                trailingIcon = {
                                    if (typedText.isNotEmpty()) {
                                        IconButton(
                                            onClick = {
                                                viewModel.correctMessageGrammar(typedText) { corrected ->
                                                    rewriteTextResult = corrected
                                                    showRewriteDialog = true
                                                }
                                            }
                                        ) {
                                            Icon(Icons.Default.AutoAwesome, "AI Rewrite", tint = Color(0xFFE91E63))
                                        }
                                    }
                                }
                            )

                            Spacer(modifier = Modifier.width(6.dp))

                            IconButton(
                                onClick = {
                                    if (typedText.isNotBlank()) {
                                        viewModel.sendMessage(typedText)
                                        typedText = ""
                                    }
                                },
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primary)
                                    .testTag("chat_send_button")
                            ) {
                                Icon(Icons.AutoMirrored.Default.Send, "Send", tint = Color.White)
                            }
                        }
                    }
                }
            }
        }
    }

    // Message Actions Sheet/Dialog
    if (selectedMessageForMenu != null) {
        val msg = selectedMessageForMenu!!
        AlertDialog(
            onDismissRequest = { selectedMessageForMenu = null },
            title = { Text("Message Operations") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text("\"${msg.text}\"", fontWeight = FontWeight.Medium, maxLines = 2)
                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                    // Reactions row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        listOf("👍", "❤️", "😂", "😮", "😢", "🙏").forEach { emoji ->
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                                    .clickable {
                                        viewModel.addEmojiReaction(msg.id, emoji)
                                        selectedMessageForMenu = null
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(emoji, fontSize = 18.sp)
                            }
                        }
                    }

                    Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                    // Options list
                    RowOption(Icons.Default.Translate, "Translate into Spanish") {
                        viewModel.translateMessage(msg.id, msg.text, "Spanish")
                        selectedMessageForMenu = null
                    }
                    RowOption(Icons.Default.Star, if (msg.isStarred) "Unstar Message" else "Star Message") {
                        viewModel.toggleStar(msg.id)
                        selectedMessageForMenu = null
                    }
                    RowOption(Icons.Default.AutoAwesome, "AI Safety: Scan for Spam / Phishing") {
                        viewModel.detectSpamScam(msg.id, msg.text)
                        selectedMessageForMenu = null
                    }
                    if (msg.senderId == "me") {
                        RowOption(Icons.Default.Close, "Delete Message", isDangerous = true) {
                            viewModel.deleteMessageById(msg.id)
                            selectedMessageForMenu = null
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedMessageForMenu = null }) {
                    Text("Close")
                }
            }
        )
    }

    // Rewrite Assistance Dialog
    if (showRewriteDialog) {
        AlertDialog(
            onDismissRequest = { showRewriteDialog = false },
            title = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, null, tint = Color(0xFFE91E63))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("AI Writing Assistant")
                }
            },
            text = {
                Column {
                    Text("We corrected or enhanced your message:", fontSize = 12.sp, color = Color.Gray)
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp)
                    ) {
                        Text(
                            text = rewriteTextResult,
                            fontSize = 14.sp,
                            modifier = Modifier.padding(12.dp)
                        )
                    }

                    // Tones Row
                    Text("Change Tone:", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ToneChip("Formal") {
                            viewModel.rephraseMessage(typedText, "Formal") { rewriteTextResult = it }
                        }
                        ToneChip("Casual") {
                            viewModel.rephraseMessage(typedText, "Casual") { rewriteTextResult = it }
                        }
                        ToneChip("Excited") {
                            viewModel.rephraseMessage(typedText, "Excited") { rewriteTextResult = it }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        typedText = rewriteTextResult
                        showRewriteDialog = false
                    }
                ) {
                    Text("Apply to Field")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRewriteDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ToneChip(label: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFFE91E63).copy(alpha = 0.1f))
            .clickable { onClick() }
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Text(label, fontSize = 11.sp, color = Color(0xFFC2185B), fontWeight = FontWeight.Bold)
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: MessageEntity,
    translatedText: String?,
    spamReason: String?,
    onLongClick: () -> Unit,
    onTranslate: () -> Unit,
    onScanSpam: () -> Unit
) {
    val isMe = message.senderId == "me"
    val bubbleColor = when {
        message.isOffline -> Color(0xFFFF9800).copy(alpha = 0.18f) // Orange tint for Bluetooth / Wi-Fi Direct mesh messages
        isMe -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surfaceVariant
    }

    val alignment = if (isMe) Alignment.End else Alignment.Start
    val shape = if (isMe) {
        RoundedCornerShape(16.dp, 16.dp, 2.dp, 16.dp)
    } else {
        RoundedCornerShape(16.dp, 16.dp, 16.dp, 2.dp)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalAlignment = alignment
    ) {
        // Sender Name
        if (!isMe) {
            Text(
                text = message.senderName,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f),
                modifier = Modifier.padding(start = 4.dp, bottom = 2.dp)
            )
        }

        // Spam Warning Banner if flagged
        if (spamReason != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFFEBEE)),
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .padding(bottom = 4.dp),
                shape = RoundedCornerShape(8.dp)
            ) {
                Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(text = "⚠️ AI Warning: $spamReason", color = Color(0xFFC62828), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        // Main Bubble
        Surface(
            color = bubbleColor,
            shape = shape,
            modifier = Modifier
                .widthIn(max = 280.dp)
                .combinedClickable(
                    onClick = {},
                    onLongClick = onLongClick
                )
                .testTag("message_bubble_${message.id}")
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                // Media attachment views
                if (message.mediaType != null) {
                    MediaBubbleContent(type = message.mediaType, text = message.text)
                } else {
                    // Message Text
                    Text(
                        text = message.text,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                // Translated text block
                if (translatedText != null) {
                    Divider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Translate, null, modifier = Modifier.size(12.dp), tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = translatedText,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Time and Status
                Row(
                    modifier = Modifier.align(Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(message.timestamp)),
                        fontSize = 9.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                    )
                    if (isMe) {
                        Spacer(modifier = Modifier.width(4.dp))
                        val statusText = when (message.status) {
                            "SENDING" -> "⏳"
                            "SENT" -> "✓"
                            "DELIVERED" -> "✓✓"
                            "SEEN" -> "✓✓" // Blue tick or double tick
                            else -> ""
                        }
                        Text(
                            text = statusText,
                            fontSize = 10.sp,
                            color = if (message.status == "SEEN") Color(0xFF2196F3) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Offline Mesh Badge
                    if (message.isOffline) {
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.Default.Bluetooth,
                            contentDescription = "Sent via Mesh",
                            tint = Color(0xFFFF9800),
                            modifier = Modifier.size(12.dp)
                        )
                    }
                }

                // Reactions badges
                if (message.reactions.isNotEmpty()) {
                    val reactionsList = message.reactions.split(",").filter { it.isNotEmpty() }
                    Row(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        reactionsList.forEach { reaction ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.4f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(reaction, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MediaBubbleContent(type: String, text: String) {
    Column {
        when (type) {
            "IMAGE" -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color.DarkGray),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Photo, "Photo", tint = Color.LightGray, modifier = Modifier.size(36.dp))
                }
            }
            "VOICE" -> {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, "Play Voice Note", tint = Color.White)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Voice Note • 0:12", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            "LOCATION" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.LocationOn, "Location", tint = Color(0xFFE91E63))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Shared Location", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            "DOCUMENT" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Description, "Doc", tint = Color(0xFF2196F3))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }
            "CONTACT" -> {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.ContactPage, "Contact Card")
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Shared Contact Card", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (type != "DOCUMENT") {
            Text(
                text = text,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

@Composable
fun AttachmentIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable { onClick() }
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surface),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = MaterialTheme.colorScheme.primary)
        }
        Text(label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurface, modifier = Modifier.padding(top = 4.dp))
    }
}

@Composable
fun RowOption(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isDangerous: Boolean = false,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isDangerous) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = if (isDangerous) Color(0xFFD32F2F) else MaterialTheme.colorScheme.onSurface
        )
    }
}
