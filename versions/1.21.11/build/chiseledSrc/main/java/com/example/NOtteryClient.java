package com.example;

import net.fabricmc.api.ModInitializer;
//? if >=1.21.11 {
import net.minecraft.resources.Identifier;
//?} else {
/*import net.minecraft.resources.ResourceLocation;
*///?}
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class NOtteryClient implements ModInitializer {
	public static final String MOD_ID = "nottery-client";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		LOGGER.info("Nottery Client initialized!");
	}

	//? if >=1.21.11 {
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
	//?} elif >=1.21.1 {
	/*public static ResourceLocation id(String path) {
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
	*///?} else {
	/*public static ResourceLocation id(String path) {
		return new ResourceLocation(MOD_ID, path);
	}*/
	//?}
}
