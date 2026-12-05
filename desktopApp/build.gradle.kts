import org.jetbrains.compose.desktop.application.dsl.TargetFormat

plugins {
    alias(libs.plugins.kotlinJvm)
    alias(libs.plugins.composeMultiplatform)
    alias(libs.plugins.composeCompiler)
}

dependencies {
    implementation(project(":shared"))

    implementation(compose.desktop.currentOs)
    implementation(libs.kotlinx.coroutinesSwing)

    implementation(libs.compose.uiToolingPreview)
}

compose.desktop {
    application {
        mainClass = "ru.omgtu.babikova.spacelaunches.MainKt"

        nativeDistributions {
            targetFormats(TargetFormat.Dmg, TargetFormat.Msi, TargetFormat.Deb)
            packageName = "ru.omgtu.babikova.spacelaunches"
            packageVersion = "1.0.0"
        }
    }
}

val runLocale = providers.gradleProperty("locale").orNull

tasks.withType<JavaExec>().configureEach {
    if (name == "run" && runLocale != null) {
        jvmArgs(
            "-Duser.language=$runLocale",
            "-Duser.country=",
            "-Dspace-launches.locale=$runLocale",
        )
    }
}