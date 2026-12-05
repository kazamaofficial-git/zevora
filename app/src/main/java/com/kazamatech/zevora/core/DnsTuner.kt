package com.kazamatech.zevora.core

import android.content.Context
import android.provider.Settings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket

data class DnsProvider(val name: String, val ip: String, val host: String)

object DnsTuner {
    val providers = listOf(
        DnsProvider("Google", "8.8.8.8", "dns.google"),
        DnsProvider("Cloudflare", "1.1.1.1", "one.one.one.one"),
        DnsProvider("AdGuard", "94.140.14.14", "dns.adguard-dns.com"),
        DnsProvider("Quad9", "9.9.9.9", "dns.quad9.net"),
    )

    /** Latensi koneksi ke port DNS-over-TLS (853) dalam ms. */
    suspend fun latency(p: DnsProvider): Int? = withContext(Dispatchers.IO) {
        try {
            Socket().use { s ->
                val t = System.nanoTime()
                s.connect(InetSocketAddress(p.ip, 853), 1500)
                ((System.nanoTime() - t) / 1_000_000).toInt()
            }
        } catch (e: Exception) { null }
    }

    /** Memasang Private DNS (hostname). null = kembali ke Otomatis. Butuh WRITE_SECURE_SETTINGS. */
    fun apply(ctx: Context, p: DnsProvider?): Boolean = runCatching {
        val cr = ctx.contentResolver
        if (p == null) {
            Settings.Global.putString(cr, "private_dns_mode", "opportunistic")
        } else {
            Settings.Global.putString(cr, "private_dns_mode", "hostname")
            Settings.Global.putString(cr, "private_dns_specifier", p.host)
        }
        true
    }.getOrDefault(false)
}
