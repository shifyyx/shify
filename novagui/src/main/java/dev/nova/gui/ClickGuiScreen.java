package dev.nova.gui;

import dev.nova.module.Category;
import dev.nova.module.Module;
import dev.nova.module.ModuleManager;
import dev.nova.module.Setting;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

import java.util.List;
import java.util.Locale;

public class ClickGuiScreen extends Screen {
    private static final int W = 580, H = 340;
    private static final int SIDE = 132;
    private static final int TOP = 52;
    private static final int HEADER = 30;   // module card header height
    private static final int SET_H = 22;    // one setting row
    private static final int GAP = 8;
    private static final int SW_W = 28, SW_H = 14;

    private static Category selected = Category.RENDER; // remembered between openings

    private final float[] catAnim = new float[Category.values().length];
    private int px, py;
    private int cx, cy, cw, ch, colW;
    private float open, scroll, scrollTarget, contentH;
    private long last = System.nanoTime();
    private Setting.Number dragging;

    public ClickGuiScreen() {
        super(Text.literal("Nova"));
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    protected void init() {
        px = (width - W) / 2;
        py = (height - H) / 2;
        cx = px + SIDE + 8;
        cy = py + TOP;
        cw = W - SIDE - 20;
        ch = H - TOP - 12;
        colW = (cw - GAP) / 2;
    }

    // ------------------------------------------------------------------ render

    @Override
    public void render(DrawContext c, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.05f);
        last = now;

        open = Anim.to(open, 1f, 14f, dt);
        Render.globalAlpha = Math.min(1f, open);
        scroll = Anim.to(scroll, scrollTarget, 18f, dt);

        // dim world behind
        c.fill(0, 0, width, height, Render.alpha(0x70000000, 1f));

        // soft shadow + window
        for (int i = 3; i >= 1; i--) {
            Render.rounded(c, px - i * 2, py - i * 2 + 4, W + i * 4, H + i * 4, 14 + i, 0x12000000);
        }
        Render.rounded(c, px, py, W, H, 12, Theme.BG);

        drawSidebar(c, mx, my, dt);
        drawHeader(c);
        drawModules(c, mx, my, dt);

        Render.globalAlpha = 1f;
    }

    private void drawSidebar(DrawContext c, int mx, int my, float dt) {
        Render.rounded(c, px + 6, py + 6, SIDE - 6, H - 12, 9, Theme.PANEL);

        // logo
        Render.textScaled(c, "NOVA", px + 20, py + 18, 1.6f, Theme.TEXT);
        Render.rounded(c, px + 20, py + 38, 26, 2, 1, Theme.ACCENT);
        Render.rounded(c, px + 48, py + 38, 14, 2, 1, Theme.ACCENT_2);

        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int bx = px + 12, by = py + 64 + i * 28, bw = SIDE - 18, bh = 24;
            boolean sel = cats[i] == selected;
            boolean hov = Render.inside(mx, my, bx, by, bw, bh);
            catAnim[i] = Anim.to(catAnim[i], sel ? 1f : (hov ? 0.35f : 0f), 16f, dt);
            float a = catAnim[i];

            if (a > 0.01f) Render.rounded(c, bx, by, bw, bh, 7, Render.argb(Theme.ACCENT, 0.22f * a));
            if (a > 0.01f) Render.rounded(c, bx, by + 6, 3, 12, 1, Render.argb(Theme.ACCENT, a));
            Render.text(c, cats[i].title, bx + 14, by + 8, Render.lerp(Theme.TEXT_DIM, Theme.TEXT, a));
        }

        Render.text(c, "RShift - close", px + 18, py + H - 22, Theme.TEXT_DIM);
    }

    private void drawHeader(DrawContext c) {
        Render.textScaled(c, selected.title, cx + 4, py + 16, 1.3f, Theme.TEXT);
        String count = ModuleManager.of(selected).size() + " modules";
        Render.text(c, count, cx + cw - Render.width(count) - 4, py + 20, Theme.TEXT_DIM);
    }

    private int moduleHeight(Module m) {
        if (m.settings.isEmpty()) return HEADER;
        return HEADER + (int) (m.expandAnim * (m.settings.size() * SET_H + 6));
    }

    private void layout(List<Module> mods, float dt) {
        int[] colY = {0, 0};
        int idx = 0;
        for (Module m : mods) {
            if (dt > 0f) {
                m.expandAnim = Anim.to(m.expandAnim, m.expanded ? 1f : 0f, 16f, dt);
                m.toggleAnim = Anim.to(m.toggleAnim, m.enabled ? 1f : 0f, 14f, dt);
            }
            int col = idx % 2;
            idx++;
            int h = moduleHeight(m);
            m.rx = cx + col * (colW + GAP);
            m.ry = cy + colY[col] - Math.round(scroll);
            m.rw = colW;
            m.rh = h;
            colY[col] += h + GAP;
        }
        contentH = Math.max(colY[0], colY[1]);
        float max = Math.max(0, contentH - ch);
        scrollTarget = Math.max(0, Math.min(max, scrollTarget));
    }

    private void drawModules(DrawContext c, int mx, int my, float dt) {
        List<Module> mods = ModuleManager.of(selected);
        layout(mods, dt);

        boolean inView = Render.inside(mx, my, cx, cy, cw, ch);
        c.enableScissor(cx - 2, cy, cx + cw + 2, cy + ch);
        for (Module m : mods) {
            if (m.ry + m.rh < cy || m.ry > cy + ch) continue;
            drawModule(c, m, mx, my, dt, inView);
        }
        c.disableScissor();
    }

    private void drawModule(DrawContext c, Module m, int mx, int my, float dt, boolean inView) {
        boolean hov = inView && Render.inside(mx, my, m.rx, m.ry, m.rw, HEADER);
        m.hoverAnim = Anim.to(m.hoverAnim, hov ? 1f : 0f, 16f, dt);

        Render.rounded(c, m.rx, m.ry, m.rw, m.rh, 8, Render.lerp(Theme.CARD, Theme.CARD_HOVER, m.hoverAnim));
        if (m.toggleAnim > 0.01f) {
            Render.rounded(c, m.rx, m.ry + 7, 3, HEADER - 14, 1, Render.argb(Theme.ACCENT, m.toggleAnim));
        }

        Render.text(c, m.name, m.rx + 12, m.ry + (HEADER - 8) / 2,
                Render.lerp(Theme.TEXT_MID, Theme.TEXT, m.toggleAnim));

        // toggle switch
        int sx = m.rx + m.rw - 12 - SW_W, sy = m.ry + (HEADER - SW_H) / 2;
        drawSwitch(c, sx, sy, SW_W, SW_H, m.toggleAnim);

        // "has settings" dots
        if (!m.settings.isEmpty()) {
            int dx = sx - 16, dy = m.ry + HEADER / 2 - 1;
            int col = Render.lerp(Theme.TEXT_DIM, Theme.TEXT, Math.max(m.expandAnim, m.hoverAnim * 0.6f));
            for (int i = 0; i < 3; i++) Render.rounded(c, dx + i * 4, dy, 2, 2, 1, col);
        }

        if (m.expandAnim > 0.02f && !m.settings.isEmpty()) {
            c.enableScissor(m.rx, m.ry, m.rx + m.rw, m.ry + m.rh);
            float prev = Render.globalAlpha;
            Render.globalAlpha = prev * m.expandAnim;
            Render.rounded(c, m.rx + 8, m.ry + HEADER - 1, m.rw - 16, 1, 0, 0x22FFFFFF);
            for (int i = 0; i < m.settings.size(); i++) {
                drawSetting(c, m, m.settings.get(i), m.ry + HEADER + 2 + i * SET_H, dt);
            }
            Render.globalAlpha = prev;
            c.disableScissor();
        }
    }

    private void drawSwitch(DrawContext c, int x, int y, int w, int h, float a) {
        Render.rounded(c, x, y, w, h, h / 2, Render.lerp(Theme.TRACK_OFF, Theme.ACCENT, a));
        int k = h - 4;
        int kx = x + 2 + Math.round((w - k - 4) * a);
        Render.rounded(c, kx, y + 2, k, k, k / 2, 0xFFFFFFFF);
    }

    private void drawSetting(DrawContext c, Module m, Setting s, int y, float dt) {
        int lx = m.rx + 12;
        int ty = y + (SET_H - 8) / 2;

        if (s instanceof Setting.Bool b) {
            b.anim = Anim.to(b.anim, b.value ? 1f : 0f, 16f, dt);
            Render.text(c, b.name, lx, ty, Theme.TEXT_MID);
            drawSwitch(c, m.rx + m.rw - 12 - 24, y + (SET_H - 12) / 2, 24, 12, b.anim);

        } else if (s instanceof Setting.Number n) {
            n.tx = m.rx + (int) (m.rw * 0.42f);
            n.tw = m.rw - (int) (m.rw * 0.42f) - 12 - 34;
            n.shown = Anim.to(n.shown, (float) ((n.value - n.min) / (n.max - n.min)), 20f, dt);

            Render.text(c, n.name, lx, ty, Theme.TEXT_MID);
            int trackY = y + SET_H / 2 - 2;
            Render.rounded(c, n.tx, trackY, n.tw, 4, 2, Theme.TRACK_OFF);
            int fill = Math.max(4, Math.round(n.tw * n.shown));
            Render.rounded(c, n.tx, trackY, fill, 4, 2, Theme.ACCENT);
            Render.rounded(c, n.tx + fill - 3, trackY - 2, 6, 8, 3, 0xFFFFFFFF);

            String v = String.format(Locale.ROOT, n.step >= 1 ? "%.0f" : "%.1f", n.value);
            Render.text(c, v, n.tx + n.tw + 8, ty, Theme.TEXT);

        } else if (s instanceof Setting.Mode md) {
            Render.text(c, md.name, lx, ty, Theme.TEXT_MID);
            String v = "< " + md.get() + " >";
            Render.text(c, v, m.rx + m.rw - 12 - Render.width(v), ty, Theme.ACCENT_2);
        }
    }

    // ------------------------------------------------------------------ input

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        // categories
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            if (Render.inside(mx, my, px + 12, py + 64 + i * 28, SIDE - 18, 24)) {
                if (button == 0 && selected != cats[i]) {
                    selected = cats[i];
                    scroll = scrollTarget = 0;
                }
                return true;
            }
        }

        if (!Render.inside(mx, my, cx, cy, cw, ch)) return super.mouseClicked(mx, my, button);

        List<Module> mods = ModuleManager.of(selected);
        layout(mods, 0f);
        for (Module m : mods) {
            if (Render.inside(mx, my, m.rx, m.ry, m.rw, HEADER)) {
                if (button == 0) m.toggle();
                else if (button == 1 && !m.settings.isEmpty()) m.expanded = !m.expanded;
                return true;
            }
            if (m.expandAnim > 0.5f) {
                for (int i = 0; i < m.settings.size(); i++) {
                    int ry = m.ry + HEADER + 2 + i * SET_H;
                    if (!Render.inside(mx, my, m.rx, ry, m.rw, SET_H)) continue;
                    Setting s = m.settings.get(i);
                    if (s instanceof Setting.Bool b) {
                        if (button == 0) b.value = !b.value;
                    } else if (s instanceof Setting.Mode md) {
                        if (button == 0) md.next();
                        else if (button == 1) md.prev();
                    } else if (s instanceof Setting.Number n) {
                        if (button == 0 && mx >= n.tx - 6 && mx <= n.tx + n.tw + 6) {
                            dragging = n;
                            n.setFromFraction((mx - n.tx) / (double) n.tw);
                        }
                    }
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double dx, double dy) {
        if (dragging != null && button == 0) {
            dragging.setFromFraction((mx - dragging.tx) / (double) dragging.tw);
            return true;
        }
        return super.mouseDragged(mx, my, button, dx, dy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double horizontal, double vertical) {
        if (Render.inside(mx, my, cx, cy, cw, ch)) {
            float max = Math.max(0, contentH - ch);
            scrollTarget = (float) Math.max(0, Math.min(max, scrollTarget - vertical * 28));
            return true;
        }
        return super.mouseScrolled(mx, my, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_RIGHT_SHIFT) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
