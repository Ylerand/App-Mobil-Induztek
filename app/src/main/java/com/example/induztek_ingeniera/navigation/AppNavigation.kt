package com.example.induztek_ingeniera.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.ScaffoldDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.induztek_ingeniera.model.Rol
import com.example.induztek_ingeniera.model.pruebasVisibles
import com.example.induztek_ingeniera.ui.components.DialogoConfirmacion
import com.example.induztek_ingeniera.ui.components.EstadoMensaje
import com.example.induztek_ingeniera.ui.components.InduztekDrawer
import com.example.induztek_ingeniera.ui.components.LogoInduztek
import com.example.induztek_ingeniera.ui.screen.ClimaScreen
import com.example.induztek_ingeniera.ui.screen.ComparacionScreen
import com.example.induztek_ingeniera.ui.screen.HistorialScreen
import com.example.induztek_ingeniera.ui.screen.InicioScreen
import com.example.induztek_ingeniera.ui.screen.LoginScreen
import com.example.induztek_ingeniera.ui.screen.PerfilScreen
import com.example.induztek_ingeniera.ui.screen.ProtocolosServidorScreen
import com.example.induztek_ingeniera.ui.screen.RecuperarContrasenaScreen
import com.example.induztek_ingeniera.ui.screen.RecursosScreen
import com.example.induztek_ingeniera.ui.screen.RegistroScreen
import com.example.induztek_ingeniera.ui.screen.RegistroUsuarioScreen
import com.example.induztek_ingeniera.ui.screen.ResumenScreen
import com.example.induztek_ingeniera.ui.screen.ServidorScreen
import com.example.induztek_ingeniera.ui.screen.UsuariosScreen
import com.example.induztek_ingeniera.ui.theme.AzulInduztek
import com.example.induztek_ingeniera.ui.theme.AzulNoche
import com.example.induztek_ingeniera.ui.theme.CobreClaro
import com.example.induztek_ingeniera.ui.theme.DegradadoInduztek
import com.example.induztek_ingeniera.viewmodel.ClimaViewModel
import com.example.induztek_ingeniera.viewmodel.ProtocolosServidorViewModel
import com.example.induztek_ingeniera.viewmodel.PruebaViewModel
import com.example.induztek_ingeniera.viewmodel.PruebaViewModelFactory
import com.example.induztek_ingeniera.viewmodel.ServidorViewModel
import com.example.induztek_ingeniera.viewmodel.UsuarioViewModel
import kotlinx.coroutines.launch

/**
 * Navegación de la app: primero la cuenta (Login, Crear cuenta, Recuperar contraseña);
 * con sesión iniciada, menú lateral + barra superior + las 6 pantallas del caso.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    factory: PruebaViewModelFactory,
    navController: NavHostController = rememberNavController()
) {
    // ViewModels compartidos por todas las pantallas (viven mientras viva la Activity)
    val viewModel: PruebaViewModel = viewModel(factory = factory)
    val usuarioViewModel: UsuarioViewModel = viewModel(factory = factory)
    val usuarioEstado by usuarioViewModel.uiState.collectAsStateWithLifecycle()
    val pruebaEstado by viewModel.uiState.collectAsStateWithLifecycle()

    // Mientras se lee la sesión guardada se muestra el logo (evita parpadear el Login)
    if (usuarioEstado.verificandoSesion) {
        Column(
            Modifier
                .fillMaxSize()
                .background(DegradadoInduztek),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            LogoInduztek(tamano = 110)
            Spacer(Modifier.height(32.dp))
            CircularProgressIndicator(color = Color.White)
        }
        return
    }

    val usuario = usuarioEstado.usuarioActual
    // Pantalla de partida según exista o no una sesión (se decide una sola vez)
    val inicio = rememberSaveable { if (usuario != null) Screen.Inicio.route else Screen.Login.route }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var confirmarSalida by rememberSaveable { mutableStateOf(false) }

    // Ruta actual: decide el título, si hay barra superior y si se muestra la flecha "atrás"
    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    val pantallaActual = Screen.desdeRuta(rutaActual)

    // Al iniciar sesión entra a Inicio; al cerrarla vuelve al Login. Se borra el historial de pantallas
    // para que el botón atrás no regrese a una pantalla de la otra sesión.
    LaunchedEffect(usuario?.id) {
        val destino = if (usuario != null) Screen.Inicio else Screen.Login
        val actual = Screen.desdeRuta(navController.currentDestination?.route)
        if (navController.currentDestination != null && actual.esAcceso != destino.esAcceso) {
            navController.navigate(destino.route) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    // Permisos por rol: el técnico ve solo sus pruebas
    LaunchedEffect(usuario) { viewModel.establecerUsuario(usuario) }
    val rol = usuario?.rol ?: Rol.TECNICO

    // Mensajes de la cuenta (bienvenida, sesión cerrada, rol cambiado)
    LaunchedEffect(usuarioEstado.mensaje) {
        usuarioEstado.mensaje?.let {
            snackbarHostState.showSnackbar(it)
            usuarioViewModel.mensajeMostrado()
        }
    }

    // Mensajes de las pruebas (guardada, editada, eliminada...) en un solo lugar: así el aviso
    // sigue visible aunque se cambie de pantalla. Al eliminar ofrece "Deshacer".
    LaunchedEffect(pruebaEstado.mensaje) {
        val texto = pruebaEstado.mensaje ?: return@LaunchedEffect
        val puedeDeshacer = pruebaEstado.ultimaEliminada != null
        val resultado = snackbarHostState.showSnackbar(
            message = texto,
            actionLabel = if (puedeDeshacer) "Deshacer" else null,
            withDismissAction = !puedeDeshacer,
            duration = if (puedeDeshacer) SnackbarDuration.Long else SnackbarDuration.Short
        )
        if (resultado == SnackbarResult.ActionPerformed) viewModel.deshacerEliminacion()
        else viewModel.mensajeMostrado()
    }

    // Navega desde el menú sin apilar la misma pantalla muchas veces
    val navegarMenu: (Screen) -> Unit = { screen ->
        scope.launch { drawerState.close() }
        val ruta = if (screen == Screen.Comparacion) Screen.Comparacion.crearRuta() else screen.route
        navController.navigate(ruta) {
            popUpTo(Screen.Inicio.route) { saveState = false }
            launchSingleTop = true
        }
    }

    // Entre pantallas de cuenta: limpia el formulario (conserva el correo escrito)
    val irAcceso: (Screen) -> Unit = { screen ->
        usuarioViewModel.limpiarFormulario()
        navController.navigate(screen.route) { launchSingleTop = true }
    }
    val volverAcceso: () -> Unit = {
        usuarioViewModel.limpiarFormulario()
        navController.popBackStack()
    }

    if (confirmarSalida) {
        DialogoConfirmacion(
            titulo = "¿Cerrar sesión?",
            texto = "Tus pruebas quedan guardadas en el teléfono. Para volver a entrar necesitarás tu contraseña.",
            textoConfirmar = "Cerrar sesión",
            icono = Icons.AutoMirrored.Filled.ExitToApp,
            onConfirmar = {
                confirmarSalida = false
                viewModel.limpiarFormulario()                     // No deja datos a medio escribir
                usuarioViewModel.cerrarSesion()
            },
            onCancelar = { confirmarSalida = false }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !pantallaActual.esAcceso,                     // Sin menú antes de iniciar sesión
        drawerContent = {
            InduztekDrawer(
                rutaActual = rutaActual,
                usuario = usuario,
                onNavegar = navegarMenu,
                onCerrarSesion = {
                    scope.launch { drawerState.close() }
                    confirmarSalida = true
                }
            )
        }
    ) {
        val colorBarra = if (isSystemInDarkTheme()) AzulNoche else AzulInduztek
        Scaffold(
            // Las pantallas de cuenta dibujan su fondo de color hasta el borde superior
            contentWindowInsets = if (pantallaActual.esAcceso) WindowInsets(0) else ScaffoldDefaults.contentWindowInsets,
            topBar = {
                if (!pantallaActual.esAcceso) {
                    CenterAlignedTopAppBar(
                        title = { Text(pantallaActual.titulo) },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            // Azul de marca con texto blanco (más profundo en modo oscuro)
                            containerColor = colorBarra,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White,
                            actionIconContentColor = Color.White
                        ),
                        navigationIcon = {
                            if (pantallaActual == Screen.Inicio) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                                }
                            } else {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                                }
                            }
                        },
                        actions = {
                            if (pantallaActual != Screen.Inicio) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Filled.Menu, contentDescription = "Abrir menú")
                                }
                            }
                        }
                    )
                }
            },
            snackbarHost = {
                // Snackbar con la forma y colores del tema (acción en cobre claro)
                SnackbarHost(snackbarHostState) { datos ->
                    Snackbar(
                        snackbarData = datos,
                        shape = MaterialTheme.shapes.small,
                        actionColor = CobreClaro
                    )
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = inicio,
                modifier = Modifier.padding(innerPadding),
                // Transición animada al cambiar de pantalla: entra deslizando + fade
                enterTransition = { slideInHorizontally(tween(350)) { it / 4 } + fadeIn(tween(350)) },
                exitTransition = { fadeOut(tween(250)) },
                popEnterTransition = { slideInHorizontally(tween(350)) { -it / 4 } + fadeIn(tween(350)) },
                popExitTransition = { slideOutHorizontally(tween(300)) { it / 4 } + fadeOut(tween(300)) }
            ) {
                // ----------------- CUENTA DE USUARIO -----------------
                composable(Screen.Login.route) {
                    LoginScreen(
                        viewModel = usuarioViewModel,
                        onCrearCuenta = { irAcceso(Screen.RegistroUsuario) },
                        onOlvidePassword = { irAcceso(Screen.RecuperarContrasena) }
                    )
                }
                composable(Screen.RegistroUsuario.route) {
                    RegistroUsuarioScreen(viewModel = usuarioViewModel, onVolver = volverAcceso)
                }
                composable(Screen.RecuperarContrasena.route) {
                    RecuperarContrasenaScreen(
                        viewModel = usuarioViewModel,
                        onVolver = volverAcceso,
                        // Sin limpiar: el Login muestra el aviso y el correo ya escrito
                        onPasswordActualizada = { navController.popBackStack(Screen.Login.route, inclusive = false) }
                    )
                }

                // ----------------- FUNCIONES DEL CASO -----------------
                composable(Screen.Inicio.route) {
                    InicioScreen(
                        viewModel = viewModel,
                        nombreUsuario = usuario?.nombre.orEmpty(),
                        rol = rol,
                        onIrRegistro = { navegarMenu(Screen.Registro) },
                        onIrHistorial = { navegarMenu(Screen.Historial) },
                        onIrComparacion = { navegarMenu(Screen.Comparacion) },
                        onIrRecursos = { navegarMenu(Screen.Recursos) },
                        onIrUsuarios = { navegarMenu(Screen.Usuarios) },
                        onVerPrueba = { id -> navController.navigate(Screen.Resumen.crearRuta(id)) }
                    )
                }
                composable(Screen.Registro.route) {
                    // Si quedó una edición a medias, el registro empieza con el formulario vacío
                    LaunchedEffect(Unit) { viewModel.prepararNuevaPrueba() }
                    RegistroScreen(
                        viewModel = viewModel,
                        usuario = usuario,
                        onGuardada = { id ->
                            // Transferencia de datos: el id viaja a la pantalla Resumen
                            navController.navigate(Screen.Resumen.crearRuta(id)) {
                                popUpTo(Screen.Registro.route) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Screen.Historial.route) {
                    HistorialScreen(
                        viewModel = viewModel,
                        onVerPrueba = { id -> navController.navigate(Screen.Resumen.crearRuta(id)) },
                        onEditarPrueba = { id -> navController.navigate(Screen.EditarPrueba.crearRuta(id)) },
                        onIrRegistro = { navegarMenu(Screen.Registro) }
                    )
                }
                composable(
                    route = Screen.Resumen.route,
                    arguments = listOf(navArgument(Screen.ARG_PRUEBA_ID) { type = NavType.LongType })
                ) { entry ->
                    val pruebaId = entry.arguments?.getLong(Screen.ARG_PRUEBA_ID) ?: 0L
                    ResumenScreen(
                        viewModel = viewModel,
                        pruebaId = pruebaId,
                        // Solo Supervisor y Admin comparan
                        onComparar = if (rol.puedeComparar) {
                            { id -> navController.navigate(Screen.Comparacion.crearRuta(id)) }
                        } else null,
                        onEditar = { id -> navController.navigate(Screen.EditarPrueba.crearRuta(id)) },
                        onEliminada = { navController.popBackStack() },
                        onIrHistorial = { navegarMenu(Screen.Historial) },
                        onRegistrarOtra = { navegarMenu(Screen.Registro) }
                    )
                }
                composable(
                    route = Screen.EditarPrueba.route,
                    arguments = listOf(navArgument(Screen.ARG_PRUEBA_ID) { type = NavType.LongType })
                ) { entry ->
                    val pruebaId = entry.arguments?.getLong(Screen.ARG_PRUEBA_ID) ?: 0L
                    // Cuando Room ya entregó la lista, copia la prueba al formulario (una sola vez)
                    LaunchedEffect(pruebaId, pruebaEstado.cargando) {
                        if (!pruebaEstado.cargando) viewModel.cargarParaEditar(pruebaId)
                    }
                    RegistroScreen(
                        viewModel = viewModel,
                        usuario = usuario,
                        onGuardada = { navController.popBackStack() },     // Vuelve al resumen o historial
                        onCancelar = { navController.popBackStack() }
                    )
                }
                composable(
                    route = Screen.Comparacion.route,
                    arguments = listOf(navArgument(Screen.ARG_PRUEBA_ID) {
                        type = NavType.LongType
                        defaultValue = -1L                          // -1 = sin prueba elegida
                    })
                ) { entry ->
                    val pruebaId = entry.arguments?.getLong(Screen.ARG_PRUEBA_ID)?.takeIf { it > 0 }
                    if (!rol.puedeComparar) {
                        EstadoMensaje(
                            titulo = "Acceso restringido",
                            detalle = "Comparar pruebas está disponible para supervisores y administradores.",
                            icono = Icons.Filled.Lock
                        )
                        return@composable
                    }
                    ComparacionScreen(
                        viewModel = viewModel,
                        pruebaIdInicial = pruebaId,
                        onVerPrueba = { id -> navController.navigate(Screen.Resumen.crearRuta(id)) },
                        onIrRegistro = { navegarMenu(Screen.Registro) }
                    )
                }
                composable(Screen.Usuarios.route) {
                    UsuariosScreen(viewModel = usuarioViewModel)          // Revisa por dentro que sea Admin
                }
                composable(Screen.Perfil.route) {
                    PerfilScreen(viewModel = usuarioViewModel)
                }
                composable(Screen.Servidor.route) {
                    // El ViewModel nace al abrir esta pantalla: recién ahí se consulta el servidor
                    val servidorViewModel: ServidorViewModel = viewModel(factory = factory)
                    val estadoPruebas by viewModel.uiState.collectAsStateWithLifecycle()
                    ServidorScreen(
                        viewModel = servidorViewModel,
                        pruebas = estadoPruebas.pruebasVisibles()    // Técnico: envía solo las suyas
                    )
                }
                composable(Screen.ProtocolosServidor.route) {
                    // CRUD contra protocolos-service (crear, listar, editar, eliminar)
                    val protocolosViewModel: ProtocolosServidorViewModel = viewModel(factory = factory)
                    ProtocolosServidorScreen(
                        viewModel = protocolosViewModel,
                        snackbarHostState = snackbarHostState,
                        nombreUsuario = usuario?.nombre.orEmpty()
                    )
                }
                composable(Screen.Clima.route) {
                    // API externa: no usa Room ni los microservicios propios
                    val climaViewModel: ClimaViewModel = viewModel(factory = factory)
                    ClimaScreen(viewModel = climaViewModel)
                }
                composable(Screen.Recursos.route) {
                    RecursosScreen(onIrRegistro = { navegarMenu(Screen.Registro) })
                }
            }
        }
    }
}
