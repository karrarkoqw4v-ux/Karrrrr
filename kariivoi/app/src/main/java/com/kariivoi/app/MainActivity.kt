package com.kariivoi.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import com.kariivoi.app.data.AppDatabase
import com.kariivoi.app.ui.KariiVoiApp
import com.kariivoi.app.ui.theme.KariiTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = AppDatabase.getInstance(applicationContext)
        setContent { KariiTheme { KariiVoiApp(database = database) } }
    }
}
