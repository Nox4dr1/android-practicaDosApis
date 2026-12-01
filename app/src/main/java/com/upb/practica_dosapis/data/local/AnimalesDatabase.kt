package com.upb.practica_dosapis.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * La base de datos de la app (archivo "animales.db" en el teléfono).
 * Versión 1: favoritos. Versión 2: se agregan las cachés de animales y lugares.
 */
@Database(
    entities = [
        FavoritoEntity::class,
        AnimalCacheEntity::class,
        LugarCacheEntity::class
    ],
    version = 2,                                  // v2: se agregaron las cachés
    exportSchema = false
)
abstract class AnimalesDatabase : RoomDatabase() {

    abstract fun favoritoDao(): FavoritoDao
    abstract fun animalCacheDao(): AnimalCacheDao
    abstract fun lugarCacheDao(): LugarCacheDao

    companion object {
        @Volatile
        private var instancia: AnimalesDatabase? = null

        /** De la versión 1 a la 2: crea las 2 tablas de caché SIN tocar "favoritos". */
        private val MIGRACION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `animales_cache` (" +
                            "`nombreCientifico` TEXT NOT NULL, " +
                            "`nombreComun` TEXT, " +
                            "`lugar` TEXT NOT NULL, " +
                            "`wikiLink` TEXT, " +
                            "`imagenSrc` TEXT NOT NULL, " +
                            "`descripcion` TEXT, " +
                            "`ultimoRegistro` TEXT NOT NULL, " +
                            "PRIMARY KEY(`nombreCientifico`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `lugares_cache` (" +
                            "`consulta` TEXT NOT NULL, " +
                            "`nombre` TEXT NOT NULL, " +
                            "`latitud` REAL, " +
                            "`longitud` REAL, " +
                            "`poblacion` INTEGER, " +
                            "`pais` TEXT, " +
                            "`codigoPais` TEXT, " +
                            "PRIMARY KEY(`consulta`))"
                )
            }
        }

        // Singleton
        fun obtener(context: Context): AnimalesDatabase =
            instancia ?: synchronized(this) {
                instancia ?: Room.databaseBuilder(
                    context.applicationContext,
                    AnimalesDatabase::class.java,
                    "animales.db"
                )
                    .addMigrations(MIGRACION_1_2)
                    .build()
                    .also { instancia = it }
            }
    }
}