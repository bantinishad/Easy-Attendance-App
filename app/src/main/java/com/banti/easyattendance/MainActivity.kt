package com.banti.easyattendance



import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView

class MainActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        dbHelper = DatabaseHelper(this)

        // Initialize views
        val tvTotalStudents = findViewById<TextView>(R.id.tvTotalStudents)
        val tvTodayPresent = findViewById<TextView>(R.id.tvTodayPresent)
        val tvTodayAbsent = findViewById<TextView>(R.id.tvTodayAbsent)
        val tvTotalDays = findViewById<TextView>(R.id.tvTotalDays)

        val cardMarkAttendance = findViewById<CardView>(R.id.cardMarkAttendance)
        val cardManageStudents = findViewById<CardView>(R.id.cardManageStudents)
        val cardViewReports = findViewById<CardView>(R.id.cardViewReports)
        val cardAttendanceHistory = findViewById<CardView>(R.id.cardAttendanceHistory)

        // Update statistics
        updateStats(tvTotalStudents, tvTodayPresent, tvTodayAbsent, tvTotalDays)

        // Card click listeners
        cardMarkAttendance.setOnClickListener {
            startActivity(Intent(this, MarkAttendanceActivity::class.java))
        }

        cardManageStudents.setOnClickListener {
            startActivity(Intent(this, ManageStudentsActivity::class.java))
        }

        cardViewReports.setOnClickListener {
            startActivity(Intent(this, ReportsActivity::class.java))
        }

        cardAttendanceHistory.setOnClickListener {
            startActivity(Intent(this, AttendanceHistoryActivity::class.java))
        }
    }

    override fun onResume() {
        super.onResume()
        val tvTotalStudents = findViewById<TextView>(R.id.tvTotalStudents)
        val tvTodayPresent = findViewById<TextView>(R.id.tvTodayPresent)
        val tvTodayAbsent = findViewById<TextView>(R.id.tvTodayAbsent)
        val tvTotalDays = findViewById<TextView>(R.id.tvTotalDays)
        updateStats(tvTotalStudents, tvTodayPresent, tvTodayAbsent, tvTotalDays)
    }

    private fun updateStats(tvTotal: TextView, tvPresent: TextView, tvAbsent: TextView, tvDays: TextView) {
        val totalStudents = dbHelper.getAllStudents().size
        val todayStats = dbHelper.getTodayAttendanceStats()
        val totalDays = dbHelper.getTotalAttendanceDays()

        tvTotal.text = totalStudents.toString()
        tvPresent.text = todayStats["present"].toString()
        tvAbsent.text = todayStats["absent"].toString()
        tvDays.text = totalDays.toString()
    }
}