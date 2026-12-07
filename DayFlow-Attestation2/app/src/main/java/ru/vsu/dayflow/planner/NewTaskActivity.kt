package ru.vsu.dayflow.planner

import android.os.Bundle
import ru.vsu.dayflow.R
import ru.vsu.dayflow.data.TaskRow

class NewTaskActivity : PlannerScreen() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        screen("Новая задача")
        entry(body, "Название задачи", R.id.new_task_title, "Создать задачу",
            write = { name -> dao.insert(TaskRow().apply { title = name }) },
            saved = { id ->
                startActivity(TaskCardActivity.intent(this, id))
                finish()
            })
    }
}
