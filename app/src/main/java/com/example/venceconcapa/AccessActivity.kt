package com.example.venceconcapa

import android.os.Bundle
import android.widget.EditText
import android.widget.RadioButton
import android.widget.RadioGroup
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions

class AccessActivity : BaseActivity() {

    private lateinit var codeInput: EditText
    private var role: String = "patient"

    private val qrLauncher = registerForActivityResult(ScanContract()) { result ->
        if (result.contents != null) {
            codeInput.setText(result.contents)
            validate(result.contents)
        } else {
            toast("No se leyó ningún QR")
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_access)

        role = intent.getStringExtra("role") ?: "patient"

        codeInput = findViewById(R.id.inputCode)

        val radioPatient = findViewById<RadioButton>(R.id.radioPatient)
        val radioAdmin = findViewById<RadioButton>(R.id.radioAdmin)

        if (role == "admin") {
            radioAdmin.isChecked = true
        } else {
            radioPatient.isChecked = true
        }

        updateHint()

        findViewById<RadioGroup>(R.id.groupRole).setOnCheckedChangeListener { _, checkedId ->
            role = if (checkedId == R.id.radioAdmin) {
                "admin"
            } else {
                "patient"
            }

            updateHint()
        }

        findViewById<android.view.View>(R.id.boxScanQr).setOnClickListener {
            scanQr()
        }

        findViewById<android.view.View>(R.id.btnEnter).setOnClickListener {
            validate(codeInput.text.toString())
        }
    }

    private fun updateHint() {
        codeInput.hint = if (role == "admin") {
            "Ejemplo: ADMIN-CAPA-ZAPII-001"
        } else {
            "Ejemplo: PAC-ZAPII-0001"
        }
    }

    private fun scanQr() {
        qrLauncher.launch(
            ScanOptions()
                .setPrompt("Escanea tu código de VenceConCapa")
                .setBeepEnabled(true)
                .setOrientationLocked(false)
        )
    }

    private fun validate(code: String) {
        val cleanCode = code.trim()

        if (cleanCode.isBlank()) {
            toast("Ingresa un código válido")
            return
        }

        if (role == "admin") {
            val admin = MockRepository.validateAdmin(cleanCode)

            if (admin != null) {
                prefs.saveSession("admin", admin.id, admin.code)

                FirebaseNotificationManager.requestNotificationPermission(this)

                LocalNotificationHelper.showLoginNotification(
                    context = this,
                    title = "Bienvenido administrador",
                    message = "Has iniciado sesión correctamente en VenceConCapa.",
                    targetActivity = AdminHomeActivity::class.java,
                    notificationId = 9001
                )

                openActivity<AdminHomeActivity>()
                finish()
            } else {
                toast("Código de administrador incorrecto")
            }

        } else {
            val localPatient = MockRepository.validatePatient(cleanCode)

            if (localPatient != null) {
                iniciarSesionPaciente(localPatient)
            } else {
                buscarPacienteEnFirebase(cleanCode)
            }
        }
    }

    private fun buscarPacienteEnFirebase(code: String) {
        FirebaseDataManager.validatePatientByCode(
            context = this,
            code = code
        ) { patientFromFirebase ->

            if (patientFromFirebase != null) {
                MockRepository.saveOrUpdatePatient(patientFromFirebase)
                iniciarSesionPaciente(patientFromFirebase)
            } else {
                toast("Código de paciente incorrecto o inactivo")
            }
        }
    }

    private fun iniciarSesionPaciente(patient: Patient) {
        prefs.saveSession("patient", patient.id, patient.code)

        FirebaseNotificationManager.requestNotificationPermission(this)
        FirebaseNotificationManager.savePatientToken(this, patient.id)

        val targetActivity = if (prefs.isProfileCompleted(patient.id)) {
            PatientHomeActivity::class.java
        } else {
            PatientProfileActivity::class.java
        }

        LocalNotificationHelper.showLoginNotification(
            context = this,
            title = "Bienvenido a VenceConCapa",
            message = "Has iniciado sesión correctamente. Recuerda tu objetivo y sigue avanzando.",
            targetActivity = targetActivity,
            notificationId = 9002
        )

        if (prefs.isProfileCompleted(patient.id)) {
            openActivity<PatientHomeActivity>()
        } else {
            openActivity<PatientProfileActivity>()
        }

        finish()
    }
}