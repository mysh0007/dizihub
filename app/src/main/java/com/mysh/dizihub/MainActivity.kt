package com.mysh.dizihub

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import com.mysh.dizihub.ui.AppRoot
import com.mysh.dizihub.ui.theme.Background
import com.mysh.dizihub.ui.theme.DiziHubTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DiziHubTheme {
                Box(Modifier.fillMaxSize().background(Background)) {
                    AppRoot()
                }
            }
        }
    }
}

