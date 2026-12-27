plugins { id("com.android.application") }

android {
    namespace = "com.lovo.webviewcheck"
    compileSdk = 35
    defaultConfig {
        applicationId = "com.lovo.webviewcheck"
        minSdk = 23
        targetSdk = 28
        versionCode = 1
        versionName = "1.0"
    }
}

dependencies {
    implementation("androidx.webkit:webkit:1.12.1")
}
