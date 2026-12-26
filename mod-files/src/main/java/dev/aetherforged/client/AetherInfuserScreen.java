package dev.aetherforged.client;

import dev.aetherforged.menu.AetherInfuserMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AetherInfuserScreen extends AbstractContainerScreen<AetherInfuserMenu> {
    private static final int BAR_X = 16;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 16;
    private static final int BAR_H = 50;

    private final SideConfigOverlay sideConfigOverlay = new SideConfigOverlay();

    public AetherInfuserScreen(AetherInfuserMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Dark-slate machine frame
        gui.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1F222C);
        gui.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF343848);
        gui.fill(x + 1, y + 1, x + imageWidth - 1, y + 2, 0xFF5D647D);
        gui.fill(x + 1, y + 1, x + 2, y + imageHeight - 1, 0xFF5D647D);

        // Input 1 (Vessel - cyan border), Input 2 (Catalyst - purple border), Output (amber border)
        drawColoredSlot(gui, x + 47, y + 34, 0xFF38B6E8);
        drawColoredSlot(gui, x + 71, y + 34, 0xFF9C5CE8);
        drawColoredSlot(gui, x + 127, y + 34, 0xFFE39424);

        // Player inventory & hotbar
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(gui, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlot(gui, x + 7 + col * 18, y + 141);
        }

        // Animated gradient progress bar
        int progX = x + 94;
        int progY = y + 39;
        int progW = 28;
        int progH = 8;
        gui.fill(progX - 1, progY - 1, progX + progW + 1, progY + progH + 1, 0xFF14161D);
        gui.fill(progX, progY, progX + progW, progY + progH, 0xFF232836);
        int progress = this.menu.getProgress();
        int maxProgress = this.menu.getMaxProgress();
        if (progress > 0) {
            int filled = (int) Math.ceil((double) progress / maxProgress * progW);
            for (int px = 0; px < filled; px++) {
                float t = (float) px / Math.max(1, progW - 1);
                int r = (int) (0x38 + (0x9C - 0x38) * t);
                int g = (int) (0xBE + (0x5C - 0xBE) * t);
                int b = (int) (0xE8 + (0xEC - 0xE8) * t);
                int color = 0xFF000000 | (r << 16) | (g << 8) | b;
                gui.fill(progX + px, progY, progX + px + 1, progY + progH, color);
                int hi = 0xFF000000 | (Math.min(255, r + 50) << 16) | (Math.min(255, g + 45) << 8) | Math.min(255, b + 30);
                gui.fill(progX + px, progY, progX + px + 1, progY + 2, hi);
            }
        }

        // Left vertical FE bar with blue-to-purple gradient
        int bx = x + BAR_X;
        int by = y + BAR_Y;
        gui.fill(bx - 1, by - 1, bx + BAR_W + 1, by + BAR_H + 1, 0xFF14161D);
        gui.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF1D2230);
        int energy = this.menu.getEnergy();
        int maxEnergy = this.menu.getMaxEnergy();
        int fillH = (int) Math.round((double) energy / maxEnergy * BAR_H);
        if (fillH > 0) {
            for (int py = 0; py < fillH; py++) {
                float t = (float) py / Math.max(1, BAR_H - 1);
                int r = (int) (0x38 + (0x9C - 0x38) * t);
                int g = (int) (0xBE + (0x5C - 0xBE) * t);
                int b = (int) (0xE8 + (0xEC - 0xE8) * t);
                int color = 0xFF000000 | (r << 16) | (g << 8) | b;
                int rowY = by + BAR_H - 1 - py;
                gui.fill(bx, rowY, bx + BAR_W, rowY + 1, color);
                int hi = 0xFF000000 | (Math.min(255, r + 50) << 16) | (Math.min(255, g + 45) << 8) | Math.min(255, b + 30);
                gui.fill(bx + 2, rowY, bx + 5, rowY + 1, hi);
            }
        }

        sideConfigOverlay.render(
                gui, this.font, this.leftPos, this.topPos, this.imageWidth,
                this.menu.getFacing(), this.menu::getSideMode, this.menu.isAutoEject(), mouseX, mouseY
        );
    }

    private void drawSlot(GuiGraphics gui, int x, int y) {
        gui.fill(x, y, x + 18, y + 18, 0xFF1C1E26);
        gui.fill(x + 1, y + 1, x + 18, y + 18, 0xFF4A4F63);
        gui.fill(x + 1, y + 1, x + 17, y + 17, 0xFF282B38);
    }

    private void drawColoredSlot(GuiGraphics gui, int x, int y, int borderColor) {
        gui.fill(x, y, x + 18, y + 18, borderColor);
        gui.fill(x + 1, y + 1, x + 17, y + 17, 0xFF232633);
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        gui.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFE3D8FF, false);
        gui.drawString(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFFC5CBD8, false);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (sideConfigOverlay.mouseClicked(
                mouseX, mouseY, button,
                this.leftPos, this.topPos, this.imageWidth, this.menu.getBlockPos())) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public void render(GuiGraphics gui, int mouseX, int mouseY, float partialTick) {
        super.render(gui, mouseX, mouseY, partialTick);
        if (sideConfigOverlay.renderTooltip(
                gui, this.font, this.leftPos, this.topPos, this.imageWidth,
                this.menu.getFacing(), this.menu::getSideMode, this.menu.isAutoEject(), mouseX, mouseY)) {
            return;
        }
        this.renderTooltip(gui, mouseX, mouseY);

        int bx = this.leftPos + BAR_X;
        int by = this.topPos + BAR_Y;
        if (mouseX >= bx && mouseX <= bx + BAR_W && mouseY >= by && mouseY <= by + BAR_H) {
            Component text = Component.literal(
                    String.format("%,d / %,d FE", this.menu.getEnergy(), this.menu.getMaxEnergy())
            );
            gui.renderTooltip(this.font, text, mouseX, mouseY);
        }
    }
}
