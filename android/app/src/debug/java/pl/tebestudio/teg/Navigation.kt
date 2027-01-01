@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
package pl.tebestudio.teg

import android.content.Context
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.core.view.WindowCompat
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class Page(val label: Int) {
    HOME(R.string.nav_home), TASKS(R.string.tasks), BANK(R.string.nav_bank),
    FAMILY(R.string.nav_family), GROWTH(R.string.growth), MORE(R.string.nav_more),
    QUEUE(R.string.nav_queue), GOALS(R.string.goals), LOANS(R.string.loans),
    REPORT(R.string.reports), INBOX(R.string.inbox), REVIEW(R.string.nav_review)
}

internal class Appearance(context: Context) {
    private val pref = context.getSharedPreferences("appearance",Context.MODE_PRIVATE)
    var theme by mutableIntStateOf(pref.getInt("theme",0))
        private set
    var contrast by mutableStateOf(pref.getBoolean("contrast",false))
        private set
    var stats by mutableStateOf(pref.getBoolean("stats",true))
        private set
    fun choose(value: Int) { theme = value; pref.edit().putInt("theme",value).apply() }
    fun toggleContrast() { contrast = !contrast; pref.edit().putBoolean("contrast",contrast).apply() }
    fun toggleStats() { stats = !stats; pref.edit().putBoolean("stats",stats).apply() }
}

internal val LocalAppearance = staticCompositionLocalOf<Appearance> { error("appearance") }

@Composable
internal fun PracticeTheme(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val options = remember(context) { Appearance(context.applicationContext) }
    val dark = if (options.theme == 0) isSystemInDarkTheme() else options.theme == 2
    val bg = if (dark) Color(0xFF111B20) else Color(0xFFF3F6F4)
    val ink = if (dark) Color(0xFFE8F0EC) else Color(0xFF172822)
    val green = if (dark) Color(0xFF78D9B3) else Color(0xFF146B50)
    val tint = if (dark) Color(0xFF20523F) else Color(0xFFD1F3E4)
    val surface = if (dark) Color(0xFF1B282E) else Color.White
    val muted = if (dark) Color(0xFFB9C9C0) else Color(0xFF46574E)
    val palette = if (dark) darkColorScheme() else lightColorScheme()
    val scheme = palette.copy(primary = green, onPrimary = if (dark) Color(0xFF103B2C) else Color.White, primaryContainer = tint,
        onPrimaryContainer = ink, secondary = green,onSecondary = bg,
        secondaryContainer = tint,onSecondaryContainer = ink,
        surface = surface,background = bg,onBackground = ink,onSurface = ink,
        surfaceVariant = if (dark) Color(0xFF29373D) else Color(0xFFE4ECE8),
        onSurfaceVariant = muted,outline = if (dark) Color(0xFF93A69B) else Color(0xFF63756B),
        surfaceContainer = surface,surfaceContainerLow = surface,surfaceContainerHigh = surface,
        error = if (dark) Color(0xFFFFB4AB) else Color(0xFFA52A29),
        surfaceContainerHighest = surface)
    val flat = if (dark) Color.Black else Color.White
    val text = if (dark) Color.White else Color.Black
    val colors = if (!options.contrast) scheme else scheme.copy(surface = flat, background = flat,
        surfaceContainer = flat,surfaceContainerLow = flat,surfaceContainerHigh = flat,surfaceVariant = flat,
        primaryContainer = flat,onPrimaryContainer = text,surfaceContainerHighest = flat,
        primary = text,onPrimary = flat,onSurface = text,onSurfaceVariant = text,outline = text,
        onBackground = text,secondaryContainer = text,onSecondaryContainer = flat)
    // Android 15+ draws the status bar over the app background.
    val window = (context as? android.app.Activity)?.window
    if (window != null) LaunchedEffect(window, dark, colors.background) {
        if (android.os.Build.VERSION.SDK_INT < 35) {
            @Suppress("DEPRECATION")
            window.statusBarColor = colors.background.toArgb()
            @Suppress("DEPRECATION")
            window.navigationBarColor = colors.background.toArgb()
        }
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
    CompositionLocalProvider(LocalAppearance provides options) {
        val type = Typography()
        MaterialTheme(colorScheme = colors,typography = Typography(
            headlineSmall = type.headlineSmall.copy(fontFeatureSettings = "tnum"),
            titleLarge = type.titleLarge.copy(fontSize = 20.sp,lineHeight = 28.sp,
                fontWeight = androidx.compose.ui.text.font.FontWeight.SemiBold,fontFeatureSettings = "tnum"),
            titleMedium = type.titleMedium.copy(fontFeatureSettings = "tnum"))) { Surface(color = colors.background, content = content) }
    }
}

@Composable
internal fun Heading(title: String) {
    Text(title,Modifier.semantics { heading() },style = MaterialTheme.typography.titleLarge)
}

@Composable
internal fun PracticeHeader(actor: DemoProfile, unread: Int, back: (() -> Unit)?, inbox: () -> Unit, exit: () -> Unit) {
    Surface {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp),verticalAlignment = Alignment.CenterVertically) {
            if (back != null) IconButton(onClick = back) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack,stringResource(R.string.nav_back))
            } else Image(painterResource(R.drawable.brand),null,Modifier.size(48.dp))
            val compact = LocalConfiguration.current.screenWidthDp < 350 * LocalDensity.current.fontScale
            Text(stringResource(if (compact) R.string.nav_offline else R.string.nav_local), Modifier.weight(1f).padding(6.dp),
                style = MaterialTheme.typography.labelMedium)
            if (actor != DemoProfile.SECOND) {
                val count = stringResource(R.string.nav_inbox, unread)
                Row(Modifier.sizeIn(minWidth = 48.dp,minHeight = 48.dp)
                    .semantics { stateDescription = count }
                    .clickable(role = Role.Button,onClick = inbox).padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.Center,verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Notifications,stringResource(R.string.inbox))
                    if (unread > 0) Text(
                        if (unread > 99) stringResource(R.string.nav_many) else stringResource(R.string.nav_count,unread),
                        Modifier.clearAndSetSemantics {}.background(MaterialTheme.colorScheme.error,CircleShape)
                            .padding(horizontal = 6.dp,vertical = 2.dp),
                        style = MaterialTheme.typography.labelSmall,color = MaterialTheme.colorScheme.onError)
                }
            }
            IconButton(onClick = exit) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp,stringResource(R.string.switch_profile))
            }
        }
    }
}

@Composable
internal fun PracticeTabs(parent: Boolean, current: Page, open: (Page) -> Unit) {
    val tabs = listOf(Page.HOME,Page.TASKS,Page.BANK,if (parent) Page.FAMILY else Page.GROWTH,Page.MORE)
    val active = when (current) {
        Page.QUEUE,Page.REVIEW -> Page.HOME
        Page.GOALS,Page.LOANS -> Page.BANK
        Page.REPORT,Page.INBOX -> Page.MORE
        Page.GROWTH -> if (parent) Page.FAMILY else Page.GROWTH
        else -> current
    }
    Surface(shadowElevation = 4.dp) {
        val largeText = LocalConfiguration.current.screenWidthDp < 285 * LocalDensity.current.fontScale
        FlowRow(Modifier.fillMaxWidth().selectableGroup().padding(vertical = 5.dp),
            maxItemsInEachRow = if (largeText) 3 else 5) {
            for (tab in tabs) {
                val selected = tab == active
                val colors = MaterialTheme.colorScheme
                val tint = if (selected) colors.onSecondaryContainer else colors.onSurfaceVariant
                Column(Modifier.weight(1f).heightIn(min = 60.dp)
                    .selectable(tab == current, role = Role.Tab, onClick = { open(tab) }).padding(vertical = 3.dp),
                    horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(Modifier.size(48.dp,30.dp).background(
                        if (selected) colors.secondaryContainer else Color.Transparent,CircleShape),
                        contentAlignment = Alignment.Center) {
                        if (tab == Page.BANK) Icon(painterResource(R.drawable.nav_wallet),null,tint = tint)
                        else Icon(when(tab) {
                            Page.HOME -> Icons.Filled.Home
                            Page.TASKS -> Icons.AutoMirrored.Filled.List
                            Page.FAMILY -> Icons.Filled.Person
                            Page.GROWTH -> Icons.Filled.Star
                            else -> Icons.Filled.MoreVert
                        },null,tint = tint)
                    }
                    Text(stringResource(tab.label),style = MaterialTheme.typography.labelMedium,
                        textAlign = TextAlign.Center,color = if (selected) colors.primary else colors.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
internal fun PracticeOptions(parent: Boolean) {
    val options = LocalAppearance.current
    Heading(stringResource(R.string.nav_appearance))
    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        listOf(R.string.nav_system,R.string.nav_light,R.string.nav_dark).forEachIndexed { index, label ->
            FilterChip(options.theme == index, { options.choose(index) },label = { Text(stringResource(label)) })
        }
    }
    FilterChip(options.contrast,options::toggleContrast,label = { Text(stringResource(R.string.nav_contrast)) })
    FilterChip(options.stats,options::toggleStats,label = { Text(stringResource(R.string.nav_show_stats)) })
    Heading(stringResource(R.string.nav_help))
    var tour by rememberSaveable { mutableIntStateOf(-1) }
    OutlinedButton(onClick = { tour = 0 }) { Text(stringResource(R.string.nav_onboarding)) }
    val steps = listOf(if (parent) R.string.nav_help_owner else R.string.nav_help_child,
        R.string.nav_help_hold,R.string.nav_help_device)
    if (tour in steps.indices) AlertDialog(
        onDismissRequest = { tour = -1 },
        title = { Text(stringResource(R.string.nav_help)) },
        text = { Text(stringResource(steps[tour])) },
        dismissButton = { TextButton(onClick = { tour = -1 }) { Text(stringResource(R.string.nav_skip)) } },
        confirmButton = { TextButton(onClick = { tour++ }) {
            Text(stringResource(if (tour == steps.lastIndex) R.string.nav_finish else R.string.nav_next))
        } })
    for ((question,answer) in listOf(R.string.nav_help_bank to R.string.nav_help_hold,
        R.string.nav_help_sync to R.string.nav_help_device)) {
        Text(stringResource(question),Modifier.semantics { heading() },style = MaterialTheme.typography.titleMedium)
        Text(stringResource(answer))
    }
}
