package com.example.client.mixin;

import com.example.client.NOtteryClientClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ScreenEffectRenderer;
//? if >=1.21.4 {
/*import net.minecraft.client.renderer.MultiBufferSource;*/
//?}
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ScreenEffectRenderer.class)
public class ScreenEffectRendererMixin {
	//? if >=1.21.4 {
	/*@Inject(method = "renderFire", at = @At("HEAD"))
	private static void lowerFireOverlay(PoseStack poseStack, MultiBufferSource bufferSource, CallbackInfo ci) {
		if (NOtteryClientClient.lowFire) poseStack.translate(0.0f, -0.28f, 0.0f);
	}*/
	//?} else {
	@Inject(method = "renderFire", at = @At("HEAD"))
	private static void lowerFireOverlay(Minecraft client, PoseStack poseStack, CallbackInfo ci) {
		if (NOtteryClientClient.lowFire) poseStack.translate(0.0f, -0.28f, 0.0f);
	}
	//?}
}
