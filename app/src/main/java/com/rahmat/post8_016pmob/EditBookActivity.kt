package com.rahmat.post8_016pmob

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.database.FirebaseDatabase
import com.rahmat.post8_016pmob.databinding.ActivityEditBookBinding

class EditBookActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditBookBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditBookBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val id = intent.getStringExtra("id")!!
        val ref = FirebaseDatabase.getInstance().getReference("books").child(id)

        binding.etTitle.setText(intent.getStringExtra("title"))
        binding.etDesc.setText(intent.getStringExtra("desc"))
        binding.etDate.setText(intent.getStringExtra("date"))

        binding.btnUpdate.setOnClickListener {

            val updated = Book(
                id = id,
                title = binding.etTitle.text.toString(),
                desc = binding.etDesc.text.toString(),
                date = binding.etDate.text.toString(),
                done = false
            )

            ref.setValue(updated).addOnSuccessListener {
                Toast.makeText(this, "Berhasil diperbarui", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
