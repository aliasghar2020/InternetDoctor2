// دکمه خروجی PDF و اشتراک‌گذاری
Button(
    onClick = {
        viewModel.exportPdf(diagnosis)
    },
    modifier = Modifier.fillMaxWidth(),
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondary
    )
) {
    Icon(Icons.Default.PictureAsPdf, null)
    Spacer(Modifier.width(8.dp))
    Text("خروجی و اشتراک‌گذاری PDF")
}

// نمایش پیام موفقیت PDF
val pdfFile by viewModel.pdfFile.collectAsState()
LaunchedEffect(pdfFile) {
    pdfFile?.let { file ->
        // اشتراک‌گذاری خودکار PDF
        com.ali.internetdoctor2.utils.PdfReportGenerator.sharePdf(context, file)
        viewModel.clearPdfFile()
    }
}
