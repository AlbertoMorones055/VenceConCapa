package com.example.venceconcapa

data class Patient(
    val id: Int,
    val code: String,
    val fullName: String,
    val age: Int,
    val centerId: Int,
    var active: Boolean = true
)

data class CapaCenter(
    val id: Int,
    val name: String,
    val municipality: String,
    val address: String
)

data class Admin(
    val id: Int,
    val code: String,
    val user: String,
    val fullName: String,
    val center: String = "CAPA Zapopan II"
)

data class PatientProfile(
    val patientId: Int,
    val addiction: String,
    val reason: String,
    val objective: String,
    val riskHours: String
)

data class Appointment(
    val id: Int,
    val patientId: Int,
    val date: String,
    val time: String,
    val location: String,
    val responsible: String,
    val status: String = "Pendiente"
)

data class ActivityTask(
    val id: Int,
    val patientId: Int,
    val title: String,
    val description: String,
    val dueDate: String,
    val responseType: String = "texto",
    var completed: Boolean = false
)

data class Streak(
    val patientId: Int,
    var freeDays: Int,
    var activeDays: Int
)

data class PlaceItem(
    val name: String,
    val description: String,
    val lat: Double,
    val lon: Double
)
