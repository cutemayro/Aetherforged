package dev.aetherforged.util;

import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;

public class SideConfig {
    public enum SideMode {
        NONE("Off", 0xFF4D5366, 0xFF2B2F3C),
        INPUT("In", 0xFF2FAAD8, 0xFF96EEFF),
        OUTPUT("Out", 0xFFE39424, 0xFFFFD88A),
        BOTH("I/O", 0xFF8C5CE6, 0xFFD9B8FF);

        private final String label;
        private final int fillColor;
        private final int accentColor;

        SideMode(String label, int fillColor, int accentColor) {
            this.label = label;
            this.fillColor = fillColor;
            this.accentColor = accentColor;
        }

        public String getLabel() {
            return label;
        }

        public int getFillColor() {
            return fillColor;
        }

        public int getAccentColor() {
            return accentColor;
        }

        public boolean allowsInput() {
            return this == INPUT || this == BOTH;
        }

        public boolean allowsOutput() {
            return this == OUTPUT || this == BOTH;
        }
    }

    public enum RelativeSide {
        FRONT("F"),
        BACK("Bk"),
        LEFT("L"),
        RIGHT("R"),
        TOP("T"),
        BOTTOM("Bt");

        private final String shortLabel;

        RelativeSide(String shortLabel) {
            this.shortLabel = shortLabel;
        }

        public String getShortLabel() {
            return shortLabel;
        }

        public Direction toWorld(Direction facing) {
            Direction horiz = facing.getAxis().isHorizontal() ? facing : Direction.NORTH;
            return switch (this) {
                case FRONT -> horiz;
                case BACK -> horiz.getOpposite();
                case LEFT -> horiz.getClockWise();
                case RIGHT -> horiz.getCounterClockWise();
                case TOP -> Direction.UP;
                case BOTTOM -> Direction.DOWN;
            };
        }
    }

    public interface Configurable {
        SideConfig getSideConfig();

        Direction getFacing();

        SideMode[] getAllowedSideModes();

        void onSideConfigChanged(Direction worldSide);
    }

    private static final int AUTO_EJECT_BIT = 1 << 12;

    private final SideMode[] modes = new SideMode[6];
    private boolean autoEject = true;

    public SideConfig(SideMode defaultMode) {
        for (int i = 0; i < 6; i++) {
            modes[i] = defaultMode;
        }
    }

    public SideMode getMode(Direction side) {
        return modes[side.ordinal()];
    }

    public void setMode(Direction side, SideMode mode) {
        modes[side.ordinal()] = mode;
    }

    public boolean isAutoEject() {
        return autoEject;
    }

    public void setAutoEject(boolean autoEject) {
        this.autoEject = autoEject;
    }

    public boolean toggleAutoEject() {
        this.autoEject = !this.autoEject;
        return this.autoEject;
    }

    public SideMode cycle(Direction side, SideMode[] allowed, boolean reverse) {
        SideMode current = getMode(side);
        int idx = 0;
        for (int i = 0; i < allowed.length; i++) {
            if (allowed[i] == current) {
                idx = i;
                break;
            }
        }
        int next = reverse
                ? (idx - 1 + allowed.length) % allowed.length
                : (idx + 1) % allowed.length;
        SideMode updated = allowed[next];
        setMode(side, updated);
        return updated;
    }

    /**
     * Packs all 6 sides (bits 0..11) and Auto-Eject flag (bit 12) into a
     * 13-bit integer so it syncs cleanly inside ContainerData without overflow.
     */
    public int pack() {
        int packed = 0;
        for (int i = 0; i < 6; i++) {
            packed |= (modes[i].ordinal() & 0x3) << (i * 2);
        }
        if (autoEject) {
            packed |= AUTO_EJECT_BIT;
        }
        return packed;
    }

    public static SideMode unpackMode(int packed, Direction side) {
        int ord = (packed >>> (side.ordinal() * 2)) & 0x3;
        SideMode[] values = SideMode.values();
        return ord < values.length ? values[ord] : SideMode.NONE;
    }

    public static boolean unpackAutoEject(int packed) {
        return (packed & AUTO_EJECT_BIT) != 0;
    }

    public void save(CompoundTag tag) {
        int[] raw = new int[6];
        for (int i = 0; i < 6; i++) {
            raw[i] = modes[i].ordinal();
        }
        tag.putIntArray("SideConfig", raw);
        tag.putBoolean("AutoEject", autoEject);
    }

    public void load(CompoundTag tag) {
        if (tag.contains("SideConfig")) {
            int[] raw = tag.getIntArray("SideConfig");
            SideMode[] values = SideMode.values();
            for (int i = 0; i < Math.min(6, raw.length); i++) {
                int ord = raw[i];
                if (ord >= 0 && ord < values.length) {
                    modes[i] = values[ord];
                }
            }
        }
        if (tag.contains("AutoEject")) {
            autoEject = tag.getBoolean("AutoEject");
        } else {
            autoEject = true;
        }
    }
}
