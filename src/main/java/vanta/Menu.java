package vanta;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class Menu extends Screen {
    private static final int ACCENT = 0xFF3DDC84;
    private static final int PANEL = 0xEE17191F;
    private static final int TILE = 0xFF252831;

    private EditBox search;
    private String selectedModule;
    private String selectedCategory = "Movement";

    private int panelLeft;
    private int panelTop;
    private int panelWidth;
    private int panelHeight;

    Menu() {
        super(Component.literal("Vanta"));
    }

    @Override
    protected void init() {
        panelWidth = Math.min(900, width - 28);
        panelHeight = Math.min(570, height - 28);
        panelLeft = (width - panelWidth) / 2;
        panelTop = (height - panelHeight) / 2;

        search = new EditBox(
                font,
                panelLeft + panelWidth - 224,
                panelTop + 18,
                204,
                22,
                Component.literal("Search")
        );
        search.setHint(Component.literal("Search modules"));
        addRenderableWidget(search);
    }

    private List<String> filteredModules() {
        String query = search == null ? "" : search.getValue().toLowerCase(Locale.ROOT);
        List<String> result = new ArrayList<>();
        for (String name : Vanta.CATEGORIES.getOrDefault(selectedCategory, List.of())) {
            if (name.toLowerCase(Locale.ROOT).contains(query)) {
                result.add(name);
            }
        }
        return result;
    }

    @Override
    public void extractRenderState(
            GuiGraphicsExtractor graphics,
            int mouseX,
            int mouseY,
            float partialTick
    ) {
        graphics.fill(0, 0, width, height, 0x99000000);
        graphics.fill(
                panelLeft, panelTop,
                panelLeft + panelWidth, panelTop + panelHeight,
                PANEL
        );
        graphics.fill(
                panelLeft, panelTop,
                panelLeft + panelWidth, panelTop + 3,
                ACCENT
        );

        graphics.text(font, "Vanta", panelLeft + 20, panelTop + 18, 0xFFFFFFFF);
        graphics.text(
                font,
                Vanta.ON.size() + " enabled  |  " + Vanta.MODULES.size() + " modules",
                panelLeft + 20,
                panelTop + 39,
                0xFFA9ADB8
        );

        renderCategoryTabs(graphics, mouseX, mouseY);

        if (selectedModule == null) {
            renderModuleGrid(graphics, mouseX, mouseY);
        } else {
            renderSettings(graphics);
        }

        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
    }

    private void renderCategoryTabs(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        int x = panelLeft + 18;
        int y = panelTop + 60;
        int tabWidth = Math.min(142, (panelWidth - 36) / Math.max(1, Vanta.CATEGORIES.size()));
        for (String category : Vanta.CATEGORIES.keySet()) {
            boolean selected = selectedCategory.equals(category);
            graphics.fill(
                    x, y, x + tabWidth - 6, y + 22,
                    selected ? ACCENT : 0xFF303540
            );
            graphics.centeredText(
                    font,
                    category,
                    x + (tabWidth - 6) / 2,
                    y + 7,
                    selected ? 0xFF07130C : 0xFFFFFFFF
            );
            x += tabWidth;
        }
    }

    private void renderModuleGrid(GuiGraphicsExtractor graphics, int mouseX, int mouseY) {
        List<String> modules = filteredModules();

        int contentLeft = panelLeft + 18;
        int contentTop = panelTop + 91;
        int contentWidth = panelWidth - 36;
        int gap = 10;
        int columns = Math.max(1, Math.min(4, (contentWidth + gap) / 190));
        int cardWidth = (contentWidth - gap * (columns - 1)) / columns;
        int cardHeight = 122;

        for (int index = 0; index < modules.size(); index++) {
            String name = modules.get(index);
            int column = index % columns;
            int row = index / columns;
            int x = contentLeft + column * (cardWidth + gap);
            int y = contentTop + row * (cardHeight + gap);
            boolean enabled = Vanta.ON.contains(name);
            boolean hovered = mouseX >= x && mouseX <= x + cardWidth
                    && mouseY >= y && mouseY <= y + cardHeight;

            graphics.fill(
                    x, y, x + cardWidth, y + cardHeight,
                    hovered ? 0xFF303540 : TILE
            );
            graphics.fill(
                    x, y, x + cardWidth, y + 2,
                    enabled ? ACCENT : 0x35FFFFFF
            );

            graphics.fill(
                    x + 14, y + 14, x + 48, y + 48,
                    enabled ? ACCENT : 0xFF414653
            );
            graphics.centeredText(
                    font,
                    name.substring(0, 1),
                    x + 31,
                    y + 25,
                    enabled ? 0xFF07130C : 0xFFFFFFFF
            );

            graphics.text(font, name, x + 58, y + 18, 0xFFFFFFFF);
            graphics.text(
                    font,
                    enabled ? "Active" : "Inactive",
                    x + 58,
                    y + 34,
                    enabled ? ACCENT : 0xFFA9ADB8
            );

            String description = Vanta.MODULES.get(name);
            int maxDescriptionWidth = cardWidth - 24;
            if (font.width(description) > maxDescriptionWidth) {
                while (!description.isEmpty()
                        && font.width(description + "...") > maxDescriptionWidth) {
                    description = description.substring(0, description.length() - 1);
                }
                description += "...";
            }
            graphics.text(font, description, x + 12, y + 61, 0xFFA9ADB8);

            int buttonY = y + cardHeight - 28;
            int half = (cardWidth - 30) / 2;
            graphics.fill(x + 10, buttonY, x + 10 + half, buttonY + 19, 0xFF353A45);
            graphics.centeredText(
                    font,
                    "Options",
                    x + 10 + half / 2,
                    buttonY + 6,
                    0xFFFFFFFF
            );

            int stateLeft = x + 20 + half;
            int stateColor = enabled ? ACCENT : 0xFFFF5D6C;
            graphics.fill(stateLeft, buttonY, x + cardWidth - 10, buttonY + 19, stateColor);
            graphics.centeredText(
                    font,
                    enabled ? "Enabled" : "Disabled",
                    (stateLeft + x + cardWidth - 10) / 2,
                    buttonY + 6,
                    enabled ? 0xFF07130C : 0xFF2B0509
            );
        }

        if (modules.isEmpty()) {
            graphics.centeredText(
                    font,
                    "No modules match your search.",
                    panelLeft + panelWidth / 2,
                    panelTop + 130,
                    0xFFA9ADB8
            );
        }
    }

    private void renderSettings(GuiGraphicsExtractor graphics) {
        String name = selectedModule;
        int left = panelLeft + 24;
        int top = panelTop + 94;

        graphics.fill(left, top, left + 72, top + 24, 0xFF353A45);
        graphics.centeredText(font, "Back", left + 36, top + 7, 0xFFFFFFFF);

        graphics.text(font, name, left, top + 48, 0xFFFFFFFF);
        graphics.text(font, Vanta.MODULES.get(name), left, top + 70, 0xFFA9ADB8);

        int toggleY = top + 108;
        boolean enabled = Vanta.ON.contains(name);
        graphics.fill(
                left, toggleY, left + 112, toggleY + 26,
                enabled ? ACCENT : 0xFFFF5D6C
        );
        graphics.centeredText(
                font,
                enabled ? "Enabled" : "Disabled",
                left + 56,
                toggleY + 9,
                enabled ? 0xFF07130C : 0xFF2B0509
        );

        if ("Zoom".equals(name)) {
            int settingY = toggleY + 56;
            graphics.text(font, "Zoom field of view", left, settingY, 0xFFFFFFFF);
            drawStepper(
                    graphics,
                    left,
                    settingY + 22,
                    Integer.toString(Vanta.zoomFov),
                    "Lower values zoom in further."
            );
        } else if ("Speed".equals(name)) {
            int settingY = toggleY + 56;
            graphics.text(font, "Movement multiplier", left, settingY, 0xFFFFFFFF);
            drawStepper(
                    graphics,
                    left,
                    settingY + 22,
                    String.format(Locale.ROOT, "%.2fx", Vanta.speedMultiplier),
                    "Multiplayer servers can correct client movement."
            );
        } else if ("ESP".equals(name) || "Tracers".equals(name)
                || "Nametags".equals(name)) {
            int settingY = toggleY + 56;
            graphics.text(font, "Entity overlay range", left, settingY, 0xFFFFFFFF);
            drawStepper(
                    graphics,
                    left,
                    settingY + 22,
                    Vanta.espRange + " blocks",
                    "Changes the maximum distance displayed."
            );
        } else if ("NoFall".equals(name)) {
            graphics.text(
                    font,
                    "This resets local fall distance only. The server remains authoritative.",
                    left,
                    toggleY + 58,
                    0xFFFFC857
            );
        } else {
            graphics.text(
                    font,
                    "Module settings are saved automatically.",
                    left,
                    toggleY + 58,
                    0xFFA9ADB8
            );
        }
    }

    private void drawStepper(
            GuiGraphicsExtractor graphics,
            int left,
            int top,
            String value,
            String hint
    ) {
        graphics.fill(left, top, left + 32, top + 26, 0xFF353A45);
        graphics.centeredText(font, "-", left + 16, top + 8, 0xFFFFFFFF);

        graphics.fill(left + 44, top, left + 126, top + 26, 0xFF252831);
        graphics.centeredText(font, value, left + 85, top + 8, 0xFFFFFFFF);

        graphics.fill(left + 138, top, left + 170, top + 26, 0xFF353A45);
        graphics.centeredText(font, "+", left + 154, top + 8, 0xFFFFFFFF);

        graphics.text(font, hint, left, top + 38, 0xFFA9ADB8);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mouseX = event.x();
        double mouseY = event.y();

        if (selectedModule != null) {
            int left = panelLeft + 24;
            int top = panelTop + 94;

            if (inside(mouseX, mouseY, left, top, left + 72, top + 24)) {
                selectedModule = null;
                return true;
            }

            int toggleY = top + 108;
            if (inside(mouseX, mouseY, left, toggleY, left + 112, toggleY + 26)) {
                Vanta.toggle(selectedModule);
                return true;
            }

            int settingY = toggleY + 56;
            if (inside(mouseX, mouseY, left, settingY + 22, left + 32, settingY + 48)) {
                adjustSetting(selectedModule, -1);
                return true;
            }
            if (inside(mouseX, mouseY, left + 138, settingY + 22, left + 170, settingY + 48)) {
                adjustSetting(selectedModule, 1);
                return true;
            }
            return super.mouseClicked(event, doubled);
        }

        int tabWidth = Math.min(142, (panelWidth - 36) / Math.max(1, Vanta.CATEGORIES.size()));
        int tabX = panelLeft + 18;
        int tabY = panelTop + 60;
        for (String category : Vanta.CATEGORIES.keySet()) {
            if (inside(mouseX, mouseY, tabX, tabY, tabX + tabWidth - 6, tabY + 22)) {
                selectedCategory = category;
                return true;
            }
            tabX += tabWidth;
        }

        List<String> modules = filteredModules();
        int contentLeft = panelLeft + 18;
        int contentTop = panelTop + 91;
        int contentWidth = panelWidth - 36;
        int gap = 10;
        int columns = Math.max(1, Math.min(4, (contentWidth + gap) / 190));
        int cardWidth = (contentWidth - gap * (columns - 1)) / columns;
        int cardHeight = 122;

        for (int index = 0; index < modules.size(); index++) {
            String name = modules.get(index);
            int column = index % columns;
            int row = index / columns;
            int x = contentLeft + column * (cardWidth + gap);
            int y = contentTop + row * (cardHeight + gap);
            int buttonY = y + cardHeight - 28;
            int half = (cardWidth - 30) / 2;

            if (inside(mouseX, mouseY, x + 10, buttonY, x + 10 + half, buttonY + 19)) {
                selectedModule = name;
                return true;
            }

            int stateLeft = x + 20 + half;
            if (inside(mouseX, mouseY, stateLeft, buttonY, x + cardWidth - 10, buttonY + 19)) {
                Vanta.toggle(name);
                return true;
            }
        }

        return super.mouseClicked(event, doubled);
    }

    private void adjustSetting(String module, int direction) {
        switch (module) {
            case "Zoom" -> Vanta.setZoomFov(Vanta.zoomFov - direction * 2);
            case "Speed" -> Vanta.setSpeedMultiplier(Vanta.speedMultiplier + direction * 0.05);
            case "ESP", "Tracers", "Nametags" -> Vanta.setEspRange(Vanta.espRange + direction * 4);
            default -> {
            }
        }
    }

    private static boolean inside(
            double mouseX,
            double mouseY,
            int left,
            int top,
            int right,
            int bottom
    ) {
        return mouseX >= left && mouseX <= right && mouseY >= top && mouseY <= bottom;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (Vanta.menuKey.matches(event)) {
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
