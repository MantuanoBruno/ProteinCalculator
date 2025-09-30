pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)  // Mantém o modo "prefer settings" (causa do erro, mas é bom)
    repositories {
        google()  // Para Android SDK e dependências Google
        mavenCentral()  // Para libs como Compose, Retrofit, Kotlin
        gradlePluginPortal()  // Para plugins Gradle
    }
}

rootProject.name = "MetadeProteina"
include(":app")  // Inclui o módulo app (ajuste se tiver mais módulos)
