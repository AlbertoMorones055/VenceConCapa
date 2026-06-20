package com.example.venceconcapa

import android.os.Bundle
import android.widget.TextView

class AppointmentsActivity : BaseActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_appointments)

        val appt = MockRepository.getAppointment(prefs.id())

        findViewById<TextView>(R.id.txtDate).text =
            appt?.date ?: "Sin cita programada"

        findViewById<TextView>(R.id.txtTime).text =
            appt?.time ?: "--"

        findViewById<TextView>(R.id.txtPlace).text =
            appt?.location ?: "CAPA Zapopan II"

        findViewById<TextView>(R.id.txtStatus).text =
            appt?.status ?: "Pendiente"
    }
}