package com.toecly.toecly

import android.Manifest
import android.animation.ValueAnimator
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.app.NotificationManagerCompat
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.core.view.WindowCompat
import com.toecly.ui.app.ToeclyApp
import com.toecly.ui.platform.Platform
import com.toecly.ui.platform.ReminderScheduler
import kotlinx.coroutines.CompletableDeferred

class MainActivity : ComponentActivity() {
    private var permissionAnswer: CompletableDeferred<Unit>? = null
    private val askPermission = registerForActivityResult(ActivityResultContracts.RequestPermission()) { permissionAnswer?.complete(Unit) }
    private lateinit var sounds: AnswerSounds

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        WindowCompat.enableEdgeToEdge(window)
        if (Build.VERSION.SDK_INT >= 29) window.isNavigationBarContrastEnforced = false
        sounds = AnswerSounds(assets)
        val core = (application as ToeclyApplication).core
        setContent {
            ToeclyApp(core, platform)
        }
    }

    override fun onDestroy() {
        sounds.release()
        super.onDestroy()
    }

    private val platform = object : Platform {
        override val versionName = BuildConfig.VERSION_NAME
        override val hasKeyboard = false
        override val hasAnimations get() = ValueAnimator.areAnimatorsEnabled()
        override val reminders = object : ReminderScheduler {
            override suspend fun requestPermission(): Boolean {
                if (Build.VERSION.SDK_INT >= 33) {
                    val answer = CompletableDeferred<Unit>().also { permissionAnswer = it }
                    askPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    answer.await()
                }
                return NotificationManagerCompat.from(this@MainActivity).areNotificationsEnabled()
            }

            override fun reschedule() = scheduleReminder(this@MainActivity)
        }

        override fun playAnswerSound(right: Boolean) = sounds.play(right)

        override fun setSystemBars(darkBehindStatusBar: Boolean, darkBehindNavigationBar: Boolean) {
            WindowCompat.getInsetsController(window, window.decorView).run {
                isAppearanceLightStatusBars = !darkBehindStatusBar
                isAppearanceLightNavigationBars = !darkBehindNavigationBar
            }
        }
    }
}
