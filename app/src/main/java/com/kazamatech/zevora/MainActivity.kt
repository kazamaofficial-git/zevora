package com.kazamatech.zevora

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import com.kazamatech.zevora.ui.ZevoraApp

/** Dibaca oleh layar yang perlu memeriksa ulang izin setelah pengguna kembali dari Pengaturan. */
object ResumeBus {
    var tick by mutableIntStateOf(0)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { ZevoraApp() }
    }

    override fun onResume() {
        super.onResume()
        ResumeBus.tick++
    }
}
