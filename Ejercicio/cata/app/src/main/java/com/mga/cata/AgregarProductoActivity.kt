package com.mga.cata

import android.app.Activity
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import java.util.UUID

class AgregarProductoActivity : AppCompatActivity() {

    private lateinit var etNombre: EditText
    private lateinit var etCantidad: EditText
    private lateinit var etPrecio: EditText

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_agregar_producto)

        etNombre = findViewById(R.id.etNombre)
        etCantidad = findViewById(R.id.etCantidad)
        etPrecio = findViewById(R.id.etPrecio)

        findViewById<Button>(R.id.btnCancelar).setOnClickListener {
            setResult(Activity.RESULT_CANCELED)
            finish()
        }

        findViewById<Button>(R.id.btnGuardar).setOnClickListener {
            guardarProducto()
        }
    }

    private fun guardarProducto() {
        val nombre = etNombre.text.toString().trim()
        val cantidadStr = etCantidad.text.toString().trim()
        val precioStr = etPrecio.text.toString().trim()

        // Validaciones
        if (nombre.isEmpty()) {
            etNombre.error = "Ingresa el nombre del producto"
            return
        }
        if (cantidadStr.isEmpty()) {
            etCantidad.error = "Ingresa la cantidad"
            return
        }
        if (precioStr.isEmpty()) {
            etPrecio.error = "Ingresa el precio"
            return
        }

        val cantidad = cantidadStr.toIntOrNull()
        if (cantidad == null || cantidad <= 0) {
            etCantidad.error = "La cantidad debe ser mayor a 0"
            return
        }

        val precio = precioStr.toDoubleOrNull()
        if (precio == null || precio <= 0.0) {
            etPrecio.error = "El precio debe ser mayor a 0"
            return
        }

        val nuevoProducto = Producto(
            id = UUID.randomUUID().toString(),
            nombre = nombre,
            cantidad = cantidad,
            precio = precio
        )

        // Cargar lista actual, agregar y guardar
        val manager = PreferenciasManager(this)
        val lista = manager.cargarProductos()
        lista.add(nuevoProducto)
        manager.guardarProductos(lista)

        Toast.makeText(this, "✅ Producto guardado", Toast.LENGTH_SHORT).show()
        setResult(Activity.RESULT_OK)
        finish()
    }
}