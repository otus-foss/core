// Shares the processor between an app's work: what the user waits for goes first, and background
// work, model inference in particular, keeps to a few places. No UI, storage, or networking.
plugins {
    id("otus.kmp-library")
}

kotlin {
    sourceSets {
        commonMain.dependencies { api(libs.kotlinx.coroutines.core) }
        commonTest.dependencies {
            implementation(kotlin("test"))
            implementation(libs.kotlinx.coroutines.test)
        }
        getByName("androidHostTest").dependencies { implementation(libs.robolectric) }
    }
}
