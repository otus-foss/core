// Shared settings pages: the settings list, Appearance & behavior with the date-format choice, the
// theme page, the changelog, the contributors, which it reads from GitHub, and the licenses of Otus
// and of the software in it.
plugins {
    id("otus.kmp-compose-library")
    id("otus.screenshots")
    alias(libs.plugins.kotlinSerialization)
}

// The license page shows the files at the top of the repository, so there is no second copy to keep.
val licenseFiles =
    tasks.register<Sync>("licenseFiles") {
        from(files(rootDir.resolve("LICENSE"), rootDir.resolve("LICENSE-EXCEPTION.md"))) { into("files") }
        into(layout.buildDirectory.dir("licenseFiles"))
    }

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.avatar)
            api(projects.designsystem)
            api(projects.dateformat)
            api(projects.storage)
            implementation(libs.compose.resources)
            implementation(libs.kotlinx.coroutines.core)
            implementation(libs.kotlinx.serialization.json)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
            implementation(libs.ktor.client.mock)
        }
        getByName("androidHostTest").dependencies {
            implementation(libs.robolectric)
            implementation(libs.androidx.compose.ui.test)
            implementation(libs.androidx.compose.ui.test.manifest)
            implementation(libs.roborazzi)
            implementation(libs.roborazzi.compose)
            implementation(libs.navigation.event.compose)
        }
    }
}

compose.resources {
    packageOfResClass = "com.otusfoss.core.settings.resources"
    customDirectory("commonMain", licenseFiles.map { layout.projectDirectory.dir(it.destinationDir.path) })
}
