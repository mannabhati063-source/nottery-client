package com.example.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
/*import net.minecraft.client.input.MouseButtonEvent;*/
//?}
import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class NotteryMenuScreen extends Screen {
	private static final String[] SIDEBAR_TABS = new String[]{ "ALL MODS", "MOVEMENT", "PVP & VIS", "HUD", "COSMETICS" };
	private int selectedTab = 0;

	private static final String[] NAMES = new String[]{
		"Toggle Sprint", "Toggle Sneak", "Fullbright",
		"No Hurt Cam",   "Custom Cross", "Low Fire",
		"Watermark",     "FPS & Ping",   "CPS Counter",
		"Coordinates",   "Keystrokes",   "Armor HUD",
		"Target HUD",    "Potion Timers","Reach Display",
		"Glowing Halo",  "Crimson Wings","Nottery Cape", "Combo HUD", "AutoGG", "Hit Particles"
	};

	// Category: 1=MOVEMENT, 2=PVP & VIS, 3=HUD, 4=COSMETICS
	private static final int[] CATEGORIES = new int[]{
		1, 1, 2,
		2, 2, 2,
		3, 3, 3,
		3, 3, 3,
		2, 3, 3,
		4, 4, 4, 3, 2, 2
	};

	private final float[] cardHoverAnim = new float[NAMES.length];
	private final float[] tabHoverAnim = new float[SIDEBAR_TABS.length];
	private float openAnim = 0.0f;

	private int draggingHud = -1;
	private int dragOffsetX = 0;
	private int dragOffsetY = 0;

	public NotteryMenuScreen() {
		super(Component.literal("Nottery Client"));
	}

	private List<Integer> getFilteredIndices() {
		List<Integer> list = new ArrayList<>();
		for (int i = 0; i < NAMES.length; i++) {
			if (selectedTab == 0 && CATEGORIES[i] != 4) {
				list.add(i);
			} else if (CATEGORIES[i] == selectedTab) {
				list.add(i);
			}
		}
		return list;
	}

	private boolean isModuleEnabled(int index) {
		return switch (index) {
			case 0 -> NOtteryClientClient.toggleSprint;
			case 1 -> NOtteryClientClient.toggleSneak;
			case 2 -> NOtteryClientClient.fullbright;
			case 3 -> NOtteryClientClient.noHurtCam;
			case 4 -> NOtteryClientClient.customCrosshair;
			case 5 -> NOtteryClientClient.lowFire;
			case 6 -> NOtteryClientClient.hudWatermark;
			case 7 -> NOtteryClientClient.hudFpsPing;
			case 8 -> NOtteryClientClient.hudCps;
			case 9 -> NOtteryClientClient.hudCoords;
			case 10 -> NOtteryClientClient.hudKeystrokes;
			case 11 -> NOtteryClientClient.hudArmor;
			case 12 -> NOtteryClientClient.hudTarget;
			case 13 -> NOtteryClientClient.hudPotions;
			case 14 -> NOtteryClientClient.hudReach; case 18 -> NOtteryClientClient.hudCombo; case 19 -> NOtteryClientClient.autoGg; case 20 -> NOtteryClientClient.hitParticles;
			case 15 -> NOtteryClientClient.cosmeticHalo;
			case 16 -> NOtteryClientClient.cosmeticWings;
			case 17 -> NOtteryClientClient.cosmeticCape;
			default -> false;
		};
	}

	private void toggleModule(int index) {
		Minecraft mc = Minecraft.getInstance();
		switch (index) {
			case 0 -> {
				NOtteryClientClient.toggleSprint = !NOtteryClientClient.toggleSprint;
				if (mc.options != null) mc.options.toggleSprint().set(NOtteryClientClient.toggleSprint);
			}
			case 1 -> {
				NOtteryClientClient.toggleSneak = !NOtteryClientClient.toggleSneak;
				if (mc.options != null) mc.options.toggleCrouch().set(NOtteryClientClient.toggleSneak);
			}
			case 2 -> {
				NOtteryClientClient.fullbright = !NOtteryClientClient.fullbright;
				if (mc.player != null) {
					if (NOtteryClientClient.fullbright) {
						mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 400, 0, false, false));
					} else {
						mc.player.removeEffect(MobEffects.NIGHT_VISION);
					}
				}
			}
			case 3 -> NOtteryClientClient.noHurtCam = !NOtteryClientClient.noHurtCam;
			case 4 -> NOtteryClientClient.customCrosshair = !NOtteryClientClient.customCrosshair;
			case 5 -> NOtteryClientClient.lowFire = !NOtteryClientClient.lowFire;
			case 6 -> NOtteryClientClient.hudWatermark = !NOtteryClientClient.hudWatermark;
			case 7 -> NOtteryClientClient.hudFpsPing = !NOtteryClientClient.hudFpsPing;
			case 8 -> NOtteryClientClient.hudCps = !NOtteryClientClient.hudCps;
			case 9 -> NOtteryClientClient.hudCoords = !NOtteryClientClient.hudCoords;
			case 10 -> NOtteryClientClient.hudKeystrokes = !NOtteryClientClient.hudKeystrokes;
			case 11 -> NOtteryClientClient.hudArmor = !NOtteryClientClient.hudArmor;
			case 12 -> NOtteryClientClient.hudTarget = !NOtteryClientClient.hudTarget;
			case 13 -> NOtteryClientClient.hudPotions = !NOtteryClientClient.hudPotions;
			case 14 -> NOtteryClientClient.hudReach = !NOtteryClientClient.hudReach; case 18 -> NOtteryClientClient.hudCombo = !NOtteryClientClient.hudCombo; case 19 -> NOtteryClientClient.autoGg = !NOtteryClientClient.autoGg; case 20 -> NOtteryClientClient.hitParticles = !NOtteryClientClient.hitParticles;
			case 15 -> NOtteryClientClient.cosmeticHalo = !NOtteryClientClient.cosmeticHalo;
			case 16 -> NOtteryClientClient.cosmeticWings = !NOtteryClientClient.cosmeticWings;
			case 17 -> NOtteryClientClient.cosmeticCape = !NOtteryClientClient.cosmeticCape;
		}
		NOtteryClientClient.saveConfig();
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		// Smooth open animation
		openAnim = Math.min(1.0f, openAnim + 0.08f);
		float ease = 1.0f - (float) Math.pow(1.0f - openAnim, 3);
		int slideY = (int) ((1.0f - ease) * 12);

		g.fill(0, 0, this.width, this.height, 0x55000000);
		NOtteryClientClient.renderAllHudWidgets(g, Minecraft.getInstance(), true);

		int primary = NOtteryClientClient.getPrimaryColor();
		int secondary = NOtteryClientClient.getSecondaryColor();

		int winW = 474;
		int winH = 316;
		int winX = (this.width - winW) / 2;
		int winY = (this.height - winH) / 2 + slideY;

		// Soft Outer Shadow + Main Frosted Glass Window
		g.fill(winX - 4, winY - 4, winX + winW + 4, winY + winH + 4, 0x44000000);
		drawGlassBox(g, winX, winY, winW, winH, 0x38FFFFFF, 0xB80D0A0C);

		// Frosted Left Sidebar (108px wide)
		int sideW = 108;
		g.fill(winX, winY, winX + sideW, winY + winH, 0x88140D0F);
		g.fill(winX + sideW, winY, winX + sideW + 1, winY + winH, 0x28FFFFFF);

		// Branding in Top-Left Sidebar
		NotteryLogoRenderer.drawLogo(g, winX + 12, winY + 11);
		g.drawString(this.font, "NOTTERY", winX + 30, winY + 12, secondary, true);
		g.drawString(this.font, "CLIENT", winX + 30, winY + 23, primary, true);

		g.fill(winX + 12, winY + 36, winX + sideW - 12, winY + 37, primary);

		// Animated Sidebar Category Tabs
		for (int t = 0; t < SIDEBAR_TABS.length; t++) {
			int ty = winY + 46 + t * 24;
			boolean active = (selectedTab == t);
			boolean hovered = mouseX >= winX + 6 && mouseX <= winX + sideW - 6 && mouseY >= ty && mouseY <= ty + 20;
			tabHoverAnim[t] += ((hovered || active ? 1.0f : 0.0f) - tabHoverAnim[t]) * 0.25f;

			if (active) {
				drawGlassBox(g, winX + 7, ty, sideW - 14, 20, (primary & 0x00FFFFFF) | 0x66000000, (primary & 0x00FFFFFF) | 0x33000000);
				g.fill(winX + 7, ty + 3, winX + 9, ty + 17, secondary);
			} else if (tabHoverAnim[t] > 0.05f) {
				g.fill(winX + 7, ty, winX + sideW - 7, ty + 20, 0x4426161B);
			}
			g.drawString(this.font, SIDEBAR_TABS[t], winX + 15, ty + 6, active ? secondary : (hovered ? 0xFFFFFFFF : 0xFF9E8B8E), active);
		}

		// Sidebar Bottom Glass Action Pills (Theme + Reset HUD)
		int themeY = winY + winH - 48;
		boolean themeHover = mouseX >= winX + 8 && mouseX <= winX + sideW - 8 && mouseY >= themeY && mouseY <= themeY + 18;
		drawGlassBox(g, winX + 8, themeY, sideW - 16, 18, themeHover ? secondary : 0x2DFFFFFF, 0x771F1316);
		g.drawCenteredString(this.font, "✦ " + NOtteryClientClient.getThemeName(), winX + sideW / 2, themeY + 5, secondary);

		int resetY = winY + winH - 25;
		boolean resetHover = mouseX >= winX + 8 && mouseX <= winX + sideW - 8 && mouseY >= resetY && mouseY <= resetY + 18;
		drawGlassBox(g, winX + 8, resetY, sideW - 16, 18, resetHover ? 0xFFFFB300 : 0x44FFB300, 0x33FFB300);
		g.drawCenteredString(this.font, "↺ RESET HUD", winX + sideW / 2, resetY + 5, 0xFFFFB300);

		// Top Glass Header on Right Content Area
		int contentX = winX + sideW + 12;
		g.drawString(this.font, SIDEBAR_TABS[selectedTab], contentX, winY + 12, 0xFFFFFFFF, true);
		String hint = "Drag HUD • Scroll to Resize";
		g.drawString(this.font, hint, winX + winW - this.font.width(hint) - 12, winY + 12, 0xFF8A7A7E, false);
		g.fill(contentX, winY + 25, winX + winW - 12, winY + 26, 0x1EFFFFFF);

		// 3-Column Glassmorphism Module Cards
		List<Integer> visibleMods = getFilteredIndices();
		int cols = 3;
		int cardW = 108;
		int cardH = 46;
		int gap = 7;
		int startY = winY + 33;

		for (int i = 0; i < visibleMods.size(); i++) {
			int modIdx = visibleMods.get(i);
			int col = i % cols;
			int row = i / cols;
			int cx = contentX + col * (cardW + gap);
			int cy = startY + row * (cardH + gap);

			boolean enabled = isModuleEnabled(modIdx);
			boolean hovered = mouseX >= cx && mouseX <= cx + cardW && mouseY >= cy && mouseY <= cy + cardH;
			cardHoverAnim[modIdx] += ((hovered ? 1.0f : 0.0f) - cardHoverAnim[modIdx]) * 0.25f;

			int border = enabled ? primary : (hovered ? secondary : 0x2AFFFFFF);
			int bg = enabled
				? (hovered ? 0x99241419 : 0x771B1014)
				: (hovered ? 0x881F1317 : 0x55130D10);

			drawGlassBox(g, cx, cy, cardW, cardH, border, bg);

			// Centered Module Name
			g.drawCenteredString(this.font, NAMES[modIdx], cx + cardW / 2, cy + 10, enabled ? 0xFFFFFFFF : 0xFFD0C4C7);

			// Frosted Bottom Status Pill
			int barY = cy + cardH - 14;
			int barCol = enabled ? ((primary & 0x00FFFFFF) | 0x66000000) : 0x22FFFFFF;
			int txtCol = enabled ? secondary : 0xFF8A7A7E;
			g.fill(cx + 5, barY, cx + cardW - 5, barY + 10, barCol);
			g.drawCenteredString(this.font, enabled ? "ENABLED" : "DISABLED", cx + cardW / 2, barY + 1, txtCol);
		}
	}

	private void drawGlassBox(GuiGraphics g, int x, int y, int w, int h, int borderColor, int fillColor) {
		g.fill(x - 1, y - 1, x + w + 1, y + h + 1, borderColor);
		g.fill(x, y, x + w, y + h, fillColor);
		g.fill(x, y, x + w, y + 1, 0x22FFFFFF);
	}

	//? if >=1.21.9 {
	/*@Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x(); double my = event.y(); int button = event.button();
		if (button == 0) {*/
	//?} else {
	@Override public boolean mouseClicked(double mx, double my, int button) {
		if (button == 0) {
	//?}

			int winW = 474;
			int winH = 316;
			int winX = (this.width - winW) / 2;
			int winY = (this.height - winH) / 2;
			int sideW = 108;
	

			// 1. Sidebar Category Tabs
			for (int t = 0; t < SIDEBAR_TABS.length; t++) {
				int ty = winY + 46 + t * 24;
				if (mx >= winX + 6 && mx <= winX + sideW - 6 && my >= ty && my <= ty + 20) {
					selectedTab = t;
					return true;
				}
			}

			// 2. Theme & Reset Buttons
			int themeY = winY + winH - 48;
			if (mx >= winX + 8 && mx <= winX + sideW - 8 && my >= themeY && my <= themeY + 18) {
				NOtteryClientClient.themeIndex = (NOtteryClientClient.themeIndex + 1) % 4;
				NOtteryClientClient.saveConfig();
				return true;
			}

			int resetY = winY + winH - 25;
			if (mx >= winX + 8 && mx <= winX + sideW - 8 && my >= resetY && my <= resetY + 18) {
				int[] defX = new int[]{ 8, 8, 8, 8, 8, 8, 220, 8, 220, 220 };
				int[] defY = new int[]{ 8, 26, 44, 62, 84, 158, 12, 245, 56, 74 };
				System.arraycopy(defX, 0, NOtteryClientClient.hudX, 0, 9);
				System.arraycopy(defY, 0, NOtteryClientClient.hudY, 0, 9);
				Arrays.fill(NOtteryClientClient.hudScale, 1.0f);
				NOtteryClientClient.saveConfig();
				return true;
			}

			// 3. 3-Column Module Cards
			List<Integer> visibleMods = getFilteredIndices();
			int contentX = winX + sideW + 12;
			int cols = 3;
			int cardW = 108;
			int cardH = 46;
			int gap = 7;
			int startY = winY + 33;

			for (int i = 0; i < visibleMods.size(); i++) {
				int col = i % cols;
				int row = i / cols;
				int cx = contentX + col * (cardW + gap);
				int cy = startY + row * (cardH + gap);

				if (mx >= cx && mx <= cx + cardW && my >= cy && my <= cy + cardH) {
					toggleModule(visibleMods.get(i));
					return true;
				}
			}

			// 4. Drag HUD Widgets
			boolean[] visible = new boolean[]{
				NOtteryClientClient.hudWatermark,
				NOtteryClientClient.hudFpsPing,
				NOtteryClientClient.hudCps && !NOtteryClientClient.hudKeystrokes,
				NOtteryClientClient.hudCoords,
				NOtteryClientClient.hudKeystrokes,
				NOtteryClientClient.hudArmor,
				NOtteryClientClient.hudTarget,
				NOtteryClientClient.hudPotions,
				NOtteryClientClient.hudReach
			};
			int[] widths = new int[]{ 95, 95, 80, 120, 68, 60, 135, 95, 95 };
			int[] heights = new int[]{ 16, 16, 16, 16, 70, 80, 36, 40, 16 };

			for (int i = visible.length - 1; i >= 0; i--) {
				if (!visible[i]) continue;
				float s = NOtteryClientClient.hudScale[i];
				int hx = NOtteryClientClient.hudX[i];
				int hy = NOtteryClientClient.hudY[i];
				if (mx >= hx - 2 && mx <= hx + widths[i] * s && my >= hy - 2 && my <= hy + heights[i] * s) {
					draggingHud = i;
					dragOffsetX = (int) mx - hx;
					dragOffsetY = (int) my - hy;
					return true;
				}
			}
		}
		//? if >=1.21.9 {
		/*return super.mouseClicked(event, doubleClick);*/
		//?} else {
		return super.mouseClicked(mx, my, button);
		//?}
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		boolean[] visible = new boolean[]{
			NOtteryClientClient.hudWatermark,
			NOtteryClientClient.hudFpsPing,
			NOtteryClientClient.hudCps && !NOtteryClientClient.hudKeystrokes,
			NOtteryClientClient.hudCoords,
			NOtteryClientClient.hudKeystrokes,
			NOtteryClientClient.hudArmor,
			NOtteryClientClient.hudTarget,
			NOtteryClientClient.hudPotions,
			NOtteryClientClient.hudReach
		};
		int[] widths = new int[]{ 95, 95, 80, 120, 68, 60, 135, 95, 95 };
		int[] heights = new int[]{ 16, 16, 16, 16, 70, 80, 36, 40, 16 };

		for (int i = visible.length - 1; i >= 0; i--) {
			if (!visible[i]) continue;
			float s = NOtteryClientClient.hudScale[i];
			int hx = NOtteryClientClient.hudX[i];
			int hy = NOtteryClientClient.hudY[i];
			if (mouseX >= hx - 2 && mouseX <= hx + widths[i] * s && mouseY >= hy - 2 && mouseY <= hy + heights[i] * s) {
				float next = s + (scrollY > 0 ? 0.1f : -0.1f);
				NOtteryClientClient.hudScale[i] = Math.max(0.5f, Math.min(2.0f, next));
				NOtteryClientClient.saveConfig();
				return true;
			}
		}
		return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
	}

	//? if >=1.21.9 {
	/*@Override public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
		int mx = (int) event.x(); int my = (int) event.y(); int button = event.button();*/
	//?} else {
	@Override public boolean mouseDragged(double rawX, double rawY, int button, double dragX, double dragY) {
		int mx = (int) rawX; int my = (int) rawY;
	//?}
		if (draggingHud != -1 && button == 0) {
			NOtteryClientClient.hudX[draggingHud] = Math.max(2, Math.min(this.width - 40, mx - dragOffsetX));
			NOtteryClientClient.hudY[draggingHud] = Math.max(2, Math.min(this.height - 16, my - dragOffsetY));
			return true;
		}
		//? if >=1.21.9 {
		/*return super.mouseDragged(event, dragX, dragY);*/
		//?} else {
		return super.mouseDragged(rawX, rawY, button, dragX, dragY);
		//?}
	}

	//? if >=1.21.9 {
	/*@Override public boolean mouseReleased(MouseButtonEvent event) {
		int button = event.button();*/
	//?} else {
	@Override public boolean mouseReleased(double mx, double my, int button) {
	//?}
		if (draggingHud != -1) {
			draggingHud = -1;
			NOtteryClientClient.saveConfig();
			return true;
		}
		//? if >=1.21.9 {
		/*return super.mouseReleased(event);*/
		//?} else {
		return super.mouseReleased(mx, my, button);
		//?}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}

