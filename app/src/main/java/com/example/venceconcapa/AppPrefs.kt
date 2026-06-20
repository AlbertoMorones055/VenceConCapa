package com.example.venceconcapa

import android.content.Context

class AppPrefs(context: Context) {

    private val prefs = context.getSharedPreferences(
        "vence_con_capa",
        Context.MODE_PRIVATE
    )

    fun saveSession(role: String, id: Int, code: String) {
        prefs.edit()
            .putString("role", role)
            .putInt("id", id)
            .putString("code", code)
            .apply()
    }

    fun role(): String {
        return prefs.getString("role", "") ?: ""
    }

    fun id(): Int {
        return prefs.getInt("id", -1)
    }

    fun code(): String {
        return prefs.getString("code", "") ?: ""
    }

    /*
     * Importante:
     * Este clear ahora solo cierra sesión.
     * No borra el perfil completado ni la información personalizada.
     */
    fun clear() {
        prefs.edit()
            .remove("role")
            .remove("id")
            .remove("code")
            .apply()
    }

    /*
     * Usa esto solo si quieres borrar absolutamente todo para pruebas.
     */
    fun clearAll() {
        prefs.edit().clear().apply()
    }

    fun saveProfile(profile: PatientProfile) {
        prefs.edit()
            .putString("addiction_${profile.patientId}", profile.addiction)
            .putString("reason_${profile.patientId}", profile.reason)
            .putString("objective_${profile.patientId}", profile.objective)
            .putString("riskHours_${profile.patientId}", profile.riskHours)
            .putBoolean("profile_completed_${profile.patientId}", true)
            .apply()

        MockRepository.saveProfile(profile)
    }

    fun markProfileCompleted(patientId: Int) {
        prefs.edit()
            .putBoolean("profile_completed_$patientId", true)
            .apply()
    }

    fun isProfileCompleted(patientId: Int): Boolean {
        return prefs.getBoolean("profile_completed_$patientId", false)
    }

    fun addiction(): String {
        val patientId = id()
        return prefs.getString("addiction_$patientId", "") ?: ""
    }

    fun reason(): String {
        val patientId = id()
        return prefs.getString("reason_$patientId", "") ?: ""
    }

    fun objective(): String {
        val patientId = id()

        return prefs.getString(
            "objective_$patientId",
            "Quiero recuperar mi tranquilidad, mejorar mi salud y seguir avanzando."
        ) ?: "Quiero recuperar mi tranquilidad, mejorar mi salud y seguir avanzando."
    }

    fun riskHours(): String {
        val patientId = id()
        return prefs.getString("riskHours_$patientId", "") ?: ""
    }
}