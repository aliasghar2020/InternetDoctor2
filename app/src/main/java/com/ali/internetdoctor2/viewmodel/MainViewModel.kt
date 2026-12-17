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
import com.ali.internetdoctor2.network.GamerNetworkInfo
import com.ali.internetdoctor2.network.GamerTestResult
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

    private val _diagnosisResult = MutableStateFlow<DiagnosisResult?>(null)
    val diagnosisResult: StateFlow<DiagnosisResult?> = _diagnosisResult

    private val _selectedServer = MutableStateFlow(TestServer.GOOGLE_DNS)
    val selectedServer: StateFlow<TestServer> = _selectedServer

    private val _history = MutableStateFlow<List<
