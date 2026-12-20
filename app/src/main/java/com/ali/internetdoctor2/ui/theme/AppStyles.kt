package com.ali.internetdoctor2.ui.theme

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// ✅ ✅ ✅ فقط توابع کمکی - object ها در Color.kt هستند

@Composable
fun AnimatedCard(
    index: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    val delay = index * 50
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(4.dp, AppShapes.CardShape),
        content = content
    )
}

@Composable
fun GradientCard(
    gradient: androidx.compose.ui.graphics.Brush,
    modifier: Modifier = Modifier,
    elevation: Dp = 8.dp,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.shadow(elevation, AppShapes.CardShape),
        shape = AppShapes.CardShape,
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(gradient)
                .padding(16.dp),
            content = content
        )
    }
}

@Composable
fun IconBadge(
    icon: ImageVector,
    backgroundColor: Color,
    iconColor: Color,
    size: Dp = 40.dp
) {
    androidx.compose.foundation.layout.Box(
        modifier = Modifier
            .size(size)
            .clip(CircleShape)
            .background(backgroundColor.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            null,
            tint = iconColor,
            modifier = Modifier.size(size * 0.6f)
        )
    }
}

// ✅ import های لازم
import androidx.compose.foundation.background
