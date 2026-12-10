pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
        if (providers.gradleProperty("distributionChannel").orNull == "rustore") {
            exclusiveContent {
                forRepository {
                    maven {
                        url = uri("https://nexus-external.rustore.ru/repository/maven-rustore-exposed")
                    }
                }
                filter { includeGroup("ru.rustore.sdk") }
            }
        }
    }
}

rootProject.name = "AntennaCalculator"
include(":app", ":calculator-core")
