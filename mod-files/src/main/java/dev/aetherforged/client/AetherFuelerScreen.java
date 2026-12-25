package dev.aetherforged.client;

import dev.aetherforged.menu.AetherFuelerMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class AetherFuelerScreen extends AbstractContainerScreen<AetherFuelerMenu> {
    private static final int BAR_X = 128;
    private static final int BAR_Y = 18;
    private static final int BAR_W = 18;
    private static final int BAR_H = 50;

    private final SideConfigOverlay sideConfigOverlay = new SideConfigOverlay();

    public AetherFuelerScreen(AetherFuelerMenu menu, Inventory inv, Component title) {
        super(menu, inv, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
        this.inventoryLabelY = this.imageHeight - 94;
    }

    @Override
    protected void renderBg(GuiGraphics gui, float partialTick, int mouseX, int mouseY) {
        int x = this.leftPos;
        int y = this.topPos;

        gui.fill(x, y, x + imageWidth, y + imageHeight, 0xFF1F222C);
        gui.fill(x + 2, y + 2, x + imageWidth - 2, y + imageHeight - 2, 0xFF343848);
        gui.fill(x + 1, y + 1, x + imageWidth - 1, y + 2, 0xFF5D647D);
        gui.fill(x + 1, y + 1, x + 2, y + imageHeight - 1, 0xFF5D647D);

        drawSlot(gui, x + 55, y + 34);

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                drawSlot(gui, x + 7 + col * 18, y + 83 + row * 18);
            }
        }
        for (int col = 0; col < 9; col++) {
            drawSlot(gui, x + 7 + col * 18, y + 141);
        }

        int progX = x + 82;
        int progY = y + 39;
        int progW = 36;
        int progH = 8;
        gui.fill(progX - 1, progY - 1, progX + progW + 1, progY + progH + 1, 0xFF191B23);
        gui.fill(progX, progY, progX + progW, progY + progH, 0xFF232836);
        int burn = this.menu.getBurnTime();
        int maxBurn = Math.max(1, this.menu.getMaxBurnTime());
        if (burn > 0) {
            int filled = (int) Math.ceil((double) burn / maxBurn * progW);
            gui.fill(progX, progY, progX + filled, progY + progH, 0xFF48C8E8);
            gui.fill(progX, progY, progX + filled, progY + 2, 0xFFA5F4FF);
        }

        int bx = x + BAR_X;
        int by = y + BAR_Y;
        gui.fill(bx - 1, by - 1, bx + BAR_W + 1, by + BAR_H + 1, 0xFF14161D);
        gui.fill(bx, by, bx + BAR_W, by + BAR_H, 0xFF1E2A38);
        int energy = this.menu.getEnergy();
        int maxEnergy = Math.max(1, this.menu.getMaxEnergy());
        int fillH = (int) Math.round((double) energy / maxEnergy * BAR_H);
        if (fillH > 0) {
            gui.fill(bx, by + BAR_H - fillH, bx + BAR_W, by + BAR_H, 0xFF39BFE3);
            gui.fill(bx + 2, by + BAR_H - fillH, bx + 5, by + BAR_H, 0xFFA5F4FF);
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

    @Override
    protected void renderLabels(GuiGraphics gui, int mouseX, int mouseY) {
        gui.drawString(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFFD9F7FF, false);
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
