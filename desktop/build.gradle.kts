import org.jetbrains.compose.desktop.application.dsl.TargetFormat
import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.awt.Color
import java.awt.RenderingHints
import java.awt.image.BufferedImage
import javax.imageio.ImageIO

plugins {
    kotlin("jvm")
    kotlin("plugin.compose")
    kotlin("plugin.serialization")
    id("org.jetbrains.compose")
    id("app.cash.licensee")
}

group = "id.kreasiapps"
version = "0.2.1"

@Suppress("UNCHECKED_CAST")
licensee {
    (rootProject.extra["permissiveLicences"] as List<String>).forEach { allow(it) }
    // Compose Desktop and Skiko are Apache-2.0; their POM metadata is covered by the allow list above.
    allowDependency("org.jetbrains.skiko", "skiko-awt-runtime-linux-x64", "0.9.37") {
        because("Apache-2.0, Skiko licence")
    }
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

val generatedIconDir = layout.buildDirectory.dir("generated/nadakreasi-icon")
val generateNadaKreasiIcon by tasks.registering {
    group = "build"
    description = "Generates the NadaKreasi PNG icon from drawing instructions."
    val output = generatedIconDir.map { it.file("nadakreasi.png") }
    outputs.file(output)
    doLast {
        val file = output.get().asFile
        file.parentFile.mkdirs()
        val image = BufferedImage(512, 512, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON)
        graphics.color = Color(234, 88, 12)
        graphics.fillRoundRect(24, 24, 464, 464, 112, 112)
        graphics.color = Color(255, 247, 237)
        graphics.fillOval(112, 112, 288, 288)
        graphics.color = Color(234, 88, 12)
        graphics.fillOval(176, 176, 160, 160)
        graphics.color = Color(255, 247, 237)
        graphics.fillOval(232, 232, 48, 48)
        graphics.color = Color(124, 45, 18)
        listOf(150 to 70, 205 to 120, 260 to 160, 315 to 105).forEach { (x, height) ->
            graphics.fillRoundRect(x, 256 - height / 2, 28, height, 14, 14)
        }
        graphics.dispose()
        check(ImageIO.write(image, "png", file)) { "PNG writer tidak tersedia" }
    }
}

sourceSets {
    main {
        resources.srcDir(generatedIconDir)
    }
}

tasks.named("processResources") {
    dependsOn(generateNadaKreasiIcon)
}

dependencies {
    implementation(project(":engine"))
    implementation(compose.desktop.currentOs)
    implementation("org.jetbrains.compose.material3:material3:1.12.0-alpha03")
    implementation("org.jetbrains.compose.material:material-icons-extended:1.7.3")
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-swing:1.11.0")
    implementation("io.coil-kt.coil3:coil-compose:3.6.3")
    implementation("io.coil-kt.coil3:coil-network-okhttp:3.6.3")
    implementation("org.xerial:sqlite-jdbc:3.50.3.0")
    implementation("com.github.hypfvieh:dbus-java-core:5.1.0")
    implementation("com.github.hypfvieh:dbus-java-transport-native-unixsocket:5.1.0")

    testImplementation(kotlin("test"))
    testImplementation("junit:junit:4.13.2")
}

compose.desktop {
    application {
        mainClass = "id.kreasiapps.nadakreasi.MainKt"
        jvmArgs += listOf("-Dfile.encoding=UTF-8")

        nativeDistributions {
            targetFormats(TargetFormat.Deb)
            packageName = "nadakreasi"
            packageVersion = "0.2.1"
            description = "NadaKreasi - pemutar musik Linux dari Kreasi Apps"
            vendor = "Kreasi Apps"
            copyright = "Copyright (C) 2026 Kreasi Apps and Auvalys contributors"
            licenseFile.set(rootProject.file("LICENSE"))
            modules(
                "java.sql",
                "java.naming",
                "java.prefs",
                "java.management",
                "jdk.unsupported",
                "jdk.security.auth",
                "jdk.crypto.ec",
            )

            linux {
                packageName = "nadakreasi"
                debMaintainer = "kreasiapps@users.noreply.github.com"
                menuGroup = "AudioVideo"
                appCategory = "AudioVideo"
                iconFile.set(generatedIconDir.map { it.file("nadakreasi.png") })
                debPackageVersion = "0.2.1"
            }
        }
    }
}

val finalizeDeb by tasks.registering(Exec::class) {
    group = "distribution"
    description = "Finalizes .deb dependencies and desktop entry metadata."
    commandLine(
        "sh",
        project.file("packaging/finalize-deb.sh").absolutePath,
        layout.buildDirectory.dir("compose/binaries/main/deb").get().asFile.absolutePath,
    )
}

tasks.matching { it.name == "packageDeb" }.configureEach {
    finalizedBy(finalizeDeb)
}

tasks.withType<Test> {
    useJUnit()
    testLogging {
        events("passed", "failed", "skipped")
        exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL
    }
}
