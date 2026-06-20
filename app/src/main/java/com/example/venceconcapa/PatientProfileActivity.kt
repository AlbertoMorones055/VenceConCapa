package com.example.venceconcapa

import android.net.Uri
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File

class PatientProfileActivity : BaseActivity() {

    private var selectedPhotoUri: Uri? = null
    private var photoAdded: Boolean = false

    private val takePhotoLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val uri = selectedPhotoUri

            if (success && uri != null) {
                mostrarFotoPerfil(uri)
                toast("Foto tomada correctamente")
            } else {
                toast("No se tomó ninguna foto")
            }
        }

    private val pickPhotoLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedPhotoUri = uri
                mostrarFotoPerfil(uri)
                toast("Foto adjuntada correctamente")
            } else {
                toast("No seleccionaste ninguna foto")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_patient_profile)

        val patient = MockRepository.getPatient(prefs.id())
        val center = MockRepository.getCenterById(patient?.centerId ?: 1)

        val inputPatientId = findViewById<EditText>(R.id.inputPatientId)
        val inputPatientCode = findViewById<EditText>(R.id.inputPatientCode)
        val inputPatientCenter = findViewById<EditText>(R.id.inputPatientCenter)
        val inputName = findViewById<EditText>(R.id.inputName)
        val inputAge = findViewById<EditText>(R.id.inputAge)
        val inputAddiction = findViewById<EditText>(R.id.inputAddiction)
        val inputReason = findViewById<EditText>(R.id.inputReason)
        val inputObjective = findViewById<EditText>(R.id.inputObjective)
        val inputRiskStartTime = findViewById<EditText>(R.id.inputRiskStartTime)
        val inputRiskEndTime = findViewById<EditText>(R.id.inputRiskEndTime)

        setupTimePicker(inputRiskStartTime)
        setupTimePicker(inputRiskEndTime)

        inputPatientId.setText(prefs.id().toString())
        inputPatientCode.setText(patient?.code ?: prefs.code())

        inputPatientCenter.setText(
            center?.let { "${it.name} - ${it.municipality}" } ?: "Centro no asignado"
        )

        inputName.setText(patient?.fullName ?: "")
        inputAge.setText(patient?.age?.toString() ?: "")

        bloquearCampo(inputPatientId)
        bloquearCampo(inputPatientCode)
        bloquearCampo(inputPatientCenter)
        bloquearCampo(inputName)
        bloquearCampo(inputAge)

        cargarFotoGuardada()

        findViewById<android.view.View>(R.id.btnTakeProfilePhoto).setOnClickListener {
            tomarFotoPerfil()
        }

        findViewById<android.view.View>(R.id.btnAttachProfilePhoto).setOnClickListener {
            adjuntarFotoPerfil()
        }

        findViewById<android.view.View>(R.id.btnSaveProfile).setOnClickListener {
            val addiction = inputAddiction.text.toString().trim()
            val reason = inputReason.text.toString().trim()
            val objective = inputObjective.text.toString().trim()
            val riskStartTime = inputRiskStartTime.text.toString().trim()
            val riskEndTime = inputRiskEndTime.text.toString().trim()

            if (!photoAdded) {
                toast("Agrega una foto para tu cuenta")
                return@setOnClickListener
            }

            if (addiction.isBlank()) {
                toast("Completa el motivo por el que estás aquí")
                return@setOnClickListener
            }

            if (objective.isBlank()) {
                toast("Completa tu objetivo personal")
                return@setOnClickListener
            }

            if (riskStartTime.isBlank()) {
                toast("Selecciona la hora de inicio de riesgo")
                return@setOnClickListener
            }

            if (riskEndTime.isBlank()) {
                toast("Selecciona la hora final de riesgo")
                return@setOnClickListener
            }

            val riskHours = "$riskStartTime a $riskEndTime"

            // Guarda el perfil localmente
            prefs.saveProfile(
                PatientProfile(
                    patientId = prefs.id(),
                    addiction = addiction,
                    reason = reason,
                    objective = objective,
                    riskHours = riskHours
                )
            )

            // Marca que el perfil ya fue completado
            prefs.markProfileCompleted(prefs.id())

            // Guarda la foto localmente
            guardarFotoPerfil()

            // Guarda el perfil y las horas de riesgo en Firebase
            FirebaseDataManager.savePatientProfile(
                context = this,
                patientId = prefs.id(),
                addiction = addiction,
                reason = reason,
                objective = objective,
                riskStartTime = riskStartTime,
                riskEndTime = riskEndTime,
                riskHours = riskHours
            )

            // Notificación local diaria de apoyo
            NotificationHelper.scheduleDaily(
                this,
                7,
                30,
                "Reflexión diaria",
                "Comienza tu día recordando por qué decidiste cambiar.",
                3001
            )

            toast("Perfil guardado correctamente")

            openActivity<PatientHomeActivity>()
            finish()
        }
    }

    private fun bloquearCampo(editText: EditText) {
        editText.isFocusable = false
        editText.isFocusableInTouchMode = false
        editText.isClickable = false
        editText.isCursorVisible = false
    }

    private fun tomarFotoPerfil() {
        val imageFile = File.createTempFile(
            "perfil_${prefs.id()}_${System.currentTimeMillis()}",
            ".jpg",
            cacheDir
        )

        val photoUri = FileProvider.getUriForFile(
            this,
            "${packageName}.fileprovider",
            imageFile
        )

        selectedPhotoUri = photoUri
        takePhotoLauncher.launch(photoUri)
    }

    private fun adjuntarFotoPerfil() {
        pickPhotoLauncher.launch("image/*")
    }

    private fun mostrarFotoPerfil(uri: Uri) {
        photoAdded = true

        val imgProfilePhoto = findViewById<ImageView>(R.id.imgProfilePhoto)
        val txtProfilePhotoStatus = findViewById<TextView>(R.id.txtProfilePhotoStatus)

        imgProfilePhoto.setImageURI(uri)
        txtProfilePhotoStatus.text = "Foto agregada correctamente"
    }

    private fun guardarFotoPerfil() {
        val uri = selectedPhotoUri ?: return

        getSharedPreferences("profile_photos", MODE_PRIVATE)
            .edit()
            .putString("photo_patient_${prefs.id()}", uri.toString())
            .apply()
    }

    private fun cargarFotoGuardada() {
        val savedUri = getSharedPreferences("profile_photos", MODE_PRIVATE)
            .getString("photo_patient_${prefs.id()}", null)

        if (savedUri != null) {
            selectedPhotoUri = Uri.parse(savedUri)
            mostrarFotoPerfil(Uri.parse(savedUri))
        }
    }
}