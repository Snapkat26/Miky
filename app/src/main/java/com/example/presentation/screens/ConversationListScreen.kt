package com.example.presentation.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import com.example.ui.theme.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.Conversation
import com.example.presentation.viewmodel.SmsViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationListScreen(
    viewModel: SmsViewModel,
    modifier: Modifier = Modifier
) {
    val conversations by viewModel.conversations.collectAsState()
    val isAmoledBlack by viewModel.isAmoledBlack.collectAsState()
    val contacts by viewModel.deviceContacts.collectAsState()
    var contactSearchQuery by remember { mutableStateOf("") }
    
    // Track scroll to pass to collapsing header
    val lazyListState = rememberLazyListState()
    val scrollOffset = remember {
        derivedStateOf {
            if (lazyListState.firstVisibleItemIndex > 0) {
                1f
            } else {
                val overallHeight = 400f
                if (overallHeight > 0) {
                    minOf(1f, lazyListState.firstVisibleItemScrollOffset / overallHeight)
                } else {
                    0f
                }
            }
        }
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") } // "All", "RCS/Bridge", "Customized"
    
    var showNewChatDialog by remember { mutableStateOf(false) }
    var newContactNumber by remember { mutableStateOf("") }
    var newContactName by remember { mutableStateOf("") }

    // Count unread conversations
    val unreadCount = conversations.count { it.unreadCount > 0 }
    val subtitleText = when {
        unreadCount == 0 -> "All messages read"
        unreadCount == 1 -> "1 unread conversation"
        else -> "$unreadCount unread conversations"
    }

    // Filter list
    val filteredConversations = conversations.filter {
        val matchesSearch = it.recipientName.contains(searchQuery, ignoreCase = true) ||
                            it.recipientAddress.contains(searchQuery, ignoreCase = true) ||
                            it.lastMessageSnippet.contains(searchQuery, ignoreCase = true)
        
        val matchesCategory = when (selectedCategory) {
            "Bridges" -> it.recipientAddress == "bluebubbles_bridge" || it.recipientAddress == "rcs_fallback_service"
            "Custom" -> it.customTheme != null
            else -> true
        }

        matchesSearch && matchesCategory
    }

    OneUiCollapsibleScreen(
        title = "Messages",
        subtitle = subtitleText,
        scrollOffset = scrollOffset.value,
        isAmoledBlack = isAmoledBlack,
        actions = {
            IconButton(onClick = { viewModel.syncWithSystem() }) {
                Icon(
                    imageVector = Icons.Default.Refresh,
                    contentDescription = "Sync Telephony",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            IconButton(onClick = { viewModel.navigateTo("bridges") }) {
                Icon(
                    imageVector = Icons.Default.Share, // proxy for bridge connection
                    contentDescription = "Bridges Panel",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            IconButton(onClick = { viewModel.navigateTo("settings") }) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Theme Customizer Settings",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showNewChatDialog = true },
                icon = { Icon(Icons.Default.Edit, "New Message", tint = Color.White) },
                text = { Text("Compose", color = Color.White, fontWeight = FontWeight.SemiBold) },
                containerColor = GeoBlue,
                contentColor = Color.White,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.testTag("compose_fab")
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Samsung Search Input Field in Reachable Zone (Dynamic Geometric Balance Styling)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search messages, contacts...", fontSize = 14.sp, color = GeoTextMuted) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search Icon", tint = GeoBlue) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Default.Clear, contentDescription = "Clear Search", tint = GeoTextMuted)
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .height(52.dp)
                    .testTag("search_field"),
                shape = RoundedCornerShape(26.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = GeoMediumGrey,
                    focusedContainerColor = if (isAmoledBlack) Color(0xFF1F1F1F) else GeoMediumGrey,
                    unfocusedBorderColor = Color.Transparent,
                    focusedBorderColor = GeoBlue.copy(alpha = 0.5f)
                ),
                singleLine = true
            )

            // Category Tabs in lower interactive area with Geometric Balance shapes
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf("All", "Bridges", "Custom").forEach { category ->
                    val isSelected = selectedCategory == category
                    val buttonBg = if (isSelected) GeoBlue else GeoMediumGrey
                    val textColor = if (isSelected) Color.White else GeoTextMuted

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .background(buttonBg)
                            .clickable { selectedCategory = category }
                            .padding(horizontal = 18.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = category,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
                                color = textColor
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Main List
            if (filteredConversations.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.Email,
                            contentDescription = "Empty Messages",
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No conversations matching selection.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            } else {
                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredConversations, key = { it.threadId }) { conversation ->
                        ConversationItem(
                            conversation = conversation,
                            onClick = { viewModel.selectConversation(conversation) },
                            onDelete = { viewModel.deleteThread(conversation.threadId) },
                            isAmoledBlack = isAmoledBlack
                        )
                    }
                }
            }
        }
    }

    // Modal Dialog to Initialize Custom Connection with true Contact Access search & selection
    if (showNewChatDialog) {
        var isManualEntryByPass by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { 
                showNewChatDialog = false
                contactSearchQuery = ""
            },
            title = { 
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(if (isManualEntryByPass) "Direct Number Entry" else "Select Contact", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                    IconButton(onClick = { isManualEntryByPass = !isManualEntryByPass }) {
                        Icon(
                            imageVector = if (isManualEntryByPass) Icons.Default.Person else Icons.Default.Edit,
                            contentDescription = "Switch Input Mode",
                            tint = GeoBlue
                        )
                    }
                }
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isManualEntryByPass) {
                        Text(
                            text = "Directly initialize an SMS or customized bridge protocol address.",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray
                        )
                        OutlinedTextField(
                            value = newContactNumber,
                            onValueChange = { newContactNumber = it },
                            label = { Text("Phone Number or Bridge ID") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("new_chat_num"),
                            shape = RoundedCornerShape(12.dp)
                        )
                        OutlinedTextField(
                            value = newContactName,
                            onValueChange = { newContactName = it },
                            label = { Text("DisplayName (Optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("new_chat_name"),
                            shape = RoundedCornerShape(12.dp)
                        )
                    } else {
                        // High fidelity contact search field
                        OutlinedTextField(
                            value = contactSearchQuery,
                            onValueChange = { contactSearchQuery = it },
                            placeholder = { Text("Search your contacts...", fontSize = 13.sp) },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = GeoBlue, modifier = Modifier.size(20.dp)) },
                            trailingIcon = {
                                if (contactSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { contactSearchQuery = "" }) {
                                        Icon(Icons.Default.Clear, "Clear search text", tint = Color.Gray, modifier = Modifier.size(18.dp))
                                    }
                                }
                            },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GeoBlue,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f)
                            )
                        )

                        Spacer(modifier = Modifier.height(4.dp))

                        val filteredContacts = contacts.filter {
                            it.name.contains(contactSearchQuery, ignoreCase = true) ||
                            it.phone.contains(contactSearchQuery, ignoreCase = true)
                        }

                        // Contacts Lazy Scroll list (Matching Image 1 & Jetpack list design!)
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(max = 280.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (filteredContacts.isEmpty()) {
                                item {
                                    Box(
                                        modifier = Modifier.fillMaxWidth().padding(32.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text("No matching contacts found.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }
                            } else {
                                items(filteredContacts) { contact ->
                                    val initials = contact.name.take(2).uppercase()
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .clickable {
                                                viewModel.createNewThread(contact.phone, contact.name)
                                                showNewChatDialog = false
                                                contactSearchQuery = ""
                                            }
                                            .padding(vertical = 8.dp, horizontal = 6.dp)
                                    ) {
                                        // Gorgeous Avatar Badge with custom paired gradient backgrounds!
                                        val gradientColors = remember(contact.name) {
                                            val hash = contact.name.hashCode() % 4
                                            when (hash) {
                                                0 -> listOf(Color(0xFF007AFF), Color(0xFF00C6FF))
                                                1 -> listOf(Color(0xFF34C759), Color(0xFF11998E))
                                                2 -> listOf(Color(0xFFFF9500), Color(0xFFFFD200))
                                                else -> listOf(Color(0xFFAF52DE), Color(0xFFE0C3FC))
                                            }
                                        }
                                        Box(
                                            modifier = Modifier
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .background(Brush.linearGradient(gradientColors)),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = initials,
                                                color = Color.White,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 12.sp
                                            )
                                        }

                                        Spacer(modifier = Modifier.width(12.dp))

                                        Column {
                                            Text(
                                                text = contact.name,
                                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                            )
                                            Text(
                                                text = contact.phone,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.Gray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                if (isManualEntryByPass) {
                    Button(
                        onClick = {
                            if (newContactNumber.isNotEmpty()) {
                                viewModel.createNewThread(newContactNumber, newContactName)
                                showNewChatDialog = false
                                newContactName = ""
                                newContactNumber = ""
                                contactSearchQuery = ""
                            }
                        },
                        modifier = Modifier.testTag("init_chat_confirm")
                    ) {
                        Text("Start Conversation")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { 
                    showNewChatDialog = false 
                    contactSearchQuery = ""
                }) {
                    Text("Close")
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConversationItem(
    conversation: Conversation,
    onClick: () -> Unit,
    onDelete: () -> Unit,
    isAmoledBlack: Boolean
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val formattedDate = remember(conversation.lastMessageDate) {
        val sdf = SimpleDateFormat("MMM dd, hh:mm a", Locale.getDefault())
        sdf.format(Date(conversation.lastMessageDate))
    }

    // Customize per-contact colors if they exist
    val customTheme = conversation.customTheme
    val nameColor = if (customTheme != null) Color(customTheme.outgoingBubbleColor) else MaterialTheme.colorScheme.onSurface
    val isUnread = conversation.unreadCount > 0

    // Spring selection animation logic
    val isNexusBank = remember(conversation.recipientName) {
        conversation.recipientName.contains("Bank", ignoreCase = true) || conversation.recipientName.contains("Nexus", ignoreCase = true)
    }
    val isBridge = remember(conversation.recipientName) {
        conversation.recipientName.contains("Bridge", ignoreCase = true) || conversation.recipientAddress == "bluebubbles_bridge"
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(
                if (isUnread) {
                    GeoBlue.copy(alpha = 0.12f)
                } else {
                    if (isAmoledBlack) Color(0xFF0A0A0A) else GeoMediumGrey.copy(alpha = 0.4f)
                }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = { showDeleteConfirm = true }
            )
            .padding(16.dp)
            .testTag("thread_item_${conversation.threadId}")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Visual Avatar (Geometric Balance dynamic rendering)
            if (isNexusBank) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF10B981).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "$",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    )
                }
            } else {
                val avatarBrush = remember(conversation.recipientName) {
                    when {
                        isBridge -> Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF6366F1)))
                        conversation.recipientName.contains("Tim ", ignoreCase = true) -> Brush.linearGradient(listOf(Color(0xFF4B5563), Color(0xFF1F2937)))
                        else -> {
                            val hash = conversation.recipientName.hashCode()
                            val colors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFFEC4899), Color(0xFF3B82F6))
                            val c1 = colors[Math.abs(hash) % colors.size]
                            val c2 = colors[Math.abs(hash * 31) % colors.size]
                            Brush.linearGradient(listOf(c1, c2))
                        }
                    }
                }
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(brush = avatarBrush),
                    contentAlignment = Alignment.Center
                ) {
                    val initialText = remember(conversation.recipientName) {
                        val trimmed = conversation.recipientName.trim()
                        val words = trimmed.split(" ").filter { it.isNotEmpty() }
                        val base = if (words.size >= 2) {
                            "${words[0].first()}${words[1].first()}"
                        } else {
                            trimmed.take(2)
                        }
                        base.uppercase()
                    }
                    Text(
                        text = initialText,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Text Metadata block
            Column(
                modifier = Modifier.weight(1f)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = conversation.recipientName,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontWeight = if (isUnread) FontWeight.Bold else FontWeight.Medium,
                            color = nameColor
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    
                    Text(
                        text = formattedDate,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = conversation.lastMessageSnippet,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isUnread) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (isUnread) MaterialTheme.colorScheme.onBackground else MaterialTheme.colorScheme.onSurfaceVariant
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )

                    // Unread Pill Indicator
                    if (isUnread) {
                        Box(
                            modifier = Modifier
                                .padding(start = 8.dp)
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = conversation.unreadCount.toString(),
                                style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onPrimary),
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Conversation?") },
            text = { Text("Are you sure you want to delete the thread with ${conversation.recipientName}? This will perform a deletion of messages in your local and system telephony inbox.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteConfirm = false
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
