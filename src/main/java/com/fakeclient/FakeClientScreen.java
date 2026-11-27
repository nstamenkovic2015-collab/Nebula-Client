package com.fakeclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** The fake ClickGUI. Purely visual. */
public class FakeClientScreen extends Screen {

    public static final String CLIENT_NAME = "Nebula Client";
    public static final String VERSION = "v0.5.4";

    private static final Map<String, List<String>> CATEGORIES = new LinkedHashMap<>();
    static {
        CATEGORIES.put("Combat", List.of("KillAura", "CrystalAura", "AnchorAura", "AutoTotem", "Criticals",
                "Velocity", "Surround", "BowAimbot", "Reach"));
        CATEGORIES.put("Player", List.of("AutoEat", "FastPlace", "NoFall", "AutoTool", "ChestStealer",
                "MiddleClickPearl", "AutoArmor"));
        CATEGORIES.put("Movement", List.of("Fly", "Speed", "Sprint", "NoSlow", "Step", "ElytraFly",
                "Jesus", "Spider"));
        CATEGORIES.put("Render", List.of("ESP", "Tracers", "Fullbright", "Xray", "StorageESP",
                "Nametags", "Freecam", "NoRender"));
        CATEGORIES.put("World", List.of("Nuker", "Scaffold", "AutoFarm", "Timer", "SpawnerFinder", "BaseFinder"));
        CATEGORIES.put("Misc", List.of("AutoReconnect", "FakePlayer", "Spammer", "DiscordRPC", "AntiAFK"));
    }

    /** Remembered while the game is open, so the menu looks "configured". */
    private static final Set<String> ENABLED = new HashSet<>();

    private static final int ACCENT = 0xFF9146FF;      // purple
    private static final int ACCENT_DARK = 0xFF5B2A9E;
    private static final int PANEL = 0xE0141418;
    private static final int ROW_HOVER = 0xFF24242C;
    private static final int TEXT = 0xFFE6E6E6;
    private static final int TEXT_OFF = 0xFFA0A0A8;

    private static final int HEADER_H = 16;
    private static final int ROW_H = 13;
    private static final int TOP = 26;

    private int colW, gap, left;

    public FakeClientScreen() {
        super(Component.literal(CLIENT_NAME));
    }

    @Override
    protected void init() {
        int cols = CATEGORIES.size();
        gap = 6;
        colW = Math.min(100, (this.width - 20 - gap * (cols - 1)) / cols);
        left = (this.width - (colW * cols + gap * (cols - 1))) / 2;

        int c = 0;
        for (Map.Entry<String, List<String>> cat : CATEGORIES.entrySet()) {
            int x = left + c * (colW + gap);
            int y = TOP + HEADER_H;
            for (String module : cat.getValue()) {
                Button b = Button.builder(Component.literal(module), btn -> toggle(module))
                        .bounds(x, y, colW, ROW_H)
                        .build();
                b.setAlpha(0f);                 // invisible: we draw our own flat style
                addRenderableWidget(b);
                y += ROW_H;
            }
            c++;
        }
    }

    private static void toggle(String module) {
        boolean on = !ENABLED.remove(module);
        if (on) ENABLED.add(module);
        Minecraft mc = Minecraft.getInstance();
        if (mc.gui != null) {
            mc.gui.getChat().addMessage(Component.literal(
                    "§5[§d" + CLIENT_NAME + "§5]§r " + module + " " + (on ? "§aON" : "§cOFF")));
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        super.render(g, mouseX, mouseY, delta);   // background + (invisible) buttons

        // watermark
        g.fill(6, 6, 6 + this.font.width(CLIENT_NAME + " " + VERSION) + 10, 20, PANEL);
        g.fill(6, 6, 8, 20, ACCENT);
        g.drawString(this.font, "§d" + CLIENT_NAME + " §7" + VERSION, 12, 9, TEXT, true);

        int c = 0;
        for (Map.Entry<String, List<String>> cat : CATEGORIES.entrySet()) {
            int x = left + c * (colW + gap);
            int rows = cat.getValue().size();
            int bottom = TOP + HEADER_H + rows * ROW_H;

            // panel + header
            g.fill(x, TOP, x + colW, bottom + 3, PANEL);
            g.fill(x, TOP, x + colW, TOP + HEADER_H, ACCENT_DARK);
            g.fill(x, TOP + HEADER_H - 1, x + colW, TOP + HEADER_H, ACCENT);
            g.drawCenteredString(this.font, cat.getKey(), x + colW / 2, TOP + 4, 0xFFFFFFFF);

            // modules
            int y = TOP + HEADER_H;
            for (String module : cat.getValue()) {
                boolean on = ENABLED.contains(module);
                boolean hover = mouseX >= x && mouseX < x + colW && mouseY >= y && mouseY < y + ROW_H;
                if (on) g.fill(x + 1, y, x + colW - 1, y + ROW_H, hover ? 0xFF7A3AD6 : ACCENT);
                else if (hover) g.fill(x + 1, y, x + colW - 1, y + ROW_H, ROW_HOVER);
                g.drawString(this.font, module, x + 5, y + 3, on ? 0xFFFFFFFF : TEXT_OFF, false);
                if (!on) g.drawString(this.font, "...", x + colW - 5 - this.font.width("..."), y + 2, 0xFF5A5A66, false);
                y += ROW_H;
            }
            g.fill(x, bottom + 2, x + colW, bottom + 3, ACCENT);
            c++;
        }

        String hint = "Click a module to toggle  |  ESC to close";
        g.drawCenteredString(this.font, hint, this.width / 2, this.height - 14, 0xFF6E6E7A);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
