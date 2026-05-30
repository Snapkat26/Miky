package com.example.presentation.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.presentation.viewmodel.SmsViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SmsViewModel,
    modifier: Modifier = Modifier
) {
    val isAmoledBlack by viewModel.isAmoledBlack.collectAsState()
    val fontFamily by viewModel.globalFontFamily.collectAsState()
    val fontWeight by viewModel.globalFontWeight.collectAsState()

    var showSimulateDialog by remember { mutableStateOf(false) }
    var mockSender by remember { mutableStateOf("+13215550199") }
    var mockBody by remember { mutableStateOf("Hey! This is a test message to let you check the edge lighting system, custom font weights, custom margins, and custom ripple effects!") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Customization Engine Settings") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.navigateTo("conversations") }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = if (isAmoledBlack) Color.Black else MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = if (isAmoledBlack) Color.Black else MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Interface Sizing & Colors",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            // True AMOLED Black Mode toggle (Mandatory)
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isAmoledBlack) Color(0xFF0F0F0F) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("True AMOLED Black Mode", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                        Text("Disable dark-gray layouts for genuine power saving on OLED displays.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                    }
                    Switch(
                        checked = isAmoledBlack,
                        onCheckedChange = { viewModel.toggleAmoledBlack(it) },
                        modifier = Modifier.testTag("amoled_switch")
                    )
                }
            }

            // Global Font Settings
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isAmoledBlack) Color(0xFF0F0F0F) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Global System Font Family Override", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("SansSerif", "Serif", "Monospace", "Cursive").forEach { font ->
                            val isSelected = fontFamily == font
                            val btnBg = if (isSelected) MaterialTheme.colorScheme.primary else Color.DarkGray

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(btnBg)
                                    .clickable { viewModel.updateGlobalFont(font) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(font, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))
                    Text("System Font Weight", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Normal", "Medium", "Bold").forEach { weight ->
                            val isSelected = fontWeight == weight
                            val btnBg = if (isSelected) MaterialTheme.colorScheme.secondary else Color.DarkGray

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(btnBg)
                                    .clickable { viewModel.updateGlobalFontWeight(weight) }
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(weight, fontSize = 12.sp, color = Color.White)
                            }
                        }
                    }
                }
            }

            // Simulator trigger card
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (isAmoledBlack) Color(0xFF0F0F0F) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text("Core Diagnostics & Telephony Simulation", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    Text("Manually simulate an incoming SMS/RCS packet to observe Android Background Receiver handling, One-UI spring lists, and customizable per-contact active edge lighting previews.", style = MaterialTheme.typography.bodySmall, color = Color.Gray)

                    Button(
                        onClick = { showSimulateDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("diag_simulate_btn")
                    ) {
                        Text("Simulate Incoming Message Packet")
                    }
                }
            }
        }
    }

    if (showSimulateDialog) {
        AlertDialog(
            onDismissRequest = { showSimulateDialog = false },
            title = { Text("Simulate Message Receive") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedTextField(
                        value = mockSender,
                        onValueChange = { mockSender = it },
                        label = { Text("Mock Address / Number") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("mock_sender")
                    )
                    OutlinedTextField(
                        value = mockBody,
                        onValueChange = { mockBody = it },
                        label = { Text("Message Body") },
                        modifier = Modifier.fillMaxWidth().testTag("mock_body")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (mockSender.isNotEmpty() && mockBody.isNotEmpty()) {
                            viewModel.simulateIncomingSms(mockSender, mockBody)
                            showSimulateDialog = false
                        }
                    },
                    modifier = Modifier.testTag("mock_confirm_btn")
                ) {
                    Text("Trigger Broadcast Receiver")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSimulateDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
