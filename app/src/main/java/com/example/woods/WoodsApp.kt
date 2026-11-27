package com.example.woods

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.woods.ui.screens.account.AccountGate
import com.example.woods.ui.screens.account.AccountProfile
import com.example.woods.ui.screens.account.AccountViewModel
import com.example.woods.ui.navigation.WoodsNavHost
import com.example.woods.ui.theme.WoodsTheme

@Composable
fun WoodsApp() {
    val context = LocalContext.current.applicationContext
    val container = remember(context) { AppContainer(context) }
    val vm: AccountViewModel = viewModel(factory = viewModelFactory {
        initializer { AccountViewModel(container.usuariosRepository) }
    })
    val state by vm.uiState.collectAsStateWithLifecycle()
    WoodsTheme(dynamicColor = false) {
        val sesion = state.session
        when {
            sesion == null -> AccountGate(state, vm, container.pronosticoRepository)
            sesion.perfil.lugar == null -> AccountProfile(state, vm, container.pronosticoRepository)
            else -> WoodsNavHost(container, state, vm, sesion.perfil.lugar)
        }
    }
}
