package com.example.venceconcapa

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object MockRepository {

    private val admin = Admin(
        1,
        "ADMIN-CAPA-ZAPII-001",
        "admin",
        "Administrador CAPA Zapopan II"
    )

    /*
     * Ya no hay pacientes de prueba guardados localmente.
     * Los pacientes nuevos se crean desde el administrador
     * y también se guardan en Firebase.
     */
    private val patients = mutableListOf<Patient>()

    private val profiles = mutableMapOf<Int, PatientProfile>()

    private val streaks = mutableMapOf<Int, Streak>()

    private val accountStartDates = mutableMapOf<Int, String>()

    private val activeStreakDates = mutableMapOf<Int, MutableSet<String>>()

    private val appointments = mutableListOf<Appointment>()

    private val activities = mutableListOf<ActivityTask>()

    private val centers = mutableListOf(
        CapaCenter(
            id = 1,
            name = "CAPA Zapopan II",
            municipality = "Zapopan",
            address = "Chapalita Inn, Exitmex, 45010 Zapopan, Jal."
        ),
        CapaCenter(
            id = 2,
            name = "CAPA Zapopan 1",
            municipality = "Zapopan",
            address = "Jardines de las Begonias 1254, Jardines del Vergel, 45130 Zapopan, Jal."
        ),
        CapaCenter(
            id = 3,
            name = "CAPA Coyula",
            municipality = "Coyula",
            address = "Prado de los Abedules 1745, Rancho de La Cruz, Coyula, 45410 Coyula, Jal."
        ),
        CapaCenter(
            id = 4,
            name = "CAPA Tonalá",
            municipality = "Tonalá",
            address = "C. Manzano Sur 130, Lomas del Camichin, 45417 Tonalá, Jal."
        )
    )

    private fun todayKey(): String {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale("es", "MX"))
        return format.format(Date())
    }

    private fun daysSince(startDate: String): Int {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale("es", "MX"))

        val start = format.parse(startDate) ?: Date()
        val today = format.parse(todayKey()) ?: Date()

        val diff = today.time - start.time
        val days = (diff / (1000 * 60 * 60 * 24)).toInt()

        return days.coerceAtLeast(0) + 1
    }

    private fun getCurrentWeekKeys(): List<String> {
        val format = SimpleDateFormat("yyyy-MM-dd", Locale("es", "MX"))
        val calendar = Calendar.getInstance()

        val currentDay = calendar.get(Calendar.DAY_OF_WEEK)

        val daysFromMonday = when (currentDay) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }

        calendar.add(Calendar.DAY_OF_MONTH, -daysFromMonday)

        val weekKeys = mutableListOf<String>()

        repeat(7) {
            weekKeys.add(format.format(calendar.time))
            calendar.add(Calendar.DAY_OF_MONTH, 1)
        }

        return weekKeys
    }

    private fun generatePatientId(): Int {
        var id = (System.currentTimeMillis() % 1_000_000_000).toInt()

        while (patients.any { it.id == id }) {
            id++
        }

        return id
    }

    fun getCenters(): List<CapaCenter> {
        return centers
    }

    fun getCenterById(centerId: Int): CapaCenter? {
        return centers.firstOrNull { it.id == centerId }
    }

    fun activateDailyStreak(patientId: Int) {
        val today = todayKey()

        val dates = activeStreakDates.getOrPut(patientId) {
            mutableSetOf()
        }

        dates.add(today)

        val streak = streaks.getOrPut(patientId) {
            Streak(patientId, 0, 0)
        }

        streak.activeDays = dates.size
    }

    fun hasActiveStreakToday(patientId: Int): Boolean {
        val today = todayKey()
        return activeStreakDates[patientId]?.contains(today) == true
    }

    fun getStreakMessage(patientId: Int): String {
        return if (hasActiveStreakToday(patientId)) {
            "✅ Racha activada hoy. ¡Buen trabajo!"
        } else {
            "Haz tus actividades para activar tu racha de hoy."
        }
    }

    fun getCompletedWeekDays(patientId: Int): List<Boolean> {
        val activeDates = activeStreakDates[patientId] ?: emptySet<String>()
        val weekKeys = getCurrentWeekKeys()

        return weekKeys.map { date ->
            activeDates.contains(date)
        }
    }

    fun getWeeklyProgress(patientId: Int): Int {
        val completedDays = getCompletedWeekDays(patientId).count { it }
        return (completedDays * 100) / 7
    }

    fun saveOrUpdatePatient(patient: Patient) {
        val index = patients.indexOfFirst { it.id == patient.id }

        if (index >= 0) {
            patients[index] = patient
        } else {
            patients.add(patient)
        }

        streaks.getOrPut(patient.id) {
            Streak(patient.id, 0, 0)
        }

        accountStartDates.getOrPut(patient.id) {
            todayKey()
        }
    }

    fun validatePatient(code: String): Patient? {
        return patients.firstOrNull {
            it.code.equals(code.trim(), ignoreCase = true) && it.active
        }
    }

    fun validateAdmin(code: String): Admin? {
        return if (admin.code.equals(code.trim(), ignoreCase = true)) {
            admin
        } else {
            null
        }
    }

    fun getAdmin(): Admin {
        return admin
    }

    fun getPatient(id: Int): Patient? {
        return patients.firstOrNull { it.id == id }
    }

    fun searchPatients(query: String): List<Patient> {
        return if (query.isBlank()) {
            patients
        } else {
            patients.filter {
                it.fullName.contains(query, ignoreCase = true) ||
                        it.code.contains(query, ignoreCase = true) ||
                        it.id.toString() == query
            }
        }
    }

    fun addPatient(name: String, age: Int, centerId: Int): Patient {
        val id = generatePatientId()

        val center = getCenterById(centerId)

        val prefix = when (centerId) {
            1 -> "PAC-ZAPII"
            2 -> "PAC-ZAP1"
            3 -> "PAC-COY"
            4 -> "PAC-TON"
            else -> "PAC-CAPA"
        }

        val patient = Patient(
            id = id,
            code = "$prefix-$id",
            fullName = name,
            age = age,
            centerId = center?.id ?: 1,
            active = true
        )

        patients.add(patient)
        streaks[id] = Streak(id, 0, 0)
        accountStartDates[id] = todayKey()

        return patient
    }

    fun saveProfile(profile: PatientProfile) {
        profiles[profile.patientId] = profile
    }

    fun getProfile(patientId: Int): PatientProfile? {
        return profiles[patientId]
    }

    fun hasProfile(patientId: Int): Boolean {
        return profiles.containsKey(patientId)
    }

    fun getStreak(patientId: Int): Streak {
        val streak = streaks.getOrPut(patientId) {
            Streak(patientId, 0, 0)
        }

        val startDate = accountStartDates.getOrPut(patientId) {
            todayKey()
        }

        streak.freeDays = daysSince(startDate)
        streak.activeDays = activeStreakDates[patientId]?.size ?: 0

        return streak
    }

    fun addAppointment(
        patientId: Int,
        date: String,
        time: String,
        responsible: String
    ) {
        val id = (appointments.maxOfOrNull { it.id } ?: 0) + 1

        val patient = getPatient(patientId)
        val center = getCenterById(patient?.centerId ?: 1)

        val location = center?.let {
            "${it.name}, ${it.municipality}, Jalisco"
        } ?: "Centro CAPA"

        val appointment = Appointment(
            id = id,
            patientId = patientId,
            date = date,
            time = time,
            location = location,
            responsible = responsible,
            status = "Pendiente"
        )

        appointments.add(appointment)
    }

    fun getAppointments(patientId: Int): List<Appointment> {
        return appointments.filter { it.patientId == patientId }
    }

    fun getAppointment(patientId: Int): Appointment? {
        return appointments
            .filter { it.patientId == patientId }
            .lastOrNull()
    }

    fun countAppointmentsByDate(date: String): Int {
        return appointments.count {
            it.date.equals(date, ignoreCase = true)
        }
    }

    fun getActivities(patientId: Int): List<ActivityTask> {
        return activities.filter { it.patientId == patientId }
    }

    fun getActivityById(activityId: Int): ActivityTask? {
        return activities.firstOrNull { it.id == activityId }
    }

    fun addActivity(
        patientId: Int,
        title: String,
        description: String,
        dueDate: String,
        responseType: String
    ) {
        val id = (activities.maxOfOrNull { it.id } ?: 0) + 1

        val newActivity = ActivityTask(
            id = id,
            patientId = patientId,
            title = title,
            description = description,
            dueDate = dueDate,
            responseType = responseType,
            completed = false
        )

        activities.add(newActivity)
    }

    fun addActivity(
        patientId: Int,
        title: String,
        description: String
    ) {
        addActivity(
            patientId = patientId,
            title = title,
            description = description,
            dueDate = "Antes de tu próxima cita",
            responseType = "texto"
        )
    }

    fun completeActivity(activityId: Int) {
        val activity = activities.find { it.id == activityId }

        if (activity != null) {
            activity.completed = true
            activateDailyStreak(activity.patientId)
        }
    }

    fun deactivatePatient(patientId: Int): Boolean {
        val patient = patients.firstOrNull { it.id == patientId }

        return if (patient != null) {
            patient.active = false
            true
        } else {
            false
        }
    }

    fun reactivatePatient(patientId: Int): Boolean {
        val patient = patients.firstOrNull { it.id == patientId }

        return if (patient != null) {
            patient.active = true
            true
        } else {
            false
        }
    }

    fun capaCenters(): List<PlaceItem> {
        return centers.map { center ->
            PlaceItem(
                center.name,
                "Municipio: ${center.municipality}, Jalisco\nDirección: ${center.address}",
                20.67,
                -103.35
            )
        }
    }

    fun distractionPlaces(): List<PlaceItem> {
        return listOf(
            PlaceItem(
                "Parque cercano",
                "Actividad sugerida: caminar 10 minutos y respirar.",
                20.67,
                -103.35
            ),
            PlaceItem(
                "Biblioteca / espacio tranquilo",
                "Actividad sugerida: leer, escribir o tomar un descanso.",
                20.68,
                -103.36
            ),
            PlaceItem(
                "Cafetería tranquila",
                "Actividad sugerida: cambiar de ambiente y escribir una reflexión.",
                20.69,
                -103.37
            )
        )
    }
}