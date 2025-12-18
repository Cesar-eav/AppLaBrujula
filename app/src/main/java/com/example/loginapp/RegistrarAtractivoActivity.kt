package com.example.loginapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth

class RegistrarAtractivoActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth
    private lateinit var spinnerRegion: Spinner
    private lateinit var spinnerComuna: Spinner
    private lateinit var etTituloExperiencia: EditText
    private lateinit var etDescripcion: EditText
    private lateinit var etCalle: EditText
    private lateinit var etDescripcionCercana: EditText
    private lateinit var etNumeroReferencia: EditText
    private lateinit var etMasDetalles: EditText
    private lateinit var btnAgregar: Button
    private lateinit var btnSubirFoto: Button

    private var fotoSubida = false
    private val experienciasGuardadas = mutableListOf<String>()

    // Datos hardcodeados de regiones y comunas
    private val regionesComunas = mapOf(
        "Selecciona una región" to listOf("Selecciona una comuna"),
        "Región de Valparaíso" to listOf(
            "Selecciona una comuna",
            "Valparaíso",
            "Viña del Mar",
            "Concón",
            "Quilpué",
            "Villa Alemana",
            "Casablanca"
        ),
        "Región Metropolitana" to listOf(
            "Selecciona una comuna",
            "Santiago",
            "Providencia",
            "Las Condes",
            "Ñuñoa",
            "La Florida",
            "Maipú",
            "Puente Alto"
        ),
        "Región del Biobío" to listOf(
            "Selecciona una comuna",
            "Concepción",
            "Talcahuano",
            "Los Ángeles",
            "Chillán",
            "Coronel"
        )
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicializar Firebase Auth
        auth = FirebaseAuth.getInstance()

        // Verificar si hay un usuario autenticado
        val currentUser = auth.currentUser
        if (currentUser == null) {
            // No hay usuario, redirigir a MainActivity
            Toast.makeText(this, "Debes iniciar sesión para registrar experiencias", Toast.LENGTH_LONG).show()
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
            return
        }

        setContentView(R.layout.activity_registrar_atractivo)

        // Inicializar vistas
        spinnerRegion = findViewById(R.id.spinnerRegion)
        spinnerComuna = findViewById(R.id.spinnerComuna)
        etTituloExperiencia = findViewById(R.id.etTituloExperiencia)
        etDescripcion = findViewById(R.id.etDescripcion)
        etCalle = findViewById(R.id.etCalle)
        etDescripcionCercana = findViewById(R.id.etDescripcionCercana)
        etNumeroReferencia = findViewById(R.id.etNumeroReferencia)
        etMasDetalles = findViewById(R.id.etMasDetalles)
        btnAgregar = findViewById(R.id.but1)
        btnSubirFoto = findViewById(R.id.but2)

        // Configurar Spinners
        configurarSpinnerRegion()

        // Botón Subir Foto (simulación)
        btnSubirFoto.setOnClickListener {
            simularSubidaFoto()
        }

        // Botón Agregar
        btnAgregar.setOnClickListener {
            agregarExperiencia()
        }
    }

    private fun configurarSpinnerRegion() {
        // Obtener lista de regiones
        val regiones = regionesComunas.keys.toList()

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            regiones
        )
        spinnerRegion.adapter = adapter

        // Listener para cuando se selecciona una región
        spinnerRegion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(parent: AdapterView<*>?, view: View?, position: Int, id: Long) {
                val regionSeleccionada = regiones[position]
                actualizarComunas(regionSeleccionada)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {
                // No hacer nada
            }
        }
    }

    private fun actualizarComunas(region: String) {
        val comunas = regionesComunas[region] ?: listOf("Selecciona una comuna")

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            comunas
        )
        spinnerComuna.adapter = adapter

        // Habilitar el spinner de comunas si no es la opción por defecto
        spinnerComuna.isEnabled = region != "Selecciona una región"
    }

    private fun simularSubidaFoto() {
        // Simular que se sube una foto
        fotoSubida = true
        Toast.makeText(this, "✓ Foto subida correctamente (simulación)", Toast.LENGTH_SHORT).show()
        btnSubirFoto.text = "Foto subida ✓"
        btnSubirFoto.isEnabled = false
    }

    private fun agregarExperiencia() {
        val titulo = etTituloExperiencia.text.toString().trim()
        val descripcion = etDescripcion.text.toString().trim()
        val region = spinnerRegion.selectedItem.toString()
        val comuna = spinnerComuna.selectedItem.toString()

        // Validación
        if (region == "Selecciona una región") {
            Toast.makeText(this, "Por favor selecciona una región", Toast.LENGTH_SHORT).show()
            return
        }

        if (comuna == "Selecciona una comuna") {
            Toast.makeText(this, "Por favor selecciona una comuna", Toast.LENGTH_SHORT).show()
            return
        }

        if (titulo.isEmpty()) {
            Toast.makeText(this, "Por favor ingresa un título", Toast.LENGTH_SHORT).show()
            return
        }

        if (descripcion.isEmpty()) {
            Toast.makeText(this, "Por favor ingresa una descripción", Toast.LENGTH_SHORT).show()
            return
        }

        // Simular guardado
        experienciasGuardadas.add(titulo)

        val mensaje = if (fotoSubida) {
            "✓ Experiencia '$titulo' guardada en $comuna, $region con foto"
        } else {
            "✓ Experiencia '$titulo' guardada en $comuna, $region"
        }

        Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()

        // Limpiar formulario
        limpiarFormulario()

        // Volver al inicio
        finish()
    }

    private fun limpiarFormulario() {
        etTituloExperiencia.text.clear()
        etDescripcion.text.clear()
        etCalle.text.clear()
        etDescripcionCercana.text.clear()
        etNumeroReferencia.text.clear()
        etMasDetalles.text.clear()

        // Resetear botón de foto
        fotoSubida = false
        btnSubirFoto.text = "Subir foto"
        btnSubirFoto.isEnabled = true

        // Volver al inicio de los spinners
        spinnerRegion.setSelection(0)
        spinnerComuna.setSelection(0)
    }
}