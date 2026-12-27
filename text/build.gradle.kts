// Text matching for whole messages, which Kotlin's own functions copy once per match on Android. No dependencies.
plugins {
    id("otus.kmp-library")
}

kotlin {
    sourceSets {
        commonTest.dependencies { implementation(kotlin("test")) }
    }
}
