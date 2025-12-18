package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.loginapp.modelo.AtractivoTuristico
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.firebase.auth.FirebaseAuth

class DetailActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var googleSignInClient: GoogleSignInClient

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Verificar si hay un usuario autenticado
        val currentUser = auth.currentUser
        if (currentUser == null) {
            // No hay usuario, redirigir a MainActivity
            Toast.makeText(this, "Debes iniciar sesión para ver los detalles", Toast.LENGTH_LONG).show()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_detail)

        // Configurar Google Sign-In Client para logout
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // Recibir el atractivo desde el Intent
        val atractivo = intent.getParcelableExtra<AtractivoTuristico>("ATRACTIVO")

        // Vincular las vistas
        val imgDetail = findViewById<ImageView>(R.id.imgDetail)
        val txtDetailName = findViewById<TextView>(R.id.txtDetailName)
        val txtDetailType = findViewById<TextView>(R.id.txtDetailType)
        val txtDetailDesc = findViewById<TextView>(R.id.txtDetailDesc)
        val btnVolver = findViewById<Button>(R.id.btnVolver)
        val btnLogout = findViewById<Button>(R.id.btnLogoutDetail)


        // Mostrar los datos del atractivo
        atractivo?.let {
            imgDetail.setImageResource(it.imagenResourceId)
            txtDetailName.text = it.nombre
            txtDetailType.text = "Tipo: ${it.tipo}"
            txtDetailDesc.text = "Descripción: ${it.descripcion}\n\n" +
                    "Dirección: ${it.direccion}\n" +
                    "Coordenadas: ${it.latitud}, ${it.longitud}"

            // Si tiene horario y precio, mostrarlos
            it.horarioApertura?.let { horario ->
                txtDetailDesc.append("\nHorario: $horario")
            }
            it.precioEntrada?.let { precio ->
                txtDetailDesc.append("\nPrecio: $${precio}")
            }
        }

        btnVolver.setOnClickListener {
            finish() // Cierra esta Activity y vuelve a la anterior
        }

        btnLogout.setOnClickListener {
            signOut()
        }
    }

    private fun signOut() {
        // Cerrar sesión en Firebase
        auth.signOut()

        // Cerrar sesión en Google
        googleSignInClient.signOut().addOnCompleteListener(this) {
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            // Redirigir a MainActivity
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish() // Cerrar DetailActivity
        }
    }
}