package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/** Original reload curve evaluated with this instance's selected socket investments.
 * The exported default duration already includes initial plugs: apply only the ratio. */
@com.google.gson.annotations.JsonAdapter(SourceReloadTiming.Reader.class)
public final class SourceReloadTiming {
    public int schema;
    public double base, minimum, maximum;
    public List<Double> empty, tactical;
    public List<Slot> slots;
    public Source source;
    public Completion completion;
    public static final class Completion {
        public int schema, row_offset, feed_offset, ready_offset;
        public long inventory_hash;
        public String component, sha256, content_group;
        public double feed_fraction, ready_fraction;
    }
    public static final class Source {
        public long inventory_hash, stat_hash;
        public String component, sha256, group;
        public int table_offset;
    }
    public static final class Slot {
        public String column, initial;
        public Map<String, Double> values;
        private transient double contribution;
    }
    private transient double emptyReference,tacticalReference;
    static final class Reader implements com.google.gson.JsonDeserializer<SourceReloadTiming> {
        @Override public SourceReloadTiming deserialize(com.google.gson.JsonElement value,java.lang.reflect.Type type,
                com.google.gson.JsonDeserializationContext context){
            var json=value.getAsJsonObject();
            var result=new SourceReloadTiming();
            result.schema=json.get("schema").getAsInt();
            result.base=json.get("base").getAsDouble();
            result.minimum=json.get("minimum").getAsDouble();
            result.maximum=json.get("maximum").getAsDouble();
            result.source=context.deserialize(json.get("source"),Source.class);
            result.completion=context.deserialize(json.get("completion"),Completion.class);
            var curveType=com.google.gson.reflect.TypeToken.getParameterized(List.class,Double.class).getType();
            result.empty=context.deserialize(json.get("empty"),curveType);
            result.tactical=context.deserialize(json.get("tactical"),curveType);
            result.slots=context.deserialize(json.get("slots"),com.google.gson.reflect.TypeToken.getParameterized(List.class,Slot.class).getType());
            double original=result.base;
            for(var slot:result.slots){
                slot.contribution=slot.values.get(slot.initial);
                original+=slot.contribution;
            }
            result.emptyReference=result.interpolate(result.empty,original);
            result.tacticalReference=result.interpolate(result.tactical,original);
            return result;
        }
    }

    /** The two earlier deadlines must belong to this inventory's actual
     * content row. No clip-length heuristic supplies absent native inputs. */
    public boolean hasCompletion(long inventoryHash) {
        var c = completion;
        return c != null && c.inventory_hash == inventoryHash;
    }

    public int feedTicks(long inventoryHash, int fullTicks) {
        return hasCompletion(inventoryHash) ? deadlineTicks(fullTicks, completion.feed_fraction) : fullTicks;
    }

    public int readyTicks(long inventoryHash, int fullTicks) {
        return hasCompletion(inventoryHash)
            ? deadlineTicks(fullTicks, Math.max(completion.feed_fraction, completion.ready_fraction)) : fullTicks;
    }

    private static int deadlineTicks(int fullTicks, double fraction) {
        // Never feed before the source timestamp. Rounding the full clock
        // first is the existing 20 Hz host adapter, shared with animation/audio.
        return Math.clamp((int)Math.ceil(fullTicks * fraction - 1e-8), 1, Math.max(1, fullTicks));
    }

    /** Initial socket investment is the reference clock of the untouched clip.
     * Missing/foreign provenance never creates a guessed completion window. */
    public double originalSeconds(long inventoryHash, boolean tacticalReload) {
        if (source.inventory_hash != inventoryHash) return Double.NaN;
        return tacticalReload?tacticalReference:emptyReference;
    }

    private static ResourceLocation selected(WeaponPerkData data, String column) {
        if (data == null || column == null) return null;
        return switch (column) {
            case "archetypes" -> data.archetype();
            case "barrels" -> data.barrel();
            case "magazines" -> data.magazine();
            case "trait1" -> data.selectedTrait1();
            case "trait2" -> data.selectedTrait2();
            case "origin" -> data.selectedOrigin();
            default -> null;
        };
    }

    public float seconds(ItemStack stack, boolean tacticalReload, float fallback) {
        List<Double> curve = tacticalReload ? tactical : empty;
        var data = stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        double current=base;
        for (Slot slot : slots) {
            double initial=slot.contribution;
            ResourceLocation id = selected(data, slot.column);
            var perk = id == null || !id.getNamespace().equals("destiny2mod") ? null
                : WeaponPerkRegistry.getPerk(id.getPath());
            String hash = perk == null || perk.inventory_hash() == null ? slot.initial
                : Long.toUnsignedString(perk.inventory_hash());
            double contribution = slot.values.getOrDefault(hash, initial);
            current += contribution;
        }
        current+=SharedPerkEffects.stat(stack,"4188031367");
        if (!Double.isFinite(current)) return fallback;
        double result=fallback*interpolate(curve,current)/(tacticalReload?tacticalReference:emptyReference);
        return Double.isFinite(result) && result >= .05 && result <= 30 ? (float)result : fallback;
    }

    private double interpolate(List<Double> curve, double value) {
        double position = Math.clamp((value - minimum) / (maximum - minimum), 0d, 1d) * (curve.size() - 1);
        int lo = (int)position, hi = Math.min(curve.size() - 1, lo + 1);
        return curve.get(lo) + (curve.get(hi) - curve.get(lo)) * (position - lo);
    }
}
