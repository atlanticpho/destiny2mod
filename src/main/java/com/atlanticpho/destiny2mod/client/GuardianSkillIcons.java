package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.gui.GuardianSkillScreen;
import com.atlanticpho.destiny2mod.client.gui.NativeGuiBackdrop;
import com.atlanticpho.destiny2mod.client.gui.NativeTooltipPlacement;
import com.atlanticpho.destiny2mod.client.gui.NativeSubclassTransitions;
import com.google.gson.JsonArray;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Icon bindings and menu options shared by the skill page, equipment screen and HUD. */
@EventBusSubscriber(modid=Destiny2Mod.MODID, value=Dist.CLIENT, bus=EventBusSubscriber.Bus.MOD)
public final class GuardianSkillIcons extends SimplePreparableReloadListener<GuardianSkillIcons.Index> {
    private static final String DIRECTORY = "textures/gui/inspect/icons/ability";
    private static final int SLOT_COUNT = 5;
    private static final GuardianSkillScreen.Choice[] EMPTY = {};
    private static volatile Index current = new Index(Map.of(), Map.of(), newSlots(), CharacterSubclassArt.EMPTY, Map.of(), Map.of(), newDisplaySlots(), newDisplaySlots(), null, Map.of(), null, newPageHeaders(), Map.of(), Map.of(), Map.of(), null);

    public record TooltipRun(String text, int inputAction, Integer color) {}
    public record TooltipSection(String kind, String name, String text, java.util.List<TooltipRun> runs, ResourceLocation icon) {}
    public record Tooltip(String name, String type, String flavor, String description,
            java.util.List<TooltipSection> sections, ResourceLocation preview, int nativeElement) {}
    public record PageHeader(long inventoryHash, String title, String subtitle, String description, int imageRgb,
            Map<Long,TooltipSection> superPerks) {}
    record Image(ResourceLocation file, ResourceLocation sprite, ResourceLocation background) {}
    record Index(Map<String,Image> textures, Map<Long,String> inventory,
            GuardianSkillScreen.Choice[][][][] options, CharacterSubclassArt characterCards,
            Map<String,ResourceLocation> subclassPageTextures, Map<Long,Tooltip> tooltips,
            GuardianSkillScreen.Choice[][][] displaySlots, GuardianSkillScreen.Choice[][][] emptySlots, com.google.gson.JsonObject tooltipLayout,
            Map<String,ResourceLocation> tooltipFonts, NativeTooltipPlacement.Rules tooltipPlacement, PageHeader[][] pageHeaders, Map<String,String> pageLabels,
            Map<String,NativeSubclassTransitions.Layout> transitions, Map<Long,GuardianSkillScreen.Choice> aspects, NativeGuiBackdrop.Filter menuFilter) {}

    public static NativeGuiBackdrop.Filter menuFilter(){return current.menuFilter();}

    public static GuardianSkillScreen.Choice passive(long hash){return current.aspects.get(hash);}
    public static GuardianSkillScreen.Choice aspect(long hash){return passive(hash);}

    /** Prepared resource-generation data; internal render consumers borrow it without mutation. */
    public static com.google.gson.JsonObject tooltipLayout() { return current.tooltipLayout; }
    public static NativeTooltipPlacement.Rules tooltipPlacement() { return current.tooltipPlacement; }
    public static ResourceLocation tooltipFont(String role) { return current.tooltipFonts.get(role); }
    public static PageHeader pageHeader(GuardianClass kind, GuardianElement element) {
        return current.pageHeaders[kind.ordinal()][element.ordinal()];
    }
    public static String pageLabel(String key) { return current.pageLabels.get(key); }
    public static NativeSubclassTransitions.Layout transition(String layout) { return current.transitions.get(layout); }
    private static PageHeader[][] newPageHeaders() {
        return new PageHeader[GuardianClass.values().length][GuardianElement.values().length];
    }

    private static GuardianSkillScreen.Choice[][][] newDisplaySlots() {
        return new GuardianSkillScreen.Choice[GuardianClass.values().length][GuardianElement.values().length][];
    }

    public static GuardianSkillScreen.Choice[] displayChoices(GuardianClass kind, GuardianElement element) {
        var entries = current.displaySlots[kind.ordinal()][element.ordinal()];
        return entries == null ? EMPTY : entries;
    }

    public static GuardianSkillScreen.Choice emptyChoice(GuardianClass kind, GuardianElement element, boolean fragment) {
        var slots = current.emptySlots[kind.ordinal()][element.ordinal()];
        return slots == null ? null : slots[fragment ? 1 : 0];
    }

    public static Tooltip tooltip(long inventoryHash) {
        return current.tooltips.get(inventoryHash);
    }

    public static GuardianSkillScreen.Choice describeChoice(GuardianSkillScreen.Choice choice) {
        return describeChoice(choice, current.tooltips);
    }

    private static GuardianSkillScreen.Choice describeChoice(GuardianSkillScreen.Choice choice, Map<Long,Tooltip> tooltips) {
        var text = tooltips.get(choice.inventoryHash());
        return text == null ? choice : new GuardianSkillScreen.Choice(choice.icon(), text.name(), text.description(),
                choice.hudElement(), choice.inventoryHash());
    }

    private static GuardianSkillScreen.Choice describeIcon(String icon, String name, String description, long hash, Map<Long,Tooltip> tooltips) {
        var text = tooltips.get(hash);
        return new GuardianSkillScreen.Choice(icon, text == null ? name : text.name(),
                text == null ? description : text.description(), null, hash);
    }

    public static CharacterSubclassArt characterCards() {
        return current.characterCards();
    }

    public static ResourceLocation subclassPage(String role) {
        return current.subclassPageTextures().get(role);
    }

    public static ResourceLocation background(String slug) {
        var image = current.textures.get(slug);
        return image == null ? null : image.background;
    }

    private static GuardianSkillScreen.Choice[][][][] newSlots() {
        return new GuardianSkillScreen.Choice[GuardianClass.values().length][GuardianElement.values().length][SLOT_COUNT][];
    }

    @SubscribeEvent
    public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new GuardianSkillIcons());
    }

    public static ResourceLocation texture(String slug) {
        var image = current.textures.get(slug);
        return image == null ? null : image.file;
    }

    public static ResourceLocation sprite(String slug) {
        var image = current.textures.get(slug);
        return image == null ? null : image.sprite;
    }

    public static String icon(long inventoryHash) {
        return current.inventory.getOrDefault(inventoryHash, "");
    }

    /** Borrowed read-only options in the same order as the selector. */
    public static GuardianSkillScreen.Choice[] choices(GuardianClass kind, GuardianElement element, int slot) {
        if (slot < 0 || slot >= SLOT_COUNT) return EMPTY;
        var options = current.options[kind.ordinal()][element.ordinal()][slot];
        return options == null ? EMPTY : options;
    }

    public static GuardianSkillScreen.Choice selectedChoice(GuardianClass kind, GuardianElement element, int slot, int index) {
        var options = choices(kind, element, slot);
        return index < 0 || index >= options.length ? null : options[index];
    }

    public static String selected(GuardianClass kind, GuardianElement element, int slot, int index) {
        var choice = selectedChoice(kind, element, slot, index);
        return choice == null ? "" : choice.icon();
    }

    @Override
    protected Index prepare(ResourceManager manager, ProfilerFiller profiler) {
        var textures = new HashMap<String,Image>();
        for (var id : manager.listResources(DIRECTORY, location -> location.getNamespace().equals(Destiny2Mod.MODID)
                && location.getPath().endsWith(".png")).keySet()) {
            String path = id.getPath();
            String slug = path.substring(DIRECTORY.length() + 1, path.length() - 4);
            textures.put(slug, new Image(id, id.withPath("ability/" + slug), null));
        }
        var inventory = new HashMap<Long,String>();
        var displayRows = new java.util.EnumMap<GuardianElement,JsonArray>(GuardianElement.class);
        var emptyRows = new java.util.EnumMap<GuardianElement,JsonArray>(GuardianElement.class);
        for (var element : GuardianElement.values()) {
            var id = ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "native_skills/" + element.getSerializedName() + "_skill_icons.json");
            var source = manager.getResource(id);
            if (source.isEmpty()) continue;
            try (var reader = source.get().openAsReader()) {
                var index = JsonParser.parseReader(reader).getAsJsonObject();
                bind(index.getAsJsonArray("icons"), textures, inventory);
                if (index.has("passive_icons")) bind(index.getAsJsonArray("passive_icons"), textures, inventory);
                if (index.has("display_icons")) bind(index.getAsJsonArray("display_icons"), textures, inventory);
                if (index.has("display_slots")) displayRows.put(element, index.getAsJsonArray("display_slots"));
                if (index.has("empty_icons")) bind(index.getAsJsonArray("empty_icons"), textures, inventory);
                if (index.has("empty_slots")) emptyRows.put(element, index.getAsJsonArray("empty_slots"));
            } catch (IOException error) {
                throw new UncheckedIOException("Reading skill icons from " + id, error);
            }
        }
        var tooltips = new HashMap<Long,Tooltip>();
        var tooltipSource = manager.getResource(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "native_skills/skill_tooltips.json"));
        if (tooltipSource.isPresent()) {
            try (var reader = tooltipSource.get().openAsReader()) {
                var document = JsonParser.parseReader(reader).getAsJsonObject();
                var styles = document.getAsJsonObject("styles");
                var parameters = document.getAsJsonObject("parameters");
                for (var value : document.getAsJsonArray("entries")) {
                    var row = value.getAsJsonObject();
                    var sections = new java.util.ArrayList<TooltipSection>();
                    for (var sectionValue : row.getAsJsonArray("sections")) {
                        var section = sectionValue.getAsJsonObject();
                        sections.add(new TooltipSection(section.get("kind").getAsString(), section.get("name").getAsString(), section.get("text").getAsString(), runs(section.getAsJsonArray("runs"), styles, parameters), section.has("icon_sprite") ? ResourceLocation.parse(section.get("icon_sprite").getAsString()) : null));
                    }
                    tooltips.put(row.get("inventory_hash").getAsLong(), new Tooltip(row.get("name_zh").getAsString(),
                            row.get("item_type_zh").getAsString(), row.get("flavor_zh").getAsString(), row.get("description_zh").getAsString(),
                            java.util.List.copyOf(sections), row.has("preview_sprite") ? ResourceLocation.parse(row.get("preview_sprite").getAsString()) : null,
                            row.get("native_element_enum").getAsInt()));
                }
            } catch (IOException error) {
                throw new UncheckedIOException("Reading native skill tooltip text", error);
            }
        }
        com.google.gson.JsonObject tooltipLayout = null;
        var tooltipFonts = new HashMap<String,ResourceLocation>();
        var layoutSource = ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "native_skills/skill_tooltip_layout.json");
        {
            try (var reader = manager.openAsReader(layoutSource)) {
                tooltipLayout = JsonParser.parseReader(reader).getAsJsonObject();
                for (var entry : tooltipLayout.getAsJsonObject("fonts").entrySet()) {
                    var role = entry.getValue().getAsJsonObject();
                    if (role.has("font")) tooltipFonts.put(entry.getKey(), ResourceLocation.parse(role.get("font").getAsString()));
                }
            } catch (IOException error) {
                throw new UncheckedIOException("Reading native skill tooltip layout", error);
            }
        }
        var slots = newSlots();
        var displaySlots = newDisplaySlots();
        var emptySlots = newDisplaySlots();
        java.util.function.LongFunction<String> iconOf = hash -> inventory.getOrDefault(hash, "");
        for (var group : emptyRows.entrySet()) {
            for (var value : group.getValue()) {
                var row = value.getAsJsonObject();
                var kind = GuardianClass.valueOf(row.get("character_class").getAsString().toUpperCase(java.util.Locale.ROOT));
                int slot = row.get("role").getAsString().equals("fragment") ? 1 : 0;
                var choices = emptySlots[kind.ordinal()][group.getKey().ordinal()];
                if (choices == null) emptySlots[kind.ordinal()][group.getKey().ordinal()] = choices = new GuardianSkillScreen.Choice[2];
                long hash = row.get("inventory_hash").getAsLong();
                choices[slot] = describeIcon(iconOf.apply(hash), "", "", hash, tooltips);
            }
        }
        for (var group : displayRows.entrySet()) {
            var byOwner = new java.util.EnumMap<GuardianClass,java.util.List<GuardianSkillScreen.Choice>>(GuardianClass.class);
            for (var value : group.getValue()) {
                var row = value.getAsJsonObject();
                var kind = GuardianClass.valueOf(row.get("character_class").getAsString().toUpperCase(java.util.Locale.ROOT));
                long hash = row.get("inventory_hash").getAsLong();
                var choice = describeIcon(iconOf.apply(hash), "", "", hash, tooltips);
                byOwner.computeIfAbsent(kind, ignored -> new java.util.ArrayList<>()).add(choice);
            }
            for (var owner : byOwner.entrySet()) displaySlots[owner.getKey().ordinal()][group.getKey().ordinal()] = owner.getValue().toArray(GuardianSkillScreen.Choice[]::new);
        }
        for (var kind : GuardianClass.values()) {
            for (var element : GuardianElement.values()) {
                for (int slot = 0; slot < SLOT_COUNT; slot++) {
                    var slotChoices=GuardianSkillScreen.choices(slot,kind,element,iconOf);
                    for(int n=0;n<slotChoices.length;n++)slotChoices[n]=describeChoice(slotChoices[n],tooltips);
                    slots[kind.ordinal()][element.ordinal()][slot]=slotChoices;
                }
            }
        }
        String pageDirectory = "textures/gui/subclass_page/";
        var pageTextures = new HashMap<String,ResourceLocation>();
        for (var id : manager.listResources("textures/gui/subclass_page", location ->
                location.getNamespace().equals(Destiny2Mod.MODID) && location.getPath().endsWith(".png")).keySet()) {
            String path = id.getPath();
            String role = path.substring(pageDirectory.length(), path.length() - 4);
            pageTextures.put(role, id.withPath("subclass_page/" + role));
        }
        var pageHeaders = newPageHeaders();
        var pageLabels = new HashMap<String,String>();
        var pageSource = ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "native_skills/subclass_pages.json");
        NativeGuiBackdrop.Filter menuFilter;
        {
            var pageColours = new int[GuardianClass.values().length][GuardianElement.values().length];
            for (var value : tooltipLayout.getAsJsonObject("title").getAsJsonArray("selected_subclass_image_colours")) {
                var row = value.getAsJsonObject();
                var kind = GuardianClass.valueOf(row.get("class").getAsString().toUpperCase(java.util.Locale.ROOT));
                var element = GuardianElement.valueOf(row.get("element").getAsString().toUpperCase(java.util.Locale.ROOT));
                var rgba = row.getAsJsonArray("rgba8");
                pageColours[kind.ordinal()][element.ordinal()] = rgba.get(0).getAsInt()<<16 | rgba.get(1).getAsInt()<<8 | rgba.get(2).getAsInt();
            }
            try (var reader = manager.openAsReader(pageSource)) {
                var page = JsonParser.parseReader(reader).getAsJsonObject();
                menuFilter=NativeGuiBackdrop.filter(page.getAsJsonObject("menu_filter"));
                for (var label : page.getAsJsonObject("labels").entrySet())
                    pageLabels.put(label.getKey(),label.getValue().getAsJsonObject().get("text").getAsString());
                for (var value : page.getAsJsonArray("branches")) {
                    var row = value.getAsJsonObject();
                    var kind = GuardianClass.valueOf(row.get("class").getAsString().toUpperCase(java.util.Locale.ROOT));
                    var element = GuardianElement.valueOf(row.get("element").getAsString().toUpperCase(java.util.Locale.ROOT));
                    var superPerks = new HashMap<Long,TooltipSection>();
                    for (var perkValue : row.getAsJsonArray("super_perks")) {
                        var perk = perkValue.getAsJsonObject();
                        // Source extraction verifies the exact string container/hash identity.
                        // Reuse its prepared styled runs, while retaining the branch's own icon and row.
                        var textSource = tooltips.get(perk.get("text_source_inventory_hash").getAsLong());
                        if (textSource == null) continue;
                        var description = textSource.sections().stream().filter(section -> section.kind().equals("description"))
                                .findFirst().orElse(null);
                        if (description == null) continue;
                        superPerks.put(perk.get("super_inventory_hash").getAsLong(), new TooltipSection("perk",
                                perk.get("name").getAsString(),description.text(),description.runs(),
                                ResourceLocation.parse(perk.get("icon_sprite").getAsString())));
                    }
                    pageHeaders[kind.ordinal()][element.ordinal()] = new PageHeader(row.get("inventory_hash").getAsLong(),
                            row.get("title").getAsString(),row.get("subtitle").getAsString(),row.get("description").getAsString(),
                            pageColours[kind.ordinal()][element.ordinal()],Map.copyOf(superPerks));
                }
            } catch (IOException error) {
                throw new UncheckedIOException("Reading subclass page item bindings", error);
            }
        }
        var aspects = new java.util.HashMap<Long,GuardianSkillScreen.Choice>();
        for (var item : com.atlanticpho.destiny2mod.ability.GuardianSkillDefinitions.entries()) {
            if(!item.category().equals("aspect")&&!item.category().equals("fragment"))continue;
            long hash = item.inventoryHash();
            var choice = describeIcon(iconOf.apply(hash),item.nameZh(),item.descriptionZh(),hash,tooltips);
            aspects.put(hash,choice);
        }
        return new Index(Map.copyOf(textures), Map.copyOf(inventory), slots,
                CharacterSubclassArt.prepare(manager), Map.copyOf(pageTextures), Map.copyOf(tooltips), displaySlots, emptySlots, tooltipLayout, Map.copyOf(tooltipFonts),
                tooltipLayout==null?null:NativeTooltipPlacement.Rules.read(tooltipLayout.getAsJsonObject("placement")), pageHeaders, Map.copyOf(pageLabels),
                NativeSubclassTransitions.prepare(manager),Map.copyOf(aspects),menuFilter);
    }

    private static java.util.List<TooltipRun> runs(JsonArray source, com.google.gson.JsonObject styles,
            com.google.gson.JsonObject parameters) {
        var result = new java.util.ArrayList<TooltipRun>();
        for (var value : source) {
            var run = value.getAsJsonObject();
            Integer color = null;
            if (run.has("style_ref")) {
                var rgba = styles.getAsJsonObject(run.get("style_ref").getAsString()).getAsJsonArray("resolved_color_rgba");
                color = Math.round(rgba.get(0).getAsFloat()*255)<<16
                        | Math.round(rgba.get(1).getAsFloat()*255)<<8 | Math.round(rgba.get(2).getAsFloat()*255);
            }
            if (run.get("kind").getAsString().equals("parameter")) {
                var binding = parameters.getAsJsonObject(run.get("parameter_hash").getAsString());
                result.add(new TooltipRun(binding.has("text") ? binding.get("text").getAsString() : "",
                        binding.has("action") ? binding.get("action").getAsInt() : -1, color));
            } else result.add(new TooltipRun(run.get("text").getAsString(), -1, color));
        }
        return java.util.List.copyOf(result);
    }

    private static void bind(JsonArray entries, Map<String,Image> textures, Map<Long,String> inventory) {
        for (var entry : entries) {
            var row = entry.getAsJsonObject();
            long hash = row.get("inventory_hash").getAsLong();
            // A numbered image overrides one item. A source filename is shared only by
            // items referencing that image; a packaged asset is the default for both.
            String slug = Long.toString(hash);
            boolean itemOverride = textures.containsKey(slug);
            if (!textures.containsKey(slug)) {
                String original = row.has("source_file") ? row.get("source_file").getAsString() : row.get("url").getAsString();
                slug = original.substring(original.lastIndexOf('/') + 1, original.lastIndexOf('.'));
            }
            if (!textures.containsKey(slug) && row.has("slug")) slug = row.get("slug").getAsString();
            if (textures.containsKey(slug)) {
                if (!itemOverride && row.has("native_background")) {
                    String source = row.get("native_background").getAsString();
                    var background = textures.get(source.substring(source.lastIndexOf('/') + 1, source.lastIndexOf('.')));
                    var primary = textures.get(slug);
                    if (background != null)
                        textures.put(slug, new Image(primary.file, primary.sprite, background.sprite));
                }
                inventory.put(hash, slug);
            }
        }
    }

    @Override
    protected void apply(Index prepared, ResourceManager manager, ProfilerFiller profiler) {
        current = prepared;
        GuardianElementStyle.reload(manager);
    }
}
