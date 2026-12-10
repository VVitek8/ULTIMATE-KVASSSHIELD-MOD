package com.example.emotemod.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.example.emotemod.AnimationPosition;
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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Matrix4f;

/**
 * Анимация выбора исхода: при каждом G случайно одна из трёх (колесо / рулетка-кейс / слот-машина).
 * Картинки - textures/gui/..., разметка - GuiLayout. Настройки (клиентский конфиг): скорость, положение окна,
 * иконки на кейсах. У каждой анимации свои звуки.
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
    private static boolean showCaseIcons = true;
    private static long lastSoundMs;
    private static int lastKey;
    private static boolean revealPlayed;

    // шансы (приходят с сервера) и углы секторов колеса: сектор i = [sectorStart[i], sectorStart[i+1]) градусов
    private static final int[] weights = new int[ALL.length];
    private static int weightSum;
    private static final float[] sectorStart = new float[ALL.length + 1];

    // колесо
    private static float wheelFinal;
    private static final float[] WHEEL_PITCH = {0.85f, 1.0f, 1.15f, 1.3f, 1.5f, 1.7f};
    // кейс
    private static final int CASE_COUNT = 48, CASE_TARGET = 40;
    private static final Outcome[] strip = new Outcome[CASE_COUNT];
    private static float caseJitter;
    // слот: символы на барабанах разные; затем по горизонтали бегает стрелка и останавливается на барабане с исходом
    private static Outcome[] symbols = new Outcome[0];
    private static final int[] slotFinal = new int[3];
    private static int slotResultReel;
    private static final boolean[] reelStopPlayed = new boolean[3];
    private static final float[] SLOT_STOP = {2.2f, 3.1f, 4.0f};
    private static final int[] SLOT_TURNS = {4, 6, 8};
    private static final float ARROW_START = 4.3f, ARROW_DUR = 2.4f;

    // положение на экране (scissor в 1.21.1 не учитывает pose, считаем сами)
    private static float originX, originY, curFit = 1f;

    public static boolean isActive() { return active; }

    private static float animLength(Style s) {
        return switch (s) {
            case WHEEL -> 5.0f;
            case CASE -> 6.0f;
            case SLOT -> symbols.length > 1 ? ARROW_START + ARROW_DUR : 4.0f;
        };
    }

    private static Outcome weighted() {
        int r = RNG.nextInt(weightSum);
        for (int i = 0; i < ALL.length; i++) {
            r -= weights[i];
            if (r < 0) return ALL[i];
        }
        return ALL[0];
    }

    public static void start(Outcome res, List<Integer> w) {
        result = res;

        weightSum = 0;
        for (int i = 0; i < ALL.length; i++) {
            weights[i] = (w != null && i < w.size()) ? Math.max(0, w.get(i)) : 0;
            weightSum += weights[i];
        }
        if (weights[res.ordinal()] <= 0) { // страховка
            weights[res.ordinal()] = 1;
            weightSum += 1;
        }
        float acc = 0f;
        for (int i = 0; i < ALL.length; i++) {
            sectorStart[i] = acc;
            acc += 360f * weights[i] / weightSum;
        }
        sectorStart[ALL.length] = 360f;

        // колесо: останавливаемся внутри сектора результата (ширина сектора = его процент)
        int k = res.ordinal();
        float width = sectorStart[k + 1] - sectorStart[k];
        wheelFinal = 360f * 5 - (sectorStart[k] + width * (0.12f + 0.76f * RNG.nextFloat()));

        // кейс: цвета карточек по реальным шансам
        for (int i = 0; i < CASE_COUNT; i++) strip[i] = weighted();
        strip[CASE_TARGET] = res;
        caseJitter = (RNG.nextFloat() - 0.5f) * 0.7f * GuiLayout.CASE_W;

        // слот: на барабанах разные символы, исход - на случайном барабане slotResultReel
        List<Outcome> list = new ArrayList<>();
        for (int i = 0; i < ALL.length; i++) if (weights[i] > 0) list.add(ALL[i]);
        symbols = list.toArray(new Outcome[0]);
        int m = symbols.length;
        int ri = list.indexOf(res);
        slotResultReel = RNG.nextInt(3);
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < m; i++) if (i != ri) others.add(i);
        int o1 = ri, o2 = ri;
        if (!others.isEmpty()) {
            o1 = others.remove(RNG.nextInt(others.size()));
            o2 = others.isEmpty() ? o1 : others.get(RNG.nextInt(others.size()));
        }
        int[] fill = {o1, o2};
        int fi = 0;
        for (int j = 0; j < 3; j++) slotFinal[j] = (j == slotResultReel) ? ri : fill[fi++];
        for (int j = 0; j < 3; j++) reelStopPlayed[j] = false;

        style = Style.values()[RNG.nextInt(Style.values().length)];
        startMs = Util.getMillis();
        speed = (float) Math.max(0.25, ClientConfig.ANIMATION_SPEED.get());
        showCaseIcons = ClientConfig.SHOW_CASE_ICONS.get();
        float hold = speed > 3f ? 0.6f : 1.2f;
        endMs = startMs + (long) ((animLength(style) / speed + hold) * 1000f);
        active = true;
        doneSent = false;
        revealPlayed = false;
        lastKey = Integer.MIN_VALUE;
    }

    /** Каждый клиентский тик: по окончании сообщает серверу (даже если HUD скрыт на F1). */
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

        int w = g.guiWidth();
        int h = g.guiHeight();

        float bw, bh;
        switch (style) {
            case WHEEL -> {
                bw = GuiLayout.WHEEL_BG_W;
                bh = GuiLayout.WHEEL_BG_H + GuiLayout.POINTER_H;
            }
            case CASE -> {
                bw = GuiLayout.CASE_BG_W;
                bh = GuiLayout.CASE_BG_H;
            }
            default -> {
                bw = GuiLayout.SLOT_BG_W;
                bh = GuiLayout.SLOT_BG_H + GuiLayout.SLOT_ARROW_H;
            }
        }
        float fit = Mth.clamp(Math.min((w - 24f) / bw, (h - 90f) / bh), 0.3f, 1f);

        // положение окна: слева / по центру / справа
        float half = bw * fit / 2f;
        AnimationPosition pos = ClientConfig.POSITION.get();
        float ox = switch (pos) {
            case LEFT -> 12f + half;
            case RIGHT -> w - 12f - half;
            case CENTER -> w / 2f;
        };
        float oy = h / 2f;
        originX = ox;
        originY = oy;
        curFit = fit;

        float e = (Util.getMillis() - startMs) / 1000f;
        float t = e * speed;
        float len = animLength(style);
        float p = Mth.clamp(t / len, 0f, 1f);

        PoseStack ps = g.pose();
        ps.pushPose();
        ps.translate(ox, oy, 0);
        ps.scale(fit, fit, 1f);
        switch (style) {
            case WHEEL -> renderWheel(g, mc.font, p);
            case CASE -> renderCase(g, p);
            case SLOT -> renderSlot(g, t);
        }
        ps.popPose();

        if (t >= len) {
            if (!revealPlayed) {
                revealPlayed = true;
                playReveal();
            }
            float by = Math.max(8f, oy - bh * fit / 2f - 26f);
            Component msg = Component.translatable("emotemod.roll.result", result.displayName());
            ps.pushPose();
            ps.translate(ox, by, 0);
            ps.scale(1.5f, 1.5f, 1f);
            g.drawCenteredString(mc.font, msg, 0, 0, 0xFF000000 | result.color);
            ps.popPose();
            ps.pushPose();
            ps.translate(ox, by + 16f, 0);
            g.drawCenteredString(mc.font, result.rarityName(), 0, 0, 0xFF000000 | result.color);
            ps.popPose();
        }
    }

    private static float easeOut(float p, float power) {
        return 1f - (float) Math.pow(1f - p, power);
    }

    // --- звуки: у каждой анимации свои ------------------------------------------------------

    private static boolean newKey(int key) {
        if (key == lastKey) return false;
        lastKey = key;
        long now = Util.getMillis();
        if (now - lastSoundMs < 40) return false;
        lastSoundMs = now;
        return true;
    }

    private static void play(SimpleSoundInstance s) {
        Minecraft.getInstance().getSoundManager().play(s);
    }

    /** Кейс: сухой клик при смене карточки под меткой. */
    private static void soundCase(int key) {
        if (newKey(key)) play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.4f));
    }

    /** Колесо: звонкий "тик" на каждой границе сектора, высота зависит от сектора. */
    private static void soundWheel(int key, int sector) {
        if (newKey(key)) play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_XYLOPHONE, WHEEL_PITCH[sector % WHEEL_PITCH.length]));
    }

    /** Слот: щелчок барабана. */
    private static void soundReel(int key) {
        if (newKey(key)) play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_HAT, 1.8f));
    }

    private static void soundReelStop(int reel) {
        play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BASEDRUM, 0.9f + 0.15f * reel));
    }

    private static void soundArrow(int key) {
        if (newKey(key)) play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_BELL, 1.2f + 0.05f * (key % 4)));
    }

    /** Общее "ура": тем выше, чем круче исход. */
    private static void playReveal() {
        float pitch = switch (result.rarity) {
            case "green" -> 0.9f;
            case "blue" -> 1.1f;
            case "purple" -> 1.35f;
            case "red" -> 1.6f;
            default -> 2.0f;
        };
        play(SimpleSoundInstance.forUI(SoundEvents.NOTE_BLOCK_CHIME, pitch));
    }

    // --- графика ------------------------------------------------------------------------------

    private static void scissor(GuiGraphics g, float x1, float y1, float x2, float y2) {
        g.enableScissor(Math.round(originX + x1 * curFit), Math.round(originY + y1 * curFit),
                Math.round(originX + x2 * curFit), Math.round(originY + y2 * curFit));
    }

    /** Кусок общего файла фонов: (u,v,rw,rh) в логических единицах атласа -> прямоугольник (x,y,w,h). */
    private static void region(GuiGraphics g, int u, int v, int rw, int rh, float x, float y, float w, float h) {
        RenderSystem.enableBlend();
        g.blit(GuiTextures.BACKGROUNDS, Math.round(x), Math.round(y), Math.round(w), Math.round(h),
                (float) u, (float) v, rw, rh, GuiLayout.ATLAS_W, GuiLayout.ATLAS_H);
    }

    /** Рисует всю картинку на прямоугольник (любое разрешение файла подходит). */
    private static void tex(GuiGraphics g, ResourceLocation id, float x, float y, float w, float h) {
        RenderSystem.enableBlend();
        g.blit(id, Math.round(x), Math.round(y), Math.round(w), Math.round(h), 0f, 0f, 1, 1, 1, 1);
    }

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

    // --- 1) колесо фортуны: сектора шириной ровно по проценту шанса ----------------------------

    private static void renderWheel(GuiGraphics g, Font font, float p) {
        int r = GuiLayout.WHEEL_RADIUS;
        float angle = wheelFinal * easeOut(p, 3f);

        // звук: тик, когда указатель переходит в другой сектор (а не через равные углы)
        float u = ((-angle) % 360f + 360f) % 360f;
        int sec = 0;
        for (int i = 0; i < ALL.length; i++) {
            if (u >= sectorStart[i] && u < sectorStart[i + 1]) { sec = i; break; }
        }
        soundWheel((int) Math.floor(angle / 360f) * 16 + sec, sec);

        region(g, GuiLayout.WHEEL_BG_U, GuiLayout.WHEEL_BG_V, GuiLayout.WHEEL_BG_W, GuiLayout.WHEEL_BG_H,
                -GuiLayout.WHEEL_BG_W / 2f, -GuiLayout.WHEEL_BG_H / 2f, GuiLayout.WHEEL_BG_W, GuiLayout.WHEEL_BG_H);
        g.flush();

        PoseStack ps = g.pose();
        ps.pushPose();
        ps.mulPose(Axis.ZP.rotationDegrees(angle));
        Matrix4f m = ps.last().pose();

        for (int i = 0; i < ALL.length; i++) {
            float a0 = -90f + sectorStart[i];
            float a1 = -90f + sectorStart[i + 1];
            if (a1 - a0 <= 0f) continue;
            fanSector(m, r, a0, a1, 0xFF000000 | ALL[i].color);
            fanSector(m, r * 0.45f, a0, a1, 0x59000000); // лёгкое затемнение к центру
        }
        g.flush();

        for (int i = 0; i < ALL.length; i++) {
            float width = sectorStart[i + 1] - sectorStart[i];
            if (width <= 0f) continue;

            ps.pushPose();
            ps.mulPose(Axis.ZP.rotationDegrees(-90f + sectorStart[i]));
            g.fill(0, -1, r, 1, 0xFFFFFFFF);
            ps.popPose();

            double mid = Math.toRadians(-90f + sectorStart[i] + width / 2f);
            float ir = r * 0.70f;
            float arc = (float) Math.toRadians(width) * ir;
            float size = Mth.clamp(arc * 0.85f, GuiLayout.WHEEL_ICON_MIN, GuiLayout.WHEEL_ICON_MAX);

            ps.pushPose();
            ps.translate((float) Math.cos(mid) * ir, (float) Math.sin(mid) * ir, 0);
            ps.mulPose(Axis.ZP.rotationDegrees(-angle));
            tex(g, GuiTextures.icon(ALL[i]), -size / 2f, -size / 2f, size, size);
            ps.popPose();

            String pct = Math.round(100f * weights[i] / weightSum) + "%";
            float pr = r * 0.40f;
            ps.pushPose();
            ps.translate((float) Math.cos(mid) * pr, (float) Math.sin(mid) * pr, 0);
            ps.mulPose(Axis.ZP.rotationDegrees(-angle));
            ps.scale(0.7f, 0.7f, 1f);
            g.drawCenteredString(font, pct, 0, -4, 0xFFFFFFFF);
            ps.popPose();
        }
        ps.popPose();

        region(g, GuiLayout.HUB_U, GuiLayout.HUB_V, GuiLayout.WHEEL_HUB, GuiLayout.WHEEL_HUB,
                -GuiLayout.WHEEL_HUB / 2f, -GuiLayout.WHEEL_HUB / 2f, GuiLayout.WHEEL_HUB, GuiLayout.WHEEL_HUB);
        region(g, GuiLayout.POINTER_U, GuiLayout.POINTER_V, GuiLayout.POINTER_W, GuiLayout.POINTER_H,
                -GuiLayout.POINTER_W / 2f, -r - GuiLayout.POINTER_H + GuiLayout.POINTER_OVERLAP,
                GuiLayout.POINTER_W, GuiLayout.POINTER_H);
    }

    // --- 2) рулетка как открытие кейса: кейсы цветов крутости (+ иконка поверх по настройке) ----

    private static void renderCase(GuiGraphics g, float p) {
        int bgW = GuiLayout.CASE_BG_W, bgH = GuiLayout.CASE_BG_H;
        int left = -bgW / 2, top = -bgH / 2;
        region(g, GuiLayout.CASE_BG_U, GuiLayout.CASE_BG_V, bgW, bgH, left, top, bgW, bgH);

        int vx = left + GuiLayout.CASE_VIEW_X;
        int vy = top + GuiLayout.CASE_VIEW_Y;
        int vw = GuiLayout.CASE_VIEW_W, vh = GuiLayout.CASE_VIEW_H;
        int cw = GuiLayout.CASE_W, ch = GuiLayout.CASE_H;
        int pitch = cw + GuiLayout.CASE_GAP;
        float cxv = vx + vw / 2f;

        float finalScroll = (CASE_TARGET - 3) * pitch - caseJitter;
        float scroll = finalScroll * easeOut(p, 4f);
        soundCase((int) Math.floor((scroll + pitch / 2f) / pitch));

        scissor(g, vx, vy, vx + vw, vy + vh);
        for (int i = 0; i < CASE_COUNT; i++) {
            float cardCx = cxv + (i - 3) * pitch - scroll;
            int x = Math.round(cardCx - cw / 2f);
            if (x + cw < vx || x > vx + vw) continue;
            float y = vy + (vh - ch) / 2f;
            tex(g, GuiTextures.caseTex(strip[i]), x, y, cw, ch);
            if (showCaseIcons) {
                float is = GuiLayout.CASE_ICON_SIZE;
                tex(g, GuiTextures.icon(strip[i]), cardCx - is / 2f, y + ch / 2f - is / 2f + GuiLayout.CASE_ICON_DY, is, is);
            }
        }
        g.disableScissor();

        region(g, GuiLayout.MARKER_U, GuiLayout.MARKER_V, GuiLayout.MARKER_W, GuiLayout.MARKER_H,
                cxv - GuiLayout.MARKER_W / 2f, vy + vh - GuiLayout.MARKER_OVERLAP,
                GuiLayout.MARKER_W, GuiLayout.MARKER_H);
    }

    // --- 3) слот-машина: барабаны + стрелка, выбирающая барабан с исходом ------------------------

    private static void renderSlot(GuiGraphics g, float t) {
        int bgW = GuiLayout.SLOT_BG_W, bgH = GuiLayout.SLOT_BG_H;
        int left = -bgW / 2;
        int top = -(bgH + GuiLayout.SLOT_ARROW_H) / 2;   // сдвиг вверх, чтобы стрелка поместилась
        region(g, GuiLayout.SLOT_BG_U, GuiLayout.SLOT_BG_V, bgW, bgH, left, top, bgW, bgH);

        int m = symbols.length;
        int sym = GuiLayout.SLOT_SYMBOL;
        int rw = GuiLayout.SLOT_REEL_W;
        int ry = top + GuiLayout.SLOT_REEL_Y;
        int rh = sym * GuiLayout.SLOT_ROWS;

        for (int j = 0; j < 3; j++) {
            int rx = left + GuiLayout.SLOT_REEL_X[j];
            float q = Mth.clamp(t / SLOT_STOP[j], 0f, 1f);
            float total = m * SLOT_TURNS[j] + slotFinal[j];
            float pos = total * easeOut(q, 3f);
            if (q < 1f) soundReel((int) Math.floor(pos) * 4 + j);
            if (q >= 1f && !reelStopPlayed[j]) {
                reelStopPlayed[j] = true;
                soundReelStop(j);
            }

            scissor(g, rx, ry, rx + rw, ry + rh);
            int base = (int) Math.floor(pos);
            float cy = ry + rh / 2f;
            for (int idx = base - 2; idx <= base + 2; idx++) {
                float yc = cy + (pos - idx) * sym;
                Outcome o = symbols[Math.floorMod(idx, m)];
                int cellTop = Math.round(yc - sym / 2f);
                // фон ячейки перекрашивается в цвет крутости; тёмная линия снизу отделяет соседние ячейки
                g.fill(rx, cellTop, rx + rw, cellTop + sym, 0xFF000000 | o.color);
                g.fill(rx, cellTop + sym - 2, rx + rw, cellTop + sym, 0x66000000);
                tex(g, GuiTextures.icon(o), rx + rw / 2f - sym / 2f, yc - sym / 2f, sym, sym);
            }
            g.disableScissor();
        }

        // Все символы разные -> стрелка бегает по барабанам по горизонтали и замирает на нужном
        if (m > 1 && t >= SLOT_STOP[2]) {
            float tau = Mth.clamp((t - ARROW_START) / ARROW_DUR, 0f, 1f);
            float dTotal = 8f + slotResultReel;               // 4 полных пробега + путь до нужного барабана
            float d = dTotal * easeOut(tau, 3f);
            float tri = d % 4f;
            float u = tri <= 2f ? tri : 4f - tri;             // 0..2: позиция между барабанами
            float c0 = left + GuiLayout.SLOT_REEL_X[0] + rw / 2f;
            float c2 = left + GuiLayout.SLOT_REEL_X[2] + rw / 2f;
            float ax = c0 + (c2 - c0) * (u / 2f);
            float ay = ry + rh + GuiLayout.SLOT_ARROW_GAP;
            if (tau > 0f && tau < 1f) soundArrow((int) Math.floor(d) + 1000);
            tex(g, GuiTextures.SLOT_ARROW, ax - GuiLayout.SLOT_ARROW_W / 2f, ay, GuiLayout.SLOT_ARROW_W, GuiLayout.SLOT_ARROW_H);
            if (tau >= 1f) { // выбранный барабан обводим
                int rx = left + GuiLayout.SLOT_REEL_X[slotResultReel];
                g.renderOutline(rx - 1, ry + sym * (GuiLayout.SLOT_ROWS / 2) - 1, rw + 2, sym + 2, 0xFFFFFFFF);
            }
        }
    }
}
