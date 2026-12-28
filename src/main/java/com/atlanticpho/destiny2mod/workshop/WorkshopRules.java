package com.atlanticpho.destiny2mod.workshop;

import com.google.gson.GsonBuilder;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.nio.file.Files;
import net.neoforged.fml.loading.FMLPaths;

/** Provisional MC balance, stored in config/destiny2mod-workshop.json and sent to the UI. */
public record WorkshopRules(int installCost, int partCost, int traitCost, int catalystKills,
                            float flinchMultiplier, int killGlimmer, int bossGlimmer) {
    public static final WorkshopRules DEFAULT = new WorkshopRules(500, 1000, 2500, 500, .5f, 10, 250);
    public static WorkshopRules server = DEFAULT;
    public static final Codec<WorkshopRules> CODEC = RecordCodecBuilder.create(i -> i.group(
        Codec.intRange(0, 1000000).fieldOf("installCost").forGetter(WorkshopRules::installCost),
        Codec.intRange(0, 1000000).fieldOf("partCost").forGetter(WorkshopRules::partCost),
        Codec.intRange(0, 1000000).fieldOf("traitCost").forGetter(WorkshopRules::traitCost),
        Codec.intRange(1, 1000000).fieldOf("catalystKills").forGetter(WorkshopRules::catalystKills),
        Codec.floatRange(0, 1).fieldOf("flinchMultiplier").forGetter(WorkshopRules::flinchMultiplier),
        Codec.intRange(0, 1000000).fieldOf("killGlimmer").forGetter(WorkshopRules::killGlimmer),
        Codec.intRange(0, 1000000).fieldOf("bossGlimmer").forGetter(WorkshopRules::bossGlimmer)
    ).apply(i, WorkshopRules::new));
    public static void load() {
        var path = FMLPaths.CONFIGDIR.get().resolve("destiny2mod-workshop.json");
        try {
            if (!Files.exists(path)) {
                Files.writeString(path, new GsonBuilder().setPrettyPrinting().create().toJson(DEFAULT));
                server = DEFAULT;
                return;
            }
            try (var reader = Files.newBufferedReader(path)) {
                var json = com.google.gson.JsonParser.parseReader(reader);
                server = CODEC.parse(com.mojang.serialization.JsonOps.INSTANCE, json).getOrThrow();
            }
        } catch (Exception e) {
            server = DEFAULT;
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.warn("Invalid workshop config, using defaults", e);
        }
    }
}
