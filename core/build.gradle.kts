import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
        // Con Java 21 sceglierebbe funzioni che i telefoni non hanno, come removeLast di List.
        freeCompilerArgs.add("-Xjdk-release=17")
    }
}

dependencies {
    testImplementation("junit:junit:4.13.2")
}

tasks.test {
    // Le schermate si disegnano con gli stessi caratteri dell'app, anche dove non c'è uno schermo.
    inputs.dir("../app/src/main/res/font")
    // Una prova legge con che nome si pubblica l'app, che è quello con cui l'app si aggiorna.
    inputs.file("../.github/workflows/android.yml")
    outputs.dir(layout.buildDirectory.dir("schermate"))
    systemProperty("java.awt.headless", "true")
    // Le prove che disegnano tutto sono lunghe: le altre intanto vanno avanti.
    maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceAtLeast(1)
}
