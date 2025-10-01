package com.example.finanziass

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

object MovStore {

    private const val PREFS = "finanzia_prefs"
    private const val KEY_INGRESOS = "ingresos_json"
    private const val KEY_GASTOS = "gastos_json"

    private fun prefs(ctx: Context) =
        ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    private fun nowString(): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return sdf.format(Date())
    }

    // ---------- Ingresos ----------
    fun addIngreso(ctx: Context, monto: Double, desc: String): Movimiento {
        val mov = Movimiento(monto = monto, desc = desc, fecha = nowString())
        val lista = getIngresos(ctx).toMutableList()
        lista.add(0, mov) // arriba el más nuevo
        saveList(ctx, KEY_INGRESOS, lista)
        return mov
    }

    fun getIngresos(ctx: Context): List<Movimiento> =
        loadList(ctx, KEY_INGRESOS)

    // ---------- Gastos ----------
    fun addGasto(ctx: Context, monto: Double, desc: String): Movimiento {
        val mov = Movimiento(monto = monto, desc = desc, fecha = nowString())
        val lista = getGastos(ctx).toMutableList()
        lista.add(0, mov)
        saveList(ctx, KEY_GASTOS, lista)
        return mov
    }

    fun getGastos(ctx: Context): List<Movimiento> =
        loadList(ctx, KEY_GASTOS)

    // ---------- Utilidades JSON ----------
    private fun saveList(ctx: Context, key: String, list: List<Movimiento>) {
        val arr = JSONArray()
        list.forEach { m ->
            val o = JSONObject()
            o.put("id", m.id)
            o.put("monto", m.monto)
            o.put("desc", m.desc)
            o.put("fecha", m.fecha)
            arr.put(o)
        }
        prefs(ctx).edit().putString(key, arr.toString()).apply()
    }

    private fun loadList(ctx: Context, key: String): List<Movimiento> {
        val txt = prefs(ctx).getString(key, "[]") ?: "[]"
        val arr = JSONArray(txt)
        val out = mutableListOf<Movimiento>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                Movimiento(
                    id = o.optLong("id"),
                    monto = o.optDouble("monto", 0.0),
                    desc = o.optString("desc", ""),
                    fecha = o.optString("fecha", "")
                )
            )
        }
        return out
    }

    // Formateo simple de moneda local
    fun fmtCLP(value: Double): String {
        val nf = NumberFormat.getCurrencyInstance(Locale("es", "CL"))
        return nf.format(value)
    }
}
