import com.vanniktech.maven.publish.AndroidSingleVariantLibrary

/**
 * Convention plugin configuring dual publishing for Android library modules:
 * - Maven Central via Sonatype Central Portal (com.vanniktech.maven.publish)
 * - GitHub Packages Maven Registry
 * - LocalStaging repository (build/staging-repo) for signed dry-run verification
 *
 * All credentials are resolved exclusively from environment variables:
 * - GitHub Packages: GITHUB_ACTOR, GITHUB_TOKEN
 * - Maven Central: ORG_GRADLE_PROJECT_mavenCentralUsername, ORG_GRADLE_PROJECT_mavenCentralPassword
 * - GPG Signing: ORG_GRADLE_PROJECT_signingInMemoryKey,
 *   ORG_GRADLE_PROJECT_signingInMemoryKeyId,
 *   ORG_GRADLE_PROJECT_signingInMemoryKeyPassword
 */
plugins {
    id("com.vanniktech.maven.publish")
}

group = "tech.dojo.pay"

val isSnapshot = (findProperty("USE_SNAPSHOT") as? String)?.toBoolean() == true
val automaticRelease = (findProperty("mavenCentralAutomaticPublishing") as? String)?.toBoolean() ?: true

val moduleDisplayName = when (project.name) {
    "sdk" -> "Dojo Pay Android Core SDK"
    "uisdk" -> "Dojo Pay Android UI SDK"
    else -> "Dojo Pay Android SDK (${project.name})"
}

val moduleDescription = when (project.name) {
    "sdk" -> "Core Android SDK for integrating Dojo Pay payments"
    "uisdk" -> "Drop-in UI components and checkout flows for Dojo Pay on Android"
    else -> "Dojo Pay Android SDK"
}

mavenPublishing {
    configure(
        AndroidSingleVariantLibrary(
            variant = "release",
            sourcesJar = true,
            publishJavadocJar = true,
        ),
    )

    publishToMavenCentral(automaticRelease = automaticRelease)
    signAllPublications()

    pom {
        name.set(moduleDisplayName)
        description.set(moduleDescription)
        inceptionYear.set("2023")
        url.set("https://github.com/Dojo-Engineering/android-dojo-pay-sdk")

        licenses {
            license {
                name.set("MIT License")
                url.set("https://opensource.org/licenses/MIT")
                distribution.set("repo")
            }
        }

        developers {
            developer {
                id.set("dojo-engineering")
                name.set("Dojo Engineering")
                url.set("https://github.com/Dojo-Engineering")
            }
        }

        scm {
            url.set("https://github.com/Dojo-Engineering/android-dojo-pay-sdk")
            connection.set("scm:git:git://github.com/Dojo-Engineering/android-dojo-pay-sdk.git")
            developerConnection.set("scm:git:ssh://git@github.com/Dojo-Engineering/android-dojo-pay-sdk.git")
        }
    }
}

afterEvaluate {
    val effectiveVersion = if (isSnapshot) "${project.version}-SNAPSHOT" else project.version.toString()
    mavenPublishing {
        coordinates(
            groupId = "tech.dojo.pay",
            artifactId = project.name,
            version = effectiveVersion,
        )
    }
}

publishing {
    repositories {
        maven {
            name = "GitHubPackages"
            url = uri("https://maven.pkg.github.com/Dojo-Engineering/android-dojo-pay-sdk")
            credentials {
                username = System.getenv("GITHUB_ACTOR")
                password = System.getenv("GITHUB_TOKEN")
            }
        }

        maven {
            name = "LocalStaging"
            url = uri(layout.buildDirectory.dir("staging-repo"))
        }
    }
}
