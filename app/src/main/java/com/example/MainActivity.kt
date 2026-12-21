package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.SelfImprovement
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.AppTab
import com.example.ui.MainViewModel
import com.example.ui.components.CalmaSomTopBar
import com.example.ui.components.RedFlagsModalSheet
import com.example.ui.screens.CbtScreen
import com.example.ui.screens.DiaryScreen
import com.example.ui.screens.GuideScreen
import com.example.ui.screens.SoundScreen
import com.example.ui.theme.CalmaSomTheme

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val navDestinations = listOf(
    NavDestination(
        tab = AppTab.SOUND,
        labelRes = R.string.nav_sound,
        selectedIcon = Icons.Rounded.GraphicEq,
        unselectedIcon = Icons.Outlined.GraphicEq
    ),
    NavDestination(
        tab = AppTab.CBT,
        labelRes = R.string.nav_cbt,
        selectedIcon = Icons.Rounded.SelfImprovement,
        unselectedIcon = Icons.Outlined.SelfImprovement
    ),
    NavDestination(
        tab = AppTab.DIARY,
        labelRes = R.string.nav_diary,
        selectedIcon = Icons.Rounded.Book,
        unselectedIcon = Icons.Outlined.Book
    ),
    NavDestination(
        tab = AppTab.GUIDE,
        labelRes = R.string.nav_guide,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook
    )
)

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CalmaSomTheme {
                CalmaSomApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun CalmaSomApp(viewModel: MainViewModel) {
    val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
    val audioState by viewModel.audioState.collectAsStateWithLifecycle()
    val presets by viewModel.presets.collectAsStateWithLifecycle()
    val diaryEntries by viewModel.diaryEntries.collectAsStateWithLifecycle()
    val showRedFlags by viewModel.showRedFlagsSheet.collectAsStateWithLifecycle()
    val checkedRedFlags by viewModel.checkedRedFlags.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Handle back press on secondary tabs -> return to Sound tab
    BackHandler(enabled = activeTab != AppTab.SOUND && !showRedFlags) {
        viewModel.selectTab(AppTab.SOUND)
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        val useRail = maxWidth >= 600.dp

        if (useRail) {
            Row(modifier = Modifier.fillMaxSize()) {
                NavigationRail(
                    containerColor = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .fillMaxHeight()
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    navDestinations.forEach { dest ->
                        val selected = dest.tab == activeTab
                        NavigationRailItem(
                            selected = selected,
                            onClick = { viewModel.selectTab(dest.tab) },
                            icon = {
                                Icon(
                                    imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                    contentDescription = stringResource(dest.labelRes)
                                )
                            },
                            label = { Text(stringResource(dest.labelRes)) },
                            modifier = Modifier.testTag("nav_${dest.tab.route}"),
                            colors = NavigationRailItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        )
                    }
                }

                Scaffold(
                    modifier = Modifier.weight(1f),
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    topBar = {
                        CalmaSomTopBar(
                            isPlaying = audioState.isPlaying,
                            onOpenRedFlags = viewModel::openRedFlagsSheet,
                            modifier = Modifier.statusBarsPadding()
                        )
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        TabContent(
                            activeTab = activeTab,
                            viewModel = viewModel,
                            audioState = audioState,
                            presets = presets,
                            diaryEntries = diaryEntries,
                            checkedRedFlags = checkedRedFlags,
                            contentPadding = PaddingValues(bottom = 16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 680.dp)
                        )
                    }
                }
            }
        } else {
            Scaffold(
                modifier = Modifier.fillMaxSize(),
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                topBar = {
                    Column(modifier = Modifier.statusBarsPadding()) {
                        CalmaSomTopBar(
                            isPlaying = audioState.isPlaying,
                            onOpenRedFlags = viewModel::openRedFlagsSheet
                        )
                    }
                },
                bottomBar = {
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.surface,
                        tonalElevation = 2.dp
                    ) {
                        navDestinations.forEach { dest ->
                            val selected = dest.tab == activeTab
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.selectTab(dest.tab) },
                                icon = {
                                    Icon(
                                        imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                        contentDescription = stringResource(dest.labelRes)
                                    )
                                },
                                label = { Text(stringResource(dest.labelRes)) },
                                modifier = Modifier.testTag("nav_${dest.tab.route}"),
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            )
                        }
                    }
                }
            ) { innerPadding ->
                TabContent(
                    activeTab = activeTab,
                    viewModel = viewModel,
                    audioState = audioState,
                    presets = presets,
                    diaryEntries = diaryEntries,
                    checkedRedFlags = checkedRedFlags,
                    contentPadding = innerPadding,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    if (showRedFlags) {
        RedFlagsModalSheet(onDismiss = viewModel::closeRedFlagsSheet)
    }
}

@Composable
private fun TabContent(
    activeTab: AppTab,
    viewModel: MainViewModel,
    audioState: com.example.audio.AudioEngineState,
    presets: List<com.example.data.SoundPresetEntity>,
    diaryEntries: List<com.example.data.DiaryEntryEntity>,
    checkedRedFlags: Set<Int>,
    contentPadding: PaddingValues,
    modifier: Modifier = Modifier
) {
    when (activeTab) {
        AppTab.SOUND -> SoundScreen(
            state = audioState,
            presets = presets,
            onTogglePlayback = viewModel::togglePlayback,
            onSelectProfile = viewModel::setProfile,
            onVolumeChange = viewModel::setVolume,
            onCutoffChange = viewModel::setCutoffHz,
            onToggleModulation = viewModel::setGentleModulation,
            onSelectTimer = viewModel::setSleepTimer,
            onLoadPreset = viewModel::loadPreset,
            onSavePreset = viewModel::saveCurrentToPreset,
            contentPadding = contentPadding,
            modifier = modifier
        )

        AppTab.CBT -> CbtScreen(
            contentPadding = contentPadding,
            modifier = modifier
        )

        AppTab.DIARY -> DiaryScreen(
            entries = diaryEntries,
            onAddEntry = viewModel::addDiaryEntry,
            onDeleteEntry = viewModel::deleteDiaryEntry,
            onNotify = viewModel::emitMessage,
            contentPadding = contentPadding,
            modifier = modifier
        )

        AppTab.GUIDE -> GuideScreen(
            checkedRedFlags = checkedRedFlags,
            onToggleRedFlagCheck = viewModel::toggleRedFlagCheck,
            onOpenRedFlagsSheet = viewModel::openRedFlagsSheet,
            contentPadding = contentPadding,
            modifier = modifier
        )
    }
}
