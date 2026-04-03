package com.banti.easyattendance


import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.*

class ReportsActivity : AppCompatActivity() {

    private lateinit var dbHelper: DatabaseHelper
    private lateinit var adapter: ReportAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_reports)

        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = "Attendance Reports"

        dbHelper = DatabaseHelper(this)

        val spinnerYear = findViewById<Spinner>(R.id.spinnerYear)
        val recyclerView = findViewById<RecyclerView>(R.id.recyclerViewReports)

        // Setup year spinner
        val currentYear = Calendar.getInstance().get(Calendar.YEAR)
        val years = (currentYear - 5..currentYear).map { it.toString() }.reversed()
        val yearAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, years)
        yearAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        spinnerYear.adapter = yearAdapter

        // Load initial reports
        loadReports(recyclerView, currentYear.toString())

        spinnerYear.onItemSelectedListener = object : android.widget.AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: android.widget.AdapterView<*>?, view: android.view.View?, position: Int, id: Long) {
                val selectedYear = years[position]
                loadReports(recyclerView, selectedYear)
            }

            override fun onNothingSelected(parent: android.widget.AdapterView<*>?) {}
        }
    }

    private fun loadReports(recyclerView: RecyclerView, year: String) {
        val students = dbHelper.getAllStudents()
        val reportsData = students.map { student ->
            val stats = dbHelper.getStudentYearlyStats(student.id, year)
            YearlyReportItem(
                student.name,
                student.rollNo,
                student.studentClass,
                (stats["present"] ?: 0) as Int,
                (stats["absent"] ?: 0) as Int,
                (stats["percentage"] ?: 0f) as Float
            )
        }

        adapter = ReportAdapter(reportsData)
        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adapter
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressed()
        return true
    }
}