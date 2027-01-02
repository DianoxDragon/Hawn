plugins {
    // Downloads the JDKs required by the toolchains automatically
    id("org.gradle.toolchains.foojay-resolver-convention") version "1.0.0"
}

rootProject.name = "Hawn"

// The API for the other plugins (since 1.9.0)
include("hawn-api")
