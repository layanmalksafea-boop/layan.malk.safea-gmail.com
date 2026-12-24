package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DashboardCustomize
import androidx.compose.material.icons.rounded.FolderSpecial
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.foundation.background
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Inventory2
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Movie
import androidx.compose.material.icons.rounded.MovieCreation
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.IconButton
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.security.configureAppCheck
import com.example.ui.components.PixoTopBar
import com.example.ui.screens.AssetBankScreen
import com.example.ui.screens.AudioScreen
import com.example.ui.screens.CharactersScreen
import com.example.ui.screens.DirectDownloadScreen
import com.example.ui.screens.DocumentaryScreen
import com.example.ui.screens.ExportHistoryScreen
import com.example.ui.screens.ImageStudioScreen
import com.example.ui.screens.SavedProjectsScreen
import com.example.ui.screens.SeriesScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TemplatesScreen
import com.example.ui.screens.VideoEditorScreen
import com.example.ui.theme.PixoGiTheme
import com.example.viewmodel.AppDestination
import com.example.viewmodel.PixoViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val viewModel: PixoViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // STEP 1: Mandatory App Check setup with launch intent before any UI or Firebase calls
        configureAppCheck(this, intent)

        enableEdgeToEdge()

        setContent {
            val settings by viewModel.settings.collectAsStateWithLifecycle()
            PixoGiTheme(
                themeId = settings.themeId,
                useCairoForBody = settings.useCairoForBody,
                fontScale = settings.fontScale
            ) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    PixoGiAppShell(viewModel = viewModel)
                }
            }
        }
    }
}

private data class MainNavTab(
    val destination: AppDestination,
    val labelAr: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val primaryTabs = listOf(
    MainNavTab(AppDestination.STUDIO, "الاستوديو", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome),
    MainNavTab(AppDestination.SERIES, "السلاسل", Icons.Rounded.Movie, Icons.Outlined.Movie),
    MainNavTab(AppDestination.CHARACTERS, "الشخصيات", Icons.Rounded.Group, Icons.Outlined.Group),
    MainNavTab(AppDestination.TEMPLATES, "القوالب", Icons.Rounded.DashboardCustomize, Icons.Outlined.DashboardCustomize),
    MainNavTab(AppDestination.AUDIO, "الصوت", Icons.Rounded.GraphicEq, Icons.Outlined.GraphicEq),
    MainNavTab(AppDestination.SETTINGS, "الإعدادات", Icons.Rounded.Settings, Icons.Outlined.Settings)
)

@Composable
private fun PixoGiAppShell(viewModel: PixoViewModel) {
    val destination by viewModel.currentDestination.collectAsStateWithLifecycle()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        viewModel.messages.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Back navigation returns from sub-screens or non-Studio tabs to Studio
    if (destination != AppDestination.STUDIO) {
        BackHandler {
            viewModel.navigate(AppDestination.STUDIO)
        }
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(300.dp)) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 12.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_pixo_foreground),
                            contentDescription = "أيقونة Pixo GI",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                        )
                        Column {
                            Text(
                                text = "Pixo GI",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "بكسو جي • الإصدار 1.0",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(15.dp))
                            Text(
                                "محلي مشفّر AES-256 • بلا علامة مائية",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "الأقسام الرئيسية",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    primaryTabs.forEach { tab ->
                        NavigationDrawerItem(
                            label = { Text(tab.labelAr) },
                            selected = destination == tab.destination,
                            icon = { Icon(if (destination == tab.destination) tab.selectedIcon else tab.unselectedIcon, contentDescription = null) },
                            onClick = {
                                viewModel.navigate(tab.destination)
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        "الاستوديوهات المتخصصة",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    listOf(
                        Triple(AppDestination.VIDEO_EDITOR, "تعديل الفيديو بـ GI", Icons.Rounded.MovieCreation),
                        Triple(AppDestination.IMAGE_STUDIO, "استوديو الصور", Icons.Rounded.Image),
                        Triple(AppDestination.SERIES, "صانع المسلسلات", Icons.Rounded.Movie),
                        Triple(AppDestination.DOCUMENTARY, "صانع الأفلام الوثائقية", Icons.Rounded.Public),
                        Triple(AppDestination.CHARACTERS, "مصمم الشخصيات", Icons.Rounded.Group),
                        Triple(AppDestination.ASSET_BANK, "بنك الأصول", Icons.Rounded.Inventory2),
                        Triple(AppDestination.DIRECT_DOWNLOAD, "التحميل المباشر للبرنامج", Icons.Rounded.Inventory2),
                        Triple(AppDestination.SAVED_PROJECTS, "المشاريع المحفوظة (.json)", Icons.Rounded.FolderSpecial),
                        Triple(AppDestination.EXPORT_HISTORY, "تاريخ التصدير (Pixo_GI.apk)", Icons.Rounded.History)
                    ).forEach { (dest, label, icon) ->
                        NavigationDrawerItem(
                            label = { Text(label) },
                            selected = destination == dest,
                            icon = { Icon(icon, contentDescription = null) },
                            onClick = {
                                viewModel.navigate(dest)
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            }
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val isWideScreen = maxWidth >= 840.dp

            Scaffold(
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    PixoTopBar(
                        title = if (destination == AppDestination.STUDIO) "Pixo GI" else destination.labelAr,
                        subtitle = if (destination == AppDestination.STUDIO) "بكسو جي • الإنتاج المحلي الذكي" else null,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        showEncryptionBadge = true,
                        trailingAction = {
                            when (destination) {
                                AppDestination.VIDEO_EDITOR -> IconButton(
                                    onClick = viewModel::saveEditorDraft,
                                    modifier = Modifier.testTag("topbar_save_draft_button")
                                ) {
                                    Icon(Icons.Rounded.Save, contentDescription = "حفظ المسودة")
                                }
                                else -> IconButton(
                                    onClick = { viewModel.navigate(AppDestination.SAVED_PROJECTS) },
                                    modifier = Modifier.testTag("topbar_saved_projects_button")
                                ) {
                                    Icon(Icons.Rounded.FolderSpecial, contentDescription = "المشاريع المحفوظة")
                                }
                            }
                        }
                    )
                },
                bottomBar = {
                    if (!isWideScreen && destination in primaryTabs.map { it.destination }) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow.copy(alpha = 0.88f),
                            tonalElevation = 6.dp
                        ) {
                            Column {
                                HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f))
                                NavigationBar(
                                    windowInsets = WindowInsets.navigationBars,
                                    containerColor = androidx.compose.ui.graphics.Color.Transparent
                                ) {
                                    primaryTabs.forEach { tab ->
                                        val selected = destination == tab.destination
                                        NavigationBarItem(
                                            selected = selected,
                                            onClick = { viewModel.navigate(tab.destination) },
                                            modifier = Modifier.testTag("bottom_tab_${tab.destination.name.lowercase()}"),
                                            icon = {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.labelAr
                                                )
                                            },
                                            label = {
                                                Text(
                                                    text = tab.labelAr,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    style = MaterialTheme.typography.labelSmall
                                                )
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(modifier = Modifier.fillMaxSize()) {
                    if (isWideScreen) {
                        NavigationRail(
                            modifier = Modifier
                                .padding(top = innerPadding.calculateTopPadding())
                                .windowInsetsPadding(WindowInsets.navigationBars),
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            primaryTabs.forEach { tab ->
                                val selected = destination == tab.destination
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.navigate(tab.destination) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.labelAr
                                        )
                                    },
                                    label = { Text(tab.labelAr, maxLines = 1) }
                                )
                            }
                        }
                    }

                    Crossfade(targetState = destination, label = "screen_crossfade", modifier = Modifier.weight(1f)) { current ->
                        when (current) {
                            AppDestination.STUDIO -> StudioScreen(viewModel, innerPadding)
                            AppDestination.SERIES -> SeriesScreen(viewModel, innerPadding)
                            AppDestination.CHARACTERS -> CharactersScreen(viewModel, innerPadding)
                            AppDestination.TEMPLATES -> TemplatesScreen(viewModel, innerPadding)
                            AppDestination.AUDIO -> AudioScreen(viewModel, innerPadding)
                            AppDestination.SETTINGS -> SettingsScreen(viewModel, innerPadding)
                            AppDestination.VIDEO_EDITOR -> VideoEditorScreen(viewModel, innerPadding)
                            AppDestination.IMAGE_STUDIO -> ImageStudioScreen(viewModel, innerPadding)
                            AppDestination.DOCUMENTARY -> DocumentaryScreen(viewModel, innerPadding)
                            AppDestination.SAVED_PROJECTS -> SavedProjectsScreen(viewModel, innerPadding)
                            AppDestination.ASSET_BANK -> AssetBankScreen(innerPadding)
                            AppDestination.DIRECT_DOWNLOAD -> DirectDownloadScreen(viewModel, innerPadding)
                            AppDestination.EXPORT_HISTORY -> ExportHistoryScreen(viewModel, innerPadding)
                        }
                    }
                }
            }
        }
    }
}
