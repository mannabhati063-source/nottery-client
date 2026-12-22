package com.example.client.mixin;

import com.example.client.NOtteryClientClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseHandlerMixin {
	@Shadow private double accumulatedDX;
	@Shadow private double accumulatedDY;

	@Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
	private void onMouseScroll(long window, double horizontal, double vertical, CallbackInfo ci) {
		if (NOtteryClientClient.isZooming) {
			NOtteryClientClient.zoomFov -= (int) (vertical * 4);
			if (NOtteryClientClient.zoomFov < 5) NOtteryClientClient.zoomFov = 5;
			if (NOtteryClientClient.zoomFov > 65) NOtteryClientClient.zoomFov = 65;
			ci.cancel();
		}
	}

	@Inject(method = "turnPlayer", at = @At("HEAD"), cancellable = true)
	private void onTurnPlayer(double movementTime, CallbackInfo ci) {
		if (NOtteryClientClient.isFreelooking) {
			Minecraft mc = Minecraft.getInstance();
			double sens = mc.options.sensitivity().get() * 0.6 + 0.2;
			double mult = sens * sens * sens * 8.0;
			NOtteryClientClient.freelookYaw += (float) (this.accumulatedDX * mult * 0.15);
			NOtteryClientClient.freelookPitch = Math.max(-90.0f, Math.min(90.0f, NOtteryClientClient.freelookPitch + (float) (this.accumulatedDY * mult * 0.15)));
			this.accumulatedDX = 0.0;
			this.accumulatedDY = 0.0;
			ci.cancel();
		}
	}
}
