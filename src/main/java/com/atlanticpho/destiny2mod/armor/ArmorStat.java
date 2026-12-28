package com.atlanticpho.destiny2mod.armor;

/** Storage order is fixed; the detail view uses DISPLAY_ORDER. */
public enum ArmorStat {
    WEAPONS("武器"), HEALTH("生命"), CLASS("职业"), GRENADE("手雷"), SUPER("超能"), MELEE("近战");
    public static final ArmorStat[] DISPLAY_ORDER = { HEALTH, MELEE, GRENADE, SUPER, CLASS, WEAPONS };
    private final String label;
    ArmorStat(String label) { this.label=label; }
    public String label() { return label; }
}
