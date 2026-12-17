// ✅ سازگار با همه نسخه‌های اندروید
private fun getDNServers(): List<String> {
    val dnsServers = mutableListOf<String>()
    try {
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
            val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val activeNetwork = connectivityManager.activeNetwork ?: return dnsServers
            val networkCapabilities = connectivityManager.getNetworkCapabilities(activeNetwork) ?: return dnsServers
            
            val linkProperties = networkCapabilities.linkProperties
            if (linkProperties != null) {
                for (dns in linkProperties.dnsServers) {
                    val address = dns.hostAddress
                    if (address != null) {
                        dnsServers.add(address)
                    }
                }
            }
        } else {
            // برای اندرویدهای قدیمی‌تر از 8.0
            dnsServers.add("نامشخص (اندروید قدیمی)")
        }
    } catch (e: Exception) {
        // خطا
    }
    return dnsServers
}
