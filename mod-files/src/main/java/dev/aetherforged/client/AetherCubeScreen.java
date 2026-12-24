package dev.aetherforged.client;

import dev.aetherforged.menu.AetherCubeMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AetherCubeScreen extends AbstractContainerScreen<AetherCubeMenu> {
    private static final int BAR_X = 14;
    private static final int BAR_Y = 38;
    private static final int BAR_W = 148;
    private static final int BAR_H = 18;

    private final SideConfigOverlay sideConfigOverlay = new SideConfigOverlay();

    public AetherCubeScreen(AetherCubeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 82;
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        // Clean compact dark-slate panel
        gui.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1F222C);
        gui.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF343848);
        gui.fill(x + 1, y + 1, x + imageWidth - 1, y + 2, 0xFF5D647D);
        gui.fill(x + 1, y + 1, x + 2, y + imageHeight - 1, 0xFF5D647D);

        // Horizontal FE bar frame
        int bx = x + BAR_X;
        int by = y + BAR_Y;
        gui.fill(bx - 1, by - 1, bx + BAR_W + 1, by + BAR_H + 1, 0xFF14161D);
        gui.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF1D2230);

        int energy = this.menu.getEnergy();
        int maxEnergy = this.menu.getMaxEnergy();
        int fillW = (int) Math.round((double) energy / maxEnergy * BAR_W);
        int tier = this.menu.getTier();

        if (fillW > 0) {
            if (tier == 1) {
                // Tier 1: first gradient color (cyan/blue)
                gui.fill(bx, by, bx + fillW, by + BAR_H, 0xFF48C8E8);
                gui.fill(bx, by + 2, bx + fillW, by + 5, 0xFFA5F4FF);
            } else if (tier == 3) {
                // Tier 3: last gradient color (amethyst/purple)
                gui.fill(bx, by, bx + fillW, by + BAR_H, 0xFF8C5CE6);
                gui.fill(bx, by + 2, bx + fillW, by + 5, 0xFFD8B8FF);
            } else {
                // Tier 2: full blue-to-purple gradient across the horizontal bar
                for (int px = 0; px < fillW; px++) {
                    float t = (float) px / Math.max(1, BAR_W - 1);
                    int r = (int) (0x48 + (0x9C - 0x48) * t);
                    int g = (int) (0xC8 + (0x6A - 0xC8) * t);
                    int b = (int) (0xE8 + (0xDE - 0xE8) * t);
                    int color = 0xFF000000 | (r << 16) | (g << 8) | b;
                    gui.fill(bx + px, by, bx + px + 1, by + BAR_H, color);

                    int hr = Math.min(255, r + 55);
                    int hg = Math.min(255, g + 45);
                    int hb = Math.min(255, b + 30);
                    int hi = 0xFF000000 | (hr << 16) | (hg << 8) | hb;
                    gui.fill(bx + px, by + 2, bx + px + 1, by + 5, hi);
                }
            }
        }

        sideConfigOverlay.render(
                gui, this.font, this.leftPos, this.topPos, this.imageWidth,
                this.menu.getFacing(), this.menu::getSideMode, mouseX, mouseY
        );
    }

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        int titleColor = switch (this.menu.getTier()) {
            case 2 -> 0xFFE3D8FF;
            case 3 -> 0xFFD8B8FF;
            default -> 0xFFA5F4FF;
        };
        gui.drawString(this.font, this.title, this.titleLabelX, 10, titleColor, false);

        int energy = this.menu.getEnergy();
        int maxEnergy = this.menu.getMaxEnergy();
        int percent = (int) Math.round((double) energy / maxEnergy * 100.0);
        String readout = String.format("%,d / %,d FE (%d%%)", energy, maxEnergy, percent);
        int textX = (this.imageWidth - this.font.width(readout)) / 2;
        gui.drawString(this.font, readout, textX, 62, 0xFFE8EEF8, false);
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
        if (!sideConfigOverlay.renderTooltip(
                gui, this.font, this.leftPos, this.topPos, this.imageWidth,
                this.menu.getFacing(), this.menu::getSideMode, mouseX, mouseY)) {
            this.renderTooltip(gui, mouseX, mouseY);
        }
    }
}
