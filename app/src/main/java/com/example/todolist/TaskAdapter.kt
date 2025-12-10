package com.example.todolist

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.todolist.databinding.ItemTaskBinding

class TaskAdapter(
    private val items: MutableList<Task>,
    private val onEdit: (Task) -> Unit,
    private val onDelete: (Task) -> Unit,
    private val onToggleDone: (Task, Boolean) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    inner class VH(private val b: ItemTaskBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(task: Task) = with(b) {
            tvTitle.text = task.title
            tvDescription.text = task.description
            tvDeadlineChip.text = task.deadline

            // Deskripsi bisa kosong -> sembunyikan
            tvDescription.visibility =
                if (task.description.isNullOrBlank()) View.GONE else View.VISIBLE

            cbDone.setOnCheckedChangeListener(null)
            cbDone.isChecked = task.completed

            // Style jika selesai / belum
            if (task.completed) {
                tvTitle.paintFlags = tvTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
                root.alpha = 0.5f
            } else {
                tvTitle.paintFlags =
                    tvTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
                root.alpha = 1f
            }

            // Event
            root.setOnClickListener { onEdit(task) }
            imgDelete.setOnClickListener { onDelete(task) }
            cbDone.setOnCheckedChangeListener { _, isChecked ->
                onToggleDone(task, isChecked)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val b = ItemTaskBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return VH(b)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount() = items.size

    fun submitList(newItems: List<Task>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
}