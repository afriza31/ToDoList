package com.example.todolist


data class Task(
    var id: String? = null,          // kunci di Firebase (tidak ditampilkan)
    var title: String? = null,       // judul tugas
    var description: String? = null, // deskripsi (opsional)
    var deadline: String? = null,    // tanggal deadline (string)
    var completed: Boolean = false   // status selesai / belum
)
