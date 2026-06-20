package com.example.venceconcapa

import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AlertDialog

class AdminPatientDetailActivity : BaseActivity() {

    private var patientId: Int = -1

    private lateinit var txtDetailName: TextView
    private lateinit var txtDetailInfo: TextView
    private lateinit var txtPatientStatus: TextView
    private lateinit var txtActivitySummary: TextView
    private lateinit var txtAppointmentSummary: TextView

    private lateinit var inputDate: EditText
    private lateinit var inputTime: EditText
    private lateinit var inputResponsible: EditText
    private lateinit var btnDeactivatePatient: Button

    private var animacionesEjecutadas = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_patient_detail)

        patientId = intent.getIntExtra("patientId", -1)

        if (patientId == -1) {
            toast("No se recibió el paciente")
            finish()
            return
        }

        inicializarVistas()
        configurarPickers()
        configurarBotones()
        cargarDatosPaciente()
        animarEntrada()
    }

    override fun onResume() {
        super.onResume()
        cargarDatosPaciente()
    }

    private fun inicializarVistas() {
        txtDetailName = findViewById(R.id.txtDetailName)
        txtDetailInfo = findViewById(R.id.txtDetailInfo)
        txtPatientStatus = findViewById(R.id.txtPatientStatus)
        txtActivitySummary = findViewById(R.id.txtActivitySummary)
        txtAppointmentSummary = findViewById(R.id.txtAppointmentSummary)

        inputDate = findViewById(R.id.inputDate)
        inputTime = findViewById(R.id.inputTime)
        inputResponsible = findViewById(R.id.inputResponsible)

        btnDeactivatePatient = findViewById(R.id.btnDeactivatePatient)
    }

    private fun configurarPickers() {
        setupDatePicker(inputDate)
        setupTimePicker(inputTime)
    }

    private fun configurarBotones() {
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupButtonAnimation(findViewById(R.id.btnAssignActivity)) {
            val patient = MockRepository.getPatient(patientId)

            if (patient == null) {
                toast("Paciente no encontrado")
                return@setupButtonAnimation
            }

            if (!patient.active) {
                toast("No puedes asignar actividades a un paciente dado de baja")
                return@setupButtonAnimation
            }

            openActivity<AdminAssignActivity>(
                "patientId" to patientId
            )
        }

        setupButtonAnimation(findViewById(R.id.btnAddAppointment)) {
            agregarCita()
        }

        setupButtonAnimation(btnDeactivatePatient) {
            confirmarCambioEstadoPaciente()
        }
    }

    private fun cargarDatosPaciente() {
        val patient = MockRepository.getPatient(patientId)

        if (patient == null) {
            toast("Paciente no encontrado")
            finish()
            return
        }

        val center = MockRepository.getCenterById(patient.centerId)
        val streak = MockRepository.getStreak(patientId)
        val activities = MockRepository.getActivities(patientId)
        val appointment = MockRepository.getAppointment(patientId)

        val actividadesPendientes = activities.count { !it.completed }
        val actividadesCompletadas = activities.count { it.completed }

        txtDetailName.text = patient.fullName

        txtDetailInfo.text = """
            Código: ${patient.code}
            Edad: ${patient.age} años
            Centro CAPA: ${center?.name ?: "Sin centro asignado"}
            Municipio: ${center?.municipality ?: "Sin municipio"}
            Días libre: ${streak.freeDays}
            Racha activa: ${streak.activeDays} días
        """.trimIndent()

        txtActivitySummary.text = """
            $actividadesPendientes pendientes
            $actividadesCompletadas completadas
        """.trimIndent()

        txtAppointmentSummary.text = if (appointment != null) {
            "${appointment.date}\n${appointment.time}"
        } else {
            "Sin cita"
        }

        actualizarEstadoPaciente(patient)
    }

    private fun actualizarEstadoPaciente(patient: Patient) {
        if (patient.active) {
            txtPatientStatus.text = "Estado: Activo"
            txtPatientStatus.setTextColor(
                resources.getColor(R.color.success_green, theme)
            )

            btnDeactivatePatient.text = "Dar de baja paciente"
            btnDeactivatePatient.setBackgroundResource(R.drawable.button_alert)
        } else {
            txtPatientStatus.text = "Estado: Dado de baja"
            txtPatientStatus.setTextColor(
                resources.getColor(R.color.text_secondary, theme)
            )

            btnDeactivatePatient.text = "Reactivar paciente"
            btnDeactivatePatient.setBackgroundResource(R.drawable.button_primary)
        }
    }

    private fun agregarCita() {
        val patient = MockRepository.getPatient(patientId)

        if (patient == null) {
            toast("Paciente no encontrado")
            return
        }

        if (!patient.active) {
            toast("No puedes registrar citas a un paciente dado de baja")
            return
        }

        val date = inputDate.text.toString().trim()
        val time = inputTime.text.toString().trim()
        val responsible = inputResponsible.text.toString().trim()

        if (date.isBlank()) {
            toast("Selecciona la fecha de la cita")
            return
        }

        if (time.isBlank()) {
            toast("Selecciona la hora de la cita")
            return
        }

        if (responsible.isBlank()) {
            toast("Escribe el responsable de la cita")
            return
        }

        MockRepository.addAppointment(
            patientId = patientId,
            date = date,
            time = time,
            responsible = responsible
        )

        FirebaseDataManager.saveAppointmentAndReminder(
            context = this,
            patientId = patientId,
            date = date,
            time = time,
            responsible = responsible
        )

        toast("Cita agregada correctamente")

        inputDate.text.clear()
        inputTime.text.clear()
        inputResponsible.text.clear()

        cargarDatosPaciente()
    }

    private fun confirmarCambioEstadoPaciente() {
        val patient = MockRepository.getPatient(patientId)

        if (patient == null) {
            toast("Paciente no encontrado")
            return
        }

        if (patient.active) {
            AlertDialog.Builder(this)
                .setTitle("Dar de baja paciente")
                .setMessage(
                    "¿Seguro que deseas dar de baja a ${patient.fullName}?\n\n" +
                            "El paciente no será eliminado, pero ya no podrá iniciar sesión con su código o QR."
                )
                .setPositiveButton("Sí, dar de baja") { _, _ ->
                    cambiarEstadoPaciente(patient, false)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        } else {
            AlertDialog.Builder(this)
                .setTitle("Reactivar paciente")
                .setMessage(
                    "¿Deseas reactivar a ${patient.fullName}?\n\n" +
                            "El paciente podrá volver a iniciar sesión con su código o QR."
                )
                .setPositiveButton("Sí, reactivar") { _, _ ->
                    cambiarEstadoPaciente(patient, true)
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun cambiarEstadoPaciente(
        patient: Patient,
        active: Boolean
    ) {
        FirebaseDataManager.updatePatientStatus(
            context = this,
            patientId = patient.id,
            active = active
        ) {
            if (active) {
                val result = MockRepository.reactivatePatient(patient.id)

                if (result) {
                    FirebaseNotificationManager.requestNotificationPermission(this)

                    LocalNotificationHelper.showNotification(
                        context = this,
                        title = "Paciente reactivado",
                        message = "${patient.fullName} fue reactivado correctamente.",
                        targetActivity = AdminPatientsActivity::class.java,
                        notificationId = LocalNotificationHelper.generateNotificationId()
                    )

                    toast("Paciente reactivado correctamente")
                } else {
                    toast("No se pudo reactivar al paciente localmente")
                }
            } else {
                val result = MockRepository.deactivatePatient(patient.id)

                if (result) {
                    FirebaseNotificationManager.requestNotificationPermission(this)

                    LocalNotificationHelper.showNotification(
                        context = this,
                        title = "Paciente dado de baja",
                        message = "${patient.fullName} fue dado de baja correctamente.",
                        targetActivity = AdminPatientsActivity::class.java,
                        notificationId = LocalNotificationHelper.generateNotificationId()
                    )

                    toast("Paciente dado de baja correctamente")
                } else {
                    toast("No se pudo dar de baja al paciente localmente")
                }
            }

            cargarDatosPaciente()
        }
    }

    private fun setupButtonAnimation(view: View, action: () -> Unit) {
        view.setOnClickListener {
            it.animate()
                .scaleX(0.96f)
                .scaleY(0.96f)
                .setDuration(80)
                .withEndAction {
                    it.animate()
                        .scaleX(1f)
                        .scaleY(1f)
                        .setDuration(120)
                        .withEndAction {
                            action()
                        }
                        .start()
                }
                .start()
        }
    }

    private fun animarEntrada() {
        if (animacionesEjecutadas) return
        animacionesEjecutadas = true

        val views = listOf(
            findViewById<View>(R.id.headerDetail),
            findViewById<View>(R.id.cardPatientInfo),
            findViewById<View>(R.id.txtSummaryTitle),
            findViewById<View>(R.id.cardSummary),
            findViewById<View>(R.id.cardAssignActivity),
            findViewById<View>(R.id.cardAppointment),
            findViewById<View>(R.id.cardDangerZone)
        )

        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 45f

            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 80L)
                .setDuration(430)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }
    }
}