package com.ali.internetdoctor2.viewmodel

import android.app.Application
import android.content.Context
import android.net.wifi.WifiManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.ali.internetdoctor2.data.DiagnosisResult
import com.ali.internetdoctor2.data.HistoryItem
import com.ali.internetdoctor2.data.HistoryRepository
import com.ali.internetdoctor2.data.ModemDataStore
import com.ali.internetdoctor2.data.StatsRepository
import com.ali.internetdoctor2.data.TestServer
import com.ali.internetdoctor2.diagnosis.ProblemAnalyzer
import com.ali.internetdoctor2.network.AdvancedNetworkInfo
import com.ali.internetdoctor2.network.ConnectedDevice
import com.ali.internetdoctor2.network.DNSLeakResult
import com.ali.internetdoctor2.network.GamerNetworkInfo
import com.ali.internetdoctor2.network.GamerTestResult
import com.ali.internetdoctor2.network.IpInfo
import com.ali.internetdoctor2.network.IpInfoManager
import com.ali.internetdoctor2.network.ISPInfo
import com.ali.internetdoctor2.network.MobileNetworkInfo
import com.ali.internetdoctor2.network.ModemConfig
import com.ali.internetdoctor2.network.ModemController
import com.ali.internetdoctor2.network.NATType
import com.ali.internetdoctor2.network.NetworkInfoProvider
import com.ali.internetdoctor2.network.SpeedTestServer
import com.ali.internetdoctor2.network.SpeedTestServers
import com.ali.internetdoctor2.service.AutoTestManager
import com.ali.internetdoctor2.service.NetworkMonitorService
import com.ali.internetdoctor2.utils.AchievementManager
import com.ali.internetdoctor2.utils.LanguageManager
import com.ali.internetdoctor2.utils.PdfReportGenerator
import com.ali.internetdoctor2.utils.SmartNotifier
import com.ali.internetdoctor2.utils.ThemeManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val _diagnosisResult = MutableStateFlow<DiagnosisResult?>(null)
    val diagnosisResult: StateFlow<DiagnosisResult?> = _diagnosisResult

    // ✅ ✅ ✅ تغییر نوع به SpeedTestServer
    private val _selectedServer = MutableStateFlow(SpeedTestServers.defaultServer)
    val selectedServer: StateFlow<SpeedTestServer> = _selectedServer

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

    private val _isAdvancedLoading = MutableStateFlow(false)
    val isAdvancedLoading: StateFlow<Boolean> = _isAdvancedLoading

    private val _language = MutableStateFlow("fa")
    val language: StateFlow<String> = _language

    private val _pdfFile = MutableStateFlow<File?>(null)
    val pdfFile: StateFlow<File?> = _pdfFile

    private val _pdfMessage = MutableStateFlow<String?>(null)
    val pdfMessage: StateFlow<String?> = _pdfMessage

    private val _gamerTestResult = MutableStateFlow<GamerTestResult?>(null)
    val gamerTestResult: StateFlow<GamerTestResult?> = _gamerTestResult

    private val _isOptimizingModem = MutableStateFlow(false)
    val isOptimizingModem: StateFlow<Boolean> = _isOptimizingModem

    private val _modemOptimizeMessage = MutableStateFlow<String?>(null)
    val modemOptimizeMessage: StateFlow<String?> = _modemOptimizeMessage

    private val _modemConfig = MutableStateFlow<ModemConfig?>(null)
    val modemConfig: StateFlow<ModemConfig?> = _modemConfig

    private val _deviceList = MutableStateFlow<List<ConnectedDevice>>(emptyList())
    val deviceList: StateFlow<List<ConnectedDevice>> = _deviceList

    private val _isScanning = MutableStateFlow(false)
    val isScanning: StateFlow<Boolean> = _isScanning

    private val _isBlocking = MutableStateFlow(false)
    val isBlocking: StateFlow<Boolean> = _isBlocking

    private val _myMacAddress = MutableStateFlow("")
    val myMacAddress: StateFlow<String> = _myMacAddress

    private val _controlMessage = MutableStateFlow<String?>(null)
    val controlMessage: StateFlow<String?> = _controlMessage

    private val _isAutoTestEnabled = MutableStateFlow(false)
    val isAutoTestEnabled: StateFlow<Boolean> = _isAutoTestEnabled

    private val _autoTestInterval = MutableStateFlow(30)
    val autoTestInterval: StateFlow<Int> = _autoTestInterval

    private val _themeMode = MutableStateFlow(ThemeManager.ThemeMode.SYSTEM)
    val themeMode: StateFlow<ThemeManager.ThemeMode> = _themeMode

    private val _mobileNetworkInfo = MutableStateFlow<MobileNetworkInfo?>(null)
    val mobileNetworkInfo: StateFlow<MobileNetworkInfo?> = _mobileNetworkInfo

    private val _ipInfo = MutableStateFlow<IpInfo?>(null)
    val ipInfo: StateFlow<IpInfo?> = _ipInfo

    private val analyzer = ProblemAnalyzer(application)
    private val networkInfoProvider = NetworkInfoProvider(application)
    private val historyRepository = HistoryRepository(application)
    private val advancedNetworkInfo = AdvancedNetworkInfo(application)
    private val gamerNetworkInfo = GamerNetworkInfo()
    private val modemController = ModemController()
    private val modemDataStore = ModemDataStore(application)
    private val ipInfoManager = IpInfoManager(application)
    private val app = application

    private val statsRepository = StatsRepository(application)

    init {
        loadHistory()
        _language.value = LanguageManager.getLanguage(application)
        viewModelScope.launch {
            modemDataStore.getModemConfig().collect { config ->
                _modemConfig.value = config
            }
        }
        _isAutoTestEnabled.value = AutoTestManager.isAutoTestEnabled(application)
        _autoTestInterval.value = AutoTestManager.getIntervalMinutes(application)
        _themeMode.value = ThemeManager.loadTheme(application)
        _mobileNetworkInfo.value = networkInfoProvider.getMobileNetworkInfo()
        _ipInfo.value = ipInfoManager.getCachedIpInfo()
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
                val result = analyzer.analyzeNetwork(TestServer.GOOGLE_DNS)
                _diagnosisResult.value = result
                _mobileNetworkInfo.value = networkInfoProvider.getMobileNetworkInfo()
                addToHistory(result)
                recordDailyStats(result)
            } catch (e: Exception) {
                _diagnosisResult.value = DiagnosisResult(false, "خطا: ${e.message}", null, null)
            } finally {
                _isAnalyzing.value = false
            }
        }
    }

    // ✅ ✅ ✅ تغییر نوع پارامتر به SpeedTestServer
    fun selectServer(server: SpeedTestServer) {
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

    private suspend fun recordDailyStats(result: DiagnosisResult) {
        result.quality?.let { q ->
            statsRepository.recordTest(
                pingMs = q.pingMs,
                downloadMbps = q.downloadSpeedMbps,
                uploadMbps = q.uploadSpeedMbps,
                packetLoss = q.packetLossPercent,
                isHealthy = result.isHealthy
            )

            val weeklyStats = statsRepository.getWeeklyStats()
            val newAchievements = AchievementManager.checkTestAchievements(
                getApplication(), q.pingMs, q.downloadSpeedMbps, weeklyStats.totalTests
            )

            newAchievements.forEach { ach ->
                SmartNotifier.notifyAchievement(
                    getApplication(),
                    ach.title,
                    ach.description,
                    ach.emoji
                )
            }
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

    suspend fun runAdvancedTests() {
        _isAdvancedLoading.value = true
        try {
            _ispInfo.value = advancedNetworkInfo.getISPInfo()
            _dnsLeakResult.value = advancedNetworkInfo.testDNSLeak()
            _hasIPv6.value = advancedNetworkInfo.testIPv6()
            _natType.value = advancedNetworkInfo.detectNATType()
        } catch (e: Exception) {
        } finally {
            _isAdvancedLoading.value = false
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

    fun applyModemOptimization(config: ModemConfig) {
        viewModelScope.launch {
            _isOptimizingModem.value = true
            _modemOptimizeMessage.value = null
            try {
                val connectResult = modemController.connect(config)
                if (connectResult.isSuccess) {
                    val optimizeResult = modemController.optimizeWifi(config)
                    _modemOptimizeMessage.value = if (optimizeResult.isSuccess) {
                        "✅ ${optimizeResult.getOrDefault("")}"
                    } else {
                        "❌ خطا در اعمال تنظیمات:\n${optimizeResult.exceptionOrNull()?.message}"
                    }
                } else {
                    _modemOptimizeMessage.value = "❌ اتصال ناموفق:\n${connectResult.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _modemOptimizeMessage.value = "❌ خطا: ${e.message}"
            } finally {
                _isOptimizingModem.value = false
            }
        }
    }

    fun clearModemOptimizeMessage() {
        _modemOptimizeMessage.value = null
    }

    fun setModemConfig(brand: String, username: String, password: String, ip: String) {
        val config = ModemConfig(brand, username, password, ip)
        _modemConfig.value = config
        viewModelScope.launch {
            modemDataStore.saveModemConfig(brand, username, password, ip)
        }
    }

    private fun getMyWifiIp(): String {
        return try {
            val wifiManager = app.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
            val ipInt = wifiManager.connectionInfo.ipAddress
            if (ipInt == 0) "" else
                "${ipInt and 0xFF}.${(ipInt shr 8) and 0xFF}." +
                "${(ipInt shr 16) and 0xFF}.${(ipInt shr 24) and 0xFF}"
        } catch (e: Exception) {
            ""
        }
    }

    fun scanDevices() {
        val config = _modemConfig.value ?: run {
            _controlMessage.value = "❌ ابتدا مودم را در صفحه بهینه‌ساز تنظیم کنید"
            return
        }
        viewModelScope.launch {
            _isScanning.value = true
            _controlMessage.value = null
            try {
                val connectResult = modemController.connect(config)
                if (!connectResult.isSuccess) {
                    _isScanning.value = false
                    _controlMessage.value = "❌ اتصال به مودم ناموفق:\n${connectResult.exceptionOrNull()?.message}"
                    return@launch
                }
                val devicesResult = modemController.getConnectedDevices(config)
                if (!devicesResult.isSuccess) {
                    _isScanning.value = false
                    _controlMessage.value = "❌ خطا در خواندن لیست دستگاه‌ها:\n${devicesResult.exceptionOrNull()?.message}"
                    return@launch
                }
                val devices = devicesResult.getOrDefault(emptyList())
                _deviceList.value = devices

                val myIp = getMyWifiIp()
                var foundMac = ""

                if (myIp.isNotEmpty()) {
                    val myDevice = devices.firstOrNull { d ->
                        d.ipAddress.trim() == myIp.trim()
                    }
                    foundMac = myDevice?.macAddress ?: ""
                }

                if (foundMac.isEmpty()) {
                    try {
                        val wifiManager = app.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
                        @Suppress("DEPRECATION")
                        val mac = wifiManager.connectionInfo.macAddress
                        if (mac != null && mac != "02:00:00:00:00:00") {
                            foundMac = mac
                        }
                    } catch (e: Exception) { }
                }

                if (foundMac.isEmpty()) {
                    try {
                        val file = java.io.File("/sys/class/net/wlan0/address")
                        if (file.exists()) {
                            val mac = file.readText().trim()
                            if (mac.isNotEmpty() && mac != "02:00:00:00:00:00") {
                                foundMac = mac
                            }
                        }
                    } catch (e: Exception) { }
                }

                if (foundMac.isNotEmpty()) {
                    _myMacAddress.value = foundMac
                    _controlMessage.value = "✅ ${devices.size} دستگاه یافت شد. MAC گوشی شما: $foundMac"
                } else {
                    _controlMessage.value = "⚠️ ${devices.size} دستگاه یافت شد ولی MAC گوشی شما شناسایی نشد.\n\n" +
                        "💡 دلایل:\n" +
                        "• به WiFi مودم وصل نیستید\n" +
                        "• VPN روشن است\n" +
                        "• گوشی MAC تصادفی استفاده می‌کند\n\n" +
                        "🔧 راه‌حل: از پنل مودم استفاده کنید"
                }
            } catch (e: Exception) {
                _controlMessage.value = "❌ خطا: ${e.message}"
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun blockAllOtherDevices() {
        val config = _modemConfig.value ?: run {
            _controlMessage.value = "❌ مودم تنظیم نشده\n\n💡 به صفحه بهینه‌ساز مودم بروید"
            return
        }
        val myMac = _myMacAddress.value
        if (myMac.isEmpty() || myMac == "02:00:00:00:00:00") {
            _controlMessage.value = "❌ MAC گوشی شناسایی نشده\n\n💡 دکمه «اسکن شبکه» را بزنید یا MAC را دستی وارد کنید"
            return
        }
        
        viewModelScope.launch {
            _isScanning.value = true
            _controlMessage.value = "⏳ در حال اتصال به مودم ${config.ipAddress}...\n🔑 MAC شما: $myMac"
            
            try {
                val connectResult = modemController.connect(config)
                if (!connectResult.isSuccess) {
                    _controlMessage.value = "❌ اتصال به مودم ناموفق:\n${connectResult.exceptionOrNull()?.message}\n\n" +
                        "💡 راه‌حل:\n" +
                        "• رمز مودم را چک کنید\n" +
                        "• IP مودم را چک کنید\n" +
                        "• از پنل مودم (دکمه پایین) استفاده کنید"
                    _isScanning.value = false
                    return@launch
                }
                
                _controlMessage.value = "✅ اتصال برقرار شد\n⏳ در حال فعال‌سازی MAC Filtering..."
                
                val result = modemController.enableMacFiltering(config, myMac)
                _controlMessage.value = if (result.isSuccess) {
                    _isBlocking.value = true
                    "✅ ${result.getOrDefault("دستگاه‌های دیگر قطع شدند")}\n\n" +
                    "🔒 فقط گوشی شما ($myMac) دسترسی دارد"
                } else {
                    "❌ ${result.exceptionOrNull()?.message ?: "خطای نامشخص"}\n\n" +
                    "💡 راه‌حل جایگزین:\n" +
                    "• از پنل مودم استفاده کنید\n" +
                    "• به بخش MAC Filtering بروید\n" +
                    "• گوشی خود را در Whitelist قرار دهید\n\n" +
                    "🌐 پنل مودم: http://${config.ipAddress}"
                }
            } catch (e: Exception) {
                _controlMessage.value = "❌ خطا: ${e.message}\n\n" +
                    "💡 راه‌حل جایگزین:\n" +
                    "• از پنل مودم (دکمه پایین صفحه) استفاده کنید\n" +
                    "• به بخش MAC Filtering بروید\n\n" +
                    "🌐 پنل مودم: http://${config.ipAddress}"
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun restoreAllDevices() {
        val config = _modemConfig.value ?: return
        viewModelScope.launch {
            _isScanning.value = true
            try {
                val connectResult = modemController.connect(config)
                if (!connectResult.isSuccess) {
                    _controlMessage.value = "❌ اتصال به مودم ناموفق"
                    _isScanning.value = false
                    return@launch
                }
                val result = modemController.disableMacFiltering(config)
                _controlMessage.value = if (result.isSuccess) {
                    _isBlocking.value = false
                    "✅ ${result.getOrDefault("")}"
                } else {
                    "❌ ${result.exceptionOrNull()?.message}"
                }
            } catch (e: Exception) {
                _controlMessage.value = "❌ خطا: ${e.message}"
            } finally {
                _isScanning.value = false
            }
        }
    }

    fun clearControlMessage() {
        _controlMessage.value = null
    }

    fun toggleAutoTest(enabled: Boolean, intervalMinutes: Int = 30) {
        if (enabled) {
            AutoTestManager.enableAutoTest(app, intervalMinutes)
        } else {
            AutoTestManager.disableAutoTest(app)
        }
        _isAutoTestEnabled.value = enabled
        _autoTestInterval.value = intervalMinutes
    }

    fun setTheme(theme: ThemeManager.ThemeMode) {
        ThemeManager.setTheme(app, theme)
        _themeMode.value = theme
    }

    fun getMobileNetworkInfo(): MobileNetworkInfo? {
        return networkInfoProvider.getMobileNetworkInfo()
    }

    suspend fun refreshIpInfo() {
        _ipInfo.value = ipInfoManager.getIpInfo()
    }

    fun getCachedIpInfo(): IpInfo? {
        return ipInfoManager.getCachedIpInfo()
    }

    fun setMyMacAddress(mac: String) {
        _myMacAddress.value = mac
    }

    fun setControlMessage(msg: String) {
        _controlMessage.value = msg
    }

    fun getStatsRepository(): StatsRepository = statsRepository
}
