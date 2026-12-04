import org.jetbrains.kotlin.gradle.ExperimentalWasmDsl

plugins {
    alias(libs.plugins.kotlin.multiplatform)
    alias(libs.plugins.compose)
    alias(libs.plugins.jetbrains.compose)
}

group = "alex.vanyo.dev.talks.formalverification"

kotlin {
    jvm()

    @OptIn(ExperimentalWasmDsl::class)
    wasmJs {
        binaries.executable()
        browser()
    }

    sourceSets {
        commonMain {
            dependencies {
                implementation(libs.storyboard.core)
                implementation(libs.storyboard.easel)
                implementation(libs.storyboard.layout)
                implementation(libs.storyboard.text)
                implementation(libs.jetbrains.compose.material)
                implementation(compose.components.resources)
            }
        }
        jvmMain {
            dependencies {
                implementation(compose.desktop.currentOs)
            }
        }
    }
}

compose {
    resources.publicResClass = true
    desktop.application.mainClass = "Main_desktopKt"
}

tasks.register<JavaExec>("renderSlides") {
    group = "verification"
    description = "Renders all slides of the presentation to PNG files."
    mainClass.set("RenderSlides_desktopKt")
    classpath(
        kotlin.jvm().compilations.getByName("main").output.allOutputs,
        configurations.getByName("jvmRuntimeClasspath"),
    )
    args(layout.buildDirectory.dir("slides").get().asFile.absolutePath)
}
