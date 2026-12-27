package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.core.AnimalNetwork;
import com.lotoi.betteranimal.goose.FarmGooseEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class GooseInspectScreen extends Screen {
    private final FarmGooseEntity goose;
    private EditBox nameField;

    public GooseInspectScreen(FarmGooseEntity goose) {
        super(Component.literal("Осмотр гуся"));
        this.goose = goose;
    }

    public static void open(FarmGooseEntity goose) {
        Minecraft.getInstance().setScreen(new GooseInspectScreen(goose));
    }

    @Override
    protected void init() {
        int guiWidth = 264;
        int guiHeight = 166;
        int left = (this.width - guiWidth) / 2;
        int top = (this.height - guiHeight) / 2;

        boolean isMyGoose = Minecraft.getInstance().player != null && this.goose.isImprintedTo(Minecraft.getInstance().player);

        this.nameField = new EditBox(this.font, left + 100, top + 14, 108, 16, Component.literal("Имя"));
        this.nameField.setMaxLength(24);
        this.nameField.setEditable(isMyGoose);
        this.nameField.setValue(this.goose.hasCustomName() ? this.goose.getCustomName().getString() : "");
        if (!isMyGoose) {
            this.nameField.setHint(Component.literal("Нет привязки"));
        }
        this.addRenderableWidget(this.nameField);

        Button saveBtn = Button.builder(Component.literal("OK"), btn -> {
            if (isMyGoose) {
                AnimalNetwork.INSTANCE.sendToServer(new AnimalNetwork.SetAnimalNamePacket(this.goose.getId(), this.nameField.getValue()));
            }
        }).bounds(left + 212, top + 13, 38, 18).build();
        saveBtn.active = isMyGoose;
        this.addRenderableWidget(saveBtn);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int guiWidth = 264;
        int guiHeight = 166;
        int left = (this.width - guiWidth) / 2;
        int top = (this.height - guiHeight) / 2;

        graphics.fill(left, top, left + guiWidth, top + guiHeight, 0xFFC6C6C6);
        graphics.renderOutline(left - 1, top - 1, guiWidth + 2, guiHeight + 2, 0xFF000000);

        graphics.fill(left + 12, top + 14, left + 92, top + 126, 0xFF2B2B2B);
        InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics, left + 52, top + 114, 42,
                (float) (left + 52) - mouseX,
                (float) (top + 60) - mouseY,
                this.goose
        );

        int infoX = left + 100;
        int y = top + 38;
        int line = 14;

        String ownerText = this.goose.hasImprint() ? this.goose.getOwnerName() : "Нет (дикий)";
        graphics.drawString(this.font, "Хозяин: " + ownerText, infoX, y, 0xFF222222, false);
        y += line;
        graphics.drawString(this.font, "Окрас / Пол: " + this.goose.getGooseColor().getDisplayName() + " / " + this.goose.getGooseGender().getDisplayName(), infoX, y, 0xFF222222, false);
        y += line;
        graphics.drawString(this.font, "Стадия: " + this.goose.getStage().getDisplayName(), infoX, y, 0xFF1B5E20, false);
        y += line;
        graphics.drawString(this.font, "Возраст: " + this.goose.getAgeDays() + " / " + this.goose.getMaxLifespanDays() + " дн.", infoX, y, 0xFF222222, false);
        y += line;
        graphics.drawString(this.font, "Прожито: " + this.goose.getFormattedLivedTime(), infoX, y, 0xFF222222, false);
        y += line;
        graphics.drawString(this.font, String.format("HP: %.0f / %.0f", this.goose.getHealth(), this.goose.getMaxHealth()), infoX, y, 0xFFB71C1C, false);
        y += line;
        graphics.drawString(this.font, String.format("Сытость: %.0f%% | Вода: %.0f%%", this.goose.getHunger(), this.goose.getThirst()), infoX, y, 0xFF222222, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
