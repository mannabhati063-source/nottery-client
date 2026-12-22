package com.example.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.PlayerFaceRenderer;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
//? if >=1.21.1 {
import net.minecraft.client.gui.screens.options.OptionsScreen;
//?} else {
/*import net.minecraft.client.gui.screens.OptionsScreen;*/
//?}
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
//? if >=1.21.9 {
/*import net.minecraft.client.input.MouseButtonEvent;*/
//?}
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.DefaultPlayerSkin;
import net.minecraft.network.chat.Component;
//? if >=1.21.11 {
/*import net.minecraft.world.entity.player.PlayerSkin;*/
//?} else {
import net.minecraft.client.resources.PlayerSkin;
//?}

import java.util.Random;

public class NotteryTitleScreen extends Screen {
	private static final String[] LABELS = new String[]{
		"SINGLEPLAYER",
		"MULTIPLAYER",
		"MOD MANAGER",
		"OPTIONS",
		"QUIT"
	};

	private final float[][] embers = new float[42][4];
	private final float[] hoverAnim = new float[LABELS.length];
	private final float[] qpHoverAnim = new float[2];
	private float openAnim = 0.0f;
	private boolean initializedEmbers = false;

	public NotteryTitleScreen() {
		super(Component.literal("Nottery Client"));
	}

	@Override
	protected void init() {
		if (!initializedEmbers) {
			Random rand = new Random();
			for (int i = 0; i < embers.length; i++) {
				embers[i][0] = rand.nextFloat() * Math.max(1, this.width);
				embers[i][1] = rand.nextFloat() * Math.max(1, this.height);
				embers[i][2] = 0.2f + rand.nextFloat() * 0.55f;
				embers[i][3] = 1 + rand.nextInt(3);
			}
			initializedEmbers = true;
		}
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		int primary = NOtteryClientClient.getPrimaryColor();
		int secondary = NOtteryClientClient.getSecondaryColor();

		// Smooth entrance easing
		openAnim = Math.min(1.0f, openAnim + 0.06f);
		float ease = 1.0f - (float) Math.pow(1.0f - openAnim, 3);
		int slideY = (int) ((1.0f - ease) * 14);

		// 1. Deep Ambient Obsidian Backdrop + Radial-Style Glow Bands
		g.fillGradient(0, 0, this.width, this.height, 0xFF080608, 0xFF160B0E);
		int glowCol = (primary & 0x00FFFFFF) | 0x18000000;
		g.fillGradient(0, 0, this.width, this.height / 2, glowCol, 0x00000000);

		// 2. Floating Ambient Particles
		for (float[] e : embers) {
			e[1] -= e[2];
			e[0] += (float) Math.sin(e[1] * 0.025) * 0.35f;
			if (e[1] < -5) e[1] = this.height + 5;
			int size = (int) e[3];
			int col = ((int) e[0] % 2 == 0) ? ((primary & 0x00FFFFFF) | 0x66000000) : ((secondary & 0x00FFFFFF) | 0x66000000);
			g.fill((int) e[0], (int) e[1], (int) e[0] + size, (int) e[1] + size, col);
		}

		// Top Glass Header Bar
		g.fill(0, 0, this.width, 28, 0x880D0A0C);
		g.fill(0, 28, this.width, 29, 0x33FFFFFF);		
		NotteryLogoRenderer.drawLogo(g, 12, 7);
		g.drawString(this.font, "NOTTERY", 30, 10, secondary, true);
		g.drawString(this.font, "CLIENT", 78, 10, primary, true);
		g.drawString(this.font, "1.21.11", 120, 10, 0xFF7A686C, false);


		// Top-Right Theme Switcher Glass Pill
		String themeLabel = "✦ " + NOtteryClientClient.getThemeName();
		int pillW = this.font.width(themeLabel) + 18;
		int pillX = this.width - pillW - 12;
		int pillY = 5;
		boolean themeHover = mouseX >= pillX && mouseX <= pillX + pillW && mouseY >= pillY && mouseY <= pillY + 18;
		drawGlassBox(g, pillX, pillY, pillW, 18, themeHover ? secondary : 0x33FFFFFF, 0x66161013);
		g.drawCenteredString(this.font, themeLabel, pillX + pillW / 2, pillY + 5, secondary);

		// 3. Main Glassmorphism Container (Left Profile Card + Right Action Panel)
		int panelW = 390;
		int panelH = 224;
		int panelX = (this.width - panelW) / 2;
		int panelY = (this.height - panelH) / 2 + 6 + slideY;

		// Outer soft shadow + Frosted Glass Panel
		g.fill(panelX - 3, panelY - 3, panelX + panelW + 3, panelY + panelH + 3, 0x44000000);
		drawGlassBox(g, panelX, panelY, panelW, panelH, 0x38FFFFFF, 0x99120C0E);

		// Left Column: Player Profile & Live Avatar Preview (138px wide)
		int leftW = 138;
		int cardX = panelX + 12;
		int cardY = panelY + 12;
		int cardH = panelH - 24;
		drawGlassBox(g, cardX, cardY, leftW, cardH, (primary & 0x00FFFFFF) | 0x55000000, 0x771A1114);

		// Render Player Skin Avatar (Live 3D Entity if in-world, or Crisp Scaled Skin Portrait on Title Screen)
		String username = (this.minecraft != null && this.minecraft.getUser() != null)
			? this.minecraft.getUser().getName() : "Player";

		if (this.minecraft != null && this.minecraft.player != null) {
			InventoryScreen.renderEntityInInventoryFollowsMouse(
				g, cardX + 20, cardY + 14, cardX + leftW - 20, cardY + 115, 42, 0.0625f, mouseX, mouseY, this.minecraft.player
			);
		} else {
			// Crisp Scaled Player Portrait + Animated Aura Ring
			int faceSize = 48;
			int faceX = cardX + (leftW - faceSize) / 2;
			int faceY = cardY + 22;
			g.fill(faceX - 3, faceY - 3, faceX + faceSize + 3, faceY + faceSize + 3, primary);
			g.fill(faceX - 1, faceY - 1, faceX + faceSize + 1, faceY + faceSize + 1, 0xFF0D0A0C);

			PlayerSkin skin = (this.minecraft != null && this.minecraft.getUser() != null)
				? DefaultPlayerSkin.get(this.minecraft.getUser().getProfileId())
				//? if >=1.21.9 {
			/*: DefaultPlayerSkin.getDefaultSkin();*/
			//?} else {
			: DefaultPlayerSkin.get(java.util.UUID.randomUUID());
			//?}
			//? if >=1.21.4 {
		PlayerFaceRenderer.draw(g, skin, faceX, faceY, faceSize);
		//?} else {
		/*PlayerFaceRenderer.draw(g, skin.texture(), faceX, faceY, faceSize);*/
		//?}
		}

		// Player Name & Online Badge
		g.drawCenteredString(this.font, username, cardX + leftW / 2, cardY + 84, 0xFFFFFFFF);
		g.fill(cardX + 28, cardY + 98, cardX + leftW - 28, cardY + 110, 0x3300E676);
		g.drawCenteredString(this.font, "● ONLINE", cardX + leftW / 2, cardY + 100, 0xFF55FF55);

		// Active Cosmetics Summary Badges
		g.fill(cardX + 12, cardY + 120, cardX + leftW - 12, cardY + 121, 0x22FFFFFF);
		g.drawCenteredString(this.font, "ACTIVE COSMETICS", cardX + leftW / 2, cardY + 128, 0xFF8A7A7E);

		String cos1 = NOtteryClientClient.cosmeticHalo ? "✦ Halo: ON" : "○ Halo: OFF";
		String cos2 = NOtteryClientClient.cosmeticCape ? "✦ Cape: ON" : "○ Cape: OFF";
		String cos3 = NOtteryClientClient.cosmeticWings ? "✦ Wings: ON" : "○ Wings: OFF";
		g.drawCenteredString(this.font, cos1, cardX + leftW / 2, cardY + 144, NOtteryClientClient.cosmeticHalo ? secondary : 0xFF6E5E62);
		g.drawCenteredString(this.font, cos2, cardX + leftW / 2, cardY + 157, NOtteryClientClient.cosmeticCape ? secondary : 0xFF6E5E62);
		g.drawCenteredString(this.font, cos3, cardX + leftW / 2, cardY + 170, NOtteryClientClient.cosmeticWings ? secondary : 0xFF6E5E62);

		// Right Column: Sleek Glass Buttons + Quick-Play PvP Cards
		int rightX = cardX + leftW + 14;
		int rightW = panelW - leftW - 38;
		int btnH = 24;
		int gap = 6;

		for (int i = 0; i < LABELS.length; i++) {
			int by = cardY + i * (btnH + gap);
			boolean hovered = mouseX >= rightX && mouseX <= rightX + rightW && mouseY >= by && mouseY <= by + btnH;
			hoverAnim[i] += ((hovered ? 1.0f : 0.0f) - hoverAnim[i]) * 0.25f;

			boolean isPrimaryBtn = (i == 0); // Singleplayer highlighted
			int border = hovered ? secondary : (isPrimaryBtn ? primary : 0x2DFFFFFF);
			int bg = isPrimaryBtn
				? ((primary & 0x00FFFFFF) | (hovered ? 0x66000000 : 0x44000000))
				: (hovered ? 0x9926161B : 0x66181013);

			drawGlassBox(g, rightX, by, rightW, btnH, border, bg);

			// Animated left accent bar on hover
			int barH = (int) ((btnH - 6) * hoverAnim[i]);
			if (barH > 0) {
				int midY = by + btnH / 2;
				g.fill(rightX + 2, midY - barH / 2, rightX + 4, midY + barH / 2, secondary);
			}

			int textCol = hovered ? secondary : 0xFFFFFFFF;
			g.drawCenteredString(this.font, LABELS[i], rightX + rightW / 2, by + 8, textCol);
		}

		// Quick-Play PvP Server Cards at Bottom of Right Column
		int qpY = cardY + LABELS.length * (btnH + gap) + 6;
		int qpH = 38;
		int halfW = (rightW - 6) / 2;
		String[] servers = new String[]{ "HYPIXEL", "MINEMEN" };
		String[] subs = new String[]{ "mc.hypixel.net", "na.minemen.club" };

		for (int s = 0; s < 2; s++) {
			int sx = rightX + s * (halfW + 6);
			boolean sHover = mouseX >= sx && mouseX <= sx + halfW && mouseY >= qpY && mouseY <= qpY + qpH;
			qpHoverAnim[s] += ((sHover ? 1.0f : 0.0f) - qpHoverAnim[s]) * 0.25f;

			drawGlassBox(g, sx, qpY, halfW, qpH, sHover ? secondary : 0x33FFFFFF, sHover ? 0x88241418 : 0x66150E10);
			g.drawCenteredString(this.font, "⚡ " + servers[s], sx + halfW / 2, qpY + 8, sHover ? secondary : 0xFFFFFFFF);
			g.drawCenteredString(this.font, subs[s], sx + halfW / 2, qpY + 21, 0xFF8A7A7E);
		}

		// Bottom Glass Footer
		g.drawString(this.font, "Nottery Client v1.0", 12, this.height - 14, 0xFF7A686C, false);
		String rShift = "Right Shift in-game for Mods & Cosmetics";
		g.drawString(this.font, rShift, this.width - this.font.width(rShift) - 12, this.height - 14, 0xFF7A686C, false);
	}

	// Glassmorphism Helper: Translucent Fill + Crisp 1px Border + Subtle Top Inner Shine
	private void drawGlassBox(GuiGraphics g, int x, int y, int w, int h, int borderColor, int fillColor) {
		g.fill(x - 1, y - 1, x + w + 1, y + h + 1, borderColor);
		g.fill(x, y, x + w, y + h, fillColor);
		g.fill(x, y, x + w, y + 1, 0x22FFFFFF); // Top glass highlight
	}

	//? if >=1.21.9 {
	/*@Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x(); double my = event.y(); int button = event.button();*/
	//?} else {
	@Override public boolean mouseClicked(double mx, double my, int button) {
	//?}
		if (button == 0 && this.minecraft != null) {
			double mouseX = mx;
			double mouseY = my;

			// Top-Right Theme Pill Click
			String themeLabel = "✦ " + NOtteryClientClient.getThemeName();
			int pillW = this.font.width(themeLabel) + 18;
			int pillX = this.width - pillW - 12;
			int pillY = 5;
			if (mouseX >= pillX && mouseX <= pillX + pillW && mouseY >= pillY && mouseY <= pillY + 18) {
				NOtteryClientClient.themeIndex = (NOtteryClientClient.themeIndex + 1) % 4;
				NOtteryClientClient.saveConfig();
				return true;
			}

			int panelW = 390;
			int panelH = 224;
			int panelX = (this.width - panelW) / 2;
			int panelY = (this.height - panelH) / 2 + 6;
			int leftW = 138;
int cardX = panelX + 12;
int cardY = panelY + 12;
int rightX = cardX + leftW + 14;
int rightW = panelW - leftW - 38;
int btnH = 24;
int gap = 6;
// Main Buttons Click
for (int i = 0; i < LABELS.length; i++) {
int by = cardY + i * (btnH + gap);
if (mouseX >= rightX && mouseX <= rightX + rightW && mouseY >= by && mouseY <= by + btnH) {
switch (i) {
case 0 -> this.minecraft.setScreen(new SelectWorldScreen(this));
case 1 -> this.minecraft.setScreen(new JoinMultiplayerScreen(this));
case 2 -> this.minecraft.setScreen(new NotteryModManagerScreen(this));
case 3 -> this.minecraft.setScreen(new OptionsScreen(this, this.minecraft.options));
case 4 -> this.minecraft.stop();
}
return true;
}
}
// Quick-Play PvP Server Cards Click
int qpY = cardY + LABELS.length * (btnH + gap) + 6;
int qpH = 38;
int halfW = (rightW - 6) / 2;
String[] ips = new String[]{ "mc.hypixel.net", "na.minemen.club" };
String[] names = new String[]{ "Hypixel", "Minemen Club" };
for (int s = 0; s < 2; s++) {
int sx = rightX + s * (halfW + 6);
if (mouseX >= sx && mouseX <= sx + halfW && mouseY >= qpY && mouseY <= qpY + qpH) {
ServerData data = new ServerData(names[s], ips[s], ServerData.Type.OTHER);
//? if >=1.21.1 {
				ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString(ips[s]), data, false, null);
				//?} else {
				/*ConnectScreen.startConnecting(this, this.minecraft, ServerAddress.parseString(ips[s]), data, false);*/
				//?}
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

public boolean shouldCLoseOnEsc() {
	return false; }
}
