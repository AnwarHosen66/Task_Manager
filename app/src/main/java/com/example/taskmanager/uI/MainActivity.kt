package com.example.mytaskmanager.ui

import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.mytaskmanager.R
import com.example.mytaskmanager.databinding.ActivityMainBinding
import com.example.mytaskmanager.databinding.DialogTaskBinding
import com.example.mytaskmanager.repository.TaskRepository
import com.example.mytaskmanager.ui.adapter.TaskAdapter
import com.example.mytaskmanager.viewmodel.TaskViewModelFactory
import com.example.taskmanager.data.Task
import com.example.taskmanager.data.TaskDatabase
import com.example.taskmanager.viewmodel.TaskViewModel

class MainActivity : AppCompatActivity() {

    private lateinit var viewModel: TaskViewModel
    private lateinit var adapter: TaskAdapter
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViewModel()
        setupRecyclerView()
        setupClickListeners()
        observeTasks()
    }

    private fun setupViewModel(){
        val database = TaskDatabase.getDatabase(this)
        val repository = TaskRepository(database.taskDao())

        val viewModelFactory = TaskViewModelFactory(repository)
        viewModel = ViewModelProvider(this,viewModelFactory)[TaskViewModel::class.java]
    }

    private fun setupRecyclerView(){
        adapter = TaskAdapter(
            onItemClick = { task ->
                showTaskDialog(task)
            },
            onLongItemClick = { task ->
                showDeleteConfirmation(task)
            }
        )
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter
    }

    private fun showDeleteConfirmation(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Delete Task")
            .setMessage("Are you sure you want to delete '${task.title}'?")
            .setPositiveButton("Delete"){_,_->
                viewModel.deleteTask(task)
            }
            .setNegativeButton("Cancel", null)
            .show()


    }

    private fun observeTasks(){
        viewModel.allTasks.observe(this){tasks ->
            adapter.updateTasks(tasks)
            if(tasks.isEmpty()){
                binding.rvTasks.visibility = View.GONE
            }else{
                binding.rvTasks.visibility = View.VISIBLE
            }
        }
    }

    private fun setupClickListeners(){
        binding.btnAddTask.setOnClickListener{
            showTaskDialog()
        }
    }

    private fun showTaskDialog(existingTask: Task? = null) {

        val dialogBinding = DialogTaskBinding.inflate(layoutInflater)
        val dialog = AlertDialog.Builder(this)
            .setView(dialogBinding.root)
            .create()

        existingTask?.let { task ->
            dialogBinding.etTitle.setText(task.title)
            dialogBinding.etDescription.setText(task.description)
            dialogBinding.cbCompleted.isChecked = task.isComleted


            dialogBinding.btnSave.text = "Update"


        }

        dialogBinding.btnCancel.setOnClickListener{
            dialog.dismiss()
        }

        dialogBinding.btnSave.setOnClickListener{
            val title = dialogBinding.etTitle.text.toString().trim()
            val description = dialogBinding.etDescription.text.toString().trim()
         val date = dialogBinding.etdate.text.toString().trim()
            if (title.isEmpty()){
                dialogBinding.etTitle.error = "title is required"
                return@setOnClickListener
            }
            if (date.isEmpty()){
                dialogBinding.etdate.error = "Date is required"
                return@setOnClickListener
            }
            val isCompleted = dialogBinding.cbCompleted.isChecked

            val task = existingTask?.copy(
                title = title,
                description = description,
                isComleted = isCompleted
            ) ?: Task(

                title = title,
                description = description,
                isComleted = isCompleted
                )

            if (existingTask !=null){
                viewModel.updateTask(task)
            }else{
                viewModel.insertTask(task)
            }

            dialog.dismiss()

        }
        dialog.show()

    }





}