// Project-level build.gradle
buildscript {
    repositories {
        google()
        mavenCentral()
    }
    dependencies {
        classpath("com.android.tools.build:gradle:8.13.2")
        classpath("com.google.gms:google-services:4.3.15")
        classpath("com.google.firebase:firebase-crashlytics-gradle:2.9.5")
    }
}
plugins {

    // ...

    // Add the dependency for the Google services Gradle plugin
    //id("com.google.gms.google-services") version "4.4.4" apply false

}

tasks.register<Delete>("clean") {
    delete(rootProject.buildDir)
}
