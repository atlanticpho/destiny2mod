package com.atlanticpho.destiny2mod.armor;

import net.minecraft.util.StringRepresentable;
import com.mojang.serialization.Codec;

public enum GuardianClass implements StringRepresentable {
    TITAN("titan", "泰坦"), HUNTER("hunter", "猎人"), WARLOCK("warlock", "术士");
    public static final Codec<GuardianClass> CODEC = StringRepresentable.fromEnum(GuardianClass::values);
    private final String id, label;
    GuardianClass(String id, String label) { this.id=id;this.label=label; }
    @Override public String getSerializedName() { return id; }
    public String label() { return label; }
}
