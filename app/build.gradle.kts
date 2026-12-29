import java.util.Properties

plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
}

val updateConfig = Properties().apply {
    val file = rootProject.file(".env")
    if (file.isFile) file.inputStream().use { load(it) }
}

val keystoreProperties = Properties().apply {
    val propsFile = rootProject.file("local.properties")
    if (propsFile.exists()) {
        propsFile.inputStream().use { load(it) }
    }
}

android {
    namespace = "com.wanfengyyds.muxue"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.wanfengyyds.muxue"
        minSdk = 24
        targetSdk = 35
        val releaseName = "10.0.1"
        require(releaseName.matches(Regex("[1-9][0-9]*[.][0-9][.][0-9]")))
        versionName = releaseName
        versionCode = releaseName.replace(".", "").toInt()
        for (key in listOf("API_URL", "APP_ID")) {
            val value = updateConfig.getProperty(key, "").trim()
            require(value.none { it == '"' || it == '\\' || it.isISOControl() }) { "Invalid .env value for $key" }
            buildConfigField("String", key, "\"$value\"")
        }

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    signingConfigs {
        create("release") {
            storeFile = rootProject.file(keystoreProperties.getProperty("keystore.file", "app/muxue.jks"))
            storePassword = keystoreProperties.getProperty("keystore.password", "")
            keyAlias = keystoreProperties.getProperty("keystore.alias", "muxue")
            keyPassword = keystoreProperties.getProperty("keystore.keyPassword", "")
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("release")
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    buildFeatures {
        buildConfig = true
        viewBinding = true
    }
    kotlinOptions {
        jvmTarget = "11"
    }

}

dependencies {
    implementation(libs.play.services.location)
    implementation(libs.gson)
    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.constraintlayout)
    implementation(libs.lifecycle.livedata.ktx)
    implementation(libs.lifecycle.viewmodel.ktx)
    implementation(libs.core.ktx)
    implementation(libs.activity)
    implementation(libs.navigation.fragment.ktx)
    implementation(libs.navigation.ui.ktx)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)
}
