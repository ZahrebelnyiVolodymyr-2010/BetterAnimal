package com.lotoi.betteranimal.core.client;

import com.lotoi.betteranimal.core.AnimalNetwork;
import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;

public class AnimalInspectScreen extends Screen {
    private final BetterRabbitEntity rabbit;
    private EditBox nameBox;

    private final int panelWidth = 196;
    private final int panelHeight = 144;

    public AnimalInspectScreen(BetterRabbitEntity rabbit) {
        super(Component.literal("Карточка"));
        this.rabbit = rabbit;
    }

    public static void open(BetterRabbitEntity rabbit) {
        Minecraft.getInstance().setScreen(new AnimalInspectScreen(rabbit));
    }

    @Override
    protected void init() {
        int left = (this.width - this.panelWidth) / 2;
        int top = (this.height - this.panelHeight) / 2;

        this.nameBox = new EditBox(this.font, left + 76, top + 12, 82, 16, Component.literal("Имя"));
        this.nameBox.setMaxLength(20);
        if (this.rabbit.hasCustomName()) {
            this.nameBox.setValue(this.rabbit.getCustomName().getString());
        }
        this.nameBox.setHint(Component.literal("Имя..."));
        this.addRenderableWidget(this.nameBox);

        this.addRenderableWidget(Button.builder(Component.literal("OK"), btn -> {
            AnimalNetwork.INSTANCE.sendToServer(
                    new AnimalNetwork.RenameAnimalPacket(this.rabbit.getId(), this.nameBox.getValue())
            );
        }).bounds(left + 161, top + 11, 24, 18).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);
        int left = (this.width - this.panelWidth) / 2;
        int top = (this.height - this.panelHeight) / 2;

        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xFFC6C6C6);
        graphics.fill(left, top, left + panelWidth - 1, top + 2, 0xFFFFFFFF);
        graphics.fill(left, top, left + 2, top + panelHeight - 1, 0xFFFFFFFF);
        graphics.fill(left + 1, top + panelHeight - 2, left + panelWidth, top + panelHeight, 0xFF555555);
        graphics.fill(left + panelWidth - 2, top + 1, left + panelWidth, top + panelHeight, 0xFF555555);
        graphics.renderOutline(left - 1, top - 1, panelWidth + 2, panelHeight + 2, 0xFF000000);

        int boxLeft = left + 10;
        int boxTop = top + 10;
        int boxRight = left + 68;
        int boxBottom = top + 84;
        graphics.fill(boxLeft, boxTop, boxRight, boxBottom, 0xFF000000);
        graphics.fill(boxLeft - 1, boxTop - 1, boxRight, boxTop, 0xFF373737);
        graphics.fill(boxLeft - 1, boxTop - 1, boxLeft, boxBottom, 0xFF373737);
        graphics.fill(boxLeft, boxBottom, boxRight + 1, boxBottom + 1, 0xFFFFFFFF);
        graphics.fill(boxRight, boxTop, boxRight + 1, boxBottom + 1, 0xFFFFFFFF);

        InventoryScreen.renderEntityInInventoryFollowsMouse(
                graphics,
                boxLeft + 29,
                boxBottom - 10,
                34,
                (float)(boxLeft + 29) - mouseX,
                (float)(boxBottom - 35) - mouseY,
                this.rabbit
        );

        String hpText = String.format("HP: %.0f/%.0f", this.rabbit.getHealth(), this.rabbit.getMaxHealth());
        graphics.drawCenteredString(this.font, hpText, boxLeft + 29, boxBottom + 6, 0xFFD93838);

        int barX = left + 76;
        int barW = 109;
        int barH = 11;

        int foodY = top + 40;
        graphics.drawString(this.font, "Еда", barX, foodY - 10, 0xFF404040, false);
        graphics.fill(barX, foodY, barX + barW, foodY + barH, 0xFF373737);
        int foodFill = (int) ((this.rabbit.getHunger() / 100.0f) * (barW - 2));
        graphics.fill(barX + 1, foodY + 1, barX + 1 + foodFill, foodY + barH - 1, 0xFFE08A2B);

        int waterY = top + 68;
        graphics.drawString(this.font, "Вода", barX, waterY - 10, 0xFF404040, false);
        graphics.fill(barX, waterY, barX + barW, waterY + barH, 0xFF373737);
        int waterFill = (int) ((this.rabbit.getThirst() / 100.0f) * (barW - 2));
        graphics.fill(barX + 1, waterY + 1, barX + 1 + waterFill, waterY + barH - 1, 0xFF348CE8);

        graphics.fill(left + 10, top + 102, left + panelWidth - 10, top + 103, 0xFF8B8B8B);

        int totalSeconds = this.rabbit.getAgeSeconds();
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        String ageText = String.format("Возраст: %d ч. %d мин.", hours, minutes);
        graphics.drawString(this.font, ageText, left + 12, top + 109, 0xFF3F3F3F, false);

             String genderText = "Пол: " + (this.rabbit.getGender().getId().equals("male") ? "Самец" : "Самка");
        graphics.drawString(this.font, genderText, left + 12, top + 123, 0xFF3F3F3F, false);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
package com.lotoi.betteranimal.core.client;

import com.lotoi.betteranimal.rabbit.BetterRabbitEntity;
import com.lotoi.betteranimal.rabbit.block.RabbitNestBlockEntity;
import com.lotoi.betteranimal.rabbit.client.RabbitNestScreen;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ClientHooks {
    public static void openInspectScreen(BetterRabbitEntity rabbit) {
        AnimalInspectScreen.open(rabbit);
    }

    public static void openNestScreen(RabbitNestBlockEntity nest) {
        RabbitNestScreen.open(nest);
    }
}

