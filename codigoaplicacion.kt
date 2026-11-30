package com.example.bancomovil

import android.app.Dialog
import android.os.Bundle
import android.view.Window
import android.view.WindowManager
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private lateinit var tilUsuario: TextInputLayout
    private lateinit var tilPassword: TextInputLayout
    private lateinit var etUsuario: TextInputEditText
    private lateinit var etPassword: TextInputEditText
    private lateinit var btnIngresar: MaterialButton
    private lateinit var btnRegistrar: MaterialButton
    private lateinit var tvGreeting: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        tilUsuario   = findViewById(R.id.tilUsuario)
        tilPassword  = findViewById(R.id.tilPassword)
        etUsuario    = findViewById(R.id.etUsuario)
        etPassword   = findViewById(R.id.etPassword)
        btnIngresar  = findViewById(R.id.btnIngresar)
        btnRegistrar = findViewById(R.id.btnRegistrar)
        tvGreeting   = findViewById(R.id.tvGreeting)

        // Mostrar saludo según la hora
        tvGreeting.text = getGreeting()

        btnIngresar.setOnClickListener { validarYIngresar() }
        btnRegistrar.setOnClickListener { handleRegistrar() }
    }

    // -----------------------------------------------------------------
    // Saludo según la hora del día
    // -----------------------------------------------------------------
    private fun getGreeting(): String {
        return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 6..11  -> "¡Buenos días!"
            in 12..17 -> "¡Buenas tardes!"
            else      -> "¡Buenas noches!"
        }
    }

    // -----------------------------------------------------------------
    // Validación y flujo de ingreso
    // -----------------------------------------------------------------
    private fun validarYIngresar() {
        val usuario  = etUsuario.text?.toString()?.trim() ?: ""
        val password = etPassword.text?.toString() ?: ""

        // Limpiar errores previos
        tilUsuario.error  = null
        tilPassword.error = null

        var hayError = false

        // Validar formato de correo
        if (!esCorreoValido(usuario)) {
            tilUsuario.error = "Ingresa un correo electrónico válido"
            hayError = true
        }

        // Validar contraseña
        val errorPassword = validarPassword(password)
        if (errorPassword != null) {
            // Mostrar modal con detalle del error de contraseña
            mostrarModalPasswordInvalido(errorPassword)
            hayError = true
        }

        if (!hayError) {
            // Credenciales válidas → mostrar bienvenida
            AlertDialog.Builder(this)
                .setTitle("✅ Acceso concedido")
                .setMessage("¡Bienvenido!")
                .setPositiveButton("Aceptar", null)
                .show()
        }
    }

    // -----------------------------------------------------------------
    // Validar correo electrónico (patrón RFC estándar simplificado)
    // -----------------------------------------------------------------
    private fun esCorreoValido(correo: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()
    }

    // -----------------------------------------------------------------
    // Validar contraseña:
    //   • Al menos 1 mayúscula
    //   • Al menos 1 minúscula
    //   • Al menos 1 número
    //   • Al menos 1 carácter especial
    // Devuelve null si es válida, o un mensaje descriptivo si no lo es.
    // -----------------------------------------------------------------
    private fun validarPassword(pass: String): String? {
        val errores = mutableListOf<String>()

        if (pass.none { it.isUpperCase() })                       errores += "• Una letra mayúscula"
        if (pass.none { it.isLowerCase()})                       errores += "• Una letra minúscula"
        if (pass.none { it.isDigit() })                           errores += "• Un número"
        if (pass.none { !it.isLetterOrDigit() && !it.isWhitespace() }) errores += "• Un carácter especial (ej. @, #, \$, !)"

        return if (errores.isEmpty()) null
        else "La contraseña debe contener al menos:\n\n${errores.joinToString("\n")}"
    }

    // -----------------------------------------------------------------
    // Modal de contraseña inválida
    // -----------------------------------------------------------------
    private fun mostrarModalPasswordInvalido(mensaje: String) {
        AlertDialog.Builder(this)
            .setTitle("⚠️ Contraseña inválida")
            .setMessage(mensaje)
            .setPositiveButton("Entendido", null)
            .setCancelable(true)
            .show()
    }

    // -----------------------------------------------------------------
    // Acción del botón Registrar (placeholder)
    // -----------------------------------------------------------------
    private fun handleRegistrar() {
        val usuario  = etUsuario.text?.toString()?.trim() ?: ""
        val password = etPassword.text?.toString() ?: ""

        tilUsuario.error  = null
        tilPassword.error = null

        var hayError = false

        if (!esCorreoValido(usuario)) {
            tilUsuario.error = "Ingresa un correo electrónico válido"
            hayError = true
        }

        val errorPassword = validarPassword(password)
        if (errorPassword != null) {
            mostrarModalPasswordInvalido(errorPassword)
            hayError = true
        }

        if (!hayError) {
            AlertDialog.Builder(this)
                .setTitle("📋 Registro")
                .setMessage("Registro completado para:\n$usuario\n\nBienvenido a Banco Móvil.")
                .setPositiveButton("Aceptar", null)
                .show()
        }
    }
}
