package com.ali.internetdoctor2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor2.network.AdvancedNetworkInfo
import com.ali.internetdoctor2.network.DNSLeakResult
import com.ali.internetdoctor2.network.ISPInfo
import com.ali.internetdoctor2.network.NATType
import com.ali.internetdoctor2.service.NetworkMonitorService
import com.ali.internetdoctor2.utils.LanguageManager
import com.ali.internetdoctor2.utils.PdfReportGenerator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {
    
    // --- متغیرهای اصلی ---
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

    // --- متغیرهای تست‌های پیشرفته ---
    private val _ispInfo = MutableStateFlow<ISPInfo?>(null)
    val ispInfo: StateFlow<ISPInfo?> = _ispInfo

    private val _dnsLeakResult = MutableStateFlow<DNSLeakResult?>(null)
    val dnsLeakResult: StateFlow<DNSLeakResult?> = _dnsLeakResult

    private val _hasIPv6 = MutableStateFlow(false)
    val hasIPv6: StateFlow<Boolean> = _hasIPv6

    private val _natType = MutableStateFlow<NATType?>(null)
    val natType: StateFlow<NATType?> = _natType

    // --- متغیرهای PDF و زبان ---
    private val _language = MutableStateFlow("fa")
    val language: StateFlow<String> = _language

    private val _pdfFile = MutableStateFlow<File?>(null)
    val pdfFile: StateFlow<File?> = _pdfFile

    private val analyzer = ProblemAnalyzer(application)
    private val historyRepository = HistoryRepository(application)
    private val advancedNetworkInfo = AdvancedNetworkInfo(application)
    private val app = application

    init {
        loadHistory()
        _language.value = LanguageManager.getLanguage(application)
    }

    private fun loadHistory() {
        viewModelScope.launch {
            historyRepository.historyFlow.collect { items ->
                _history.value = items
            }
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
                _diagnosisResult.value = DiagnosisResult(
                    false, "خطا: ${e.message}", null, null
                )
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    fun selectServer(server: TestServer) {
        _selectedServer.value = server
    }

    private suspend fun addToHistory(result: DiagnosisResult) {
        result.quality?.let { quality ->
            val newItem = HistoryItem(
                id = System.currentTimeMillis(),
                pingMs = quality.pingMs,
                downloadSpeed = quality.downloadSpeedMbps,
                uploadSpeed = quality.uploadSpeedMbps,
                packetLoss = quality.packetLossPercent,
                signalDbm = quality.signalStrengthDbm,
                jitterMs = quality.jitterMs,
                isHealthy = result.isHealthy,
                timestamp = result.timestamp
            )
            historyRepository.addItem(newItem)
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

    // --- متدهای تست‌های پیشرفته ---
    fun runAdvancedTests() {
        viewModelScope.launch {
            try {
                _ispInfo.value = advancedNetworkInfo.getISPInfo()
                _dnsLeakResult.value = advancedNetworkInfo.testDNSLeak()
                _hasIPv6.value = advancedNetworkInfo.testIPv6()
                _natType.value = advancedNetworkInfo.detectNATType()
            } catch (e: Exception) {
                // خطا در تست‌های پیشرفته
            }
        }
    }

    // --- متدهای PDF و زبان ---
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
}
