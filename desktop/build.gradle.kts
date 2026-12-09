import org.gradle.jvm.tasks.Jar

plugins {
    alias(libs.plugins.kotlin.jvm)
    application
}

kotlin {
    jvmToolchain(21)
}

dependencies {
    implementation(project(":shared"))
}

application {
    mainClass.set("com.example.desktop.MainKt")
}

sourceSets {
    main {
        resources {
            srcDir("../app/src/main/res/drawable")
            srcDir("../app/src/main/res/font")
        }
    }
}

tasks.named<ProcessResources>("processResources") {
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    exclude("*.xml")
}

val packageFatJar by tasks.registering(Jar::class) {
    group = "distribution"
    description = "Builds a runnable cross-platform PC JAR (GutsEclipse-PC.jar)"
    archiveBaseName.set("GutsEclipse-PC")
    archiveVersion.set("")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE
    manifest {
        attributes["Main-Class"] = "com.example.desktop.MainKt"
    }
    from(sourceSets.main.get().output)
    dependsOn(configurations.runtimeClasspath)
    from({
        configurations.runtimeClasspath.get()
            .filter { it.name.endsWith("jar") }
            .map { zipTree(it) }
    })
}

val packageDesktopApp by tasks.registering(Exec::class) {
    group = "distribution"
    description = "Packages a native desktop executable (.exe on Windows, app-image on Linux/macOS) using JDK jpackage"
    dependsOn(packageFatJar)

    val outDir = layout.buildDirectory.dir("jpackage")
    val inputDir = layout.buildDirectory.dir("jpackage-input")
    val jarFile = packageFatJar.flatMap { it.archiveFile }
    val osName = System.getProperty("os.name").lowercase()
    val pkgType = when {
        osName.contains("win") -> "exe"
        osName.contains("mac") -> "app-image"
        else -> "app-image"
    }

    doFirst {
        val inDir = inputDir.get().asFile
        inDir.deleteRecursively()
        inDir.mkdirs()
        jarFile.get().asFile.copyTo(inDir.resolve("GutsEclipse-PC.jar"), overwrite = true)

        val out = outDir.get().asFile
        out.deleteRecursively()
        out.mkdirs()

        val javaBin = System.getProperty("java.home") + "/bin/jpackage"
        val icoFile = file("src/main/resources/app_icon.ico")
        val pngFile = file("../app/src/main/res/drawable/ic_brand_icon_custom.png")
        val args = mutableListOf(
            javaBin,
            "--type", pkgType,
            "--name", "GutsEclipse",
            "--app-version", "1.0.0",
            "--vendor", "Guts Eclipse",
            "--input", inDir.absolutePath,
            "--main-jar", "GutsEclipse-PC.jar",
            "--main-class", "com.example.desktop.MainKt",
            "--dest", out.absolutePath,
        )
        if (osName.contains("win")) {
            if (icoFile.exists()) args.addAll(listOf("--icon", icoFile.absolutePath))
            args.addAll(listOf("--win-shortcut", "--win-menu", "--win-dir-chooser"))
        } else if (pngFile.exists()) {
            args.addAll(listOf("--icon", pngFile.absolutePath))
        }
        commandLine(args)
    }
}
