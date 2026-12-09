plugins {
    `kotlin-dsl`
}
repositories {
    google()
    mavenCentral()
    gradlePluginPortal()
}

object Plugins {
    const val AGP = "8.13.0"
    const val KOTLIN = "2.1.21"
    const val MAVEN_PUBLISH = "0.35.0"
}

dependencies {
    implementation("org.jetbrains.kotlin:kotlin-gradle-plugin:${Plugins.KOTLIN}")
    implementation("com.android.tools.build:gradle:${Plugins.AGP}")
    implementation("com.vanniktech:gradle-maven-publish-plugin:${Plugins.MAVEN_PUBLISH}")
}
