package ru.vsu.dayflow

import android.content.ActivityNotFoundException
import android.content.Intent
import android.database.sqlite.SQLiteException
import ru.vsu.dayflow.data.PlannerStore
import ru.vsu.dayflow.planner.NewTaskActivity
import ru.vsu.dayflow.planner.TaskCardActivity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {
    private lateinit var tasks: List<Task>
    private lateinit var messageInput: EditText
    private lateinit var progressText: TextView
    private lateinit var progressBar: ProgressBar

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        applyWindowInsets(findViewById(R.id.mainScroll))

        tasks = PlannerStore.examples(this)
        val restoredIds = savedInstanceState?.getLongArray(STATE_IDS)
        val restoredDone = savedInstanceState?.getBooleanArray(STATE_DONE)
        if (restoredIds != null && restoredDone != null) {
            val flags = restoredIds.toList().zip(restoredDone.toList()).toMap()
            tasks.forEach { task -> flags[task.id]?.let { task.isDone = it } }
        }

        messageInput = findViewById(R.id.messageInput)
        progressText = findViewById(R.id.progressText)
        progressBar = findViewById(R.id.taskProgress)
        val database = PlannerStore.database(this)
        val dao = database.planner()
        val taskAdapter = TaskAdapter(tasks, onOpen = { task ->
            startActivity(TaskCardActivity.intent(this, task.id))
        }) { task ->
            val checked = task.isDone
            updateProgress()
            database.transactionExecutor.execute {
                try {
                    dao.setDone(task.id, checked)
                } catch (_: SQLiteException) {
                    runOnUiThread { Toast.makeText(this, "Не удалось записать отметку", Toast.LENGTH_SHORT).show() }
                }
            }
        }
        findViewById<RecyclerView>(R.id.tasksRecyclerView).apply {
            layoutManager = LinearLayoutManager(this@MainActivity)
            adapter = taskAdapter
        }
        updateProgress()
        dao.roots().observe(this) { rows ->
            tasks = rows.map { Task(it.title, it.description, it.time, it.done, it.id) }
            taskAdapter.replace(tasks)
            updateProgress()
        }
        findViewById<Button>(R.id.addTaskButton).setOnClickListener {
            startActivity(Intent(this, NewTaskActivity::class.java))
        }

        findViewById<Button>(R.id.explicitButton).setOnClickListener {
            val message = readMessage() ?: return@setOnClickListener
            // Явный Intent: указан конкретный класс Activity.
            val intent = Intent(this, ResultActivity::class.java)
            intent.putExtra(ResultActivity.EXTRA_MESSAGE, message)
            startActivity(intent)
        }

        findViewById<Button>(R.id.implicitButton).setOnClickListener {
            val message = readMessage() ?: return@setOnClickListener
            // Неявный Intent: только action, класс и component не заданы.
            // Android находит ResultActivity по intent-filter из манифеста.
            val intent = Intent(ResultActivity.ACTION_SHOW_MESSAGE)
            intent.putExtra(ResultActivity.EXTRA_MESSAGE, message)
            try {
                startActivity(intent)
            } catch (_: ActivityNotFoundException) {
                Toast.makeText(this, R.string.no_activity, Toast.LENGTH_LONG).show()
            }
        }

        findViewById<Button>(R.id.dialogButton).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.dialog_title)
                .setMessage(R.string.dialog_message)
                .setPositiveButton(R.string.dialog_close, null)
                .show()
        }
    }

    private fun readMessage(): String? {
        val message = messageInput.text.toString()
        if (message.isBlank()) {
            messageInput.error = getString(R.string.message_error)
            messageInput.requestFocus()
            return null
        }
        return message
    }

    private fun updateProgress() {
        val done = tasks.count { it.isDone }
        progressText.text = getString(R.string.progress_count, done, tasks.size)
        progressBar.max = tasks.size
        progressBar.progress = done
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putLongArray(STATE_IDS, tasks.map { it.id }.toLongArray())
        outState.putBooleanArray(STATE_DONE, tasks.map { it.isDone }.toBooleanArray())
        super.onSaveInstanceState(outState)
    }

    companion object {
        private const val STATE_IDS = "task_ids"
        private const val STATE_DONE = "completed_tasks"
    }
}
