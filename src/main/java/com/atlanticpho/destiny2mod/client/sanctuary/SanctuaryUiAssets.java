package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.NativeVendorWidgets;
import com.atlanticpho.destiny2mod.client.gui.NativeIkoraNavigation;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import java.util.List;
import java.util.ArrayList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

/** Definitions belong to the resource version. Sprite residency belongs to Minecraft's GUI atlas. */
@EventBusSubscriber(modid = Destiny2Mod.MODID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
public final class SanctuaryUiAssets extends SimplePreparableReloadListener<SanctuaryUiAssets.Index> {
    public record Profile(String id, String title, String role, String description, int accent,
                          ResourceLocation emblem, ResourceLocation bounty) {}
    record Index(Map<String, Profile> vendors, Map<String, ResourceLocation> sprites, NativeVendorWidgets.Definition widgets,
                 com.atlanticpho.destiny2mod.client.gui.NativeIkoraNavigation ikora,
                 com.atlanticpho.destiny2mod.client.gui.NativeVendorFooter.Definition footer,
                 Map<Long,List<ResourceLocation>> learningImages,
                 com.atlanticpho.destiny2mod.client.gui.NativeVendorLearningTooltip.Definition learningTooltip,
                 com.atlanticpho.destiny2mod.client.gui.NativeQuestJournal journal,
                 Map<String,List<FocusGroup>> focusGroups) {}
    /** Same previewVendorHash navigation and 80C0E4A9 page as the elemental vendor branches. */
    public record FocusRoute(long vendor,long entry,long previewVendor,NativeIkoraNavigation.Page page,String inventory) {}
    public record FocusGroup(String label,List<FocusRoute> routes) {}
    public static List<FocusGroup> focusGroups(String vendor){return current.focusGroups.getOrDefault(vendor,List.of());}
    private static volatile Index current = new Index(Map.of(), Map.of(), null, null, null, Map.of(), null, null, Map.of());
    private static final String DIRECTORY = "textures/gui/sprites/sanctuary";
    @SubscribeEvent public static void register(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(new SanctuaryUiAssets());
    }
    public static Profile vendor(String id) { return current.vendors.get(id); }
    public static ResourceLocation sprite(String key) { return current.sprites.get(key); }
    public static NativeVendorWidgets.Definition widgets() { return current.widgets; }
    public static com.atlanticpho.destiny2mod.client.gui.NativeIkoraNavigation ikora() { return current.ikora; }
    public static com.atlanticpho.destiny2mod.client.gui.NativeVendorFooter.Definition footer() { return current.footer; }
    public static List<ResourceLocation> learningImages(long item) { return current.learningImages.getOrDefault(item,List.of()); }
    public static com.atlanticpho.destiny2mod.client.gui.NativeVendorLearningTooltip.Definition learningTooltip() { return current.learningTooltip; }
    public static com.atlanticpho.destiny2mod.client.gui.NativeQuestJournal journal() { return current.journal; }
    @Override protected Index prepare(ResourceManager manager, ProfilerFiller profiler) {
        var sprites = new HashMap<String, ResourceLocation>();
        for(var id:manager.listResources(DIRECTORY, id -> id.getNamespace().equals(Destiny2Mod.MODID) && id.getPath().endsWith(".png")).keySet()){
            String name = id.getPath().substring(DIRECTORY.length() + 1, id.getPath().length() - 4);
                    sprites.put(name, id.withPath("sanctuary/" + name));
        }
        var profiles = new HashMap<String, Profile>();
        var definition = ResourceLocation.parse("destiny2mod:sanctuary/vendor_ui.json");
        try (var reader = manager.getResourceOrThrow(definition).openAsReader()) {
            for (var value : JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("vendors")) {
                var row = value.getAsJsonObject();
                String id = row.get("id").getAsString();
                var emblem = ResourceLocation.parse(row.get("emblem").getAsString());
                var bounty = row.has("bounty") ? ResourceLocation.parse(row.get("bounty").getAsString()) : null;
                int accent = 0xff000000 | Integer.parseUnsignedInt(row.get("accent").getAsString().replace("#", ""), 16);
                profiles.put(id, new Profile(id, row.get("title").getAsString(), row.get("role").getAsString(),
                        row.get("description").getAsString(), accent, emblem, bounty));
            }
        } catch (IOException error) { throw new UncheckedIOException("Reading " + definition, error); }
        var widgetSource=ResourceLocation.parse("destiny2mod:sanctuary/native_widgets.json");
        NativeVendorWidgets.Definition widgets;
        try(var reader=manager.getResourceOrThrow(widgetSource).openAsReader()) {
            widgets=NativeVendorWidgets.prepare(JsonParser.parseReader(reader).getAsJsonObject(),sprites);
        }catch(IOException error){throw new UncheckedIOException("Reading "+widgetSource,error);}
        var navigation=ResourceLocation.parse("destiny2mod:sanctuary/ikora_navigation.json");
        com.atlanticpho.destiny2mod.client.gui.NativeIkoraNavigation ikora;
        try(var reader=manager.getResourceOrThrow(navigation).openAsReader()) {
            ikora=com.atlanticpho.destiny2mod.client.gui.NativeIkoraNavigation.prepare(JsonParser.parseReader(reader).getAsJsonObject());
        }catch(IOException error){throw new UncheckedIOException("Reading "+navigation,error);}
        var focusGroups=new HashMap<String,List<FocusGroup>>();
        var navigationSource=ResourceLocation.parse("destiny2mod:sanctuary/armor_navigation.json");
        try(var reader=manager.getResourceOrThrow(navigationSource).openAsReader()){
            for(var vendor:JsonParser.parseReader(reader).getAsJsonObject().entrySet()){
                var grouped=new java.util.LinkedHashMap<String,List<FocusRoute>>();
                for(var value:vendor.getValue().getAsJsonArray()){
                    var row=value.getAsJsonObject();
                    var icon=row.get("icon").getAsString();
                    long id=row.get("entry").getAsLong();
                    var labels=new ArrayList<String>(row.getAsJsonArray("labels").size());
                    for(var label:row.getAsJsonArray("labels"))labels.add(label.getAsString());
                    var page=new NativeIkoraNavigation.Page(icon,row.get("title").getAsString(),row.get("description").getAsString(),List.copyOf(labels));
                    String inventory=row.get("inventory").getAsString();
                    grouped.computeIfAbsent(row.get("category").getAsString(),k->new ArrayList<>()).add(
                            new FocusRoute(row.get("vendor").getAsLong(),id,row.get("preview_vendor").getAsLong(),page,inventory));
                }
                focusGroups.put(vendor.getKey(),grouped.entrySet().stream().map(e->new FocusGroup(e.getKey(),List.copyOf(e.getValue()))).toList());
            }
        }catch(IOException error){throw new UncheckedIOException("Reading "+navigationSource,error);}
        var footerSource=ResourceLocation.parse("destiny2mod:sanctuary/native_footer.json");
        com.atlanticpho.destiny2mod.client.gui.NativeVendorFooter.Definition footer;
        try(var reader=manager.getResourceOrThrow(footerSource).openAsReader()) {
            footer=com.atlanticpho.destiny2mod.client.gui.NativeVendorFooter.prepare(JsonParser.parseReader(reader).getAsJsonObject());
        }catch(IOException error){throw new UncheckedIOException("Reading "+footerSource,error);}
        var learningImages=new HashMap<Long,List<ResourceLocation>>();
        var learningSource=ResourceLocation.parse("destiny2mod:sanctuary/learning_item_images.json");
        try(var reader=manager.getResourceOrThrow(learningSource).openAsReader()) {
            var items=JsonParser.parseReader(reader).getAsJsonObject().getAsJsonObject("items");
            for(var entry:items.entrySet()) {
                var layers=new ArrayList<ResourceLocation>(entry.getValue().getAsJsonObject().getAsJsonArray("layers").size());
                for(var layer:entry.getValue().getAsJsonObject().getAsJsonArray("layers")) {
                    String name=layer.getAsJsonObject().get("sprite").getAsString();
                    var sprite=sprites.get(name);
                    layers.add(sprite);
                }
                learningImages.put(Long.parseLong(entry.getKey()),List.copyOf(layers));
            }
        }catch(IOException error){throw new UncheckedIOException("Reading "+learningSource,error);}
        var tooltipSource=ResourceLocation.parse("destiny2mod:sanctuary/vendor_learning_tooltip.json");
        com.atlanticpho.destiny2mod.client.gui.NativeVendorLearningTooltip.Definition learningTooltip;
        try(var reader=manager.getResourceOrThrow(tooltipSource).openAsReader()) {
            learningTooltip=com.atlanticpho.destiny2mod.client.gui.NativeVendorLearningTooltip.prepare(JsonParser.parseReader(reader).getAsJsonObject());
        }catch(IOException error){throw new UncheckedIOException("Reading "+tooltipSource,error);}
        var journalSource=ResourceLocation.parse("destiny2mod:sanctuary/quest_journal.json");
        com.atlanticpho.destiny2mod.client.gui.NativeQuestJournal journal;
        try(var reader=manager.getResourceOrThrow(journalSource).openAsReader()) {
            journal=com.atlanticpho.destiny2mod.client.gui.NativeQuestJournal.prepare(JsonParser.parseReader(reader).getAsJsonObject(),sprites,manager);
        }catch(IOException error){throw new UncheckedIOException("Reading "+journalSource,error);}
        return new Index(Map.copyOf(profiles), Map.copyOf(sprites), widgets, ikora, footer, Map.copyOf(learningImages), learningTooltip, journal, Map.copyOf(focusGroups));
    }
    @Override protected void apply(Index prepared, ResourceManager manager, ProfilerFiller profiler) { current = prepared; }
}
