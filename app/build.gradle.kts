import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
}

val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystorePropertiesFile.inputStream().use(keystoreProperties::load)
}
val devBaseUrl = providers.gradleProperty("DEV_BASE_URL")
    .orElse("http://192.168.1.13:8080")
    .get()
val prodBaseUrl = providers.gradleProperty("PROD_BASE_URL")
    .orElse("tunanh.xxx")
    .get()

android {
    namespace = "com.tunanh.podcast"
    compileSdk = 36
    flavorDimensions += "env"

    defaultConfig {
        applicationId = "com.tunanh.podcast"
        minSdk = 26
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"
    }

    signingConfigs {
        create("release") {
            val storeFilePath = keystoreProperties.getProperty("storeFile")
            if (!storeFilePath.isNullOrBlank()) {
                storeFile = rootProject.file(storeFilePath)
            }
            storePassword = keystoreProperties.getProperty("storePassword")
            keyAlias = keystoreProperties.getProperty("keyAlias")
            keyPassword = keystoreProperties.getProperty("keyPassword")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlin {
        jvmToolchain(11)
    }

    productFlavors {
        create("sample") {
            dimension = "env"
            versionNameSuffix = "-sample"
            buildConfigField("String", "BASE_URL", "\"http://localhost:8080\"")
            buildConfigField("Boolean", "USE_ASSET_DATA", "true")
        }
        create("dev") {
            dimension = "env"
            versionNameSuffix = "-dev"
            buildConfigField("String", "BASE_URL", "\"$devBaseUrl\"")
            buildConfigField("Boolean", "USE_ASSET_DATA", "false")
        }
        create("prod") {
            dimension = "env"
            buildConfigField("String", "BASE_URL", "\"$prodBaseUrl\"")
            buildConfigField("Boolean", "USE_ASSET_DATA", "false")
        }
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }
    packaging {
        resources.excludes += "/META-INF/{AL2.0,LGPL2.1}"
    }
}

dependencies {
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.bundles.compose)
    implementation(libs.bundles.coroutines)
    implementation(libs.material)

    testImplementation(libs.bundles.test)
    androidTestImplementation(libs.bundles.android.test)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    debugImplementation(libs.bundles.compose.debug)
}
