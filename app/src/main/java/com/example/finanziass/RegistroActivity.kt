package com.example.finanziass

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.InputFilter
import android.text.TextWatcher
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class RegistroActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etCorreo: EditText
    private lateinit var etPassword: EditText
    private lateinit var etConfirmPassword: EditText
    private lateinit var btnRegistrar: Button

    companion object {
        var registeredName: String? = null
        var registeredEmail: String? = null
        var registeredPass: String? = null
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registrar)

        etNombre = findViewById(R.id.etNombre)
        etCorreo = findViewById(R.id.etCorreo)
        etPassword = findViewById(R.id.etPassword)
        etConfirmPassword = findViewById(R.id.etConfirmPassword)
        btnRegistrar = findViewById(R.id.btnRegistrar)

        // Nombre: solo letras y espacios, máximo 20
        etNombre.filters = arrayOf(
            InputFilter.LengthFilter(20),
            InputFilter { source, _, _, _, _, _ ->
                if (source.matches(Regex("[a-zA-Z ]+"))) source else ""
            }
        )
        etNombre.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty()) etNombre.error = "El nombre es obligatorio"
                else etNombre.error = null
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Correo: debe contener @ y terminar en .com
        etCorreo.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.isNullOrEmpty()) etCorreo.error = "El correo es obligatorio"
                else if (!s.contains("@") || !s.endsWith(".com")) etCorreo.error = "Correo inválido"
                else etCorreo.error = null
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Contraseña: 6-15, primera mayúscula y un signo
        etPassword.filters = arrayOf(InputFilter.LengthFilter(15))
        etPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                val pass = s.toString()
                when {
                    pass.isEmpty() -> etPassword.error = "Contraseña obligatoria"
                    pass.length < 6 -> etPassword.error = "Mínimo 6 caracteres"
                    !pass[0].isUpperCase() -> etPassword.error = "Debe iniciar con mayúscula"
                    !pass.contains(Regex("[!@#\$%^&*(),.?\":{}|<>]")) -> etPassword.error = "Debe tener un signo"
                    else -> etPassword.error = null
                }
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Confirmar contraseña
        etConfirmPassword.addTextChangedListener(object : TextWatcher {
            override fun afterTextChanged(s: Editable?) {
                if (s.toString() != etPassword.text.toString()) etConfirmPassword.error = "No coinciden"
                else etConfirmPassword.error = null
            }
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
        })

        // Botón Registrar
        btnRegistrar.setOnClickListener {
            if (etNombre.error != null || etCorreo.error != null ||
                etPassword.error != null || etConfirmPassword.error != null
            ) {
                Toast.makeText(this, "Corrige los errores antes de continuar", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            registeredName = etNombre.text.toString().trim()
            registeredEmail = etCorreo.text.toString().trim()
            registeredPass = etPassword.text.toString()

            Toast.makeText(this, "Registro exitoso", Toast.LENGTH_SHORT).show()

            // Ir a MainActivity (Login)
            val intent = Intent(this, MainActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}
