package com.example.emotemod.client;

/**
 * РАЗМЕТКА анимаций. Все числа - ЛОГИЧЕСКИЕ GUI-единицы, а не пиксели файла:
 * картинка может быть любого разрешения (x2, x4...), главное - то же соотношение сторон.
 * Меняй числа здесь, если нарисуешь фоны с другой раскладкой. Подробности: PLACEHOLDERS_RU.md.
 */
public final class GuiLayout {
    private GuiLayout() { }

    // ---- ВСЕ ФОНЫ В ОДНОМ ФАЙЛЕ: textures/gui/backgrounds.png ----
    public static final int ATLAS_W = 560, ATLAS_H = 432;   // логический размер всей картинки

    // регион "рулетка-кейс": задник
    public static final int CASE_BG_U = 0, CASE_BG_V = 0, CASE_BG_W = 520, CASE_BG_H = 176;
    // регион "колесо": задник
    public static final int WHEEL_BG_U = 0, WHEEL_BG_V = 176, WHEEL_BG_W = 256, WHEEL_BG_H = 256;
    // регион "слот-машина": задник
    public static final int SLOT_BG_U = 264, SLOT_BG_V = 176, SLOT_BG_W = 256, SLOT_BG_H = 224;
    // мелкие детали
    public static final int POINTER_U = 528, POINTER_V = 0, POINTER_W = 32, POINTER_H = 40;   // указатель колеса, остриё ВНИЗ
    public static final int HUB_U = 528, HUB_V = 48, WHEEL_HUB = 32;                          // втулка колеса
    public static final int MARKER_U = 528, MARKER_V = 88, MARKER_W = 24, MARKER_H = 40;      // метка рулетки, остриё ВВЕРХ

    // ---- иконка исхода: textures/gui/outcome/<nothing|sound|emote|death|jaba|piano>.png (квадрат, прозрачный фон) ----

    // ---- колесо фортуны ----
    public static final int WHEEL_RADIUS = 100;                   // радиус области секторов (от центра задника)
    public static final int POINTER_OVERLAP = 8;                  // насколько остриё заходит на колесо
    public static final int WHEEL_ICON_MAX = 30, WHEEL_ICON_MIN = 14;

    // ---- рулетка-кейс ----
    public static final int CASE_VIEW_X = 10, CASE_VIEW_Y = 32;   // окно прокрутки внутри региона
    public static final int CASE_VIEW_W = 500, CASE_VIEW_H = 96;
    public static final int CASE_W = 106, CASE_H = 80;            // спрайт кейса (файлы 258x194)
    public static final int CASE_GAP = 6;
    public static final int CASE_ICON_SIZE = 40;                  // иконка исхода поверх кейса
    public static final int CASE_ICON_DY = 6;                     // смещение иконки вниз от центра кейса
    public static final int MARKER_OVERLAP = 8;                   // насколько метка заходит в окно снизу

    // ---- слот-машина ----
    public static final int[] SLOT_REEL_X = {32, 100, 168};       // левый край окна барабана внутри региона
    public static final int SLOT_REEL_Y = 40;                     // верх окон
    public static final int SLOT_REEL_W = 56;                     // ширина окна
    public static final int SLOT_SYMBOL = 48;                     // высота ячейки; иконка 48x48 по центру
    public static final int SLOT_ROWS = 3;                        // видимых рядов (высота окна = 3 * 48)
    public static final int SLOT_ARROW_W = 24, SLOT_ARROW_H = 24; // textures/gui/slot_arrow.png (отдельный файл)
    public static final int SLOT_ARROW_GAP = 2;                   // зазор между низом окон и стрелкой
}
