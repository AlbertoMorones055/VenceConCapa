package com.example.venceconcapa

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import java.util.Calendar
import kotlin.math.min
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class PatientHomeActivity : BaseActivity() {

    private var animationsDone = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_home)

        setupPatientDrawer()

        cargarFotoPaciente()
        cargarDatosInicio()
        configurarBotones()
        animarEntrada()
    }

    override fun onResume() {
        super.onResume()

        cargarFotoPaciente()
        cargarDatosInicio()
    }

    private fun cargarDatosInicio() {
        val patient = MockRepository.getPatient(prefs.id())
        val streak = MockRepository.getStreak(prefs.id())

        findViewById<TextView>(R.id.txtGreeting).text =
            "Hola, ${patient?.fullName?.split(" ")?.firstOrNull() ?: "paciente"}"

        findViewById<TextView>(R.id.txtFreeDays).text =
            "${streak.freeDays} días libre"

        findViewById<TextView>(R.id.txtActiveDays).text =
            "${streak.activeDays} días de racha activa"

        findViewById<TextView>(R.id.txtStreakNotice).text =
            MockRepository.getStreakMessage(prefs.id())

        findViewById<TextView>(R.id.txtDailyPhrase).text =
            obtenerFraseDelDia()

        actualizarResumenHoy()
        actualizarSemanaYProgreso()
        actualizarEfectoRacha()
        actualizarIconoFuego()


        pulse(findViewById(R.id.btnAlert))
    }

    private fun actualizarIconoFuego() {
        val txtFire = findViewById<TextView>(R.id.txtFire)

        val rachaActivaHoy = MockRepository.hasActiveStreakToday(prefs.id())

        if (rachaActivaHoy) {
            txtFire.text = "🔥"
            txtFire.alpha = 1f
            txtFire.scaleX = 1f
            txtFire.scaleY = 1f

            pulse(txtFire)
        } else {
            txtFire.text = "🔥"
            txtFire.alpha = 0.25f
            txtFire.scaleX = 0.90f
            txtFire.scaleY = 0.90f
        }
    }

    private fun actualizarResumenHoy() {
        val actividadesPendientes = MockRepository
            .getActivities(prefs.id())
            .count { !it.completed }

        val cita = MockRepository.getAppointment(prefs.id())

        findViewById<TextView>(R.id.txtPendingActivitiesHome).text =
            when (actividadesPendientes) {
                0 -> "Sin pendientes"
                1 -> "1 pendiente"
                else -> "$actividadesPendientes pendientes"
            }

        findViewById<TextView>(R.id.txtNextAppointmentHome).text =
            if (cita != null) {
                "${cita.date}\n${cita.time}"
            } else {
                "Sin cita"
            }
    }

    private fun actualizarSemanaYProgreso() {
        val completedDays = MockRepository.getCompletedWeekDays(prefs.id())

        val dayViews = listOf<TextView>(
            findViewById(R.id.day1),
            findViewById(R.id.day2),
            findViewById(R.id.day3),
            findViewById(R.id.day4),
            findViewById(R.id.day5),
            findViewById(R.id.day6),
            findViewById(R.id.day7)
        )

        val dayLabels = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
        val todayIndex = obtenerIndiceDiaActual()

        dayViews.forEachIndexed { index, textView ->
            val completed = completedDays[index]

            textView.text = if (completed) {
                "✓\n${dayLabels[index]}"
            } else {
                "•\n${dayLabels[index]}"
            }

            val color = when {
                completed -> R.color.card_white
                index == todayIndex -> R.color.accent_gold
                else -> R.color.text_secondary
            }

            textView.setTextColor(resources.getColor(color, theme))
        }

        val weeklyProgress = MockRepository.getWeeklyProgress(prefs.id())

        animateProgress(
            findViewById<ProgressBar>(R.id.progressStreak),
            weeklyProgress
        )
    }
    private fun actualizarEfectoRacha() {
        val txtFire = findViewById<TextView>(R.id.txtFire)
        val txtCelebration = findViewById<TextView>(R.id.txtStreakCelebration)
        val cardStreak = findViewById<View>(R.id.cardStreak)

        val rachaActivaHoy = MockRepository.hasActiveStreakToday(prefs.id())

        if (rachaActivaHoy) {
            txtFire.text = "🔥"
            txtFire.alpha = 1f
            txtFire.scaleX = 1f
            txtFire.scaleY = 1f

            if (!celebracionMostradaHoy()) {
                mostrarAnimacionRacha(cardStreak, txtFire, txtCelebration)
                marcarCelebracionMostrada()
            } else {
                txtCelebration.visibility = View.VISIBLE
                txtCelebration.alpha = 1f
            }

        } else {
            txtFire.text = "🔥"
            txtFire.alpha = 0.25f
            txtFire.scaleX = 0.90f
            txtFire.scaleY = 0.90f

            txtCelebration.visibility = View.GONE
        }
    }

    private fun mostrarAnimacionRacha(
        cardStreak: View,
        txtFire: TextView,
        txtCelebration: TextView
    ) {
        txtCelebration.visibility = View.VISIBLE
        txtCelebration.alpha = 0f
        txtCelebration.translationY = -25f
        txtCelebration.scaleX = 0.85f
        txtCelebration.scaleY = 0.85f

        txtFire.animate()
            .scaleX(1.45f)
            .scaleY(1.45f)
            .rotationBy(12f)
            .setDuration(180)
            .withEndAction {
                txtFire.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .rotation(0f)
                    .setDuration(220)
                    .start()
            }
            .start()

        cardStreak.animate()
            .scaleX(1.03f)
            .scaleY(1.03f)
            .setDuration(180)
            .withEndAction {
                cardStreak.animate()
                    .scaleX(1f)
                    .scaleY(1f)
                    .setDuration(220)
                    .start()
            }
            .start()

        txtCelebration.animate()
            .alpha(1f)
            .translationY(0f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(450)
            .start()
    }

    private fun celebracionMostradaHoy(): Boolean {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale("es", "MX")).format(Date())

        return getSharedPreferences("streak_animation", MODE_PRIVATE)
            .getBoolean("celebration_${prefs.id()}_$today", false)
    }

    private fun marcarCelebracionMostrada() {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale("es", "MX")).format(Date())

        getSharedPreferences("streak_animation", MODE_PRIVATE)
            .edit()
            .putBoolean("celebration_${prefs.id()}_$today", true)
            .apply()
    }

    private fun obtenerIndiceDiaActual(): Int {
        val calendar = Calendar.getInstance()

        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    private fun cargarFotoPaciente() {
        val imgPatientPhoto = findViewById<ImageView>(R.id.imgPatientPhoto)

        val savedUri = getSharedPreferences("profile_photos", MODE_PRIVATE)
            .getString("photo_patient_${prefs.id()}", null)

        if (savedUri != null) {
            imgPatientPhoto.setImageURI(Uri.parse(savedUri))
        } else {
            imgPatientPhoto.setImageResource(R.drawable.logo_venceconcapa)
        }
    }

    private fun configurarBotones() {
        setupButtonAnimation(findViewById(R.id.btnAlert)) {
            openActivity<AlertActivity>()
        }

        setupButtonAnimation(findViewById(R.id.btnActivities)) {
            openActivity<PatientActivitiesActivity>()
        }

        setupButtonAnimation(findViewById(R.id.btnCita)) {
            openActivity<AppointmentsActivity>()
        }

        setupButtonAnimation(findViewById(R.id.btnMap)) {
            openActivity<MapChooserActivity>()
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
                        .setDuration(100)
                        .withEndAction {
                            action()
                        }
                        .start()
                }
                .start()
        }
    }

    private fun animarEntrada() {
        if (animationsDone) return
        animationsDone = true

        val views = listOf(
            findViewById<View>(R.id.headerHome),
            findViewById<View>(R.id.cardStreak),
            findViewById<View>(R.id.cardToday),
            findViewById<View>(R.id.cardPhrase),
            findViewById<View>(R.id.btnAlert),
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
                .start()
        }
    }

    private fun obtenerFraseDelDia(): String {
        val frases = listOf(
            "Hoy no necesitas ganar toda la semana. Solo gana este momento.",
            "Cada actividad completada es una prueba de que sigues avanzando.",
            "Respira. Estás construyendo una versión más fuerte de ti.",
            "Tu proceso vale la pena, incluso en los días difíciles.",
            "No estás solo. Hoy puedes elegir cuidarte.",
            "Un paso pequeño también cuenta como avance.",
            "Recuerda por qué empezaste. Ese motivo sigue siendo importante."
        )

        val dia = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)
        return frases[dia % frases.size]
    }
}