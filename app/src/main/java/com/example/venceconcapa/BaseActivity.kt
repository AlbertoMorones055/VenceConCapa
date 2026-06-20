package com.example.venceconcapa

import android.content.Intent
import android.os.Bundle
import android.view.animation.AlphaAnimation
import android.view.animation.Animation
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import com.google.android.material.navigation.NavigationView

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.EditText
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

open class BaseActivity : AppCompatActivity() {
    protected lateinit var prefs: AppPrefs
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = AppPrefs(this)
    }
    inline fun <reified T> openActivity(vararg extras: Pair<String, Any>) {
        val intent = Intent(this, T::class.java)
        extras.forEach { (k, v) ->
            when (v) {
                is String -> intent.putExtra(k, v)
                is Int -> intent.putExtra(k, v)
                is Boolean -> intent.putExtra(k, v)
            }
        }
        startActivity(intent)
    }

    fun setupDatePicker(editText: EditText) {
        editText.isFocusable = false
        editText.isClickable = true

        editText.setOnClickListener {
            val calendar = Calendar.getInstance()

            val year = calendar.get(Calendar.YEAR)
            val month = calendar.get(Calendar.MONTH)
            val day = calendar.get(Calendar.DAY_OF_MONTH)

            val datePicker = DatePickerDialog(
                this,
                { _, selectedYear, selectedMonth, selectedDay ->
                    val selectedDate = Calendar.getInstance()
                    selectedDate.set(selectedYear, selectedMonth, selectedDay)

                    val formato = SimpleDateFormat(
                        "d 'de' MMMM 'de' yyyy",
                        Locale("es", "MX")
                    )

                    editText.setText(formato.format(selectedDate.time))
                },
                year,
                month,
                day
            )

            datePicker.show()
        }
    }

    fun setupTimePicker(editText: EditText) {
        editText.isFocusable = false
        editText.isClickable = true

        editText.setOnClickListener {
            val calendar = Calendar.getInstance()

            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            val timePicker = TimePickerDialog(
                this,
                { _, selectedHour, selectedMinute ->
                    val selectedTime = Calendar.getInstance()
                    selectedTime.set(Calendar.HOUR_OF_DAY, selectedHour)
                    selectedTime.set(Calendar.MINUTE, selectedMinute)

                    val formato = SimpleDateFormat(
                        "hh:mm a",
                        Locale("es", "MX")
                    )

                    editText.setText(formato.format(selectedTime.time))
                },
                hour,
                minute,
                false
            )

            timePicker.show()
        }
    }
    fun toast(msg: String) = Toast.makeText(this, msg, Toast.LENGTH_SHORT).show()
    fun setupPatientDrawer() {
        val drawer = findViewById<DrawerLayout?>(R.id.drawerLayout)
        val nav = findViewById<NavigationView?>(R.id.navigationView)
        findViewById<TextView?>(R.id.btnOpenDrawer)?.setOnClickListener { drawer?.openDrawer(GravityCompat.START) }
        nav?.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_patient_home -> openActivity<PatientHomeActivity>()
                R.id.nav_patient_activities -> openActivity<PatientActivitiesActivity>()
                R.id.nav_patient_map -> openActivity<MapChooserActivity>()
                R.id.nav_patient_appointments -> openActivity<AppointmentsActivity>()
                R.id.nav_patient_alert -> openActivity<AlertActivity>()
                R.id.nav_patient_logout -> { prefs.clear(); openActivity<WelcomeActivity>(); finishAffinity() }
            }
            drawer?.closeDrawer(GravityCompat.START); true
        }
    }
    fun setupAdminDrawer() {
        val drawer = findViewById<DrawerLayout?>(R.id.drawerLayout)
        val nav = findViewById<NavigationView?>(R.id.navigationView)
        findViewById<TextView?>(R.id.btnOpenDrawer)?.setOnClickListener { drawer?.openDrawer(GravityCompat.START) }
        nav?.setNavigationItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_admin_home -> openActivity<AdminHomeActivity>()
                R.id.nav_admin_patients -> openActivity<AdminPatientsActivity>()
                R.id.nav_admin_logout -> { prefs.clear(); openActivity<WelcomeActivity>(); finishAffinity() }
            }
            drawer?.closeDrawer(GravityCompat.START); true
        }
    }
    fun animateProgress(progressBar: ProgressBar, target: Int) {
        progressBar.progress = 0
        progressBar.postDelayed({ progressBar.progress = target }, 250)
    }
    fun pulse(view: android.view.View) {
        val anim = AlphaAnimation(0.65f, 1f).apply {
            duration = 750
            repeatMode = Animation.REVERSE
            repeatCount = Animation.INFINITE
        }
        view.startAnimation(anim)
    }
}
