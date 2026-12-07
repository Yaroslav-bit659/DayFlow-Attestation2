package ru.vsu.dayflow.planner

import android.os.Bundle
import android.widget.LinearLayout

class TagActivity : PlannerScreen() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val id = intent.getLongExtra("tagId", 0L)
        if (id <= 0) { finish(); return }
        screen("Тег «${intent.getStringExtra("tagName").orEmpty()}»")
        val list = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; body.addView(this) }
        dao.taggedTasks(id).observe(this) { tasks ->
            list.removeAllViews()
            if (tasks.isEmpty()) label("Нет задач с этим тегом", parent = list)
            for (task in tasks) button(task.title, list) { startActivity(TaskCardActivity.intent(this, task.id)) }
        }
    }
}
