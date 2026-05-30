package com.example.presentation.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.max
import kotlin.math.min

/**
 * Reusable One UI-inspired layout wrapper with a premium collapsing header area.
 * Keeps interactions easily reachable on the lower part of the screen.
 */
@Composable
fun OneUiCollapsibleScreen(
    title: String,
    subtitle: String,
    scrollOffset: Float, // Scroll progress from 0.0f (fully expanded) to 1.0f (fully collapsed)
    navigationIcon: @Composable (() -> Unit)? = null,
    actions: @Composable (RowScope.() -> Unit)? = null,
    isAmoledBlack: Boolean = true,
    floatingActionButton: @Composable (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    val maxHeaderHeight = 240.dp
    val minHeaderHeight = 64.dp
    
    // Smooth responsive interpolation
    val ratio = min(1f, max(0f, scrollOffset))
    val currentHeaderHeight = maxHeaderHeight - (maxHeaderHeight - minHeaderHeight) * ratio

    // Themes
    val primaryBg = if (isAmoledBlack) Color.Black else MaterialTheme.colorScheme.background
    val surfaceColor = if (isAmoledBlack) Color(0xFF0D0D0D) else MaterialTheme.colorScheme.surfaceVariant
    val headerTextColor = MaterialTheme.colorScheme.onBackground

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(primaryBg)
    ) {
        // Collapsible Header Area
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(currentHeaderHeight)
                .background(primaryBg)
                .statusBarsPadding()
                .padding(horizontal = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            // Minimal Toolbar Action Row for Back button or actions
            if (ratio > 0.8f) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (navigationIcon != null) {
                        navigationIcon()
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 22.sp),
                        color = headerTextColor
                    )
                    Spacer(modifier = Modifier.weight(1f))
                    if (actions != null) {
                        actions()
                    }
                }
            } else {
                // Expanded One UI View Area (Unobtrusive & spacious style)
                Spacer(modifier = Modifier.height(24.dp))
                Column(
                    modifier = Modifier
                        .alpha(1f - ratio)
                        .weight(1f),
                    verticalArrangement = Arrangement.Bottom
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.displayMedium,
                        color = headerTextColor,
                        lineHeight = 44.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = 16.sp
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }

        // Interaction content area (placed in a Samsung One-UI styled rounded card)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = currentHeaderHeight + 20.dp) // Leave negative space for header
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(surfaceColor)
        ) {
            content(PaddingValues(bottom = 80.dp))
        }

        // Floating Action Button
        if (floatingActionButton != null) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
                    .navigationBarsPadding()
            ) {
                floatingActionButton()
            }
        }
    }
}
