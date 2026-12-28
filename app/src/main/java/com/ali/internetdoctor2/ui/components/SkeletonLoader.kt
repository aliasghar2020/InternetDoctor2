package com.ali.internetdoctor2.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.ali.internetdoctor2.ui.theme.AppShapes

// ✅ ✅ ✅ کامپوننت Skeleton اصلی با انیمیشن shimmer
@Composable
fun SkeletonBox(
    modifier: Modifier = Modifier,
    shape: RoundedCornerShape = AppShapes.CardShape,
    color: Color = Color(0xFFE2E8F0)
) {
    val infiniteTransition = rememberInfiniteTransition(label = "skeleton")
    // ✅ ✅ ✅ تغییر: استفاده از = به جای by
    val shimmerOffset = infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            color,
            color.copy(alpha = 0.5f),
            color
        ),
        start = Offset(shimmerOffset.value - 200f, shimmerOffset.value - 200f),
        end = Offset(shimmerOffset.value, shimmerOffset.value)
    )

    Box(
        modifier = modifier
            .clip(shape)
            .background(shimmerBrush)
    )
}

// ✅ ✅ ✅ Skeleton برای متن
@Composable
fun SkeletonText(
    modifier: Modifier = Modifier,
    widthFraction: Float = 0.8f,
    height: Dp = 16.dp
) {
    SkeletonBox(
        modifier = modifier
            .fillMaxWidth(widthFraction)
            .height(height),
        shape = RoundedCornerShape(4.dp)
    )
}

// ✅ ✅ ✅ Skeleton برای کارت
@Composable
fun SkeletonCard(
    modifier: Modifier = Modifier,
    height: Dp = 100.dp
) {
    SkeletonBox(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = AppShapes.CardShape
    )
}

// ✅ ✅ ✅ Skeleton برای دایره (آیکون)
@Composable
fun SkeletonCircle(
    modifier: Modifier = Modifier,
    size: Dp = 48.dp
) {
    SkeletonBox(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(50)
    )
}

// ✅ ✅ ✅ Skeleton برای هدر (با آیکون + متن)
@Composable
fun SkeletonHeader(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically  // ✅ ✅ ✅ حالا Alignment شناخته می‌شود
    ) {
        SkeletonCircle(size = 48.dp)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            SkeletonText(height = 18.dp, widthFraction = 0.6f)
            Spacer(Modifier.height(8.dp))
            SkeletonText(height = 12.dp, widthFraction = 0.4f)
        }
    }
}

// ✅ ✅ ✅ Skeleton برای لیست (چند آیتم)
@Composable
fun SkeletonList(
    modifier: Modifier = Modifier,
    itemCount: Int = 5,
    itemHeight: Dp = 80.dp
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(itemCount) {
            SkeletonCard(height = itemHeight)
        }
    }
}

// ✅ ✅ ✅ Skeleton برای دکمه بزرگ
@Composable
fun SkeletonButton(
    modifier: Modifier = Modifier,
    height: Dp = 120.dp
) {
    SkeletonBox(
        modifier = modifier
            .fillMaxWidth()
            .height(height),
        shape = RoundedCornerShape(24.dp)
    )
}

// ✅ ✅ ✅ Skeleton برای کارت‌های گرید (مثل QuickTile)
@Composable
fun SkeletonGrid(
    modifier: Modifier = Modifier,
    rows: Int = 2,
    columns: Int = 3
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        repeat(rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                repeat(columns) {
                    SkeletonBox(
                        modifier = Modifier
                            .weight(1f)
                            .height(104.dp),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }
        }
    }
}
