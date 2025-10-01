package com.example.finanziass

import android.content.Intent
import android.os.Bundle
import android.text.InputType
import android.widget.*
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import kotlin.math.min

class dash : AppCompatActivity() {

    var balanceCLP = 0.0
    var moneda = "CLP"

    val listaMetas = mutableListOf<Meta>()

    private val tasaUSD = 1000.0
    private val tasaEUR = 1100.0

    private lateinit var tvBalance: TextView
    private lateinit var tvNombreUsuario: TextView
    private lateinit var tvCorreoUsuario: TextView

    private val perfilLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { renderUsuarioDesdePrefs() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dash)

        tvBalance = findViewById(R.id.tvBalance)
        tvNombreUsuario = findViewById(R.id.tvNombreUsuario)
        tvCorreoUsuario = findViewById(R.id.tvCorreoUsuario)

        val btnEditarPerfil = findViewById<MaterialButton>(R.id.btnEditarPerfil)
        val btnIngresos = findViewById<MaterialButton>(R.id.btnIngresos)
        val btnGastos = findViewById<MaterialButton>(R.id.btnGastos)
        val btnMetas = findViewById<MaterialButton>(R.id.btnMetas)
        val btnCalculadora = findViewById<MaterialButton>(R.id.btnCalculadora)

        intent.getStringExtra("nombre")?.let { Prefs.setNombre(this, it) }
        intent.getStringExtra("correo")?.let { Prefs.setCorreo(this, it) }
        renderUsuarioDesdePrefs()

        actualizarBalance()

        tvBalance.setOnClickListener { mostrarDialogEditarBalance() }

        // Fragment ingresos cuando lo presionas abre o incia el llamado del fragment
        mostrarFragment(IngresosFragment())
        btnIngresos.setOnClickListener { mostrarFragment(IngresosFragment()) }
        btnGastos.setOnClickListener { mostrarFragment(GastosFragment()) }
        btnMetas.setOnClickListener { mostrarFragment(MetasFragment()) }

        // Fragment perfil cuando lo presionas abre o incia el llamado del fragment
        btnEditarPerfil.setOnClickListener {
            val i = Intent(this, Perfil::class.java)
            perfilLauncher.launch(i)
        }

        // Fragment calculadora cuando lo presionas abre o incia el llamado del fragment
        btnCalculadora.setOnClickListener {
            mostrarFragment(CalculadoraFragment(), addToBackStack = true)
        }
    }

    override fun onResume() {
        super.onResume()
        renderUsuarioDesdePrefs()
    }

    private fun renderUsuarioDesdePrefs() {
        val nombre = Prefs.getNombre(this)
        val correo = Prefs.getCorreo(this)
        tvNombreUsuario.text = "Hola, $nombre 👋"
        tvCorreoUsuario.text = correo
    }

    private fun mostrarFragment(fragment: Fragment, addToBackStack: Boolean = false) {
        val tx = supportFragmentManager.beginTransaction()
            .replace(R.id.contenedorFragmentDash, fragment)
        if (addToBackStack) tx.addToBackStack(null)
        tx.commit()
    }

    private fun mostrarDialogEditarBalance() {
        val editText = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            setText(String.format("%.2f", obtenerBalanceEnMoneda(balanceCLP, moneda)))
        }

        val spinner = Spinner(this).apply {
            val divisas = arrayOf("CLP", "USD", "EUR")
            adapter = ArrayAdapter(this@dash, android.R.layout.simple_spinner_dropdown_item, divisas)
            setSelection(divisas.indexOf(moneda))
            onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
                override fun onItemSelected(parent: AdapterView<*>, view: android.view.View?, position: Int, id: Long) {
                    val divisas = arrayOf("CLP", "USD", "EUR")
                    val nuevaDivisa = divisas[position]
                    val valorActual = editText.text.toString().toDoubleOrNull() ?: 0.0
                    val valorCLP = when (moneda) {
                        "CLP" -> valorActual
                        "USD" -> valorActual * tasaUSD
                        "EUR" -> valorActual * tasaEUR
                        else -> valorActual
                    }
                    val valorConvertido = when (nuevaDivisa) {
                        "CLP" -> valorCLP
                        "USD" -> valorCLP / tasaUSD
                        "EUR" -> valorCLP / tasaEUR
                        else -> valorCLP
                    }
                    editText.setText(String.format("%.2f", valorConvertido))
                }
                override fun onNothingSelected(parent: AdapterView<*>) {}
            }
        }

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(50, 40, 50, 10)
            addView(editText)
            addView(spinner)
        }

        AlertDialog.Builder(this)
            .setTitle("Editar Balance")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                val inputStr = editText.text.toString()
                if (inputStr.isNotEmpty()) {
                    val input = inputStr.toDoubleOrNull() ?: 0.0
                    val divisaSeleccionada = spinner.selectedItem.toString()
                    balanceCLP = when (divisaSeleccionada) {
                        "CLP" -> input
                        "USD" -> input * tasaUSD
                        "EUR" -> input * tasaEUR
                        else -> input
                    }
                    moneda = divisaSeleccionada
                    actualizarBalance()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun obtenerBalanceEnMoneda(valorCLP: Double, divisa: String): Double =
        when (divisa) {
            "CLP" -> valorCLP
            "USD" -> valorCLP / tasaUSD
            "EUR" -> valorCLP / tasaEUR
            else -> valorCLP
        }

    private fun formatearBalance(valorCLP: Double, divisa: String): String {
        val valor = obtenerBalanceEnMoneda(valorCLP, divisa)
        return when (divisa) {
            "CLP" -> "$${String.format("%,.0f", valor)}"
            "USD" -> "$${String.format("%,.2f", valor)}"
            "EUR" -> "€${String.format("%,.2f", valor)}"
            else -> "$${String.format("%,.2f", valor)}"
        }
    }

    fun agregarIngreso(monto: Double) {
        balanceCLP += monto
        actualizarBalance()
    }

    fun agregarGasto(monto: Double) {
        balanceCLP -= monto
        actualizarBalance()
    }

    fun actualizarBalance() {
        tvBalance.text = formatearBalance(balanceCLP, moneda)
        actualizarProgresoMetas()
    }

    fun actualizarProgresoMetas() {
        listaMetas.forEach { meta ->
            val porcentaje = min((balanceCLP / meta.monto * 100).toInt(), 100)
            meta.progreso = porcentaje
        }
    }
}
