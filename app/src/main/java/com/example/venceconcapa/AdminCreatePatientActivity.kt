package com.example.venceconcapa

import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import com.google.zxing.BarcodeFormat
import com.journeyapps.barcodescanner.BarcodeEncoder

class AdminCreatePatientActivity : BaseActivity() {

    private var centers: List<CapaCenter> = emptyList()
    private lateinit var spinnerCenter: Spinner

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_create_patient)

        spinnerCenter = findViewById(R.id.spinnerCenter)

        cargarCentrosCapa()

        findViewById<android.view.View>(R.id.btnGeneratePatient).setOnClickListener {
            crearPaciente()
        }
    }

    private fun cargarCentrosCapa() {
        centers = MockRepository.getCenters()

        val centerNames = centers.map { center ->
            "${center.name} - ${center.municipality}"
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            centerNames
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spinnerCenter.adapter = adapter
    }

    private fun crearPaciente() {
        val name = findViewById<EditText>(R.id.inputNewName)
            .text
            .toString()
            .trim()

        val ageText = findViewById<EditText>(R.id.inputNewAge)
            .text
            .toString()
            .trim()

        if (name.isBlank()) {
            toast("Escribe el nombre del paciente")
            return
        }

        if (ageText.isBlank()) {
            toast("Escribe la edad del paciente")
            return
        }

        val age = ageText.toIntOrNull()

        if (age == null || age <= 0) {
            toast("Escribe una edad válida")
            return
        }

        if (centers.isEmpty()) {
            toast("No hay centros CAPA disponibles")
            return
        }

        val selectedCenter = centers[spinnerCenter.selectedItemPosition]

        val patient = MockRepository.addPatient(
            name = name,
            age = age,
            centerId = selectedCenter.id
        )

        Log.d(
            "FIREBASE_DEBUG",
            "Paciente creado localmente: ${patient.id} - ${patient.code}"
        )

        FirebaseDataManager.savePatient(
            context = this,
            patient = patient
        )

        FirebaseNotificationManager.requestNotificationPermission(this)

        LocalNotificationHelper.showNotification(
            context = this,
            title = "Paciente registrado",
            message = "Se agregó correctamente a ${patient.fullName} con el código ${patient.code}.",
            targetActivity = AdminPatientsActivity::class.java,
            notificationId = LocalNotificationHelper.generateNotificationId()
        )



        val bitmap: Bitmap = BarcodeEncoder().encodeBitmap(
            patient.code,
            BarcodeFormat.QR_CODE,
            500,
            500
        )

        findViewById<ImageView>(R.id.imgQrGenerated).setImageBitmap(bitmap)

        findViewById<TextView>(R.id.txtGeneratedCode).text = """
            Código: ${patient.code}
            Centro: ${selectedCenter.name}
        """.trimIndent()

        toast("Paciente creado: ${patient.code}")
    }
}