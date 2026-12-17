package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import java.text.SimpleDateFormat
import java.util.*

class AddReservationActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_reservation)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val etName = findViewById<EditText>(R.id.etReserveName)
        val etContact = findViewById<EditText>(R.id.etReserveContact)
        val btnSave = findViewById<Button>(R.id.btnSaveReservation)

        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }

        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            val contact = etContact.text.toString().trim()

            if (name.isNotEmpty() && contact.isNotEmpty()) {
                val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
                val reservation = Reservation(
                    id = UUID.randomUUID().toString(),
                    tenantName = name,
                    contact = contact,
                    date = sdf.format(Date())
                )
                DataManager.reservations.add(reservation)
                Toast.makeText(this, "Reservation submitted!", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            }
        }
    }
}