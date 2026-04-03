package com.banti.easyattendance


import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import java.text.SimpleDateFormat
import java.util.*

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "AttendanceDB"
        private const val DATABASE_VERSION = 1

        private const val TABLE_STUDENTS = "students"
        private const val COL_STUDENT_ID = "id"
        private const val COL_STUDENT_NAME = "name"
        private const val COL_ROLL_NO = "roll_no"
        private const val COL_CLASS = "class"

        private const val TABLE_ATTENDANCE = "attendance"
        private const val COL_ATTENDANCE_ID = "id"
        private const val COL_STUDENT_ID_FK = "student_id"
        private const val COL_DATE = "date"
        private const val COL_STATUS = "status"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createStudentsTable = """
            CREATE TABLE $TABLE_STUDENTS (
                $COL_STUDENT_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_STUDENT_NAME TEXT NOT NULL,
                $COL_ROLL_NO TEXT NOT NULL,
                $COL_CLASS TEXT NOT NULL
            )
        """

        val createAttendanceTable = """
            CREATE TABLE $TABLE_ATTENDANCE (
                $COL_ATTENDANCE_ID INTEGER PRIMARY KEY AUTOINCREMENT,
                $COL_STUDENT_ID_FK INTEGER NOT NULL,
                $COL_DATE TEXT NOT NULL,
                $COL_STATUS TEXT NOT NULL,
                FOREIGN KEY($COL_STUDENT_ID_FK) REFERENCES $TABLE_STUDENTS($COL_STUDENT_ID)
            )
        """

        db?.execSQL(createStudentsTable)
        db?.execSQL(createAttendanceTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_ATTENDANCE")
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_STUDENTS")
        onCreate(db)
    }

    fun addStudent(student: Student): Long {
        val db = writableDatabase
        val values = ContentValues().apply {
            put(COL_STUDENT_NAME, student.name)
            put(COL_ROLL_NO, student.rollNo)
            put(COL_CLASS, student.studentClass)
        }
        return db.insert(TABLE_STUDENTS, null, values)
    }

    fun getAllStudents(): List<Student> {
        val students = mutableListOf<Student>()
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT * FROM $TABLE_STUDENTS ORDER BY $COL_ROLL_NO", null)

        if (cursor.moveToFirst()) {
            do {
                students.add(Student(
                    cursor.getInt(0),
                    cursor.getString(1),
                    cursor.getString(2),
                    cursor.getString(3)
                ))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return students
    }

    fun deleteStudent(id: Int): Int {
        val db = writableDatabase
        db.delete(TABLE_ATTENDANCE, "$COL_STUDENT_ID_FK = ?", arrayOf(id.toString()))
        return db.delete(TABLE_STUDENTS, "$COL_STUDENT_ID = ?", arrayOf(id.toString()))
    }

    fun markAttendance(studentId: Int, date: String, status: String): Long {
        val db = writableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ATTENDANCE WHERE $COL_STUDENT_ID_FK = ? AND $COL_DATE = ?",
            arrayOf(studentId.toString(), date)
        )

        val result: Long
        if (cursor.count > 0) {
            val values = ContentValues().apply { put(COL_STATUS, status) }
            result = db.update(TABLE_ATTENDANCE, values,
                "$COL_STUDENT_ID_FK = ? AND $COL_DATE = ?",
                arrayOf(studentId.toString(), date)).toLong()
        } else {
            val values = ContentValues().apply {
                put(COL_STUDENT_ID_FK, studentId)
                put(COL_DATE, date)
                put(COL_STATUS, status)
            }
            result = db.insert(TABLE_ATTENDANCE, null, values)
        }
        cursor.close()
        return result
    }

    fun getTodayAttendanceStats(): Map<String, Int> {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val db = readableDatabase

        val presentCursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_ATTENDANCE WHERE $COL_DATE = ? AND $COL_STATUS = 'present'",
            arrayOf(today)
        )
        presentCursor.moveToFirst()
        val present = presentCursor.getInt(0)
        presentCursor.close()

        val absentCursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_ATTENDANCE WHERE $COL_DATE = ? AND $COL_STATUS = 'absent'",
            arrayOf(today)
        )
        absentCursor.moveToFirst()
        val absent = absentCursor.getInt(0)
        absentCursor.close()

        return mapOf("present" to present, "absent" to absent)
    }

    fun getTotalAttendanceDays(): Int {
        val db = readableDatabase
        val cursor = db.rawQuery("SELECT COUNT(DISTINCT $COL_DATE) FROM $TABLE_ATTENDANCE", null)
        cursor.moveToFirst()
        val count = cursor.getInt(0)
        cursor.close()
        return count
    }

    fun getAttendanceStatus(studentId: Int, date: String): String? {
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_STATUS FROM $TABLE_ATTENDANCE WHERE $COL_STUDENT_ID_FK = ? AND $COL_DATE = ?",
            arrayOf(studentId.toString(), date)
        )
        val status = if (cursor.moveToFirst()) cursor.getString(0) else null
        cursor.close()
        return status
    }

    fun getStudentYearlyStats(studentId: Int, year: String): Map<String, Any> {
        val db = readableDatabase

        val totalCursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_ATTENDANCE WHERE $COL_STUDENT_ID_FK = ? AND $COL_DATE LIKE ?",
            arrayOf(studentId.toString(), "$year%")
        )
        totalCursor.moveToFirst()
        val total = totalCursor.getInt(0)
        totalCursor.close()

        val presentCursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_ATTENDANCE WHERE $COL_STUDENT_ID_FK = ? AND $COL_DATE LIKE ? AND $COL_STATUS = 'present'",
            arrayOf(studentId.toString(), "$year%")
        )
        presentCursor.moveToFirst()
        val present = presentCursor.getInt(0)
        presentCursor.close()

        val absent = total - present
        val percentage = if (total > 0) (present.toFloat() / total.toFloat()) * 100 else 0f

        return mapOf(
            "present" to present,
            "absent" to absent,
            "total" to total,
            "percentage" to percentage
        )
    }

    fun getStudentAttendanceHistory(studentId: Int): List<AttendanceHistory> {
        val history = mutableListOf<AttendanceHistory>()
        val db = readableDatabase
        val cursor = db.rawQuery(
            "SELECT $COL_DATE, $COL_STATUS FROM $TABLE_ATTENDANCE WHERE $COL_STUDENT_ID_FK = ? ORDER BY $COL_DATE DESC",
            arrayOf(studentId.toString())
        )

        if (cursor.moveToFirst()) {
            do {
                history.add(AttendanceHistory(cursor.getString(0), cursor.getString(1)))
            } while (cursor.moveToNext())
        }
        cursor.close()
        return history
    }
}