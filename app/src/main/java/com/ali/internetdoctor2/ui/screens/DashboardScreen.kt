// ✅ ✅ ✅ نمودار دانلود - بدون nativeCanvas
@Composable
fun DownloadChart(days: List<DailyStats>, color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        val validDays = days.filter { it.testCount > 0 }
        if (validDays.isEmpty()) return@Canvas

        val maxSpeed = validDays.maxOf { it.avgDownload }.coerceAtLeast(1.0).toFloat()
        val stepX = size.width / (days.size - 1).coerceAtLeast(1)
        val chartHeight = size.height - 30f

        // خطوط افقی
        for (i in 0..3) {
            val y = chartHeight * (i / 3f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
        }

        // خط نمودار
        val path = Path()
        days.forEachIndexed { index, day ->
            val x = index * stepX
            val y = chartHeight - (day.avgDownload.toFloat() / maxSpeed) * chartHeight
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        // پر کردن زیر نمودار
        val fillPath = Path().apply {
            addPath(path)
            lineTo(size.width, chartHeight)
            lineTo(0f, chartHeight)
            close()
        }
        drawPath(
            path = fillPath,
            brush = Brush.verticalGradient(
                colors = listOf(color.copy(alpha = 0.3f), color.copy(alpha = 0.05f))
            )
        )

        drawPath(path = path, color = color, style = Stroke(width = 3f, cap = StrokeCap.Round))

        // نقاط
        days.forEachIndexed { index, day ->
            if (day.testCount > 0) {
                val x = index * stepX
                val y = chartHeight - (day.avgDownload.toFloat() / maxSpeed) * chartHeight
                drawCircle(color = color, radius = 5f, center = Offset(x, y))
                drawCircle(color = Color.White, radius = 2f, center = Offset(x, y))
            }
        }

        // ✅ ✅ ✅ برچسب‌های روز با drawContext.canvas
        val dayNames = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint().apply {
                this.color = android.graphics.Color.GRAY
                textSize = 28f
            }
            days.forEachIndexed { index, _ ->
                val x = index * stepX
                canvas.nativeCanvas.drawText(dayNames[index], x - 10f, size.height - 5f, paint)
            }
        }
    }
}

// ✅ ✅ ✅ نمودار پینگ - بدون nativeCanvas
@Composable
fun PingChart(days: List<DailyStats>, color: Color) {
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(150.dp)
    ) {
        val validDays = days.filter { it.testCount > 0 }
        if (validDays.isEmpty()) return@Canvas

        val maxPing = validDays.maxOf { it.avgPing }.coerceAtLeast(100).toFloat()
        val stepX = size.width / (days.size - 1).coerceAtLeast(1)
        val chartHeight = size.height - 30f

        for (i in 0..3) {
            val y = chartHeight * (i / 3f)
            drawLine(
                color = Color.LightGray.copy(alpha = 0.3f),
                start = Offset(0f, y),
                end = Offset(size.width, y),
                strokeWidth = 1f
            )
        }

        val path = Path()
        days.forEachIndexed { index, day ->
            val x = index * stepX
            val y = chartHeight - (day.avgPing.toFloat() / maxPing) * chartHeight
            if (index == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }

        drawPath(path = path, color = color, style = Stroke(width = 3f, cap = StrokeCap.Round))

        days.forEachIndexed { index, day ->
            if (day.testCount > 0) {
                val x = index * stepX
                val y = chartHeight - (day.avgPing.toFloat() / maxPing) * chartHeight
                drawCircle(color = color, radius = 5f, center = Offset(x, y))
            }
        }

        // ✅ ✅ ✅ برچسب‌های روز
        val dayNames = listOf("ش", "ی", "د", "س", "چ", "پ", "ج")
        drawIntoCanvas { canvas ->
            val paint = android.graphics.Paint().apply {
                this.color = android.graphics.Color.GRAY
                textSize = 28f
            }
            days.forEachIndexed { index, _ ->
                val x = index * stepX
                canvas.nativeCanvas.drawText(dayNames[index], x - 10f, size.height - 5f, paint)
            }
        }
    }
}
