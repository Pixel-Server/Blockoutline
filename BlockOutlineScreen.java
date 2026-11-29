package com.blockoutline;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;

/** Menü im Stil des Screenshots: dunkel, grau, weiße Schrift, grüne ON / rote OFF Schalter. */
public class BlockOutlineScreen extends Screen {
    private static final int BG = 0xFF1B1B1B, HEADER = 0xFF111111, PANEL = 0xFF2A2A2A, ROW = 0xFF333333;
    private static final int WHITE = 0xFFFFFFFF, GRAY = 0xFFAAAAAA, GREEN = 0xFF2FA866, RED = 0xFFC8344C, ACCENT = 0xFFE8B923;
    private static final int[] PRESETS = {0xFF000000, 0xFFFF0000, 0xFF00FF00, 0xFF0080FF, 0xFFFFFF00, 0xFFFFFFFF, 0xFFFF00FF};

    private record Hit(int x, int y, int w, int h, Runnable action) {}

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private TextFieldWidget search, hex;
    private boolean outlineOpen = true, overlayOpen = false, dragging = false;
    private int sliderX, sliderW;

    public BlockOutlineScreen(Screen parent) {
        super(Text.literal("Block Outline"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        search = new TextFieldWidget(textRenderer, width - 190, 8, 150, 16, Text.literal("search"));
        search.setPlaceholder(Text.literal("search..."));
        addDrawableChild(search);
        hex = new TextFieldWidget(textRenderer, 0, 0, 62, 12, Text.literal("hex"));
        hex.setMaxLength(9);
        hex.setText(String.format("#%08x", BlockOutlineConfig.color));
        hex.setChangedListener(s -> {
            try {
                String v = s.startsWith("#") ? s.substring(1) : s;
                if (v.length() == 6) v = "ff" + v;
                if (v.length() == 8) BlockOutlineConfig.color = (int) Long.parseLong(v, 16);
            } catch (NumberFormatException ignored) {}
        });
        addDrawableChild(hex);
    }

    private boolean show(String label) {
        String q = search.getText().trim().toLowerCase();
        return q.isEmpty() || label.toLowerCase().contains(q);
    }

    private void toggle(DrawContext c, int x, int y, boolean on, String label, Runnable r) {
        c.fill(x, y, x + 30, y + 12, on ? GREEN : RED);
        c.drawCenteredTextWithShadow(textRenderer, on ? "ON" : "OFF", x + 15, y + 2, WHITE);
        c.drawTextWithShadow(textRenderer, label, x + 36, y + 2, WHITE);
        hits.add(new Hit(x, y, 30 + 6 + textRenderer.getWidth(label), 12, r));
    }

    private void header(DrawContext c, String s, int y) {
        c.drawTextWithShadow(textRenderer, s, 12, y, WHITE);
    }

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        hits.clear();
        c.fill(0, 0, width, height, BG);
        c.fill(0, 0, width, 32, HEADER);
        // Zurück-Kreis + Titel
        c.fill(10, 8, 26, 24, 0xFF444444);
        c.drawCenteredTextWithShadow(textRenderer, "<", 18, 12, WHITE);
        hits.add(new Hit(10, 8, 16, 16, this::close));
        c.drawTextWithShadow(textRenderer, "BLOCK OUTLINE", 36, 12, WHITE);
        // "A" Button und Zahnrad
        c.fill(width - 34, 8, width - 18, 24, 0xFF444444);
        c.drawCenteredTextWithShadow(textRenderer, "A", width - 26, 12, WHITE);
        c.drawTextWithShadow(textRenderer, "*", width - 12, 12, WHITE);

        c.drawTextWithShadow(textRenderer, "Allows you to customize the outline or add an overlay to the block you are pointing at.", 10, 38, GRAY);

        int y = 56;
        hex.setVisible(false);

        // ---- OUTLINE ----
        header(c, "OUTLINE", y); y += 14;
        if (show("Block Outline")) {
            toggle(c, 12, y, BlockOutlineConfig.outlineEnabled, "Block Outline",
                () -> BlockOutlineConfig.outlineEnabled = !BlockOutlineConfig.outlineEnabled);
            c.drawTextWithShadow(textRenderer, outlineOpen ? "v" : ">", 12 + 36 + textRenderer.getWidth("Block Outline") + 10, y + 2, GRAY);
            hits.add(new Hit(12 + 36 + textRenderer.getWidth("Block Outline"), y, 24, 12, () -> outlineOpen = !outlineOpen));
            y += 18;
            if (outlineOpen) {
                int pw = width - 24, ph = 104;
                c.fill(12, y, 12 + pw, y + ph, PANEL);
                int ry = y + 6;
                // Width
                c.drawTextWithShadow(textRenderer, "Block Outline Width", 18, ry, WHITE);
                c.drawTextWithShadow(textRenderer, String.format("%.2f", BlockOutlineConfig.width), 130, ry, GRAY);
                sliderX = 160; sliderW = pw - 190;
                c.fill(sliderX, ry + 3, sliderX + sliderW, ry + 6, 0xFF555555);
                float t = (BlockOutlineConfig.width - 0.5f) / 9.5f;
                int hx = sliderX + (int) (t * sliderW);
                c.fill(hx - 4, ry - 1, hx + 4, ry + 11, ACCENT);
                hits.add(new Hit(sliderX - 4, ry - 2, sliderW + 8, 14, () -> dragging = true));
                c.drawTextWithShadow(textRenderer, "R", 12 + pw - 14, ry, GRAY);
                hits.add(new Hit(12 + pw - 16, ry - 2, 14, 14, () -> BlockOutlineConfig.width = 4.47f));
                ry += 20;
                // Mode
                c.drawTextWithShadow(textRenderer, "Block Outline Mode", 18, ry, WHITE);
                int mcx = 12 + pw - 70;
                String ms = BlockOutlineConfig.MODES[BlockOutlineConfig.mode];
                c.drawTextWithShadow(textRenderer, "<", mcx - 40, ry, ACCENT);
                c.drawCenteredTextWithShadow(textRenderer, ms, mcx, ry, WHITE);
                c.drawTextWithShadow(textRenderer, ">", mcx + 40, ry, ACCENT);
                int n = BlockOutlineConfig.MODES.length;
                hits.add(new Hit(mcx - 44, ry - 2, 14, 12, () -> BlockOutlineConfig.mode = (BlockOutlineConfig.mode + n - 1) % n));
                hits.add(new Hit(mcx + 36, ry - 2, 14, 12, () -> BlockOutlineConfig.mode = (BlockOutlineConfig.mode + 1) % n));
                ry += 20;
                // Color
                c.drawTextWithShadow(textRenderer, "Block Outline Color", 18, ry, WHITE);
                int sx = 12 + pw - 150;
                c.fill(sx - 1, ry - 1, sx + 13, ry + 13, WHITE);
                c.fill(sx, ry, sx + 12, ry + 12, BlockOutlineConfig.color | 0xFF000000);
                hits.add(new Hit(sx, ry, 12, 12, () -> {
                    int i = 0;
                    for (int k = 0; k < PRESETS.length; k++) if ((PRESETS[k] & 0xFFFFFF) == (BlockOutlineConfig.color & 0xFFFFFF)) i = k + 1;
                    BlockOutlineConfig.color = PRESETS[i % PRESETS.length];
                    hex.setText(String.format("#%08x", BlockOutlineConfig.color));
                }));
                hex.setVisible(true);
                hex.setX(sx + 20); hex.setY(ry);
                ry += 22;
                // Toggles
                toggle(c, 18, ry, BlockOutlineConfig.interpolateAlpha, "Interpolate Alpha",
                    () -> BlockOutlineConfig.interpolateAlpha = !BlockOutlineConfig.interpolateAlpha);
                toggle(c, width / 2 + 10, ry, BlockOutlineConfig.accurate, "Accurate",
                    () -> BlockOutlineConfig.accurate = !BlockOutlineConfig.accurate);
                y += ph + 8;
            }
        }

        // ---- OVERLAY ----
        header(c, "OVERLAY", y); y += 14;
        if (show("Block Overlay")) {
            toggle(c, 12, y, BlockOutlineConfig.overlayEnabled, "Block Overlay",
                () -> BlockOutlineConfig.overlayEnabled = !BlockOutlineConfig.overlayEnabled);
            c.drawTextWithShadow(textRenderer, overlayOpen ? "v" : ">", 12 + 36 + textRenderer.getWidth("Block Overlay") + 10, y + 2, GRAY);
            hits.add(new Hit(12 + 36 + textRenderer.getWidth("Block Overlay"), y, 24, 12, () -> overlayOpen = !overlayOpen));
            y += 18;
            if (overlayOpen) {
                c.fill(12, y, width - 12, y + 24, PANEL);
                c.drawTextWithShadow(textRenderer, "Block Overlay Color", 18, y + 8, WHITE);
                int sx = width - 60;
                c.fill(sx - 1, y + 5, sx + 15, y + 21, WHITE);
                c.fill(sx, y + 6, sx + 14, y + 20, BlockOutlineConfig.overlayColor | 0xFF000000);
                hits.add(new Hit(sx, y + 6, 14, 14, () -> {
                    int i = 0;
                    for (int k = 0; k < PRESETS.length; k++) if ((PRESETS[k] & 0xFFFFFF) == (BlockOutlineConfig.overlayColor & 0xFFFFFF)) i = k + 1;
                    BlockOutlineConfig.overlayColor = (0x40 << 24) | (PRESETS[i % PRESETS.length] & 0xFFFFFF);
                }));
                y += 30;
            }
        }

        // ---- EXTRA RENDER OPTIONS ----
        header(c, "EXTRA RENDER OPTIONS", y); y += 14;
        int col2 = width / 2 + 10;
        if (show("Side")) toggle(c, 12, y, BlockOutlineConfig.side, "Side", () -> BlockOutlineConfig.side = !BlockOutlineConfig.side);
        if (show("Show Hidden Foliage")) toggle(c, col2, y, BlockOutlineConfig.showHiddenFoliage, "Show Hidden Foliage",
            () -> BlockOutlineConfig.showHiddenFoliage = !BlockOutlineConfig.showHiddenFoliage);
        y += 18;
        if (show("MultiBlock")) toggle(c, 12, y, BlockOutlineConfig.multiBlock, "MultiBlock", () -> BlockOutlineConfig.multiBlock = !BlockOutlineConfig.multiBlock);
        if (show("Show in spectator")) toggle(c, col2, y, BlockOutlineConfig.showInSpectator, "Show in spectator",
            () -> BlockOutlineConfig.showInSpectator = !BlockOutlineConfig.showInSpectator);

        super.render(c, mx, my, delta); // Suchfeld + Hex-Feld
    }

    private void setWidthFromMouse(double mx) {
        float t = (float) Math.max(0, Math.min(1, (mx - sliderX) / sliderW));
        BlockOutlineConfig.width = Math.round((0.5f + t * 9.5f) * 100f) / 100f;
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (super.mouseClicked(click, doubled)) return true;
        if (click.button() == 0) {
            for (Hit h : hits) {
                if (click.x() >= h.x && click.x() <= h.x + h.w && click.y() >= h.y && click.y() <= h.y + h.h) {
                    h.action.run();
                    if (dragging) setWidthFromMouse(click.x());
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean mouseDragged(Click click, double dx, double dy) {
        if (dragging) { setWidthFromMouse(click.x()); return true; }
        return super.mouseDragged(click, dx, dy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        dragging = false;
        return super.mouseReleased(click);
    }

    @Override
    public void close() {
        client.setScreen(parent);
    }

    @Override
    public boolean shouldPause() { return false; }
}
