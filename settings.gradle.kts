pluginManagement {
	repositories {
		maven("https://" + "maven.fabricmc.net/")
		maven("https://" + "maven.kikugie.dev/releases")
		maven("https://" + "maven.kikugie.dev/snapshots")
		mavenCentral()
		gradlePluginPortal()
	}
}

plugins {
	id("dev.kikugie.stonecutter") version "0.5.2"
}

stonecutter {
	kotlinController = true
	centralScript = "build.gradle.kts"
	create(rootProject) {
		versions("1.20.4", "1.21.1", "1.21.4", "1.21.11")
		vcsVersion = "1.21.1"
	}
}

rootProject.name = "nottery-client"
