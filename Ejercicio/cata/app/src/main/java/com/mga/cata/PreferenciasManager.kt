package com.mga.cata

import android.content.Context
import android.content.SharedPreferences
import org.json.JSONArray
import org.json.JSONObject

/**
 * Gestiona la persistencia del catálogo en SharedPreferences.
 * Cada producto se serializa como JSON dentro de un JSONArray
 * y se almacena en una sola clave "catalogo_productos".
 */

class PreferenciasManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        "com.mga.cata_catalogo", Context.MODE_PRIVATE
    )

    companion object {
        private const val CLAVE_CATALOGO = "catalogo_productos"
    }

    fun guardarProductos(lista: List<Producto>) {
        val jsonArray = JSONArray()
        lista.forEach { producto ->
            val obj = JSONObject().apply {
                put("id", producto.id)
                put("nombre", producto.nombre)
                put("cantidad", producto.cantidad)
                put("precio", producto.precio)
            }
            jsonArray.put(obj)
        }
        prefs.edit().putString(CLAVE_CATALOGO, jsonArray.toString()).apply()
    }

    fun cargarProductos(): MutableList<Producto> {
        val jsonString = prefs.getString(CLAVE_CATALOGO, "[]") ?: "[]"
        val lista = mutableListOf<Producto>()
        val jsonArray = JSONArray(jsonString)
        for (i in 0 until jsonArray.length()) {
            val obj = jsonArray.getJSONObject(i)
            lista.add(
                Producto(
                    id = obj.getString("id"),
                    nombre = obj.getString("nombre"),
                    cantidad = obj.getInt("cantidad"),
                    precio = obj.getDouble("precio")
                )
            )
        }
        return lista
    }

    fun limpiarTodo() {
        prefs.edit().remove(CLAVE_CATALOGO).apply()
    }
}