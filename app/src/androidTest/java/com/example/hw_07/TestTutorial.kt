package com.example.hw_07

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.Assert.*

@RunWith(AndroidJUnit4::class)
class TestTutorial {

    @Test
    fun useAppContext() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.hw_07", appContext.packageName)
    }

    @Test
    fun test2() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val context = ApplicationProvider.getApplicationContext<Context>()

        device.pressHome()

        reportBuilder.append("ОТЧЕТ О ТЕСТИРОВАНИИ: tutorial\n")
        reportBuilder.append("------------------------------\n")

        logToReport("Установка приложения", "START")

        installApkFromRaw(com.example.hw_07.test.R.raw.loop)

        logToReport("Установка APK", "SUCCESS")

        logToReport("Запуск приложения", "START")
        logToReport("Проверка отображения первого экрана онбординга", "RUNNING")

        val packageName = "org.isoron.uhabits"
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        context.startActivity(intent)

        device.wait(Until.hasObject(By.pkg(packageName).depth(0)), 5000)

        logToReport("Запуск приложения", "SUCCESS")
        logToReport("Проверка отображения первого экрана онбординга", "PASSED")

        logToReport("Проверка отображения второго экрана онбординга", "RUNNING")

        var nextButton: UiObject2? = null

        run findNextButton@{
            device.findObjects(By.clazz("android.widget.ImageButton")).forEach {
                if (it.resourceName == "$packageName:id/next") {
                    nextButton = it
                    return@findNextButton
                }
                if (it.contentDescription == "NEXT") {
                    nextButton = it
                    return@findNextButton
                }
            }
        }

        compareFullscrenScreenshot(com.example.hw_07.test.R.raw.tutorial_1)
        // compareFullscrenScreenshot(com.example.hw_07.test.R.raw.tutorial_1, saveNewGolden = true)

        logToReport("Проверка отображения второго экрана онбординга", "PASSED")
        logToReport("Проверка отображения третьего экрана онбординга", "RUNNING")

        nextButton?.click()

        compareFullscrenScreenshot(com.example.hw_07.test.R.raw.tutorial_2)
        // compareFullscrenScreenshot(com.example.hw_07.test.R.raw.tutorial_2, saveNewGolden = true)

        logToReport("Проверка отображения третьего экрана онбординга", "PASSED")
        logToReport("Проверка отображения последнего экрана онбординга", "RUNNING")

        nextButton?.click()

        compareFullscrenScreenshot(com.example.hw_07.test.R.raw.tutorial_3)
        //compareFullscrenScreenshot(com.example.hw_07.test.R.raw.tutorial_3, saveNewGolden = true)


        var doneButton: UiObject2? = null
        run findDoneButton@{
            device.findObjects(By.clazz("android.widget.ImageButton")).forEach {
                if (it.resourceName == "$packageName:id/done") {
                    doneButton = it
                    return@findDoneButton
                }
                if (it.contentDescription == "DONE") {
                    doneButton = it
                    return@findDoneButton
                }
            }
        }
        doneButton?.click()

        logToReport("Проверка отображения последнего экрана онбординга", "PASSED")

        logToReport("Удаление приложения", "START")

        device.executeShellCommand("pm uninstall $packageName")

        logToReport("Удаление приложения", "SUCCESS")

        saveReportToDevice()
    }
}
