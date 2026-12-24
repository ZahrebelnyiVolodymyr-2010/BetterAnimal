package com.lotoi.betteranimal.rabbit.client;

import com.lotoi.betteranimal.rabbit.block.RabbitNestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class RabbitNestScreen extends Screen {
    private final RabbitNestBlockEntity nest;

    public RabbitNestScreen(RabbitNestBlockEntity nest) {
        super(Component.literal("Кубло крольчат"));
        this.nest = nest;
    }

    public static void open(RabbitNestBlockEntity nest) {
        Minecraft.getInstance().setScreen(new RabbitNestScreen(nest));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int count = Math.max(1, Math.min(8, this.nest.getKitsCount()));
        int slotStep = 26;
        int panelWidth = Math.max(150, count * slotStep + 24);
        int panelHeight = 82;

        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        // Рамка в стиле инвентаря Minecraft
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xFFC6C6C6);
        graphics.fill(left, top, left + panelWidth - 1, top + 2, 0xFFFFFFFF);
        graphics.fill(left, top, left + 2, top + panelHeight - 1, 0xFFFFFFFF);
        graphics.fill(left + 1, top + panelHeight - 2, left + panelWidth, top + panelHeight, 0xFF555555);
        graphics.fill(left + panelWidth - 2, top + 1, left + panelWidth, top + panelHeight, 0xFF555555);
        graphics.renderOutline(left - 1, top - 1, panelWidth + 2, panelHeight + 2, 0xFF000000);

        graphics.drawCenteredString(this.font, "Кубло (Выход через " + getRemainingTimeText() + ")", left + panelWidth / 2, top + 7, 0xFF3F3F3F);

        int totalSlotsW = count * slotStep - 4;
        int startX = left + (panelWidth - totalSlotsW) / 2;
        int slotY = top + 24;

        for (int i = 0; i < count; i++) {
            int sx = startX + i * slotStep;
            // Слот 22x22
            graphics.fill(sx, slotY, sx + 22, slotY + 22, 0xFF8B8B8B);
            graphics.fill(sx, slotY, sx + 21, slotY + 1, 0xFF373737);
            graphics.fill(sx, slotY, sx + 1, slotY + 21, 0xFF373737);
            graphics.fill(sx + 1, slotY + 21, sx + 22, slotY + 22, 0xFFFFFFFF);
            graphics.fill(sx + 21, slotY + 1, sx + 22, slotY + 22, 0xFFFFFFFF);

            boolean alive = this.nest.isKitAlive(i);
            float hp = this.nest.getKitHealth(i);

            if (alive) {
                graphics.renderItem(new ItemStack(Items.RABBIT), sx + 3, slotY + 3);
            } else {
                graphics.renderItem(new ItemStack(Items.BONE), sx + 3, slotY + 3);
                graphics.drawCenteredString(this.font, "X", sx + 11, slotY + 7, 0xFFFF2222);
            }

            // Шкала тепла/состояния под слотом
            int barY = slotY + 25;
            graphics.fill(sx, barY, sx + 22, barY + 6, 0xFF373737);
            if (alive && hp > 0.0f) {
                int fillW = Math.max(1, (int) ((hp / 100.0f) * 20));
                int color = hp > 55.0f ? 0xFF3CD03C : (hp > 28.0f ? 0xFFE5B822 : 0xFFE03030);
                graphics.fill(sx + 1, barY + 1, sx + 1 + fillW, barY + 5, color);
            }
        }

        graphics.drawCenteredString(this.font, "Зелёный — тепло | Красный — мама далеко", left + panelWidth / 2, top + 64, 0xFF4F4F4F);

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private String getRemainingTimeText() {
        int remTicks = Math.max(0, RabbitNestBlockEntity.MAX_INCUBATION_TICKS - this.nest.getTicksPassed());
        int totalSec = remTicks / 20;
        int min = totalSec / 60;
        int sec = totalSec % 60;
        return String.format("%d:%02d", min, sec);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
