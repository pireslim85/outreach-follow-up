plugins {
    id("com.android.application")
}

// 簽章：GitHub Actions 會把 Secrets 解成 release.jks，並設好環境變數。
// 沒設 Secrets 時改用測試簽章（可以裝，但之後的版本無法覆蓋安裝）。
val ksFile = rootProject.file("release.jks")
val hasReleaseKey = ksFile.exists() && System.getenv("SIGNING_STORE_PASSWORD") != null

android {
    namespace = "tw.local.outreachfollowup"
    compileSdk = 34

    defaultConfig {
        applicationId = "tw.local.outreachfollowup"
        minSdk = 26
        targetSdk = 34
        // 每次改版都要把這兩個數字往上加
        versionCode = 3
        versionName = "0.2.1"
    }

    signingConfigs {
        if (hasReleaseKey) {
            create("release") {
                storeFile = ksFile
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            signingConfig = if (hasReleaseKey) signingConfigs.getByName("release")
                            else signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
