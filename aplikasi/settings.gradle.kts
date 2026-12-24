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
        // Tesseract4Android hanya terbit di JitPack. Pustaka lain tidak pernah diambil dari sana, dan sebaliknya.
        exclusiveContent {
            forRepository { maven("https://jitpack.io") }
            filter { includeGroup("cz.adaptech.tesseract4android") }
        }
        google()
        mavenCentral()
    }
}
rootProject.name = "Kloply"
include(":mesin", ":app")
