package com.vitasync.health

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.health.connect.client.PermissionController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.vitasync.health.data.healthconnect.HealthConnectManager
import com.vitasync.health.ui.HealthViewModel
import com.vitasync.health.ui.screens.DashboardScreen
import com.vitasync.health.ui.screens.GoogleHealthScreen
import com.vitasync.health.ui.screens.ScannerScreen
import com.vitasync.health.ui.screens.SleepScreen
import com.vitasync.health.ui.screens.WeightScreen
import com.vitasync.health.ui.theme.VitaSyncTheme

private enum class AppDestination(val label: String, val icon: ImageVector) {
    DASHBOARD("Resumo", Icons.Rounded.Dashboard),
    SCANNER("Escanear", Icons.Rounded.QrCodeScanner),
    WEIGHT("Peso", Icons.Rounded.MonitorWeight),
    SLEEP("Sono", Icons.Rounded.Bedtime),
    GOOGLE_HEALTH("G. Health", Icons.Rounded.HealthAndSafety)
}

class MainActivity : ComponentActivity() {

    private val viewModel: HealthViewModel by viewModels {
        HealthViewModel.Factory((application as VitaSyncApplication).repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            VitaSyncTheme {
                VitaSyncApp(viewModel = viewModel)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshHealthConnectStatus(autoSyncIfConnected = false)
    }
}

@Composable
private fun VitaSyncApp(viewModel: HealthViewModel) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scannerState by viewModel.scannerState.collectAsStateWithLifecycle()
    var currentDestination by rememberSaveable { mutableStateOf(AppDestination.DASHBOARD) }
    val snackbarHostState = remember { SnackbarHostState() }

    val healthPermissionLauncher = rememberLauncherForActivityResult(
        contract = PermissionController.createRequestPermissionResultContract()
    ) { granted ->
        if (granted.containsAll(HealthConnectManager.REQUIRED_PERMISSIONS)) {
            viewModel.postMessage("Google Health Connect conectado com sucesso!")
            viewModel.syncWithHealthConnect()
        } else {
            viewModel.refreshHealthConnectStatus()
            viewModel.postMessage("Algumas permissões do Google Health não foram concedidas.")
        }
    }

    LaunchedEffect(uiState.snackbarMessage) {
        val message = uiState.snackbarMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearSnackbar()
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        bottomBar = {
            NavigationBar {
                AppDestination.entries.forEach { dest ->
                    NavigationBarItem(
                        selected = currentDestination == dest,
                        onClick = { currentDestination = dest },
                        icon = { Icon(dest.icon, contentDescription = dest.label) },
                        label = { Text(dest.label, maxLines = 1) }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (currentDestination) {
                AppDestination.DASHBOARD -> DashboardScreen(
                    uiState = uiState,
                    onNavigateToScanner = { currentDestination = AppDestination.SCANNER },
                    onNavigateToWeight = { currentDestination = AppDestination.WEIGHT },
                    onNavigateToSleep = { currentDestination = AppDestination.SLEEP },
                    onNavigateToGoogleHealth = { currentDestination = AppDestination.GOOGLE_HEALTH },
                    onSyncNow = { viewModel.syncWithHealthConnect() }
                )

                AppDestination.SCANNER -> ScannerScreen(
                    uiState = uiState,
                    scannerState = scannerState,
                    onBarcodeDetected = { viewModel.onBarcodeScanned(it) },
                    onPhotoAnalyzed = { food, msg -> viewModel.onPhotoFoodAnalyzed(food, msg) },
                    onSearchQueryChange = { viewModel.onSearchQueryChange(it) },
                    onSelectFood = { viewModel.selectScannedFood(it) },
                    onClearSelectedFood = { viewModel.clearSelectedFood() },
                    onLogFood = { food, grams, meal -> viewModel.logFood(food, grams, meal) },
                    onDeleteFoodLog = { viewModel.deleteFoodLog(it) }
                )

                AppDestination.WEIGHT -> WeightScreen(
                    uiState = uiState,
                    onAddWeight = { kg, note -> viewModel.addWeight(kg, note) },
                    onDeleteWeight = { viewModel.deleteWeight(it) }
                )

                AppDestination.SLEEP -> SleepScreen(
                    uiState = uiState,
                    onAddSleep = { start, end, quality, deep, rem, light, awake, notes ->
                        viewModel.addSleep(start, end, quality, deep, rem, light, awake, notes)
                    },
                    onDeleteSleep = { viewModel.deleteSleep(it) }
                )

                AppDestination.GOOGLE_HEALTH -> GoogleHealthScreen(
                    uiState = uiState,
                    onRequestHealthPermissions = {
                        try {
                            healthPermissionLauncher.launch(HealthConnectManager.REQUIRED_PERMISSIONS)
                        } catch (_: Exception) {
                            viewModel.postMessage("Não foi possível abrir o diálogo do Google Health Connect.")
                        }
                    },
                    onInstallHealthConnect = {
                        try {
                            context.startActivity(viewModel.createHealthConnectInstallIntent())
                        } catch (_: Exception) {
                            viewModel.postMessage("Abra a Google Play Store e busque por 'Conexão Saúde' (Health Connect).")
                        }
                    },
                    onSyncNow = { viewModel.syncWithHealthConnect() },
                    onSaveGoals = { viewModel.saveGoals(it) }
                )
            }
        }
    }
}
