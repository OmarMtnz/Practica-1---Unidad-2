package com.example.practica1_unidad2

import android.R.id.edit
import android.content.Context
import android.content.res.Configuration
import android.os.Bundle
import android.provider.Settings.Global.putString
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.material3.MaterialTheme.colorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.ImeAction
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("usuario", Context.MODE_PRIVATE)
        val temaGuardado = prefs.getString("tema", "system")

        setContent {
            val systemDark = isSystemInDarkTheme()

            val colorScheme = when (temaGuardado) {
                "dark" -> darkColorScheme()
                "light" -> lightColorScheme()
                else -> if (systemDark) darkColorScheme() else lightColorScheme()
            }

            MaterialTheme(colorScheme = colorScheme) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    RegistroAppConMenu()
                }
            }
        }
    }
}

/** Pantallas disponibles en el menú */
enum class Screen { Registrar, Usuario, AcercaDe, Configuracion }

@Composable
fun RegistroUsuarioApp(modifier: Modifier = Modifier) {
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }
    var mostrarResultado by remember { mutableStateOf(false) }
    val context = LocalContext.current

    if (!mostrarResultado) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = correo,
                onValueChange = { correo = it },
                label = { Text("Correo") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
                value = telefono,
                onValueChange = { telefono = it },
                label = { Text("Teléfono") },
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = {
                if (nombre.isBlank() || correo.isBlank() || telefono.isBlank()) {
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()
                } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches()) {
                    Toast.makeText(context, "Correo inválido", Toast.LENGTH_SHORT).show()
                } else {
                    // Guardar en SharedPreferences
                    val sharedPreferences = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
                    sharedPreferences.edit().apply {
                        putString("nombre", nombre)
                        putString("correo", correo)
                        putString("telefono", telefono)
                        apply()
                    }

                    mostrarResultado = true
                }
            })
            {
                Text("Registrar")
            }
        }
    } else {
        // Mostrar el resultadoResultadoRegistro(nombre, correo, telefono)
        MostrarUsuarioGuardado()
    }
}

@Composable
fun ResultadoRegistro(nombre: String, correo: String, telefono: String) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Nombre: $nombre")
        Text("Correo: $correo")
        Text("Teléfono: $telefono")
    }
}
fun isEmailValid(email: String): Boolean {
    return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
}

@Composable
fun MostrarUsuarioGuardado() {
    val context = LocalContext.current

    val (usuarioData, setUsuarioData) = remember {
        mutableStateOf(Triple("", "", ""))
    }

    var fechaRegistro by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
        val nombre = prefs.getString("nombre", "") ?: ""
        val correo = prefs.getString("correo", "") ?: ""
        val telefono = prefs.getString("telefono", "") ?: ""
        fechaRegistro = prefs.getString("fecha_registro", "") ?: ""
        setUsuarioData(Triple(nombre, correo, telefono))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center
    ) {
        if (usuarioData.first.isNotEmpty()) {
            Text("Nombre: ${usuarioData.first}")
            Text("Correo: ${usuarioData.second}")
            Text("Teléfono: ${usuarioData.third}")
            if (fechaRegistro.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Fecha de registro: $fechaRegistro")
            }
        } else {
            Text("No hay datos de usuario guardados")
        }
    }
}

@Composable
fun AcercaDeScreen() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Registro de Usuario", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))
        Text("Versión: 1.0.0")
        Spacer(modifier = Modifier.height(8.dp))
        Text("Desarrollado por: Omar Martínez")
    }
}
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegistroAppConMenu() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    var currentScreen by remember { mutableStateOf(Screen.Registrar) }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet {
                Text("Menú", modifier = Modifier.padding(16.dp))
                NavigationDrawerItem(
                    label = { Text("Registrar..") },
                    selected = currentScreen == Screen.Registrar,
                    onClick = {
                        currentScreen = Screen.Registrar
                        scope.launch { drawerState.close() }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Usuario") },
                    selected = currentScreen == Screen.Usuario,
                    onClick = {
                        currentScreen = Screen.Usuario
                        scope.launch { drawerState.close() }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Acerca de") },
                    selected = currentScreen == Screen.AcercaDe,
                    onClick = {
                        currentScreen = Screen.AcercaDe
                        scope.launch { drawerState.close() }
                    }
                )
                NavigationDrawerItem(
                    label = { Text("Configuración") },
                    selected = currentScreen == Screen.Configuracion,
                    onClick = {
                        currentScreen = Screen.Configuracion
                        scope.launch { drawerState.close() }
                    }
                )
                Spacer(modifier = Modifier.height(16.dp))
                Divider()
                Spacer(modifier = Modifier.height(16.dp))
                NavigationDrawerItem(
                    label = { Text("Borrar datos", color = MaterialTheme.colorScheme.error) },
                    selected = false,
                    onClick = {
                        val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
                        prefs.edit().clear().apply()
                        Toast.makeText(context, "Datos eliminados", Toast.LENGTH_SHORT).show()
                        scope.launch { drawerState.close() }
                    }
                )
            }
        }
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Registro de Usuario") },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Filled.Menu, contentDescription = "Menú")
                        }
                    }
                )
            }
        ) { padding ->
            Box(Modifier.padding(padding)) {
                when (currentScreen) {
                    Screen.Registrar -> RegistroUsuarioForm(
                        onSaved = {
                            currentScreen = Screen.Usuario
                        }
                    )
                    Screen.Usuario -> MostrarUsuarioGuardado()
                    Screen.AcercaDe -> AcercaDeScreen()
                    Screen.Configuracion -> ConfiguracionScreen()
                }
            }
        }
    }
}

@Composable
fun RegistroUsuarioForm(onSaved: () -> Unit) {
    val context = LocalContext.current
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var telefono by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        OutlinedTextField(
            value = nombre, onValueChange = { nombre = it },
            label = { Text("Nombre") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = correo, onValueChange = { correo = it },
            label = { Text("Correo") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(
            value = telefono, onValueChange = { telefono = it },
            label = { Text("Teléfono") }, modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(16.dp))
        Button(onClick = {
            when {
                nombre.isBlank() || correo.isBlank() || telefono.isBlank() ->
                    Toast.makeText(context, "Completa todos los campos", Toast.LENGTH_SHORT).show()

                !android.util.Patterns.EMAIL_ADDRESS.matcher(correo).matches() ->
                    Toast.makeText(context, "Correo inválido", Toast.LENGTH_SHORT).show()

                !telefono.all { it.isDigit() } || telefono.length !in 8..9 ->
                    Toast.makeText(context, "Teléfono debe tener 8-9 dígitos", Toast.LENGTH_SHORT).show()

                else -> {
                    val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)
                    val edit = prefs.edit()
                    edit.putString("nombre", nombre)
                    edit.putString("correo", correo)
                    edit.putString("telefono", telefono)

                    // Guardar fecha y hora de registro
                    val fechaRegistro = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(
                        Date()
                    )
                    edit.putString("fecha_registro", fechaRegistro)

                    if (edit.commit()) {
                        nombre = ""
                        correo = ""
                        telefono = ""
                        Toast.makeText(context, "Usuario guardado", Toast.LENGTH_SHORT).show()
                        onSaved()
                    } else {
                        Toast.makeText(context, "Error al guardar", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }) {
            Text("Registrar")
        }
    }
}

@Composable
fun ConfiguracionScreen() {
    val context = LocalContext.current
    val prefs = context.getSharedPreferences("usuario", Context.MODE_PRIVATE)

    // Recuperar valor guardado (default: system)
    var tema by remember {
        mutableStateOf(prefs.getString("tema", "system") ?: "system")
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {
        Text("Configuración", style = MaterialTheme.typography.headlineMedium)

        Spacer(modifier = Modifier.height(16.dp))

        // Switch para usar el tema del sistema
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Tema Automático")
            Spacer(modifier = Modifier.width(8.dp))
            Switch(
                checked = tema == "system",
                onCheckedChange = { checked ->
                    tema = if (checked) "system" else "light"
                    prefs.edit().putString("tema", tema).apply()
                    Toast.makeText(
                        context,
                        if (checked) "Usando tema automático del sistema"
                        else "Tema claro guardado",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            )
        }
    }
}



