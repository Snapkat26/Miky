package com.example.domain.model

data class ContactTheme(
    val contactAddress: String, // Phone number or alias
    val fontSizeSp: Float = 16f,
    val fontFamilyName: String = "SansSerif", // "SansSerif", "Serif", "Monospace", "Cursive"
    val fontWeightName: String = "Normal", // "Normal", "Bold", "Medium"
    val incomingBubbleColor: Int = 0xFFE0E0E0.toInt(), // Light gray
    val outgoingBubbleColor: Int = 0xFF007AFF.toInt(), // Blue accent
    val bubbleCornerRadiusDp: Int = 16,
    val backgroundGradientStart: Int? = null, // Custom background gradient start
    val backgroundGradientEnd: Int? = null, // Custom background gradient end
    val ringtoneUri: String? = null,
    val vibrationPattern: String? = "Default", // "Default", "Short", "Long", "None"
    val edgeLightingEnabled: Boolean = false,
    val edgeLightingColor: Int = 0xFF007AFF.toInt()
)
