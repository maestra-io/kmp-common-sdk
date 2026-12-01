
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.plugin.mpp.apple.XCFramework
import org.jlleitschuh.gradle.ktlint.tasks.KtLintCheckTask
import org.jlleitschuh.gradle.ktlint.tasks.KtLintFormatTask

plugins {
    id("org.jetbrains.kotlin.multiplatform")
    id("com.android.library")
    id("maven-publish")
    id("com.vanniktech.maven.publish")
    id("org.jlleitschuh.gradle.ktlint")
}

group = "io.maestra"
version = providers.gradleProperty("SDK_VERSION_NAME").get()
println("maestra-common version: $version")

kotlin {
    // Pin implicit stdlib/kotlin-test to the catalog stdlib (the API floor below), not the compiler version.
    // Read via the library alias: android-sdk builds this module with its own catalog, which has no kotlinStdlib version.
    val stdlib = libs.kotlin.stdlib.get()
    coreLibrariesVersion = checkNotNull(stdlib.version)

    androidTarget {
        compilations.all {
            compileTaskProvider.configure {
                compilerOptions {
                    jvmTarget.set(JvmTarget.JVM_1_8)
                }
            }
        }
        publishLibraryVariants("release")
    }

    val xcFrameworkName = "MaestraCommon"
    val xcf = XCFramework(xcFrameworkName)
    listOf(
        iosX64(),
        iosArm64(),
        iosSimulatorArm64()
    ).forEach {
        it.binaries.framework {
            baseName = xcFrameworkName
            xcf.add(this)
            isStatic = false
            freeCompilerArgs += "-g"
        }
    }

    sourceSets {
        // Emit Kotlin 1.9 metadata so apps on Kotlin 1.8/1.9 (e.g. RN 0.73/0.74) can read the published artifacts.
        // languageSettings rather than kotlin { compilerOptions }: android-sdk builds this module with KGP 1.9.
        all {
            languageSettings {
                languageVersion = "1.9"
                apiVersion = "1.9"
            }
        }
        commonMain.dependencies {
            implementation(libs.kotlin.stdlib)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidUnitTest") {
            dependencies {
                implementation(kotlin("test"))
                implementation(libs.junit)
            }
        }
    }
}

android {
    namespace = "io.maestra.common"
    compileSdk = 36
    defaultConfig {
        minSdk = 21
        consumerProguardFiles("consumer-rules.pro")
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_1_8
        targetCompatibility = JavaVersion.VERSION_1_8
    }

    publishing {
        singleVariant("release") {
            withSourcesJar()
            withJavadocJar()
        }
    }

    kotlin {
        explicitApi()
    }
}

ktlint {
    version = "1.3.1"
    debug = true
    verbose = true
    android = true
    outputToConsole = true
    reporters {
        reporter(org.jlleitschuh.gradle.ktlint.reporter.ReporterType.CHECKSTYLE)
    }
    filter {
        exclude("**/generated/**")
        include("**/kotlin/**")
    }
}

mavenPublishing {
    publishToMavenCentral("CENTRAL_PORTAL")

    if (System.getenv("CI") == "true") {
        signAllPublications()
    }

    coordinates(group.toString(), "maestra-common", version.toString())

    pom {
        name.set("Maestra Common SDK")
        description = "Maestra Common SDK"
        url = "https://github.com/maestra-io/kmp-common-sdk"
        licenses {
            license {
                name = "Maestra SDK License"
                url = "https://github.com/maestra-io/kmp-common-sdk/blob/main/LICENSE"
                distribution = "repo"
            }
        }
        developers {
            developer {
                id = "Maestra"
                name = "Maestra"
                email = "support@maestra.io"
            }
        }

        scm {
            connection = "scm:https://github.com/maestra-io/kmp-common-sdk.git"
            developerConnection = "scm:git://github.com/maestra-io/kmp-common-sdk.git"
            url = "https://github.com/maestra-io/kmp-common-sdk"
        }
    }
}

abstract class GenerateBuildConfigTask : DefaultTask() {
    @get:Input
    abstract val versionName: Property<String>

    @get:OutputDirectory
    val outputDir = project.layout.buildDirectory.dir("generated/source/version")

    @TaskAction
    fun generate() {
        val pkgDir = outputDir.get().asFile.resolve("io/maestra/common")
        pkgDir.mkdirs()
        val file = pkgDir.resolve("BuildConfig.kt")
        file.writeText(
            """
            package io.maestra.common

            internal object BuildConfig {
                internal const val VERSION_NAME = "${versionName.get()}"
            }

            """.trimIndent()
        )
    }
}

tasks.register("generateBuildConfig", GenerateBuildConfigTask::class) {
    versionName.set(project.version.toString())
}

kotlin.sourceSets["commonMain"].kotlin.srcDir(
    tasks.named("generateBuildConfig").flatMap { (it as GenerateBuildConfigTask).outputDir }
)

tasks.withType<KtLintCheckTask>().configureEach {
    dependsOn("generateBuildConfig")
}
tasks.withType<KtLintFormatTask>().configureEach {
    dependsOn("generateBuildConfig")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile>().configureEach {
    dependsOn("generateBuildConfig")
}

tasks.matching { it.name.endsWith("SourcesJar") }.configureEach {
    dependsOn("generateBuildConfig")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinNativeCompile>().configureEach {
    dependsOn("generateBuildConfig")
}

tasks.withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompileCommon>().configureEach {
    dependsOn("generateBuildConfig")
}

tasks.withType<Test>().configureEach {
    testLogging {
        events("passed", "skipped", "failed")
    }
}

tasks.named("sourcesJar") {
    dependsOn(tasks.named("generateBuildConfig"))
}
