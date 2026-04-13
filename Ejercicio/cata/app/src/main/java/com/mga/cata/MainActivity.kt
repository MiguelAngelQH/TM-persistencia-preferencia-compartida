package com.mga.cata

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : AppCompatActivity() {

    private lateinit var recyclerView: RecyclerView
    private lateinit var txtTotal: TextView
    private lateinit var txtContador: TextView
    private lateinit var layoutVacio: View
    private lateinit var adapter: ProductoAdapter
    private lateinit var manager: PreferenciasManager
    private var listaCatalogo: MutableList<Producto> = mutableListOf()

    private val lanzadorAgregar = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            recargarCatalogo()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        manager = PreferenciasManager(this)

        recyclerView = findViewById(R.id.recyclerView)
        txtTotal = findViewById(R.id.txtTotal)
        txtContador = findViewById(R.id.txtContador)
        layoutVacio = findViewById(R.id.layoutVacio)

        recyclerView.layoutManager = LinearLayoutManager(this)
        adapter = ProductoAdapter(listaCatalogo) { producto ->
            confirmarEliminacion(producto)
        }
        recyclerView.adapter = adapter

        findViewById<Button>(R.id.btnAgregar).setOnClickListener {
            lanzadorAgregar.launch(Intent(this, AgregarProductoActivity::class.java))
        }

        findViewById<Button>(R.id.btnLimpiar).setOnClickListener {
            confirmarLimpiar()
        }

        recargarCatalogo()
    }

    private fun recargarCatalogo() {
        listaCatalogo = manager.cargarProductos()
        adapter.actualizarLista(listaCatalogo)
        actualizarUI()
    }

    private fun actualizarUI() {
        val total = listaCatalogo.sumOf { it.subtotal() }
        val cantidad = listaCatalogo.size

        txtTotal.text = "S/ %.2f".format(total)
        txtContador.text = "$cantidad item${if (cantidad != 1) "s" else ""}"

        if (listaCatalogo.isEmpty()) {
            layoutVacio.visibility = View.VISIBLE
            recyclerView.visibility = View.GONE
        } else {
            layoutVacio.visibility = View.GONE
            recyclerView.visibility = View.VISIBLE
        }
    }

    private fun confirmarEliminacion(producto: Producto) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar producto")
            .setMessage("¿Eliminar \"${producto.nombre}\" del catálogo?")
            .setPositiveButton("Eliminar") { _, _ ->
                listaCatalogo.remove(producto)
                manager.guardarProductos(listaCatalogo)
                adapter.actualizarLista(listaCatalogo)
                actualizarUI()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun confirmarLimpiar() {
        if (listaCatalogo.isEmpty()) return
        AlertDialog.Builder(this)
            .setTitle("Limpiar catálogo")
            .setMessage("¿Seguro que deseas eliminar todos los productos?")
            .setPositiveButton("Sí, limpiar") { _, _ ->
                manager.limpiarTodo()
                recargarCatalogo()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }
}