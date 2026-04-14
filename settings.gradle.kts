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
    }
}
rootProject.name = "WiomCSP"
include(
    ":app",
    ":core:common",
    ":core:model",
    ":core:data",
    ":core:network",
    ":core:database",
    ":feature:home",
    ":feature:netbox",
    ":feature:wallet",
    ":feature:auth",
    ":feature:installation",
    ":feature:my-team",
    ":feature:sla",
    ":feature:settings",
    ":feature:policies",
    ":feature:support",
    ":feature:pickup",
    ":feature:recharge",
)
