// Shared settings pages: the settings list, Appearance & behavior with the date-format choice, the
// theme page, and the changelog.
plugins {
    id("otus.kmp-compose-library")
    id("otus.screenshots")
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.designsystem)
            api(projects.dateformat)
            api(projects.storage)
            implementation(libs.compose.resources)
            implementation(libs.kotlinx.coroutines.core)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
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
