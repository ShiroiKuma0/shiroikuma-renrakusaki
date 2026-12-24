import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import org.jetbrains.kotlin.gradle.tasks.KotlinCompile
import org.jetbrains.kotlin.konan.properties.Properties
import java.io.FileInputStream
import java.time.Instant
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

plugins {
    alias(libs.plugins.android)
    alias(libs.plugins.ksp)
    alias(libs.plugins.detekt)
}

val keystorePropertiesFile: File = rootProject.file("keystore.properties")
val keystoreProperties = Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(FileInputStream(keystorePropertiesFile))
}

fun hasSigningVars(): Boolean {
    return providers.environmentVariable("SIGNING_KEY_ALIAS").orNull != null
            && providers.environmentVariable("SIGNING_KEY_PASSWORD").orNull != null
            && providers.environmentVariable("SIGNING_STORE_FILE").orNull != null
            && providers.environmentVariable("SIGNING_STORE_PASSWORD").orNull != null
}

// 白い熊 fork version: <upstream VERSION_NAME>+<pin>+<NNN>, e.g. 1.6.0+2026-07-27.23-42.g6ce54d44+143.
// - The pin (global git-versioning skill) names the upstream commit `custom` is rebased onto: the
//   merge-base of HEAD and `main` (the upstream mirror) — not our HEAD, not main's tip — with that
//   commit's committer time in UTC, so versions sort in the order of our syncs. Without git or a local
//   `main` the pin is empty; the build never fails over it.
// - NNN is BUILD_NUMBER, zero-padded in names only. It counts on one base: on a new base (the
//   merge-base differs from FORK_BASE) the build is +000.
// - The version code is FORK_VERSION_CODE, a plain number that only rises; nothing computes it.
// buildFoss writes all three back to gradle.properties for the next build.
val repoRootDir: File = project.rootDir
fun gitOutput(vararg command: String): String = try {
    providers.exec {
        commandLine(*command)
        workingDir = repoRootDir
        isIgnoreExitValue = true
    }.standardOutput.asText.get().trim()
} catch (e: Exception) {
    println("Git command [${command.joinToString(" ")}] failed [$e]")
    ""
}

val upstreamBaseSha = gitOutput("git", "merge-base", "HEAD", "main").take(8)
val upstreamBaseStamp = if (upstreamBaseSha.length == 8) {
    gitOutput("git", "show", "-s", "--format=%ct", upstreamBaseSha).toLongOrNull()?.let {
        Instant.ofEpochSecond(it).atZone(ZoneOffset.UTC).format(DateTimeFormatter.ofPattern("yyyy-MM-dd.HH-mm"))
    } ?: ""
} else {
    ""
}
val upstreamPin = when {
    upstreamBaseSha.length != 8 -> ""
    upstreamBaseStamp.length == 16 -> "+$upstreamBaseStamp.g$upstreamBaseSha"
    else -> "+g$upstreamBaseSha" // git is there, but the timestamp lookup failed
}

val forkBase = project.property("FORK_BASE").toString()
val isNewBase = upstreamBaseSha.length == 8 && upstreamBaseSha != forkBase
val forkBuildNumber = if (isNewBase) 0 else project.property("BUILD_NUMBER").toString().toInt()
val forkVersionCode = project.property("FORK_VERSION_CODE").toString().toInt()
val forkVersionName = "${project.property("VERSION_NAME")}$upstreamPin+%03d".format(forkBuildNumber)

base {
    archivesName = "shiroikuma-renrakusaki_${forkVersionName}_arm64-v8a"
}

android {
    compileSdk = project.libs.versions.app.build.compileSDKVersion.get().toInt()

    defaultConfig {
        applicationId = project.property("APP_ID").toString()
        minSdk = project.libs.versions.app.build.minimumSDK.get().toInt()
        targetSdk = project.libs.versions.app.build.targetSDK.get().toInt()
        versionName = forkVersionName
        versionCode = forkVersionCode
        ksp {
            arg("room.schemaLocation", "$projectDir/schemas")
        }
    }

    signingConfigs {
        if (keystorePropertiesFile.exists()) {
            register("release") {
                keyAlias = keystoreProperties.getProperty("keyAlias")
                keyPassword = keystoreProperties.getProperty("keyPassword")
                storeFile = file(keystoreProperties.getProperty("storeFile"))
                storePassword = keystoreProperties.getProperty("storePassword")
            }
        } else if (hasSigningVars()) {
            register("release") {
                keyAlias = providers.environmentVariable("SIGNING_KEY_ALIAS").get()
                keyPassword = providers.environmentVariable("SIGNING_KEY_PASSWORD").get()
                storeFile = file(providers.environmentVariable("SIGNING_STORE_FILE").get())
                storePassword = providers.environmentVariable("SIGNING_STORE_PASSWORD").get()
            }
        } else {
            logger.warn("Warning: No signing config found. Build will be unsigned.")
        }
    }

    buildFeatures {
        viewBinding = true
        buildConfig = true
    }

    buildTypes {
        debug {
            applicationIdSuffix = ".debug"
        }
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
            if (keystorePropertiesFile.exists() || hasSigningVars()) {
                signingConfig = signingConfigs.getByName("release")
            }
        }
    }

    flavorDimensions.add("variants")
    productFlavors {
        register("foss")
        register("gplay")
    }

    sourceSets {
        getByName("main").java.directories.add("src/main/kotlin")
    }

    compileOptions {
        val currentJavaVersionFromLibs = JavaVersion.valueOf(libs.versions.app.build.javaVersion.get())
        sourceCompatibility = currentJavaVersionFromLibs
        targetCompatibility = currentJavaVersionFromLibs
    }

    dependenciesInfo {
        includeInApk = false
    }

    // Fork (+138): the locale declaration is hand-written (res/xml/locales_config.xml, the short list the
    // App language picker offers), so none is generated.

    tasks.withType<KotlinCompile> {
        compilerOptions.jvmTarget.set(
            JvmTarget.fromTarget(project.libs.versions.app.build.kotlinJVMTarget.get())
        )
    }

    namespace = project.property("APP_NAMESPACE").toString()

    lint {
        checkReleaseBuilds = false
        abortOnError = true
        warningsAsErrors = false
        baseline = file("lint-baseline.xml")
        lintConfig = rootProject.file("lint.xml")
    }

    bundle {
        language {
            enableSplit = false
        }
    }
}

detekt {
    baseline = file("detekt-baseline.xml")
    config.setFrom("$rootDir/detekt.yml")
    buildUponDefaultConfig = true
    allRules = false
}

tasks.register("buildFoss") {
    description = "Build the signed foss release APK, copy it to ~/tmp, and raise the fork counters"
    dependsOn("assembleFossRelease")
    doLast {
        val apkName = "shiroikuma-renrakusaki_${forkVersionName}_arm64-v8a.apk"
        val outputDir = layout.buildDirectory.dir("outputs/apk/foss/release").get().asFile
        val targetDir = File(System.getProperty("user.home"), "tmp")
        targetDir.mkdirs()
        outputDir.listFiles { _, name -> name.endsWith(".apk") }?.firstOrNull()?.let { apk ->
            val targetFile = File(targetDir, apkName)
            apk.copyTo(targetFile, overwrite = true)
            println("\u001b[1;36m>>> ~/tmp/$apkName\u001b[0m")
        }

        // The next build's numbers (the counter is stored unpadded; only names pad it)
        val propsFile = rootProject.file("gradle.properties")
        var props = propsFile.readText()
        fun put(key: String, value: String) {
            props = props.replace(Regex("(?m)^$key=.*$"), "$key=$value")
        }
        put("BUILD_NUMBER", (forkBuildNumber + 1).toString())
        put("FORK_VERSION_CODE", (forkVersionCode + 1).toString())
        if (isNewBase) put("FORK_BASE", upstreamBaseSha)
        propsFile.writeText(props)
        println("\u001b[1;36m>>> next build: +%03d, version code ${forkVersionCode + 1}\u001b[0m".format(forkBuildNumber + 1))
    }
}

dependencies {
    implementation(libs.fossify.commons)
    implementation(libs.libphonenumber)
    implementation(libs.geocoder)
    implementation(libs.androidx.swiperefreshlayout)
    implementation(libs.androidx.documentfile)
    implementation(libs.autofittextview)
    implementation(libs.ezvcard)
    implementation(libs.indicatorfastscroll)
    implementation(libs.bundles.room)
    ksp(libs.androidx.room.compiler)
    detektPlugins(libs.compose.detekt)
}
