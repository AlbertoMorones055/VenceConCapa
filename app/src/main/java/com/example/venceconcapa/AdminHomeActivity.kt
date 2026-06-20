package com.example.venceconcapa

import android.animation.ValueAnimator
import android.os.Bundle
import android.view.View
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.TextView
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AdminHomeActivity : BaseActivity() {

    private lateinit var txtTotalPacientes: TextView
    private lateinit var txtCitasHoy: TextView
    private lateinit var txtTotalCenters: TextView

    private var animacionesEjecutadas = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin_home)

        setupAdminDrawer()

        txtTotalPacientes = findViewById(R.id.txtTotalPacientes)
        txtCitasHoy = findViewById(R.id.txtCitasHoy)
        txtTotalCenters = findViewById(R.id.txtTotalCenters)

        configurarBotones()
        animarEntrada()
        cargarEstadisticas()
    }

    override fun onResume() {
        super.onResume()
        cargarEstadisticas()
    }

    private fun cargarEstadisticas() {
        val fechaHoy = obtenerFechaHoyFormatoApp()

        val citasHoy = MockRepository.countAppointmentsByDate(fechaHoy)
        val totalCenters = MockRepository.getCenters().size

        txtTotalPacientes.text = "..."
        animarNumero(txtCitasHoy, citasHoy)

        txtTotalCenters.text = when (totalCenters) {
            1 -> "1 centro disponible"
            else -> "$totalCenters centros disponibles"
        }

        FirebaseDataManager.getPatientStats(
            context = this
        ) { _, active, _ ->
            animarNumero(txtTotalPacientes, active)

            animarPulso(findViewById(R.id.cardTotalPatients))
            animarPulso(findViewById(R.id.cardCitasHoy))
            animarPulso(findViewById(R.id.cardCenters))
        }
    }

    private fun configurarBotones() {
        setupButtonAnimation(findViewById(R.id.btnCreatePatient)) {
            openActivity<AdminCreatePatientActivity>()
        }

        setupButtonAnimation(findViewById(R.id.btnSearch)) {
            openActivity<AdminPatientsActivity>()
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
            findViewById<View>(R.id.headerAdmin),
            findViewById<View>(R.id.cardAdminHero),
            findViewById<View>(R.id.txtStatsTitle),
            findViewById<View>(R.id.statsContainer),
            findViewById<View>(R.id.cardCenters),
            findViewById<View>(R.id.txtActionsTitle),
            findViewById<View>(R.id.actionsContainer)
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

        val adminIcon = findViewById<TextView>(R.id.txtAdminIcon)

        adminIcon.scaleX = 0.6f
        adminIcon.scaleY = 0.6f
        adminIcon.alpha = 0f

        adminIcon.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setStartDelay(250)
            .setDuration(550)
            .setInterpolator(OvershootInterpolator())
            .start()
    }

    private fun animarNumero(textView: TextView, numeroFinal: Int) {
        val numeroActual = textView.text.toString().toIntOrNull() ?: 0

        val animator = ValueAnimator.ofInt(numeroActual, numeroFinal)

        animator.duration = 650
        animator.interpolator = DecelerateInterpolator()

        animator.addUpdateListener { animation ->
            textView.text = animation.animatedValue.toString()
        }

        animator.start()
    }

    private fun animarPulso(view: View) {
        view.animate()
            .scaleX(1.02f)
            .scaleY(1.02f)
            .setDuration(120)
            .withEndAction {
                view.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(160)
                    .start()
            }
            .start()
    }

    private fun obtenerFechaHoyFormatoApp(): String {
        val formato = SimpleDateFormat(
            "d 'de' MMMM 'de' yyyy",
            Locale("es", "MX")
        )

        return formato.format(Date())
    }
}