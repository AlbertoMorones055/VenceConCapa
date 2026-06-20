package com.example.venceconcapa

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView

class AdminPatientsActivity : BaseActivity() {

    private lateinit var inputPatientSearch: EditText
    private lateinit var listPatients: LinearLayout
    private lateinit var txtEmptyPatients: TextView
    private lateinit var txtResultsLabel: TextView
    private lateinit var txtTotalPatients: TextView
    private lateinit var txtActivePatients: TextView
    private lateinit var txtInactivePatients: TextView

    private var allPatients: List<Patient> = emptyList()
    private var animacionesEjecutadas = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_patients)

        inicializarVistas()
        configurarBotones()
        configurarBuscador()
        cargarPacientesDesdeFirebase()
        animarEntrada()
    }

    override fun onResume() {
        super.onResume()
        cargarPacientesDesdeFirebase()
    }

    private fun inicializarVistas() {
        inputPatientSearch = findViewById(R.id.inputPatientSearch)
        listPatients = findViewById(R.id.listPatients)
        txtEmptyPatients = findViewById(R.id.txtEmptyPatients)
        txtResultsLabel = findViewById(R.id.txtResultsLabel)

        txtTotalPatients = findViewById(R.id.txtTotalPatients)
        txtActivePatients = findViewById(R.id.txtActivePatients)
        txtInactivePatients = findViewById(R.id.txtInactivePatients)
    }

    private fun configurarBotones() {
        findViewById<View>(R.id.btnBack).setOnClickListener {
            finish()
        }

        setupButtonAnimation(findViewById(R.id.btnNewPatient)) {
            openActivity<AdminCreatePatientActivity>()
        }

        setupButtonAnimation(findViewById(R.id.btnSearchPatient)) {
            render(inputPatientSearch.text.toString())
        }
    }

    private fun configurarBuscador() {
        inputPatientSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?,
                start: Int,
                count: Int,
                after: Int
            ) {
            }

            override fun onTextChanged(
                s: CharSequence?,
                start: Int,
                before: Int,
                count: Int
            ) {
                render(s?.toString() ?: "")
            }

            override fun afterTextChanged(s: Editable?) {
            }
        })
    }

    private fun cargarPacientesDesdeFirebase() {
        txtResultsLabel.text = "Cargando pacientes..."
        txtEmptyPatients.visibility = View.GONE

        FirebaseDataManager.getAllPatients(
            context = this
        ) { patients ->
            allPatients = patients

            cargarEstadisticas()
            render(inputPatientSearch.text.toString())
        }
    }

    private fun cargarEstadisticas() {
        val total = allPatients.size
        val activos = allPatients.count { it.active }
        val dadosDeBaja = allPatients.count { !it.active }

        txtTotalPatients.text = total.toString()
        txtActivePatients.text = activos.toString()
        txtInactivePatients.text = dadosDeBaja.toString()
    }

    private fun render(query: String) {
        val pacientes = obtenerPacientesFiltrados(query)

        listPatients.removeAllViews()

        txtResultsLabel.text = when {
            query.isBlank() -> "Pacientes registrados"
            pacientes.size == 1 -> "1 resultado encontrado"
            else -> "${pacientes.size} resultados encontrados"
        }

        if (pacientes.isEmpty()) {
            txtEmptyPatients.visibility = View.VISIBLE
            return
        } else {
            txtEmptyPatients.visibility = View.GONE
        }

        pacientes.forEachIndexed { index, patient ->
            val item = LayoutInflater.from(this)
                .inflate(R.layout.item_patient, listPatients, false)

            val center = MockRepository.getCenterById(patient.centerId)

            val txtPatientName = item.findViewById<TextView>(R.id.txtPatientName)
            val txtPatientInfo = item.findViewById<TextView>(R.id.txtPatientInfo)
            val txtPatientCenter = item.findViewById<TextView>(R.id.txtPatientCenter)
            val txtPatientStatusBadge =
                item.findViewById<TextView>(R.id.txtPatientStatusBadge)

            txtPatientName.text = patient.fullName

            txtPatientInfo.text = """
                Código: ${patient.code}
                Edad: ${patient.age} años
            """.trimIndent()

            txtPatientCenter.text = center?.let {
                "Centro: ${it.name} - ${it.municipality}"
            } ?: "Centro: Sin centro asignado"

            if (patient.active) {
                txtPatientStatusBadge.text = "Activo"
                txtPatientStatusBadge.setTextColor(
                    resources.getColor(R.color.success_green, theme)
                )
            } else {
                txtPatientStatusBadge.text = "Dado de baja"
                txtPatientStatusBadge.setTextColor(
                    resources.getColor(R.color.accent_gold, theme)
                )
            }

            setupButtonAnimation(item.findViewById(R.id.btnOpenPatient)) {
                MockRepository.saveOrUpdatePatient(patient)

                openActivity<AdminPatientDetailActivity>(
                    "patientId" to patient.id
                )
            }

            item.alpha = 0f
            item.translationY = 35f

            item.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 55L)
                .setDuration(330)
                .setInterpolator(DecelerateInterpolator())
                .start()

            listPatients.addView(item)
        }
    }

    private fun obtenerPacientesFiltrados(query: String): List<Patient> {
        val cleanQuery = query.trim()

        if (cleanQuery.isBlank()) {
            return allPatients
        }

        return allPatients.filter { patient ->
            val center = MockRepository.getCenterById(patient.centerId)

            val status = if (patient.active) {
                "activo"
            } else {
                "dado de baja inactivo baja"
            }

            patient.fullName.contains(cleanQuery, ignoreCase = true) ||
                    patient.code.contains(cleanQuery, ignoreCase = true) ||
                    patient.age.toString().contains(cleanQuery, ignoreCase = true) ||
                    patient.id.toString() == cleanQuery ||
                    status.contains(cleanQuery, ignoreCase = true) ||
                    center?.name?.contains(cleanQuery, ignoreCase = true) == true ||
                    center?.municipality?.contains(cleanQuery, ignoreCase = true) == true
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
            findViewById<View>(R.id.headerPatients),
            findViewById<View>(R.id.cardPatientsHero),
            findViewById<View>(R.id.statsContainerPatients),
            findViewById<View>(R.id.cardSearchPatients),
            findViewById<View>(R.id.txtResultsLabel)
        )

        views.forEachIndexed { index, view ->
            view.alpha = 0f
            view.translationY = 45f

            view.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(index * 90L)
                .setDuration(430)
                .setInterpolator(DecelerateInterpolator())
                .start()
        }

        val icon = findViewById<TextView>(R.id.txtPatientsIcon)

        icon.scaleX = 0.75f
        icon.scaleY = 0.75f
        icon.alpha = 0f

        icon.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(220)
            .setDuration(450)
            .start()
    }
}