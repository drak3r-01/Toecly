package com.toecly.toecly

import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.content.edit
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.BeforeClass
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/** The app on a real Android, with the data that the Flutter version (1.x) left on the phone. */
@RunWith(AndroidJUnit4::class)
class UpdateFromFlutterTest {
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun waitFor(selector: BySelector): UiObject2 =
        device.wait(Until.findObject(selector), 20_000) ?: fail("$selector is not on screen, which shows ${textsOnScreen()}")

    private fun textsOnScreen(): List<String> {
        val hierarchy = ByteArrayOutputStream().also(device::dumpWindowHierarchy).toString()
        return Regex("(?:text|content-desc)=\"([^\"]+)\"").findAll(hierarchy).map { it.groupValues[1] }.toList()
    }

    private fun screenshot(name: String) {
        val folder = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir") ?: return
        device.waitForIdle()
        device.takeScreenshot(File(folder, "api${Build.VERSION.SDK_INT}-$name.png"))
    }

    @Test
    fun keepsTheProgressAndRunsASession() {
        context.startActivity(Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
        // The old answers already deserve an achievement, which the app announces first.
        waitFor(By.text("Super")).click()
        waitFor(By.desc("420 sur 495"))
        screenshot("home")
        waitFor(By.text("S’entraîner")).click()
        waitFor(By.text("Commencer")).click()
        waitFor(By.clazz("android.widget.RadioButton")).click()
        waitFor(By.text("Suivant"))
        screenshot("answer")
        device.pressBack()
        waitFor(By.text("Reprendre plus tard")).click()
        waitFor(By.text("Accueil")).click()
        waitFor(By.textStartsWith("Reprendre, 1 sur"))
    }

    @Test
    fun remindsOnlyWhileTheDailyGoalIsNotReached() {
        if (Build.VERSION.SDK_INT >= 33) device.executeShellCommand("pm grant ${context.packageName} android.permission.POST_NOTIFICATIONS")
        ReminderReceiver().onReceive(context, Intent())
        val notifications = context.getSystemService(NotificationManager::class.java)
        repeat(50) { if (notifications.activeNotifications.isEmpty()) Thread.sleep(100) }
        assertTrue(notifications.activeNotifications.single().notification.extras.getCharSequence("android.text")!!.contains("TOEIC"))
        val alarms = device.executeShellCommand("dumpsys alarm")
        assertTrue(alarms.contains("com.toecly.toecly/.ReminderReceiver"), "the next reminder is not set")
    }

    companion object {
        private val context: Context get() = InstrumentationRegistry.getInstrumentation().targetContext

        @BeforeClass
        @JvmStatic
        fun saveLikeTheFlutterApp() = context.getSharedPreferences("FlutterSharedPreferences", Context.MODE_PRIVATE).edit(commit = true) {
            clear()
            putString("flutter.language", "fr")
            putString("flutter.reminder", """{"version":1,"data":{"enabled":true,"minutes":1140}}""")
            putString("flutter.answer_stats", """{"version":1,"data":{"part5":[180,148],"part6":[90,64],"part7":[140,90]}}""")
        }
    }
}
