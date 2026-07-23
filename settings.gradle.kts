pluginManagement {
    repositories {
        gradlePluginPortal()
        google()
        mavenCentral()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        // karoo-ext from GitHub Packages. Requires read:packages credentials; see README.
        // Scoped to io.hammerhead so credential-free builds (e.g. :engine:test) never
        // query this repository.
        maven {
            url = uri("https://maven.pkg.github.com/hammerheadnav/karoo-ext")
            credentials {
                username = providers.gradleProperty("gpr.user").getOrElse(System.getenv("USERNAME"))
                password = providers.gradleProperty("gpr.key").getOrElse(System.getenv("TOKEN"))
            }
            content {
                includeGroup("io.hammerhead")
            }
        }
    }
}

rootProject.name = "karoo-endurance-guard"
include(":app")
include(":engine")
