// نمایش راهنما اگر Authorization Failed
if (currentUrl.contains("Authorization Failed") || isLoading) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3CD))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("💡 راهنمای ورود به مودم:", fontWeight = FontWeight.Bold, color = Color(0xFF856404))
            Spacer(Modifier.height(4.dp))
            Text("• رمز پیش‌فرض معمولاً admin/admin است", fontSize = 12.sp)
            Text("• رمز پشت مودم نوشته شده است", fontSize = 12.sp)
            Text("• اگر رمز را تغییر داده‌اید، آن را وارد کنید", fontSize = 12.sp)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { webView?.reload() },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Primary)
            ) {
                Text("تلاش مجدد با رمز جدید", color = Color.White)
            }
        }
    }
}
