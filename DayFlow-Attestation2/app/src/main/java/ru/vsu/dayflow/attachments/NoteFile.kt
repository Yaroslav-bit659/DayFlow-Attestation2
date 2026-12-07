package ru.vsu.dayflow.attachments

import android.content.Context
import android.util.AtomicFile
import java.io.File
import java.io.FileNotFoundException

object NoteFile {
    private fun file(context: Context, taskId: Long) = AtomicFile(File(context.filesDir, "task-${taskId}.txt"))

    @Synchronized
    fun write(context: Context, taskId: Long, text: String) {
        val file = file(context, taskId)
        val output = file.startWrite()
        try {
            output.write(text.toByteArray(Charsets.UTF_8))
            file.finishWrite(output)
        } catch (error: Exception) {
            file.failWrite(output)
            throw error
        }
    }

    @Synchronized
    fun read(context: Context, taskId: Long): String? = try {
        file(context, taskId).openRead().bufferedReader(Charsets.UTF_8).use { it.readText() }
    } catch (_: FileNotFoundException) {
        null
    }
}
