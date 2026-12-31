package io.github.jfglzs.asa.config.options;

import fi.dy.masa.malilib.config.IConfigOptionListEntry;
import fi.dy.masa.malilib.util.StringUtils;

/** Servux 协议发包转换模式：自动 / 直传 / 新转旧 */
public enum ServuxConvertMode implements IConfigOptionListEntry {
    AUTO("auto", "asa.opts.servux.auto"),
    PASSTHROUGH("passthrough", "asa.opts.servux.passthrough"),
    TO_LEGACY("to_legacy", "asa.opts.servux.to_legacy");

    private final String name;
    private final String key;

    ServuxConvertMode(String name, String key) {
        this.name = name;
        this.key = key;
    }

    @Override public String getStringValue() { return this.name; }
    @Override public String getDisplayName() { return StringUtils.translate(this.key); }

    @Override
    public IConfigOptionListEntry cycle(boolean forward) {
        int id = this.ordinal() + (forward ? 1 : -1);
        return values()[(id + values().length) % values().length];
    }

    @Override
    public IConfigOptionListEntry fromString(String value) {
        for (ServuxConvertMode mode : values()) {
            if (mode.name.equalsIgnoreCase(value)) return mode;
        }
        return AUTO;
    }
}
