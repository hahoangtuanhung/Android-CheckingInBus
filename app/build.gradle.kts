plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.dagger.hilt.android")
    id("com.google.gms.google-services")
    id("com.google.firebase.crashlytics")
    id("kotlin-kapt")
}

android {
    namespace = "com.devapp.xgame"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.app.test" //test
//        applicationId = "com.monster.call.chat.prank" // release
        minSdk = 24
        targetSdk = 34
        versionCode = 5
        versionName = "0.0.5"
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        val contentProviderAuthority = "${applicationId}.fileprovider"
        manifestPlaceholders["contentProviderAuthority"] = contentProviderAuthority
        buildConfigField("String", "CONTENT_PROVIDER_AUTHORITY", "\"$contentProviderAuthority\"")
        buildConfigField(
            "String",
            "GEMINI_API_KEY",
            "\"AIzaSyDYxdfLeP1hep00z38VKnjzWtGP214hkm8\""
        )
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }

    productFlavors {
        create("prod") {
            dimension = "appType"
            resValue("string", "app_name", "Prank AI")
            buildConfigField("String", "BASE_URL", "\"https://dataresources.online/upload/project/AndroidSpanky/\"")
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    buildFeatures {
        buildConfig = true
        viewBinding = true
        dataBinding = true
        flavorDimensions += "appType"
    }

    packaging {
        resources.excludes.add("META-INF/DEPENDENCIES")
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.activity)
    implementation(libs.androidx.constraintlayout)
    implementation(libs.play.services.ads.lite)
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    implementation("com.google.ai.client.generativeai:generativeai:0.9.0")
    implementation ("androidx.constraintlayout:constraintlayout:2.1.4")

    //firebase
    implementation(platform("com.google.firebase:firebase-bom:33.7.0"))
    implementation("com.google.firebase:firebase-core:21.1.1")
    implementation("com.google.firebase:firebase-crashlytics-ktx")
    implementation("com.google.firebase:firebase-analytics-ktx")
    implementation("com.google.firebase:firebase-messaging-ktx")
    implementation("com.google.firebase:firebase-config-ktx")

    // ads
    implementation("com.blankj:utilcodex:1.31.1")
    implementation("com.google.android.gms:play-services-ads:23.4.0")
    implementation("com.google.android.gms:play-services-base:18.5.0")
    implementation("com.google.android.gms:play-services-ads-identifier:18.1.0")

    //mediation
    implementation("com.google.ads.mediation:applovin:13.0.0.1")
    implementation("com.google.ads.mediation:chartboost:9.7.0.0")
    implementation("com.google.ads.mediation:fyber:8.3.1.0")
    implementation("com.google.ads.mediation:inmobi:10.7.8.0")
    implementation("com.google.ads.mediation:ironsource:8.4.0.0")
    implementation("com.google.ads.mediation:vungle:7.4.1.0")
    implementation("com.google.ads.mediation:facebook:6.18.0.0")
    implementation("com.google.ads.mediation:mintegral:16.8.61.0")
    implementation("com.google.ads.mediation:mytarget:5.22.1.0")
    implementation("com.google.ads.mediation:pangle:6.2.0.7.0")
    implementation("com.google.ads.mediation:unity:4.12.3.0")
    implementation("com.google.ads.mediation:tapjoy:13.2.1.0")
    implementation("com.unity3d.ads:unity-ads:4.12.3")

    implementation("com.bigossp:bigo-ads:5.1.0")
    implementation("com.bigossp:admob-mediation:5.1.0.0")
    implementation("com.my.target:mytarget-sdk:5.23.0")

    implementation("com.appsflyer:adrevenue:6.9.1")
    implementation("com.appsflyer:af-android-sdk:6.14.0")

    // hilt
    implementation("com.google.dagger:hilt-android:2.50")
    kapt("com.google.dagger:hilt-android-compiler:2.50")
    implementation("com.google.dagger:dagger-android-support:2.50")
    kapt("com.google.dagger:dagger-android-processor:2.50")

    // navigation
    implementation("androidx.navigation:navigation-fragment-ktx:2.7.7")
    implementation("androidx.navigation:navigation-ui-ktx:2.7.7")

    // viewmodel
    implementation("androidx.lifecycle:lifecycle-livedata-ktx:2.8.1")
    implementation("androidx.lifecycle:lifecycle-viewmodel-ktx:2.8.1")
    implementation("android.arch.lifecycle:extensions:1.1.1")

    // room database
    implementation("androidx.room:room-runtime:2.6.1")
    kapt("androidx.room:room-compiler:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    implementation("androidx.lifecycle:lifecycle-extensions:2.2.0")

    // api
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.retrofit2:converter-scalars:2.9.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.11.0")

    //Glide
    implementation("com.github.bumptech.glide:glide:4.16.0")
    annotationProcessor("com.github.bumptech.glide:compiler:4.16.0")

    // media3 exoplayer
    implementation("androidx.media3:media3-exoplayer:1.3.1")
    implementation("androidx.media3:media3-exoplayer-dash:1.3.1")
    implementation("androidx.media3:media3-ui:1.3.1")

    // Lottie
    implementation("com.airbnb.android:lottie:6.2.0")

    // Camera
    implementation("androidx.camera:camera-core:1.3.4")
    implementation("androidx.camera:camera-camera2:1.3.4")
    implementation("androidx.camera:camera-lifecycle:1.3.4")
    implementation("androidx.camera:camera-view:1.3.4")

    //shimmer
    implementation("com.facebook.shimmer:shimmer:0.1.0")

    //blur
    implementation("com.github.Dimezis:BlurView:version-2.0.4")

    //ump
    implementation("com.google.android.ump:user-messaging-platform:3.1.0")
}