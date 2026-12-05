package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Collections
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.ViewInAr
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.ai.configureAppCheck
import com.example.ui.AppScreen
import com.example.ui.MainViewModel
import com.example.ui.editor.EditorScreen
import com.example.ui.generator.GeneratorScreen
import com.example.ui.generator.ProgressScreen
import com.example.ui.home.HomeScreen
import com.example.ui.library.LibraryScreen
import com.example.ui.preview.PreviewScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.DeepNavyBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.IceWhite
import com.example.ui.theme.MidnightSurface
import com.example.ui.theme.MinecraftSkinAiTheme
import com.example.ui.theme.MutedBlueGrey
import com.example.ui.theme.NeonCyan

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Configure App Check with launch intent before any UI or Firebase operations
        configureAppCheck(this, intent)

        enableEdgeToEdge()
        setContent {
            MinecraftSkinAiTheme {
                MinecraftSkinAiApp()
            }
        }
    }
}

private data class BottomNavTab(
    val screen: AppScreen,
    val labelRu: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val BOTTOM_TABS = listOf(
    BottomNavTab(AppScreen.HOME, "Главная", Icons.Filled.Home, Icons.Outlined.Home),
    BottomNavTab(AppScreen.GENERATOR, "Создать", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    BottomNavTab(AppScreen.PREVIEW, "3D-вид", Icons.Filled.ViewInAr, Icons.Outlined.ViewInAr),
    BottomNavTab(AppScreen.LIBRARY, "Скины", Icons.Filled.Collections, Icons.Outlined.Collections),
    BottomNavTab(AppScreen.SETTINGS, "Опции", Icons.Filled.Settings, Icons.Outlined.Settings)
)

@Composable
fun MinecraftSkinAiApp(
    viewModel: MainViewModel = viewModel()
) {
    val navController = rememberNavController()
    val navBackStack by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStack?.destination?.route

    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val generatorInput by viewModel.generatorInput.collectAsStateWithLifecycle()
    val progressState by viewModel.progressState.collectAsStateWithLifecycle()
    val activeSkin by viewModel.activeSkin.collectAsStateWithLifecycle()
    val editorState by viewModel.editorState.collectAsStateWithLifecycle()
    val cameraState by viewModel.cameraState.collectAsStateWithLifecycle()
    val librarySkins by viewModel.librarySkins.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val lastExportResult by viewModel.lastExportResult.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.consumeToast()
        }
    }

    fun navigateTopLevel(screen: AppScreen) {
        navController.navigate(screen.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    val showBottomBar = currentRoute != AppScreen.PROGRESS.route && currentRoute != AppScreen.EDITOR.route

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = DeepNavyBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MidnightSurface,
                    contentColor = IceWhite
                ) {
                    BOTTOM_TABS.forEach { tab ->
                        val selected = currentRoute == tab.screen.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = { navigateTopLevel(tab.screen) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                    contentDescription = tab.labelRu
                                )
                            },
                            label = { Text(tab.labelRu) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = NeonCyan,
                                selectedTextColor = NeonCyan,
                                unselectedIconColor = MutedBlueGrey,
                                unselectedTextColor = MutedBlueGrey,
                                indicatorColor = ElectricBlue.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier.testTag("nav_${tab.screen.route}")
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            NavHost(
                navController = navController,
                startDestination = AppScreen.HOME.route
            ) {
                composable(AppScreen.HOME.route) {
                    HomeScreen(
                        activeSkin = activeSkin,
                        librarySkins = librarySkins,
                        onOpenGenerator = { navigateTopLevel(AppScreen.GENERATOR) },
                        onApplyTemplate = { desc, style, model ->
                            viewModel.applyQuickPreset(desc, style, model)
                            navigateTopLevel(AppScreen.GENERATOR)
                        },
                        onOpenActivePreview = { navigateTopLevel(AppScreen.PREVIEW) },
                        onOpenActiveEditor = { navController.navigate(AppScreen.EDITOR.route) },
                        onOpenSavedSkin = { saved ->
                            viewModel.openSavedSkin(saved) {
                                navigateTopLevel(AppScreen.PREVIEW)
                            }
                        },
                        onOpenLibrary = { navigateTopLevel(AppScreen.LIBRARY) },
                        onOpenSettings = { navigateTopLevel(AppScreen.SETTINGS) }
                    )
                }

                composable(AppScreen.GENERATOR.route) {
                    GeneratorScreen(
                        input = generatorInput,
                        onDescriptionChange = viewModel::updateDescription,
                        onSelectStyle = viewModel::selectStyle,
                        onSelectModel = viewModel::selectModel,
                        onToggleOuterLayer = viewModel::toggleOuterLayer,
                        onSelectAccentHex = viewModel::selectAccentHex,
                        onShuffleVariant = viewModel::shuffleVariantSeed,
                        onGenerateWithAi = {
                            if (generatorInput.description.isBlank()) {
                                viewModel.showToast("Опишите персонажа перед генерацией.")
                            } else {
                                navController.navigate(AppScreen.PROGRESS.route)
                                viewModel.startAiGeneration {
                                    navController.navigate(AppScreen.PREVIEW.route) {
                                        popUpTo(AppScreen.PROGRESS.route) { inclusive = true }
                                    }
                                }
                            }
                        },
                        onGenerateLocal = {
                            navController.navigate(AppScreen.PROGRESS.route)
                            viewModel.startLocalGeneration {
                                navController.navigate(AppScreen.PREVIEW.route) {
                                    popUpTo(AppScreen.PROGRESS.route) { inclusive = true }
                                }
                            }
                        }
                    )
                }

                composable(AppScreen.PROGRESS.route) {
                    ProgressScreen(
                        state = progressState,
                        onRetryAi = {
                            viewModel.startAiGeneration {
                                navController.navigate(AppScreen.PREVIEW.route) {
                                    popUpTo(AppScreen.PROGRESS.route) { inclusive = true }
                                }
                            }
                        },
                        onUseLocalFallback = {
                            viewModel.startLocalGeneration {
                                navController.navigate(AppScreen.PREVIEW.route) {
                                    popUpTo(AppScreen.PROGRESS.route) { inclusive = true }
                                }
                            }
                        },
                        onCancelAndBack = {
                            viewModel.cancelGeneration()
                            navController.popBackStack()
                        }
                    )
                }

                composable(AppScreen.PREVIEW.route) {
                    PreviewScreen(
                        activeSkin = activeSkin,
                        cameraState = cameraState,
                        defaultResolution = settings.defaultResolution,
                        exportResult = lastExportResult,
                        onRotateDelta = viewModel::rotateCamera,
                        onZoomDelta = viewModel::zoomCamera,
                        onSetPreset = viewModel::setCameraPreset,
                        onToggleAutoRotate = viewModel::toggleAutoRotate,
                        onToggleAnimatePose = viewModel::toggleAnimatePose,
                        onSwitchModelType = viewModel::switchActiveModelType,
                        onToggleOuterLayer = viewModel::toggleActiveOuterLayer,
                        onGenerateVariant = viewModel::generateAnotherVariant,
                        onSaveToLibrary = viewModel::saveActiveSkinToLibrary,
                        onOpenEditor = { navController.navigate(AppScreen.EDITOR.route) },
                        onRenameSkin = viewModel::renameActiveSkin,
                        onSavePng = viewModel::exportPngToDownloads,
                        onSharePng = viewModel::buildSharePngIntent,
                        onSaveMcpack = viewModel::exportMcpackToDownloads,
                        onShareMcpack = viewModel::buildShareMcpackIntent,
                        onClearExportResult = viewModel::clearExportResult
                    )
                }

                composable(AppScreen.EDITOR.route) {
                    EditorScreen(
                        activeSkin = activeSkin,
                        editorState = editorState,
                        onSelectTool = viewModel::setEditorTool,
                        onSelectColor = viewModel::setEditorColor,
                        onToggleBaseLayer = viewModel::toggleEditorBaseLayer,
                        onToggleOuterLayer = viewModel::toggleEditorOuterLayer,
                        onToggleUvGrid = viewModel::toggleEditorUvGrid,
                        onSelectRegion = viewModel::selectEditorRegion,
                        onSetZoom = viewModel::setEditorZoom,
                        onApplyPixel = viewModel::applyEditorPixel,
                        onUndo = viewModel::undoEdit,
                        onRedo = viewModel::redoEdit,
                        onDoneToPreview = {
                            navigateTopLevel(AppScreen.PREVIEW)
                        }
                    )
                }

                composable(AppScreen.LIBRARY.route) {
                    LibraryScreen(
                        skins = librarySkins,
                        activeSkin = activeSkin,
                        defaultResolution = settings.defaultResolution,
                        exportResult = lastExportResult,
                        onOpenInPreview = { saved ->
                            viewModel.openSavedSkin(saved) {
                                navigateTopLevel(AppScreen.PREVIEW)
                            }
                        },
                        onOpenInEditor = { saved ->
                            viewModel.openSavedSkin(saved) {
                                navController.navigate(AppScreen.EDITOR.route)
                            }
                        },
                        onOpenForExport = { saved, onReady ->
                            viewModel.openSavedSkin(saved, onReady)
                        },
                        onRenameSkin = viewModel::renameLibrarySkin,
                        onDeleteSkin = viewModel::deleteLibrarySkin,
                        onCreateNew = { navigateTopLevel(AppScreen.GENERATOR) },
                        onRenameActive = viewModel::renameActiveSkin,
                        onSavePng = viewModel::exportPngToDownloads,
                        onSharePng = viewModel::buildSharePngIntent,
                        onSaveMcpack = viewModel::exportMcpackToDownloads,
                        onShareMcpack = viewModel::buildShareMcpackIntent,
                        onClearExportResult = viewModel::clearExportResult
                    )
                }

                composable(AppScreen.SETTINGS.route) {
                    SettingsScreen(
                        settings = settings,
                        onChangeDefaultModel = viewModel::updateDefaultModel,
                        onChangeDefaultOuterLayer = viewModel::updateDefaultOuterLayer,
                        onChangeDefaultResolution = viewModel::updateDefaultResolution,
                        onChangeAutoRotate3D = viewModel::updateAutoRotate3D,
                        onChangeAnimatePose3D = viewModel::updateAnimatePose3D,
                        onClearExportCache = viewModel::clearExportCache
                    )
                }
            }
        }
    }
}
