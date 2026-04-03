package com.banti.easyattendance

data class Student(
    val id: Int,
    val name: String,
    val rollNo: String,
    val studentClass: String
)

data class Attendance(
    val id: Int,
    val studentId: Int,
    val date: String,
    val status: String
)

data class YearlyReportItem(
    val name: String,
    val rollNo: String,
    val studentClass: String,
    val presentDays: Int,
    val absentDays: Int,
    val percentage: Float
)

data class AttendanceHistory(
    val date: String,
    val status: String
)