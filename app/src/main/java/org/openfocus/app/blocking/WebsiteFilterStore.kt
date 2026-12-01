package org.openfocus.app.blocking

import android.content.Context
import android.content.Intent

/**
 * Persists the user's blocked domain list and VPN enabled state.
 * Domains are stored as a newline-separated string in SharedPreferences.
 */
class WebsiteFilterStore(private val context: Context) {

    private val prefs = context.getSharedPreferences("website_filter", Context.MODE_PRIVATE)

    fun blockedDomains(): List<String> =
        prefs.getString("blocked_domains", "") !!
            .split("\n")
            .map { it.trim().lowercase() }
            .filter { it.isNotEmpty() }

    fun setBlockedDomains(domains: List<String>) {
        prefs.edit().putString("blocked_domains", domains.joinToString("\n")).apply()
    }

    fun addDomain(domain: String) {
        val current = blockedDomains().toMutableList()
        val clean = domain.trim().lowercase().removePrefix("https://").removePrefix("http://").removePrefix("www.")
        if (clean.isNotEmpty() && !current.contains(clean)) {
            current.add(clean)
            setBlockedDomains(current)
        }
    }

    fun removeDomain(domain: String) {
        setBlockedDomains(blockedDomains().filter { it != domain })
    }

    fun isVpnEnabled(): Boolean = prefs.getBoolean("vpn_enabled", false)

    fun setVpnEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("vpn_enabled", enabled).apply()
    }

    fun startVpn() {
        setVpnEnabled(true)
        val intent = Intent(context, WebsiteFilterVpnService::class.java)
        context.startService(intent)
    }

    fun stopVpn() {
        setVpnEnabled(false)
        val intent = Intent(context, WebsiteFilterVpnService::class.java).apply {
            action = WebsiteFilterVpnService.ACTION_STOP
        }
        context.startService(intent)
    }

    fun clearAll() {
        prefs.edit().clear().apply()
    }
}
