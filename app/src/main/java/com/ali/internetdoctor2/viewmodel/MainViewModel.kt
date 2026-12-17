// در بالای فایل، بعد از import های موجود:
import com.ali.internetdoctor2.network.AdvancedNetworkInfo
import com.ali.internetdoctor2.network.ISPInfo
import com.ali.internetdoctor2.network.DNSLeakResult
import com.ali.internetdoctor2.network.NATType

// در کلاس MainViewModel، بعد از متغیرهای موجود:
private val _ispInfo = MutableStateFlow<ISPInfo?>(null)
val ispInfo: StateFlow<ISPInfo?> = _ispInfo

private val _dnsLeakResult = MutableStateFlow<DNSLeakResult?>(null)
val dnsLeakResult: StateFlow<DNSLeakResult?> = _dnsLeakResult

private val _hasIPv6 = MutableStateFlow(false)
val hasIPv6: StateFlow<Boolean> = _hasIPv6

private val _natType = MutableStateFlow<NATType?>(null)
val natType: StateFlow<NATType?> = _natType

private val advancedNetworkInfo = AdvancedNetworkInfo(application)

// متد جدید برای اجرای تمام تست‌های پیشرفته:
fun runAdvancedTests() {
    viewModelScope.launch {
        try {
            _ispInfo.value = advancedNetworkInfo.getISPInfo()
            _dnsLeakResult.value = advancedNetworkInfo.testDNSLeak()
            _hasIPv6.value = advancedNetworkInfo.testIPv6()
            _natType.value = advancedNetworkInfo.detectNATType()
        } catch (e: Exception) {
            // خطا
        }
    }
}
