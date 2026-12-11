import java.util.Properties

// Plugins para Android, Kotlin, Compose y el generador de código Room.
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.kapt")
}

android {
    // Este identificador debe coincidir con el paquete que aparece en tus capturas.
    namespace = "com.example.induztek_ingeniera"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.example.induztek_ingeniera"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    // Firma release OPCIONAL: solo si existe keystore.properties (no se sube a GitHub, ver .gitignore).
    // Sin ese archivo, el APK se firma con Build > Generate Signed App Bundle / APK (ver README, sección 6).
    val archivoFirma = rootProject.file("keystore.properties")
    val firmaProps = Properties().apply {
        if (archivoFirma.exists()) archivoFirma.inputStream().use { load(it) }
    }
    if (firmaProps.getProperty("storeFile") != null) {
        signingConfigs {
            create("release") {
                storeFile = rootProject.file(firmaProps.getProperty("storeFile"))
                storePassword = firmaProps.getProperty("storePassword")
                keyAlias = firmaProps.getProperty("keyAlias")
                keyPassword = firmaProps.getProperty("keyPassword")
            }
        }
    }

    buildTypes {
        debug {
            // Reporte de cobertura de las pruebas unitarias: ./gradlew createDebugUnitTestCoverageReport
            enableUnitTestCoverage = true
        }
        release {
            isMinifyEnabled = false                           // Sin R8: evita romper Retrofit/Gson en el MVP
            // Usa la firma de keystore.properties solo si fue configurada
            signingConfigs.findByName("release")?.let { signingConfig = it }
        }
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }

    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        compose = true
    }
}

kapt {
    correctErrorTypes = true
}

dependencies {
    // Base Android y herramientas del ciclo de vida de las pantallas.
    implementation("androidx.core:core-ktx:1.17.0")
    implementation("androidx.activity:activity-compose:1.11.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.9.4")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.9.4")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.4")
    // Compose construye la interfaz y Navigation Compose cambia entre pantallas.
    implementation("androidx.navigation:navigation-compose:2.9.5")

    implementation(platform("androidx.compose:compose-bom:2024.09.00"))
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    // Íconos básicos (Menú, Inicio, Buscar, Compartir...); la versión la fija el BOM.
    implementation("androidx.compose.material:material-icons-core")

    // Room guarda los ensayos en SQLite dentro del teléfono.
    implementation("androidx.room:room-runtime:2.7.2")
    implementation("androidx.room:room-ktx:2.7.2")
    kapt("androidx.room:room-compiler:2.7.2")

    // DataStore recuerda la sesión iniciada (correo del usuario) entre aperturas de la app.
    implementation("androidx.datastore:datastore-preferences:1.1.1")

    // PASO 1 (Retrofit): cliente HTTP + conversor JSON (Gson), igual que el Ejemplo 9 del profesor.
    implementation("com.squareup.retrofit2:retrofit:2.11.0")
    implementation("com.squareup.retrofit2:converter-gson:2.11.0")

    debugImplementation("androidx.compose.ui:ui-tooling")

    // Pruebas unitarias (model) e instrumentadas (plantilla de Android Studio).
    testImplementation("junit:junit:4.13.2")
    // MockK simula repositorios y APIs; coroutines-test controla las corrutinas de los ViewModel
    testImplementation("io.mockk:mockk:1.13.12")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.1")
    androidTestImplementation("androidx.test.ext:junit:1.2.1")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.6.1")
}
