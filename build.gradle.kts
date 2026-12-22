plugins {
	id("fabric-loom") version "1.14-SNAPSHOT"
}

version = "1.0.0+${stonecutter.current.version}"
group = "com.example"

repositories {
	mavenCentral()
}

dependencies {
	minecraft("com.mojang:minecraft:${property("minecraft_version")}")
	mappings(loom.officialMojangMappings())
	modImplementation("net.fabricmc:fabric-loader:${property("loader_version")}")
	modImplementation("net.fabricmc.fabric-api:fabric-api:${property("fabric_version")}")
}

loom {
	splitEnvironmentSourceSets()
	mods {
		create("nottery-client") {
			sourceSet(sourceSets["main"])
			sourceSet(sourceSets["client"])
		}
	}
}

java {
	val javaVer = if (stonecutter.eval(stonecutter.current.version, ">=1.20.5")) JavaVersion.VERSION_21 else JavaVersion.VERSION_17
	sourceCompatibility = javaVer
	targetCompatibility = javaVer
}
