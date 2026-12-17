package com.example.appdevbhdormmanagementsystem

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Toast
import com.example.appdevbhdormmanagementsystem.database.AppDatabase
import com.example.appdevbhdormmanagementsystem.database.DormRepository

class AddReservationActivity : ProtectedActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        if (isFinishing) return
        setContentView(R.layout.activity_add_reservation)
        findViewById<ImageView>(R.id.btnBack).setOnClickListener { finish() }
        val save = findViewById<Button>(R.id.btnSaveReservation)
        save.setOnClickListener {
            runAction(save) {
                DormRepository(AppDatabase.getDatabase(this)).reserve(findViewById<EditText>(R.id.etReserveName).text.toString(), findViewById<EditText>(R.id.etReserveContact).text.toString())
                Toast.makeText(this, "Reservation saved", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}
