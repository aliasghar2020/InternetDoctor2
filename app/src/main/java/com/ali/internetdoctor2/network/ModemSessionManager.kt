package com.ali.internetdoctor2.network

import java.net.HttpURLConnection
import java.net.URL

class ModemSessionManager {
    private var sessionCookie: String? = null
    private var stok: String? = null
    private var isLoggedIn = false

    fun getSessionCookie(): String? = sessionCookie
    fun getStok(): String? = stok
    fun isLoggedIn(): Boolean = isLoggedIn

    fun setSession(cookie: String?, stok: String?) {
        sessionCookie = cookie
        this.stok = stok
        isLoggedIn = true
    }

    fun clearSession() {
        sessionCookie = null
        stok = null
        isLoggedIn = false
    }

    fun applySessionToConnection(conn: HttpURLConnection) {
        sessionCookie?.let { cookie ->
            conn.setRequestProperty("Cookie", cookie)
        }
    }

    fun extractSessionFromResponse(responseHeaders: Map<String, List<String>>) {
        val setCookie = responseHeaders["Set-Cookie"]?.firstOrNull()
        if (setCookie != null) {
            sessionCookie = setCookie.split(";").first()
        }
    }
}
