package com.example.hw_07

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.*
import org.junit.After
import org.junit.Before
import org.junit.Test

class MainPage {

    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val device = UiDevice.getInstance(instrumentation)
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val packageName = "org.isoron.uhabits"

    @Before
    fun setUp() {
        device.executeShellCommand("pm clear $packageName")
        device.pressHome()

        val intent = context.packageManager.getLaunchIntentForPackage(packageName)?.apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        }
        if (intent == null) throw AssertionError("Приложение $packageName не установлено")
        context.startActivity(intent)

        device.wait(Until.hasObject(By.pkg(packageName)), 10000)
    }

    @Test
    fun testMainPage() {
        reportBuilder.append("ОТЧЕТ О ТЕСТИРОВАНИИ: TestMenu\n")


        val skipButton = device.wait(Until.findObject(By.res("$packageName:id/skip")), 5000)
            ?: device.findObject(By.desc("SKIP"))
        assert(skipButton != null) { "Кнопка Skip не найдена" }
        assert(skipButton.isClickable) { "Кнопка Skip должна быть кликабельной" }
        skipButton.click()

        logToReport("Валидация элементов верхнего нав. бара", "RUNNING")

        val screenTitle = device.wait(Until.findObject(By.text("Habits")), 5000)
        assert(screenTitle != null) { "Заголовок 'Habits' не найден" }

        val createBtn = device.findObject(By.res("$packageName:id/actionCreateHabit"))
        assert(createBtn != null) { "Кнопка Add habit не найдена" }
        assert(createBtn.isClickable) { "Кнопка Add habit должна быть кликабельной" }

        val filterBtn = device.findObject(By.res("$packageName:id/action_filter"))
        assert(filterBtn != null) { "Кнопка Filter не найдена" }
        assert(filterBtn != null && filterBtn!!.isClickable) { "Кнопка Filter должна быть кликабельной" }

        val moreOptionsBtn = device.findObject(By.desc("More options"))
        assert(moreOptionsBtn != null) { "Кнопка More options не найдена" }
        assert(moreOptionsBtn!!.isClickable) { "Кнопка More options должна быть кликабельной" }

        logToReport("Валидация элементов верхнего нав. бара", "PASSED")

        logToReport("Валидация контента", "RUNNING")

        assert(device.hasObject(By.clazz("android.view.View").pkg(packageName))) { "View не не найден" }
        val recyclerView = device.findObject(By.clazz("androidx.recyclerview.widget.RecyclerView"))
            assert(recyclerView != null) { "RecyclerView не найден" }

        logToReport("Валидация контента экрана", "PASSED")

        logToReport("Валидация Navigation Bar", "RUNNING")

        val navBar = device.findObject(By.res("android:id/navigationBarBackground"))
        assert(navBar != null) { "Navigation Bar не найден" }

        logToReport("Валидация Navigation Bar", "PASSED")

        logToReport("Проверка переходов в меню", "RUNNING")

        createBtn.click()
        val yesNoOption = device.wait(Until.findObject(By.res("$packageName:id/buttonYesNo")), 3000)
        assert(yesNoOption != null) { "Меню создания привычки не появилось" }
        device.pressBack()

        val filterButton = device.findObject(By.res("$packageName:id/action_filter"))
        filterButton.click()

        val filterMenu = device.wait(Until.findObject(By.clazz("android.widget.ListView")), 3000)
            ?: device.wait(Until.findObject(By.clazz("androidx.recyclerview.widget.RecyclerView")), 3000)

        assert(filterMenu != null) { "Список фильтров не открылся" }
        device.pressBack()

        val moreButton = device.findObject(By.desc("More options"))
        moreButton.click()

        val settingsVisible = device.wait(Until.hasObject(By.text("Settings")), 3000)
        assert(settingsVisible) { "Меню дополнительных опций не появилось" }

        device.pressBack()

        logToReport("Проверка переходов в меню", "PASSED")


    }

    @Test
    fun testScreenTransition() {
        reportBuilder.append("ОТЧЕТ: Проверка перехода на следующий экран по кнопке NEXT\n")

        val nextBtn = device.wait(Until.findObject(By.res("$packageName:id/next")), 3000)
        assert(nextBtn != null) { "Кнопка NEXT не найдена" }

        logToReport("Проверка логики перехода", "RUNNING")

        val firstTitle = device.findObject(By.res("$packageName:id/title")).text
        assert(firstTitle == "Welcome") { "Тест начат не с первого экрана" }

        nextBtn.click()

        val isOldTitleGone = device.wait(Until.gone(By.text("Welcome")), 3000)
        assert(isOldTitleGone) { "Старый заголовок 'Welcome' не исчез" }

        val secondTitle = device.wait(Until.findObject(By.res("$packageName:id/title")), 3000)
        assert(secondTitle != null) { "Новый заголовок не появился после клика NEXT" }

        val secondTitleText = secondTitle.text
        assert(secondTitleText != firstTitle) { "Текст заголовка не изменился после перехода" }

        val secondDesc = device.findObject(By.res("$packageName:id/description"))
        val firstDescText = "Loop Habit Tracker helps you create and maintain good habits."

        assert(secondDesc.text.isNotEmpty() && secondDesc.text != firstDescText) {
            "Описание не обновилось на второй странице"
        }

        logToReport("Проверка логики перехода", "PASSED")
    }


    @Test
    fun testFirstScreen() {

        reportBuilder.append("ОТЧЕТ: Проверка всех элементов первого экрана\n")

        logToReport("Проверка содержимого первого экрана", "RUNNING")
        val actionBarRoot = device.findObject(By.res("$packageName:id/action_bar_root"))
        val contentFrame = device.findObject(By.res("android:id/content"))
        val background = device.findObject(By.res("$packageName:id/background"))

        assert(actionBarRoot != null) { "actionBarRoot не найдены" }
        assert(contentFrame != null) { "contentFrame не найдены" }
        assert(background != null) { "background не найден" }

        val viewPager = device.findObject(By.res("$packageName:id/view_pager"))
        assert(viewPager != null && viewPager.isScrollable) { "ViewPager не найден или не прокручивается" }

        val title = device.findObject(By.res("$packageName:id/title"))
        assert(title != null && title.text == "Welcome") { "Заголовок 'Welcome' не найден" }

        val image = device.findObject(By.res("$packageName:id/image"))
        assert(image != null) { "Изображение не найдено" }

        val description = device.findObject(By.res("$packageName:id/description"))
        val expectedDesc = "Loop Habit Tracker helps you create and maintain good habits."
        assert(description != null) { "Описание не найдено" }
        assert(description.text == expectedDesc) { "Описание некорректно" }
        logToReport("Проверка  содержимого первого экрана", "PASSED")

        logToReport("Проверка элементов навигации", "RUNNING")
        val bottomView = device.findObject(By.res("$packageName:id/bottom"))
        assert(bottomView != null) { "Нижняя панель не найдена" }

        val skipBtn = device.findObject(By.res("$packageName:id/skip"))
        assert(skipBtn != null && skipBtn.contentDescription == "SKIP") { "Кнопка SKIP не найдена" }

        val nextBtn = device.findObject(By.res("$packageName:id/next"))
        assert(nextBtn != null && nextBtn.contentDescription == "NEXT") { "Кнопка NEXT не найдена" }

        val indicatorContainer = device.findObject(By.res("$packageName:id/indicator_container"))
        val dots = indicatorContainer.findObjects(By.clazz("android.widget.ImageView"))
        assert(dots.size == 3) { "Должно быть 3 индикатора страниц, найдено: ${dots.size}" }
        logToReport("Проверка элементов навигации", "PASSED")

        logToReport("Расположение элементов", "RUNNING")
        val tBounds = title.visibleBounds
        val iBounds = image.visibleBounds
        val dBounds = description.visibleBounds
        val bBounds = bottomView.visibleBounds

        assert(tBounds.bottom <= iBounds.top) { "Заголовок должен быть выше картинки" }
        assert(iBounds.bottom <= dBounds.top) { "Картинка должна быть выше описания" }
        assert(dBounds.bottom <= bBounds.top) { "Описание должно быть выше нижней панели" }

        val skipBounds = skipBtn.visibleBounds
        val dotsBounds = indicatorContainer.visibleBounds
        val nextBounds = nextBtn.visibleBounds

        assert(skipBounds.right < dotsBounds.left) { "SKIP должен быть левее точек" }
        assert(dotsBounds.right < nextBounds.left) { "Точки должны быть левее NEXT" }
        logToReport("Расположение элементов", "PASSED")
    }

    @After
    fun tearDown() {
        saveReportToDevice()
    }
}
