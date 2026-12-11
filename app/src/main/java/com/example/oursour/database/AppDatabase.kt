package com.example.oursour.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.oursour.dao.IngredienteDao
import com.example.oursour.dao.PedidoDao
import com.example.oursour.dao.ProductoDao
import com.example.oursour.dao.RecetaDao
import com.example.oursour.dao.SyncDao
import com.example.oursour.dao.UsuarioDao
import com.example.oursour.model.Ingrediente
import com.example.oursour.model.Pedido
import com.example.oursour.model.Producto
import com.example.oursour.model.Receta
import com.example.oursour.model.Usuario

@Database(
    entities = [Usuario::class, Producto::class, Receta::class, Pedido::class, Ingrediente::class],
    version = 7,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun recetaDao(): RecetaDao
    abstract fun pedidoDao(): PedidoDao
    abstract fun ingredienteDao(): IngredienteDao
    abstract fun syncDao(): SyncDao

    companion object {
        @Volatile private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase =
            INSTANCE ?: synchronized(this) {
                Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "oursour.db"
                )
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build().also { INSTANCE = it }
            }
    }
}