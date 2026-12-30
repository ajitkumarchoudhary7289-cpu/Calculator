package com.example

import android.hardware.display.DisplayManager
import android.os.Bundle
import android.view.Display
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalance
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.AnimatedSplashScreen
import com.example.ui.navigation.AppRoutes
import com.example.ui.screens.EmiLoanCalculatorScreen
import com.example.ui.screens.FinanceHubScreen
import com.example.ui.screens.FinanceToolDetailScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MainCalculatorScreen
import com.example.ui.screens.ScientificCalculatorScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SmartBillHistoryScreen
import com.example.ui.screens.SmartTextCalculatorScreen
import com.example.ui.screens.ThemePickerScreen
import com.example.ui.screens.UnitConverterScreen
import com.example.ui.theme.CalculatorProMaxTheme
import com.example.ui.viewmodel.MainViewModel
import com.example.ui.viewmodel.SmartTextViewModel

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val bottomNavTabs = listOf(
    BottomNavTab(AppRoutes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home),
    BottomNavTab(AppRoutes.CALCULATOR, "Calculator", Icons.Rounded.Calculate, Icons.Outlined.Calculate),
    BottomNavTab(AppRoutes.FINANCE, "Finance", Icons.Rounded.AccountBalance, Icons.Outlined.AccountBalance),
    BottomNavTab(AppRoutes.HISTORY, "History", Icons.Rounded.History, Icons.Outlined.History),
    BottomNavTab(AppRoutes.SETTINGS, "Settings", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableHighestRefreshRate()
        enableEdgeToEdge()
        setContent {
            val viewModel: MainViewModel = viewModel()
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            var showSplash by rememberSaveable { mutableStateOf(true) }

            val isDarkTheme = when (settings.themeMode) {
                com.example.ui.theme.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
                com.example.ui.theme.ThemeMode.DARK -> true
                com.example.ui.theme.ThemeMode.LIGHT -> false
            }

            CalculatorProMaxTheme(
                themeMode = settings.themeMode,
                accentTheme = settings.accentTheme
            ) {
                AnimatedContent(
                    targetState = showSplash,
                    transitionSpec = {
                        fadeIn(animationSpec = androidx.compose.animation.core.tween(150)) togetherWith
                            fadeOut(animationSpec = androidx.compose.animation.core.tween(120))
                    },
                    label = "splash_transition"
                ) { isSplash ->
                    if (isSplash) {
                        AnimatedSplashScreen(
                            isDarkTheme = isDarkTheme,
                            accentTheme = settings.accentTheme,
                            onFinished = { showSplash = false }
                        )
                    } else {
                        CalculatorProMaxApp(viewModel = viewModel)
                    }
                }
            }
        }
    }

    private fun enableHighestRefreshRate() {
        val displayManager = getSystemService(DisplayManager::class.java) ?: return
        val display = displayManager.getDisplay(Display.DEFAULT_DISPLAY) ?: return
        val currentMode = display.mode ?: return
        val bestMode = display.supportedModes
            .filter {
                it.physicalWidth == currentMode.physicalWidth &&
                    it.physicalHeight == currentMode.physicalHeight
            }
            .maxByOrNull { it.refreshRate }
            ?: display.supportedModes.maxByOrNull { it.refreshRate }
            ?: return

        window.attributes = window.attributes.apply {
            preferredDisplayModeId = bestMode.modeId
            preferredRefreshRate = bestMode.refreshRate
        }
    }
}

@Composable
private fun CalculatorProMaxApp(
    viewModel: MainViewModel,
    smartTextViewModel: SmartTextViewModel = viewModel()
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val allHistory by viewModel.allHistory.collectAsStateWithLifecycle()
    val recentHistory by viewModel.recentHistory.collectAsStateWithLifecycle()
    val stdCalcState by viewModel.stdCalcState.collectAsStateWithLifecycle()
    val sciCalcState by viewModel.sciCalcState.collectAsStateWithLifecycle()
    val converterState by viewModel.converterState.collectAsStateWithLifecycle()
    val smartTextState by smartTextViewModel.uiState.collectAsStateWithLifecycle()
    val filteredBills by smartTextViewModel.filteredBills.collectAsStateWithLifecycle()
    val billSearchQuery by smartTextViewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedBillIds by smartTextViewModel.selectedBillIds.collectAsStateWithLifecycle()

    val isDarkTheme = when (settings.themeMode) {
        com.example.ui.theme.ThemeMode.SYSTEM -> androidx.compose.foundation.isSystemInDarkTheme()
        com.example.ui.theme.ThemeMode.DARK -> true
        com.example.ui.theme.ThemeMode.LIGHT -> false
    }

    val showBottomBar = currentRoute in bottomNavTabs.map { it.route }

    val navigateToRoute: (String) -> Unit = { route ->
        if (route in bottomNavTabs.map { it.route }) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        } else {
            navController.navigate(route) {
                launchSingleTop = true
            }
        }
    }

    val containerBg = if (currentRoute == AppRoutes.CALCULATOR) {
        if (isDarkTheme) com.example.ui.theme.CalcDisplayDark else com.example.ui.theme.CalcDisplayLight
    } else {
        MaterialTheme.colorScheme.background
    }
    val navBg = if (currentRoute == AppRoutes.CALCULATOR) {
        if (isDarkTheme) com.example.ui.theme.CalcTrayDark else com.example.ui.theme.CalcTrayLight
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }

    Scaffold(
        containerColor = containerBg,
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = navBg,
                    tonalElevation = if (currentRoute == AppRoutes.CALCULATOR) 0.dp else 4.dp
                ) {
                    bottomNavTabs.forEach { tab ->
                        val selected = currentRoute == tab.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateToRoute(tab.route) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.label
                                )
                            },
                            label = { Text(tab.label, maxLines = 1) },
                            modifier = Modifier.testTag("nav_${tab.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppRoutes.CALCULATOR,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 760.dp)
            ) {
                composable(AppRoutes.HOME) {
                    HomeScreen(
                        pinnedToolIds = settings.pinnedTools,
                        recentHistory = recentHistory,
                        onNavigate = navigateToRoute,
                        onTogglePin = viewModel::togglePinnedTool
                    )
                }

                composable(AppRoutes.CALCULATOR) {
                    MainCalculatorScreen(
                        state = stdCalcState,
                        isDarkTheme = isDarkTheme,
                        accentTheme = settings.accentTheme,
                        hapticsEnabled = settings.hapticsEnabled,
                        soundEnabled = settings.soundEnabled,
                        onToken = { viewModel.onCalcToken(it, isScientific = false) },
                        onClear = { viewModel.onCalcClear(isScientific = false) },
                        onBackspace = { viewModel.onCalcBackspace(isScientific = false) },
                        onUnary = { viewModel.onCalcUnary(it, isScientific = false) },
                        onEquals = { viewModel.onCalcEquals(isScientific = false) },
                        onOpenTools = { navigateToRoute(AppRoutes.HOME) },
                        onOpenScientific = { navigateToRoute(AppRoutes.SCIENTIFIC) },
                        onOpenSmartText = { navigateToRoute(AppRoutes.SMART_TEXT) },
                        onOpenHistory = { navigateToRoute(AppRoutes.HISTORY) }
                    )
                }

                composable(AppRoutes.FINANCE) {
                    FinanceHubScreen(
                        pinnedToolIds = settings.pinnedTools,
                        onNavigate = navigateToRoute,
                        onTogglePin = viewModel::togglePinnedTool
                    )
                }

                composable(AppRoutes.HISTORY) {
                    HistoryScreen(
                        history = allHistory,
                        onToggleFavorite = viewModel::toggleFavorite,
                        onDeleteItem = viewModel::deleteHistoryItem,
                        onClearAll = viewModel::clearAllHistory
                    )
                }

                composable(AppRoutes.SETTINGS) {
                    SettingsScreen(
                        settings = settings,
                        isDarkTheme = isDarkTheme,
                        onSetThemeMode = viewModel::setThemeMode,
                        onSetAccentTheme = viewModel::setAccentTheme,
                        onOpenAllThemes = { navigateToRoute(AppRoutes.THEMES) },
                        onSetHaptics = viewModel::setHapticsEnabled,
                        onSetSound = viewModel::setSoundEnabled,
                        onSetCurrency = viewModel::setCurrencySymbol,
                        onClearHistory = viewModel::clearAllHistory
                    )
                }

                composable(AppRoutes.THEMES) {
                    ThemePickerScreen(
                        activeTheme = settings.accentTheme,
                        isDarkTheme = isDarkTheme,
                        onSelectTheme = viewModel::setAccentTheme,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.SCIENTIFIC) {
                    ScientificCalculatorScreen(
                        state = sciCalcState,
                        useDegrees = settings.useDegrees,
                        hapticsEnabled = settings.hapticsEnabled,
                        soundEnabled = settings.soundEnabled,
                        onToggleDegrees = viewModel::setUseDegrees,
                        onToken = { viewModel.onCalcToken(it, isScientific = true) },
                        onClear = { viewModel.onCalcClear(isScientific = true) },
                        onBackspace = { viewModel.onCalcBackspace(isScientific = true) },
                        onUnary = { viewModel.onCalcUnary(it, isScientific = true) },
                        onEquals = { viewModel.onCalcEquals(isScientific = true) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.CONVERTER) {
                    UnitConverterScreen(
                        state = converterState,
                        onSelectCategory = viewModel::setConverterCategory,
                        onInputChange = viewModel::setConverterInput,
                        onSelectFrom = viewModel::setConverterFromUnit,
                        onSelectTo = viewModel::setConverterToUnit,
                        onSwap = viewModel::swapConverterUnits,
                        onSaveHistory = viewModel::saveCalculation,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.EMI) {
                    EmiLoanCalculatorScreen(
                        loanTypeId = "emi",
                        currencySymbol = settings.currencySymbol,
                        onSaveHistory = viewModel::saveCalculation,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(
                    route = AppRoutes.FINANCE_TOOL,
                    arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                ) { entry ->
                    val toolId = entry.arguments?.getString("toolId") ?: "emi"
                    FinanceToolDetailScreen(
                        toolId = toolId,
                        currencySymbol = settings.currencySymbol,
                        onSaveHistory = viewModel::saveCalculation,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.SMART_TEXT) {
                    SmartTextCalculatorScreen(
                        state = smartTextState,
                        currencySymbol = settings.currencySymbol,
                        onRawInputChange = smartTextViewModel::onRawInputChanged,
                        onCalculate = { smartTextViewModel.calculateFromText(autoSave = true) },
                        onApplyPreset = smartTextViewModel::applyPresetAndCalculate,
                        onClearAll = smartTextViewModel::clearAll,
                        onBillTitleChange = smartTextViewModel::setBillTitle,
                        onAddItem = smartTextViewModel::addItem,
                        onUpdateItem = smartTextViewModel::updateItem,
                        onAdjustItemQty = smartTextViewModel::adjustItemQuantity,
                        onDeleteItem = smartTextViewModel::deleteItem,
                        onDiscountChange = smartTextViewModel::setDiscount,
                        onGstChange = smartTextViewModel::setGst,
                        onAdditionalChargesChange = smartTextViewModel::setAdditionalCharges,
                        onAmountPaidChange = smartTextViewModel::setAmountPaid,
                        onSaveChanges = smartTextViewModel::persistCurrentBill,
                        onBuildBillSnapshot = smartTextViewModel::buildCurrentEntitySnapshot,
                        onConsumeStatus = smartTextViewModel::clearStatusMessage,
                        onOpenHistory = { navigateToRoute(AppRoutes.SMART_BILL_HISTORY) },
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(AppRoutes.SMART_BILL_HISTORY) {
                    SmartBillHistoryScreen(
                        bills = filteredBills,
                        searchQuery = billSearchQuery,
                        selectedIds = selectedBillIds,
                        currencySymbol = settings.currencySymbol,
                        onSearchChange = smartTextViewModel::setSearchQuery,
                        onToggleSelect = smartTextViewModel::toggleSelectBill,
                        onSelectAll = smartTextViewModel::selectAllVisibleBills,
                        onClearSelection = smartTextViewModel::clearSelection,
                        onOpenBill = { bill ->
                            smartTextViewModel.loadBill(bill)
                            navController.navigate(AppRoutes.SMART_TEXT) {
                                popUpTo(AppRoutes.SMART_TEXT) { inclusive = true }
                                launchSingleTop = true
                            }
                        },
                        onDeleteBill = smartTextViewModel::deleteBill,
                        onBack = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}
