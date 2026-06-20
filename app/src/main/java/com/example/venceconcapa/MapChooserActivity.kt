package com.example.venceconcapa

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.os.Bundle
import android.widget.TextView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority

class MapChooserActivity : BaseActivity() {

    private val locationPermissionCode = 200
    private var pendingAction: String? = null

    private val capaLinks = listOf(
        "https://share.google/jAXgKXaT5vLv4TJ1W",
        "https://share.google/JmX6s3BXVWxBi8BYC",
        "https://share.google/C1b8Cy4xM4nKYBL2I",
        "https://share.google/dFgb5JAMVoIcj4Jj9"
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        val mode = intent.getStringExtra("mode")

        if (mode == "places") {
            mostrarVistaPreviaLugares()
        } else {
            mostrarVistaPreviaCapa()
        }

        findViewById<android.view.View>(R.id.btnCapaCenters).setOnClickListener {
            abrirTodosLosCentrosCapa()
        }

        findViewById<android.view.View>(R.id.btnPlaces).setOnClickListener {
            pendingAction = "places"
            abrirLugaresRecreativosCercanos()
        }
    }

    private fun mostrarVistaPreviaCapa() {
        findViewById<TextView>(R.id.txtMapTitle).text = "Centros CAPA"
        findViewById<TextView>(R.id.txtMapSubtitle).text =
            "Ubica los centros CAPA disponibles en Jalisco y consulta su información."

        findViewById<TextView>(R.id.txtMapMode).text = "📍 Vista previa del mapa"

        findViewById<TextView>(R.id.txtMapPreview).text =
            "📍\n\nCentros CAPA en Jalisco\n\nPresiona “Centros CAPA” para abrir Google Maps y visualizar centros disponibles."
    }

    private fun mostrarVistaPreviaLugares() {
        findViewById<TextView>(R.id.txtMapTitle).text = "¿Qué puedo hacer?"
        findViewById<TextView>(R.id.txtMapSubtitle).text =
            "Encuentra lugares cercanos para cambiar de ambiente y evitar recaer."

        findViewById<TextView>(R.id.txtMapMode).text = "🌿 Lugares de distracción"

        findViewById<TextView>(R.id.txtMapPreview).text =
            "🌿\n\nBusca parques, canchas, bibliotecas, gimnasios o cafeterías cerca de ti.\n\nPresiona “¿Qué puedo hacer?” para abrir Google Maps."
    }

    private fun abrirTodosLosCentrosCapa() {
        mostrarVistaPreviaCapa()

        val query = "Centros CAPA Jalisco"

        val webUri = Uri.parse(
            "https://www.google.com/maps/search/${Uri.encode(query)}/@20.6736,-103.3440,11z"
        )

        val intentMaps = Intent(Intent.ACTION_VIEW, webUri)
        intentMaps.setPackage("com.google.android.apps.maps")

        if (intentMaps.resolveActivity(packageManager) != null) {
            startActivity(intentMaps)
        } else {
            startActivity(Intent(Intent.ACTION_VIEW, webUri))
        }
    }

    private fun abrirLugaresRecreativosCercanos() {
        mostrarVistaPreviaLugares()

        obtenerUbicacionActual { userLocation ->

            val lat = userLocation.latitude
            val lon = userLocation.longitude

            val query = "Parques cafeterias"

            val webUri = Uri.parse(
                "https://www.google.com/maps/search/${Uri.encode(query)}/@$lat,$lon,15z"
            )

            val intentMaps = Intent(Intent.ACTION_VIEW, webUri)
            intentMaps.setPackage("com.google.android.apps.maps")

            if (intentMaps.resolveActivity(packageManager) != null) {
                startActivity(intentMaps)
            } else {
                startActivity(Intent(Intent.ACTION_VIEW, webUri))
            }
        }
    }

    private fun obtenerUbicacionActual(callback: (Location) -> Unit) {
        val finePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_FINE_LOCATION
        )

        val coarsePermission = ContextCompat.checkSelfPermission(
            this,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (finePermission != PackageManager.PERMISSION_GRANTED &&
            coarsePermission != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                locationPermissionCode
            )
            return
        }

        val fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        fusedLocationClient.getCurrentLocation(
            Priority.PRIORITY_HIGH_ACCURACY,
            null
        ).addOnSuccessListener { currentLocation ->

            if (currentLocation != null) {
                callback(currentLocation)
            } else {
                fusedLocationClient.lastLocation.addOnSuccessListener { lastLocation ->
                    if (lastLocation != null) {
                        callback(lastLocation)
                    } else {
                        callback(ubicacionDefaultGuadalajara())
                    }
                }.addOnFailureListener {
                    callback(ubicacionDefaultGuadalajara())
                }
            }

        }.addOnFailureListener {
            callback(ubicacionDefaultGuadalajara())
        }
    }

    private fun ubicacionDefaultGuadalajara(): Location {
        val location = Location("default")
        location.latitude = 20.6736
        location.longitude = -103.3440
        return location
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)

        if (
            requestCode == locationPermissionCode &&
            grantResults.isNotEmpty() &&
            grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            if (pendingAction == "places") {
                abrirLugaresRecreativosCercanos()
            }
        } else {
            toast("Permiso de ubicación no concedido")
        }
    }
}