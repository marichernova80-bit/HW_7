package com.example.hw_07

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import org.junit.Assert
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class TestMenu {

    @Test
    fun test3() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val testContext = instrumentation.context

        device.pressHome()
        reportBuilder.append("ОТЧЕТ О ТЕСТИРОВАНИИ: TestMenu\n")
        reportBuilder.append("------------------------------\n")

        logToReport("Установка приложения", "START")

        installApkFromRaw(com.example.hw_07.test.R.raw.loop)

        logToReport("Установка APK", "SUCCESS")

        logToReport("Запуск приложения", "START")

        val packageName = "org.isoron.uhabits"
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)
        context.startActivity(intent)

        device.wait(Until.hasObject(By.pkg(packageName).depth(0)), 5000)

        logToReport("Запуск приложения", "SUCCESS")

        logToReport("Проверка кнопки Skip", "RUNNING")
        var skipButton: UiObject2? = null

        run findSkipButton@{
            device.findObjects(By.clazz("android.widget.ImageButton")).forEach {
                if (it.resourceName == "$packageName:id/skip") {
                    skipButton = it
                    return@findSkipButton
                }
                if (it.contentDescription == "SKIP") {
                    skipButton = it
                    return@findSkipButton
                }
            }
        }

        skipButton?.click()

        Thread.sleep(3000)

        val tempPath = "/data/local/tmp/full_frame.png"
        device.executeShellCommand("screencap -p $tempPath")

        val fullScreenshot1 = BitmapFactory.decodeFile(tempPath)
        val container = device.findObject(By.hasChild(By.res("org.isoron.uhabits:id/actionCreateHabit")))
        val bounds = container?.visibleBounds ?: throw Exception("Область кнопок не найдена")

        val buttonsScreenshot = Bitmap.createBitmap(
            fullScreenshot1,
            bounds.left,
            bounds.top,
            bounds.width(),
            bounds.height()
        )

        assertScreenshotsAreEqual(buttonsScreenshot, com.example.hw_07.test.R.raw.buttons, "Скринщот кнопок меню не совпадает с эталоном")

        logToReport("Проверка кнопки Skip", "PASSED")

//----------Клин по кнопке добавить привычку

        logToReport("Проверка кнопки Add habit", "RUNNING")

        val createHabitButton: UiObject2? = device.findObject(By.res("$packageName:id/actionCreateHabit"))
            ?: device.findObject(By.desc("Add habit"))

        createHabitButton?.click()
        device.wait(Until.hasObject(By.text("Yes or No")), 3000)

        val fullScreenshot2: Bitmap = instrumentation.uiAutomation.takeScreenshot()

        val yesNoBtn = device.findObject(By.res("org.isoron.uhabits:id/buttonYesNo"))
        val measurableBtn = device.findObject(By.res("org.isoron.uhabits:id/buttonMeasurable"))

           val b1 = yesNoBtn.visibleBounds
            val b2 = measurableBtn.visibleBounds

            val left = Math.min(b1.left, b2.left)
            val top = Math.min(b1.top, b2.top)
            val width = Math.max(b1.right, b2.right) - left
            val height = Math.max(b1.bottom, b2.bottom) - top

            val buttons2 = Bitmap.createBitmap(
                fullScreenshot2,
                left,
                top,
                width,
                height
            )

        assertScreenshotsAreEqual(buttons2, com.example.hw_07.test.R.raw.buttons2, "Скринщот всплывающих кнопок не совпадает с эталоном")

        logToReport("Проверка кнопки Add habit", "PASSED")

//------------- Клик по кнопке фильтр

        logToReport("Проверка кнопки Filter", "RUNNING")

        device.click(100, 200)

        val createFilterButton: UiObject2? = device.findObject(By.res("$packageName:id/action_filter"))
            ?: device.findObject(By.desc("Filter"))

        createFilterButton?.click()
        device.wait(Until.hasObject(By.clazz("android.widget.ListView")), 3000)

        val fullScreenshot3: Bitmap = instrumentation.uiAutomation.takeScreenshot()

        val filterMenu = device.findObject(By.clazz("android.widget.ListView"))

        val boundsFilter = filterMenu.visibleBounds

        val FilterScreenshot = Bitmap.createBitmap(
            fullScreenshot3,
            boundsFilter.left,
            boundsFilter.top,
            boundsFilter.width(),
            boundsFilter.height()
        )

        assertScreenshotsAreEqual(FilterScreenshot, com.example.hw_07.test.R.raw.filter_menu, "Скринщот меню фильтра не совпадает с эталоном")

        logToReport("Проверка кнопки Filter", "PASSED")

//------------- Клик по кнопке дополнительные опции

        logToReport("Проверка кнопки More options", "RUNNING")

        device.click(100, 200)

        val createMoreOptionsButton: UiObject2? = device.findObject(By.desc("More options"))

        createMoreOptionsButton?.click()
        device.wait(Until.hasObject(By.clazz("android.widget.ListView")), 3000)

        val fullScreenshot4: Bitmap = instrumentation.uiAutomation.takeScreenshot()

        val MoreOptions = device.findObject(By.clazz("android.widget.ListView"))

        val boundsMoreOptions = MoreOptions.visibleBounds

        val MoreOptionsScreenshot = Bitmap.createBitmap(
            fullScreenshot4,
            boundsMoreOptions.left,
            boundsMoreOptions.top,
            boundsMoreOptions.width(),
            boundsMoreOptions.height()
        )

        assertScreenshotsAreEqual(MoreOptionsScreenshot, com.example.hw_07.test.R.raw.more_options, "Скринщот дополнительных опций не совпадает с эталоном")

        logToReport("Проверка кнопки More options", "PASSED")

//        // Сохраняем новый эталон
//        val goldenPath = "/data/local/tmp/golden.png"
//        val internalFile = File(instrumentation.targetContext.cacheDir, "temp_golden.png")
//
//        try {
//            internalFile.outputStream().use { out ->
//                MoreOptionsScreenshot.compress(Bitmap.CompressFormat.PNG, 100, out)
//            }
//            device.executeShellCommand("cp ${internalFile.absolutePath} $goldenPath")
//            device.executeShellCommand("chmod 666 $goldenPath")
//
//        } finally {
//            if (internalFile.exists()) internalFile.delete()
//            // Удаляем временный полный скриншот
//            device.executeShellCommand("rm $tempPath")
//        }


//        Thread.sleep(3000)
//        device.dumpWindowHierarchy(System.out)

        logToReport("Удаление приложения", "START")

        device.executeShellCommand("pm uninstall $packageName")

        logToReport("Удаление приложения", "SUCCESS")

        saveReportToDevice()
    }

}