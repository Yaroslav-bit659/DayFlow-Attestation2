package ru.vsu.dayflow

import android.content.Intent
import android.content.pm.PackageManager
import android.os.Looper
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config

// Тесты экранов и передачи сообщений.
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [23, 33, 35, 37])
class DayFlowTest {
    @Test
    fun blankMessageShowsErrorAndDoesNotStartActivity() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val input = activity.findViewById<EditText>(R.id.messageInput)
        for (buttonId in listOf(R.id.explicitButton, R.id.implicitButton)) {
            input.setText("   ")
            activity.findViewById<Button>(buttonId).performClick()
            assertNotNull(input.error)
            assertNull(shadowOf(activity).nextStartedActivity)
        }
        controller.pause().stop().destroy()
    }

    @Test
    fun explicitButtonSetsComponentAndPreservesText() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val message = "  Привет, Android!\nВторая строка  "
        activity.findViewById<EditText>(R.id.messageInput).setText(message)
        activity.findViewById<Button>(R.id.explicitButton).performClick()
        val outgoing = shadowOf(activity).nextStartedActivity
        assertEquals(ResultActivity::class.java.name, outgoing.component?.className)
        assertEquals(message, outgoing.getStringExtra(ResultActivity.EXTRA_MESSAGE))
        controller.pause().stop().destroy()
    }

    @Test
    fun implicitButtonHasNoComponentAndResolvesThroughRealManifest() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val message = "Сообщение через неявный Intent"
        activity.findViewById<EditText>(R.id.messageInput).setText(message)
        activity.findViewById<Button>(R.id.implicitButton).performClick()
        val outgoing = shadowOf(activity).nextStartedActivity
        assertEquals(ResultActivity.ACTION_SHOW_MESSAGE, outgoing.action)
        assertNull(outgoing.component)
        assertNull(outgoing.`package`)
        assertEquals(message, outgoing.getStringExtra(ResultActivity.EXTRA_MESSAGE))
        @Suppress("DEPRECATION")
        val resolved = activity.packageManager.resolveActivity(outgoing, PackageManager.MATCH_DEFAULT_ONLY)
        assertEquals(ResultActivity::class.java.name, resolved?.activityInfo?.name)
        assertEquals(true, resolved?.activityInfo?.exported)
        controller.pause().stop().destroy()
    }

    @Test
    fun resultShowsBothTypesAndBackButtonFinishes() {
        for (action in listOf<String?>(null, ResultActivity.ACTION_SHOW_MESSAGE)) {
            val message = "Привет, Android!"
            val incoming = Intent().apply {
                this.action = action
                putExtra(ResultActivity.EXTRA_MESSAGE, message)
            }
            val controller = Robolectric.buildActivity(ResultActivity::class.java, incoming).setup()
            val activity = controller.get()
            assertEquals(message, activity.findViewById<TextView>(R.id.receivedMessage).text.toString())
            val expected = if (action == null) R.string.explicit_intent else R.string.implicit_intent
            assertEquals(activity.getString(expected), activity.findViewById<TextView>(R.id.intentType).text)
            assertNotNull(activity.findViewById<View>(R.id.resultScroll))
            activity.findViewById<Button>(R.id.backButton).performClick()
            assertTrue(activity.isFinishing)
            controller.pause().stop().destroy()
        }
    }

    @Test
    fun recycledHolderResetsCheckBoxWithoutChangingOtherTask() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        val activity = controller.get()
        val recycler = activity.findViewById<RecyclerView>(R.id.tasksRecyclerView)
        val tasks = listOf(Task("Первая", "Описание 1", "09:00", true), Task("Вторая", "Описание 2", "10:00"))
        var callbacks = 0
        val adapter = TaskAdapter(tasks) { callbacks++ }
        val holder = adapter.createViewHolder(recycler, 0)
        adapter.bindViewHolder(holder, 0)
        assertTrue(holder.checkBox.isChecked)
        adapter.bindViewHolder(holder, 1)
        assertFalse(holder.checkBox.isChecked)
        assertEquals("Вторая", holder.title.text.toString())
        assertTrue(tasks[0].isDone)
        assertFalse(tasks[1].isDone)
        assertEquals(0, callbacks)
        controller.pause().stop().destroy()
    }

    @Test
    fun checkBoxUpdatesProgressAndStateSurvivesRecreation() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup().visible()
        val activity = controller.get()
        layoutMain(activity, 360, 800)
        val recycler = activity.findViewById<RecyclerView>(R.id.tasksRecyclerView)
        val holder = recycler.findViewHolderForAdapterPosition(0) as TaskAdapter.TaskViewHolder
        assertTrue(holder.checkBox.isChecked)
        holder.checkBox.performClick()
        assertEquals(activity.getString(R.string.progress_count, 1, 8), activity.findViewById<TextView>(R.id.progressText).text)
        activity.findViewById<EditText>(R.id.messageInput).setText("Сохранить при повороте")
        controller.recreate()
        val restored = controller.get()
        assertEquals("Сохранить при повороте", restored.findViewById<EditText>(R.id.messageInput).text.toString())
        assertEquals(restored.getString(R.string.progress_count, 1, 8), restored.findViewById<TextView>(R.id.progressText).text)
        controller.pause().stop().destroy()
    }

    @Test
    fun narrowAndLandscapeLayoutsKeepScrollableContentAndRealRecycler() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup().visible()
        val activity = controller.get()
        for ((width, height) in listOf(320 to 568, 360 to 800, 800 to 360)) {
            layoutMain(activity, width, height)
            val recycler = activity.findViewById<RecyclerView>(R.id.tasksRecyclerView)
            assertEquals(8, recycler.adapter?.itemCount)
            assertTrue(recycler.canScrollVertically(1))
            assertTrue(recycler.width > 0)
            for (id in listOf(R.id.explicitButton, R.id.implicitButton)) {
                val button = activity.findViewById<Button>(id)
                assertTrue(button.width > 0)
                assertTrue(button.height >= 48 * activity.resources.displayMetrics.density)
            }
        }
        controller.pause().stop().destroy()
    }

    private fun layoutMain(activity: MainActivity, widthDp: Int, heightDp: Int) {
        val density = activity.resources.displayMetrics.density
        val width = (widthDp * density).toInt()
        val height = (heightDp * density).toInt()
        val root = activity.findViewById<View>(R.id.mainScroll)
        root.measure(View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY),
            View.MeasureSpec.makeMeasureSpec(height, View.MeasureSpec.EXACTLY))
        root.layout(0, 0, width, height)
        shadowOf(Looper.getMainLooper()).idle()
    }
}
