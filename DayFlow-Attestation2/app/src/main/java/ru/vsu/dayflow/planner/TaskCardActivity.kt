package ru.vsu.dayflow.planner

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.widget.CheckBox
import android.widget.LinearLayout
import ru.vsu.dayflow.R
import ru.vsu.dayflow.attachments.NoteActivity
import ru.vsu.dayflow.attachments.PhotoActivity
import ru.vsu.dayflow.data.PlannerStore
import ru.vsu.dayflow.data.TaskRow

class TaskCardActivity : PlannerScreen() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = taskId
        if (id <= 0) { finish(); return }
        screen("Карточка задачи")
        val name = label("", 23)
        dao.task(id).observe(this) { row ->
            if (row == null) finish() else name.text = row.title
        }
        val materials = section("Материалы")
        button("Заметка", materials) { startActivity(taskIntent(this, NoteActivity::class.java, id)) }
        button("Фотография", materials) { startActivity(taskIntent(this, PhotoActivity::class.java, id)) }

        val steps = section("Подзадачи")
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; steps.addView(this) }
        dao.children(id).observe(this) { rows ->
            list.removeAllViews()
            for (row in rows) {
                val check = CheckBox(this).apply {
                    text = row.title
                    isChecked = row.done
                    minHeight = dp(48)
                    setOnCheckedChangeListener { _, done ->
                        PlannerStore.database(this@TaskCardActivity).transactionExecutor.execute {
                            dao.setDone(row.id, done)
                        }
                    }
                }
                list.addView(check)
            }
        }
        entry(steps, "Название подзадачи", R.id.subtask_name, "Добавить подзадачу",
            write = { value -> dao.insert(TaskRow().apply { title = value; parentId = id }) })

        val tagSection = section("Теги")
        val links = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; tagSection.addView(this) }
        dao.tags(id).observe(this) { tags ->
            links.removeAllViews()
            for (tag in tags) {
                button("#${tag.name}", links) {
                    startActivity(Intent(this, TagActivity::class.java)
                        .putExtra("tagId", tag.id).putExtra("tagName", tag.name))
                }
            }
        }
        entry(tagSection, "Название тега", R.id.tag_name, "Добавить тег",
            write = { value -> if (dao.attachTag(id, value)) 1L else 0L },
            saved = { inserted -> if (inserted == 0L) message("Этот тег уже есть у задачи") })
    }

    companion object {
        fun intent(context: Context, id: Long) = PlannerScreen.taskIntent(context, TaskCardActivity::class.java, id)
    }
}
