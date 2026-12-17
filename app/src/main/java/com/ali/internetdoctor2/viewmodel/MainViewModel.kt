// در import ها:
import com.ali.internetdoctor2.utils.PdfReportGenerator
import com.ali.internetdoctor2.utils.LanguageManager
import java.io.File

// در کلاس MainViewModel:
private val _language = MutableStateFlow("fa")
val language: StateFlow<String> = _language

private val _pdfFile = MutableStateFlow<File?>(null)
val pdfFile: StateFlow<File?> = _pdfFile

init {
    _language.value = LanguageManager.getLanguage(application)
}

fun changeLanguage(lang: String) {
    _language.value = lang
    LanguageManager.setLanguage(application, lang)
}

fun exportPdf(result: DiagnosisResult) {
    viewModelScope.launch {
        val file = PdfReportGenerator.generateReport(
            application,
            result,
            _history.value,
            _language.value
        )
        _pdfFile.value = file
    }
}

fun clearPdfFile() {
    _pdfFile.value = null
}
