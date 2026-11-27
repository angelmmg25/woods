import java.net.URI

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.ksp)
}

val woodsDebugUrl = providers.gradleProperty("woodsDebugUrl").orElse("http://10.0.2.2:8087/")
val woodsReleaseUrl = providers.gradleProperty("woodsReleaseUrl").orElse("")

fun woodsUrlLiteral(valor: String, permitirHttp: Boolean): String {
    if (valor.isEmpty()) return "\"\""
    val url = URI(valor)
    require(url.host != null && (url.scheme == "https" || (permitirHttp && url.scheme == "http"))
            && url.rawUserInfo == null && url.rawQuery == null && url.rawFragment == null
            && url.rawPath in listOf("", "/")) {
        "Usa la URL base de Usuarios, sin rutas ni credenciales. Release requiere HTTPS."
    }
    return "\"${url.toASCIIString().trimEnd('/')}/\""
}

android {
    namespace = "com.example.woods"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.example.woods"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        debug {
            buildConfigField("String", "USUARIOS_API_URL", woodsUrlLiteral(woodsDebugUrl.get(), true))
        }
        release {
            buildConfigField("String", "USUARIOS_API_URL", woodsUrlLiteral(woodsReleaseUrl.get(), false))
            optimization {
                enable = false
            }
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
}

dependencies {
    implementation(libs.retrofit.core)
    implementation(libs.retrofit.gson)
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    // Navegación entre pantallas.
    implementation(libs.androidx.navigation.compose)

    // ViewModels y observación del estado desde Compose.
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)

    // Base de datos local.
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Animaciones de la interfaz.
    implementation(libs.androidx.compose.animation)
}

ksp {
    arg("room.schemaLocation", "$projectDir/schemas")
}