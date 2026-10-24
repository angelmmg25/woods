package com.example.woods

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.example.woods.ui.navigation.WoodsNavHost
import com.example.woods.ui.theme.WoodsTheme

@Composable
fun WoodsApp() {
    val context = LocalContext.current.applicationContext
    val container = remember(context) { AppContainer(context) }
    WoodsTheme(dynamicColor = false) { WoodsNavHost(container) }
}
