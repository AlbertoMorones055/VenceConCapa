package com.example.venceconcapa

import android.content.Context
import android.util.Log
import android.widget.Toast
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object FirebaseDataManager {

    fun savePatientProfile(
        context: Context,
        patientId: Int,
        addiction: String,
        reason: String,
        objective: String,
        riskStartTime: String,
        riskEndTime: String,
        riskHours: String
    ) {
        val db = FirebaseFirestore.getInstance()

        val profileData = hashMapOf<String, Any>(
            "patientId" to patientId,
            "addiction" to addiction,
            "reason" to reason,
            "objective" to objective,
            "riskStartTime" to riskStartTime,
            "riskEndTime" to riskEndTime,
            "riskHours" to riskHours,
            "profileCompleted" to true,
            "updatedAt" to FieldValue.serverTimestamp()
        )

        db.collection("profiles")
            .document(patientId.toString())
            .set(profileData)
            .addOnSuccessListener {
                Log.d("FIREBASE_DEBUG", "Perfil guardado en Firestore")

                saveRiskNotifications(
                    context = context,
                    patientId = patientId,
                    riskStartTime = riskStartTime,
                    riskEndTime = riskEndTime
                )
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al guardar perfil", error)

                Toast.makeText(
                    context,
                    "Error al guardar perfil: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    fun getAllPatients(
        context: Context,
        onResult: (List<Patient>) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()

        db.collection("patients")
            .get()
            .addOnSuccessListener { snapshot ->
                val patients = snapshot.documents.mapNotNull { document ->
                    val patientId = (
                            document.getLong("patientId")
                                ?: document.id.toLongOrNull()
                                ?: return@mapNotNull null
                            ).toInt()

                    val code = document.getString("code") ?: return@mapNotNull null
                    val fullName = document.getString("fullName") ?: "Sin nombre"
                    val age = (document.getLong("age") ?: 0L).toInt()
                    val centerId = (document.getLong("centerId") ?: 1L).toInt()
                    val active = document.getBoolean("active") ?: true

                    Patient(
                        id = patientId,
                        code = code,
                        fullName = fullName,
                        age = age,
                        centerId = centerId,
                        active = active
                    )
                }.sortedBy { it.fullName }

                patients.forEach { patient ->
                    MockRepository.saveOrUpdatePatient(patient)
                }

                Log.d(
                    "FIREBASE_DEBUG",
                    "Pacientes cargados desde Firebase: ${patients.size}"
                )

                onResult(patients)
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al cargar pacientes", error)

                Toast.makeText(
                    context,
                    "Error al cargar pacientes: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()

                onResult(emptyList())
            }
    }

    fun validatePatientByCode(
        context: Context,
        code: String,
        onResult: (Patient?) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()
        val cleanCode = code.trim().uppercase(Locale.getDefault())

        db.collection("patients")
            .whereEqualTo("code", cleanCode)
            .whereEqualTo("active", true)
            .limit(1)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    Log.d(
                        "FIREBASE_DEBUG",
                        "Paciente no encontrado en Firebase: $cleanCode"
                    )

                    onResult(null)
                    return@addOnSuccessListener
                }

                val document = snapshot.documents.first()

                val patientId = (
                        document.getLong("patientId")
                            ?: document.id.toLongOrNull()
                            ?: -1L
                        ).toInt()

                val patient = Patient(
                    id = patientId,
                    code = document.getString("code") ?: cleanCode,
                    fullName = document.getString("fullName") ?: "",
                    age = (document.getLong("age") ?: 0L).toInt(),
                    centerId = (document.getLong("centerId") ?: 1L).toInt(),
                    active = document.getBoolean("active") ?: true
                )

                Log.d(
                    "FIREBASE_DEBUG",
                    "Paciente encontrado en Firebase: ${patient.code}"
                )

                onResult(patient)
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error buscando paciente en Firebase", error)

                Toast.makeText(
                    context,
                    "Error al buscar paciente en Firebase: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()

                onResult(null)
            }
    }

    fun savePatient(
        context: Context,
        patient: Patient,
        onSuccess: (() -> Unit)? = null
    ) {
        val db = FirebaseFirestore.getInstance()

        val center = MockRepository.getCenterById(patient.centerId)

        val patientData = hashMapOf<String, Any>(
            "patientId" to patient.id,
            "code" to patient.code,
            "fullName" to patient.fullName,
            "age" to patient.age,
            "centerId" to patient.centerId,
            "centerName" to (center?.name ?: "Sin centro asignado"),
            "centerMunicipality" to (center?.municipality ?: ""),
            "active" to patient.active,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )

        db.collection("patients")
            .document(patient.id.toString())
            .set(patientData)
            .addOnSuccessListener {
                Log.d(
                    "FIREBASE_DEBUG",
                    "Paciente guardado en Firestore: ${patient.code}"
                )

                Toast.makeText(
                    context,
                    "Paciente guardado en Firebase",
                    Toast.LENGTH_SHORT
                ).show()

                onSuccess?.invoke()
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al guardar paciente", error)

                Toast.makeText(
                    context,
                    "Error al guardar paciente: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    fun updatePatientStatus(
        context: Context,
        patientId: Int,
        active: Boolean,
        onSuccess: () -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()

        db.collection("patients")
            .document(patientId.toString())
            .update(
                mapOf(
                    "active" to active,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            .addOnSuccessListener {
                Log.d(
                    "FIREBASE_DEBUG",
                    "Estado del paciente actualizado: $patientId active=$active"
                )

                onSuccess()
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al actualizar estado", error)

                Toast.makeText(
                    context,
                    "Error al actualizar paciente: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    fun getPatientStats(
        context: Context,
        onResult: (total: Int, active: Int, inactive: Int) -> Unit
    ) {
        val db = FirebaseFirestore.getInstance()

        db.collection("patients")
            .get()
            .addOnSuccessListener { snapshot ->
                val patients = snapshot.documents

                val total = patients.size

                val active = patients.count { document ->
                    document.getBoolean("active") ?: true
                }

                val inactive = total - active

                Log.d(
                    "FIREBASE_DEBUG",
                    "Estadísticas pacientes Firebase: total=$total, activos=$active, inactivos=$inactive"
                )

                onResult(total, active, inactive)
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al cargar estadísticas de pacientes", error)

                Toast.makeText(
                    context,
                    "Error al cargar pacientes: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()

                onResult(0, 0, 0)
            }
    }

    private fun saveRiskNotifications(
        context: Context,
        patientId: Int,
        riskStartTime: String,
        riskEndTime: String
    ) {
        Log.d("FIREBASE_DEBUG", "Guardando horas de riesgo:")
        Log.d("FIREBASE_DEBUG", "Hora 1: $riskStartTime")
        Log.d("FIREBASE_DEBUG", "Hora 2: $riskEndTime")

        val firstRiskDate = calculateNextRiskDate(riskStartTime)
        val secondRiskDate = calculateNextRiskDate(riskEndTime)

        if (firstRiskDate == null) {
            Log.e("FIREBASE_DEBUG", "No se pudo convertir la hora 1: $riskStartTime")
        }

        if (secondRiskDate == null) {
            Log.e("FIREBASE_DEBUG", "No se pudo convertir la hora 2: $riskEndTime")
        }

        if (firstRiskDate != null) {
            saveRiskNotification(
                context = context,
                patientId = patientId,
                documentId = "risk_${patientId}_1",
                title = "Momento de apoyo",
                body = "Recuerda tu objetivo. Respira y realiza una actividad para evitar recaer.",
                riskTime = riskStartTime,
                nextSendAt = firstRiskDate
            )
        }

        if (secondRiskDate != null) {
            saveRiskNotification(
                context = context,
                patientId = patientId,
                documentId = "risk_${patientId}_2",
                title = "No estás solo",
                body = "Este puede ser un momento difícil, pero puedes superarlo. Abre VenceConCapa.",
                riskTime = riskEndTime,
                nextSendAt = secondRiskDate
            )
        }
    }

    private fun saveRiskNotification(
        context: Context,
        patientId: Int,
        documentId: String,
        title: String,
        body: String,
        riskTime: String,
        nextSendAt: Date
    ) {
        val db = FirebaseFirestore.getInstance()

        val riskData = hashMapOf<String, Any>(
            "patientId" to patientId,
            "type" to "risk",
            "title" to title,
            "body" to body,
            "riskTime" to riskTime,
            "nextSendAt" to nextSendAt,
            "repeatDaily" to true,
            "active" to true,
            "sent" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("notificationQueue")
            .document(documentId)
            .set(riskData)
            .addOnSuccessListener {
                Log.d(
                    "FIREBASE_DEBUG",
                    "Notificación de riesgo guardada: $documentId"
                )

                Toast.makeText(
                    context,
                    "Hora de riesgo guardada en Firebase",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al guardar $documentId", error)

                Toast.makeText(
                    context,
                    "Error al guardar hora de riesgo: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun calculateNextRiskDate(timeText: String): Date? {
        return try {
            val hourMinute = extractHourAndMinute(timeText) ?: return null

            var hour = hourMinute.first
            val minute = hourMinute.second

            val lowerText = timeText.lowercase(Locale.getDefault())

            val isPm = lowerText.contains("pm") ||
                    lowerText.contains("p. m") ||
                    lowerText.contains("p.m") ||
                    lowerText.contains("p m")

            val isAm = lowerText.contains("am") ||
                    lowerText.contains("a. m") ||
                    lowerText.contains("a.m") ||
                    lowerText.contains("a m")

            if (isPm && hour < 12) {
                hour += 12
            }

            if (isAm && hour == 12) {
                hour = 0
            }

            val calendar = Calendar.getInstance()
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            if (calendar.timeInMillis <= System.currentTimeMillis()) {
                calendar.add(Calendar.DAY_OF_MONTH, 1)
            }

            calendar.time

        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "Error al calcular fecha de riesgo: $timeText", e)
            null
        }
    }

    private fun extractHourAndMinute(timeText: String): Pair<Int, Int>? {
        val regex = Regex("(\\d{1,2}):(\\d{2})")
        val match = regex.find(timeText) ?: return null

        val hour = match.groupValues[1].toIntOrNull() ?: return null
        val minute = match.groupValues[2].toIntOrNull() ?: return null

        if (hour !in 0..23) return null
        if (minute !in 0..59) return null

        return Pair(hour, minute)
    }

    fun saveAppointmentAndReminder(
        context: Context,
        patientId: Int,
        date: String,
        time: String,
        responsible: String
    ) {
        val db = FirebaseFirestore.getInstance()

        val appointmentAt = calculateAppointmentDateTime(date, time)

        if (appointmentAt == null) {
            Toast.makeText(
                context,
                "No se pudo convertir la fecha de la cita",
                Toast.LENGTH_LONG
            ).show()

            Log.e("FIREBASE_DEBUG", "Error convirtiendo cita: $date $time")
            return
        }

        val patient = MockRepository.getPatient(patientId)
        val center = MockRepository.getCenterById(patient?.centerId ?: 1)

        val location = center?.let {
            "${it.name} - ${it.municipality}"
        } ?: "Centro CAPA"

        val appointmentId = db.collection("appointments").document().id

        val appointmentData = hashMapOf<String, Any>(
            "appointmentId" to appointmentId,
            "patientId" to patientId,
            "date" to date,
            "time" to time,
            "responsible" to responsible,
            "location" to location,
            "appointmentAt" to appointmentAt,
            "status" to "Pendiente",
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("appointments")
            .document(appointmentId)
            .set(appointmentData)
            .addOnSuccessListener {
                Log.d("FIREBASE_DEBUG", "Cita guardada en Firestore")

                saveAppointmentReminder(
                    context = context,
                    patientId = patientId,
                    appointmentId = appointmentId,
                    date = date,
                    time = time,
                    appointmentAt = appointmentAt,
                    location = location
                )
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al guardar cita", error)

                Toast.makeText(
                    context,
                    "Error al guardar cita en Firebase: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun saveAppointmentReminder(
        context: Context,
        patientId: Int,
        appointmentId: String,
        date: String,
        time: String,
        appointmentAt: Date,
        location: String
    ) {
        val db = FirebaseFirestore.getInstance()

        val reminderCalendar = Calendar.getInstance()
        reminderCalendar.time = appointmentAt

        // Recordatorio 1 hora antes
        reminderCalendar.add(Calendar.HOUR_OF_DAY, -1)

        if (reminderCalendar.timeInMillis <= System.currentTimeMillis()) {
            Log.d(
                "FIREBASE_DEBUG",
                "La hora del recordatorio ya pasó. No se creó notificación."
            )

            Toast.makeText(
                context,
                "Cita guardada. El recordatorio no se creó porque la hora ya pasó.",
                Toast.LENGTH_LONG
            ).show()

            return
        }

        val reminderData = hashMapOf<String, Any>(
            "patientId" to patientId,
            "appointmentId" to appointmentId,
            "type" to "appointment",
            "title" to "Recordatorio de cita",
            "body" to "Tienes una cita próxima en $location el $date a las $time.",
            "appointmentDate" to date,
            "appointmentTime" to time,
            "appointmentAt" to appointmentAt,
            "nextSendAt" to reminderCalendar.time,
            "repeatDaily" to false,
            "active" to true,
            "sent" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )

        db.collection("notificationQueue")
            .document("appointment_${patientId}_$appointmentId")
            .set(reminderData)
            .addOnSuccessListener {
                Log.d(
                    "FIREBASE_DEBUG",
                    "Recordatorio de cita guardado en notificationQueue"
                )

                Toast.makeText(
                    context,
                    "Cita y recordatorio guardados en Firebase",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al guardar recordatorio de cita", error)

                Toast.makeText(
                    context,
                    "Error al guardar recordatorio: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun calculateAppointmentDateTime(
        dateText: String,
        timeText: String
    ): Date? {
        return try {
            val dateFormat = SimpleDateFormat(
                "d 'de' MMMM 'de' yyyy",
                Locale("es", "MX")
            )

            val date = dateFormat.parse(dateText) ?: return null

            val hourMinute = extractHourAndMinute(timeText) ?: return null

            var hour = hourMinute.first
            val minute = hourMinute.second

            val lowerText = timeText.lowercase(Locale.getDefault())

            val isPm = lowerText.contains("pm") ||
                    lowerText.contains("p. m") ||
                    lowerText.contains("p.m") ||
                    lowerText.contains("p m")

            val isAm = lowerText.contains("am") ||
                    lowerText.contains("a. m") ||
                    lowerText.contains("a.m") ||
                    lowerText.contains("a m")

            if (isPm && hour < 12) {
                hour += 12
            }

            if (isAm && hour == 12) {
                hour = 0
            }

            val calendar = Calendar.getInstance()
            calendar.time = date
            calendar.set(Calendar.HOUR_OF_DAY, hour)
            calendar.set(Calendar.MINUTE, minute)
            calendar.set(Calendar.SECOND, 0)
            calendar.set(Calendar.MILLISECOND, 0)

            calendar.time

        } catch (e: Exception) {
            Log.e("FIREBASE_DEBUG", "Error al convertir fecha/hora de cita", e)
            null
        }
    }
}