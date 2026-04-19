plugins {
    alias(libs.plugins.android.application)

}

android {
    namespace = "com.acural.acurestro"
    compileSdk {
        version = release(36) {
            minorApiLevel = 1
        }
    }

    defaultConfig {
        applicationId = "com.acural.acurestro"
        minSdk = 24
        targetSdk = 36
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildFeatures{
        aidl=true
    }


    buildTypes {
        release {
            isMinifyEnabled = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            signingConfig = signingConfigs.getByName("debug")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
}

dependencies {

    implementation(libs.appcompat)
    implementation(libs.material)
    implementation(libs.activity)
    implementation(libs.constraintlayout)
    implementation(libs.androidx.appcompat)
    implementation(libs.androidx.navigation.fragment)
    implementation(libs.androidx.navigation.ui)
    implementation(libs.identity.jvm)
    testImplementation(libs.junit)
    androidTestImplementation(libs.ext.junit)
    androidTestImplementation(libs.espresso.core)

    // Retrofit for API calls
    implementation(libs.retrofit)
    implementation(libs.converter.gson)

    // OkHttp for networking
    implementation(libs.okhttp)
    implementation(libs.logging.interceptor)

    // Glide for image loading (alternative to Picasso)
    implementation(libs.glide)
    annotationProcessor(libs.compiler)

    //UI Dependency
    implementation (libs.material)
    implementation (libs.gson)
    implementation (libs.cardview)

    //sdk dependency
    //Firstly create pritnterUtils and create class of 6
    //STEP 1 ->CREATE FOLDER OF libs in apps folder(project)
    //STEP 2 ->ADD DEPENDENCY AND SYNK
    implementation (libs.printerlibrary)
    implementation(files("libs/sunmiscan.jar"))
    implementation(files("libs/core-3.3.0.jar"))
    implementation(files("libs/arm64-v8a"))
    implementation(files("libs/armeabi-v7a"))

    implementation (libs.work.runtime)
    implementation (libs.lottie)
    implementation (libs.circleimageview)

//    implementation ("com.github.bumptech.glide:glide:4.15.1")
//    annotationProcessor ("com.github.bumptech.glide:compiler:4.15.1")


//    qr generator dependency
//    implementation ("com.google.zxing:core:3.5.2")
//    implementation ("com.journeyapps:zxing-android-embedded:4.3.0")


}