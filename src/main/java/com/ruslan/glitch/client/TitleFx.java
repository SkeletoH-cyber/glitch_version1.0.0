package com.ruslan.glitch.client;

import com.mojang.blaze3d.systems.RenderSystem;
import com.ruslan.glitch.GlitchConfig;
import com.ruslan.glitch.GlitchMod;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;

import java.util.Random;

/**
 * Главное меню в стиле мода: ночной блочный пейзаж с треснувшей красной луной, перевёрнутыми крестами и домом,
 * где горит одно окно. Силуэт Глича стоит вдали и подходит ближе только когда гаснет свет. Иногда на луне
 * открывается глаз и следит за курсором. Вместо MINECRAFT написано GLITCH.exe.
 */
public final class TitleFx {
    private static final Identifier FIGURE = GlitchMod.id("textures/gui/title_figure.png");
    private static final Identifier LOGO = GlitchMod.id("textures/gui/title_logo.png");
    private static final Identifier BG = Identifier.of("minecraft", "textures/gui/title/background/panorama_overlay.png");
    private static final int FIG_W = 220, FIG_H = 640;
    private static final long STAGE_MS = 18000;
    private static final String[] WHISPERS = {"closer", "behind you", "you left the door open", "found you", "wake up", "don't close the game"};
    private static long start = -1;

    private TitleFx() {}

    public static void register() {
        ScreenEvents.AFTER_INIT.register((client, screen, w, h) -> {
            if (screen instanceof TitleScreen) {
                ScreenEvents.afterRender(screen).register((s, ctx, mouseX, mouseY, tickDelta) ->
                        render(ctx, s.width, s.height, mouseX, mouseY));
            }
        });
    }

    private static void texture(float alpha) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.setShaderColor(1f, 1f, 1f, alpha);
    }

    /** Глаз на луне: открывается, смотрит на курсор и закрывается. */
    private static void drawMoonEye(DrawContext ctx, int w, int h, int mouseX, int mouseY, long t) {
        long m = t % 23000;
        if (m < 9000 || m > 14000) return;
        float open = Math.min(1f, Math.min(m - 9000, 14000 - m) / 700f);
        int cx = Math.round(w * 250f / 320f), cy = Math.round(h * 45f / 180f);
        int ew = Math.round(w * 17f / 320f), eh = Math.max(1, Math.round(h * 9f / 180f * open));
        for (int dy = -eh; dy <= eh; dy++) {
            int half = (int) (ew * Math.sqrt(Math.max(0, 1 - (double) dy * dy / (eh * eh))));
            ctx.fill(cx - half, cy + dy, cx + half, cy + dy + 1, 0xFFD8D2C4);
        }
        double dx = mouseX - cx, dyy = mouseY - cy;
        double len = Math.max(1.0, Math.sqrt(dx * dx + dyy * dyy));
        int px = cx + (int) (dx / len * ew * 0.4), py = cy + (int) (dyy / len * eh * 0.3);
        int pr = Math.max(2, ew / 3);
        for (int dy = -Math.min(pr, eh); dy <= Math.min(pr, eh); dy++) {
            int half = (int) Math.sqrt(Math.max(0, pr * pr - dy * dy));
            ctx.fill(px - half, py + dy, px + half, py + dy + 1, 0xFF8A0F1E);
            if (Math.abs(dy) < pr / 2) ctx.fill(px - 1, py + dy, px + 2, py + dy + 1, 0xFF000000);
        }
    }

    /** Силуэт: каждые 18 секунд после затемнения стоит ближе. */
    private static void drawFigure(DrawContext ctx, int w, int h, long t) {
        int level = (int) Math.min(6, t / STAGE_MS);
        float fh = h * (0.16f + level * 0.125f);
        float fw = fh * FIG_W / FIG_H;
        float cx = w * (0.155f + level * 0.002f) + (float) Math.sin(t / 1400.0) * 1.2f;
        float feet = h * (0.80f + level * 0.07f);
        float alpha = new Random(t / 170).nextInt(100) < 5 ? 0.3f : 1f;
        texture(alpha);
        ctx.drawTexture(FIGURE, (int) (cx - fw / 2f), (int) (feet - fh), (int) fw, (int) fh, 0f, 0f, FIG_W, FIG_H, FIG_W, FIG_H);
        texture(1f);
    }

    /** Закрывает ванильный логотип куском своего фона и рисует GLITCH.exe. */
    private static void drawLogo(DrawContext ctx, int w, int h, long t) {
        int rx = w / 2 - 155, ry = 18, rw = 310, rh = 96;
        texture(1f);
        ctx.drawTexture(BG, rx, ry, rw, rh, rx * 1280f / w, ry * 720f / h,
                Math.max(1, Math.round(rw * 1280f / w)), Math.max(1, Math.round(rh * 720f / h)), 1280, 720);
        Random lr = new Random(t / 130);
        if (lr.nextInt(100) < 4) return;
        texture(lr.nextInt(100) < 14 ? 0.6f : 1f);
        ctx.drawTexture(LOGO, rx, 26, 310, 62, 0f, 0f, 640, 128, 640, 128);
        texture(1f);
    }

    private static void render(DrawContext ctx, int w, int h, int mouseX, int mouseY) {
        long now = Util.getMeasuringTimeMs();
        if (start < 0) start = now;
        long t = now - start;
        var font = MinecraftClient.getInstance().textRenderer;

        drawMoonEye(ctx, w, h, mouseX, mouseY, t);
        drawLogo(ctx, w, h, t);
        drawFigure(ctx, w, h, t);

        // низкий туман: тонкие полосы с мягкими краями, медленно колышутся
        for (int i = 0; i < 24; i++) {
            float k = i / 24f;
            int y = (int) (h * (0.76f + k * 0.24f));
            int alpha = (int) (10 + 14 * Math.sin(Math.PI * k) + 6 * Math.sin(t / 1900.0 + i * 0.7));
            ctx.fill(0, y, w, y + Math.max(1, h / 100 + 1), (Math.max(0, alpha) << 24) | 0x6A3A62);
        }

        // поднимающиеся "сломанные пиксели"
        for (int i = 0; i < 34; i++) {
            int x = (int) ((i * 977L + (long) (Math.sin(t / 2000.0 + i) * 12)) % w);
            int y = h - (int) ((i * 613L + (long) (t * 0.008 * (1 + i % 3))) % h);
            int color = i % 3 == 0 ? 0x90FF00C8 : i % 3 == 1 ? 0x7000E5FF : 0xB0000000;
            int s = 1 + i % 3;
            ctx.fill(x, y, x + s, y + s, color);
        }

        // разрыв изображения
        if ((t % 27000) < 240) {
            Random tr = new Random(t / 60);
            texture(1f);
            for (int i = 0; i < 6; i++) {
                int sy = tr.nextInt(Math.max(1, h - 40)), sh = 4 + tr.nextInt(18), shift = tr.nextInt(49) - 24;
                ctx.drawTexture(BG, shift, sy, w, sh, 0f, sy * 720f / h, 1280, Math.max(1, Math.round(sh * 720f / h)), 1280, 720);
                ctx.fill(0, sy, w, sy + 1, i % 2 == 0 ? 0x70FF00C8 : 0x7000E5FF);
            }
        }

        // редкий шёпот
        long wm = t % 9000;
        Random wr = new Random(t / 9000 * 31L);
        if (wr.nextInt(100) < 35 && wm > 800 && wm < 3200) {
            int a = (int) Math.max(8, Math.min(150, Math.min(wm - 800, 3200 - wm) / 6));
            ctx.drawText(font, WHISPERS[wr.nextInt(WHISPERS.length)], (int) (w * 0.04f) + wr.nextInt(Math.max(1, w / 5)),
                    (int) (h * 0.35f) + wr.nextInt(Math.max(1, h / 3)), (a << 24) | 0xC8B4BE, false);
        }

        // ложное окно ошибки в углу
        long em = t % 41000;
        if (w >= 520 && em > 26000 && em < 33000) {
            int x = w - 182, y = h - 78;
            ctx.fill(x - 1, y - 1, x + 173, y + 55, 0xFF000000);
            ctx.fill(x, y, x + 172, y + 54, 0xF0160A12);
            ctx.fill(x, y, x + 172, y + 12, 0xFF5A0A18);
            ctx.drawText(font, "GLITCH.exe", x + 4, y + 2, 0xFFFFFFFF, false);
            ctx.drawText(font, "x", x + 162, y + 2, 0xFFFFFFFF, false);
            ctx.drawText(font, "Something is behind you.", x + 6, y + 18, 0xFFD8D0D4, false);
            ctx.fill(x + 66, y + 34, x + 106, y + 48, 0xFF3A2030);
            ctx.drawText(font, em % 1000 < 500 ? "OK" : "RUN", x + 77, y + 37, 0xFFFFFFFF, false);
        }

        // затемнения: в темноте он подходит ближе
        if (t >= STAGE_MS && t <= 6 * STAGE_MS + 600) {
            long m = t % STAGE_MS;
            if (m < 420 && (m < 130 || (m >= 210 && m < 300))) {
                ctx.fill(0, 0, w, h, GlitchConfig.disableFlashes ? 0x90000000 : 0xFF000000);
            }
        }
    }
}
