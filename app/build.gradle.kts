import java.io.File
import java.net.URI
import java.util.Base64

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
}

android {
    namespace = "com.cysarnujon.droidstore"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.cysarnujon.droidstore"
        minSdk = 24
        targetSdk = 34
        versionCode = 2
        versionName = "1.1"
    }

    // Assinatura fixa: a mesma chave em todo build, para atualizar por
    // dentro do aplicativo instalando por cima, como no Baixar.
    signingConfigs {
        create("droidstore") {
            val arquivoChave = layout.buildDirectory.file("droidstore-assinatura.jks").get().asFile
            if (!arquivoChave.exists()) {
                arquivoChave.parentFile.mkdirs()
                val base64 =
        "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" +
        "q2CAHQU2jImmNFD6E00CAicQ"
                arquivoChave.writeBytes(Base64.getDecoder().decode(base64))
            }
            storeFile = arquivoChave
            storePassword = "droidstorepro"
            keyAlias = "droidstore"
            keyPassword = "droidstorepro"
        }
    }

    buildTypes {
        debug {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("droidstore")
        }
        release {
            isMinifyEnabled = false
            signingConfig = signingConfigs.getByName("droidstore")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
}

dependencies {
    implementation("androidx.core:core-ktx:1.16.0")
}

// Fonte Bricolage Grotesque (livre, OFL) embutida no APK: os .ttf sao
// binarios e nao sobem pelo conector do GitHub, entao o build baixa os
// pesos oficiais do Google Fonts para assets/fonts antes de compilar.
val baixarFontes = tasks.register("baixarFontes") {
    val fontes = mapOf(
        "bricolage_400.ttf" to "https://fonts.gstatic.com/s/bricolagegrotesque/v10/3y9U6as8bTXq_nANBjzKo3IeZx8z6up5BeSl5jBNz_19PpbpMXuECpwUxJBOm_OJWiaaD30YfKfjZZoLvRviyM0.ttf",
        "bricolage_700.ttf" to "https://fonts.gstatic.com/s/bricolagegrotesque/v10/3y9U6as8bTXq_nANBjzKo3IeZx8z6up5BeSl5jBNz_19PpbpMXuECpwUxJBOm_OJWiaaD30YfKfjZZoLvfzlyM0.ttf"
    )
    doLast {
        val pasta = layout.projectDirectory.dir("src/main/assets/fonts").asFile
        pasta.mkdirs()
        fontes.forEach { (nome, url) ->
            val destino = File(pasta, nome)
            if (!destino.exists() || destino.length() < 20_000) {
                URI(url).toURL().openStream().use { entrada ->
                    destino.outputStream().use { saida -> entrada.copyTo(saida) }
                }
            }
        }
    }
}
tasks.named("preBuild") { dependsOn(baixarFontes) }
