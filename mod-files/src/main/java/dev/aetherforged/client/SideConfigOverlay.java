package dev.aetherforged.client;

import dev.aetherforged.network.CycleSideConfigPayload;
import dev.aetherforged.network.ToggleAutoEjectPayload;
import dev.aetherforged.util.SideConfig;
import java.util.List;
import java.util.function.Function;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.neoforged.neoforge.network.PacketDistributor;

public class SideConfigOverlay {
    private static final int TOGGLE_W = 18;
    private static final int TOGGLE_H = 13;
    private static final int PANEL_W = 64;
    private static final int PANEL_H = 90;
    private static final int CELL = 16;
    private static final int GAP = 2;
    private static final int EJECT_W = 52;
    private static final int EJECT_H = 13;

    private boolean open = false;

    private int toggleX(int leftPos, int imageWidth) {
        return leftPos + imageWidth - TOGGLE_W - 6;
    }

    private int toggleY(int topPos) {
        return topPos + 6;
    }

    private int panelX(int leftPos) {
        return leftPos - PANEL_W - 4;
    }

    private int panelY(int topPos) {
        return topPos + 2;
    }

    private int ejectX(int px) {
        return px + 6;
    }

    private int ejectY(int py) {
        return py + 71;
    }

    private int[] cellPos(SideConfig.RelativeSide side, int px, int py) {
        int gx = px + 6;
        int gy = py + 16;
        return switch (side) {
            case TOP -> new int[]{gx + CELL + GAP, gy};
            case LEFT -> new int[]{gx, gy + CELL + GAP};
            case FRONT -> new int[]{gx + CELL + GAP, gy + CELL + GAP};
            case RIGHT -> new int[]{gx + (CELL + GAP) * 2, gy + CELL + GAP};
            case BACK -> new int[]{gx, gy + (CELL + GAP) * 2};
            case BOTTOM -> new int[]{gx + CELL + GAP, gy + (CELL + GAP) * 2};
        };
    }

    public void render(GuiGraphics gui, Font font, int leftPos, int topPos, int imageWidth,
                       Direction facing, Function<Direction, SideConfig.SideMode> modeLookup,
                       boolean autoEject, int mouseX, int mouseY) {
        int tx = toggleX(leftPos, imageWidth);
        int ty = toggleY(topPos);
        boolean hoverToggle = mouseX >= tx && mouseX < tx + TOGGLE_W && mouseY >= ty && mouseY < ty + TOGGLE_H;
        gui.fill(tx, ty, tx + TOGGLE_W, ty + TOGGLE_H, open ? 0xFF2FAAD8 : (hoverToggle ? 0xFF4A5068 : 0xFF262A36));
        gui.fill(tx + 1, ty + 1, tx + TOGGLE_W - 1, ty + TOGGLE_H - 1, open ? 0xFF1F6E94 : 0xFF343848);
        int labelX = tx + (TOGGLE_W - font.width("IO")) / 2;
        gui.drawString(font, "IO", labelX, ty + 3, open ? 0xFFA5F4FF : 0xFFD9F7FF, false);

        if (!open) {
            return;
        }

        int px = panelX(leftPos);
        int py = panelY(topPos);
        gui.fill(px, py, px + PANEL_W, py + PANEL_H, 0xFF1F222C);
        gui.fill(px + 2, py + 2, px + PANEL_W - 2, py + PANEL_H - 2, 0xFF343848);
        gui.fill(px + 1, py + 1, px + PANEL_W - 1, py + 2, 0xFF5D647D);
        gui.fill(px + 1, py + 1, px + 2, py + PANEL_H - 1, 0xFF5D647D);

        String header = "Sides";
        gui.drawString(font, header, px + (PANEL_W - font.width(header)) / 2, py + 5, 0xFFD9F7FF, false);

        for (SideConfig.RelativeSide rel : SideConfig.RelativeSide.values()) {
            int[] xy = cellPos(rel, px, py);
            int cx = xy[0];
            int cy = xy[1];
            Direction worldSide = rel.toWorld(facing);
            SideConfig.SideMode mode = modeLookup.apply(worldSide);
            boolean hovered = mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL;

            gui.fill(cx, cy, cx + CELL, cy + CELL, hovered ? 0xFFFFFFFF : mode.getAccentColor());
            gui.fill(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1, mode.getFillColor());
            String lbl = rel.getShortLabel();
            int lx = cx + (CELL - font.width(lbl)) / 2;
            gui.drawString(font, lbl, lx, cy + 4, 0xFFFFFFFF, true);
        }

        // Auto-Eject toggle button
        int ex = ejectX(px);
        int ey = ejectY(py);
        boolean hoverEject = mouseX >= ex && mouseX < ex + EJECT_W && mouseY >= ey && mouseY < ey + EJECT_H;
        int border = hoverEject ? 0xFFFFFFFF : (autoEject ? 0xFFFFD88A : 0xFF5D647D);
        int fill = autoEject ? 0xFFC27918 : 0xFF2B2F3C;
        gui.fill(ex, ey, ex + EJECT_W, ey + EJECT_H, border);
        gui.fill(ex + 1, ey + 1, ex + EJECT_W - 1, ey + EJECT_H - 1, fill);
        String ejectLabel = autoEject ? "Eject: ON" : "Eject: OFF";
        int elx = ex + (EJECT_W - font.width(ejectLabel)) / 2;
        gui.drawString(font, ejectLabel, elx, ey + 3, autoEject ? 0xFFFFFFFF : 0xFFB0B7C8, false);
    }

    public boolean renderTooltip(GuiGraphics gui, Font font, int leftPos, int topPos, int imageWidth,
                                 Direction facing, Function<Direction, SideConfig.SideMode> modeLookup,
                                 boolean autoEject, int mouseX, int mouseY) {
        int tx = toggleX(leftPos, imageWidth);
        int ty = toggleY(topPos);
        if (mouseX >= tx && mouseX < tx + TOGGLE_W && mouseY >= ty && mouseY < ty + TOGGLE_H) {
            gui.renderTooltip(font, Component.translatable("tooltip.aetherforged.side_config.button"), mouseX, mouseY);
            return true;
        }
        if (!open) {
            return false;
        }
        int px = panelX(leftPos);
        int py = panelY(topPos);
        for (SideConfig.RelativeSide rel : SideConfig.RelativeSide.values()) {
            int[] xy = cellPos(rel, px, py);
            int cx = xy[0];
            int cy = xy[1];
            if (mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL) {
                Direction worldSide = rel.toWorld(facing);
                SideConfig.SideMode mode = modeLookup.apply(worldSide);
                gui.renderComponentTooltip(font, List.of(
                        Component.literal(rel.name() + ": " + mode.getLabel()).withStyle(ChatFormatting.AQUA),
                        Component.translatable("tooltip.aetherforged.side_config.hint").withStyle(ChatFormatting.GRAY)
                ), mouseX, mouseY);
                return true;
            }
        }
        int ex = ejectX(px);
        int ey = ejectY(py);
        if (mouseX >= ex && mouseX < ex + EJECT_W && mouseY >= ey && mouseY < ey + EJECT_H) {
            gui.renderComponentTooltip(font, List.of(
                    Component.literal("Auto-Eject: " + (autoEject ? "ON" : "OFF"))
                            .withStyle(autoEject ? ChatFormatting.GOLD : ChatFormatting.GRAY),
                    Component.translatable("tooltip.aetherforged.side_config.eject_hint").withStyle(ChatFormatting.GRAY)
            ), mouseX, mouseY);
            return true;
        }
        return false;
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button,
                                int leftPos, int topPos, int imageWidth, BlockPos pos) {
        if (button != 0) {
            return false;
        }
        int tx = toggleX(leftPos, imageWidth);
        int ty = toggleY(topPos);
        if (mouseX >= tx && mouseX < tx + TOGGLE_W && mouseY >= ty && mouseY < ty + TOGGLE_H) {
            open = !open;
            playClick();
            return true;
        }
        if (!open) {
            return false;
        }
        int px = panelX(leftPos);
        int py = panelY(topPos);
        for (SideConfig.RelativeSide rel : SideConfig.RelativeSide.values()) {
            int[] xy = cellPos(rel, px, py);
            int cx = xy[0];
            int cy = xy[1];
            if (mouseX >= cx && mouseX < cx + CELL && mouseY >= cy && mouseY < cy + CELL) {
                PacketDistributor.sendToServer(
                        new CycleSideConfigPayload(pos, rel.ordinal(), Screen.hasShiftDown())
                );
                playClick();
                return true;
            }
        }
        int ex = ejectX(px);
        int ey = ejectY(py);
        if (mouseX >= ex && mouseX < ex + EJECT_W && mouseY >= ey && mouseY < ey + EJECT_H) {
            PacketDistributor.sendToServer(new ToggleAutoEjectPayload(pos));
            playClick();
            return true;
        }
        return false;
    }

    private static void playClick() {
        Minecraft.getInstance().getSoundManager().play(
                SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1.0F)
        );
    }
}
