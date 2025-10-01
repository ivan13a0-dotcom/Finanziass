package com.example.finanziass

import android.os.Bundle
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.*
import android.widget.*
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import java.util.*

class IngresosFragment : Fragment() {

    private lateinit var lv: ListView
    private lateinit var etBuscar: EditText
    private lateinit var adapter: ArrayAdapter<String>
    private var base: MutableList<Movimiento> = mutableListOf() // todos
    private var filtrada: MutableList<Movimiento> = mutableListOf() // vista

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        val v = inflater.inflate(R.layout.fragment_ingresos, container, false)

        lv = v.findViewById(R.id.lvIngresos)
        etBuscar = v.findViewById(R.id.etBuscarIngresos)
        val btnAgregar = v.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAgregarIngreso)

        // Cargar desde prefs
        base = MovStore.getIngresos(requireContext()).toMutableList()
        filtrada = base.toMutableList()

        adapter = ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, mapToStrings(filtrada))
        lv.adapter = adapter

        etBuscar.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                filtrar(s?.toString().orEmpty())
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        btnAgregar.setOnClickListener { mostrarDialogoIngreso() }

        return v
    }

    private fun mapToStrings(list: List<Movimiento>): MutableList<String> {
        val out = mutableListOf<String>()
        list.forEach {
            val linea = "${MovStore.fmtCLP(it.monto)} — ${it.desc.ifBlank { "Sin descripción" }}\n${it.fecha}"
            out.add(linea)
        }
        return out
    }

    private fun filtrar(q: String) {
        val qLower = q.lowercase(Locale.getDefault())
        filtrada = base.filter { m ->
            m.desc.lowercase(Locale.getDefault()).contains(qLower) ||
                    MovStore.fmtCLP(m.monto).lowercase(Locale.getDefault()).contains(qLower) ||
                    m.fecha.lowercase(Locale.getDefault()).contains(qLower)
        }.toMutableList()

        adapter.clear()
        adapter.addAll(mapToStrings(filtrada))
        adapter.notifyDataSetChanged()
    }

    private fun refrescarLista() {
        // recargar de prefs para mantener consistencia si otro lugar cambia data
        base = MovStore.getIngresos(requireContext()).toMutableList()
        filtrar(etBuscar.text?.toString().orEmpty())
        if (etBuscar.text.isNullOrEmpty()) {
            adapter.clear()
            adapter.addAll(mapToStrings(base))
        }
        adapter.notifyDataSetChanged()
    }

    private fun mostrarDialogoIngreso() {
        val etMonto = EditText(requireContext()).apply {
            hint = "Monto"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etDesc = EditText(requireContext()).apply {
            hint = "Descripción (opcional)"
            inputType = InputType.TYPE_CLASS_TEXT
        }

        val layout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (16 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad / 2, pad, pad / 2)
            addView(etMonto)
            addView(etDesc)
        }

        AlertDialog.Builder(requireContext())
            .setTitle("Nuevo ingreso")
            .setView(layout)
            .setPositiveButton("Guardar") { _, _ ->
                val monto = etMonto.text.toString().replace(",", "").toDoubleOrNull() ?: 0.0
                val desc = etDesc.text.toString().trim()
                if (monto > 0) {
                    // Guardar local
                    MovStore.addIngreso(requireContext(), monto, desc)
                    // Actualizar balance en el dash
                    (activity as? dash)?.agregarIngreso(monto)
                    // Refrescar lista
                    refrescarLista()
                    Toast.makeText(requireContext(), "Ingreso agregado", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(requireContext(), "Monto inválido", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}
