package com.example.venceconcapa

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.FileProvider
import java.io.File

class ActivityResponseActivity : BaseActivity() {

    private var activityId: Int = -1
    private var responseType: String = "texto"
    private var photoAdded: Boolean = false
    private var selectedPhotoUri: Uri? = null

    private val takePhotoLauncher =
        registerForActivityResult(ActivityResultContracts.TakePicture()) { success ->
            val uri = selectedPhotoUri

            if (success && uri != null) {
                mostrarFotoSeleccionada(uri)
                toast("Foto tomada correctamente")
            } else {
                toast("No se tomó ninguna foto")
            }
        }

    private val pickPhotoLauncher =
        registerForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                selectedPhotoUri = uri
                mostrarFotoSeleccionada(uri)
                toast("Foto adjuntada correctamente")
            } else {
                toast("No seleccionaste ninguna foto")
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_activity_response)

        activityId = intent.getIntExtra("activityId", -1)

        val activity = MockRepository.getActivityById(activityId)

        if (activity == null) {
            toast("No se encontró la actividad")
            finish()
            return
        }

        cargarDatosActividad(activity)
        configurarTipoRespuesta(activity.responseType)

        findViewById<View>(R.id.btnTakePhoto).setOnClickListener {
            tomarFoto()
        }

        findViewById<View>(R.id.btnAttachPhoto).setOnClickListener {
            adjuntarFoto()
        }

        findViewById<View>(R.id.btnSubmitActivity).setOnClickListener {
            completarActividad()
        }
    }

    private fun cargarDatosActividad(activity: ActivityTask) {
        responseType = activity.responseType

        findViewById<TextView>(R.id.txtResponseTitle).text = activity.title
        findViewById<TextView>(R.id.txtResponseDescription).text = activity.description
        findViewById<TextView>(R.id.txtResponseDue).text = "Fecha límite: ${activity.dueDate}"

        val tipoTexto = when (activity.responseType) {
            "texto" -> "Respuesta requerida: solo texto"
            "foto" -> "Respuesta requerida: evidencia con foto"
            "texto_foto" -> "Respuesta requerida: texto y foto"
            else -> "Respuesta requerida: texto"
        }

        findViewById<TextView>(R.id.txtResponseType).text = tipoTexto
    }

    private fun configurarTipoRespuesta(type: String) {
        val inputResponse = findViewById<EditText>(R.id.inputActivityResponse)
        val photoOptions = findViewById<View>(R.id.layoutPhotoOptions)
        val txtPhotoStatus = findViewById<TextView>(R.id.txtPhotoStatus)
        val imgPhotoPreview = findViewById<ImageView>(R.id.imgPhotoPreview)

        when (type) {
            "texto" -> {
                inputResponse.visibility = View.VISIBLE
                photoOptions.visibility = View.GONE
                txtPhotoStatus.visibility = View.GONE
                imgPhotoPreview.visibility = View.GONE
            }

            "foto" -> {
                inputResponse.visibility = View.GONE
                photoOptions.visibility = View.VISIBLE
                txtPhotoStatus.visibility = View.VISIBLE
                imgPhotoPreview.visibility = View.GONE
                txtPhotoStatus.text = "Aún no has agregado evidencia."
            }

            "texto_foto" -> {
                inputResponse.visibility = View.VISIBLE
                photoOptions.visibility = View.VISIBLE
                txtPhotoStatus.visibility = View.VISIBLE
                imgPhotoPreview.visibility = View.GONE
                txtPhotoStatus.text = "Aún no has agregado evidencia."
            }

            else -> {
                inputResponse.visibility = View.VISIBLE
                photoOptions.visibility = View.GONE
                txtPhotoStatus.visibility = View.GONE
                imgPhotoPreview.visibility = View.GONE
            }
        }
    }

    private fun tomarFoto() {
        val imageFile = File.createTempFile(
            "evidencia_${System.currentTimeMillis()}",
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

    private fun adjuntarFoto() {
        pickPhotoLauncher.launch("image/*")
    }

    private fun mostrarFotoSeleccionada(uri: Uri) {
        photoAdded = true

        val imgPhotoPreview = findViewById<ImageView>(R.id.imgPhotoPreview)
        val txtPhotoStatus = findViewById<TextView>(R.id.txtPhotoStatus)

        imgPhotoPreview.visibility = View.VISIBLE
        imgPhotoPreview.setImageURI(uri)

        txtPhotoStatus.visibility = View.VISIBLE
        txtPhotoStatus.text = "Evidencia agregada correctamente"
    }

    private fun completarActividad() {
        val responseText = findViewById<EditText>(R.id.inputActivityResponse)
            .text
            .toString()
            .trim()

        when (responseType) {
            "texto" -> {
                if (responseText.length < 10) {
                    toast("Escribe una respuesta más completa")
                    return
                }
            }

            "foto" -> {
                if (!photoAdded) {
                    toast("Agrega una foto como evidencia")
                    return
                }
            }

            "texto_foto" -> {
                if (responseText.length < 10) {
                    toast("Escribe una respuesta más completa")
                    return
                }

                if (!photoAdded) {
                    toast("Agrega una foto como evidencia")
                    return
                }
            }
        }

        MockRepository.completeActivity(activityId)

        toast("Actividad completada")
        finish()
    }
}