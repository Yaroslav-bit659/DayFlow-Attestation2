package ru.vsu.dayflow.data

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import ru.vsu.dayflow.R
import ru.vsu.dayflow.Task

object PlannerStore {
    @Volatile private var instance: PlannerDatabase? = null

    fun database(context: Context): PlannerDatabase {
        val app = context.applicationContext
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(app, PlannerDatabase::class.java, "dayflow.db")
                .addCallback(object : RoomDatabase.Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        for (task in examples(app)) {
                            db.execSQL(
                                "INSERT INTO tasks(id, title, description, time, done) VALUES (?, ?, ?, ?, ?)",
                                arrayOf(task.id, task.title, task.description, task.time, if (task.isDone) 1 else 0)
                            )
                        }
                    }
                }).build().also { instance = it }
        }
    }

    fun examples(context: Context): List<Task> = with(context) {
        listOf(
            Task(getString(R.string.task_1_title), getString(R.string.task_1_description), "09:00", true, 1),
            Task(getString(R.string.task_2_title), getString(R.string.task_2_description), "10:30", true, 2),
            Task(getString(R.string.task_3_title), getString(R.string.task_3_description), "12:00", id = 3),
            Task(getString(R.string.task_4_title), getString(R.string.task_4_description), "14:00", id = 4),
            Task(getString(R.string.task_5_title), getString(R.string.task_5_description), "15:30", id = 5),
            Task(getString(R.string.task_6_title), getString(R.string.task_6_description), "17:00", id = 6),
            Task(getString(R.string.task_7_title), getString(R.string.task_7_description), "18:00", id = 7),
            Task(getString(R.string.task_8_title), getString(R.string.task_8_description), "19:00", id = 8)
        )
    }
}
