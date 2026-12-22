package com.example.client.mixin;

import com.example.client.NOtteryClientClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void disableHurtCam(PoseStack poseStack, float partialTicks, CallbackInfo ci) {
		if (NOtteryClientClient.noHurtCam) {
			ci.cancel();
		}
	}
}
