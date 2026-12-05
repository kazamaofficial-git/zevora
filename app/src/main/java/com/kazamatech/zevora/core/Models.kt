package com.kazamatech.zevora.core

import org.json.JSONObject

data class License(
    val status: String = "none",
    val role: String = "",
    val roleLabel: String = "",
    val permanent: Boolean = false,
    val expiresAt: Long? = null,
    val unlimited: Boolean = false,
    val perDay: Int = 0,
    val remaining: Int = 0,
    val permissions: Set<String> = emptySet(),
    val maxGames: Int = 3,
    val devicesUsed: Int = 0,
    val devicesMax: Int = 1,
    val adReward: Int = 0,
    val adsLeft: Int = 0,
    val adCooldown: Int = 30,
    val message: String? = null,
) {
    val isActive get() = status == "active"
    fun can(permission: String) = isActive && permission in permissions
    val canWatchAds get() = isActive && !unlimited && adsLeft > 0
}

data class Meta(val costGameSpace: Int = 80, val costDirect: Int = 40)

data class ApiResult(val ok: Boolean, val message: String? = null, val code: String? = null, val remaining: Int = 0)

fun parseLicense(j: JSONObject): License {
    if (!j.optBoolean("ok", false)) {
        val err = j.optString("error", "error")
        return License(status = if (err == "network") "offline" else err, message = j.optString("message").ifBlank { null })
    }
    val perms = j.optJSONArray("permissions")?.let { a -> (0 until a.length()).map { a.getString(it) }.toSet() } ?: emptySet()
    val dev = j.optJSONObject("devices")
    val ads = j.optJSONObject("ads")
    return License(
        status = j.optString("status", "none"),
        role = j.optString("role"),
        roleLabel = j.optString("roleLabel"),
        permanent = j.optBoolean("permanent"),
        expiresAt = if (j.isNull("expiresAt")) null else j.optLong("expiresAt"),
        unlimited = j.optBoolean("unlimited"),
        perDay = j.optInt("perDay"),
        remaining = j.optInt("remaining"),
        permissions = perms,
        maxGames = j.optInt("maxGames", 3),
        devicesUsed = dev?.optInt("used") ?: 0,
        devicesMax = dev?.optInt("max") ?: 1,
        adReward = ads?.optInt("reward") ?: 0,
        adsLeft = ads?.optInt("left") ?: 0,
        adCooldown = ads?.optInt("cooldown") ?: 30,
    )
}

fun License.statusText(): String = when (status) {
    "active" -> if (permanent) "Aktif · Permanen" else "Aktif sampai ${formatDate(expiresAt)}"
    "pending" -> "Menunggu persetujuan admin"
    "expired" -> "Masa berlaku habis"
    "revoked" -> "License dicabut"
    "rejected" -> "Aktivasi ditolak"
    "unbound" -> "Device ini belum terdaftar pada key"
    "offline" -> "Tidak ada koneksi"
    "none" -> "Belum ada license key"
    else -> message ?: "Tidak aktif"
}

fun formatDate(ms: Long?): String {
    if (ms == null) return "-"
    return java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale("id", "ID")).format(java.util.Date(ms))
}
