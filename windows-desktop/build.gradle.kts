plugins {
    kotlin("jvm")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.compose")
}

dependencies {
    implementation(project(":core"))
    implementation(compose.desktop.currentOs)
    implementation(compose.material3)
}

compose.desktop {
    application {
        mainClass = "id.harmonicbars.desktop.MainKt"
        nativeDistributions {
            packageName = "HarmonicBars"
            packageVersion = "0.2.0"
        }
    }
}
