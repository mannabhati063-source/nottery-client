package com.example.client.mixin;

import com.example.client.NotteryTitleScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public class TitleScreenMixin {
	@Inject(method = "init", at = @At("HEAD"), cancellable = true)
	private void replaceTitleScreen(CallbackInfo ci) {
		Minecraft.getInstance().setScreen(new NotteryTitleScreen());
		ci.cancel();
	}
}
