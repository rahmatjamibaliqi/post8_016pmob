package com.rahmat.post8_016pmob

import BookAdapter
import android.app.DatePickerDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.*
import com.rahmat.post8_016pmob.databinding.ActivityMainBinding
import com.rahmat.post8_016pmob.databinding.UploadDialogBinding
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: BookAdapter
    private val dataList = ArrayList<Book>()
    private val ref = FirebaseDatabase.getInstance().getReference("books")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ============================
        // SETUP ADAPTER
        // ============================
        adapter = BookAdapter(
            dataList,
            onDelete = { book ->
                ref.child(book.id).removeValue()
                Toast.makeText(this, "Tugas dihapus", Toast.LENGTH_SHORT).show()
            },
            onCheck = { book, checked ->
                ref.child(book.id).child("done").setValue(checked)
                book.done = checked
                sortList()
                adapter.notifyDataSetChanged()
            },
            onItemClick = { book ->
                showEditDialog(book)
            }
        )

        binding.rvBooks.layoutManager = LinearLayoutManager(this)
        binding.rvBooks.adapter = adapter

        binding.fabAddBooks.setOnClickListener {
            showAddDialog()
        }

        loadData()
    }

    // ============================
    // LOAD DATA DARI FIREBASE
    // ============================
    private fun loadData() {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                dataList.clear()

                for (data in snapshot.children) {
                    val book = data.getValue(Book::class.java)
                    if (book != null) dataList.add(book)
                }

                sortList()
                adapter.notifyDataSetChanged()
                cekDataKosong()
            }

            override fun onCancelled(error: DatabaseError) {}
        })
    }

    // ============================
    // SORT: yang belum selesai di atas
    // ============================
    private fun sortList() {
        dataList.sortBy { it.done }  // false dulu
    }

    // ============================
    // Jika list kosong → tampilkan empty view
    // ============================
    private fun cekDataKosong() {
        binding.emptyView.visibility =
            if (dataList.isEmpty()) android.view.View.VISIBLE
            else android.view.View.GONE
    }

    // ============================
    // DIALOG TAMBAH DATA
    // ============================
    private fun showAddDialog() {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(this))

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Tambah Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val btn = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
            btn.setOnClickListener {

                val title = dialogBinding.editTextTitleBook.text.toString()
                val desc = dialogBinding.editTextDesc.text.toString()
                val date = dialogBinding.editTextDate.text.toString()

                if (title.isEmpty() || desc.isEmpty() || date.isEmpty()) {
                    Toast.makeText(this, "Semua field harus diisi!", Toast.LENGTH_SHORT).show()
                    return@setOnClickListener
                }

                val id = ref.push().key!!
                val book = Book(id, title, desc, date, false)

                ref.child(id).setValue(book)
                dialog.dismiss()
            }
        }

        dialogBinding.editTextDate.setOnClickListener {
            val c = Calendar.getInstance()
            DatePickerDialog(
                this,
                { _, y, m, d -> dialogBinding.editTextDate.setText("$d/${m + 1}/$y") },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        dialog.show()
    }

    // ============================
    // DIALOG EDIT DATA
    // ============================
    private fun showEditDialog(book: Book) {
        val dialogBinding = UploadDialogBinding.inflate(LayoutInflater.from(this))

        dialogBinding.editTextTitleBook.setText(book.title)
        dialogBinding.editTextDesc.setText(book.desc)
        dialogBinding.editTextDate.setText(book.date)

        val dialog = MaterialAlertDialogBuilder(this)
            .setTitle("Edit Tugas")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            val btn = dialog.getButton(android.app.AlertDialog.BUTTON_POSITIVE)
            btn.setOnClickListener {

                val title = dialogBinding.editTextTitleBook.text.toString()
                val desc = dialogBinding.editTextDesc.text.toString()
                val date = dialogBinding.editTextDate.text.toString()

                val updated = Book(book.id, title, desc, date, book.done)

                ref.child(book.id).setValue(updated)
                dialog.dismiss()
            }
        }

        dialog.show()
    }
}
