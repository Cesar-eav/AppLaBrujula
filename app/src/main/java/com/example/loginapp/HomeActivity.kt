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

class HomeActivity : AppCompatActivity() {

    private lateinit var listView: ListView
    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var tvSaludo: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Verificar si hay un usuario autenticado
        val currentUser = auth.currentUser
        if (currentUser == null) {
            // No hay usuario, redirigir a MainActivity
            Toast.makeText(this, "Debes iniciar sesión para ver los atractivos", Toast.LENGTH_LONG).show()
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Cerrar esta activity para que no pueda volver con el botón atrás
            return
        }

        setContentView(R.layout.activity_home)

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

    fun signOut() {
        // Cerrar sesión en Firebase
        auth.signOut()

        // Cerrar sesión en Google
        googleSignInClient.signOut().addOnCompleteListener(this) {
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            // Redirigir a MainActivity
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish() // Cerrar HomeActivity
        }
    }
}