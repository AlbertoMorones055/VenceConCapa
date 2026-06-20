package com.example.venceconcapa

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.messaging.FirebaseMessaging

object FirebaseNotificationManager {

    fun requestNotificationPermission(activity: Activity) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val permissionGranted = ContextCompat.checkSelfPermission(
                activity,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED

            if (!permissionGranted) {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                    1001
                )
            }
        }
    }

    fun savePatientToken(context: Context, patientId: Int) {
        Log.d("FIREBASE_DEBUG", "Intentando obtener token para paciente: $patientId")

        FirebaseMessaging.getInstance().token
            .addOnSuccessListener { token ->
                Log.d("FIREBASE_DEBUG", "Token obtenido: $token")

                val db = FirebaseFirestore.getInstance()

                val tokenData = hashMapOf(
                    "token" to token,
                    "patientId" to patientId,
                    "deviceType" to "android",
                    "updatedAt" to FieldValue.serverTimestamp()
                )

                db.collection("patients")
                    .document(patientId.toString())
                    .collection("tokens")
                    .document(token)
                    .set(tokenData)
                    .addOnSuccessListener {
                        Log.d("FIREBASE_DEBUG", "Token guardado correctamente en Firestore")
                        Toast.makeText(
                            context,
                            "Token guardado en Firebase",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                    .addOnFailureListener { error ->
                        Log.e("FIREBASE_DEBUG", "Error al guardar token en Firestore", error)
                        Toast.makeText(
                            context,
                            "Error al guardar token: ${error.message}",
                            Toast.LENGTH_LONG
                        ).show()
                    }
            }
            .addOnFailureListener { error ->
                Log.e("FIREBASE_DEBUG", "Error al obtener token FCM", error)
                Toast.makeText(
                    context,
                    "Error al obtener token: ${error.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
    }
}