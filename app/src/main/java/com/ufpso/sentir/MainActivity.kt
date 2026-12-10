package com.ufpso.sentir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.ufpso.sentir.data.SentirApi
import com.ufpso.sentir.ui.MyApp
import com.ufpso.sentir.ui.theme.SENTIRTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        SentirApi.init(applicationContext)
        enableEdgeToEdge()
        setContent {
            SENTIRTheme {
                MyApp()
            }
        }
    }
}