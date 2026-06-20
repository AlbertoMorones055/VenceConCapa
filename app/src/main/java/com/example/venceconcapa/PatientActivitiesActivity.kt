package com.example.venceconcapa

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.LinearLayout
import android.widget.TextView

class PatientActivitiesActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_activities)

        setupPatientDrawer()
        render()
    }

    override fun onResume() {
        super.onResume()
        render()
    }

    private fun render() {
        val allActivities = MockRepository.getActivities(prefs.id())

        val pendingActivities = allActivities.filter { !it.completed }
        val completedActivities = allActivities.filter { it.completed }

        findViewById<TextView>(R.id.txtPending).text = pendingActivities.size.toString()
        findViewById<TextView>(R.id.txtCompleted).text = completedActivities.size.toString()

        val container = findViewById<LinearLayout>(R.id.listActivities)
        container.removeAllViews()

        if (pendingActivities.isEmpty()) {
            val emptyText = TextView(this)
            emptyText.text = "No tienes actividades pendientes por ahora."
            emptyText.textSize = 16f
            emptyText.gravity = android.view.Gravity.CENTER
            emptyText.setTextColor(resources.getColor(R.color.text_secondary, theme))
            emptyText.setPadding(16, 32, 16, 32)

            container.addView(emptyText)
            return
        }

        pendingActivities.forEach { task ->
            val item = LayoutInflater.from(this).inflate(R.layout.item_activity, container, false)

            item.findViewById<TextView>(R.id.txtActivityTitle).text = task.title
            item.findViewById<TextView>(R.id.txtActivityDescription).text = task.description
            item.findViewById<TextView>(R.id.txtActivityDue).text = "Fecha límite: ${task.dueDate}"

            item.findViewById<android.view.View>(R.id.btnOpenActivity).setOnClickListener {
                openActivity<ActivityResponseActivity>("activityId" to task.id)
            }

            container.addView(item)
        }
    }
}