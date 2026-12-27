package com.toecly.ui.app

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLocale
import androidx.compose.ui.unit.Density
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavEntry
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.toecly.core.ToeclyCore
import com.toecly.core.settings.Settings
import com.toecly.core.settings.ThemeChoice
import com.toecly.ui.achievements.AchievementsScreen
import com.toecly.ui.components.LocalDarkHeaders
import com.toecly.ui.components.rememberAnswerFeedback
import com.toecly.ui.components.skin
import com.toecly.ui.designsystem.Attention
import com.toecly.ui.designsystem.LocalAttention
import com.toecly.ui.designsystem.LocalIsLively
import com.toecly.ui.designsystem.ToeclyMotion
import com.toecly.ui.designsystem.ToeclyTheme
import com.toecly.ui.designsystem.rememberToeclyFonts
import com.toecly.ui.designsystem.watchedBy
import com.toecly.ui.exam.ExamScreen
import com.toecly.ui.platform.LocalPlatform
import com.toecly.ui.platform.Platform
import com.toecly.ui.quiz.QuizScreen
import com.toecly.ui.splash.OpeningAnimation
import com.toecly.ui.strings.LocalStrings
import com.toecly.ui.strings.stringsFor
import com.toecly.ui.words.WordsScreen

/**
 * The whole app, the same on Android and Windows.
 *
 * @param playOpening false to start on the first screen at once, for a test.
 */
@Composable
fun ToeclyApp(core: ToeclyCore, platform: Platform, playOpening: Boolean = true, navigator: Navigator = remember { Navigator() }) {
    val settings by core.settings.settings.collectAsState()
    val isDark = when (settings.theme) {
        ThemeChoice.System -> isSystemInDarkTheme()
        ThemeChoice.Light -> false
        ThemeChoice.Dark -> true
    }
    val darkHeaders = remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val isLively = settings.animations && platform.hasAnimations
    var isOpening by rememberSaveable { mutableStateOf(playOpening && isLively) }
    val attention = remember { Attention().apply { isCurtainUp = !isOpening } }

    // Read ahead, so the first session starts at once. An error shows up there.
    LaunchedEffect(Unit) { val _ = runCatching { core.bank.all() } }
    LaunchedEffect(isDark, darkHeaders.intValue > 0, isOpening) {
        platform.setSystemBars(darkBehindStatusBar = isDark || darkHeaders.intValue > 0, darkBehindNavigationBar = isDark || isOpening)
    }

    CompositionLocalProvider(
        LocalPlatform provides platform,
        LocalStrings provides stringsFor(settings.language, LocalLocale.current.language),
        LocalDarkHeaders provides darkHeaders,
        LocalIsLively provides isLively,
        LocalAttention provides attention,
        LocalDensity provides Density(density.density, density.fontScale * settings.textSize.factor),
    ) {
        ToeclyTheme(rememberToeclyFonts(), isDark) {
            CompositionLocalProvider(LocalContentColor provides ToeclyTheme.colors.ink, LocalTextStyle provides ToeclyTheme.typography.body) {
                Box(Modifier.fillMaxSize().background(ToeclyTheme.colors.page).watchedBy(attention)) {
                    Screens(core, settings, navigator)
                    if (isOpening) OpeningAnimation(settings.mascot.skin, onReveal = { attention.isCurtainUp = true }) { isOpening = false }
                }
            }
        }
    }
}

private const val FADE_MILLIS = 200

@Composable
private fun Screens(core: ToeclyCore, latestSettings: Settings, navigator: Navigator) {
    // The navigation keeps the first content given for a route: what changes has to be read inside it.
    val settings by rememberUpdatedState(latestSettings)
    val feedback by rememberUpdatedState(rememberAnswerFeedback(latestSettings))
    // A screen comes over the one before, which steps back.
    val enter = (slideInHorizontally(ToeclyMotion.enter()) { it / 3 } + scaleIn(ToeclyMotion.enter(), 0.94f) + fadeIn(tween(FADE_MILLIS))) togetherWith
        (scaleOut(ToeclyMotion.enter(), 0.92f) + fadeOut(tween(FADE_MILLIS)))
    val leave = (scaleIn(ToeclyMotion.enter(), 0.92f) + fadeIn(tween(FADE_MILLIS))) togetherWith
        (slideOutHorizontally(ToeclyMotion.enter()) { it / 3 } + scaleOut(ToeclyMotion.enter(), 0.94f) + fadeOut(tween(FADE_MILLIS)))
    NavDisplay(
        backStack = navigator.backStack,
        onBack = navigator::back,
        entryDecorators = listOf(rememberSaveableStateHolderNavEntryDecorator(), rememberViewModelStoreNavEntryDecorator()),
        transitionSpec = { enter },
        popTransitionSpec = { leave },
        predictivePopTransitionSpec = { leave },
        entryProvider = { route ->
            NavEntry(route) {
                when (route) {
                    Route.Main -> MainScreen(core, settings, navigator)
                    is Route.Quiz -> QuizScreen(core, settings, feedback, route.plan, route.resume, navigator::back)
                    is Route.Exam -> ExamScreen(core, settings, feedback, route.resume, navigator::back)
                    Route.Words -> WordsScreen(core, settings, feedback, navigator::back)
                    Route.Achievements -> AchievementsScreen(remember { core.progress.achievements() }, navigator::back)
                }
            }
        },
    )
}
