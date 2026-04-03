package com.banti.easyattendance

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class AttendanceHistoryActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: HistoryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance_history)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Attendance History"

        dbHelper = DatabaseHelper(this)

        val spinnerStudent = findViewById<Spinner>(R.id.spinnerStudent)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewHistory)

        // Setup student spinner
        val students = dbHelper.getAllStudents()
        val studentNames = students.map { "${it.name} (${it.rollNo})" }
        val studentAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, studentNames)
        studentAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerStudent.adapter = studentAdapter

        if (students.isNotEmpty()) {
            loadHistory(recyclerView, students[0].id)
        }

        spinnerStudent.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                if (students.isNotEmpty()) {
                    loadHistory(recyclerView, students[position].id)
                }
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun loadHistory(recyclerView: RecyclerView, studentId: Int) {
        val history = dbHelper.getStudentAttendanceHistory(studentId)
        adapter = HistoryAdapter(history)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}