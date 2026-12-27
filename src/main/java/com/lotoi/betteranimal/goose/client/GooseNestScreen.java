package com.lotoi.betteranimal.goose.client;

import com.lotoi.betteranimal.goose.GooseRegistry;
import com.lotoi.betteranimal.goose.block.GooseNestBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class GooseNestScreen extends Screen {
    private final GooseNestBlockEntity nest;

    public GooseNestScreen(GooseNestBlockEntity nest) {
        super(Component.literal("Гусиное гнездо"));
        this.nest = nest;
    }

    public static void open(GooseNestBlockEntity nest) {
        Minecraft.getInstance().setScreen(new GooseNestScreen(nest));
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(graphics);

        int count = Math.max(1, Math.min(20, this.nest.getEggCount()));
        int cols = 5;
        int rows = (count + cols - 1) / cols;
        int slotStepX = 34;
        int slotStepY = 34;

        int panelW = Math.max(196, cols * slotStepX + 24);
        int panelH = Math.max(96, rows * slotStepY + 46);
        int left = (this.width - panelW) / 2;
        int top = (this.height - panelH) / 2;

        graphics.fill(left, top, left + panelW, top + panelH, 0xFFC6C6C6);
        graphics.fill(left, top, left + panelW - 1, top + 2, 0xFFFFFFFF);
        graphics.fill(left, top, left + 2, top + panelH - 1, 0xFFFFFFFF);
        graphics.fill(left + 1, top + panelH - 2, left + panelW, top + panelH, 0xFF555555);
        graphics.fill(left + panelW - 2, top + 1, left + panelW, top + panelH, 0xFF555555);
        graphics.renderOutline(left - 1, top - 1, panelW + 2, panelH + 2, 0xFF000000);

        String title = this.nest.getEggCount() == 0 ? "Гусиное гнездо (Пусто)" : ("Кладка гусыни (" + this.nest.getEggCount() + "/20 яиц)");
        graphics.drawCenteredString(this.font, title, left + panelW / 2, top + 7, 0xFF3F3F3F);

        int startX = left + (panelW - (cols * slotStepX - 4)) / 2;
        int startY = top + 22;

        for (int i = 0; i < this.nest.getEggCount(); i++) {
            int col = i % cols;
            int row = i / cols;
            int sx = startX + col * slotStepX;
            int sy = startY + row * slotStepY;

            graphics.fill(sx, sy, sx + 30, sy + 22, 0xFF8B8B8B);
            graphics.renderOutline(sx, sy, 30, 22, 0xFF373737);

            boolean alive = this.nest.isEggAlive(i) && !this.nest.isEggRotten(i);
            float warmth = this.nest.getEggWarmth(i);

            if (alive) {
                graphics.renderItem(new ItemStack(GooseRegistry.GOOSE_EGG.get()), sx + 1, sy + 3);
                graphics.drawString(this.font, this.nest.getEggRemainingDays(i) + "д", sx + 16, sy + 7, 0xFFFFFFFF, false);
            } else {
                graphics.renderItem(new ItemStack(Items.BONE_MEAL), sx + 7, sy + 3);
                graphics.drawCenteredString(this.font, "X", sx + 15, sy + 7, 0xFFFF2222);
            }

            int barY = sy + 24;
            graphics.fill(sx, barY, sx + 30, barY + 5, 0xFF373737);
            if (alive && warmth > 0.0f) {
                int fillW = Math.max(1, (int) ((warmth / 100.0f) * 28));
                int color = warmth > 55.0f ? 0xFF3CD03C : (warmth > 28.0f ? 0xFFE5B822 : 0xFFE03030);
                graphics.fill(sx + 1, barY + 1, sx + 1 + fillW, barY + 4, color);
            }
        }

        graphics.drawCenteredString(this.font, "Инкубация 28-34 дня | Число = дней до вылупления", left + panelW / 2, top + panelH - 14, 0xFF4F4F4F);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
