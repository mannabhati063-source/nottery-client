package com.example.client;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
//? if >=1.21.9 {
/*import net.minecraft.client.input.MouseButtonEvent;*/
//?}
import net.minecraft.network.chat.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class NotteryModManagerScreen extends Screen {
	private final Screen parent;
	private EditBox searchBox;
	private boolean showingInstalled = false;
	private String statusMessage = "Type a mod name and press Search (or click Browse Popular)";

	// Modrinth Search Results
	private static class ModResult {
		String id, title, desc, author;
		boolean installing = false;
		boolean installed = false;
	}

	private final List<ModResult> searchResults = new ArrayList<>();
	private final List<Path> localMods = new ArrayList<>();
	private int scrollOffset = 0;

	private static final HttpClient HTTP = HttpClient.newBuilder()
		.followRedirects(HttpClient.Redirect.NORMAL)
		.build();
	private static final Path MODS_DIR = FabricLoader.getInstance().getGameDir().resolve("mods");

	public NotteryModManagerScreen(Screen parent) {
		super(Component.literal("Nottery Mod Manager"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int winW = 420;
		int winX = (this.width - winW) / 2;
		int winY = (this.height - 300) / 2;

		this.searchBox = new EditBox(this.font, winX + 14, winY + 42, 230, 20, Component.literal("Search Modrinth..."));
		this.searchBox.setHint(Component.literal("Search Modrinth (e.g. Sodium, Zoom)..."));
		this.addRenderableWidget(this.searchBox);

		if (searchResults.isEmpty()) {
			searchModrinth(""); // Load popular 1.21.11 Fabric mods automatically!
		}
		refreshLocalMods();
	}

	private void refreshLocalMods() {
		localMods.clear();
		try (Stream<Path> files = Files.list(MODS_DIR)) {
			files.filter(p -> {
				String name = p.getFileName().toString();
				return (name.endsWith(".jar") || name.endsWith(".jar.disabled")) && !name.contains("nottery-client");
			}).sorted().forEach(localMods::add);
		} catch (Exception ignored) {}
	}

	private void searchModrinth(String query) {
		statusMessage = "Searching Modrinth for 1.21.11 Fabric mods...";
		scrollOffset = 0;

		CompletableFuture.runAsync(() -> {
			try {
				String encodedQuery = URLEncoder.encode(query, StandardCharsets.UTF_8);
				String facets = URLEncoder.encode("[[\"categories:fabric\"],[\"versions:1.21.11\"],[\"project_type:mod\"]]", StandardCharsets.UTF_8);
String url = "https://modrinth.com" + encodedQuery + "&facets=" + URLEncoder.encode("[[\"categories:fabric\"],[\"project_type:mod\"]]", StandardCharsets.UTF_8) + "&limit=15";

				HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create(url))
.header("User-Agent", "NotteryClient/1.0.0 (notteryclient@example.com)")
					.GET()
					.build();

				HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
				JsonObject root = JsonParser.parseString(res.body()).getAsJsonObject();
				JsonArray hits = root.getAsJsonArray("hits");

				List<ModResult> parsed = new ArrayList<>();
				for (JsonElement el : hits) {
					JsonObject obj = el.getAsJsonObject();
					ModResult m = new ModResult();
					m.id = obj.get("project_id").getAsString();
					m.title = obj.get("title").getAsString();
					m.desc = obj.get("description").getAsString();
					m.author = obj.get("author").getAsString();
					String slug = obj.get("slug").getAsString().toLowerCase();
					m.installed = localMods.stream().anyMatch(p -> p.getFileName().toString().toLowerCase().contains(slug));
					parsed.add(m);
				}

				if (this.minecraft != null) {
					this.minecraft.execute(() -> {
						searchResults.clear();
						searchResults.addAll(parsed);
						statusMessage = parsed.isEmpty() ? "No 1.21.11 Fabric mods found." : "Found " + parsed.size() + " mods (Restart game after installing)";
					});
				}
			} catch (Exception e) {
				if (this.minecraft != null) {
					this.minecraft.execute(() -> statusMessage = "Failed to connect to Modrinth.");
				}
			}
		});
	}

	private void installMod(ModResult mod) {
		if (mod.installing || mod.installed) return;
		mod.installing = true;
		statusMessage = "Downloading " + mod.title + "...";

		CompletableFuture.runAsync(() -> {
			try {
				String loaders = URLEncoder.encode("[\"fabric\"]", StandardCharsets.UTF_8);
				String versions = URLEncoder.encode("[\"1.21.11\"]", StandardCharsets.UTF_8);
				String url = "https://modrinth.com" + mod.id + "/version?loaders=" + loaders + "&game_versions=" + versions;

				HttpRequest req = HttpRequest.newBuilder()
					.uri(URI.create(url))
					.header("User-Agent", "NotteryClient/1.0")
					.GET()
					.build();

				HttpResponse<String> res = HTTP.send(req, HttpResponse.BodyHandlers.ofString());
				JsonArray versionList = JsonParser.parseString(res.body()).getAsJsonArray();
				if (versionList.isEmpty()) {
					throw new RuntimeException("No 1.21.11 file available");
				}

				JsonObject latest = versionList.get(0).getAsJsonObject();
				JsonObject primaryFile = latest.getAsJsonArray("files").get(0).getAsJsonObject();
				String downloadUrl = primaryFile.get("url").getAsString();
				String filename = primaryFile.get("filename").getAsString();

				HttpRequest dlReq = HttpRequest.newBuilder().uri(URI.create(downloadUrl)).GET().build();
				Path target = MODS_DIR.resolve(filename);
				HTTP.send(dlReq, HttpResponse.BodyHandlers.ofFile(target));

				if (this.minecraft != null) {
					this.minecraft.execute(() -> {
						mod.installing = false;
						mod.installed = true;
						refreshLocalMods();
						statusMessage = "Installed " + filename + "! Restart Minecraft to load.";
					});
				}
			} catch (Exception e) {
				if (this.minecraft != null) {
					this.minecraft.execute(() -> {
						mod.installing = false;
						statusMessage = "Error installing " + mod.title + ".";
					});
				}
			}
		});
	}

	@Override
	public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
		int primary = NOtteryClientClient.getPrimaryColor();
		int secondary = NOtteryClientClient.getSecondaryColor();

		g.fillGradient(0, 0, this.width, this.height, 0xFF0A0708, 0xFF1C0E12);

		int winW = 420;
		int winH = 300;
		int winX = (this.width - winW) / 2;
		int winY = (this.height - winH) / 2;

		g.fill(winX - 1, winY - 1, winX + winW + 1, winY + winH + 1, 0xFF331C20);
		g.fill(winX, winY, winX + winW, winY + winH, 0xF00D0A0C);

		// Header
		g.fill(winX, winY, winX + winW, winY + 30, 0xFF171012);
		g.fill(winX, winY + 30, winX + winW, winY + 31, primary);
		g.drawString(this.font, "NOTTERY", winX + 12, winY + 11, secondary, true);
		g.drawString(this.font, "MOD MANAGER", winX + 60, winY + 11, primary, true);

		// Tab Switcher Button (Browse Modrinth vs Installed Mods)
		String tabText = showingInstalled ? "BROWSE MODRINTH" : "INSTALLED (" + localMods.size() + ")";
		int tabW = 115;
		int tabX = winX + winW - tabW - 10;
		int tabY = winY + 6;
		g.fill(tabX, tabY, tabX + tabW, tabY + 18, (primary & 0x00FFFFFF) | 0x33000000);
		g.drawCenteredString(this.font, tabText, tabX + tabW / 2, tabY + 5, secondary);

		// Search Button next to EditBox
		this.searchBox.visible = !showingInstalled;
		if (!showingInstalled) {
			int sBtnX = winX + 252;
			int sBtnY = winY + 42;
			g.fill(sBtnX, sBtnY, sBtnX + 65, sBtnY + 20, primary);
			g.drawCenteredString(this.font, "SEARCH", sBtnX + 32, sBtnY + 6, 0xFFFFFFFF);
		}

		// Status Line
		g.drawString(this.font, statusMessage, winX + 14, winY + 68, 0xFF9E8B8E, false);

		// Render List (4 visible rows at a time)
		int listY = winY + 82;
		int rowH = 44;

		if (!showingInstalled) {
			for (int i = 0; i < 4; i++) {
				int idx = i + scrollOffset;
				if (idx >= searchResults.size()) break;
				ModResult m = searchResults.get(idx);
				int ry = listY + i * (rowH + 4);

				g.fill(winX + 14, ry, winX + winW - 14, ry + rowH, 0xFF150E10);
				g.fill(winX + 14, ry, winX + 16, ry + rowH, primary);

				g.drawString(this.font, m.title + " §7by " + m.author, winX + 22, ry + 6, 0xFFFFFFFF, true);
				String shortDesc = m.desc.length() > 48 ? m.desc.substring(0, 45) + "..." : m.desc;
				g.drawString(this.font, shortDesc, winX + 22, ry + 19, 0xFF8A7A7E, false);

				// Install Button
				int bX = winX + winW - 84;
				int bY = ry + 11;
				String bLabel = m.installed ? "INSTALLED" : (m.installing ? "WAIT..." : "INSTALL");
				int bCol = m.installed ? 0xFF2E7D32 : primary;
				g.fill(bX, bY, bX + 62, bY + 20, bCol);
				g.drawCenteredString(this.font, bLabel, bX + 31, bY + 6, 0xFFFFFFFF);
			}
		} else {
			for (int i = 0; i < 4; i++) {
				int idx = i + scrollOffset;
				if (idx >= localMods.size()) break;
				Path p = localMods.get(idx);
				String fileName = p.getFileName().toString();
				boolean disabled = fileName.endsWith(".disabled");
				int ry = listY + i * (rowH + 4);

				g.fill(winX + 14, ry, winX + winW - 14, ry + rowH, 0xFF150E10);
				g.fill(winX + 14, ry, winX + 16, ry + rowH, disabled ? 0xFF555555 : 0xFF55FF55);

				String cleanName = fileName.replace(".disabled", "");
				if (cleanName.length() > 32) cleanName = cleanName.substring(0, 29) + "...";
				g.drawString(this.font, cleanName, winX + 22, ry + 8, disabled ? 0xFF777777 : 0xFFFFFFFF, true);
				g.drawString(this.font, disabled ? "DISABLED" : "ACTIVE", winX + 22, ry + 22, disabled ? 0xFFE53935 : 0xFF55FF55, false);

				// Enable/Disable Button
				int tX = winX + winW - 134;
				int bY = ry + 11;
				g.fill(tX, bY, tX + 58, bY + 20, disabled ? 0xFF2E7D32 : 0xFFB28704);
				g.drawCenteredString(this.font, disabled ? "ENABLE" : "DISABLE", tX + 29, bY + 6, 0xFFFFFFFF);
// Delete Button
int dX = winX + winW - 70;
g.fill(dX, bY, dX + 48, bY + 20, 0xFFC62828);
g.drawCenteredString(this.font, "DELETE", dX + 24, bY + 6, 0xFFFFFFFF);
}
}
// Bottom Back Button
int backX = this.width / 2 - 45;
int backY = winY + winH - 24;
g.fill(backX, backY, backX + 90, backY + 18, 0xFF261418);
g.drawCenteredString(this.font, "BACK TO MENU", this.width / 2, backY + 5, secondary);
super.render(g, mouseX, mouseY, partialTick);
}
//? if >=1.21.9 {
	/*@Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		double mx = event.x(); double my = event.y(); int button = event.button();*/
	//?} else {
	@Override public boolean mouseClicked(double mx, double my, int button) {
	//?}
if (button == 0 && this.minecraft != null) {
int winW = 420;
int winH = 300;
int winX = (this.width - winW) / 2;
int winY = (this.height - winH) / 2;
// Top-Right Tab Button
int tabW = 115;
int tabX = winX + winW - tabW - 10;
int tabY = winY + 6;
if (mx >= tabX && mx <= tabX + tabW && my >= tabY && my <= tabY + 18) {
showingInstalled = !showingInstalled;
scrollOffset = 0;
refreshLocalMods();
return true;
}
// Search Button
if (!showingInstalled && mx >= winX + 252 && mx <= winX + 317 && my >= winY + 42 && my <= winY + 62) {
searchModrinth(this.searchBox.getValue());
return true;
}
// Back Button
int backX = this.width / 2 - 45;
int backY = winY + winH - 24;
if (mx >= backX && mx <= backX + 90 && my >= backY && my <= backY + 18) {
this.minecraft.setScreen(this.parent);
return true;
}
// List Row Actions
int listY = winY + 82;
int rowH = 44;
for (int i = 0; i < 4; i++) {
int idx = i + scrollOffset;
int ry = listY + i * (rowH + 4);
int bY = ry + 11;
if (!showingInstalled && idx < searchResults.size()) {
int bX = winX + winW - 84;
if (mx >= bX && mx <= bX + 62 && my >= bY && my <= bY + 20) {
installMod(searchResults.get(idx));
return true;
}
} else if (showingInstalled && idx < localMods.size()) {
Path p = localMods.get(idx);
int tX = winX + winW - 134;
int dX = winX + winW - 70;
try {
if (mx >= tX && mx <= tX + 58 && my >= bY && my <= bY + 20) {
String name = p.getFileName().toString();
Path target = name.endsWith(".disabled")
? p.resolveSibling(name.replace(".disabled", ""))
: p.resolveSibling(name + ".disabled");
Files.move(p, target);
refreshLocalMods();
statusMessage = "Toggled mod! Restart Minecraft to apply.";
return true;
}
if (mx >= dX && mx <= dX + 48 && my >= bY && my <= bY + 20) {
Files.deleteIfExists(p);
refreshLocalMods();
statusMessage = "Deleted mod! Restart Minecraft to apply.";
return true;
}
} catch (Exception ignored) {}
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
int maxSize = showingInstalled ? localMods.size() : searchResults.size();
if (scrollY < 0 && scrollOffset + 4 < maxSize) {
scrollOffset++;
return true;
} else if (scrollY > 0 && scrollOffset > 0) {
scrollOffset--;
return true;
}
return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
}
}
