package ru.vsu.dayflow.planner

import android.content.Context
import android.content.Intent
import android.database.sqlite.SQLiteException
import android.graphics.Typeface
import android.text.InputFilter
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatButton
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.vsu.dayflow.R
import ru.vsu.dayflow.applyWindowInsets
import ru.vsu.dayflow.data.PlannerStore
import kotlin.math.roundToInt

abstract class PlannerScreen : AppCompatActivity() {
    protected lateinit var body: LinearLayout
    protected val dao by lazy { PlannerStore.database(this).planner() }
    protected val taskId get() = intent.getLongExtra(EXTRA_TASK, 0L)

    protected fun dp(value: Int) = (value * resources.displayMetrics.density).roundToInt()

    protected fun screen(title: String) {
        val scroll = ScrollView(this)
        body = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            isFocusableInTouchMode = true
            setPadding(dp(20), dp(12), dp(20), dp(24))
        }
        scroll.addView(body)
        setContentView(scroll)
        applyWindowInsets(scroll)
        button("‹  Назад") { finish() }
        label(title, 28).setTypeface(null, Typeface.BOLD)
    }

    protected fun label(value: String, size: Int = 16, parent: LinearLayout = body) =
        TextView(this).apply {
            text = value
            textSize = size.toFloat()
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setPadding(0, dp(8), 0, dp(6))
            parent.addView(this)
        }

    protected fun section(title: String): LinearLayout {
        val group = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundResource(R.drawable.bg_card)
            setPadding(dp(14), dp(8), dp(14), dp(14))
        }
        body.addView(group, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(12) })
        label(title, 20, group).setTypeface(null, Typeface.BOLD)
        return group
    }

    protected fun button(value: String, parent: LinearLayout = body,
                         primary: Boolean = false, action: () -> Unit) = AppCompatButton(this).apply {
        text = value
        isAllCaps = false
        supportBackgroundTintList = null
        setBackgroundResource(if (primary) R.drawable.bg_button_primary else R.drawable.bg_button_secondary)
        setTextColor(ContextCompat.getColor(context, if (primary) R.color.surface else R.color.primary))
        minHeight = dp(48)
        parent.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
        setOnClickListener { action() }
    }

    protected fun field(parent: LinearLayout, hintText: String, viewId: Int, multiline: Boolean = false) =
        EditText(this).apply {
            id = viewId
            hint = hintText
            setSingleLine(!multiline)
            if (multiline) {
                minLines = 4
                gravity = Gravity.TOP or Gravity.START
            }
            filters = arrayOf(InputFilter.LengthFilter(if (multiline) 20000 else 100))
            setPadding(dp(12), dp(12), dp(12), dp(12))
            setBackgroundResource(R.drawable.bg_input)
            parent.addView(this, LinearLayout.LayoutParams(-1, -2).apply { topMargin = dp(6) })
        }

    protected fun entry(parent: LinearLayout, hint: String, viewId: Int, action: String,
                        write: (String) -> Long, saved: (Long) -> Unit = {}) {
        val input = field(parent, hint, viewId)
        lateinit var submit: Button
        submit = button(action, parent, primary = true) {
            val name = input.text.toString().trim()
            if (name.isEmpty()) {
                input.error = hint
                return@button
            }
            submit.isEnabled = false
            input.isEnabled = false
            lifecycleScope.launch {
                try {
                    val result = withContext(Dispatchers.IO) { write(name) }
                    input.text.clear()
                    saved(result)
                } catch (_: SQLiteException) {
                    message("Не удалось сохранить изменения")
                } finally {
                    submit.isEnabled = true
                    input.isEnabled = true
                }
            }
        }
    }

    protected fun message(value: String) = Toast.makeText(this, value, Toast.LENGTH_SHORT).show()

    companion object {
        const val EXTRA_TASK = "ru.vsu.dayflow.TASK_ID"
        fun taskIntent(context: Context, screen: Class<out PlannerScreen>, id: Long) =
            Intent(context, screen).putExtra(EXTRA_TASK, id)
    }
}
