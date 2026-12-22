package com.example.client;

import net.minecraft.client.gui.GuiGraphics;

public class NotteryLogoRenderer {
	// Draws a 14x14 crisp geometric Crimson & Gold "N" Shield Emblem at (x, y)
	public static void drawLogo(GuiGraphics g, int x, int y) {
		int primary = NOtteryClientClient.getPrimaryColor();
		int secondary = NOtteryClientClient.getSecondaryColor();

		// Outer Gold Shield Frame
		g.fill(x + 1, y, x + 13, y + 1, secondary);
		g.fill(x, y + 1, x + 14, y + 11, secondary);
		g.fill(x + 2, y + 11, x + 12, y + 13, secondary);
		g.fill(x + 5, y + 13, x + 9, y + 14, secondary);

		// Inner Obsidian Shield Core
		g.fill(x + 1, y + 1, x + 13, y + 10, 0xFF0D0A0C);
		g.fill(x + 3, y + 10, x + 11, y + 12, 0xFF0D0A0C);

		// Crimson "N" Monogram Inside
		g.fill(x + 3, y + 2, x + 5, y + 10, primary); // Left pillar
		g.fill(x + 9, y + 2, x + 11, y + 10, primary); // Right pillar
		g.fill(x + 5, y + 4, x + 7, y + 6, primary); // Diagonal top
		g.fill(x + 7, y + 6, x + 9, y + 8, primary); // Diagonal bottom
	}
}

