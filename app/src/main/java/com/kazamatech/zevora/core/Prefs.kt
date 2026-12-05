package com.kazamatech.zevora.core

import android.content.Context
import java.util.UUID

class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("zevora", Context.MODE_PRIVATE)

    val deviceId: String
        get() = sp.getString("device", null) ?: UUID.randomUUID().toString().also { sp.edit().putString("device", it).apply() }

    var licenseKey: String?
        get() = sp.getString("key", null)
        set(v) = sp.edit().putString("key", v).apply()

    var accent: String
        get() = sp.getString("accent", "ungu") ?: "ungu"
        set(v) = sp.edit().putString("accent", v).apply()

    var intro: Boolean
        get() = sp.getBoolean("intro", true)
        set(v) = sp.edit().putBoolean("intro", v).apply()

    var library: List<String>
        get() = (sp.getString("lib", "") ?: "").split(",").filter { it.isNotBlank() }
        set(v) = sp.edit().putString("lib", v.joinToString(",")).apply()

    var dnsOn: Boolean
        get() = sp.getBoolean("dnsOn", false)
        set(v) = sp.edit().putBoolean("dnsOn", v).apply()

    var dnsIndex: Int
        get() = sp.getInt("dnsIdx", 0)
        set(v) = sp.edit().putInt("dnsIdx", v).apply()

    var monitorOn: Boolean
        get() = sp.getBoolean("monOn", false)
        set(v) = sp.edit().putBoolean("monOn", v).apply()

    /** Field overlay: cpu, ram, batt, temp, clock */
    var monFields: Set<String>
        get() = sp.getStringSet("monFields", setOf("cpu", "ram", "batt", "temp")) ?: emptySet()
        set(v) = sp.edit().putStringSet("monFields", v).apply()
}
