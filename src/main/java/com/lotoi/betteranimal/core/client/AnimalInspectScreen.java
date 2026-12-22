package com.lotoi.betteranimal.core.client;

import com.lotoi.betteranimal.core.AnimalNetwork;
import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class AnimalInspectScreen extends Screen {
    private final BetterRabbitEntity rabbit;
    private EditBox nameBox;

    private final int panelWidth = 220;
    private final int panelHeight = 195;

    public AnimalInspectScreen(BetterRabbitEntity rabbit) {
        super(Component.literal("Карточка животного"));
        this.rabbit = rabbit;
    }

    public static void open(BetterRabbitEntity rabbit) {
        Minecraft.getInstance().setScreen(new AnimalInspectScreen(rabbit));
    }

    @Override
    protected void init() {
        int left = (this.width - this.panelWidth) / 2;
        int top = (this.height - this.panelHeight) / 2;

        this.nameBox = new EditBox(this.font, left + 12, top + 24, 130, 18, Component.literal("Имя"));
        this.nameBox.setMaxLength(24);
        if (this.rabbit.hasCustomName()) {
            this.nameBox.setValue(this.rabbit.getCustomName().getString());
        }
        this.nameBox.setHint(Component.literal("Введите имя..."));
        this.addRenderableWidget(this.nameBox);

        this.addRenderableWidget(Button.builder(Component.literal("Сохранить"), btn -> {
            AnimalNetwork.INSTANCE.sendToServer(
                    new AnimalNetwork.RenameAnimalPacket(this.rabbit.getId(), this.nameBox.getValue())
            );
        }).bounds(left + 146, top + 23, 62, 20).build());

        this.addRenderableWidget(Button.builder(Component.literal("Закрыть"), btn -> this.onClose())
                .bounds(left + (this.panelWidth - 80) / 2, top + this.panelHeight - 26, 80, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int left = (this.width - this.panelWidth) / 2;
        int top = (this.height - this.panelHeight) / 2;

        // Фон карточки
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xE01E1B18);
        graphics.renderOutline(left, top, panelWidth, panelHeight, 0xFFA8896C);

        graphics.drawCenteredString(this.font, this.title, left + panelWidth / 2, top + 8, 0xFFF5D76E);

        int y = top + 52;
        int lineStep = 14;

        String speciesName = switch (this.rabbit.getSpecies()) {
            case GIANT -> "Кролик-великан";
            case EUROPEAN -> "Европейский кролик";
            case HARE -> "Дикий заяц";
        };
        String genderName = this.rabbit.getGender().getId().equals("male") ? "Самец" : "Самка";
        String tempName = switch (this.rabbit.getTemperament()) {
            case DISTRUSTFUL -> "Недоверчивый";
            case TRUSTING -> "Доверчивый";
            case CURIOUS -> "Любопытный";
        };

        int totalSeconds = this.rabbit.getAgeSeconds();
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;

        graphics.drawString(this.font, "Вид: " + speciesName + " (" + genderName + ")", left + 12, y, 0xFFEAEAEA);
        y += lineStep;
        graphics.drawString(this.font, "Характер: " + tempName, left + 12, y, 0xFFCCCCCC);
        y += lineStep;
        graphics.drawString(this.font, String.format("Здоровье: %.1f / %.1f HP", this.rabbit.getHealth(), this.rabbit.getMaxHealth()), left + 12, y, 0xFFFF6B6B);
        y += lineStep;
        graphics.drawString(this.font, "Стадия: " + this.rabbit.getGrowthStageName(), left + 12, y, 0xFF8CE99A);
        y += lineStep;
        graphics.drawString(this.font, String.format("Возраст: %d ч. %d мин.", hours, minutes), left + 12, y, 0xFF74C0FC);
        y += lineStep + 4;

        graphics.drawString(this.font, String.format("Сытость: %.0f%%   Жажда: %.0f%%", this.rabbit.getHunger(), this.rabbit.getThirst()), left + 12, y, 0xFFFFD43B);
        y += lineStep;
        graphics.drawString(this.font, String.format("Стресс: %.0f%%   Привязанность: %.0f%%", this.rabbit.getStress(), this.rabbit.getBonding()), left + 12, y, 0xFFFFA8A8);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
