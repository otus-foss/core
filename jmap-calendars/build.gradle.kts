// JMAP for Calendars (draft-ietf-jmap-calendars): calendars, participant identities, and events over
// the jmap client. No UI and no app code, so Mail and Calendar can both use it.
plugins {
    id("otus.kmp-library")
    alias(libs.plugins.kotlinSerialization)
}

kotlin {
    sourceSets {
        commonMain.dependencies {
            api(projects.jmap)
            api(libs.kotlinx.datetime)
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }
}
