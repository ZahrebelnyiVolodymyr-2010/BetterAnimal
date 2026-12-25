package com.lotoi.betteranimal.climate.client;

import com.lotoi.betteranimal.climate.ClimateManager;
import com.lotoi.betteranimal.climate.ClimateNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.Map;

public class CalendarScreen extends Screen {
    private int selectedDayOfYear;
    private EditBox noteInput;

    public CalendarScreen() {
        super(Component.literal("Календарь"));
        long ticks = Minecraft.getInstance().level != null ? ClimateManager.getCurrentTicks(Minecraft.getInstance().level) : 0L;
        this.selectedDayOfYear = ClimateManager.getDayOfYear(ticks);
    }

    public static void open() {
        Minecraft.getInstance().setScreen(new CalendarScreen());
    }

    @Override
    protected void init() {
        int panelW = 360;
        int panelH = 228;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        this.noteInput = new EditBox(this.font, left + 12, top + panelH - 26, 250, 18, Component.literal("Заметка"));
        this.noteInput.setMaxLength(50);
        this.noteInput.setHint(Component.literal("Заметка на выбранный день..."));
        String existing = ClimateManager.getClientNotes().getOrDefault(this.selectedDayOfYear, "");
        this.noteInput.setValue(existing);
        this.addRenderableWidget(this.noteInput);

        this.addRenderableWidget(Button.builder(Component.literal("Сохранить"), btn -> {
            ClimateNetwork.INSTANCE.sendToServer(new ClimateNetwork.SetNotePacket(this.selectedDayOfYear, this.noteInput.getValue()));
        }).bounds(left + 268, top + panelH - 27, 80, 20).build());
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        int panelW = 360;
        int panelH = 228;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        int gridX = left + 10;
        int gridY = top + 24;
        int cellW = 86;
        int cellH = 54;

        int dayCounter = 0;
        for (int m = 0; m < 12; m++) {
            int col = m % 4;
            int row = m / 4;
            int mx = gridX + col * cellW;
            int my = gridY + row * cellH;
            int daysInMonth = ClimateManager.MONTH_DAYS[m];

            for (int d = 0; d < daysInMonth; d++) {
                int dCol = d % 7;
                int dRow = d / 7;
                int dx = mx + 3 + dCol * 11;
                int dy = my + 12 + dRow * 8;

                if (mouseX >= dx && mouseX <= dx + 10 && mouseY >= dy && mouseY <= dy + 7) {
                    this.selectedDayOfYear = dayCounter;
                    this.noteInput.setValue(ClimateManager.getClientNotes().getOrDefault(this.selectedDayOfYear, ""));
                    return true;
                }
                dayCounter++;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        long ticks = Minecraft.getInstance().level != null ? ClimateManager.getCurrentTicks(Minecraft.getInstance().level) : 0L;
        int todayDayOfYear = ClimateManager.getDayOfYear(ticks);
        int todayDay = ClimateManager.getDayOfMonth(ticks);
        String todayMonth = ClimateManager.MONTH_NAMES[ClimateManager.getMonthIndex(ticks)];
        int year = ClimateManager.getYear(ticks);
        String season = ClimateManager.getSeasonName(ticks);

        int panelW = 360;
        int panelH = 228;
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        graphics.fill(left, top, left + panelW, top + panelH, 0xFFF4EFE6);
        graphics.renderOutline(left - 1, top - 1, panelW + 2, panelH + 2, 0xFF2B2620);

        String header = String.format("Год %d | Сегодня: %d %s (%s)", year, todayDay, todayMonth, season);
        graphics.drawCenteredString(this.font, header, left + panelW / 2, top + 7, 0xFF222222);

        Map<Integer, String> notes = ClimateManager.getClientNotes();
        int gridX = left + 10;
        int gridY = top + 24;
        int cellW = 86;
        int cellH = 54;

        int dayCounter = 0;
        for (int m = 0; m < 12; m++) {
            int col = m % 4;
            int row = m / 4;
            int mx = gridX + col * cellW;
            int my = gridY + row * cellH;

            graphics.fill(mx, my, mx + cellW - 4, my + cellH - 3, 0xFFE6DEC8);
            graphics.drawString(this.font, ClimateManager.MONTH_NAMES[m], mx + 3, my + 2, 0xFF3A2E20, false);

            int daysInMonth = ClimateManager.MONTH_DAYS[m];
            for (int d = 0; d < daysInMonth; d++) {
                int dCol = d % 7;
                int dRow = d / 7;
                int dx = mx + 3 + dCol * 11;
                int dy = my + 12 + dRow * 8;

                boolean isToday = (dayCounter == todayDayOfYear);
                boolean isSelected = (dayCounter == this.selectedDayOfYear);
                boolean hasNote = notes.containsKey(dayCounter);
                boolean isHoliday = !ClimateManager.getHolidayName(dayCounter).isEmpty();

                int bg = isToday ? 0xFFE53935 : (isSelected ? 0xFF42A5F5 : (hasNote ? 0xFF66BB6A : (isHoliday ? 0xFFFFB300 : 0xFFD2C7AE)));
                graphics.fill(dx, dy, dx + 9, dy + 7, bg);

                if (isToday) {
                    graphics.renderOutline(dx - 1, dy - 1, 11, 9, 0xFFB71C1C);
                }

                dayCounter++;
            }
        }

        String selHoliday = ClimateManager.getHolidayName(this.selectedDayOfYear);
        String selNote = notes.getOrDefault(this.selectedDayOfYear, "");
        String footerInfo = "День #" + (this.selectedDayOfYear + 1)
                + (selHoliday.isEmpty() ? "" : " [" + selHoliday + "]")
                + (selNote.isEmpty() ? "" : " - " + selNote);
        graphics.drawString(this.font, footerInfo, left + 12, top + panelH - 38, 0xFF333333, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
