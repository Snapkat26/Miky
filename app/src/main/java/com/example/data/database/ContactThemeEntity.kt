package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.ContactTheme

@Entity(tableName = "contact_themes")
data class ContactThemeEntity(
    @PrimaryKey val contactAddress: String,
    val fontSizeSp: Float,
    val fontFamilyName: String,
    val fontWeightName: String,
    val incomingBubbleColor: Int,
    val outgoingBubbleColor: Int,
    val bubbleCornerRadiusDp: Int,
    val backgroundGradientStart: Int?,
    val backgroundGradientEnd: Int?,
    val ringtoneUri: String?,
    val vibrationPattern: String?,
    val edgeLightingEnabled: Boolean,
    val edgeLightingColor: Int
) {
    fun toDomain(): ContactTheme = ContactTheme(
        contactAddress = contactAddress,
        fontSizeSp = fontSizeSp,
        fontFamilyName = fontFamilyName,
        fontWeightName = fontWeightName,
        incomingBubbleColor = incomingBubbleColor,
        outgoingBubbleColor = outgoingBubbleColor,
        bubbleCornerRadiusDp = bubbleCornerRadiusDp,
        backgroundGradientStart = backgroundGradientStart,
        backgroundGradientEnd = backgroundGradientEnd,
        ringtoneUri = ringtoneUri,
        vibrationPattern = vibrationPattern,
        edgeLightingEnabled = edgeLightingEnabled,
        edgeLightingColor = edgeLightingColor
    )

    companion object {
        fun fromDomain(theme: ContactTheme): ContactThemeEntity = ContactThemeEntity(
            contactAddress = theme.contactAddress,
            fontSizeSp = theme.fontSizeSp,
            fontFamilyName = theme.fontFamilyName,
            fontWeightName = theme.fontWeightName,
            incomingBubbleColor = theme.incomingBubbleColor,
            outgoingBubbleColor = theme.outgoingBubbleColor,
            bubbleCornerRadiusDp = theme.bubbleCornerRadiusDp,
            backgroundGradientStart = theme.backgroundGradientStart,
            backgroundGradientEnd = theme.backgroundGradientEnd,
            ringtoneUri = theme.ringtoneUri,
            vibrationPattern = theme.vibrationPattern,
            edgeLightingEnabled = theme.edgeLightingEnabled,
            edgeLightingColor = theme.edgeLightingColor
        )
    }
}
