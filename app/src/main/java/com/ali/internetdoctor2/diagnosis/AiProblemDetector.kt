package com.ali.internetdoctor2.diagnosis

import com.ali.internetdoctor2.data.ConnectionType
import com.ali.internetdoctor2.data.LineQuality

data class AiDiagnosis(
    val problem: String,
    val severity: Severity,
    val cause: String,
    val solutions: List<String>,
    val confidence: Int
)

enum class Severity { CRITICAL, HIGH, MEDIUM, LOW, NONE }

class AiProblemDetector {

    /**
     * ✅ ✅ ✅ تحلیل هوشمند مشکلات شبکه با الگوهای یادگیری
     */
    fun analyze(
        quality: LineQuality,
        connectionType: ConnectionType,
        isVpnActive: Boolean,
        signalDbm: Int
    ): List<AiDiagnosis> {
        val diagnosis = mutableListOf<AiDiagnosis>()

        // الگو ۱: سرعت صفر + VPN روشن
        if (quality.downloadSpeedMbps < 1.0 && isVpnActive) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "🌐 سرعت صفر با VPN روشن",
                    severity = Severity.CRITICAL,
                    cause = "VPN شما مسدود شده یا سرور VPN پاسخ نمی‌دهد",
                    solutions = listOf(
                        "VPN را خاموش کنید و دوباره تست بگیرید",
                        "سرور VPN را عوض کنید (کشور دیگر)",
                        "از پروتکل VLESS یا Trojan استفاده کنید",
                        "اگر VPN رایگان است، احتمالاً از کار افتاده"
                    ),
                    confidence = 95
                )
            )
        }

        // الگو ۲: پینگ بالا + جیتر بالا
        if (quality.pingMs > 200 && quality.jitterMs > 100) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "📡 نویز شدید در شبکه",
                    severity = Severity.HIGH,
                    cause = "تداخل سیگنال WiFi یا مشکل در خط تلفن/فیبر",
                    solutions = listOf(
                        "مودم را ۱۰ دقیقه خاموش کنید و دوباره روشن کنید",
                        "از کانال WiFi کمتر شلوغ استفاده کنید (1, 6, 11)",
                        "مودم را دور از microwave و تلفن بی‌سیم قرار دهید",
                        "با ISP تماس بگیرید (احتمال مشکل در مرکز مخابرات)"
                    ),
                    confidence = 85
                )
            )
        }

        // الگو ۳: افت بسته بالا
        if (quality.packetLossPercent > 10.0) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "📉 افت بسته شدید (${String.format("%.1f", quality.packetLossPercent)}%)",
                    severity = Severity.HIGH,
                    cause = "قطعی لحظه‌ای، شلوغی شبکه، یا خرابی کابل",
                    solutions = listOf(
                        "کابل LAN مودم را چک کنید (در صورت استفاده از ADSL)",
                        "مودم را ریستارت کنید",
                        "از فیلتر ISP (شکن) استفاده کنید",
                        "با پشتیبانی ISP تماس بگیرید و گزارش بدهید"
                    ),
                    confidence = 80
                )
            )
        }

        // الگو ۴: سیگنال ضعیف WiFi
        if (connectionType == ConnectionType.WIFI && signalDbm < -75) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "📶 سیگنال WiFi ضعیف (${signalDbm} dBm)",
                    severity = Severity.MEDIUM,
                    cause = "فاصله زیاد از مودم یا موانع فیزیکی",
                    solutions = listOf(
                        "به مودم نزدیک‌تر شوید",
                        "مودم را در ارتفاع بالاتر قرار دهید",
                        "از Repeater یا Mesh WiFi استفاده کنید",
                        "کانال WiFi را به 1, 6 یا 11 تغییر دهید"
                    ),
                    confidence = 90
                )
            )
        }

        // الگو ۵: سیگنال ضعیف موبایل
        if (connectionType == ConnectionType.MOBILE && signalDbm < -110) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "📱 آنتن‌دهی ضعیف (${signalDbm} dBm)",
                    severity = Severity.MEDIUM,
                    cause = "فاصله از دکل مخابراتی یا محیط بسته",
                    solutions = listOf(
                        "به پنجره یا فضای باز بروید",
                        "شبکه را روی 4G/LTE قفل کنید",
                        "از حالت هواپیما ۱۰ ثانیه روشن/خاموش کنید",
                        "سیم‌کارت را در گوشی دیگری تست کنید"
                    ),
                    confidence = 75
                )
            )
        }

        // الگو ۶: پینگ بالا بدون جیتر
        if (quality.pingMs > 200 && quality.jitterMs < 50 && !isVpnActive) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "🔌 پینگ بالا (${quality.pingMs} ms)",
                    severity = Severity.MEDIUM,
                    cause = "مسیر طولانی تا سرور یا ترافیک بالای شبکه",
                    solutions = listOf(
                        "بهترین زمان (۲-۵ صبح) را برای تست انتخاب کنید",
                        "از DNS شکن یا رادار استفاده کنید",
                        "سرور تست را به نزدیک‌ترین شهر تغییر دهید",
                        "در صورت امکان از فیبر نوری استفاده کنید"
                    ),
                    confidence = 70
                )
            )
        }

        // الگو ۷: سرعت پایین ولی پینگ خوب
        if (quality.downloadSpeedMbps < 5.0 && quality.pingMs < 100 && quality.packetLossPercent < 5.0) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "🐢 سرعت پایین ولی پینگ خوب",
                    severity = Severity.LOW,
                    cause = "پهنای باند محدود یا اشتراک پایین",
                    solutions = listOf(
                        "اشتراک خود را ارتقا دهید",
                        "دستگاه‌های اضافی را از WiFi قطع کنید",
                        "از MAC Filtering برای اولویت‌بندی استفاده کنید",
                        "QoS مودم را تنظیم کنید"
                    ),
                    confidence = 80
                )
            )
        }

        // الگو ۸: همه چیز خوب
        if (diagnosis.isEmpty) {
            diagnosis.add(
                AiDiagnosis(
                    problem = "✅ شبکه شما سالم است",
                    severity = Severity.NONE,
                    cause = "هیچ مشکل قابل شناسایی‌ای یافت نشد",
                    solutions = listOf(
                        "تست خودکار را فعال کنید تا از تغییرات باخبر شوید",
                        "هر هفته یک‌بار تست بگیرید تا روند را ببینید",
                        "در صورت افت ناگهانی، دوباره تست کنید"
                    ),
                    confidence = 100
                )
            )
        }

        return diagnosis.sortedByDescending { it.confidence }
    }
}
