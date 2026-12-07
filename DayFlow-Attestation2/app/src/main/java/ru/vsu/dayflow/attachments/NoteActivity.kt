package ru.vsu.dayflow.attachments

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import ru.vsu.dayflow.R
import ru.vsu.dayflow.planner.PlannerScreen
import java.io.IOException

class NoteActivity : PlannerScreen() {
    private lateinit var editor: EditText
    private lateinit var save: Button
    private lateinit var status: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (taskId <= 0) { finish(); return }
        screen("Заметка к задаче")
        editor = field(body, "Что важно запомнить?", R.id.note_editor, multiline = true)
        // Загруженный черновик сохраняется отдельно, чтобы позднее чтение не затёрло ввод.
        editor.isSaveEnabled = false
        save = button("Сохранить заметку", primary = true) { saveNote() }
        status = label("")
        val draft = savedInstanceState?.getString("draft")
        if (draft != null) editor.setText(draft) else loadNote()
    }

    private fun loadNote() {
        editor.isEnabled = false
        save.isEnabled = false
        lifecycleScope.launch {
            try {
                val text = withContext(Dispatchers.IO) { NoteFile.read(applicationContext, taskId) }
                editor.setText(text.orEmpty())
                editor.isEnabled = true
                save.isEnabled = true
                if (text != null) status.text = "Заметка загружена"
            } catch (_: IOException) {
                status.text = "Не удалось прочитать заметку. Откройте её ещё раз."
            }
        }
    }

    private fun saveNote() {
        val text = editor.text.toString()
        save.isEnabled = false
        lifecycleScope.launch {
            try {
                withContext(Dispatchers.IO) { NoteFile.write(applicationContext, taskId, text) }
                status.text = "Заметка сохранена"
            } catch (_: IOException) {
                status.text = "Не удалось сохранить заметку"
            } finally {
                save.isEnabled = true
            }
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        if (editor.isEnabled) outState.putString("draft", editor.text.toString())
        super.onSaveInstanceState(outState)
    }
}
