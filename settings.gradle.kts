rootProject.name = "NeoMambiMeshChat"
enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

pluginManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositories {
        google {
            mavenContent {
                includeGroupAndSubgroups("androidx")
                includeGroupAndSubgroups("com.android")
                includeGroupAndSubgroups("com.google")
            }
        }
        mavenCentral()
        // Freedom Mesh SDK releases, published by github.com/NeoMambiOrg/freedom-mesh.
        maven {
            name = "freedomMesh"
            url = uri(providers.gradleProperty("freedomMesh.repo").getOrElse("https://neomambiorg.github.io/freedom-mesh/maven"))
            content { includeGroup("com.neomambi.freedom") }
        }
    }
}

// Local development against a checkout of the SDK: pass -PfreedomMesh.local=true
// (or set it in ~/.gradle/gradle.properties) and keep freedom-mesh next to this
// repository. The released artifact is then replaced by the local sources.
if (providers.gradleProperty("freedomMesh.local").orNull == "true") {
    includeBuild(providers.gradleProperty("freedomMesh.path").getOrElse("../freedom-mesh")) {
        dependencySubstitution {
            substitute(module("com.neomambi.freedom:mesh")).using(project(":mesh"))
        }
    }
}

include(":composeApp")
