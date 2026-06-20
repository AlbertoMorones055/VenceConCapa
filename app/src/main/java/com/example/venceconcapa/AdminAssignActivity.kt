package com.example.venceconcapa

import android.os.Bundle
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView

class AdminAssignActivity : BaseActivity() {

    private var patientId: Int = -1
    private var patientName: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_assign_activity)

        patientId = intent.getIntExtra("patientId", -1)
        patientName = intent.getStringExtra("patientName") ?: "Paciente"

        val inputDueDate = findViewById<EditText>(R.id.inputDueDate)

        setupDatePicker(inputDueDate)

        findViewById<TextView>(R.id.txtAssignSubtitle).text =
            "Personaliza una actividad para $patientName."

        findViewById<android.view.View>(R.id.btnSaveActivity).setOnClickListener {
            guardarActividad()
        }
    }

    private fun guardarActividad() {
        val title = findViewById<EditText>(R.id.inputActivityTitle)
            .text
            .toString()
            .trim()

        val description = findViewById<EditText>(R.id.inputActivityDescription)
            .text
            .toString()
            .trim()

        val dueDate = findViewById<EditText>(R.id.inputDueDate)
            .text
            .toString()
            .trim()

        val spinner = findViewById<Spinner>(R.id.spinnerResponseType)

        if (patientId == -1) {
            toast("No se encontró el paciente")
            return
        }

        if (title.isEmpty()) {
            toast("Escribe el título de la actividad")
            return
        }

        if (description.isEmpty()) {
            toast("Escribe la descripción de la actividad")
            return
        }

        if (dueDate.isEmpty()) {
            toast("Selecciona la fecha límite")
            return
        }

        val responseType = when (spinner.selectedItemPosition) {
            0 -> "texto"
            1 -> "foto"
            2 -> "texto_foto"
            else -> "texto"
        }

        MockRepository.addActivity(
            patientId = patientId,
            title = title,
            description = description,
            dueDate = dueDate,
            responseType = responseType
        )

        toast("Actividad asignada correctamente")
        finish()
    }
}