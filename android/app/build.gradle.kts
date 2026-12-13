plugins {
    id("com.android.application")
}

// 签名信息来自环境变量（GitHub Actions secrets）；缺失时退回 debug 签名，保证本地也能构建。
val storePath: String? = System.getenv("KEYSTORE_FILE")
val storePassword: String? = System.getenv("KEYSTORE_PASSWORD")
val keyAlias: String? = System.getenv("KEY_ALIAS")
val keyPassword: String? = System.getenv("KEY_PASSWORD")
val hasReleaseKey = storePath != null && storePassword != null && keyAlias != null &&
    keyPassword != null && file(storePath).exists()

android {
    namespace = "com.speakingisland.app"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.speakingisland.app"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "0.1.0"
        resourceConfigurations += listOf("zh", "en")
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = file(storePath!!)
                this.storePassword = storePassword
                this.keyAlias = keyAlias
                this.keyPassword = keyPassword
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            isShrinkResources = false
            signingConfig = if (hasReleaseKey) {
                signingConfigs.getByName("release")
            } else {
                signingConfigs.getByName("debug")
            }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // 静态站点目录（CI 或本地脚本把 out/ 拷进来）
    sourceSets["main"].assets.srcDir("src/main/assets")
}

dependencies {
}