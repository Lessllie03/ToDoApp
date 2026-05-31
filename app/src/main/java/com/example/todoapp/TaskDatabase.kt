package com.example.todoapp

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

// @Database le indica a Android cuáles son las tablas que va a guardar (en este caso, Task)
@Database(entities = [Task::class], version = 1, exportSchema = false)
abstract class TaskDatabase : RoomDatabase() {

    // Aquí conectamos la base de datos con nuestro "mesero" (DAO)
    abstract fun taskDao(): TaskDao

    // Este bloque 'companion object' es un truco de seguridad de Android.
    // Sirve para asegurarnos de que no se abran dos bases de datos al mismo tiempo por accidente.
    companion object {
        @Volatile
        private var INSTANCE: TaskDatabase? = null

        fun getDatabase(context: Context): TaskDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "base_datos_tareas_nueva" // Este es el nombre del archivito que se guardará en el celular
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}