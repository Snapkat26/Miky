package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.core.content.ContextCompat
import com.example.presentation.screens.BridgeScreen
import com.example.presentation.screens.ConversationListScreen
import com.example.presentation.screens.ConversationScreen
import com.example.presentation.screens.SettingsScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.presentation.viewmodel.SmsViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: SmsViewModel by viewModels()

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val smsGranted = permissions[Manifest.permission.READ_SMS] == true
        val receiveGranted = permissions[Manifest.permission.RECEIVE_SMS] == true
        val contactsGranted = permissions[Manifest.permission.READ_CONTACTS] == true
        
        if (smsGranted && receiveGranted) {
            Toast.makeText(this, "Telephony synced successfully.", Toast.LENGTH_SHORT).show()
            viewModel.syncWithSystem()
        } else {
            Toast.makeText(this, "Operating in customizable offline mode.", Toast.LENGTH_LONG).show()
        }
        viewModel.refreshContacts()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Request SMS permissions for real system sync
        checkAndRequestPermissions()

        setContent {
            val isAmoledBlack by viewModel.isAmoledBlack.collectAsState()
            val currentDestination by viewModel.currentNavDestination.collectAsState()

            MyApplicationTheme(darkTheme = true) { // Default true for premium look
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = if (isAmoledBlack) Color.Black else Color(0xFF121212)
                ) {
                    AnimatedContent(
                        targetState = currentDestination,
                        transitionSpec = {
                            fadeIn() togetherWith fadeOut()
                        },
                        label = "ScreenTransitions"
                    ) { dest ->
                        when (dest) {
                            "conversations" -> ConversationListScreen(viewModel = viewModel)
                            "chat" -> ConversationScreen(viewModel = viewModel)
                            "bridges" -> BridgeScreen(viewModel = viewModel)
                            "settings" -> SettingsScreen(viewModel = viewModel)
                            else -> ConversationListScreen(viewModel = viewModel)
                        }
                    }
                }
            }
        }
    }

    private fun checkAndRequestPermissions() {
        val neededPermissions = arrayOf(
            Manifest.permission.READ_SMS,
            Manifest.permission.RECEIVE_SMS,
            Manifest.permission.SEND_SMS,
            Manifest.permission.READ_CONTACTS,
            Manifest.permission.WRITE_CONTACTS
        )

        val permissionsToRequest = neededPermissions.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()

        if (permissionsToRequest.isNotEmpty()) {
            requestPermissionLauncher.launch(permissionsToRequest)
        } else {
            viewModel.syncWithSystem()
            viewModel.refreshContacts()
        }
    }
}
