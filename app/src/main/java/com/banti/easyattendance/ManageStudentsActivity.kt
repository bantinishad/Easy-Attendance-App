package com.banti.easyattendance

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class ManageStudentsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: StudentAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_manage_students)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Manage Students"

        dbHelper = DatabaseHelper(this)

        val etStudentName = findViewById<EditText>(R.id.etStudentName)
        val etRollNo = findViewById<EditText>(R.id.etRollNo)
        val etClass = findViewById<EditText>(R.id.etClass)
        val btnAddStudent = findViewById<Button>(R.id.btnAddStudent)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewStudents)

        // Setup RecyclerView
        loadStudents(recyclerView)

        btnAddStudent.setOnClickListener {
            val name = etStudentName.text.toString().trim()
            val rollNo = etRollNo.text.toString().trim()
            val studentClass = etClass.text.toString().trim()

            if (name.isEmpty() || rollNo.isEmpty() || studentClass.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val student = Student(0, name, rollNo, studentClass)
            val result = dbHelper.addStudent(student)

            if (result > 0) {
                Toast.makeText(this, "✓ Student Added Successfully!", Toast.LENGTH_SHORT).show()
                etStudentName.text.clear()
                etRollNo.text.clear()
                etClass.text.clear()
                loadStudents(recyclerView)
            } else {
                Toast.makeText(this, "Failed to add student", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun loadStudents(recyclerView: RecyclerView) {
        val students = dbHelper.getAllStudents()
        adapter = StudentAdapter(students) { student ->
            showDeleteDialog(student, recyclerView)
        }
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun showDeleteDialog(student: Student, recyclerView: RecyclerView) {
        AlertDialog.Builder(this)
            .setTitle("Delete Student")
            .setMessage("Are you sure you want to delete ${student.name}?")
            .setPositiveButton("Delete") { _, _ ->
                dbHelper.deleteStudent(student.id)
                Toast.makeText(this, "Student Deleted", Toast.LENGTH_SHORT).show()
                loadStudents(recyclerView)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}