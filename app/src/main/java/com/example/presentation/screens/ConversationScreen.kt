package com.example.presentation.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.domain.model.ContactTheme
import com.example.domain.model.Conversation
import com.example.domain.model.SmsMessage
import com.example.presentation.viewmodel.SmsViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConversationScreen(
    viewModel: SmsViewModel,
    modifier: Modifier = Modifier
) {
    val conversation by viewModel.selectedConversation.collectAsState()
    val messages by viewModel.activeMessages.collectAsState()
    val rawContactTheme by viewModel.activeContactTheme.collectAsState()
    val contextThemeIsAmoled by viewModel.isAmoledBlack.collectAsState()
    val context = LocalContext.current

    val currentTheme = rawContactTheme ?: ContactTheme(conversation?.recipientAddress ?: "")
    val scope = rememberCoroutineScope()
    var messageText by remember { mutableStateOf("") }
    var selectedProtocol by remember { mutableStateOf("iMessage") } // "SMS", "RCS", "iMessage"
    
    // Theme editing state
    var showThemeEditor by remember { mutableStateOf(false) }
    var attachmentMenuExpanded by remember { mutableStateOf(false) }
    
    // Custom Contact styling values (temp in edit)
    var fontSize by remember(currentTheme) { mutableStateOf(currentTheme.fontSizeSp) }
    var fontFamilyStr by remember(currentTheme) { mutableStateOf(currentTheme.fontFamilyName) }
    var fontWeightStr by remember(currentTheme) { mutableStateOf(currentTheme.fontWeightName) }
    var inBubbleColor by remember(currentTheme) { mutableStateOf(currentTheme.incomingBubbleColor) }
    var outBubbleColor by remember(currentTheme) { mutableStateOf(currentTheme.outgoingBubbleColor) }
    var bubbleRadius by remember(currentTheme) { mutableStateOf(currentTheme.bubbleCornerRadiusDp) }
    var vibrationPattern by remember(currentTheme) { mutableStateOf(currentTheme.vibrationPattern ?: "Default") }
    var edgeLightingEnabled by remember(currentTheme) { mutableStateOf(currentTheme.edgeLightingEnabled) }
    var bgGradStart by remember(currentTheme) { mutableStateOf(currentTheme.backgroundGradientStart) }
    var bgGradEnd by remember(currentTheme) { mutableStateOf(currentTheme.backgroundGradientEnd) }
    
    // Local animation triggers
    var edgeLightingActive by remember { mutableStateOf(false) }

    val lazyListState = rememberLazyListState()
    
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            lazyListState.animateScrollToItem(messages.size - 1)
        }
    }

    if (conversation == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No conversation selected")
        }
        return
    }

    val resolvedFontFamily = when (fontFamilyStr) {
        "Serif" -> FontFamily.Serif
        "Monospace" -> FontFamily.Monospace
        "Cursive" -> FontFamily.Cursive
        else -> FontFamily.SansSerif
    }

    val resolvedFontWeight = when (fontWeightStr) {
        "Bold" -> FontWeight.Bold
        "Medium" -> FontWeight.Medium
        else -> FontWeight.Normal
    }

    // AMOLED or Custom Wallpaper Gradient background
    val bgModifier = if (bgGradStart != null && bgGradEnd != null) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(
                    Color(bgGradStart!!),
                    Color(bgGradEnd!!)
                )
            )
        )
    } else {
        Modifier.background(if (contextThemeIsAmoled) Color.Black else MaterialTheme.colorScheme.background)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(bgModifier)
    ) {
        Scaffold(
            topBar = {
                LargeTopAppBar(
                    title = {
                        Column {
                            Text(
                                text = conversation!!.recipientName,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontFamily = resolvedFontFamily
                                )
                            )
                            Text(
                                text = "Active Protocol: $selectedProtocol • Double tap messages to delete",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.8f)
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { viewModel.selectConversation(null) }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        // Edge-lighting simulation manual trigger
                        IconButton(onClick = {
                            edgeLightingActive = true
                            scope.launch {
                                delay(3000)
                                edgeLightingActive = false
                            }
                        }) {
                            Icon(Icons.Default.Star, contentDescription = "Test Edge Lighting Indicator", tint = Color(outBubbleColor))
                        }

                        // Theme Customize launcher
                        IconButton(modifier = Modifier.testTag("open_theme_btn"), onClick = { showThemeEditor = true }) {
                            Icon(Icons.Default.Edit, contentDescription = "Customize Personal Visual Theme", tint = MaterialTheme.colorScheme.primary)
                        }
                    },
                    colors = TopAppBarDefaults.largeTopAppBarColors(
                        containerColor = Color.Transparent,
                        titleContentColor = MaterialTheme.colorScheme.onBackground
                    )
                )
            },
            containerColor = Color.Transparent,
            bottomBar = {
                // Interactive bottom Input row (WhatsApp style!)
                Surface(
                    tonalElevation = 8.dp,
                    color = if (contextThemeIsAmoled) Color(0xFF0C0C0C) else MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .navigationBarsPadding()
                        .imePadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                    ) {
                        // Protocol Selector pills (SMS / RCS / iMessage)
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            listOf("SMS", "RCS", "iMessage").forEach { proto ->
                                val isChosen = selectedProtocol == proto
                                val pillBg = when (proto) {
                                    "iMessage" -> if (isChosen) Color(0xFF007AFF) else Color(0xFF141A24)
                                    "RCS" -> if (isChosen) Color(0xFF00A2FF) else Color(0xFF14202A)
                                    else -> if (isChosen) Color(0xFF128C7E) else Color(0xFF142418) // Green SMS
                                }
                                val pillText = if (isChosen) Color.White else Color.Gray

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(pillBg)
                                        .clickable { selectedProtocol = proto }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = proto,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = pillText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(4.dp)
                        ) {
                            // Smiling emoji button
                            IconButton(onClick = {
                                messageText += "😊"
                            }) {
                                Icon(Icons.Default.Face, contentDescription = "Emoji Selector", tint = Color.Gray)
                            }

                            // Input text capsular field
                            Row(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(if (contextThemeIsAmoled) Color(0xFF1A1A1A) else Color(0xFFEDEDED))
                                    .padding(horizontal = 12.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                BasicTextField(
                                    value = messageText,
                                    onValueChange = { messageText = it },
                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontFamily = resolvedFontFamily
                                    ),
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(vertical = 10.dp)
                                        .testTag("chat_input"),
                                    decorationBox = { innerTextField ->
                                        if (messageText.isEmpty()) {
                                            Text("Compose message securely...", fontSize = 14.sp, color = Color.Gray)
                                        }
                                        innerTextField()
                                    }
                                )

                                // Paperclip attachment button inside
                                IconButton(onClick = { attachmentMenuExpanded = true }) {
                                    Icon(Icons.Default.Add, contentDescription = "Attach File Link", tint = Color.Gray)
                                    
                                    // Attachment options dialogue
                                    DropdownMenu(
                                        expanded = attachmentMenuExpanded,
                                        onDismissRequest = { attachmentMenuExpanded = false }
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text("🎥 Attach HD Demo Video") },
                                            leadingIcon = { Icon(Icons.Default.PlayArrow, contentDescription = "Video") },
                                            onClick = {
                                                attachmentMenuExpanded = false
                                                viewModel.sendMediaMessage(
                                                    mediaType = "VIDEO",
                                                    mediaUrl = "https://images.unsplash.com/photo-1611162617213-7d7a39e9b1d7",
                                                    body = "Play premium demo video",
                                                    duration = "1:20",
                                                    protocol = selectedProtocol
                                                )
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("🎤 Attach Voice Note") },
                                            leadingIcon = { Icon(Icons.Default.Star, contentDescription = "Voice") },
                                            onClick = {
                                                attachmentMenuExpanded = false
                                                viewModel.sendMediaMessage(
                                                    mediaType = "AUDIO",
                                                    mediaUrl = null,
                                                    body = "Voice note",
                                                    duration = "0:19",
                                                    protocol = selectedProtocol
                                                )
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("🔗 Attach Rich Link Preview") },
                                            leadingIcon = { Icon(Icons.Default.Share, contentDescription = "Link") },
                                            onClick = {
                                                attachmentMenuExpanded = false
                                                viewModel.sendMediaMessage(
                                                    mediaType = "LINK",
                                                    mediaUrl = "https://019e6ba6-279d-7ec0-a3c5-6f67668eac5f.arena.site",
                                                    body = "https://019e6ba6-279d-7ec0-a3c5-6f67668eac5f.arena.site/",
                                                    linkTitle = "Mini Talk",
                                                    linkSnippet = "Check out what I built in Arena's Code Arena!",
                                                    protocol = selectedProtocol
                                                )
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text("📷 Send HD Photo") },
                                            leadingIcon = { Icon(Icons.Default.Face, contentDescription = "Photo") },
                                            onClick = {
                                                attachmentMenuExpanded = false
                                                viewModel.sendMediaMessage(
                                                    mediaType = "IMAGE",
                                                    mediaUrl = "https://images.unsplash.com/photo-1542291026-7eec264c27ff",
                                                    body = "HD Photo 📸",
                                                    protocol = selectedProtocol
                                                )
                                            }
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Send or Mic Circle Button (Dynamic seamless transition)
                            val isMicEnabled = messageText.trim().isEmpty()
                            IconButton(
                                onClick = {
                                    if (isMicEnabled) {
                                        // Trigger incoming voice note mock automatically
                                        viewModel.sendMediaMessage(
                                            mediaType = "AUDIO",
                                            mediaUrl = null,
                                            body = "Voice Message",
                                            duration = "0:09",
                                            protocol = selectedProtocol
                                        )
                                        Toast.makeText(context, "Microphone: Recorded 9-second voice message", Toast.LENGTH_SHORT).show()
                                    } else {
                                        viewModel.sendMessage(messageText.trim(), selectedProtocol)
                                        messageText = ""
                                    }
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(if (isMicEnabled) Color(0xFF128C7E) else MaterialTheme.colorScheme.primary)
                                    .testTag("send_btn")
                            ) {
                                Icon(
                                    imageVector = if (isMicEnabled) Icons.Default.Star else Icons.Default.Send,
                                    contentDescription = "Send",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        ) { innerPadding ->
            // Active message dialogue scroll column
            LazyColumn(
                state = lazyListState,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages, key = { it.id }) { msg ->
                    MessageBubbleItem(
                        message = msg,
                        contactTheme = currentTheme,
                        fontFamily = resolvedFontFamily,
                        fontWeight = resolvedFontWeight,
                        fontSize = fontSize,
                        onDeleteClick = {
                            viewModel.deleteMessage(msg.id)
                        }
                    )
                }
            }
        }

        // Simulating the premium Edge Lighting alerting system (Glowing border)
        if (edgeLightingEnabled && (edgeLightingActive || (messages.isNotEmpty() && messages.last().isIncoming && (System.currentTimeMillis() - messages.last().date < 2200)))) {
            Canvas(modifier = Modifier.fillMaxSize().clickable(enabled = false) {}) {
                val strokeWidth = 12f
                val glowBrush = Brush.sweepGradient(
                    colors = listOf(
                        Color(outBubbleColor).copy(alpha = 0.9f),
                        Color.Transparent,
                        Color(outBubbleColor).copy(alpha = 0.9f),
                        Color.Transparent,
                        Color(outBubbleColor).copy(alpha = 0.9f)
                    )
                )
                drawRect(
                    brush = glowBrush,
                    style = androidx.compose.ui.graphics.drawscope.Stroke(width = strokeWidth)
                )
            }
        }
    }

    // Gorgeous Chat Theme Customizer Sheet with live dynamic previews (Image inspired!)
    if (showThemeEditor) {
        var tempOutColor by remember { mutableStateOf(outBubbleColor) }
        var tempGradStart by remember { mutableStateOf(bgGradStart) }
        var tempGradEnd by remember { mutableStateOf(bgGradEnd) }

        AlertDialog(
            onDismissRequest = { showThemeEditor = false },
            title = { Text("Chat Theme Customise", fontWeight = FontWeight.Bold, fontSize = 20.sp) },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 480.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Build styling profiles uniquely for ${conversation!!.recipientName}.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.LightGray
                    )

                    // 1. LIVE DYNAMIC CHAT PREVIEW BOX (Fulfilling Image 4/6/8!)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (tempGradStart != null && tempGradEnd != null) {
                                    Brush.verticalGradient(listOf(Color(tempGradStart!!), Color(tempGradEnd!!)))
                                } else {
                                    Brush.verticalGradient(listOf(Color(0xFF1E272E), Color.Black))
                                }
                            )
                            .padding(8.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Mock Incoming
                            Row(modifier = Modifier.fillMaxWidth(0.9f)) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(inBubbleColor))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text("Hey! How is the wallpaper?", fontSize = 11.sp, color = Color.Black)
                                }
                            }
                            // Mock Outgoing
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color(tempOutColor))
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Looks stunning here! ✓✓", fontSize = 11.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }

                    // 2. CHAT BUBBLE COLOR PICKER GRID
                    Column {
                        Text("Chat Bubble Color", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(
                                0xFF128C7E, // WhatsApp Green
                                0xFF007AFF, // Classic Blue
                                0xFF8E24AA, // Purple Rose
                                0xFFFF9500, // Sunset Orange
                                0xFFE53935, // Premium Red
                                0xFF37474F  // Minimalist Carbon
                            ).forEach { colorInt ->
                                val colorValue = colorInt.toInt()
                                val isSelected = tempOutColor == colorValue
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(Color(colorValue))
                                        .border(
                                            width = if (isSelected) 3.dp else 0.dp,
                                            color = Color.White,
                                            shape = CircleShape
                                        )
                                        .clickable { tempOutColor = colorValue }
                                )
                            }
                        }
                    }

                    // 3. WALLPAPER SELECTION GALLERY (Fulfilling Image 7/9!)
                    Column {
                        Text("Select Wallpaper", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            listOf(
                                Triple("Floral", 0xFFE17055.toInt(), 0xFF2D3436.toInt()),
                                Triple("Neon", 0xFF00FFCC.toInt(), 0xFF9900FF.toInt()),
                                Triple("Autumn", 0xFFD35400.toInt(), 0xFF2C3E50.toInt()),
                                Triple("Emerald", 0xFF0984E3.toInt(), 0xFF2D3436.toInt()),
                                Triple("Pitch", 0xFF000000.toInt(), 0xFF000000.toInt())
                            ).forEach { (name, start, end) ->
                                val isSelected = tempGradStart == start && tempGradEnd == end
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    modifier = Modifier
                                        .clickable {
                                            tempGradStart = start
                                            tempGradEnd = end
                                        }
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(width = 44.dp, height = 54.dp)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Brush.verticalGradient(listOf(Color(start), Color(end))))
                                            .border(
                                                width = if (isSelected) 2.dp else 1.dp,
                                                color = if (isSelected) Color.White else Color.Transparent,
                                                shape = RoundedCornerShape(6.dp)
                                            )
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(name, fontSize = 9.sp, color = Color.Gray)
                                }
                            }
                        }
                    }

                    // 4. BUBBLE RADIUS AND FONT MODIFIERS
                    Column {
                        Text("Bubble Corner Radius ($bubbleRadius dp)", style = MaterialTheme.typography.titleSmall)
                        Slider(
                            value = bubbleRadius.toFloat(),
                            onValueChange = { bubbleRadius = it.toInt() },
                            valueRange = 6f..30f,
                            modifier = Modifier.fillMaxWidth().testTag("bubble_radius_slider")
                        )
                    }

                    // 5. FONTS OVERRIDES
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Font Family", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                listOf("Sans", "Monospace").forEach { f ->
                                    val isSel = (f == "Sans" && fontFamilyStr == "SansSerif") || (f == "Monospace" && fontFamilyStr == "Monospace")
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(if (isSel) MaterialTheme.colorScheme.primary else Color.DarkGray)
                                            .clickable { fontFamilyStr = if (f == "Sans") "SansSerif" else f }
                                            .padding(6.dp)
                                    ) {
                                        Text(f, fontSize = 9.sp, color = Color.White)
                                    }
                                }
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text("Alert Glow Edge", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = edgeLightingEnabled,
                                    onCheckedChange = { edgeLightingEnabled = it },
                                    modifier = Modifier.testTag("edge_lighting_chk")
                                )
                                Text("Glow enabled", fontSize = 10.sp, color = Color.Gray)
                            }
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        bgGradStart = tempGradStart
                        bgGradEnd = tempGradEnd
                        outBubbleColor = tempOutColor

                        val finalTheme = ContactTheme(
                            contactAddress = conversation!!.recipientAddress,
                            fontSizeSp = fontSize,
                            fontFamilyName = fontFamilyStr,
                            fontWeightName = fontWeightStr,
                            incomingBubbleColor = inBubbleColor,
                            outgoingBubbleColor = outBubbleColor,
                            bubbleCornerRadiusDp = bubbleRadius,
                            backgroundGradientStart = bgGradStart,
                            backgroundGradientEnd = bgGradEnd,
                            ringtoneUri = null,
                            vibrationPattern = vibrationPattern,
                            edgeLightingEnabled = edgeLightingEnabled,
                            edgeLightingColor = outBubbleColor
                        )
                        viewModel.saveContactTheme(finalTheme)
                        showThemeEditor = false
                    },
                    modifier = Modifier.testTag("save_custom_theme")
                ) {
                    Text("Apply Profile")
                }
            },
            dismissButton = {
                TextButton(onClick = { showThemeEditor = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun MessageBubbleItem(
    message: SmsMessage,
    contactTheme: ContactTheme,
    fontFamily: FontFamily,
    fontWeight: FontWeight,
    fontSize: Float,
    onDeleteClick: () -> Unit
) {
    val isIncoming = message.isIncoming
    val context = LocalContext.current
    
    // Bubble shape based on custom corner radius metrics
    val bubbleShape = if (isIncoming) {
        RoundedCornerShape(
            topStart = contactTheme.bubbleCornerRadiusDp.dp,
            topEnd = contactTheme.bubbleCornerRadiusDp.dp,
            bottomStart = 3.dp,
            bottomEnd = contactTheme.bubbleCornerRadiusDp.dp
        )
    } else {
        RoundedCornerShape(
            topStart = contactTheme.bubbleCornerRadiusDp.dp,
            topEnd = contactTheme.bubbleCornerRadiusDp.dp,
            bottomStart = contactTheme.bubbleCornerRadiusDp.dp,
            bottomEnd = 3.dp
        )
    }

    val alignment = if (isIncoming) Alignment.Start else Alignment.End
    val df = remember { SimpleDateFormat("hh:mm a", Locale.getDefault()) }
    val formattedTime = remember(message.date) { df.format(Date(message.date)) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("msg_bubble_${message.id}")
            .combinedClickable(
                onLongClick = {
                    onDeleteClick()
                },
                onClick = {}
            ),
        horizontalAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = if (isIncoming) Arrangement.Start else Arrangement.End,
            modifier = Modifier.fillMaxWidth(0.9f)
        ) {
            Column(horizontalAlignment = alignment) {
                // 1. CONDITIONAL RENDER BY MEDIA TYPE
                when (message.mediaType) {
                    "DELETED" -> {
                        // Deleted message box (Italic translucent style row!)
                        Box(
                            modifier = Modifier
                                .clip(bubbleShape)
                                .background(Color.Gray.copy(alpha = 0.15f))
                                .border(1.dp, Color.Gray.copy(alpha = 0.2f), bubbleShape)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Clear, "Deleted", tint = Color.LightGray, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = message.body,
                                    fontStyle = FontStyle.Italic,
                                    color = Color.LightGray,
                                    fontSize = 12.sp
                                )
                            }
                        }
                    }

                    "VIDEO" -> {
                        // High Fidelity Video Card styled matching image previews!
                        Box(
                            modifier = Modifier
                                .width(220.dp)
                                .height(140.dp)
                                .clip(bubbleShape)
                                .background(Color.Black)
                        ) {
                            // Video Thumbnail using Coil
                            AsyncImage(
                                model = message.mediaUrl,
                                contentDescription = "Video Overlay Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop,
                                alpha = 0.65f
                            )

                            // Semi Transparent Play Button Centered
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .align(Alignment.Center),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.PlayArrow,
                                    contentDescription = "Play Video",
                                    tint = Color.White,
                                    modifier = Modifier.size(28.dp)
                                )
                            }

                            // HD duration overlay bottom-left (Fulfilling image reference!)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.7f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = "HD ${message.mediaDuration ?: "1:20"}",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            // Timestamp and ticks on bottom-right overlay
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(formattedTime, color = Color.LightGray, fontSize = 9.sp)
                                if (!isIncoming) {
                                    Spacer(modifier = Modifier.width(3.dp))
                                    Text("✓✓", color = Color(0xFF00E5FF), fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    "IMAGE" -> {
                        // Beautiful HD Photo Card
                        Box(
                            modifier = Modifier
                                .width(200.dp)
                                .height(140.dp)
                                .clip(bubbleShape)
                                .background(Color.DarkGray)
                        ) {
                            AsyncImage(
                                model = message.mediaUrl,
                                contentDescription = "Photo Preview",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            // Time overlay
                            Row(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .padding(6.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(Color.Black.copy(alpha = 0.6f))
                                    .padding(horizontal = 4.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(formattedTime, color = Color.White, fontSize = 8.sp)
                                if (!isIncoming) {
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Text("✓✓", color = Color(0xFF00E5FF), fontSize = 9.sp)
                                }
                            }
                        }
                    }

                    "AUDIO" -> {
                        // Gorgeous WhatsApp Style Audio note bubble
                        val bubbleVoiceBg = if (isIncoming) Color(contactTheme.incomingBubbleColor) else Color(contactTheme.outgoingBubbleColor)
                        val voiceTextColor = if (isIncoming) Color.Black else Color.White
                        
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .width(220.dp)
                                .clip(bubbleShape)
                                .background(bubbleVoiceBg)
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            // Green voice mic badge
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF128C7E)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, "Voice note Play", tint = Color.White, modifier = Modifier.size(18.dp))
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            // Progression slider timeline
                            Column(modifier = Modifier.weight(1f)) {
                                LinearProgressIndicator(
                                    progress = { 0.4f },
                                    modifier = Modifier.fillMaxWidth().height(3.dp),
                                    color = if (isIncoming) Color.DarkGray else Color.White,
                                    trackColor = Color.LightGray.copy(alpha = 0.4f),
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(message.mediaDuration ?: "0:19", fontSize = 10.sp, color = voiceTextColor.copy(alpha = 0.8f))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Text(formattedTime, fontSize = 9.sp, color = voiceTextColor.copy(alpha = 0.6f))
                                        if (!isIncoming) {
                                            Spacer(modifier = Modifier.width(2.dp))
                                            Text("✓✓", color = Color(0xFF00E5FF), fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    "LINK" -> {
                        // Stunning clickable Card link preview matching iMessage/WhatsApp previews exactly!
                        val linkCardBg = if (isIncoming) Color(contactTheme.incomingBubbleColor) else Color(contactTheme.outgoingBubbleColor)
                        val linkTextCl = if (isIncoming) Color.Black else Color.White

                        Column(
                            modifier = Modifier
                                .width(240.dp)
                                .clip(bubbleShape)
                                .background(linkCardBg)
                                .clickable {
                                    // Open Uri
                                    try {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(message.mediaUrl ?: ""))
                                        context.startActivity(intent)
                                    } catch (e: Exception) {
                                        Toast.makeText(context, "Redirecting to custom site...", Toast.LENGTH_SHORT).show()
                                    }
                                }
                        ) {
                            // Live screenshot preview area
                            AsyncImage(
                                model = "https://images.unsplash.com/photo-1531403009284-440f080d1e12",
                                contentDescription = "Link screenshot preview",
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(98.dp),
                                contentScale = ContentScale.Crop
                            )

                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = message.linkTitle ?: "Mini Talk",
                                    fontWeight = FontWeight.Bold,
                                    color = linkTextCl,
                                    fontSize = 13.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = message.linkSnippet ?: "Mini Talk custom communication interface",
                                    color = linkTextCl.copy(alpha = 0.75f),
                                    fontSize = 10.sp,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = message.body,
                                    color = Color(0xFF29B6F6),
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(formattedTime, fontSize = 9.sp, color = linkTextCl.copy(alpha = 0.6f))
                                    if (!isIncoming) {
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text("✓✓", color = Color(0xFF00E5FF), fontSize = 10.sp)
                                    }
                                }
                            }
                        }
                    }

                    else -> {
                        // Standard plain SMS/RCS messages text balloons
                        val bubbleBg = if (isIncoming) Color(contactTheme.incomingBubbleColor) else Color(contactTheme.outgoingBubbleColor)
                        val textColor = if (isIncoming) Color.Black else Color.White

                        Column(
                            modifier = Modifier
                                .clip(bubbleShape)
                                .background(bubbleBg)
                                .padding(horizontal = 14.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = message.body,
                                color = textColor,
                                fontFamily = fontFamily,
                                fontWeight = fontWeight,
                                fontSize = fontSize.sp,
                                lineHeight = (fontSize + 5).sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            
                            Row(
                                modifier = Modifier.align(Alignment.End),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = formattedTime,
                                    fontSize = 8.sp,
                                    color = textColor.copy(alpha = 0.6f)
                                )
                                if (!isIncoming) {
                                    Spacer(modifier = Modifier.width(3.dp))
                                    // WhatsApp double-ticks read status (✓✓) in beautiful sky blue!
                                    Text("✓✓", color = Color(0xFF00E5FF), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Mini connection transport sub label indicating SMS delivery layer
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(top = 2.dp, start = 4.dp, end = 4.dp)
                ) {
                    val protoColor = when (message.protocolType) {
                        "iMessage" -> Color(0xFF007AFF)
                        "RCS" -> Color(0xFF00A2FF)
                        else -> Color(0xFF128C7E)
                    }
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .clip(CircleShape)
                            .background(protoColor)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = message.protocolType + (message.bridgeStatus?.let { " • $it" } ?: ""),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    }
}
