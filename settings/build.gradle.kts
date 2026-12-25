// Shared settings pages: the settings list, Appearance & behavior with the date-format choice, the
// theme page, the changelog, and the contributors, which it reads from GitHub.
plugins {
    id("otus.kmp-compose-library")
    id("otus.screenshots")
    alias(libs.plugins.kotlinSerialization)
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

compose.resources { packageOfResClass = "com.otusfoss.core.settings.resources" }
