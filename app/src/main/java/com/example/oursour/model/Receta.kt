package com.example.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recetas")
data class Receta(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val nombre: String,
    val etiqueta: String,
    val ingredientes: String,
    val pasos: String,
    val colorHex: Long,
    val productoId: List<Int>,
    val busquedas: Int = 0
)