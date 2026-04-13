package com.mga.cata

data class Producto(
    val id: String,
    val nombre: String,
    val cantidad: Int,
    val precio: Double
) {
    fun subtotal(): Double = cantidad * precio
}