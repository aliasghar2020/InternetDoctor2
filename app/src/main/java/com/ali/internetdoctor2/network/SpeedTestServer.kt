package com.ali.internetdoctor2.network

data class SpeedTestServer(
    val id: String,
    val name: String,
    val nameFa: String,
    val country: String,
    val countryFa: String,
    val flag: String,
    val url: String,
    val downloadUrl: String,
    val uploadUrl: String,
    val pingUrl: String,
    val latitude: Double,
    val longitude: Double
)

object SpeedTestServers {
    
    val allServers = listOf(
        // ✅ سرورهای ایران (برای کاربران داخل ایران)
        SpeedTestServer(
            id = "tehran_irancell",
            name = "Tehran - Irancell",
            nameFa = "تهران - ایرانسل",
            country = "Iran",
            countryFa = "ایران",
            flag = "🇮🇷",
            url = "https://speedtest.irancell.ir",
            downloadUrl = "https://speedtest.irancell.ir/download",
            uploadUrl = "https://speedtest.irancell.ir/upload",
            pingUrl = "https://speedtest.irancell.ir/ping",
            latitude = 35.6892,
            longitude = 51.3890
        ),
        SpeedTestServer(
            id = "tehran_mci",
            name = "Tehran - MCI",
            nameFa = "تهران - همراه اول",
            country = "Iran",
            countryFa = "ایران",
            flag = "🇮🇷",
            url = "https://speedtest.mci.ir",
            downloadUrl = "https://speedtest.mci.ir/download",
            uploadUrl = "https://speedtest.mci.ir/upload",
            pingUrl = "https://speedtest.mci.ir/ping",
            latitude = 35.6892,
            longitude = 51.3890
        ),
        SpeedTestServer(
            id = "tehran_shatel",
            name = "Tehran - Shatel",
            nameFa = "تهران - شاتل",
            country = "Iran",
            countryFa = "ایران",
            flag = "🇮🇷",
            url = "https://speedtest.shatel.ir",
            downloadUrl = "https://speedtest.shatel.ir/download",
            uploadUrl = "https://speedtest.shatel.ir/upload",
            pingUrl = "https://speedtest.shatel.ir/ping",
            latitude = 35.6892,
            longitude = 51.3890
        ),
        
        // ✅ سرورهای ترکیه (نزدیک‌ترین سرور خارجی به ایران)
        SpeedTestServer(
            id = "istanbul_turkcell",
            name = "Istanbul - Turkcell",
            nameFa = "استانبول - ترکسل",
            country = "Turkey",
            countryFa = "ترکیه",
            flag = "🇹🇷",
            url = "https://speedtest.turkcell.com.tr",
            downloadUrl = "https://speedtest.turkcell.com.tr/download",
            uploadUrl = "https://speedtest.turkcell.com.tr/upload",
            pingUrl = "https://speedtest.turkcell.com.tr/ping",
            latitude = 41.0082,
            longitude = 28.9784
        ),
        SpeedTestServer(
            id = "istanbul_vodafone",
            name = "Istanbul - Vodafone",
            nameFa = "استانبول - وودافون",
            country = "Turkey",
            countryFa = "ترکیه",
            flag = "🇹🇷",
            url = "https://speedtest.vodafone.com.tr",
            downloadUrl = "https://speedtest.vodafone.com.tr/download",
            uploadUrl = "https://speedtest.vodafone.com.tr/upload",
            pingUrl = "https://speedtest.vodafone.com.tr/ping",
            latitude = 41.0082,
            longitude = 28.9784
        ),
        
        // ✅ سرورهای اروپا (آلمان)
        SpeedTestServer(
            id = "frankfurt_deutsche",
            name = "Frankfurt - Deutsche Telekom",
            nameFa = "فرانکفورت - دویچه تلکام",
            country = "Germany",
            countryFa = "آلمان",
            flag = "🇩🇪",
            url = "https://speedtest.telekom.de",
            downloadUrl = "https://speed.hetzner.de/100MB.bin",
            uploadUrl = "https://speed.hetzner.de/upload",
            pingUrl = "https://speed.hetzner.de/ping",
            latitude = 50.1109,
            longitude = 8.6821
        ),
        
        // ✅ سرورهای اروپا (انگلستان)
        SpeedTestServer(
            id = "london_bt",
            name = "London - BT",
            nameFa = "لندن - BT",
            country = "UK",
            countryFa = "انگلستان",
            flag = "🇬🇧",
            url = "https://speedtest.bt.com",
            downloadUrl = "https://speedtest.bt.com/download",
            uploadUrl = "https://speedtest.bt.com/upload",
            pingUrl = "https://speedtest.bt.com/ping",
            latitude = 51.5074,
            longitude = -0.1278
        ),
        
        // ✅ سرورهای آمریکا
        SpeedTestServer(
            id = "newyork_verizon",
            name = "New York - Verizon",
            nameFa = "نیویورک - Verizon",
            country = "USA",
            countryFa = "آمریکا",
            flag = "🇺🇸",
            url = "https://speedtest.verizon.com",
            downloadUrl = "https://speedtest.verizon.com/download",
            uploadUrl = "https://speedtest.verizon.com/upload",
            pingUrl = "https://speedtest.verizon.com/ping",
            latitude = 40.7128,
            longitude = -74.0060
        ),
        
        // ✅ سرورهای گوگل (پیش‌فرض)
        SpeedTestServer(
            id = "google_global",
            name = "Google Global",
            nameFa = "گوگل جهانی",
            country = "Global",
            countryFa = "جهانی",
            flag = "🌐",
            url = "https://www.google.com",
            downloadUrl = "https://speed.hetzner.de/100MB.bin",
            uploadUrl = "https://speed.hetzner.de/upload",
            pingUrl = "https://www.google.com",
            latitude = 37.4220,
            longitude = -122.0841
        ),
        
        // ✅ سرور Cloudflare
        SpeedTestServer(
            id = "cloudflare_global",
            name = "Cloudflare Global",
            nameFa = "کلادفلر جهانی",
            country = "Global",
            countryFa = "جهانی",
            flag = "🌐",
            url = "https://www.cloudflare.com",
            downloadUrl = "https://speed.cloudflare.com/__down?bytes=25000000",
            uploadUrl = "https://speed.cloudflare.com/__up",
            pingUrl = "https://speed.cloudflare.com/__down?bytes=0",
            latitude = 37.7749,
            longitude = -122.4194
        )
    )
    
    // ✅ سرورهای ایران
    val iranServers = allServers.filter { it.country == "Iran" }
    
    // ✅ سرورهای اروپا
    val europeServers = allServers.filter { it.country in listOf("Germany", "UK", "Turkey") }
    
    // ✅ سرورهای جهانی
    val globalServers = allServers.filter { it.country == "Global" }
    
    // ✅ سرور پیش‌فرض
    val defaultServer = allServers.first { it.id == "google_global" }
    
    // ✅ پیدا کردن سرور بر اساس ID
    fun getServerById(id: String): SpeedTestServer {
        return allServers.firstOrNull { it.id == id } ?: defaultServer
    }
}
