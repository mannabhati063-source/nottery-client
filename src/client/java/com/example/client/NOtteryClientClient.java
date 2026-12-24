package com.example.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.InteractionResult;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
//? if >=1.21.11 {
/*import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.resources.Identifier;*/
//?} else {
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.resources.ResourceLocation;
//?}

import java.awt.Color;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

public class NOtteryClientClient implements ClientModInitializer {
	public static boolean toggleSprint = true, toggleSneak = false, freelookEnabled = true, fullbright = false, noHurtCam = true, customCrosshair = true, lowFire = true, isZooming = false, isFreelooking = false;
	public static int zoomFov = 30, themeIndex = 0;
	public static float freelookYaw = 0.0f, freelookPitch = 0.0f;
	public static boolean hudWatermark = true, hudFpsPing = true, hudCps = true, hudCoords = true, hudKeystrokes = true, hudArmor = true, hudTarget = true, hudPotions = true, hudReach = true, hudCombo = true, autoGg = true, hitParticles = true;
	public static boolean cosmeticHalo = true, cosmeticWings = false, cosmeticCape = true;
	public static double lastReach = 0.0; public static int comboCount = 0; public static long lastComboTime = 0, lastGgTime = 0;
	public static long lastReachTime = 0;
	public static int[] hudX = new int[]{ 8, 8, 8, 8, 8, 8, 220, 8, 220, 220 };
	public static int[] hudY = new int[]{ 8, 26, 44, 62, 84, 158, 12, 245, 56, 74 };
	public static float[] hudScale = new float[]{ 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f, 1.0f };

	private static boolean syncedInitialOptions = false, wasZooming = false, wasLeftDown = false, wasRightDown = false;
	private static int savedFov = 70;
	private static final List<Long> leftClicks = new ArrayList<>(), rightClicks = new ArrayList<>();
	private static LivingEntity lastTarget = null;
	private static long lastTargetTime = 0;
	private static KeyMapping menuKey, sprintKey, sneakKey, fullbrightKey, zoomKey, freelookKey;
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("nottery-client.properties");

	public static int getPrimaryColor() {
		return switch (themeIndex) {
			case 1 -> 0xFF38BDF8;
			case 2 -> 0xFFA855F7;
			case 3 -> Color.HSBtoRGB((System.currentTimeMillis() % 4000L) / 4000f, 0.85f, 1.0f) | 0xFF000000;
			default -> 0xFFEF4444;
		};
	}

	public static int getSecondaryColor() {
		return switch (themeIndex) {
			case 1 -> 0xFFF8FAFC;
			case 2 -> 0xFFE9D5FF;
			case 3 -> Color.HSBtoRGB(((System.currentTimeMillis() + 1000L) % 4000L) / 4000f, 0.75f, 1.0f) | 0xFF000000;
			default -> 0xFFFFFFFF;
		};
	}

	public static String getThemeName() {
		return switch (themeIndex) { case 1 -> "ARCTIC"; case 2 -> "NEBULA"; case 3 -> "CHROMA"; default -> "CRIMSON"; };
	}
	@Override
	public void onInitializeClient() {
		loadConfig();
		//? if >=1.21.9 {
		/*KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("nottery-client", "client"));
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
		sprintKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.togglesprint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, cat));
		sneakKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.togglesneak", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, cat));
		fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.fullbright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, cat));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));
		freelookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.freelook", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, cat));*/
		//?} else {
		String cat = "category.nottery.client";
		menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
		sprintKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.togglesprint", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_I, cat));
		sneakKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.togglesneak", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_V, cat));
		fullbrightKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.fullbright", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_G, cat));
		zoomKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.zoom", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_C, cat));
		freelookKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.nottery.freelook", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_LEFT_ALT, cat));
		//?}

		AttackEntityCallback.EVENT.register((pl, w, h, ent, hr) -> { if (w.isClientSide() && pl == Minecraft.getInstance().player) { long n = System.currentTimeMillis(); if (n - lastComboTime >= 4000) comboCount = 0; comboCount++; lastComboTime = n; if (hitParticles) w.addParticle(ParticleTypes.ENCHANTED_HIT, ent.getX(), ent.getY() + 1.0, ent.getZ(), 0.0, 0.2, 0.0); } return InteractionResult.PASS; }); ClientReceiveMessageEvents.GAME.register((msg, ov) -> { if (!autoGg || ov) return; Minecraft mc = Minecraft.getInstance(); if (mc.player == null || mc.getConnection() == null) return; String t = msg.getString().toLowerCase(); long n = System.currentTimeMillis(); if (n - lastGgTime >= 5000 && (t.contains("1st killer") || t.contains("victory!") || t.contains("you won") || t.contains("winner:") || t.contains("game over"))) { lastGgTime = n; mc.getConnection().sendChat("gg"); } }); ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (client.options != null && !syncedInitialOptions) {
				client.options.toggleSprint().set(toggleSprint);
				client.options.toggleCrouch().set(toggleSneak);
				syncedInitialOptions = true;
			}
			if (client.player == null) return; if (client.player.hurtTime != 0 || System.currentTimeMillis() - lastComboTime >= 4000) comboCount = 0;
			while (menuKey.consumeClick()) client.setScreen(new NotteryMenuScreen());
			toggleSprint = client.options.toggleSprint().get();
			toggleSneak = client.options.toggleCrouch().get();
			while (sprintKey.consumeClick()) { toggleSprint = !toggleSprint; client.options.toggleSprint().set(toggleSprint); saveConfig(); }
			while (sneakKey.consumeClick()) { toggleSneak = !toggleSneak; client.options.toggleCrouch().set(toggleSneak); saveConfig(); }
			while (fullbrightKey.consumeClick()) { fullbright = !fullbright; saveConfig(); }

			if (fullbright) client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
			else client.player.removeEffect(MobEffects.NIGHT_VISION);

			isZooming = zoomKey.isDown();
			if (isZooming) {
				if (!wasZooming) { savedFov = client.options.fov().get(); zoomFov = 30; wasZooming = true; }
				client.options.fov().set(zoomFov);
			} else if (wasZooming) { client.options.fov().set(savedFov); wasZooming = false; }

			boolean altDown = freelookEnabled && freelookKey.isDown();
			if (altDown && !isFreelooking) { freelookYaw = client.player.getYRot(); freelookPitch = client.player.getXRot(); isFreelooking = true; }
			else if (!altDown && isFreelooking) { isFreelooking = false; }

			if (client.crosshairPickEntity instanceof LivingEntity living && living.isAlive()) { lastTarget = living; lastTargetTime = System.currentTimeMillis(); }
			else if (lastTarget != null && (!lastTarget.isAlive() || System.currentTimeMillis() - lastTargetTime > 4000)) { lastTarget = null; }

			long now = System.currentTimeMillis();
			boolean leftDown = client.options.keyAttack.isDown(), rightDown = client.options.keyUse.isDown();
			if (leftDown && !wasLeftDown) {
				leftClicks.add(now);
				if (client.crosshairPickEntity != null) { lastReach = Math.round(client.player.distanceTo(client.crosshairPickEntity) * 100.0) / 100.0; lastReachTime = now; }
			}
			if (rightDown && !wasRightDown) rightClicks.add(now);
			wasLeftDown = leftDown; wasRightDown = rightDown;
			leftClicks.removeIf(t -> now - t > 1000); rightClicks.removeIf(t -> now - t > 1000);
		});

		//? if >=1.21.11 {
		/*HudElementRegistry.attachElementAfter(VanillaHudElements.HOTBAR, Identifier.fromNamespaceAndPath("nottery-client", "hud"), (g, dt) -> {
			Minecraft client = Minecraft.getInstance();
			if (client.player != null && !client.options.hideGui) renderAllHudWidgets(g, client, false);
		});*/
		//?} else {
		HudRenderCallback.EVENT.register((g, dt) -> {
			Minecraft client = Minecraft.getInstance();
			if (client.player != null && !client.options.hideGui) renderAllHudWidgets(g, client, false);
		});
		WorldRenderEvents.AFTER_ENTITIES.register(context -> {
			Minecraft client = Minecraft.getInstance();
			if (client.player == null || context.consumers() == null) return;
			PoseStack ps = context.matrixStack();
			Vec3 cam = context.camera().getPosition();
			//? if >=1.21.1 {
			float pt = context.tickCounter().getGameTimeDeltaPartialTick(true);
			//?} else {
			/*float pt = context.tickDelta();*/
			//?}
			ps.pushPose();
			ps.translate(Mth.lerp(pt, client.player.xo, client.player.getX()) - cam.x, Mth.lerp(pt, client.player.yo, client.player.getY()) - cam.y, Mth.lerp(pt, client.player.zo, client.player.getZ()) - cam.z);
			ps.mulPose(Axis.YP.rotationDegrees(180.0f - Mth.lerp(pt, client.player.yBodyRotO, client.player.yBodyRot)));
			NotteryCosmeticsRenderer.renderAll(client.player, ps, context.consumers());
			ps.popPose();
		});
		//?}
	}
	public static void renderAllHudWidgets(GuiGraphics g, Minecraft client, boolean editMode) {
		if (client.player == null) return;
		int primary = getPrimaryColor(), secondary = getSecondaryColor();
		if (hudWatermark) { beginWidget(g, 0); drawHudPill(g, client, 0, 0, "NOTTERY ", "CLIENT", secondary, editMode); endWidget(g); }
		if (hudFpsPing) {
			beginWidget(g, 1); int ping = 0;
			if (client.getConnection() != null) { PlayerInfo info = client.getConnection().getPlayerInfo(client.player.getUUID()); if (info != null) ping = info.getLatency(); }
			drawHudPill(g, client, 0, 0, "FPS: ", client.getFps() + " | " + ping + "ms", primary, editMode); endWidget(g);
		}
		if (hudCps && !hudKeystrokes) { beginWidget(g, 2); drawHudPill(g, client, 0, 0, "CPS: ", leftClicks.size() + " | " + rightClicks.size(), primary, editMode); endWidget(g); }
		if (hudCoords) { beginWidget(g, 3); drawHudPill(g, client, 0, 0, "XYZ: ", (int) client.player.getX() + " " + (int) client.player.getY() + " " + (int) client.player.getZ() + " [" + client.player.getDirection().getName().substring(0, 1).toUpperCase() + "]", primary, editMode); endWidget(g); }
		if (hudKeystrokes) {
			beginWidget(g, 4); int box = 20, gap = 2, mouseH = hudCps ? 24 : 18;
			if (editMode) g.fill(-2, -2, 66, (box + gap) * 2 + mouseH + 2, (primary & 0x00FFFFFF) | 0x33000000);
			drawKeyBox(g, client, box + gap, 0, box, box, "W", null, client.options.keyUp.isDown());
			int row2 = box + gap;
			drawKeyBox(g, client, 0, row2, box, box, "A", null, client.options.keyLeft.isDown());
			drawKeyBox(g, client, box + gap, row2, box, box, "S", null, client.options.keyDown.isDown());
			drawKeyBox(g, client, (box + gap) * 2, row2, box, box, "D", null, client.options.keyRight.isDown());
			int row3 = row2 + box + gap, mouseW = (box * 3 + gap * 2 - gap) / 2;
			drawKeyBox(g, client, 0, row3, mouseW, mouseH, "LMB", hudCps ? leftClicks.size() + " CPS" : null, client.options.keyAttack.isDown());
			drawKeyBox(g, client, mouseW + gap, row3, mouseW, mouseH, "RMB", hudCps ? rightClicks.size() + " CPS" : null, client.options.keyUse.isDown());
			endWidget(g);
		}
		if (hudArmor) {
			beginWidget(g, 5); int rowY = 0; boolean anyArmor = false;
			for (EquipmentSlot slot : new EquipmentSlot[]{ EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET }) {
				ItemStack stack = client.player.getItemBySlot(slot);
				if (!stack.isEmpty()) {
					anyArmor = true; g.fill(0, rowY, 54, rowY + 18, editMode ? 0xCC2B2D31 : 0x991E1F22); g.fill(0, rowY, 2, rowY + 18, primary); g.renderItem(stack, 4, rowY + 1);
					int pct = stack.isDamageableItem() ? (int) (((stack.getMaxDamage() - stack.getDamageValue()) * 100.0) / stack.getMaxDamage()) : 100;
					g.drawString(client.font, pct + "%", 23, rowY + 5, pct > 50 ? 0xFF55FF55 : (pct > 20 ? 0xFFFFB300 : 0xFFEF4444), true); rowY += 20;
				}
			}
			if (!anyArmor && editMode) drawHudPill(g, client, 0, 0, "ARMOR: ", "Equip to view", secondary, true);
			endWidget(g);
		}
		if (hudTarget && (lastTarget != null || editMode)) {
			beginWidget(g, 6);
			String name = lastTarget != null ? lastTarget.getName().getString() : "Target Preview";
			float hp = lastTarget != null ? lastTarget.getHealth() : 16.0f, maxHp = lastTarget != null ? Math.max(1.0f, lastTarget.getMaxHealth()) : 20.0f, dist = lastTarget != null ? client.player.distanceTo(lastTarget) : 3.2f;
			int w = 135, h = 36; g.fill(-1, -1, w + 1, h + 1, primary); g.fill(0, 0, w, h, 0xCC1E1F22);
			g.drawString(client.font, name, 6, 5, 0xFFFFFFFF, true); g.drawString(client.font, String.format("%.1f HP • %.1fm", hp, dist), 6, 15, secondary, false);
			g.fill(6, 26, w - 6, 31, 0xFF2B2D31); g.fill(6, 26, 6 + (int) ((w - 12) * Math.max(0f, Math.min(1f, hp / maxHp))), 31, primary);
			endWidget(g);
		}
		if (hudPotions) {
			beginWidget(g, 7); int rowY = 0; boolean anyEffect = false;
			for (MobEffectInstance eff : client.player.getActiveEffects()) {
				anyEffect = true; int totalSecs = eff.getDuration() / 20;
				drawHudPill(g, client, 0, rowY, /*? if >=1.21.1 {*/ eff.getEffect().value().getDisplayName() /*?} else {*/ /*eff.getEffect().getDisplayName()*/ /*?}*/.getString() + " ", String.format("%d:%02d", totalSecs / 60, totalSecs % 60), secondary, editMode); rowY += 16;
			}
			if (!anyEffect && editMode) drawHudPill(g, client, 0, 0, "POTIONS: ", "02:30", secondary, true);
			endWidget(g);
		}
		if (hudReach) {
			beginWidget(g, 8); boolean recentHit = (System.currentTimeMillis() - lastReachTime) < 3000 && lastReach > 0;
			drawHudPill(g, client, 0, 0, "Reach: ", recentHit ? String.format("%.2f blocks", lastReach) : "0.00 blocks", secondary, editMode); endWidget(g);
		}
	}

	private static void beginWidget(GuiGraphics g, int i) {
		//? if >=1.21.6 {
		/*g.pose().pushMatrix(); g.pose().translate(hudX[i], hudY[i]); g.pose().scale(hudScale[i], hudScale[i]);*/
		//?} else {
		g.pose().pushPose(); g.pose().translate(hudX[i], hudY[i], 0.0f); g.pose().scale(hudScale[i], hudScale[i], 1.0f);
		//?}
	}
	private static void endWidget(GuiGraphics g) {
		//? if >=1.21.6 {
		/*g.pose().popMatrix();*/
		//?} else {
		g.pose().popPose();
		//?}
	}
	private static void drawHudPill(GuiGraphics g, Minecraft mc, int x, int y, String label, String value, int accent, boolean editMode) {
		int primary = getPrimaryColor(), width = mc.font.width(label + value) + 14;
		g.fill(x - 1, y - 1, x + width + 1, y + 16, editMode ? primary : 0x2AFFFFFF);
		g.fill(x, y, x + width, y + 15, editMode ? 0xCC2B2D31 : 0x991E1F22);
		g.fill(x, y, x + 2, y + 15, primary);
		g.drawString(mc.font, label, x + 7, y + 4, accent, true);
		g.drawString(mc.font, value, x + 7 + mc.font.width(label), y + 4, 0xFFFFFFFF, true);
	}
	private static void drawKeyBox(GuiGraphics g, Minecraft mc, int x, int y, int w, int h, String text, String subText, boolean pressed) {
		int primary = getPrimaryColor(), secondary = getSecondaryColor();
		g.fill(x - 1, y - 1, x + w + 1, y + h + 1, pressed ? secondary : 0x2AFFFFFF);
		g.fill(x, y, x + w, y + h, pressed ? ((primary & 0x00FFFFFF) | 0xBB000000) : 0x991E1F22);
		if (subText == null) { g.drawString(mc.font, text, x + (w - mc.font.width(text)) / 2, y + (h - 8) / 2, pressed ? secondary : 0xFFFFFFFF, !pressed); }
		else {
			g.drawString(mc.font, text, x + (w - mc.font.width(text)) / 2, y + 3, pressed ? secondary : 0xFFFFFFFF, !pressed);
			//? if >=1.21.6 {
			/*g.pose().pushMatrix(); g.pose().scale(0.75f, 0.75f);*/
			//?} else {
			g.pose().pushPose(); g.pose().scale(0.75f, 0.75f, 1.0f);
			//?}
			g.drawString(mc.font, subText, (int) ((x + (w - mc.font.width(subText) * 0.75f) / 2f) / 0.75f), (int) ((y + 14) / 0.75f), pressed ? 0xFFFFFFFF : secondary, !pressed);
			//? if >=1.21.6 {
			/*g.pose().popMatrix();*/
			//?} else {
			g.pose().popPose();
			//?}
		}
	}
	public static void saveConfig() {
		try {
			Properties p = new Properties();
			p.setProperty("toggleSprint", String.valueOf(toggleSprint)); p.setProperty("toggleSneak", String.valueOf(toggleSneak)); p.setProperty("freelookEnabled", String.valueOf(freelookEnabled));
			p.setProperty("fullbright", String.valueOf(fullbright)); p.setProperty("noHurtCam", String.valueOf(noHurtCam)); p.setProperty("customCrosshair", String.valueOf(customCrosshair));
			p.setProperty("lowFire", String.valueOf(lowFire)); p.setProperty("themeIndex", String.valueOf(themeIndex)); p.setProperty("hudWatermark", String.valueOf(hudWatermark));
			p.setProperty("hudFpsPing", String.valueOf(hudFpsPing)); p.setProperty("hudCps", String.valueOf(hudCps)); p.setProperty("hudCoords", String.valueOf(hudCoords));
			p.setProperty("hudKeystrokes", String.valueOf(hudKeystrokes)); p.setProperty("hudArmor", String.valueOf(hudArmor)); p.setProperty("hudTarget", String.valueOf(hudTarget));
			p.setProperty("hudPotions", String.valueOf(hudPotions)); p.setProperty("hudReach", String.valueOf(hudReach)); p.setProperty("hudCombo", String.valueOf(hudCombo)); p.setProperty("autoGg", String.valueOf(autoGg)); p.setProperty("hitParticles", String.valueOf(hitParticles)); p.setProperty("cosmeticHalo", String.valueOf(cosmeticHalo));
			p.setProperty("cosmeticWings", String.valueOf(cosmeticWings)); p.setProperty("cosmeticCape", String.valueOf(cosmeticCape));
			for (int i = 0; i < hudX.length; i++) { p.setProperty("hudX_" + i, String.valueOf(hudX[i])); p.setProperty("hudY_" + i, String.valueOf(hudY[i])); p.setProperty("hudScale_" + i, String.valueOf(hudScale[i])); }
			try (OutputStream out = Files.newOutputStream(CONFIG_PATH)) { p.store(out, "Nottery Client Configuration"); }
		} catch (Exception ignored) {}
	}
	public static void loadConfig() {
		if (!Files.exists(CONFIG_PATH)) return;
		try {
			Properties p = new Properties();
			try (InputStream in = Files.newInputStream(CONFIG_PATH)) { p.load(in); }
			toggleSprint = Boolean.parseBoolean(p.getProperty("toggleSprint", "true")); toggleSneak = Boolean.parseBoolean(p.getProperty("toggleSneak", "false"));
			freelookEnabled = Boolean.parseBoolean(p.getProperty("freelookEnabled", "true")); fullbright = Boolean.parseBoolean(p.getProperty("fullbright", "false"));
			noHurtCam = Boolean.parseBoolean(p.getProperty("noHurtCam", "true")); customCrosshair = Boolean.parseBoolean(p.getProperty("customCrosshair", "true"));
			lowFire = Boolean.parseBoolean(p.getProperty("lowFire", "true")); themeIndex = Integer.parseInt(p.getProperty("themeIndex", "0"));
			hudWatermark = Boolean.parseBoolean(p.getProperty("hudWatermark", "true")); hudFpsPing = Boolean.parseBoolean(p.getProperty("hudFpsPing", "true"));
			hudCps = Boolean.parseBoolean(p.getProperty("hudCps", "true")); hudCoords = Boolean.parseBoolean(p.getProperty("hudCoords", "true"));
			hudKeystrokes = Boolean.parseBoolean(p.getProperty("hudKeystrokes", "true")); hudArmor = Boolean.parseBoolean(p.getProperty("hudArmor", "true"));
			hudTarget = Boolean.parseBoolean(p.getProperty("hudTarget", "true")); hudPotions = Boolean.parseBoolean(p.getProperty("hudPotions", "true"));
hudReach = Boolean.parseBoolean(p.getProperty("hudReach", "true")); hudCombo = Boolean.parseBoolean(p.getProperty("hudCombo", "true")); autoGg = Boolean.parseBoolean(p.getProperty("autoGg", "true")); hitParticles = Boolean.parseBoolean(p.getProperty("hitParticles", "true")); cosmeticHalo = Boolean.parseBoolean(p.getProperty("cosmeticHalo", "true"));
cosmeticWings = Boolean.parseBoolean(p.getProperty("cosmeticWings", "false")); cosmeticCape = Boolean.parseBoolean(p.getProperty("cosmeticCape", "true"));
for (int i = 0; i < hudX.length; i++) { hudX[i] = Integer.parseInt(p.getProperty("hudX_" + i, String.valueOf(hudX[i]))); hudY[i] = Integer.parseInt(p.getProperty("hudY_" + i, String.valueOf(hudY[i]))); hudScale[i] = Float.parseFloat(p.getProperty("hudScale_" + i, "1.0")); }
} catch (Exception ignored) {}
}
}
