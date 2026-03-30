package com.example.hw_07

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import org.junit.Assert
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun installApkFromRaw(rawResourceId: Int) {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val device = UiDevice.getInstance(instrumentation)
    val testContext = instrumentation.context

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

        device.executeShellCommand("pm install -t -r -g $finalApkPath")

    } catch (e: Exception) {
        e.printStackTrace()
        throw e
    } finally {
        if (internalFile.exists()) internalFile.delete()
        device.executeShellCommand("rm $finalApkPath")
    }
}

 fun compareFullscrenScreenshot(goldenResourceId: Int, saveNewGolden: Boolean = false) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        val device = UiDevice.getInstance(instrumentation)
        val appContext = instrumentation.targetContext
        val testContext = instrumentation.context

        //Задержка чтобы пропали лишние элементы
        device.waitForIdle(3000)
        Thread.sleep(1000)

        // Сделать скриншот
        val tempPath = "/data/local/tmp/full_temp.png"
        device.executeShellCommand("screencap -p $tempPath")
        Thread.sleep(1500)

        val fullScreenshot: Bitmap = BitmapFactory.decodeFile(tempPath)
            ?: throw AssertionError("Не удалось прочитать временный скриншот")

        // Обрезать статус бар
        val resourceId = appContext.resources.getIdentifier("status_bar_height", "dimen", "android")
        val statusBarHeight = appContext.resources.getDimensionPixelSize(resourceId)

        val croppedScreenshot = Bitmap.createBitmap(
            fullScreenshot,
            0,
            statusBarHeight,
            fullScreenshot.width,
            fullScreenshot.height - statusBarHeight
        )

        // Обновить эталон
        if (saveNewGolden) {
            val internalFile = File(appContext.cacheDir, "new_golden_image.png")
            FileOutputStream(internalFile).use { out ->
                croppedScreenshot.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            device.executeShellCommand("cp ${internalFile.absolutePath} /data/local/tmp/golden_ready.png")
        }

        // Сравнение с эталоном
        val testResource = testContext.resources.openRawResource(goldenResourceId)
        val golden = BitmapFactory.decodeStream(testResource)

        Assert.assertTrue("Скриншот не совпадает с эталоном!", croppedScreenshot.sameAs(golden))
    }

fun assertScreenshotsAreEqual(actual: Bitmap, expectedResId: Int, message: String) {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val expected = BitmapFactory.decodeStream(instrumentation.context.resources.openRawResource(expectedResId))

    val isSame = actual.sameAs(expected)

    if (!isSame) {
        saveToDeviceForDebug(actual, "failed_actual_${System.currentTimeMillis()}.png")
    }

    Assert.assertTrue(message, isSame)
}

fun saveToDeviceForDebug(bitmap: Bitmap, fileName: String) {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val device = UiDevice.getInstance(instrumentation)
    val cacheFile = File(instrumentation.targetContext.cacheDir, fileName)

    cacheFile.outputStream().use { out ->
        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
    }
    device.executeShellCommand("cp ${cacheFile.absolutePath} /data/local/tmp/$fileName")
    device.executeShellCommand("chmod 666 /data/local/tmp/$fileName")
}

val reportBuilder = StringBuilder()

fun logToReport(step: String, status: String) {
    val timestamp = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date())
    reportBuilder.append("[$timestamp] $step: $status\n")
}

fun saveReportToDevice() {
    val instrumentation = InstrumentationRegistry.getInstrumentation()
    val device = UiDevice.getInstance(instrumentation)
    val reportName = "test_report.txt"
    val cacheFile = File(instrumentation.targetContext.cacheDir, reportName)

    try {
        cacheFile.writeText(reportBuilder.toString())
        device.executeShellCommand("cp ${cacheFile.absolutePath} /data/local/tmp/$reportName")
        device.executeShellCommand("chmod 666 /data/local/tmp/$reportName")
        println("Отчет сформирован: /data/local/tmp/$reportName")
    } catch (e: Exception) {
        e.printStackTrace()
    }
}
