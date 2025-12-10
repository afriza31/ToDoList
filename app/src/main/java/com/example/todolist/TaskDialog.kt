package com.example.todolist

import android.app.DatePickerDialog
import android.content.Context
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import com.example.todolist.databinding.DialogTaskBinding
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class TaskDialog(
    private val context: Context,
    private val tasksRef: DatabaseReference
) {

    fun show(existing: Task? = null) {
        val b = DialogTaskBinding.inflate(
            android.view.LayoutInflater.from(context)
        )

        val isEdit = existing != null

        // Judul dialog
        b.tvDialogTitle.text = if (isEdit) "Edit Tugas" else "Tambah Tugas Baru"

        // Prefill kalau edit
        existing?.let {
            b.etTitle.setText(it.title)
            b.etDescription.setText(it.description)
            b.etDeadline.setText(it.deadline)
        }

        // DatePicker deadline (format d/M/yyyy)
        b.etDeadline.setOnClickListener {
            val cal = Calendar.getInstance()
            val dlg = DatePickerDialog(
                context,
                { _, y, m, d ->
                    val picked = Calendar.getInstance()
                    picked.set(y, m, d)
                    val fmt = SimpleDateFormat("d/M/yyyy", Locale.getDefault())
                    b.etDeadline.setText(fmt.format(picked.time))
                },
                cal.get(Calendar.YEAR),
                cal.get(Calendar.MONTH),
                cal.get(Calendar.DAY_OF_MONTH)
            )
            dlg.show()
        }

        // --- bikin dialog dulu, tombol positif kita handle manual ---
        val dialog = MaterialAlertDialogBuilder(context)
            .setView(b.root)
            .setCancelable(true)
            .setNegativeButton("Batal") { d, _ -> d.dismiss() }
            .setPositiveButton("Simpan", null)   // <- jangan kasih listener dulu
            .create()

        dialog.show()

        // Override klik tombol SIMPAN
        dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
            val title    = b.etTitle.text.toString().trim()
            val desc     = b.etDescription.text.toString().trim()
            val deadline = b.etDeadline.text.toString().trim()

            when {
                title.isEmpty() -> {
                    Toast.makeText(
                        context,
                        "Judul tugas tidak boleh kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                    b.etTitle.requestFocus()
                }
                deadline.isEmpty() -> {
                    Toast.makeText(
                        context,
                        "Deadline harus diisi",
                        Toast.LENGTH_SHORT
                    ).show()
                    b.etDeadline.requestFocus()
                }
                else -> {
                    // valid -> simpan data
                    if (isEdit && existing?.id != null) {
                        updateTask(existing, title, desc, deadline)
                    } else {
                        addTask(title, desc, deadline)
                    }
                    // baru ditutup setelah data dianggap valid
                    dialog.dismiss()
                }
            }
        }
    }

    private fun addTask(title: String, desc: String, deadline: String) {
        val key = tasksRef.push().key ?: return
        val task = Task(
            id = key,
            title = title,
            description = desc.ifBlank { null },
            deadline = deadline,
            completed = false
        )
        tasksRef.child(key).setValue(task)
            .addOnSuccessListener {
                Toast.makeText(
                    context,
                    "Tugas berhasil ditambahkan",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            }
    }

    private fun updateTask(old: Task, title: String, desc: String, deadline: String) {
        val key = old.id ?: return
        val updated = old.copy(
            title = title,
            description = desc.ifBlank { null },
            deadline = deadline
        )
        tasksRef.child(key).setValue(updated)
            .addOnSuccessListener {
                Toast.makeText(
                    context,
                    "Tugas diperbarui",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, e.message, Toast.LENGTH_SHORT).show()
            }
    }
}