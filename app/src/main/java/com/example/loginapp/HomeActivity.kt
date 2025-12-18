package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loginapp.modelo.AtractivoTuristico
import com.example.loginapp.ui.AtractivoAdapter
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth



import android.content.ContentValues
import android.content.pm.PackageManager
import android.location.Location
import android.provider.MediaStore
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import android.Manifest
import android.net.Uri

class HomeActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var tvSaludo: TextView

    private val REQUEST_IMAGE_CAPTURE = 1
    private val REQUEST_LOCATION_PERMISSION = 2
    private val REQUEST_CAMERA_PERMISSION = 3

    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var latitud: Double = 0.0
    private var longitud: Double = 0.0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_home)
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        findViewById<Button>(R.id.btnCam).setOnClickListener { abrirCamara() }
        findViewById<Button>(R.id.btnCoords).setOnClickListener { obtenerUbicacion() }
        findViewById<Button>(R.id.btnMap).setOnClickListener { abrirMapa() }

        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Verificar si hay un usuario autenticado
        val currentUser = auth.currentUser
        if (currentUser == null) {
            // No hay usuario, redirigir a MainActivity
            Toast.makeText(this, "Debes iniciar sesión para ver los atractivos", Toast.LENGTH_LONG).show()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Cerrar esta activity para que no pueda volver con el botón atrás
            return
        }


        // Configurar Google Sign-In Client para logout
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // Inicializar vistas
        listView = findViewById(R.id.listView)
        tvSaludo = findViewById(R.id.tvSaludo)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        // Mostrar nombre del usuario en el saludo
        tvSaludo.text = "Hola, ${currentUser.displayName ?: "Usuario"}"

        // Configurar botón de logout
        btnLogout.setOnClickListener {
            signOut()
        }

        // Inicializar el botón
        val btnRegistrarExperiencia = findViewById<Button>(R.id.btnRegistrarExperiencia)

        // Obtener los datos
        val atractivos = obtenerAtractivos()

        // Crear y asignar el adapter
        val adapter = AtractivoAdapter(this, atractivos)
        listView.adapter = adapter

        // Manejar clicks en los items del ListView
        listView.setOnItemClickListener { _, _, position, _ ->
            val atractivoSeleccionado = atractivos[position]
            abrirDetalle(atractivoSeleccionado)
        }

        // Manejar click del botón Registrar Experiencia
        btnRegistrarExperiencia.setOnClickListener {
            abrirRegistroExperiencia()
        }
    }


    private fun abrirCamara() {
        // Verificar si tenemos permiso de cámara
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA)
            != PackageManager.PERMISSION_GRANTED
        ) {
            // Solicitar permiso
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.CAMERA),
                REQUEST_CAMERA_PERMISSION
            )
        } else {
            // Ya tenemos permiso, abrir cámara
            lanzarCamara()
        }
    }

    private fun lanzarCamara() {
        val intent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)

        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "Foto_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/GPSMapsCam")
        }

        val imageUri =
            contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
        intent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri)

        startActivityForResult(intent, REQUEST_IMAGE_CAPTURE)
    }

    private fun obtenerUbicacion() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION),
                REQUEST_LOCATION_PERMISSION
            )
        } else {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null) {
                        latitud = location.latitude
                        longitud = location.longitude
                        val txt = "Lat: $latitud\n" + "Lon: $longitud"
                        Toast.makeText(this, txt, Toast.LENGTH_LONG).show()
                        // txtCoordenadas.setText(txt)
                    } else {
                        Toast.makeText(this, "Ubicación no disponible", Toast.LENGTH_SHORT).show()
                    }
                }
        }
    }


    private fun abrirMapa() {
        if (latitud != 0.0 && longitud != 0.0) {
            val uri = Uri.parse("geo:$latitud,$longitud?z=18")
            val intent = Intent(Intent.ACTION_VIEW, uri)
            intent.setPackage("com.google.android.apps.maps")
            startActivity(intent)


        }
    }

    private fun obtenerAtractivos(): List<AtractivoTuristico> {
        return listOf(
            AtractivoTuristico(
                id = 1,
                nombre = "Ascensor Artillería",
                tipo = "Ascensor",
                descripcion = "Histórico ascensor de Valparaíso",
                direccion = "Paseo 21 de Mayo",
                latitud = -33.0458,
                longitud = -71.6197,
                imagenResourceId = R.drawable.ascensor
            ),
            AtractivoTuristico(
                id = 2,
                nombre = "Mural Valparaíso",
                tipo = "Mural",
                descripcion = "Arte callejero emblemático",
                direccion = "Cerro Alegre",
                latitud = -33.0472,
                longitud = -71.6127,
                imagenResourceId = R.drawable.mural
            ),
            AtractivoTuristico(
                id = 4,
                nombre = "Mural Valparaíso",
                tipo = "Mural",
                descripcion = "Arte callejero emblemático",
                direccion = "Cerro Alegre",
                latitud = -33.0472,
                longitud = -71.6127,
                imagenResourceId = R.drawable.mural
            ),
            AtractivoTuristico(
                id = 5,
                nombre = "Mural Valparaíso",
                tipo = "Mural",
                descripcion = "Arte callejero emblemático",
                direccion = "Cerro Alegre",
                latitud = -33.0472,
                longitud = -71.6127,
                imagenResourceId = R.drawable.mural
            ),
            AtractivoTuristico(
                id = 6,
                nombre = "Mural Valparaíso",
                tipo = "Mural",
                descripcion = "Arte callejero emblemático",
                direccion = "Cerro Alegre",
                latitud = -33.0472,
                longitud = -71.6127,
                imagenResourceId = R.drawable.mural
            ),
            AtractivoTuristico(
                id = 3,
                nombre = "Escaleras Cerro",
                tipo = "Arquitectura",
                descripcion = "Escaleras típicas de los cerros",
                direccion = "Cerro Concepción",
                latitud = -33.0450,
                longitud = -71.6180,
                imagenResourceId = R.drawable.escalera
            )
        )
    }

    private fun abrirDetalle(atractivo: AtractivoTuristico) {
        val intent = Intent(this, DetailActivity::class.java)
        intent.putExtra("ATRACTIVO", atractivo)
        startActivity(intent)
    }

    private fun abrirRegistroExperiencia() {
        val intent = Intent(this, RegistrarAtractivoActivity::class.java)
        startActivity(intent)
    }

    // Manejar respuesta de solicitud de permisos
    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_CAMERA_PERMISSION -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permiso concedido, abrir cámara
                    lanzarCamara()
                } else {
                    // Permiso denegado
                    Toast.makeText(this, "Permiso de cámara denegado", Toast.LENGTH_SHORT).show()
                }
            }
            REQUEST_LOCATION_PERMISSION -> {
                if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                    // Permiso concedido, obtener ubicación
                    obtenerUbicacion()
                } else {
                    // Permiso denegado
                    Toast.makeText(this, "Permiso de ubicación denegado", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    fun signOut() {
        // Cerrar sesión en Firebase
        auth.signOut()

        // Cerrar sesión en Google
        googleSignInClient.signOut().addOnCompleteListener(this) {
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            // Redirigir a MainActivity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Cerrar HomeActivity
        }
    }
}