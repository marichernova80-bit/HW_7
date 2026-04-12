package com.example.hw_07

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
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
import java.io.File

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [testing documentation](http://d.android.com/tools/testing).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.hw_07", appContext.packageName)
    }

    @Test
    fun test() {
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.example.hw_07", appContext.packageName)

        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)

       // device.wakeUp()
        device.pressHome()

        val testContext = instrumentation.context
        val apk = testContext.resources.openRawResource(com.example.hw_07.test.R.raw.loop)

        val context = ApplicationProvider.getApplicationContext<Context>()
//        val temp = File(context.filesDir, "loop.apk")

     //   val tempApkPath = "/data/local/tmp/loop.apk"
     //   val tempFile = File(tempApkPath)
        val tempFileName = "loop.apk"

        //Установка
        val internalFile = File(instrumentation.targetContext.cacheDir, tempFileName)
        val finalApkPath = "/data/local/tmp/$tempFileName"

        try {
            testContext.resources.openRawResource(com.example.hw_07.test.R.raw.loop).use { input ->
                internalFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            device.executeShellCommand("cp ${internalFile.absolutePath} $finalApkPath")
            device.executeShellCommand("chmod 777 $finalApkPath")

            val installResult = device.executeShellCommand("pm install -t -r -g $finalApkPath")

        } catch (e: Exception) {
            e.printStackTrace()
            throw e
        } finally {
            if (internalFile.exists()) internalFile.delete()
            device.executeShellCommand("rm $finalApkPath")
        }


//     temp.writeBytes(apk.readBytes())
//
//     device.executeShellCommand("pm install -t -r " + temp.absolutePath)

        val packageName = "org.isoron.uhabits"
        val intent = context.packageManager.getLaunchIntentForPackage(packageName)

        ApplicationProvider.getApplicationContext<Context>().startActivity(intent)

        device.wait(Until.hasObject(By.pkg(packageName).depth(0)), 5000)


        var nextButton: UiObject2? = null
        val pkg = "org.isoron.uhabits"

        run findNextButton@{
            device.findObjects(By.clazz("android.widget.ImageButton")).forEach {

                if (it.resourceName == "$pkg:id/next") {
                    nextButton = it
                    return@findNextButton
                }

                if (it.contentDescription == "NEXT") {
                    nextButton = it
                    return@findNextButton
                }
            }
        }

        device.waitForIdle(3000)
        Thread.sleep(1000)
        //Сделать скриншот
        val tempPath = "/data/local/tmp/full_temp.png"
        device.executeShellCommand("screencap -p $tempPath")
        Thread.sleep(3000)

        val fullScreenshot: Bitmap = BitmapFactory.decodeFile(tempPath)

        val resourceId = appContext.resources.getIdentifier("status_bar_height", "dimen", "android")

        //Обрезать статус бар на скриншоте
        val statusBarHeight = appContext.resources.getDimensionPixelSize(resourceId)

        val croppedScreenshot = Bitmap.createBitmap(
            fullScreenshot,
            0,                                 // Слева (x)
            statusBarHeight,                   // Сверху (y) — отступаем высоту бара
            fullScreenshot.width,              // Ширина (оставляем полную)
            fullScreenshot.height - statusBarHeight // Новая высота (минус бар)
        )

        val testResource = testContext.resources.openRawResource(com.example.hw_07.test.R.raw.tutorial_1)
        val golden = BitmapFactory.decodeStream(testResource)

        //Сохранить новое эталанное изображение
//        val internalFile = File(instrumentation.targetContext.cacheDir, "new_golden_image.png")
//        FileOutputStream(internalFile).use { out ->
//            croppedScreenshot.compress(Bitmap.CompressFormat.PNG, 100, out)
//        }
//        device.executeShellCommand("cp ${internalFile.absolutePath} /data/local/tmp/golden_ready.png")
//        println("Файл готов для скачивания в /data/local/tmp/golden_ready.png")

        //Сравнить скриншот с эталаоно
     //  assertTrue("Скриншот не совпадает с эталоном!", croppedScreenshot.sameAs(golden))

        nextButton?.click()
        device.waitForIdle(3000)


        //сравнить скриншот
        nextButton?.click()
        device.waitForIdle(3000)




        //  device.executeShellCommand("screencap -p /data/local/tmp/tutorial_3.png")
        //сравнить скриншот

        var doneButton: UiObject2? = null

        run findDoneButton@{
            device.findObjects(By.clazz("android.widget.ImageButton")).forEach {

                if (it.resourceName == "$pkg:id/done") {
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

      //  device.dumpWindowHierarchy(System.out)

    }

    @Test
    fun test2() {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val context = ApplicationProvider.getApplicationContext<Context>()
        val packageName = "org.isoron.uhabits"

        device.executeShellCommand("pm clear $packageName")
        device.pressHome()

        val intent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        if (intent == null) throw AssertionError("Приложение $packageName не установлено")
        context.startActivity(intent)

        device.wait(Until.hasObject(By.pkg(packageName)), 10000)

        val skipButton = device.wait(Until.findObject(By.res("$packageName:id/skip")), 5000)
            ?: device.findObject(By.desc("SKIP"))



        assert(skipButton != null && skipButton.isClickable) { "Кнопка Skip не найдена или недоступна" }
        skipButton.click()
        device.wait(Until.hasObject(By.pkg(packageName)), 10000)
        device.dumpWindowHierarchy(System.out)

    }
}