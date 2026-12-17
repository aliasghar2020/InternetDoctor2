// دکمه خروجی PDF
Button(
    onClick = { viewModel.exportPdf(diagnosis) },
    modifier = Modifier.fillMaxWidth(),
    colors = ButtonDefaults.buttonColors(
        containerColor = MaterialTheme.colorScheme.secondary
    )
) {
    Icon(Icons.Default.PictureAsPdf, null)
    Spacer(Modifier.width(8.dp))
    Text("خروجی PDF")
}

Spacer(Modifier.height(8.dp))

// دکمه تغییر زبان
OutlinedButton(
    onClick = {
        val newLang = if (viewModel.language.value == "fa") "en" else "fa"
        viewModel.changeLanguage(newLang)
    },
    modifier = Modifier.fillMaxWidth()
) {
    Icon(Icons.Default.Language, null)
    Spacer(Modifier.width(8.dp))
    Text(if (viewModel.language.value == "fa") "English" else "فارسی")
}

Spacer(Modifier.height(8.dp))
