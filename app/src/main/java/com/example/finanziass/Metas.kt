package com.example.finanziass

import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import kotlin.math.min

class MetasFragment : Fragment() {

    private lateinit var containerMetas: LinearLayout

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.metas, container, false)

        containerMetas = view.findViewById(R.id.containerMetas)
        val btnAgregarMeta = view.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnAgregarMeta)

        btnAgregarMeta.setOnClickListener { mostrarDialogAgregarMeta() }

        // Mostrar metas existentes al iniciar
        (activity as? dash)?.listaMetas?.forEach { agregarMetaDinamica(it) }

        return view
    }

    private fun mostrarDialogAgregarMeta() {
        val layout = LinearLayout(requireContext())
        layout.orientation = LinearLayout.VERTICAL
        layout.setPadding(40, 30, 40, 10)

        val etNombre = EditText(requireContext())
        etNombre.hint = "Nombre de la meta"

        val etMonto = EditText(requireContext())
        etMonto.hint = "Monto"
        etMonto.inputType = InputType.TYPE_CLASS_NUMBER

        layout.addView(etNombre)
        layout.addView(etMonto)

        AlertDialog.Builder(requireContext())
            .setTitle("Agregar Meta")
            .setView(layout)
            .setPositiveButton("Agregar") { _, _ ->
                val nombre = etNombre.text.toString().trim()
                val monto = etMonto.text.toString().trim().toIntOrNull() ?: 0
                if (nombre.isNotEmpty() && monto > 0) {
                    val meta = Meta(nombre, monto, 0)
                    (activity as? dash)?.listaMetas?.add(meta)
                    agregarMetaDinamica(meta)
                } else {
                    Toast.makeText(requireContext(), "Completa los campos correctamente", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun agregarMetaDinamica(meta: Meta) {
        val itemView = layoutInflater.inflate(R.layout.item_meta, containerMetas, false)

        val tvNombre = itemView.findViewById<TextView>(R.id.tvNombreMeta)
        val tvMonto = itemView.findViewById<TextView>(R.id.tvMontoMeta)
        val progressBar = itemView.findViewById<ProgressBar>(R.id.progresoMeta)
        val tvProgreso = itemView.findViewById<TextView>(R.id.tvProgresoMeta)
        val btnEliminar = itemView.findViewById<com.google.android.material.button.MaterialButton>(R.id.btnEliminarMeta)

        tvNombre.text = meta.nombre
        tvMonto.text = "Meta: $${meta.monto}"
        progressBar.progress = meta.progreso
        tvProgreso.text = "${meta.progreso}% completado"

        // Actualiza la barra de progreso según el balance
        val balance = (activity as? dash)?.balanceCLP ?: 0.0
        val porcentaje = min((balance / meta.monto * 100).toInt(), 100)
        progressBar.progress = porcentaje
        tvProgreso.text = "$porcentaje% completado"

        btnEliminar.setOnClickListener {
            containerMetas.removeView(itemView)
            (activity as? dash)?.listaMetas?.remove(meta)
        }

        containerMetas.addView(itemView)
    }
}
