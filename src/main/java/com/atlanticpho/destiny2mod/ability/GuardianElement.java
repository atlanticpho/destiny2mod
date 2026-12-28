package com.atlanticpho.destiny2mod.ability;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.util.StringRepresentable;

/** Serialized branch names and network ordinals are stable for existing loadouts. */
public enum GuardianElement implements StringRepresentable {
    ARC("arc", "电弧"), SOLAR("solar", "烈日"), VOID("void", "虚空"), STASIS("stasis", "冰影"),
    STRAND("strand", "缚丝"), PRISMATIC("prismatic", "棱镜");

    private static final StringRepresentable.EnumCodec<GuardianElement> NAMES=StringRepresentable.fromEnum(GuardianElement::values);
    public static final Codec<GuardianElement> CODEC=NAMES;
    private final String id,label;
    GuardianElement(String id,String label){this.id=id;this.label=label;}
    @Override public String getSerializedName(){return id;}
    public String label(){return label;}
    public boolean previewOnly(){return this==STRAND||this==PRISMATIC;}
    public static Optional<GuardianElement> byId(String id){
        return Optional.ofNullable(NAMES.byName(id));
    }
}
