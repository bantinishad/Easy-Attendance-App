package com.banti.easyattendance



import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.text.SimpleDateFormat
import java.util.*

class MarkAttendanceActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: AttendanceAdapter
    private var selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_mark_attendance)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Mark Attendance"

        dbHelper = DatabaseHelper(this)

        val tvSelectedDate = findViewById<TextView>(R.id.tvSelectedDate)
        val btnPreviousDay = findViewById<Button>(R.id.btnPreviousDay)
        val btnNextDay = findViewById<Button>(R.id.btnNextDay)
        val btnToday = findViewById<Button>(R.id.btnToday)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewAttendance)
        val btnMarkAllPresent = findViewById<Button>(R.id.btnMarkAllPresent)
        val btnMarkAllAbsent = findViewById<Button>(R.id.btnMarkAllAbsent)

        // Display date
        updateDateDisplay(tvSelectedDate)

        // Setup RecyclerView
        loadAttendance(recyclerView)

        btnPreviousDay.setOnClickListener {
            changeDate(-1)
            updateDateDisplay(tvSelectedDate)
            loadAttendance(recyclerView)
        }

        btnNextDay.setOnClickListener {
            changeDate(1)
            updateDateDisplay(tvSelectedDate)
            loadAttendance(recyclerView)
        }

        btnToday.setOnClickListener {
            selectedDate = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            updateDateDisplay(tvSelectedDate)
            loadAttendance(recyclerView)
        }

        btnMarkAllPresent.setOnClickListener {
            markAllStudents("present")
            loadAttendance(recyclerView)
            Toast.makeText(this, "All marked Present!", Toast.LENGTH_SHORT).show()
        }

        btnMarkAllAbsent.setOnClickListener {
            markAllStudents("absent")
            loadAttendance(recyclerView)
            Toast.makeText(this, "All marked Absent!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun changeDate(days: Int) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val calendar = Calendar.getInstance()
        calendar.time = sdf.parse(selectedDate)!!
        calendar.add(Calendar.DAY_OF_MONTH, days)
        selectedDate = sdf.format(calendar.time)
    }

    private fun updateDateDisplay(tvDate: TextView) {
        val sdf = SimpleDateFormat("dd MMM yyyy (EEEE)", Locale.getDefault())
        val displayDate = sdf.format(SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).parse(selectedDate)!!)
        tvDate.text = displayDate
    }

    private fun loadAttendance(recyclerView: RecyclerView) {
        val students = dbHelper.getAllStudents()
        adapter = AttendanceAdapter(students, dbHelper, selectedDate)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    private fun markAllStudents(status: String) {
        val students = dbHelper.getAllStudents()
        students.forEach { student ->
            dbHelper.markAttendance(student.id, selectedDate, status)
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}
