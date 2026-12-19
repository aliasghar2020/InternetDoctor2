package com.ali.internetdoctor2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.data.ModemDataStore
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor2.network.AdvancedNetworkInfo
import com.ali.internetdoctor2.network.DNSLeakResult
import com.ali.internetdoctor2.network.GamerNetworkInfo
import com.ali.internetdoctor2.network.GamerTestResult
import com.ali.internetdoctor2.network.ISPInfo
import com.ali.internetdoctor2.network.ModemConfig
import com.ali.internetdoctor2.network.ModemController
import com.ali.internetdoctor2.network.NATType
import com.ali.internetdoctor2.service.NetworkMonitorService
import com.ali.internetdoctor2.utils.LanguageManager
import com.ali.internetdoctor2.utils.PdfReportGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _diagnosisResult = MutableStateFlow<DiagnosisResult?>(null)
    val diagnosisResult: StateFlow<DiagnosisResult?> = _diagnosisResult

    private val _selectedServer = MutableStateFlow(TestServer.GOOGLE_DNS)
    val selectedServer: StateFlow<TestServer> = _selectedServer

    private val _history = MutableStateFlow<List<HistoryItem>>(emptyList())
    val history: StateFlow<List<HistoryItem>> = _history

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing

    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring

    private val _ispInfo = MutableStateFlow<ISPInfo?>(null)
    val ispInfo: StateFlow<ISPInfo?> = _ispInfo

    private val _dnsLeakResult = MutableStateFlow<DNSLeakResult?>(null)
    val dnsLeakResult: StateFlow<DNSLeakResult?> = _dnsLeakResult

    private val _hasIPv6 = MutableStateFlow(false)
    val hasIPv6: StateFlow<Boolean> = _hasIPv6

    private val _natType = MutableStateFlow<NATType?>(null)
    val natType: StateFlow<NATType?> = _natType

    private val _language = MutableStateFlow("fa")
    val language: StateFlow<String> = _language

    private val _pdfFile = MutableStateFlow<File?>(null)
    val pdfFile: StateFlow<File?> = _pdfFile

    private val _pdfMessage = MutableStateFlow<String?>(null)
    val pdfMessage: StateFlow<String?> = _pdfMessage

    private val _gamerTestResult = MutableStateFlow<GamerTestResult?>(null)
    val gamerTestResult: StateFlow<GamerTestResult?> = _gamerTestResult

    // ========== وضعیت اعمال خودکار مودم ==========
    private val _isOptimizingModem = MutableStateFlow(false)
    val isOptimizingModem: StateFlow<Boolean> = _isOptimizingModem

    private val _modemOptimizeMessage = MutableStateFlow<String?>(null)
    val modemOptimizeMessage: StateFlow<String?> = _modemOptimizeMessage

    private val _modemConfig = MutableStateFlow<ModemConfig?>(null)
    val modemConfig: StateFlow<ModemConfig?> = _modemConfig

    private val analyzer = ProblemAnalyzer(application)
    private val historyRepository = HistoryRepository(application)
    private val advancedNetworkInfo = AdvancedNetworkInfo(application)
    private val gamerNetworkInfo = GamerNetworkInfo()
    private val modemController = ModemController()
    private val modemDataStore = ModemDataStore(application)
    private val app = application

    init {
        loadHistory()
        _language.value = LanguageManager.getLanguage(application)
        // بارگذاری اطلاعات مودم ذخیره‌شده
        viewModelScope.launch {
            modemDataStore.getModemConfig().collect { config ->
                _modemConfig.value = config
            }
        }
    }

    private fun loadHistory() {
        viewModelScope.launch {
            historyRepository.historyFlow.collect { items -> _history.value = items }
        }
    }

    fun diagnoseNetwork() {
        viewModelScope.launch {
            _isAnalyzing.value = true
            try {
                val result = analyzer.analyzeNetwork(_selectedServer.value)
                _diagnosisResult.value = result
                addToHistory(result)
            } catch (e: Exception) {
                _diagnosisResult.value = DiagnosisResult(false, "خطا: ${e.message}", null, null)
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun selectServer(server: TestServer) {
        _selectedServer.value = server
    }

    private suspend fun addToHistory(result: DiagnosisResult) {
        result.quality?.let { q ->
            historyRepository.addItem(
                HistoryItem(
                    id = System.currentTimeMillis(),
                    pingMs = q.pingMs,
                    downloadSpeed = q.downloadSpeedMbps,
                    uploadSpeed = q.uploadSpeedMbps,
                    packetLoss = q.packetLossPercent,
                    signalDbm = q.signalStrengthDbm,
                    jitterMs = q.jitterMs,
                    isHealthy = result.isHealthy,
                    timestamp = result.timestamp
                )
            )
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            historyRepository.clearHistory()
        }
    }

    fun toggleMonitoring() {
        if (_isMonitoring.value) {
            NetworkMonitorService.stop(app)
            _isMonitoring.value = false
        } else {
            NetworkMonitorService.start(app)
            _isMonitoring.value = true
        }
    }

    fun runAdvancedTests() {
        viewModelScope.launch {
            try {
                _ispInfo.value = advancedNetworkInfo.getISPInfo()
                _dnsLeakResult.value = advancedNetworkInfo.testDNSLeak()
                _hasIPv6.value = advancedNetworkInfo.testIPv6()
                _natType.value = advancedNetworkInfo.detectNATType()
            } catch (e: Exception) { }
        }
    }

    fun runGamerTest() {
        viewModelScope.launch {
            _gamerTestResult.value = gamerNetworkInfo.runGamerTest()
        }
    }

    fun changeLanguage(lang: String) {
        _language.value = lang
        LanguageManager.setLanguage(getApplication(), lang)
    }

    fun exportPdf(result: DiagnosisResult) {
        viewModelScope.launch {
            val file = PdfReportGenerator.generateReport(getApplication(), result, _history.value, _language.value)
            if (file != null) {
                val saved = PdfReportGenerator.saveToDownloads(getApplication(), file)
                _pdfMessage.value = if (saved) "✅ در پوشه Downloads ذخیره شد" else "⚠️ فایل ساخته شد ولی ذخیره نشد"
            } else {
                _pdfMessage.value = "❌ خطا در ساخت PDF"
            }
            _pdfFile.value = file
        }
    }

    fun clearPdfFile() {
        _pdfFile.value = null
    }

    fun clearPdfMessage() {
        _pdfMessage.value = null
    }

    // ========== اعمال خودکار تنظیمات مودم ==========

    /**
     * اتصال به مودم و اعمال تنظیمات بهینه
     * config: اطلاعات مودم (brand, username, password, ip)
     */
    fun applyModemOptimization(config: ModemConfig) {
        viewModelScope.launch {
            _isOptimizingModem.value = true
            _modemOptimizeMessage.value = null
            try {
                // مرحله ۱: اتصال به مودم
                val connectResult = modemController.connect(config)
                if (connectResult.isSuccess) {
                    // مرحله ۲: اعمال تنظیمات بهینه WiFi
                    val optimizeResult = modemController.optimizeWifi(config)
                    _modemOptimizeMessage.value = if (optimizeResult.isSuccess) {
                        "✅ ${optimizeResult.getOrDefault("")}\n\n" +
                        "تنظیمات اعمال شد. اگر مودم reboot شد، چند دقیقه صبر کنید."
                    } else {
                        "❌ اتصال موفق ولی خطا در اعمال تنظیمات:\n${optimizeResult.exceptionOrNull()?.message}"
                    }
                } else {
                    _modemOptimizeMessage.value = "❌ اتصال به مودم ناموفق:\n${connectResult.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _modemOptimizeMessage.value = "❌ خطای غیرمنتظره: ${e.message}"
            } finally {
                _isOptimizingModem.value = false
            }
        }
    }

    fun clearModemOptimizeMessage() {
        _modemOptimizeMessage.value = null
    }
}
