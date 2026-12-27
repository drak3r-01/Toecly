package com.toecly.toecly

import android.app.NotificationManager
import android.content.Intent
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.runner.RunWith
import java.io.ByteArrayOutputStream
import java.io.File
import kotlin.test.Test
import kotlin.test.assertTrue
import kotlin.test.fail

/** The app on a real Android, with the data from [FlutterDataRunner]. */
@RunWith(AndroidJUnit4::class)
class UpdateFromFlutterTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())

    private fun waitFor(selector: BySelector): UiObject2 =
        device.wait(Until.findObject(selector), 20_000) ?: run {
            screenshot("failure")
            fail("$selector is not on screen, which shows ${textsOnScreen()}")
        }

    private fun tap(selector: BySelector) {
        waitFor(selector)
        // A screen that is still sliding in is no longer where it was found.
        device.waitForIdle()
        waitFor(selector).click()
    }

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
        tap(By.text("Super"))
        waitFor(By.desc("420 sur 495"))
        screenshot("home")
        tap(By.text("S’entraîner"))
        tap(By.text("Commencer"))
        // Its choices are radio buttons too, like the answers of the question that replaces it.
        assertTrue(device.wait(Until.gone(By.text("Commencer")), 20_000), "the session does not start")
        tap(By.clazz("android.widget.RadioButton"))
        waitFor(By.text("Suivant"))
        screenshot("answer")
        device.pressBack()
        tap(By.text("Reprendre plus tard"))
        tap(By.text("Accueil"))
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
}
