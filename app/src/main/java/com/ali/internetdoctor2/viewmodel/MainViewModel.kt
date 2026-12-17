package com.ali.internetdoctor2.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor2.service.NetworkMonitorService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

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

    private val analyzer = ProblemAnalyzer(application)
    private val historyRepository = HistoryRepository(application)
    private val app = application

    init {
        loadHistory()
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
}
