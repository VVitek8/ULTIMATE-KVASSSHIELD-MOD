package com.example.emotemod.client;

import java.util.Random;

import com.example.emotemod.ClientConfig;
import com.example.emotemod.Outcome;
import com.example.emotemod.RollDonePayload;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.Util;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;

/**
 * Анимация выбора исхода. При каждом нажатии G случайно один из трёх стилей:
 * колесо фортуны, рулетка-кейс, слот-машина. Всё рисуется кодом (фигуры + иконки предметов).
 * Скорость: настройка animationSpeed (config/emotemod-client.toml или Mods -> Emote Mod -> Config).
 */
public class RollOverlay {
    private enum Style { WHEEL, CASE, SLOT }

    private static final Random RNG = new Random();
    private static final Outcome[] ALL = Outcome.values();

    private static boolean active;
    private static boolean doneSent;
    private static Style style;
    private static Outcome result;
    private static long startMs;
    private static long endMs;
    private static float speed = 1f;
    private static long lastClickMs;
    private static int lastClickKey;

    // колесо
    private static float wheelFinal;
    // кейс
    private static final int CARD_W = 96, CARD_H = 96, GAP = 6, PITCH = CARD_W + GAP;
    private static final int CASE_COUNT = 48, CASE_TARGET = 40;
    private static final Outcome[] strip = new Outcome[CASE_COUNT];
    private static float caseJitter;
    // слот
    private static final float[] SLOT_STOP = {2.2f, 3.1f, 4.0f};
    private static final int[] SLOT_TURNS = {4, 6, 8};

    public static boolean isActive() { return active; }

    private static float animLength(Style s) {
        return switch (s) {
            case WHEEL -> 5.0f;
            case CASE -> 6.0f;
            case SLOT -> 4.0f;
        };
    }

    public static void start(Outcome res) {
        result = res;
        style = Style.values()[RNG.nextInt(Style.values().length)];
        startMs = Util.getMillis();
        speed = (float) Math.max(0.25, ClientConfig.ANIMATION_SPEED.get());
        float hold = speed > 3f ? 0.6f : 1.2f;
        endMs = startMs + (long) ((animLength(style) / speed + hold) * 1000f);
        active = true;
        doneSent = false;
        lastClickKey = Integer.MIN_VALUE;

        float seg = 360f / ALL.length;
        wheelFinal = 360f * 5 - res.ordinal() * seg + (RNG.nextFloat() - 0.5f) * seg * 0.7f;

        for (int i = 0; i < CASE_COUNT; i++) strip[i] = ALL[RNG.nextInt(ALL.length)];
        strip[CASE_TARGET] = res;
        caseJitter = (RNG.nextFloat() - 0.5f) * 0.7f * CARD_W;
    }

    /** Вызывается каждый клиентский тик: по окончании сообщает серверу (даже если HUD скрыт на F1). */
    public static void tick() {
        if (active && Util.getMillis() >= endMs) {
            active = false;
            if (!doneSent) {
                doneSent = true;
                PacketDistributor.sendToServer(new RollDonePayload());
            }
        }
    }

    // ------------------------------------------------------------------ рендер

    public static void render(GuiGraphics g, DeltaTracker dt) {
        if (!active) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        int cx = g.guiWidth() / 2;
        int cy = g.guiHeight() / 2;
        Font font = mc.font;

        float e = (Util.getMillis() - startMs) / 1000f;
        float t = e * speed;                          // время анимации
        float len = animLength(style);
        float p = Mth.clamp(t / len, 0f, 1f);

        switch (style) {
            case WHEEL -> renderWheel(g, p, cx, cy);
            case CASE -> renderCase(g, font, p, cx, cy);
            case SLOT -> renderSlot(g, t, cx, cy);
        }

        if (t >= len) {
            Component msg = Component.translatable("emotemod.roll.result", result.displayName());
            PoseStack ps = g.pose();
            ps.pushPose();
            ps.translate(cx, Math.max(8, cy - 150), 0);
            ps.scale(1.5f, 1.5f, 1f);
            g.drawCenteredString(font, msg, 0, 0, 0xFF000000 | result.color);
            ps.popPose();
        }
    }

    private static float easeOut(float p, float power) {
        return 1f - (float) Math.pow(1f - p, power);
    }

    private static void clickCheck(int key) {
        if (key == lastClickKey) return;
        lastClickKey = key;
        long now = Util.getMillis();
        if (now - lastClickMs < 40) return;
        lastClickMs = now;
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4f));
    }

    private static int darken(int rgb, float f) {
        int r = (int) (((rgb >> 16) & 0xFF) * f);
        int gr = (int) (((rgb >> 8) & 0xFF) * f);
        int b = (int) ((rgb & 0xFF) * f);
        return (r << 16) | (gr << 8) | b;
    }

    // --- фигуры ---------------------------------------------------------------

    /** Треугольный веер: первая пара координат - центр, остальные - вершины. */
    private static void fan(Matrix4f m, int argb, float... xy) {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorShader);
        BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLE_FAN, DefaultVertexFormat.POSITION_COLOR);
        for (int i = 0; i + 1 < xy.length; i += 2) {
            b.addVertex(m, xy[i], xy[i + 1], 0f).setColor(argb);
        }
        BufferUploader.drawWithShader(b.buildOrThrow());
        RenderSystem.enableCull();
    }

    private static void fanSector(Matrix4f m, float radius, float deg0, float deg1, int argb) {
        int steps = Math.max(1, (int) Math.ceil(Math.abs(deg1 - deg0) / 4f));
        float[] xy = new float[(steps + 2) * 2];
        xy[0] = 0f;
        xy[1] = 0f;
        for (int i = 0; i <= steps; i++) {
            double a = Math.toRadians(deg0 + (deg1 - deg0) * i / steps);
            xy[2 + i * 2] = (float) (Math.cos(a) * radius);
            xy[3 + i * 2] = (float) (Math.sin(a) * radius);
        }
        fan(m, argb, xy);
    }

    private static void drawFit(GuiGraphics g, Font font, Component text, int cx, int y, int maxW, int color) {
        int tw = font.width(text);
        float s = tw > maxW ? (float) maxW / tw : 1f;
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(cx, y, 0);
        ps.scale(s, s, 1f);
        g.drawString(font, text, -tw / 2, 0, color, true);
        ps.popPose();
    }

    private static void drawIcon(GuiGraphics g, Outcome o, float x, float y, float scale) {
        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(x, y, 0);
        ps.scale(scale, scale, 1f);
        g.renderItem(OutcomeIcons.stack(o), -8, -8);
        ps.popPose();
    }

    // --- 1) колесо фортуны ---------------------------------------------------------

    private static void renderWheel(GuiGraphics g, float p, int cx, int cy) {
        int r = Math.min(90, g.guiHeight() / 2 - 40);
        float angle = wheelFinal * easeOut(p, 3f);
        int n = ALL.length;
        float seg = 360f / n;
        clickCheck((int) Math.floor(angle / seg));

        PoseStack ps = g.pose();
        g.flush();
        ps.pushPose();
        ps.translate(cx, cy, 0);

        ps.pushPose();
        ps.mulPose(Axis.ZP.rotationDegrees(angle));
        Matrix4f m = ps.last().pose();
        fanSector(m, r + 4, 0f, 360f, 0xFFFFFFFF);
        for (int i = 0; i < n; i++) {
            float center = -90f + i * seg;
            fanSector(m, r, center - seg / 2f, center + seg / 2f, 0xFF000000 | ALL[i].color);
        }
        fanSector(m, 12f, 0f, 360f, 0xFF202020);

        // разделители сегментов
        for (int i = 0; i < n; i++) {
            ps.pushPose();
            ps.mulPose(Axis.ZP.rotationDegrees(-90f + i * seg - seg / 2f));
            g.fill(12, -1, r, 1, 0xFFFFFFFF);
            ps.popPose();
        }
        // иконки (остаются "вертикальными")
        for (int i = 0; i < n; i++) {
            double th = Math.toRadians(-90f + i * seg);
            float ix = (float) Math.cos(th) * r * 0.66f;
            float iy = (float) Math.sin(th) * r * 0.66f;
            ps.pushPose();
            ps.translate(ix, iy, 0);
            ps.mulPose(Axis.ZP.rotationDegrees(-angle));
            ps.scale(1.5f, 1.5f, 1f);
            g.renderItem(OutcomeIcons.stack(ALL[i]), -8, -8);
            ps.popPose();
        }
        ps.popPose();

        // указатель сверху
        g.flush();
        fan(ps.last().pose(), 0xFFFF2020, 0f, -r + 6f, -11f, -r - 16f, 11f, -r - 16f);
        ps.popPose();
    }

    // --- 2) рулетка как открытие кейса -------------------------------------------------

    private static void renderCase(GuiGraphics g, Font font, float p, int cx, int cy) {
        int winW = Math.min(g.guiWidth() - 40, 520);
        int y0 = cy - CARD_H / 2;
        float finalScroll = (CASE_TARGET - 3) * PITCH - caseJitter;
        float scroll = finalScroll * easeOut(p, 4f);
        clickCheck((int) Math.floor((scroll + PITCH / 2f) / PITCH));

        int left = cx - winW / 2;
        int right = cx + winW / 2;
        g.fill(left - 8, y0 - 12, right + 8, y0 + CARD_H + 36, 0xCC101010);

        g.enableScissor(left, y0, right, y0 + CARD_H);
        for (int i = 0; i < CASE_COUNT; i++) {
            float cardCx = cx + (i - 3) * PITCH - scroll;
            int x = Math.round(cardCx - CARD_W / 2f);
            if (x + CARD_W < left || x > right) continue;
            drawCard(g, font, strip[i], x, y0);
        }
        g.disableScissor();

        // красная метка по центру + стрелка снизу
        g.fill(cx - 1, y0 - 12, cx + 1, y0 + CARD_H + 4, 0xFFFF2020);
        g.flush();
        fan(g.pose().last().pose(), 0xFFFF2020,
                cx, y0 + CARD_H + 6f, cx - 10f, y0 + CARD_H + 24f, cx + 10f, y0 + CARD_H + 24f);
    }

    private static void drawCard(GuiGraphics g, Font font, Outcome o, int x, int y) {
        g.fill(x, y, x + CARD_W, y + CARD_H, 0xFF000000 | darken(o.color, 0.35f));
        g.fill(x, y + CARD_H - 6, x + CARD_W, y + CARD_H, 0xFF000000 | o.color);
        g.renderOutline(x, y, CARD_W, CARD_H, 0xFF000000 | darken(o.color, 0.7f));
        drawIcon(g, o, x + CARD_W / 2f, y + 34, 2.5f);
        drawFit(g, font, o.displayName(), x + CARD_W / 2, y + CARD_H - 24, CARD_W - 8, 0xFFFFFFFF);
    }

    // --- 3) слот-машина ----------------------------------------------------------------

    private static void renderSlot(GuiGraphics g, float t, int cx, int cy) {
        int n = ALL.length;
        int symH = 48, reelW = 64, gap = 10, rows = 3;
        int totalW = 3 * reelW + 2 * gap;
        int left = cx - totalW / 2;
        int top = cy - symH * rows / 2;

        g.fill(left - 14, top - 14, left + totalW + 14, top + symH * rows + 14, 0xFF7A1010);
        g.fill(left - 8, top - 8, left + totalW + 8, top + symH * rows + 8, 0xFF1A1A1A);

        for (int j = 0; j < 3; j++) {
            int rx = left + j * (reelW + gap);
            float q = Mth.clamp(t / SLOT_STOP[j], 0f, 1f);
            float total = n * SLOT_TURNS[j] + result.ordinal();
            float pos = total * easeOut(q, 3f);
            if (j == 0) clickCheck((int) Math.floor(pos));

            g.fill(rx, top, rx + reelW, top + symH * rows, 0xFF303030);
            g.enableScissor(rx, top, rx + reelW, top + symH * rows);
            int base = (int) Math.floor(pos);
            for (int idx = base - 2; idx <= base + 2; idx++) {
                float yc = cy + (pos - idx) * symH;
                drawIcon(g, ALL[Math.floorMod(idx, n)], rx + reelW / 2f, yc, 2f);
            }
            g.disableScissor();
            g.renderOutline(rx, top, reelW, symH * rows, 0xFF909090);
        }
        // линия выигрыша
        g.fill(left - 8, cy - symH / 2 - 1, left + totalW + 8, cy - symH / 2, 0xFFFF2020);
        g.fill(left - 8, cy + symH / 2, left + totalW + 8, cy + symH / 2 + 1, 0xFFFF2020);
    }
}
