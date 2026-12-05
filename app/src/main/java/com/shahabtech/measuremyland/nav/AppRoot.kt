package com.shahabtech.measuremyland.nav

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.shahabtech.measuremyland.R
import com.shahabtech.measuremyland.data.AppViewModel
import com.shahabtech.measuremyland.theme.AppTheme
import com.shahabtech.measuremyland.ui.components.AppToastHost
import com.shahabtech.measuremyland.ui.screens.HomeScreen
import com.shahabtech.measuremyland.ui.screens.MeasureScreen
import com.shahabtech.measuremyland.ui.screens.PointsScreen
import com.shahabtech.measuremyland.ui.screens.ResultScreen
import com.shahabtech.measuremyland.ui.screens.SettingsScreen
import kotlinx.coroutines.launch

data class Tab(val route: String, val label: Int, val icon: ImageVector)

data class DrawerEntry(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppRoot(vm: AppViewModel) {
    val toast by vm.toast.collectAsState()
    val c = AppTheme.colors

    Box(Modifier.fillMaxSize().background(c.background)) {
        AppShell(vm)
        AppToastHost(toast) { vm.clearToast() }
    }
}

@Composable
private fun BottomBar(tabs: List<Tab>, current: String?, onSelect: (String) -> Unit) {
    val c = AppTheme.colors
    // Floating rounded bar in the app palette, gold top accent, green pill on the active tab.
    Box(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp)) {
        Column(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).background(c.surface)
                .padding(horizontal = 8.dp, vertical = 8.dp)
        ) {
            Box(Modifier.fillMaxWidth().height(3.dp).clip(RoundedCornerShape(3.dp)).background(c.gold))
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                tabs.forEach { tab ->
                    val selected = current == tab.route
                    Column(
                        Modifier.weight(1f).clip(RoundedCornerShape(14.dp))
                            .background(if (selected) c.green else c.surface)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = c.blueSoft)
                            ) { onSelect(tab.route) }
                            .padding(vertical = 7.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(tab.icon, contentDescription = null, tint = if (selected) c.ink else c.inkSoft, modifier = Modifier.height(21.dp))
                        Text(stringResource(tab.label), fontSize = 10.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium, color = if (selected) c.ink else c.inkSoft, maxLines = 1, softWrap = false)
                    }
                }
            }
        }
    }
}

/** The one top bar used on every screen: drawer/back on the left, title, three-dot menu on the right. */
@Composable
private fun AppTopBar(title: String, isDetail: Boolean, onNavIcon: () -> Unit, menuItems: List<Pair<String, () -> Unit>>) {
    val c = AppTheme.colors
    var menuOpen by remember { mutableStateOf(false) }
    // Same color as the screen and status bar, so the bar merges with the app instead of sitting on it.
    Column(Modifier.fillMaxWidth().background(c.background)) {
        Row(
            Modifier.fillMaxWidth().height(56.dp).padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onNavIcon) {
                Icon(if (isDetail) Icons.Filled.ArrowBack else Icons.Filled.Menu, contentDescription = null, tint = c.ink)
            }
            Text(
                title, fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = c.ink,
                maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
            )
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = null, tint = c.ink)
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, modifier = Modifier.background(c.surface)) {
                    menuItems.forEach { (label, action) ->
                        DropdownMenuItem(
                            text = { Text(label, color = c.ink, maxLines = 1) },
                            onClick = { menuOpen = false; action() }
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(3.dp).background(c.gold))
    }
}

/** Drawer body: brand header, grouped links, version pinned at the bottom. No account, so no sign out. */
@Composable
private fun AppDrawerContent(
    groups: List<Pair<String?, List<DrawerEntry>>>,
    currentKey: String?,
    onNavigate: (String) -> Unit
) {
    val c = AppTheme.colors
    Column(Modifier.fillMaxHeight()) {
        Column(Modifier.fillMaxWidth().padding(18.dp)) {
            // Brand mark: green tile with the M letter, wordmark beside it, tagline under it.
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.height(46.dp).width(46.dp).clip(RoundedCornerShape(13.dp)).background(c.green),
                    contentAlignment = Alignment.Center
                ) {
                    Text("M", fontSize = 25.sp, fontWeight = FontWeight.ExtraBold, color = c.ink)
                }
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(stringResource(R.string.app_name), fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = c.ink, maxLines = 1)
                    Text(
                        stringResource(R.string.tagline), fontSize = 11.sp, fontWeight = FontWeight.SemiBold,
                        color = if (c.isDark) c.gold else c.greenDark, maxLines = 1
                    )
                }
            }
            Spacer(Modifier.height(14.dp))
            Text("Offline land measurement", fontWeight = FontWeight.Bold, color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("Surveys stay on this phone", color = c.inkSoft, fontSize = 12.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.border))
        LazyColumn(Modifier.weight(1f).padding(vertical = 8.dp)) {
            groups.forEach { (header, entries) ->
                if (header != null) {
                    item {
                        Text(
                            header.uppercase(), fontSize = 11.sp, fontWeight = FontWeight.Bold, color = c.inkSoft,
                            modifier = Modifier.padding(start = 22.dp, end = 16.dp, top = 14.dp, bottom = 4.dp), maxLines = 1
                        )
                    }
                }
                items(entries) { e ->
                    val selected = e.route == currentKey
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 2.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(if (selected) c.green else c.background)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = ripple(color = c.blueSoft)
                            ) { onNavigate(e.route) }
                            .padding(horizontal = 12.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(e.icon, contentDescription = null, tint = if (selected) c.ink else c.inkSoft, modifier = Modifier.height(20.dp))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            e.label, fontSize = 14.sp,
                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                            color = c.ink, maxLines = 1, overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(c.border))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 22.dp, vertical = 15.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Filled.Settings, contentDescription = null, tint = c.inkSoft, modifier = Modifier.height(20.dp))
            Spacer(Modifier.width(12.dp))
            Text("Version 1.0.0", fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = c.inkSoft, maxLines = 1)
        }
    }
}

/**
 * The single shared shell for the whole app. Every screen lives inside it, so the
 * top bar, the navigation drawer and the bottom bar are present and identical everywhere.
 */
@Composable
private fun AppShell(
    tabs: List<Tab>,
    drawerGroups: List<Pair<String?, List<DrawerEntry>>>,
    title: String,
    isDetail: Boolean,
    currentTab: String?,
    currentDrawerKey: String?,
    onTopNavigate: (String) -> Unit,
    onBack: () -> Unit,
    menuItems: List<Pair<String, () -> Unit>>,
    content: @Composable () -> Unit
) {
    val c = AppTheme.colors
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                modifier = Modifier.width(300.dp),
                // Square corners and the same color as the top bar, so the drawer reads as one piece with it.
                drawerShape = RectangleShape,
                drawerContainerColor = c.background,
                drawerContentColor = c.ink
            ) {
                AppDrawerContent(
                    drawerGroups, currentDrawerKey,
                    onNavigate = { route -> scope.launch { drawerState.close() }; onTopNavigate(route) }
                )
            }
        }
    ) {
        Scaffold(
            containerColor = c.background,
            topBar = {
                AppTopBar(title, isDetail, onNavIcon = {
                    if (isDetail) onBack() else scope.launch { drawerState.open() }
                }, menuItems)
            },
            bottomBar = { BottomBar(tabs, currentTab, onTopNavigate) }
        ) { pad ->
            Box(Modifier.fillMaxSize().padding(pad)) { content() }
        }
    }
}

@Composable
private fun AppShell(vm: AppViewModel) {
    val nav = rememberNavController()
    val entry by nav.currentBackStackEntryAsState()
    val pattern = entry?.destination?.route
    val surveyArg = entry?.arguments?.getLong("surveyId") ?: -1L

    var activeSurveyId by rememberSaveable { mutableStateOf(-1L) }
    androidx.compose.runtime.LaunchedEffect(surveyArg) {
        if (surveyArg > 0) activeSurveyId = surveyArg
    }

    val tabs = listOf(
        Tab("home", R.string.home, Icons.Filled.Home),
        Tab("measure", R.string.measure, Icons.Filled.Place),
        Tab("points", R.string.points, Icons.Filled.List),
        Tab("settings", R.string.settings, Icons.Filled.Settings)
    )

    fun goTo(route: String) {
        // Parameterized routes always get a fresh entry (same lesson as the
        // shared shell this is based on: singleTop compares the route pattern,
        // so measure/5 -> measure/7 would be swallowed and the old id kept).
        val parameterized = route.contains('/')
        nav.navigate(route) {
            popUpTo(nav.graph.startDestinationId)
            launchSingleTop = !parameterized
        }
    }

    fun newSurveyAndMeasure() {
        vm.createSurvey { id ->
            activeSurveyId = id
            goTo("measure/$id")
        }
    }

    fun onTopNavigate(key: String) {
        when (key) {
            "home" -> goTo("home")
            "settings" -> goTo("settings")
            "measure" -> if (activeSurveyId > 0) goTo("measure/$activeSurveyId") else newSurveyAndMeasure()
            "points" -> if (activeSurveyId > 0) goTo("points/$activeSurveyId") else goTo("home")
            "action/new" -> newSurveyAndMeasure()
            else -> goTo(key)
        }
    }

    val drawerGroups: List<Pair<String?, List<DrawerEntry>>> = listOf(
        null to listOf(
            DrawerEntry("home", stringResource(R.string.home), Icons.Filled.Home)
        ),
        "Survey" to listOf(
            DrawerEntry("action/new", stringResource(R.string.new_survey), Icons.Filled.Add),
            DrawerEntry("home", stringResource(R.string.saved_surveys), Icons.Filled.Folder)
        ),
        "App" to listOf(
            DrawerEntry("settings", stringResource(R.string.settings), Icons.Filled.Settings)
        )
    )

    val title = when (pattern) {
        "home" -> stringResource(R.string.home)
        "measure/{surveyId}" -> stringResource(R.string.measure)
        "points/{surveyId}" -> stringResource(R.string.points)
        "result/{surveyId}" -> stringResource(R.string.result)
        "settings" -> stringResource(R.string.settings)
        else -> stringResource(R.string.app_name)
    }

    val detailPatterns = setOf("measure/{surveyId}", "points/{surveyId}", "result/{surveyId}")
    val isDetail = pattern in detailPatterns

    val currentTab = when (pattern) {
        "home" -> "home"
        "measure/{surveyId}", "result/{surveyId}" -> "measure"
        "points/{surveyId}" -> "points"
        "settings" -> "settings"
        else -> "home"
    }

    val currentDrawerKey = when (pattern) {
        "settings" -> "settings"
        else -> "home"
    }

    val menuItems = listOf(
        stringResource(R.string.new_survey) to { newSurveyAndMeasure() },
        stringResource(R.string.settings) to { goTo("settings") },
        stringResource(R.string.home) to { goTo("home") }
    )

    AppShell(
        tabs = tabs,
        drawerGroups = drawerGroups,
        title = title,
        isDetail = isDetail,
        currentTab = currentTab,
        currentDrawerKey = currentDrawerKey,
        onTopNavigate = { onTopNavigate(it) },
        onBack = { nav.popBackStack() },
        menuItems = menuItems
    ) {
        NavHost(nav, startDestination = "home") {
            composable("home") {
                HomeScreen(
                    vm,
                    onNewSurvey = { id ->
                        activeSurveyId = id
                        goTo("measure/$id")
                    },
                    onOpenSurvey = { id, enough ->
                        activeSurveyId = id
                        goTo(if (enough) "result/$id" else "measure/$id")
                    }
                )
            }
            composable(
                "measure/{surveyId}",
                arguments = listOf(navArgument("surveyId") { type = NavType.LongType })
            ) { e ->
                val id = e.arguments!!.getLong("surveyId")
                MeasureScreen(
                    vm, id,
                    onOpenPoints = { goTo("points/$id") },
                    onFinish = { goTo("result/$id") }
                )
            }
            composable(
                "points/{surveyId}",
                arguments = listOf(navArgument("surveyId") { type = NavType.LongType })
            ) { e ->
                val id = e.arguments!!.getLong("surveyId")
                PointsScreen(vm, id, onReRecord = { goTo("measure/$id") })
            }
            composable(
                "result/{surveyId}",
                arguments = listOf(navArgument("surveyId") { type = NavType.LongType })
            ) { e ->
                val id = e.arguments!!.getLong("surveyId")
                ResultScreen(
                    vm, id,
                    onOpenMeasure = { goTo("measure/$id") },
                    onOpenPoints = { goTo("points/$id") }
                )
            }
            composable("settings") { SettingsScreen(vm) }
        }
    }
}
