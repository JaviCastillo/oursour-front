package com.example.oursour.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pedidos")
data class Pedido(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val total: Int,
    val fecha: Long,
    val usuarioId: Int = 0,
    val usuarioEmail: String = "",
    val estado: String = "SOLICITADO"
)