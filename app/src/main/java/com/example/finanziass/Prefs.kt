package com.example.finanziass

import android.content.Context

object Prefs {
    private const val FILE = "finanziass_prefs"
    private const val KEY_NOMBRE = "nombre"
    private const val KEY_CORREO = "correo"

    fun getNombre(context: Context): String =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY_NOMBRE, "Usuario") ?: "Usuario"

    fun getCorreo(context: Context): String =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .getString(KEY_CORREO, "usuario@email.com") ?: "usuario@email.com"

    fun setNombre(context: Context, value: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit().putString(KEY_NOMBRE, value).apply()
    }

    fun setCorreo(context: Context, value: String) {
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)
            .edit().putString(KEY_CORREO, value).apply()
    }
}
