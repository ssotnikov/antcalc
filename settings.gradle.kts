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
            // The upstream repository can drop older SDK releases. Keep the exact Maven
            // artifacts for this flavor, including their original transitive dependency data.
            val sdk = rootDir.resolve("app/src/rustore/maven")
            val digest = java.security.MessageDigest.getInstance("SHA-256")
            val inventory = sdk.resolve("ru").walkTopDown().filter { it.isFile }.map { file ->
                val hash = java.util.HexFormat.of().formatHex(digest.digest(file.readBytes()))
                "$hash  ${file.relativeTo(sdk).invariantSeparatorsPath}"
            }.sorted().toList()
            require(inventory.isNotEmpty() && inventory == sdk.resolve("SHA256SUMS").readLines().sorted()) {
                "RuStore SDK files do not match the pinned SHA256SUMS"
            }
            val pinned = maven { url = sdk.toURI() }
            val upstream = maven {
                url = uri("https://nexus-external.rustore.ru/repository/maven-rustore-exposed")
            }
            exclusiveContent {
                forRepositories(pinned, upstream)
                filter { includeGroup("ru.rustore.sdk") }
            }
        }
    }
}

rootProject.name = "AntennaCalculator"
include(":app", ":calculator-core")
