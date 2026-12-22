package com.example.client.mixin;

import com.example.client.NOtteryClientClient;
//? if >=1.21.1 {
import net.minecraft.client.DeltaTracker;
//?}
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Gui.class)
public class GuiMixin {
	//? if >=1.21.1 {
	@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void renderCustomCrosshair(GuiGraphics g, DeltaTracker deltaTracker, CallbackInfo ci) {
	//?} else {
	/*@Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
	private void renderCustomCrosshair(GuiGraphics g, float partialTick, CallbackInfo ci) {*/
	//?}
		if (!NOtteryClientClient.customCrosshair) return;
		int cx = g.guiWidth() / 2;
		int cy = g.guiHeight() / 2;
		int color = NOtteryClientClient.getSecondaryColor();
		int border = 0xCC000000;
		g.fill(cx - 1, cy - 1, cx + 1, cy + 1, color);
		g.fill(cx - 6, cy - 1, cx - 2, cy + 1, border);
		g.fill(cx - 5, cy - 1, cx - 2, cy, color);
		g.fill(cx + 2, cy - 1, cx + 6, cy + 1, border);
		g.fill(cx + 2, cy - 1, cx + 5, cy, color);
		g.fill(cx - 1, cy - 6, cx + 1, cy - 2, border);
		g.fill(cx - 1, cy - 5, cx, cy - 2, color);
		g.fill(cx - 1, cy + 2, cx + 1, cy + 6, border);
		g.fill(cx - 1, cy + 2, cx, cy + 5, color);
		ci.cancel();
	}
}
