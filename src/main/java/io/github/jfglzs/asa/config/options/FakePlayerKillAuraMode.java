package io.github.jfglzs.asa.config.options;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;

public enum FakePlayerKillAuraMode implements IConfigOptionListEntry {
    MIX("混合模式", "asa.opts.fpka.mix"),
    BY_PING("延迟模式", "asa.opts.fpka.byPing"),
    BY_PREFIX("前缀模式", "asa.opts.fpka.byPrefix");

    private final String name;
    private String key;

    FakePlayerKillAuraMode(String name, String key) {
        this.name = name;
        this.key = key;
    }

    @Override
    public String getStringValue() {
        return this.name;
    }

    @Override
    public String getDisplayName() {
        return StringUtils.translate(this.key);
    }

    @Override
    public IConfigOptionListEntry cycle(boolean forward) {
        int id = this.ordinal();

        if (forward) {
            if (++ id >= values().length) {
                id = 0;
            }
        }
        else {
            if (-- id < 0) {
                id = values().length - 1;
            }
        }

        return values()[id % values().length];
    }

    @Override
    public IConfigOptionListEntry fromString(String value) {
        for (FakePlayerKillAuraMode mode : values()) {
            if (mode.name.equalsIgnoreCase(value)) {
                return mode;
            }
        }
        return MIX;
    }
}
