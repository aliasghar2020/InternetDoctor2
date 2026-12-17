package com.ali.internetdoctor2.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(onSplashFinished: () -> Unit) {
    // ✅ انیمیشن‌های مختلف
    val scale = remember { Animatable(0.5f) }
    val pulse1 = remember { Animatable(0f) }
    val pulse2 = remember { Animatable(0f) }
    val pulse3 = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }

    LaunchedEffect(key1 = true) {
        // انیمیشن بزرگنمایی آیکون
        scale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 800)
        )
        
        // انیمیشن متن
        textAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 600)
        )
        
        // ✅ افزایش زمان نمایش به ۳ ثانیه
        delay(3000)
        onSplashFinished()
    }

    // انیمیشن پالس (موج راداری) - تکرار بی‌نهایت
    LaunchedEffect(key1 = true) {
        pulse1.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }
    LaunchedEffect(key1 = true) {
        delay(400)
        pulse2.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }
    LaunchedEffect(key1 = true) {
        delay(800)
        pulse3.animateTo(
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 2000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            )
        )
    }

    // ✅ پس‌زمینه گرادیان آبی زیبا
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF003d7a),  // آبی تیره بالا
                        Color(0xFF0066CC),  // آبی اصلی
                        Color(0xFF0088FF)   // آبی روشن پایین
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // بخش آیکون با پالس‌های راداری
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(200.dp)
            ) {
                // پالس ۳ (بزرگترین)
                Circle(
                    color = Color.White.copy(alpha = 0.1f),
                    scale = 0.6f + (0.4f * pulse3.value),
                    alpha = 1f - pulse3.value
                )
                // پالس ۲
                Circle(
                    color = Color.White.copy(alpha = 0.2f),
                    scale = 0.6f + (0.4f * pulse2.value),
                    alpha = 1f - pulse2.value
                )
                // پالس ۱ (کوچکترین)
                Circle(
                    color = Color.White.copy(alpha = 0.3f),
                    scale = 0.6f + (0.4f * pulse1.value),
                    alpha = 1f - pulse1.value
                )
                
                // آیکون اصلی سپر با WiFi
                ShieldWifiIcon(
                    modifier = Modifier
                        .size(100.dp)
                        .scale(scale.value)
                )
            }

            Spacer(Modifier.height(32.dp))

            // ✅ نام برنامه
            Text(
                text = "Internet Doctor 2",
                color = Color.White,
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(Modifier.height(8.dp))

            // زیرعنوان
            Text(
                text = "دکتر اینترنت ۲",
                color = Color.White.copy(alpha = 0.8f),
                fontSize = 18.sp,
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(Modifier.height(48.dp))

            // ✅ نوار لودینگ در پایین
            LoadingDots(
                modifier = Modifier.alpha(textAlpha.value)
            )
        }
    }
}

@Composable
private fun Circle(color: Color, scale: Float, alpha: Float) {
    androidx.compose.foundation.Canvas(
        modifier = Modifier
            .fillMaxSize()
            .alpha(alpha)
    ) {
        val radius = size.minDimension / 2 * scale
        drawCircle(
            color = color,
            radius = radius,
            center = androidx.compose.ui.geometry.Offset(size.width / 2, size.height / 2)
        )
    }
}

@Composable
private fun ShieldWifiIcon(modifier: Modifier = Modifier) {
    androidx.compose.foundation.Canvas(modifier = modifier) {
        val width = size.width
        val height = size.height
        val centerX = width / 2
        val centerY = height / 2

        // رسم سپر
        val shieldPath = androidx.compose.ui.graphics.Path().apply {
            moveTo(centerX, height * 0.1f)
            lineTo(width * 0.85f, height * 0.25f)
            lineTo(width * 0.85f, height * 0.55f)
            cubicTo(
                width * 0.85f, height * 0.75f,
                width * 0.65f, height * 0.9f,
                centerX, height * 0.95f
            )
            cubicTo(
                width * 0.35f, height * 0.9f,
                width * 0.15f, height * 0.75f,
                width * 0.15f, height * 0.55f
            )
            lineTo(width * 0.15f, height * 0.25f)
            close()
        }

        drawPath(
            path = shieldPath,
            color = Color.White,
            alpha = 0.95f
        )

        // رسم امواج WiFi داخل سپر
        val waveColor = Color(0xFF0066CC)
        val waveCenterY = height * 0.55f
        
        // نقطه مرکزی
        drawCircle(
            color = waveColor,
            radius = width * 0.04f,
            center = androidx.compose.ui.geometry.Offset(centerX, waveCenterY)
        )

        // موج ۱
        drawArc(
            color = waveColor,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(
                centerX - width * 0.15f,
                waveCenterY - width * 0.15f
            ),
            size = androidx.compose.ui.geometry.Size(width * 0.3f, width * 0.3f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width * 0.025f)
        )

        // موج ۲
        drawArc(
            color = waveColor,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(
                centerX - width * 0.25f,
                waveCenterY - width * 0.25f
            ),
            size = androidx.compose.ui.geometry.Size(width * 0.5f, width * 0.5f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width * 0.025f)
        )

        // موج ۳
        drawArc(
            color = waveColor,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = androidx.compose.ui.geometry.Offset(
                centerX - width * 0.35f,
                waveCenterY - width * 0.35f
            ),
            size = androidx.compose.ui.geometry.Size(width * 0.7f, width * 0.7f),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width * 0.025f)
        )
    }
}

@Composable
private fun LoadingDots(modifier: Modifier = Modifier) {
    val dot1 = remember { Animatable(0.3f) }
    val dot2 = remember { Animatable(0.3f) }
    val dot3 = remember { Animatable(0.3f) }

    LaunchedEffect(key1 = true) {
        while (true) {
            dot1.animateTo(1f, tween(400))
            dot2.animateTo(1f, tween(400))
            dot3.animateTo(1f, tween(400))
            dot1.animateTo(0.3f, tween(400))
            dot2.animateTo(0.3f, tween(400))
            dot3.animateTo(0.3f, tween(400))
        }
    }

    Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        Dot(alpha = dot1.value)
        Dot(alpha = dot2.value)
        Dot(alpha = dot3.value)
    }
}

@Composable
private fun Dot(alpha: Float) {
    androidx.compose.foundation.Canvas(
        modifier = Modifier.size(10.dp)
    ) {
        drawCircle(
            color = Color.White.copy(alpha = alpha),
            radius = size.minDimension / 2
        )
    }
}
