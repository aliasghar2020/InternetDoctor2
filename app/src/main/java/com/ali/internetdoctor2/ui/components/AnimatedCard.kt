package com.ali.internetdoctor2.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ali.internetdoctor2.ui.theme.AppShapes
import com.ali.internetdoctor2.ui.theme.AppShadows

// ✅ ✅ ✅ کارت انیمیشنی با افکت فشار
@Composable
fun AnimatedCard(
    index: Int,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    // ✅ انیمیشن ورود با تاخیر
    val visible = remember { mutableStateOf(false) }
    LaunchedEffect(index) {
        kotlinx.coroutines.delay(index * 50L) // تاخیر برای هر کارت
        visible.value = true
    }
    
    AnimatedVisibility(
        visible = visible.value,
        enter = fadeIn(animationSpec = tween(400)) +
                slideInVertically(
                    initialOffsetY = { it / 2 },
                    animationSpec = tween(400)
                )
    ) {
        content()
    }
}

// ✅ ✅ ✅ کارت گرادیان با افکت فشار
@Composable
fun GradientCard(
    gradient: Brush,
    modifier: Modifier = Modifier,
    elevation: Dp = AppShadows.Medium,
    shape: Shape = AppShapes.CardShape,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        animationSpec = tween(150)
    )
    
    val cardModifier = modifier
        .scale(scale)
        .clip(shape)
    
    if (onClick != null) {
        Card(
            modifier = cardModifier.clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(gradient)
                        .padding(20.dp)
                ) {
                    content()
                }
            }
        }
    } else {
        Card(
            modifier = cardModifier,
            shape = shape,
            colors = CardDefaults.cardColors(containerColor = Color.Transparent),
            elevation = CardDefaults.cardElevation(defaultElevation = elevation)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = shape,
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(gradient)
                        .padding(20.dp)
                ) {
                    content()
                }
            }
        }
    }
}

// ✅ ✅ ✅ کارت معمولی با افکت فشار
@Composable
fun PressableCard(
    modifier: Modifier = Modifier,
    shape: Shape = AppShapes.CardShape,
    color: Color = MaterialTheme.colorScheme.surface,
    elevation: Dp = AppShadows.Small,
    onClick: () -> Unit,
    content: @Composable () -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        animationSpec = tween(150)
    )
    
    Card(
        modifier = modifier
            .scale(scale)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            ),
        shape = shape,
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = elevation)
    ) {
        content()
    }
}
