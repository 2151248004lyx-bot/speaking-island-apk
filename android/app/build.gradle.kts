plugins {
    id("com.android.application")
}

// 签名信息来自环境变量（GitHub Actions secrets）；缺失时退回 debug 签名，保证本地也能构建。
val envStorePath: String? = System.getenv("KEYSTORE_FILE")
val envStorePassword: String? = System.getenv("KEYSTORE_PASSWORD")
val envKeyAlias: String? = System.getenv("KEY_ALIAS")
val envKeyPassword: String? = System.getenv("KEY_PASSWORD")
val hasReleaseKey = envStorePath != null && envStorePassword != null && envKeyAlias != null &&
    envKeyPassword != null && file(envStorePath).exists()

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
                storeFile = file(envStorePath!!)
                storePassword = envStorePassword
                keyAlias = envKeyAlias
                keyPassword = envKeyPassword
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

    // 默认 ignoreAssetsPattern 里的 "<dir>_*" 会把 Next.js 的 _next/ 整块丢掉（白屏），必须去掉
    androidResources {
        ignoreAssetsPattern = "!.svn:!.git:!.ds_store:!*.scc:.*:!CVS:!thumbs.db:!picasa.ini:!*~"
    }

    // 静态站点目录（CI 或本地脚本把 out/ 拷进来）
    sourceSets["main"].assets.srcDir("src/main/assets")
}

dependencies {
}