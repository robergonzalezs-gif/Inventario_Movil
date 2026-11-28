package com.example.inventario_movil.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Inventory
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PointOfSale
import androidx.compose.material.icons.filled.SupervisorAccount
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.inventario_movil.data.model.Rol
import com.example.inventario_movil.data.model.Usuario
import com.example.inventario_movil.data.repository.RepositorioInventario

// Pantalla de inicio de sesión personal con validación de usuario y clave
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaLogin(
    usuarios: List<Usuario>,
    errorLogin: String?,
    alIniciarSesion: (usuarioOCorreo: String, claveInput: String) -> Unit,
    alLimpiarError: () -> Unit
) {
    var entradaUsuario by remember { mutableStateOf("") }
    var entradaClave by remember { mutableStateOf("") }
    var claveVisible by remember { mutableStateOf(false) }
    var mostrarPanelAutorrelleno by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Logo y Encabezado de la App
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Inventory,
                    contentDescription = null,
                    modifier = Modifier
                        .padding(16.dp)
                        .size(48.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }

            Text(
                text = "Inventario Móvil TI",
                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "Acceso Personal al Sistema de Stock",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Banner de Error de Credenciales
            errorLogin?.let { mensajeError ->
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.errorContainer,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = mensajeError,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onErrorContainer
                        )
                    }
                }
            }

            // Campo Usuario / Correo
            OutlinedTextField(
                value = entradaUsuario,
                onValueChange = {
                    entradaUsuario = it
                    if (errorLogin != null) alLimpiarError()
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Usuario o Correo Electrónico") },
                placeholder = { Text("Ej: cbodega, aventas, eadmin") },
                leadingIcon = {
                    Icon(Icons.Default.Person, contentDescription = null)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Campo Contraseña con Ojo
            OutlinedTextField(
                value = entradaClave,
                onValueChange = {
                    entradaClave = it
                    if (errorLogin != null) alLimpiarError()
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Contraseña / PIN") },
                placeholder = { Text("Ingrese su contraseña") },
                leadingIcon = {
                    Icon(Icons.Default.Lock, contentDescription = null)
                },
                trailingIcon = {
                    IconButton(onClick = { claveVisible = !claveVisible }) {
                        Icon(
                            imageVector = if (claveVisible) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                            contentDescription = if (claveVisible) "Ocultar clave" else "Mostrar clave"
                        )
                    }
                },
                visualTransformation = if (claveVisible) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surface,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Botón Iniciar Sesión
            Button(
                onClick = {
                    alIniciarSesion(entradaUsuario, entradaClave)
                },
                enabled = entradaUsuario.isNotBlank() && entradaClave.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(
                    text = "Iniciar Sesión",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // --- COMPONENTE 1: SENSOR BIOMÉTRICO (Huella Dactilar con Soporte Híbrido: Nativo + Diálogo Emergente Simulador) ---
            val contextoBiometrico = LocalContext.current
            val activityBiometrica = remember(contextoBiometrico) {
                var ctx: android.content.Context = contextoBiometrico
                var fragmentActivity: FragmentActivity? = null
                while (ctx is android.content.ContextWrapper) {
                    if (ctx is FragmentActivity) {
                        fragmentActivity = ctx
                        break
                    }
                    ctx = ctx.baseContext
                }
                fragmentActivity
            }

            var mostrarDialogoBiometricoSimulado by remember { mutableStateOf(false) }

            OutlinedButton(
                onClick = {
                    if (activityBiometrica != null) {
                        try {
                            val biometricManager = androidx.biometric.BiometricManager.from(contextoBiometrico)
                            val canAuth = biometricManager.canAuthenticate(
                                androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG or
                                        androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_WEAK
                            )

                            if (canAuth == androidx.biometric.BiometricManager.BIOMETRIC_SUCCESS) {
                                val executor = ContextCompat.getMainExecutor(contextoBiometrico)
                                val biometricPrompt = BiometricPrompt(
                                    activityBiometrica,
                                    executor,
                                    object : BiometricPrompt.AuthenticationCallback() {
                                        override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                                            super.onAuthenticationSucceeded(result)
                                            val usuarioAdmin = usuarios.find { it.rol == Rol.ADMIN } ?: usuarios.first()
                                            alIniciarSesion(usuarioAdmin.usuario, usuarioAdmin.clave)
                                        }
                                    }
                                )
                                val promptInfo = BiometricPrompt.PromptInfo.Builder()
                                    .setTitle("Autenticación Biométrica - Inventario Móvil")
                                    .setSubtitle("Coloque su dedo en el sensor de huella dactilar para acceder")
                                    .setNegativeButtonText("Cancelar")
                                    .build()
                                biometricPrompt.authenticate(promptInfo)
                                return@OutlinedButton
                            }
                        } catch (_: Exception) {
                            // Si ocurre cualquier excepción en el prompt nativo, abre el diálogo emergente de simulación
                        }
                    }

                    // Si no hay hardware biométrico nativo o configurado (común en emuladores), muestra la ventana emergente interactiva
                    mostrarDialogoBiometricoSimulado = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Fingerprint, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Ingresar con Huella Biométrica", fontWeight = FontWeight.Bold)
            }

            // Ventana emergente (Popup Dialog) interactiva para simular biometría en emuladores o dispositivos sin huella registrada
            if (mostrarDialogoBiometricoSimulado) {
                androidx.compose.material3.AlertDialog(
                    onDismissRequest = { mostrarDialogoBiometricoSimulado = false },
                    icon = {
                        Icon(
                            imageVector = Icons.Default.Fingerprint,
                            contentDescription = null,
                            modifier = Modifier.size(64.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    title = { Text("Autenticación Biométrica") },
                    text = {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Ventana Emergente de Verificación Biométrica",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Este dispositivo o emulador no cuenta con un sensor físico de huellas configurado. Puede presionar el botón inferior para validar su acceso de forma simulada.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                mostrarDialogoBiometricoSimulado = false
                                val usuarioAdmin = usuarios.find { it.rol == Rol.ADMIN } ?: usuarios.first()
                                alIniciarSesion(usuarioAdmin.usuario, usuarioAdmin.clave)
                            }
                        ) {
                            Text("Simular Huella Correcta")
                        }
                    },
                    dismissButton = {
                        androidx.compose.material3.OutlinedButton(
                            onClick = { mostrarDialogoBiometricoSimulado = false }
                        ) {
                            Text("Cancelar")
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Tarjeta de Credenciales de Prueba
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { mostrarPanelAutorrelleno = !mostrarPanelAutorrelleno },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Credenciales de Prueba para Evaluación",
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Text(
                            text = if (mostrarPanelAutorrelleno) "Ocultar" else "Ver Cuentas",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }

                    if (mostrarPanelAutorrelleno) {
                        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                        Text(
                            text = "Toque una cuenta para autorrellenar campos:",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(usuarios, key = { it.id }) { usr ->
                                TarjetaAutorrellenoUsuario(
                                    usuario = usr,
                                    alSeleccionar = {
                                        entradaUsuario = usr.usuario
                                        entradaClave = usr.clave
                                        alLimpiarError()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TarjetaAutorrellenoUsuario(
    usuario: Usuario,
    alSeleccionar: () -> Unit
) {
    val iconoRol: ImageVector = when (usuario.rol) {
        Rol.BODEGA -> Icons.Default.Inventory
        Rol.VENTAS -> Icons.Default.PointOfSale
        Rol.SUPERVISOR -> Icons.Default.SupervisorAccount
        Rol.ADMIN -> Icons.Default.AdminPanelSettings
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { alSeleccionar() },
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = iconoRol,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${usuario.nombre} (${usuario.rol.nombreMostrar})",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                )
                Text(
                    text = "Usuario: ${usuario.usuario} | Clave: ${usuario.clave}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
fun PantallaLoginPreview() {
    val repo = RepositorioInventario()
    com.example.inventario_movil.ui.theme.Inventario_MovilTheme {
        PantallaLogin(
            usuarios = repo.usuariosPredeterminados,
            errorLogin = null,
            alIniciarSesion = { _, _ -> },
            alLimpiarError = {}
        )
    }
}
