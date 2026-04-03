package com.banti.easyattendance


import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.recyclerview.widget.RecyclerView

class StudentAdapter(
    private val students: List<Student>,
    private val onDeleteClick: (Student) -> Unit
) : RecyclerView.Adapter<StudentAdapter.StudentViewHolder>() {

    class StudentViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudentName)
        val tvRollNo: TextView = view.findViewById(R.id.tvRollNo)
        val tvClass: TextView = view.findViewById(R.id.tvClass)
        val btnDelete: Button = view.findViewById(R.id.btnDelete)
        val cardView: CardView = view.findViewById(R.id.cardStudent)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): StudentViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_student, parent, false)
        return StudentViewHolder(view)
    }

    override fun onBindViewHolder(holder: StudentViewHolder, position: Int) {
        val student = students[position]
        holder.tvName.text = student.name
        holder.tvRollNo.text = "Roll: ${student.rollNo}"
        holder.tvClass.text = "Class: ${student.studentClass}"
        holder.btnDelete.setOnClickListener { onDeleteClick(student) }
    }

    override fun getItemCount() = students.size
}

class AttendanceAdapter(
    private val students: List<Student>,
    private val dbHelper: DatabaseHelper,
    private val date: String
) : RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {

    class AttendanceViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudentName)
        val tvRollNo: TextView = view.findViewById(R.id.tvRollNo)
        val btnPresent: Button = view.findViewById(R.id.btnPresent)
        val btnAbsent: Button = view.findViewById(R.id.btnAbsent)

    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_attendance, parent, false)
        return AttendanceViewHolder(view)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        val student = students[position]
        val currentStatus = dbHelper.getAttendanceStatus(student.id, date)

        holder.tvName.text = student.name
        holder.tvRollNo.text = "Roll: ${student.rollNo} | Class: ${student.studentClass}"

        updateButtonStates(holder, currentStatus)

        holder.btnPresent.setOnClickListener {
            dbHelper.markAttendance(student.id, date, "present")
            updateButtonStates(holder, "present")
        }

        holder.btnAbsent.setOnClickListener {
            dbHelper.markAttendance(student.id, date, "absent")
            updateButtonStates(holder, "absent")
        }
    }

    private fun updateButtonStates(holder: AttendanceViewHolder, status: String?) {
        when (status) {
            "present" -> {
                holder.btnPresent.setBackgroundColor(Color.parseColor("#4CAF50"))
                holder.btnPresent.setTextColor(Color.WHITE)
                holder.btnAbsent.setBackgroundColor(Color.parseColor("#E0E0E0"))
                holder.btnAbsent.setTextColor(Color.parseColor("#666666"))
            }
            "absent" -> {
                holder.btnPresent.setBackgroundColor(Color.parseColor("#E0E0E0"))
                holder.btnPresent.setTextColor(Color.parseColor("#666666"))
                holder.btnAbsent.setBackgroundColor(Color.parseColor("#F44336"))
                holder.btnAbsent.setTextColor(Color.WHITE)
            }
            else -> {
                holder.btnPresent.setBackgroundColor(Color.parseColor("#E0E0E0"))
                holder.btnPresent.setTextColor(Color.parseColor("#666666"))
                holder.btnAbsent.setBackgroundColor(Color.parseColor("#E0E0E0"))
                holder.btnAbsent.setTextColor(Color.parseColor("#666666"))
            }
        }
    }

    override fun getItemCount() = students.size
}

class ReportAdapter(
    private val reports: List<YearlyReportItem>
) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

    class ReportViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvStudentName)
        val tvRollNo: TextView = view.findViewById(R.id.tvRollNo)
        val tvPresent: TextView = view.findViewById(R.id.tvPresent)
        val tvAbsent: TextView = view.findViewById(R.id.tvAbsent)
        val tvPercentage: TextView = view.findViewById(R.id.tvPercentage)
        val cardView: CardView = view.findViewById(R.id.cardReport)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_report, parent, false)
        return ReportViewHolder(view)
    }

    override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
        val report = reports[position]
        holder.tvName.text = report.name
        holder.tvRollNo.text = "Roll: ${report.rollNo} | Class: ${report.studentClass}"
        holder.tvPresent.text = "${report.presentDays} days"
        holder.tvAbsent.text = "${report.absentDays} days"
        holder.tvPercentage.text = String.format("%.1f%%", report.percentage)

        val color = when {
            report.percentage >= 75 -> Color.parseColor("#4CAF50")
            report.percentage >= 50 -> Color.parseColor("#FF9800")
            else -> Color.parseColor("#F44336")
        }
        holder.tvPercentage.setTextColor(color)
    }

    override fun getItemCount() = reports.size
}

class HistoryAdapter(
    private val history: List<AttendanceHistory>
) : RecyclerView.Adapter<HistoryAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvDate: TextView = view.findViewById(R.id.tvDate)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val cardView: CardView = view.findViewById(R.id.cardHistory)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_history, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = history[position]
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.getDefault())
        val displaySdf = java.text.SimpleDateFormat("dd MMM yyyy (EEEE)", java.util.Locale.getDefault())
        val date = sdf.parse(item.date)
        holder.tvDate.text = displaySdf.format(date!!)
        holder.tvStatus.text = item.status.uppercase()

        if (item.status == "present") {
            holder.tvStatus.setTextColor(Color.parseColor("#4CAF50"))
            holder.cardView.setCardBackgroundColor(Color.parseColor("#E8F5E9"))
        } else {
            holder.tvStatus.setTextColor(Color.parseColor("#F44336"))
            holder.cardView.setCardBackgroundColor(Color.parseColor("#FFEBEE"))
        }
    }

    override fun getItemCount() = history.size
}