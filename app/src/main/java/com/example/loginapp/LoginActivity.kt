package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider


class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
//    private lateinit var btnIrHome: Button
    private lateinit var googleSignInClient: GoogleSignInClient
    private lateinit var btnGoogle: Button
    private lateinit var txtEstado: TextView

    // ActivityResultLauncher para manejar el resultado del Sign-In
    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            // Google Sign-In exitoso, autenticar con Firebase
            val account = task.getResult(ApiException::class.java)
            firebaseAuthWithGoogle(account)
        } catch (e: ApiException) {
            // Error en Google Sign-In
            Log.w("GoogleSignIn", "Error en Google Sign-In: ${e.message}")
            Toast.makeText(this, "Error al iniciar sesión con Google", Toast.LENGTH_SHORT).show()
            updateUI(null)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // 1. Inicializar vistas
//        btnIrHome = findViewById(R.id.btnIrHome)
        btnGoogle = findViewById(R.id.btnGoogle)
        txtEstado = findViewById(R.id.txtEstado)

        // 2. Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // 3. Configurar Google Sign In
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            // ESTE ID sale automáticamente de google-services.json como string resource
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)

        // 4. Listeners de botones
        btnGoogle.setOnClickListener {
            signInWithGoogle()
        }

/*        btnIrHome.setOnClickListener {
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
        }*/

        // 5. Si ya hay un usuario logeado, ir directamente a HomeActivity
        val currentUser = auth.currentUser
        if (currentUser != null) {
            // Usuario ya tiene sesión, redirigir a HomeActivity
            Log.d("FirebaseTest", "Usuario actual: ${currentUser.email}")
            val intent = Intent(this, HomeActivity::class.java)
            startActivity(intent)
            finish() // Cerrar MainActivity
        } else {
            // No hay usuario, mostrar pantalla de login
            Log.d("FirebaseTest", "No hay usuario logueado. Mostrando pantalla de login.")
            updateUI(null)
        }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        googleSignInLauncher.launch(signInIntent)
    }

    private fun firebaseAuthWithGoogle(account: GoogleSignInAccount?) {
        Log.d("GoogleSignIn", "firebaseAuthWithGoogle: ${account?.id}")

        val credential = GoogleAuthProvider.getCredential(account?.idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener(this) { task ->
                if (task.isSuccessful) {
                    // Sign in exitoso, redirigir a HomeActivity
                    Log.d("GoogleSignIn", "signInWithCredential:success")
                    val user = auth.currentUser
                    Toast.makeText(this, "Bienvenido ${user?.displayName}", Toast.LENGTH_SHORT).show()

                    // Redirigir a HomeActivity
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish() // Cerrar MainActivity para que no pueda volver con el botón atrás
                } else {
                    // Si falla, mostrar mensaje al usuario
                    Log.w("GoogleSignIn", "signInWithCredential:failure", task.exception)
                    Toast.makeText(this, "Error en la autenticación", Toast.LENGTH_SHORT).show()
                    updateUI(null)
                }
            }
    }

    private fun updateUI(user: FirebaseUser?) {
        if (user != null) {
            // Usuario autenticado
            txtEstado.text = "Sesión iniciada como:\n${user.displayName}\n${user.email}"
            btnGoogle.text = "Cerrar sesión"
            btnGoogle.setOnClickListener {
                signOut()
            }
//            btnIrHome.isEnabled = true
        } else {
            // No hay usuario autenticado
            txtEstado.text = "No has iniciado sesión"
            btnGoogle.text = "Iniciar sesión con Google"
            btnGoogle.setOnClickListener {
                signInWithGoogle()
            }
//            btnIrHome.isEnabled = false
        }
    }

    private fun signOut() {
        // Cerrar sesión en Firebase
        auth.signOut()

        // Cerrar sesión en Google
        googleSignInClient.signOut().addOnCompleteListener(this) {
            Toast.makeText(this, "Sesión cerrada", Toast.LENGTH_SHORT).show()
            updateUI(null)
        }
    }
}
