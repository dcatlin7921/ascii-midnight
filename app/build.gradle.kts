// ASCII Midnight uses the ASCII Spruce shell. Original tree by Jesse C. Hale.
// https://github.com/JesseCHale/HaleHound-ASCII-Tree

plugins {
    id("com.android.application")
}

android {
    namespace = "com.dave.asciimidnight"
    compileSdk = 36

    defaultConfig {
        applicationId = "com.dave.asciimidnight"
        minSdk = 29
        targetSdk = 36
        versionCode = 3
        versionName = "1.2.0"
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
}
