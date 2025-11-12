package com.example.mytaskmanager.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.example.mytaskmanager.R
import com.example.mytaskmanager.databinding.ItemTaskBinding
import com.example.taskmanager.data.Task

class TaskAdapter(
    private var tasks: List<Task> = emptyList(),
    private val onItemClick: (Task) -> Unit,
    private val onLongItemClick : (Task) -> Unit,

    ): RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    class TaskViewHolder(
        private val binding: ItemTaskBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(task: Task, onItemClick: (Task) -> Unit, onLongItemClick: (Task) -> Unit) {
            binding.tvTaskTitle.text = task.title
            binding.tvTaskDescription.text = task.description
            binding.tvStatus.text = if (task.isComleted)"Completed" else "Pending"
            val context = binding.root.context
            if(task.isComleted){
                binding.tvTaskTitle.setTextColor(ContextCompat.getColor(context, R.color.teal_200))
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.green))

            }else{
                binding.tvTaskTitle.setTextColor(ContextCompat.getColor(context, R.color.black))
                binding.tvStatus.setTextColor(ContextCompat.getColor(context, R.color.white))
            }

            binding.root.setOnLongClickListener{
                onLongItemClick(task)
                true
            }
            binding.root.setOnClickListener{
                onItemClick(task)
            }

        }

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return  TaskViewHolder(binding)
    }

    override fun getItemCount(): Int = tasks.size

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        holder.bind(task, onItemClick, onLongItemClick)
    }

    fun updateTasks(newTasks: List<Task>) {
        tasks = newTasks
        notifyDataSetChanged()
    }

}