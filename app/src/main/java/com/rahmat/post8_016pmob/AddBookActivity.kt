package com.rahmat.post8_016pmob

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.rahmat.post8_016pmob.databinding.ActivityAddBookBinding

class AddBookActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddBookBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAddBookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnSave.setOnClickListener {

            val id = FirebaseDatabase.getInstance().reference.push().key!!

            val book = Book(
                id = id,
                title = binding.etTitle.text.toString(),
                desc = binding.etDesc.text.toString(),
                date = binding.etDate.text.toString(),
                done = false
            )

            FirebaseDatabase.getInstance().getReference("books")
                .child(id)
                .setValue(book)
                .addOnSuccessListener {
                    Toast.makeText(this, "Tugas berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
                    finish()
                }
        }
    }
}
