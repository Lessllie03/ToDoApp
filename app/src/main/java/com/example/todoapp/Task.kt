package com.example.todoapp

import androidx.room.Entity
import androidx.room.PrimaryKey

// @Entity, convierte esta clase en una tabla de base de datos
@Entity(tableName = "tabla_tareas")
data class Task(
    // @PrimaryKey(autoGenerate = true) hace que cada tarea tenga un número de ID único y automático (1, 2, 3...)
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    // Aquí se guardará el texto que el usuario escriba
    val nombreTarea: String
)