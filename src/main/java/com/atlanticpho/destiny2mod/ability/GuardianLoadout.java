package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashSet;
import java.util.List;

/** Saved configuration, not evidence that any selected passive has a runtime implementation. */
public record GuardianLoadout(GuardianClass guardianClass,GuardianElement element,List<Long> aspects,List<Long> fragments) {
    public static final int ASPECT_SLOTS=2,MAX_FRAGMENTS=16;
    public static final long MAX_INVENTORY_HASH=0xffff_ffffL;
    private static Codec<Long> inventoryHash(long minimum){return Codec.LONG.validate(value->value<minimum||value>MAX_INVENTORY_HASH
        ?DataResult.error(()->"Invalid unsigned inventory hash"):DataResult.success(value));}
    private static final Codec<List<Long>> ASPECTS=inventoryHash(0).listOf().validate(values->{
        if(values.size()!=ASPECT_SLOTS)return DataResult.error(()->"Expected two aspect slots");
        if(values.get(0)!=0&&values.get(0).equals(values.get(1)))return DataResult.error(()->"Duplicate aspect");
        return DataResult.success(List.copyOf(values));
    });
    private static final Codec<List<Long>> FRAGMENTS=inventoryHash(1).listOf().validate(values->{
        if(values.size()>MAX_FRAGMENTS||new HashSet<>(values).size()!=values.size())return DataResult.error(()->"Invalid fragment count or duplicate fragment");
        return DataResult.success(List.copyOf(values));
    });
    public static final Codec<GuardianLoadout> CODEC=RecordCodecBuilder.create(instance->instance.group(
        GuardianClass.CODEC.fieldOf("guardian_class").forGetter(GuardianLoadout::guardianClass),
        GuardianElement.CODEC.fieldOf("element").forGetter(GuardianLoadout::element),
        ASPECTS.optionalFieldOf("aspects",List.of(0L,0L)).forGetter(GuardianLoadout::aspects),
        FRAGMENTS.optionalFieldOf("fragments",List.of()).forGetter(GuardianLoadout::fragments)
    ).apply(instance,GuardianLoadout::new));
    public GuardianLoadout {
        java.util.Objects.requireNonNull(guardianClass);java.util.Objects.requireNonNull(element);
        aspects=List.copyOf(aspects);fragments=List.copyOf(fragments);
        if(aspects.size()!=ASPECT_SLOTS||aspects.stream().anyMatch(x->x<0||x>MAX_INVENTORY_HASH)
            ||aspects.get(0)!=0&&aspects.get(0).equals(aspects.get(1))
            ||fragments.size()>MAX_FRAGMENTS||fragments.stream().anyMatch(x->x<=0||x>MAX_INVENTORY_HASH)
            ||new HashSet<>(fragments).size()!=fragments.size())throw new IllegalArgumentException("Invalid Guardian loadout");
    }
    public static GuardianLoadout empty(GuardianClass kind,GuardianElement element){return new GuardianLoadout(kind,element,List.of(0L,0L),List.of());}
}
