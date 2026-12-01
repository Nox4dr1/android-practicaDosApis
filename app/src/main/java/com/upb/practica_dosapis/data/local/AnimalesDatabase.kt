package com.upb.practica_dosapis.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// La base de datos de la app (archivo "animales.db" en el teléfono).

@Database(entities = [FavoritoEntity::class], version = 1, exportSchema = false)
abstract class AnimalesDatabase : RoomDatabase() {

    /** Room escribe la implementación; aquí solo se declara. */
    abstract fun favoritoDao(): FavoritoDao

    companion object {
        @Volatile
        private var instancia: AnimalesDatabase? = null

        // Singleton
        fun obtener(context: Context): AnimalesDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnimalesDatabase::class.java,
                    "animales.db"
                ).build().also { instancia = it }
            }
    }
}