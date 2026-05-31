package com.example.todoapp

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Inicialización de la Base de Datos Room.
        // Aquí mando a llamar a mi clase TaskDatabase para crear/abrir la base de datos local
        // en el celular y extraigo el DAO para poder hacer consultas.
        val baseDatos = TaskDatabase.getDatabase(this)
        val dao = baseDatos.taskDao()

        setContent {
            MaterialTheme {
                // Apliqué un estilo Pop Art con colores saturados para mejorar la UI/UX
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = Color(0xFFFFEB3B)
                ) {
                    PantallaTareas(dao)
                }
            }
        }
    }
}

@Composable
fun PantallaTareas(dao: TaskDao) {
    // Uso de Flow para actualizar la lista automáticamente.
    // Al usar collectAsState(), le digo a la interfaz que "escuche" los cambios en Room.
    // Si la base de datos cambia, la lista se redibuja sola sin recargar la pantalla.
    val listaTareas by dao.obtenerTodasLasTareas().collectAsState(initial = emptyList())

    // Variable de estado que guarda lo que el usuario va tecleando en tiempo real.
    var textoNuevaTarea by remember { mutableStateOf("") }

    // CoroutineScope: Lo necesito para lanzar tareas pesadas (como guardar en la BD)
    // en segundo plano, para que la pantalla principal no se trabe ni se congele.
    val scope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Text(
            text = "MIS TAREAS",
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Black,
            color = Color.Black
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {

            // Permite al usuario escribir una tarea.
            // Esta es la cajita (OutlinedTextField) que captura el texto.
            OutlinedTextField(
                value = textoNuevaTarea,
                onValueChange = { textoNuevaTarea = it },
                label = { Text("Escribe una tarea...", color = Color.Black, fontWeight = FontWeight.Bold) },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Color.Black,
                    unfocusedBorderColor = Color.Black,
                    focusedTextColor = Color.Black,
                    unfocusedTextColor = Color.Black
                )
            )

            Spacer(modifier = Modifier.width(12.dp))

            // Botón para guardar y lograr la persistencia de datos.
            Button(
                onClick = {
                    // Resolución de bug Congelo el texto en una variable local (textoCongelado) para asegurar que
                    // no se borre de la cajita antes de que el hilo en segundo plano logre guardarlo.
                    val textoCongelado = textoNuevaTarea
                    if (textoCongelado.isNotBlank()) {

                        // Lanzo el proceso de guardado en el hilo de operaciones (Dispatchers.IO)
                        // para que la tarea se escriba físicamente en el almacenamiento del celular.
                        scope.launch(Dispatchers.IO) {
                            dao.insertarTarea(Task(nombreTarea = textoCongelado))
                        }

                        // Limpio la cajita de texto lista para la siguiente tarea
                        textoNuevaTarea = ""
                    }
                },
                shape = RoundedCornerShape(8.dp),
                border = BorderStroke(3.dp, Color.Black),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00E5FF))
            ) {
                Text("¡Guardar!", fontWeight = FontWeight.Black, color = Color.Black)
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Renderizado de las tareas guardadas.
        // Uso LazyColumn porque es óptimo y solo dibuja los elementos que caben en la pantalla.
        LazyColumn(
            modifier = Modifier.fillMaxSize()
        ) {
            items(listaTareas) { tarea ->

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(4.dp, Color.Black),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFF4081)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
                ) {
                    Text(
                        // Mando a imprimir el nombre de la tarea (Entity) y lo pongo en mayúsculas
                        text = tarea.nombreTarea.uppercase(),
                        modifier = Modifier.padding(20.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }
    }
}