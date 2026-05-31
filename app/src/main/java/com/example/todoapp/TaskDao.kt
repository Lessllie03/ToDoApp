package com.example.todoapp

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

// @Dao le dice a Android que este es nuestro "mesero"
@Dao
interface TaskDao {

    // @Insert le enseña a guardar una tarea nueva en la base de datos
    @Insert
    suspend fun insertarTarea(tarea: Task)

    // @Query le enseña a buscar todas las tareas.
    // Usar Flow hace que la lista se actualice SOLA en la pantalla si hay cambios.
    @Query("SELECT * FROM tabla_tareas ORDER BY id DESC")
    fun obtenerTodasLasTareas(): Flow<List<Task>>
}