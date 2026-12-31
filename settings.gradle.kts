pluginManagement {
    repositories {
        google()
        // Maven Central (official host repo1.maven.org)
        maven("https://repo1.maven.org/maven2/")
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        // Maven Central (official host repo1.maven.org)
        maven("https://repo1.maven.org/maven2/")
    }
}
rootProject.name = "KatumbiQuiz"
include(":app")
