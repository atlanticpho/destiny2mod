package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/** Character-sheet art for one GUI atlas generation. Particle, skill and combat sprites use other indexes. */
public record CharacterSubclassArt(Map<String,ResourceLocation> elements, Map<String,ResourceLocation> prismatic,
                                   Map<String,ResourceLocation> markers, Map<String,ResourceLocation> decorations,
                                   List<Layer> light, List<Layer> dark, List<Layer> prismSwitch, Outline prismOutline) {
    public record Layer(ResourceLocation image, int size, int rgb, float alpha, int clipHalf) {}
    /** 80C0E276's white-texture SDF instance, prepared once with this atlas generation. */
    public record Outline(float width, float height, float radius, float border, float scale, float alpha,
                          List<Float> rotations) {}
    static final CharacterSubclassArt EMPTY = new CharacterSubclassArt(Map.of(), Map.of(), Map.of(), Map.of(), List.of(), List.of(), List.of(), null);
    private static final String DIRECTORY = "textures/gui/subclass_card";
    private static final ResourceLocation BINDINGS =
            ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "native_skills/character_subclass_cards.json");

    public ResourceLocation face(GuardianClass kind, GuardianElement element) {
        return element == GuardianElement.PRISMATIC
                ? prismatic.get(kind.getSerializedName()) : elements.get(element.getSerializedName());
    }

    public ResourceLocation prismBackground() {
        return prismatic.get("background");
    }

    public ResourceLocation switchMarker(GuardianClass kind, boolean toPrismatic) {
        return markers.get(toPrismatic ? kind.getSerializedName() : "normal");
    }

    public ResourceLocation decoration(String role) { return decorations.get(role); }

    public ResourceLocation tooltipGlyph(GuardianClass kind, GuardianElement element) {
        if(element == GuardianElement.PRISMATIC) return decorations.get("tooltip_prism_"+kind.getSerializedName());
        int nativeIndex=switch(element) {case SOLAR->1;case ARC->2;case VOID->3;case STASIS->5;case STRAND->6;default->0;};
        return decorations.get("tooltip_element_"+nativeIndex);
    }

    public List<Layer> backdrop(GuardianElement element) {
        return switch (element) {
            case SOLAR, ARC, VOID -> light;
            case STASIS, STRAND -> dark;
            case PRISMATIC -> List.of();
        };
    }

    static CharacterSubclassArt prepare(ResourceManager manager) {
        var bindingFile = manager.getResource(BINDINGS);
        if (bindingFile.isEmpty()) return EMPTY;
        var sprites = new HashMap<String,ResourceLocation>();
        for (var file : manager.listResources(DIRECTORY, id -> id.getNamespace().equals(Destiny2Mod.MODID)
                && id.getPath().endsWith(".png")).keySet()) {
            String path = file.getPath();
            String name = path.substring(DIRECTORY.length() + 1, path.length() - 4);
            sprites.put(name, file.withPath("subclass_card/" + name));
        }
        try (var reader = bindingFile.get().openAsReader()) {
            var bindings = JsonParser.parseReader(reader).getAsJsonObject();
            var decorations = group(bindings.getAsJsonObject("decorations"), "decoration/", sprites);
            return new CharacterSubclassArt(group(bindings.getAsJsonObject("elements"), "", sprites),
                    group(bindings.getAsJsonObject("prismatic"), "prismatic/", sprites),
                    group(bindings.getAsJsonObject("markers"), "marker/", sprites), decorations,
                    layers(bindings,"light_layers",decorations), layers(bindings,"dark_layers",decorations),
                    layers(bindings,"prism_switch_layers",decorations), outline(bindings));
        } catch (IOException e) {
            throw new UncheckedIOException("Reading character-sheet art bindings " + BINDINGS, e);
        }
    }

    private static Outline outline(JsonObject bindings) {
        var row = bindings.getAsJsonObject("prism_outline");
        if (row == null) return null;
        var rotations = new ArrayList<Float>();
        for (var angle : row.getAsJsonArray("rotations")) rotations.add(angle.getAsFloat());
        return new Outline(row.get("width").getAsFloat(), row.get("height").getAsFloat(),
                row.get("radius").getAsFloat(), row.get("border").getAsFloat(), row.get("scale").getAsFloat(),
                row.get("alpha").getAsFloat(), List.copyOf(rotations));
    }

    private static List<Layer> layers(JsonObject bindings, String key, Map<String,ResourceLocation> sprites) {
        var result = new ArrayList<Layer>();
        for (var entry : bindings.getAsJsonArray(key)) {
            var row = entry.getAsJsonObject();
            var image = sprites.get(row.get("role").getAsString());
            if (image != null) result.add(new Layer(image, row.get("size").getAsInt(), row.get("rgb").getAsInt(),
                    row.get("alpha").getAsFloat(), row.get("clip_half").getAsInt()));
        }
        return List.copyOf(result);
    }

    private static Map<String,ResourceLocation> group(JsonObject roles, String prefix, Map<String,ResourceLocation> sprites) {
        var bound = new HashMap<String,ResourceLocation>();
        for (var role : roles.entrySet()) {
            // A supplied tag-named texture occupies this role in preference to the project's named artwork.
            var image = sprites.get("source/" + role.getValue().getAsString());
            if (image == null) image = sprites.get(prefix + role.getKey());
            if (image != null) bound.put(role.getKey(), image);
        }
        return Map.copyOf(bound);
    }
}
