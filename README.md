# Induztek Protocolos — Aplicación móvil de pruebas eléctricas

MVP académico (DSY1105, EFT) para **Induztek Ingeniería SpA**: los técnicos registran mediciones eléctricas en terreno
**sin conexión** (Room), consultan el historial de cada equipo, lo comparan, y luego sincronizan y administran los
protocolos en **microservicios propios Spring Boot** vía Retrofit. Además consultan el **clima del sitio** en una API
pública externa antes de medir. Todos los datos son ficticios.

## 1. Nombre del proyecto

**Induztek Protocolos** (paquete `com.example.induztek_ingeniera`).

**Contexto (EFT):** Induztek hoy anota las pruebas en papel y luego las vuelve a digitar en planillas para armar el
protocolo del cliente. Eso genera doble digitación, errores y demoras, y en subestaciones la señal es limitada. La app
guarda todo primero en el teléfono, valida los datos en el momento, compara con la medición anterior del mismo equipo
y envía los protocolos al servidor cuando hay red.

## 2. Integrantes

| Integrante | Rol en el proyecto |
|---|---|
| Ylerand Emmanuel | _(completar: app móvil / microservicios / documentación)_ |
| Pharicien Cadeau | _(completar: app móvil / microservicios / documentación)_ |

Planificación en Trello: _(pegar enlace del tablero)_ · Repositorios: _(pegar enlaces de GitHub de la app y del backend)_

## 3. Funcionalidades

| Función | Pantalla | Datos |
|---|---|---|
| Iniciar sesión, crear cuenta, recuperar contraseña, roles (Técnico, Supervisor, Admin) | Login, Crear cuenta, Recuperar | Room + DataStore (local) |
| Registrar prueba con formulario validado | Registrar prueba | Room (local, sin internet) |
| Historial con búsqueda, resumen y compartir | Historial, Resumen | Room |
| **Editar y eliminar pruebas** (mismo formulario validado, confirmación y "Deshacer") | Historial (menú ⋮), Resumen, Editar prueba | Room (`@Update`, `@Delete`) |
| Comparar con la prueba anterior del mismo equipo | Comparar pruebas | Room |
| Foto de perfil con cámara o galería | Mi perfil | Archivo local |
| **Sincronizar** las pruebas del teléfono al servidor y ver el catálogo de equipos | Servidor y sincronización | Microservicios (Retrofit) |
| **CRUD de protocolos en el servidor**: listar, crear, editar y eliminar | Protocolos en el servidor | Microservicio protocolos-service (Retrofit) |
| **Clima en el sitio de trabajo** con avisos antes de medir (humedad, lluvia, tormenta, viento, temperatura) | Clima en terreno | API externa Open-Meteo (Retrofit, cliente separado) |

Si el servidor o internet no están disponibles, las pantallas remotas muestran *"No hay conexión"* con **Reintentar**
y las pruebas siguen guardadas en Room: la app funciona offline.

### Capturas de la aplicación

Tomadas en el emulador Pixel 6 (API 35) con el backend en ejecución. Datos ficticios.

<table>
<tr><td align="center"><img src="docs/capturas/login.png" width="220"><br><sub>Iniciar sesión</sub></td><td align="center"><img src="docs/capturas/inicio.png" width="220"><br><sub>Inicio (Técnico)</sub></td><td align="center"><img src="docs/capturas/inicio-supervisor.png" width="220"><br><sub>Inicio (Supervisor: Comparar)</sub></td><td align="center"><img src="docs/capturas/menu.png" width="220"><br><sub>Menú lateral por secciones</sub></td></tr>
<tr><td align="center"><img src="docs/capturas/resumen.png" width="220"><br><sub>Resumen de la prueba</sub></td><td align="center"><img src="docs/capturas/historial.png" width="220"><br><sub>Historial con búsqueda</sub></td><td align="center"><img src="docs/capturas/historial-editar.png" width="220"><br><sub>Editar / eliminar (menú ⋮)</sub></td><td align="center"><img src="docs/capturas/comparacion-alerta.png" width="220"><br><sub>Comparar: alerta sobre 20 %</sub></td></tr>
<tr><td align="center"><img src="docs/capturas/servidor-equipos.png" width="220"><br><sub>Equipos desde el microservicio (GET)</sub></td><td align="center"><img src="docs/capturas/sincronizacion.png" width="220"><br><sub>Sincronizar pruebas (POST)</sub></td><td align="center"><img src="docs/capturas/protocolos-servidor.png" width="220"><br><sub>CRUD de protocolos en el servidor</sub></td><td align="center"><img src="docs/capturas/clima-sin-internet.png" width="220"><br><sub>API externa sin conexión: mensaje de error</sub></td></tr>
</table>

Respuesta del microservicio en el navegador (`GET http://localhost:8080/api/equipos`):

![API equipos](docs/capturas/backend-api-equipos.png)

## 4. Endpoints utilizados

### Microservicios propios (Spring Boot, vía API Gateway `http://10.0.2.2:8080/`)

Cliente: `data/network/RetrofitProvider.kt` + `data/network/InduztekApiService.kt`.

| Método | Endpoint | Microservicio | Uso en la app |
|---|---|---|---|
| GET | `/api/equipos` | equipos-service | Catálogo de equipos (Servidor y sincronización) |
| POST | `/api/protocolos/sync` | protocolos-service | Envía las pruebas de Room (idempotente, no duplica) |
| GET | `/api/protocolos` | protocolos-service | Lista de protocolos (CRUD: Read) |
| POST | `/api/protocolos` | protocolos-service | Crear protocolo (CRUD: Create) → 201 |
| PUT | `/api/protocolos/{id}` | protocolos-service | Editar protocolo (CRUD: Update) |
| DELETE | `/api/protocolos/{id}` | protocolos-service | Eliminar protocolo (CRUD: Delete) → 204 |

El backend también expone `POST /api/auth/login`, `GET /api/equipos/{codigo}`, `GET /api/protocolos/{id}` y
`GET /api/protocolos/{id}/comparacion` (ver README del backend).

### API externa (Open-Meteo, `https://api.open-meteo.com/`, gratuita y sin clave)

Cliente separado: `data/external/OpenMeteoProvider.kt` + `data/external/OpenMeteoApi.kt`. No escribe en Room ni en
los microservicios.

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/v1/forecast?latitude=..&longitude=..&current=temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code&timezone=auto` | Temperatura, humedad, viento y estado del cielo del sitio elegido |

## 5. Pasos para ejecutar

1. **Backend** (Java 17): en la carpeta `induztek-backend` ejecutar `mvn clean package` y luego, cada uno en su
   terminal (o con *Run* en VS Code / IntelliJ): `auth-service`, `equipos-service`, `protocolos-service` y al final
   `api-gateway` (puerto 8080).
2. **App**: abrir esta carpeta en Android Studio, esperar el *Gradle Sync* y ejecutar en un **emulador**
   (la app usa `http://10.0.2.2:8080/`, que es el `localhost` del PC visto desde el emulador).
   - En un **celular real** (misma red Wi‑Fi que el PC): cambiar `BASE_URL` en
     `data/network/RetrofitProvider.kt` por la IP del PC, por ejemplo `http://192.168.1.50:8080/`.
3. Iniciar sesión con la cuenta demo (más abajo) o crear una cuenta.
4. Registrar una prueba → menú **Servidor y sincronización** → **Sincronizar**.
5. Menú **Protocolos en el servidor** → crear, editar (lápiz) y eliminar (papelero).
6. Menú **Clima en terreno** → elegir un sitio (requiere internet en el emulador).

### Pruebas unitarias

```bash
./gradlew testDebugUnitTest                      # 128 pruebas JUnit 4 + MockK + kotlinx-coroutines-test
./gradlew createDebugUnitTestCoverageReport      # Reporte de cobertura en app/build/reports/coverage/
```

| Archivo de prueba | Qué cubre |
|---|---|
| `viewmodel/PruebaViewModelTest` | Formulario, validación, guardado, **editar, eliminar y deshacer**, permisos por rol y comparación |
| `model/PruebaEdicionTest` | Llenar el formulario para editar, conservar id/fecha/autor, permisos `puedeModificar` |
| `viewmodel/UsuarioViewModelTest` | Login, registro, recuperar contraseña, roles, foto, cerrar sesión |
| `viewmodel/ProtocolosServidorViewModelTest` | CRUD contra el microservicio (POST, PUT, DELETE, errores 404/409, sin red) |
| `viewmodel/ServidorViewModelTest`, `viewmodel/ClimaViewModelTest` | Sincronización, catálogo y API externa |
| `data/ServidorRepositoryTest`, `data/ClimaRepositoryTest`, `data/PruebaRepositoryTest` | Repositorios con la API Retrofit / DAO simulados en MockK |
| `model/*Test` | Validadores, comparación, conversión a JSON, avisos de clima |

Cobertura medida con JaCoCo sobre la lógica (paquetes `viewmodel`, `data.repository`, `model`, DTO): **87 % de las
líneas**. Las pantallas Compose y las clases que dependen del sistema Android (Room real, DataStore, cámara) no se
cuentan en esa cifra.

## 6. APK firmado y llave (.jks)

El repositorio **no incluye ninguna llave ni contraseña**: cada integrante crea su propia llave y firma el APK
desde Android Studio. `*.jks`, `*.keystore` y `keystore.properties` están en `.gitignore`.

### Paso a paso en Android Studio

1. **Build → Generate Signed App Bundle / APK…** → elegir **APK** → **Next**.
2. En *Key store path* pulsar **Create new…** y completar:
   - *Key store path*: una carpeta **fuera del proyecto**, por ejemplo `C:\Users\<usuario>\llaves\induztek-release.jks`.
   - *Password* y *Confirm*: contraseña del almacén (anotarla).
   - *Alias*: `induztek`; *Password* de la llave (puede ser la misma).
   - *Validity (years)*: 25.
   - *Certificate*: al menos *First and Last Name* (ej. nombre del integrante) y *Organization* `Induztek Ingeniería SpA`.
   - **OK**.
3. De vuelta en el asistente, verificar ruta, alias y contraseñas → **Next**.
4. *Build Variants*: elegir **release** → **Create**.
5. Al terminar aparece el aviso *"APK(s) generated successfully"* → **locate**. El archivo queda en
   `app/release/app-release.apk`.

### Verificar la firma (opcional)

```bash
keytool -list -v -keystore C:\Users\<usuario>\llaves\induztek-release.jks -alias induztek
```

Muestra el propietario, la validez y las huellas SHA-1/SHA-256 del certificado.

### Alternativa por línea de comandos (opcional)

Crear la llave con `keytool -genkeypair -v -keystore induztek-release.jks -alias induztek -keyalg RSA -keysize 2048 -validity 10000`
y un archivo `keystore.properties` en la raíz del proyecto (no se sube a GitHub):

```properties
storeFile=C:/Users/<usuario>/llaves/induztek-release.jks
storePassword=<tu contraseña>
keyAlias=induztek
keyPassword=<tu contraseña>
```

Con ese archivo, `./gradlew assembleRelease` genera `app/build/outputs/apk/release/app-release.apk` ya firmado.
Sin ese archivo, `assembleRelease` genera un APK **sin firmar** (por eso se usa el asistente de Android Studio).

### Capturas de la firma

Llave existente elegida en el asistente (contraseñas ocultas):

![Llave .jks](docs/capturas/llave-jks.png)

Variante **release** firmada con el alias de la llave:

![Firma release](docs/capturas/firma-release.png)

APK firmado generado en `app/release/app-release.apk`:

![APK firmado](docs/capturas/apk-firmado.png)

**APK firmado:** `app/release/app-release.apk` (generado con Build → Generate Signed App Bundle / APK).

**Ubicación de la llave .jks:** `C:\firma_JKS_InduzTek\InduzTek_ETV.jks` (alias `induzteK`). Por seguridad, la llave y sus contraseñas no se suben al repositorio.

---

## Arquitectura (MVVM)

```text
com.example.induztek_ingeniera
├── data
│   ├── local        Room (PruebaEntity, UsuarioEntity, DAOs, InduztekDatabase) + SesionDataStore
│   ├── network      Retrofit a los microservicios: RetrofitProvider, InduztekApiService, dto/
│   ├── external     Retrofit a la API externa: OpenMeteoProvider, OpenMeteoApi, dto/
│   └── repository   PruebaRepository, UsuarioRepository, ServidorRepository, ClimaRepository
├── model            Modelos, UiState (Loading/Success/Error), errores y validadores
├── navigation       Screen (rutas) y AppNavigation (Drawer + TopAppBar + NavHost)
├── ui               components, screen (incluye Servidor, ProtocolosServidor, Clima), theme
├── viewmodel        PruebaViewModel, UsuarioViewModel, ServidorViewModel,
│                    ProtocolosServidorViewModel, ClimaViewModel + PruebaViewModelFactory
└── MainActivity.kt  Room + DataStore + Retrofit -> Repositorios -> Factory -> AppNavigation
```

Retrofit se agregó siguiendo los 4 pasos de la guía del profesor: (1) permiso `INTERNET` +
`usesCleartextTraffic` en el Manifest y dependencias `retrofit` + `converter-gson`; (2) modelos con `@SerializedName`;
(3) interfaz con `@GET/@POST/@PUT/@DELETE` y funciones `suspend`; (4) cliente singleton (`object` + `by lazy`) llamado
desde el ViewModel con `viewModelScope.launch`.

### Cuenta Administrador de demostración

Al abrir la app por primera vez se crea automáticamente esta cuenta (datos ficticios, solo para la demo):

| Campo | Valor |
|---|---|
| Correo | `admin@induztek.cl` |
| Contraseña | `Admin2026` |
| Rol | Administrador |
| Pregunta de seguridad | ¿Nombre de tu escuela básica? → `induztek` |

Código de activación para crear otros administradores desde *Crear cuenta*: `INDUZTEK-2026`.

### Funciones locales (sin internet)

- **Iniciar sesión:** correo y contraseña. Si la sesión quedó abierta, la app entra directo a Inicio.
- **Crear cuenta:** nombre, correo único, contraseña (8+ caracteres, letras y números) y pregunta de seguridad.
- **Recuperar contraseña:** sin internet, en dos pasos: correo y luego respuesta de seguridad + contraseña nueva.
- **Roles:** al crear la cuenta se elige **Técnico** o **Supervisor**. Para crear un **Administrador** se escribe el código de activación que entrega Induztek (código ficticio de la demo: `INDUZTEK-2026`); la app guarda solo su hash. Sin código, nadie puede crear una cuenta Admin.
  - Técnico: registra pruebas y ve las suyas en Inicio e Historial.
  - Supervisor: ve las pruebas de todos y usa Comparar.
  - Administrador: lo anterior más la pantalla **Usuarios y roles** para cambiar el rol de otras cuentas.
  - El aviso de la medición anterior al registrar y la comparación del Resumen siempre usan el historial completo del equipo.
- **Mi perfil:** cada usuario puede elegir una foto o logo desde la galería (selector de fotos de Android, sin permisos) o **tomar una foto con la cámara** del teléfono (TakePicture + FileProvider; se corrige la orientación). Se guarda solo en el teléfono y aparece en el menú lateral y en la lista de usuarios.
- **Cerrar sesión:** desde el menú lateral, que muestra el nombre y correo del técnico.
- **Inicio:** propósito de la app, cantidad de pruebas y equipos guardados, última prueba y accesos.
- **Registrar prueba:** formulario validado (errores en rojo por campo), sugerencias de equipos y ensayos, y aviso con la medición anterior del mismo equipo. Al guardar abre el Resumen con el id de la prueba.
- **Historial:** lista desde Room, con búsqueda por código, ensayo o instalación; estados de carga, vacío y error. Cada tarjeta tiene un menú ⋮ con **Editar** y **Eliminar**, y un botón flotante **Nueva prueba**.
- **Editar prueba:** reutiliza el formulario de Registrar con los datos cargados y las mismas validaciones. Al guardar actualiza la misma fila de Room (`PruebaDao.actualizar`, `@Update`) y conserva el id, la fecha y quién la registró.
- **Eliminar prueba:** pide confirmación en un diálogo; luego borra la fila (`PruebaDao.eliminar`, `@Delete`) y el Snackbar ofrece **Deshacer**, que la vuelve a insertar con el mismo id. El técnico solo puede editar o eliminar sus propias pruebas; supervisor y administrador, todas (`PruebaUiState.puedeModificar`).
- **Resumen:** datos ordenados de la prueba, botones **Editar** y **Eliminar**, comparación con la anterior y botón **Compartir** (menú nativo de Android).
- **Comparar:** elige una prueba guardada y otra anterior del mismo equipo, ensayo y unidad; muestra ambos valores y la diferencia absoluta y en %. Si la variación supera el 20 % (misma regla que el backend) aparece un aviso animado (`AnimatedVisibility` + `animateColorAsState`).
- **Recursos:** contexto del caso, datos necesarios, ensayos de referencia y condiciones de uso.

Animaciones (estilo Ejemplo 5: `AnimatedVisibility`, `animateColorAsState`, `tween`): transición entre pantallas en `AppNavigation`, en `PlantillaAcceso` el logo que late, gira su anillo de colores y balancea la herramienta, el fondo y el título del formulario que cambian de color sin parar, la tarjeta de acceso que sube, reglas de contraseña que cambian de color, y en `ResumenScreen` el ícono de guardado que crece, el valor que pasa de gris a azul y los datos que suben desde abajo.

Cada prueba guarda el nombre del técnico que la registró (**Registrado por**).

Seguridad: las contraseñas y respuestas nunca se guardan en texto plano; se guarda un hash PBKDF2 con una sal aleatoria por usuario. Al actualizar desde la versión 1 de la base de datos, la migración 1 → 2 agrega la tabla de usuarios, la 2 → 3 agrega el rol (la cuenta más antigua queda como Administrador) y la 3 → 4 agrega la foto de perfil, sin borrar las pruebas existentes.

### Diseño de la interfaz (Material 3)

- **Tema propio** en `ui/theme`: paleta Induztek (azul ingeniería, cobre, turquesa, grises acero) con esquema claro y oscuro completo (`Color.kt`, `Theme.kt`), escala tipográfica (`Type.kt`) y formas redondeadas parejas (`Shape.kt`).
- **Componentes comunes** en `ui/components/ComponentesInduztek.kt`: `EncabezadoPantalla`, `TarjetaSeccion`, `TituloSeccion`, `InsigniaEquipo`, `Etiqueta`, `FilaDato`, `EstadoCargando`, `EstadoMensaje` (vacío/error con ícono) y `DialogoConfirmacion`. Todas las pantallas los reutilizan, así se ven iguales y basta cambiar un componente para cambiar toda la app.
- Barra superior azul de marca (más profunda en modo oscuro), menú lateral agrupado por secciones y desplazable, Snackbar único en `AppNavigation` para los avisos de las pruebas (guardada, cambios guardados, eliminada + Deshacer).

Las pruebas se guardan en SQLite (Room) y siguen disponibles al cerrar y abrir la app. No hay datos precargados: todo lo que aparece fue registrado en la app.

### Versiones de compilación

Gradle **8.13** + Android Gradle Plugin **8.13.0** + Kotlin **2.0.21**. No aceptes el *AGP Upgrade Assistant* ni el cambio a Gradle 9.x: AGP 8.x no funciona con Gradle 9.6.

