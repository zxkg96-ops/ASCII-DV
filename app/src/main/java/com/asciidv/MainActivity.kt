package com.asciidv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.asciidv.ui.navigation.GlassAppShell
import com.asciidv.ui.theme.AsciiDVGlassTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContent {
            AsciiDVGlassTheme {
                GlassAppShell()
            }
        }
    }
}
