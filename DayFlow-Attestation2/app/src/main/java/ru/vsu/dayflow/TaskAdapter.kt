package ru.vsu.dayflow

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class TaskAdapter(
    private var tasks: List<Task>,
    private val onOpen: (Task) -> Unit = {},
    private val onTaskChanged: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.taskTitle)
        val description: TextView = view.findViewById(R.id.taskDescription)
        val time: TextView = view.findViewById(R.id.taskTime)
        val checkBox: CheckBox = view.findViewById(R.id.taskCheckBox)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    fun replace(items: List<Task>) {
        tasks = items
        notifyDataSetChanged()
    }

    override fun getItemCount(): Int = tasks.size

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.itemView.setOnClickListener { onOpen(task) }
        holder.title.text = task.title
        holder.description.text = task.description
        holder.time.text = task.time
        holder.checkBox.contentDescription = holder.itemView.context.getString(
            R.string.task_checkbox_description, task.title
        )

        // Убираем старый слушатель перед повторным использованием ViewHolder.
        holder.checkBox.setOnCheckedChangeListener(null)
        holder.checkBox.isChecked = task.isDone
        showCompletion(holder, task.isDone)

        holder.checkBox.setOnCheckedChangeListener { _, isChecked ->
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                tasks[currentPosition].isDone = isChecked
                showCompletion(holder, isChecked)
                onTaskChanged(tasks[currentPosition])
            }
        }
    }

    private fun showCompletion(holder: TaskViewHolder, isDone: Boolean) {
        holder.title.paintFlags = if (isDone) {
            holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }
}
