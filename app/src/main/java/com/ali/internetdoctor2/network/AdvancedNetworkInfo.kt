// ✅ سازگار با همه نسخه‌های اندروید
private fun getDNServers(): List<String> {
    val dnsServers = mutableListOf<String>()
    try {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // اندروید 12 و بالاتر (API 31+)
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
            // اندروید 11 و پایین‌تر
            dnsServers.add("نامشخص (اندروید زیر 12)")
        }
    } catch (e: Exception) {
        // خطا
    }
    return dnsServers
}
