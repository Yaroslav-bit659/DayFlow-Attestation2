package ru.vsu.dayflow

data class Task(
    val title: String,
    val description: String,
    val time: String,
    var isDone: Boolean = false,
    val id: Long = 0
)
