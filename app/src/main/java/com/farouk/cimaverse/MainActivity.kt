package com.farouk.cimaverse

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.*
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.navigation.compose.rememberNavController
import com.farouk.cimaverse.ui.navigation.NavGraph
import com.farouk.cimaverse.ui.navigation.Screen
import com.farouk.cimaverse.ui.theme.CimaVerseTheme
import com.farouk.cimaverse.utils.PrefsManager

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        // Install splash screen
        installSplashScreen()

        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val prefsManager = remember { PrefsManager(applicationContext) }
            val isDarkMode = prefsManager.isDarkMode

            CimaVerseTheme(darkTheme = isDarkMode) {
                val navController = rememberNavController()

                NavGraph(
                    navController = navController,
                    startDestination = Screen.Splash.route
                )
            }
        }
    }
}