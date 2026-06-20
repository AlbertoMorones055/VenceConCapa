package com.example.venceconcapa

import android.os.Bundle
import android.widget.EditText
import android.widget.TextView
import java.util.Calendar

class AlertActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_alert)

        cargarObjetivoPaciente()
        cargarFraseYActividadDelDia()

        findViewById<android.view.View>(R.id.btnCompleteAlert).setOnClickListener {
            val text = findViewById<EditText>(R.id.inputAlertReflection).text.toString().trim()

            if (text.length < 10) {
                toast("Escribe una reflexión breve antes de continuar")
            } else {
                toast("Actividad registrada. Respira, vas avanzando.")
                finish()
            }
        }

        findViewById<android.view.View>(R.id.btnFindPlace).setOnClickListener {
            openActivity<MapChooserActivity>("mode" to "places")
        }
    }

    private fun cargarObjetivoPaciente() {
        findViewById<TextView>(R.id.txtObjective).text = prefs.objective()
    }

    private fun cargarFraseYActividadDelDia() {
        val txtFraseApoyo = findViewById<TextView>(R.id.txtFraseApoyo)
        val txtActividadInmediata = findViewById<TextView>(R.id.txtActividadInmediata)

        val frases = resources.getStringArray(R.array.frases_apoyo)
        val actividades = resources.getStringArray(R.array.actividades_inmediatas)

        val diaDelAnio = Calendar.getInstance().get(Calendar.DAY_OF_YEAR)

        val fraseDelDia = frases[diaDelAnio % frases.size]
        val actividadDelDia = actividades[diaDelAnio % actividades.size]

        txtFraseApoyo.text = fraseDelDia
        txtActividadInmediata.text = actividadDelDia
    }
}