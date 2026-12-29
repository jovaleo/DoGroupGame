plugins {
    id("com.android.application")
}

// Il numero lo assegna GitHub Actions ed è sempre più alto:
// così ogni APK si installa sopra il precedente.
val numeroBuild = (System.getenv("GITHUB_RUN_NUMBER") ?: "1").toInt()

// La chiave e la sua password stanno solo nei segreti di GitHub, mai nel repository.
val chiave = System.getenv("ANDROID_KEYSTORE_FILE")?.let { file(it) }
val passwordChiave: String? = System.getenv("ANDROID_KEYSTORE_PASSWORD")

android {
    namespace = "com.jovaleo.dogroupgame"
    compileSdk = 36

    defaultConfig {
        // Non cambiarlo mai: per Android diventerebbe un'altra app.
        applicationId = "com.jovaleo.dogroupgame"
        minSdk = 30
        targetSdk = 36
        versionCode = numeroBuild
        versionName = "1.0.$numeroBuild"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        if (chiave?.exists() == true && !passwordChiave.isNullOrEmpty()) {
            create("dogroupgame") {
                storeFile = chiave
                storePassword = passwordChiave
                keyAlias = System.getenv("ANDROID_KEYSTORE_ALIAS")
                keyPassword = passwordChiave
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.findByName("dogroupgame")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}

dependencies {
    implementation(project(":core"))
    // Solo per la prova su un Android vero: nell'app non finisce niente.
    androidTestImplementation("androidx.test:runner:1.7.0")
}
