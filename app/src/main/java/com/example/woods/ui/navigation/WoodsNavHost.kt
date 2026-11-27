package com.example.woods.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.*
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.woods.R
import com.example.woods.ui.components.WoodsImageCreditsScreen
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.NavType
import androidx.navigation.navArgument
import androidx.navigation.compose.*
import com.example.woods.AppContainer
import com.example.woods.data.remote.Lugar
import com.example.woods.ui.screens.account.AccountProfile
import com.example.woods.ui.screens.account.AccountState
import com.example.woods.ui.screens.account.AccountViewModel
import com.example.woods.ui.screens.catalog.*
import com.example.woods.ui.screens.home.HomeScreen
import com.example.woods.ui.screens.home.PronosticoViewModel
import com.example.woods.ui.screens.home.ConstructionHomeScreen
import com.example.woods.ui.screens.home.FurnitureHomeScreen
import com.example.woods.ui.screens.home.PersonalHomeScreen
import com.example.woods.ui.screens.detail.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WoodsNavHost(container: AppContainer, cuenta: AccountState, vmCuenta: AccountViewModel, lugar: Lugar) {
    val navController = rememberNavController()
    val entry by navController.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val isDetail = route == Routes.DETAIL
    val canGoBack = route != null && route != Routes.HOME
    Scaffold(topBar = {
        TopAppBar(
            title = {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    if (!canGoBack) Icon(painterResource(R.drawable.ic_woods_logo), null, Modifier.size(30.dp))
                    Text(when (route) {
                        Routes.DETAIL -> "Ficha de solución"
                        Routes.CONSTRUCTION -> "Construcción"
                        Routes.FURNITURE -> "Muebles"
                        Routes.PERSONAL -> "Proyectos personales"
                        Routes.OPTIONS -> "Alternativas"
                        "account" -> "Cuenta"
                        "image_credits" -> "Créditos de fotografías"
                        else -> "Woods"
                    })
                }
            },
            navigationIcon = {
                if (canGoBack) IconButton(onClick = { navController.popBackStack() }) {
                    Icon(painterResource(R.drawable.ic_woods_back), "Volver")
                }
            },
            actions = {
                if (route == Routes.HOME) {
                    TextButton(onClick = {
                        vmCuenta.cargarPerfil()
                        navController.navigate("account") { launchSingleTop = true }
                    }) {
                        Text("Mi perfil", color = MaterialTheme.colorScheme.onPrimary)
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.primary,
                titleContentColor = MaterialTheme.colorScheme.onPrimary,
                navigationIconContentColor = MaterialTheme.colorScheme.onPrimary)
        )
    }) { padding ->
        NavHost(navController, startDestination = Routes.HOME, modifier = Modifier.padding(padding).consumeWindowInsets(padding).imePadding(),
            enterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { it / 12 }
            },
            exitTransition = {
                fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { -it / 16 }
            },
            popEnterTransition = {
                fadeIn(tween(220)) + slideInHorizontally(tween(220)) { -it / 12 }
            },
            popExitTransition = {
                fadeOut(tween(160)) + slideOutHorizontally(tween(220)) { it / 16 }
            }
        ) {
            composable(Routes.HOME) {
                HomeScreen(onConstruction = { navController.navigate(Routes.CONSTRUCTION) },
                    onFurniture = { navController.navigate(Routes.FURNITURE) },
                    onPersonal = { navController.navigate(Routes.PERSONAL) },
                    onCredits = { navController.navigate("image_credits") })
            }
            composable("account") { AccountProfile(cuenta, vmCuenta, container.pronosticoRepository) }
            composable("image_credits") { WoodsImageCreditsScreen() }
            composable(Routes.CONSTRUCTION) {
                val vm: PronosticoViewModel = viewModel(key = "pronostico:${lugar.id}", factory = viewModelFactory {
                    initializer { PronosticoViewModel(container.pronosticoRepository, lugar) }
                })
                val pronostico by vm.uiState.collectAsStateWithLifecycle()
                ConstructionHomeScreen(
                    onCategory = { navController.navigate(Routes.catalog(it)) },
                    onExplore = { navController.navigate(Routes.catalog()) },
                    pronostico = pronostico,
                    lugar = lugar.etiqueta,
                    onConsultarPronostico = vm::consultar
                )
            }
            composable(Routes.FURNITURE) {
                FurnitureHomeScreen(onCategory = { navController.navigate(Routes.catalog(it, "furniture")) },
                    onExplore = { navController.navigate(Routes.catalog(section = "furniture")) })
            }
            composable(Routes.PERSONAL) {
                PersonalHomeScreen(onCategory = { navController.navigate(Routes.catalog(it, "personal")) },
                    onExplore = { navController.navigate(Routes.catalog(section = "personal")) })
            }
            composable(Routes.CATALOG, arguments = listOf(
                navArgument("category") { type = NavType.StringType; defaultValue = "" },
                navArgument("section") { type = NavType.StringType; defaultValue = "construction" }
            )) { catalogEntry ->
                val section = catalogEntry.arguments?.getString("section") ?: "construction"
                val lockedCategory = catalogEntry.arguments?.getString("category")?.takeIf { it.isNotBlank() }
                val vm: CatalogViewModel = viewModel(factory = viewModelFactory {
                    initializer { CatalogViewModel(container.solutionRepository, createSavedStateHandle(), lockedCategory, section) }
                })
                val state by vm.uiState.collectAsStateWithLifecycle()
                CatalogScreen(state, vm.projects, vm.categories,
                    lockedCategory, section,
                    vm::search, vm::category, vm::system, vm::need, vm::clear,
                    onOpen = { navController.navigate(Routes.options(it)) { launchSingleTop = true } })
            }
            composable(Routes.OPTIONS, arguments = listOf(navArgument("projectId") { type = NavType.StringType })) { entry ->
                val id = entry.arguments?.getString("projectId").orEmpty()
                MaterialOptionsScreen(container.solutionRepository.project(id), container.solutionRepository.options(id),
                    onOpen = { navController.navigate(Routes.detail(it)) { launchSingleTop = true } })
            }
            composable(Routes.DETAIL, arguments = listOf(navArgument("solutionId") { type = NavType.StringType })) { backStackEntry ->
                val id = backStackEntry.arguments?.getString("solutionId").orEmpty()
                val vm: SolutionDetailViewModel = viewModel(factory = viewModelFactory {
                    initializer { SolutionDetailViewModel(container.solutionRepository, id, createSavedStateHandle(), container.observationRepository, container.observationPhotoStore, container.observationLocationClient) }
                })
                val formState by vm.formState.collectAsStateWithLifecycle()
                val observationsState by vm.observationsState.collectAsStateWithLifecycle()
                SolutionDetailScreen(vm.uiState, formState = formState,
                    observationsState = observationsState,
                    onSave = vm::saveObservation, onRetryObservations = vm::loadObservations,
                    onDeleteObservation = vm::requestDelete, onCancelDelete = vm::cancelDelete,
                    onConfirmDelete = vm::confirmDelete,
                    onPreparePhoto = vm::preparePhotoCapture, onPhotoResult = vm::onPhotoCaptured,
                    onPhotoLaunchFailed = vm::onPhotoLaunchFailed, onRemovePhoto = vm::removeDraftPhoto,
                    onCameraPermissionDenied = vm::onCameraPermissionDenied,
                    onAttachLocation = vm::attachCurrentLocation,
                    onLocationPermissionDenied = vm::onLocationPermissionDenied,
                    onRemoveLocation = vm::removeDraftLocation, onCancelLocation = vm::cancelLocationSearch,
                    onTitle = vm::changeTitle, onNotes = vm::changeNotes,
                    onReview = vm::reviewObservation, onOpen = {
                        navController.navigate(Routes.detail(it)) {
                            popUpTo(Routes.DETAIL) { inclusive = true }
                            launchSingleTop = true
                        }
                    })
            }
        }
    }
}
