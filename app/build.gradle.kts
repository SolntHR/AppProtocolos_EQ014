plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.compose)
    jacoco
}

android {
    namespace = "com.example.appprotocolos_eq014"
    compileSdk {
        version = release(37)
    }

    defaultConfig {
        applicationId = "com.example.appprotocolos_eq014"
        minSdk = 24
        targetSdk = 37
        versionCode = 2
        versionName = "1.1"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        compose = true
    }
    testOptions {
        unitTests {
            isReturnDefaultValues = true
        }
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.compose.material3)
    implementation(libs.androidx.compose.ui)
    implementation(libs.androidx.compose.ui.graphics)
    implementation(libs.androidx.compose.ui.tooling.preview)
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.navigation.compose)
    testImplementation(libs.junit)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.10.2")
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.compose.ui.test.junit4)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(libs.androidx.junit)
    debugImplementation(libs.androidx.compose.ui.test.manifest)
    debugImplementation(libs.androidx.compose.ui.tooling)

    implementation("com.squareup.retrofit2:retrofit:3.0.0")
    implementation("com.squareup.retrofit2:converter-gson:3.0.0")

    implementation("io.coil-kt.coil3:coil-compose:3.4.0")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.4.0")

    implementation("androidx.core:core-splashscreen:1.2.0")
}

jacoco {
    toolVersion = "0.8.13"
}

tasks.withType<Test>().configureEach {
    extensions.configure<JacocoTaskExtension> {
        isIncludeNoLocationClasses = true
        excludes = listOf("jdk.internal.*")
    }
}

val exclusionesCobertura = listOf(
    "**/R.class",
    "**/R$*.class",
    "**/BuildConfig.*",
    "**/Manifest*.*",
    "**/MainActivity*",
    "**/ui/**",
    "**/*ComposableSingletons*",
    "**/data/SesionPreferencias*",
    "**/data/remote/RetrofitClient*",
    "**/data/remote/UsuarioApi*",
    "**/data/remote/InstalacionApi*",
    "**/data/remote/InstrumentoApi*",
    "**/data/remote/ProtocoloApi*",
    "**/notificaciones/**",
    "**/permisos/**",
    "**/repository/FotoPerfilRepository*",
    "**/util/Imagenes*",
    "**/viewmodel/AppViewModelFactory*"
)

val clasesCobertura = fileTree(layout.buildDirectory) {
    include(
        "intermediates/built_in_kotlinc/debug/compileDebugKotlin/classes/**/*.class",
        "tmp/kotlin-classes/debug/**/*.class",
        "intermediates/javac/debug/compileDebugJavaWithJavac/classes/**/*.class"
    )
    exclude(exclusionesCobertura)
}

val datosCobertura = layout.buildDirectory.file("jacoco/testDebugUnitTest.exec")

tasks.register<JacocoReport>("coberturaPruebas") {
    group = "verification"
    description = "Ejecuta las pruebas unitarias y genera el reporte de cobertura en build/reports/jacoco/coberturaPruebas"
    dependsOn("testDebugUnitTest")
    classDirectories.setFrom(clasesCobertura)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)
    reports {
        html.required.set(true)
        xml.required.set(true)
    }
}

tasks.register<JacocoCoverageVerification>("verificarCobertura") {
    group = "verification"
    description = "Falla si la cobertura de líneas es menor a 80 %"
    dependsOn("coberturaPruebas")
    classDirectories.setFrom(clasesCobertura)
    sourceDirectories.setFrom(files("src/main/java"))
    executionData.setFrom(datosCobertura)
    violationRules {
        rule {
            limit {
                counter = "LINE"
                value = "COVEREDRATIO"
                minimum = "0.80".toBigDecimal()
            }
        }
    }
}