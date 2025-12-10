package com.example.todolist

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.todolist.databinding.ActivityMainBinding
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding
    private lateinit var tasksRef: DatabaseReference
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        tasksRef = FirebaseDatabase.getInstance().getReference("tasks")

        adapter = TaskAdapter(
            mutableListOf(),
            onEdit = { task -> TaskDialog(this, tasksRef).show(task) },
            onDelete = { task -> deleteTask(task) },
            onToggleDone = { task, done -> toggleTaskDone(task, done) }
        )

        b.rvTasks.layoutManager = LinearLayoutManager(this)
        b.rvTasks.adapter = adapter

        b.fabAddTask.setOnClickListener {
            TaskDialog(this, tasksRef).show()
        }

        observeTasks()
    }

    private fun observeTasks() {
        tasksRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val list = mutableListOf<Task>()
                for (child in snapshot.children) {
                    val task = child.getValue(Task::class.java)
                    task?.let {
                        it.id = child.key
                        list.add(it)
                    }
                }

                // Urutkan: yang belum selesai di atas, yang selesai di bawah
                val sorted = list.sortedWith(
                    compareBy<Task> { it.completed }.thenBy { it.deadline ?: "" }
                )

                adapter.submitList(sorted)

                // Empty state
                if (sorted.isEmpty()) {
                    b.layoutEmpty.visibility = View.VISIBLE
                    b.rvTasks.visibility = View.GONE
                } else {
                    b.layoutEmpty.visibility = View.GONE
                    b.rvTasks.visibility = View.VISIBLE
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(
                    this@MainActivity,
                    "Error: ${error.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun deleteTask(task: Task) {
        val key = task.id ?: return
        tasksRef.child(key).removeValue()
            .addOnSuccessListener {
                Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, e.message, Toast.LENGTH_SHORT).show()
            }
    }

    private fun toggleTaskDone(task: Task, done: Boolean) {
        val key = task.id ?: return
        tasksRef.child(key).child("completed").setValue(done)
    }
}