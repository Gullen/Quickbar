package uk.co.gullen.quickbar;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

import java.math.BigDecimal;
import java.util.List;

/** A non-pausing, world-visible search screen; no full-screen dimmer or blur. */
final class QuickbarScreen extends Screen {
    private static final int BACK = 0xC817202A;
    private static final int EDGE = 0xE63B4C5C;
    private static final int SELECT = 0x80314D4B;
    private static final int ACCENT = 0xFF81DFBD;
    private static final int TEXT = 0xFFF0F3F5;
    private static final int MUTED = 0xFFAAB9C4;
    private static final int ERROR = 0xFFFFA29B;
    private static final int ITEM_HEIGHT = 25;
    private static final int HISTORY_HEIGHT = 15;
    private int left, barY, panelWidth, visibleItems, visibleHistory;
    private EditBox input;
    private ItemSearch search;
    private List<ItemSearch.Entry> matches = List.of();
    private List<History.Entry> history = List.of();
    private BigDecimal answer;
    private String error, notice;
    private boolean math;
    private int selected, first, historyCursor = -1;
    private String draft = "";
    private boolean recalling;

    QuickbarScreen() {
        super(Component.literal("Quickbar"));
    }

    @Override
    protected void init() {
        String previous = input == null ? "" : input.getValue();
        panelWidth = QuickbarLayout.panelWidth(width);
        left = (width - panelWidth) / 2;
        barY = Math.min((int)(height * 0.72), height - 72);
        barY = Math.max(30, barY);
        visibleItems = Math.max(1, Math.min(5, (barY - 12) / ITEM_HEIGHT));
        visibleHistory = Math.max(0, Math.min(3, (barY - 16) / HISTORY_HEIGHT));
        history = History.entries();

        input = new EditBox(font, left + 13, barY + 5, panelWidth - 43, 16,
                Component.literal("Calculation or item search"));
        input.setBordered(false);
        input.setMaxLength(Calculator.LIMIT);
        input.setTextColor(TEXT);
        input.setHint(Component.literal("Calculate or find an item...").withColor(MUTED & 0xFFFFFF));
        input.setResponder(this::changed);
        addRenderableWidget(input);
        setInitialFocus(input);
        input.setValue(previous);
        changed(previous);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        // Deliberately transparent: the world and hotbar remain visible.
    }

    private void changed(String value) {
        if (!recalling) historyCursor = -1;
        notice = null;
        answer = null;
        error = null;
        matches = List.of();
        selected = first = 0;
        math = Calculator.looksLikeMath(value);
        if (value.isBlank()) return;
        if (math) {
            try {
                answer = Calculator.evaluate(value, History.ans());
            } catch (IllegalArgumentException | ArithmeticException ex) {
                error = ex.getMessage() == null ? "Invalid calculation" : ex.getMessage();
            }
        } else {
            if (search == null) search = new ItemSearch();
            matches = search.search(value);
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float delta) {
        // Draw the compact dock and contextual panel before the edit widget.
        int right = left + panelWidth;
        if (!matches.isEmpty()) {
            int count = Math.min(visibleItems, matches.size() - first);
            int top = barY - count * ITEM_HEIGHT - 5;
            box(g, left, top, right, barY - 3);
            for (int row = 0; row < count; row++) {
                int i = first + row;
                int y = top + 1 + row * ITEM_HEIGHT;
                var entry = matches.get(i);
                boolean hover = mouseX >= left && mouseX < right && mouseY >= y && mouseY < y + ITEM_HEIGHT;
                if (i == selected || hover) {
                    g.fill(left + 1, y, right - 1, y + ITEM_HEIGHT, SELECT);
                    if (i == selected) g.fill(left + 1, y, left + 3, y + ITEM_HEIGHT, ACCENT);
                }
                g.renderItem(entry.stack(), left + 8, y + 4);
                int useX = right - 42;
                g.drawString(font, fit(entry.name(), panelWidth - 80), left + 31, y + 3, TEXT, false);
                g.drawString(font, fit(entry.id(), panelWidth - 80), left + 31, y + 13, MUTED, false);
                action(g, useX, y + 4, right - 6, y + 20, "Uses", mouseX, mouseY);
            }
        } else if (math && !input.getValue().isBlank()) {
            int y = barY - 24;
            box(g, left, y, right, barY - 3);
            String value = answer != null ? "= " + Calculator.format(answer) : error;
            int reserve = answer == null ? 24 : 99;
            g.drawString(font, fit(value == null ? "" : value, panelWidth - reserve), left + 12, y + 6,
                    answer != null ? ACCENT : ERROR, false);
            if (answer != null) {
                action(g, right - 82, y + 3, right - 44, y + 18, "Copy", mouseX, mouseY);
                action(g, right - 40, y + 3, right - 6, y + 18, "Save", mouseX, mouseY);
            }
        } else if (input.getValue().isBlank() && !history.isEmpty() && visibleHistory > 0) {
            int count = Math.min(visibleHistory, history.size());
            int top = barY - count * HISTORY_HEIGHT - 16;
            box(g, left, top, right, barY - 3);
            g.drawString(font, "Recent calculations", left + 10, top + 4, MUTED, false);
            for (int i = 0; i < count; i++) {
                int y = top + 14 + i * HISTORY_HEIGHT;
                History.Entry entry = history.get(QuickbarLayout.historyIndex(count, i));
                if (mouseX >= left && mouseX < right && mouseY >= y && mouseY < y + HISTORY_HEIGHT) {
                    g.fill(left + 1, y - 1, right - 1, y + HISTORY_HEIGHT - 1, SELECT);
                }
                String result = "= " + entry.result();
                String fitted = fit(result, Math.max(20, panelWidth / 2));
                int resultX = right - 10 - font.width(fitted);
                g.drawString(font, fit(entry.expression(), Math.max(0, resultX - left - 18)), left + 10, y, TEXT, false);
                g.drawString(font, fitted, resultX, y, ACCENT, false);
            }
        }

        box(g, left, barY, right, barY + 24);
        g.fill(left + 1, barY + 1, left + 3, barY + 23, ACCENT);
        super.render(g, mouseX, mouseY, delta);
        action(g, right - 23, barY + 4, right - 6, barY + 20, "×", mouseX, mouseY);

        String hint;
        int color = MUTED;
        if (notice != null) { hint = notice; color = ACCENT; }
        else if (math) hint = "Enter to save  ·  Esc to close";
        else if (!matches.isEmpty()) hint = "Click an item for recipes  ·  " + matches.size() + (matches.size() == 50 ? "+" : "") + " matches";
        else if (!input.getValue().isBlank()) { hint = "No matching items"; color = ERROR; }
        else hint = "Calculate or find an item  ·  Esc to close";
        String fitted = fit(hint, panelWidth - 12);
        int hintWidth = font.width(fitted);
        int hintX = left + (panelWidth - hintWidth) / 2;
        g.fill(hintX - 4, barY + 27, hintX + hintWidth + 4, barY + 39, 0xC018212B);
        g.drawString(font, fitted, hintX, barY + 29, color, false);
    }

    private void box(GuiGraphics g, int x1, int y1, int x2, int y2) {
        // Draw only the border around the interior, never an opaque backing
        // beneath it. This allows the world to show through the panel.
        g.fill(x1, y1, x2, y1 + 1, EDGE);
        g.fill(x1, y2 - 1, x2, y2, EDGE);
        g.fill(x1, y1 + 1, x1 + 1, y2 - 1, EDGE);
        g.fill(x2 - 1, y1 + 1, x2, y2 - 1, EDGE);
        g.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, BACK);
    }

    private void action(GuiGraphics g, int x1, int y1, int x2, int y2, String label, int mouseX, int mouseY) {
        boolean hover = mouseX >= x1 && mouseX < x2 && mouseY >= y1 && mouseY < y2;
        g.fill(x1, y1, x2, y2, hover ? 0xD044706A : 0xB82D4146);
        g.drawString(font, label, x1 + (x2 - x1 - font.width(label)) / 2,
                y1 + (y2 - y1 - font.lineHeight) / 2, hover ? TEXT : ACCENT, false);
    }

    private String fit(String text, int maxWidth) {
        if (maxWidth <= 0) return "";
        if (font.width(text) <= maxWidth) return text;
        return font.plainSubstrByWidth(text, Math.max(0, maxWidth - font.width("…"))) + "…";
    }

    private void moveSelection(int direction) {
        selected = Math.floorMod(selected + direction, matches.size());
        if (selected < first) first = selected;
        if (selected >= first + visibleItems) first = selected - visibleItems + 1;
    }

    private void recall(int direction) {
        history = History.entries();
        if (history.isEmpty()) return;
        if (historyCursor == -1) draft = input.getValue();
        int next = Math.clamp(historyCursor + direction, -1, history.size() - 1);
        recalling = true;
        try {
            historyCursor = next;
            input.setValue(next < 0 ? draft : history.get(next).expression());
            input.moveCursorToEnd(false);
        } finally { recalling = false; }
    }

    private void submit(boolean shift) {
        if (math) {
            if (answer == null) return;
            String result = Calculator.format(answer);
            History.add(input.getValue().strip(), answer);
            history = History.entries();
            if (shift) {
                input.setValue("");
                notice = "Saved: " + result;
            } else onClose();
        } else if (!matches.isEmpty()) {
            notice = RecipeLauncher.open(matches.get(selected).stack(), shift);
        }
    }

    @Override
    public boolean keyPressed(int key, int scanCode, int modifiers) {
        if (key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) {
            submit(hasShiftDown());
            return true;
        }
        if (key == GLFW.GLFW_KEY_UP || key == GLFW.GLFW_KEY_DOWN) {
            if (!matches.isEmpty()) moveSelection(key == GLFW.GLFW_KEY_UP ? -1 : 1);
            else if (math || input.getValue().isBlank()) recall(key == GLFW.GLFW_KEY_UP ? 1 : -1);
            return true;
        }
        if (key == GLFW.GLFW_KEY_C && hasControlDown() && hasShiftDown()) {
            BigDecimal value = answer != null ? answer : input.getValue().isBlank() ? History.ans() : null;
            if (value != null && minecraft != null) {
                minecraft.keyboardHandler.setClipboard(Calculator.format(value));
                notice = "Answer copied";
            }
            return true;
        }
        return super.keyPressed(key, scanCode, modifiers);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (mouseX >= left && mouseX < left + panelWidth) {
            int right = left + panelWidth;
            if (button == 0 && mouseX >= right - 23 && mouseX < right - 6
                    && mouseY >= barY + 4 && mouseY < barY + 20) {
                onClose();
                return true;
            }
            if (button == 0 && answer != null && mouseY >= barY - 21 && mouseY < barY - 6) {
                if (mouseX >= right - 82 && mouseX < right - 44 && minecraft != null) {
                    minecraft.keyboardHandler.setClipboard(Calculator.format(answer));
                    notice = "Answer copied";
                    return true;
                }
                if (mouseX >= right - 40 && mouseX < right - 6) {
                    submit(true);
                    return true;
                }
            }
            if (!matches.isEmpty()) {
                int count = Math.min(visibleItems, matches.size() - first);
                int top = barY - count * ITEM_HEIGHT - 4;
                if (mouseY >= top && mouseY < top + count * ITEM_HEIGHT && (button == 0 || button == 1)) {
                    selected = first + (int)((mouseY - top) / ITEM_HEIGHT);
                    double rowY = mouseY - top - (selected - first) * ITEM_HEIGHT;
                    boolean usesButton = mouseX >= right - 42 && mouseX < right - 6
                            && rowY >= 4 && rowY < 20;
                    submit(button == 1 || hasShiftDown() || usesButton);
                    return true;
                }
            } else if (input.getValue().isBlank() && !history.isEmpty() && button == 0) {
                int count = Math.min(visibleHistory, history.size());
                int start = barY - count * HISTORY_HEIGHT - 2;
                int index = QuickbarLayout.historyIndexAt(mouseY - start, count, HISTORY_HEIGHT);
                if (index >= 0) {
                    input.setValue(history.get(index).expression());
                    input.moveCursorToEnd(false);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (!matches.isEmpty() && scrollY != 0) {
            moveSelection(scrollY > 0 ? -1 : 1);
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }
}
