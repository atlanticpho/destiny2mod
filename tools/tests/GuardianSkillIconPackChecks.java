package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import java.awt.image.BufferedImage;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import javax.imageio.ImageIO;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;

/** Run with a temporary pack directory. Exercise the same resource-manager path as client reload. */
public final class GuardianSkillIconPackChecks {
    private static Map<Long,String> reload(Path pack) {
        var base = new PackLocationInfo("project", Component.literal("project"), PackSource.DEFAULT, Optional.empty());
        var fixture = new PackLocationInfo("fixture", Component.literal("fixture"), PackSource.DEFAULT, Optional.empty());
        try (var resources = new MultiPackResourceManager(PackType.CLIENT_RESOURCES, List.of(
                new PathPackResources(base, Path.of("src/main/resources")), new PathPackResources(fixture, pack)))) {
            var loader = new GuardianSkillIcons();
            var prepared = loader.prepare(resources, InactiveProfiler.INSTANCE);
            loader.apply(prepared, resources, InactiveProfiler.INSTANCE);
            var choice = GuardianSkillIcons.selectedChoice(GuardianClass.HUNTER, GuardianElement.PRISMATIC, 4, 4);
            if (choice == null || choice.title().isBlank() || !choice.icon().equals(GuardianSkillIcons.icon(4051767608L))) {
                throw new AssertionError("Equipped Prismatic Duskfield choice lost its inventory binding");
            }
            if (!choice.icon().isEmpty() && !GuardianSkillIcons.sprite(choice.icon()).getPath().equals("ability/" + choice.icon())) {
                throw new AssertionError("Equipped skill did not resolve to its GUI atlas sprite");
            }
            return prepared.inventory();
        }
    }

    private static void fixture(Path directory, String slug) throws Exception {
        var image = new BufferedImage(2, 2, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(0, 0, 0xff36a97e);
        var file = directory.resolve(slug + ".png");
        Files.createDirectories(file.getParent());
        ImageIO.write(image, "png", file.toFile());
    }

    private static void changed(Map<Long,String> before, Map<Long,String> after, String slug, Set<Long> expected) {
        var keys = new HashSet<>(after.keySet());
        keys.removeIf(key -> java.util.Objects.equals(before.get(key), after.get(key)));
        if (!keys.equals(expected) || !after.keySet().containsAll(before.keySet())
                || !expected.stream().allMatch(id -> slug.equals(after.get(id)))) {
            throw new AssertionError("Unexpected bindings for " + slug + ": " + keys);
        }
    }

    private static void checkVoidSlot(int slot, int index, long hash) {
        var choice = GuardianSkillIcons.selectedChoice(GuardianClass.HUNTER, GuardianElement.VOID, slot, index);
        String slug = GuardianSkillIcons.icon(hash);
        if (choice == null || choice.title().isBlank() || !slug.equals(choice.icon())
                || slug.isBlank()
                || !GuardianSkillIcons.sprite(slug).getPath().equals("ability/" + slug)) {
            throw new AssertionError("Incorrect selected slot or atlas sprite for " + hash);
        }
    }

    public static void main(String[] args) throws Exception {
        Path pack = Path.of(args[0]);
        Path images = Files.createDirectories(pack.resolve("assets/destiny2mod/textures/gui/inspect/icons/ability"));
        var base = reload(pack);
        if (base.size() != 435) throw new AssertionError("Bundled inventory coverage: " + base.size());
        var expectedBackground = new java.util.HashMap<Long,Boolean>();
        for (var element : GuardianElement.values()) {
            var source = Path.of("src/main/resources/assets/destiny2mod/native_skills/" + element.getSerializedName() + "_skill_icons.json");
            var data = com.google.gson.JsonParser.parseString(Files.readString(source)).getAsJsonObject();
            for (var group : List.of("icons","passive_icons","display_icons","empty_icons")) {
                if (!data.has(group)) continue;
                for (var value : data.getAsJsonArray(group)) {
                    var row = value.getAsJsonObject();
                    expectedBackground.put(row.get("inventory_hash").getAsLong(),row.has("native_background"));
                }
            }
        }
        for (var entry : base.entrySet()) {
            boolean actual = GuardianSkillIcons.background(entry.getValue()) != null;
            if (actual != expectedBackground.get(entry.getKey()))
                throw new AssertionError("Original background admission changed for " + entry.getKey());
            if (GuardianSkillIcons.tooltip(entry.getKey()) == null)
                throw new AssertionError("Missing original tooltip for " + entry.getKey());
        }
        var pageData = com.google.gson.JsonParser.parseString(Files.readString(
                Path.of("src/main/resources/assets/destiny2mod/native_skills/subclass_pages.json"))).getAsJsonObject();
        for (var value : pageData.getAsJsonArray("branches")) {
            var row = value.getAsJsonObject();
            var kind = GuardianClass.valueOf(row.get("class").getAsString().toUpperCase(java.util.Locale.ROOT));
            var element = GuardianElement.valueOf(row.get("element").getAsString().toUpperCase(java.util.Locale.ROOT));
            var header = GuardianSkillIcons.pageHeader(kind,element);
            if (header == null || header.inventoryHash() != row.get("inventory_hash").getAsLong()
                    || !header.title().equals(row.get("title").getAsString())
                    || !header.subtitle().equals(row.get("subtitle").getAsString())
                    || !header.description().equals(row.get("description").getAsString()))
                throw new AssertionError("Original subclass header binding missing " + kind + "/" + element);
            if (header.superPerks().size() != row.getAsJsonArray("super_perks").size())
                throw new AssertionError("Duplicate or missing branch perk identities " + kind + "/" + element);
            for (var perkValue : row.getAsJsonArray("super_perks")) {
                var perk = perkValue.getAsJsonObject();
                var actual = header.superPerks().get(perk.get("super_inventory_hash").getAsLong());
                var source = GuardianSkillIcons.tooltip(perk.get("text_source_inventory_hash").getAsLong()).sections().stream()
                        .filter(section -> section.kind().equals("description")).findFirst().orElseThrow();
                if (actual == null || !actual.kind().equals("perk") || !actual.runs().equals(source.runs())
                        || !actual.icon().toString().equals(perk.get("icon_sprite").getAsString()))
                    throw new AssertionError("Native branch perk text/icon identity lost " + kind + "/" + element);
            }
        }
        for (var entry : pageData.getAsJsonObject("labels").entrySet()) {
            if (!GuardianSkillIcons.pageLabel(entry.getKey()).equals(entry.getValue().getAsJsonObject().get("text").getAsString()))
                throw new AssertionError("Original subclass section label missing " + entry.getKey());
        }
        for (var kind : GuardianClass.values()) for (var element : GuardianElement.values()) {
            if (GuardianSkillIcons.pageHeader(kind,element) == null)
                throw new AssertionError("Missing subclass page " + kind + "/" + element);
            for (boolean fragment : new boolean[]{false,true}) {
                var empty = GuardianSkillIcons.emptyChoice(kind,element,fragment);
                if (empty == null || empty.icon().isBlank() || empty.title().isBlank())
                    throw new AssertionError("Missing original initial plug " + kind + "/" + element + "/" + fragment);
            }
            var display = GuardianSkillIcons.displayChoices(kind,element);
            if (display.length != (element == GuardianElement.PRISMATIC ? 2 : 0))
                throw new AssertionError("Prismatic display sockets leaked to another branch");
        }
        var fists = GuardianSkillIcons.tooltip(119041299L);
        var actions = fists.sections().stream().flatMap(section -> section.runs().stream())
                .filter(run -> run.inputAction() >= 0).map(GuardianSkillIcons.TooltipRun::inputAction).toList();
        if (!actions.equals(List.of(0x15,0x10))) throw new AssertionError("Native Fists light/heavy input parameters were lost: " + actions);
        checkVoidSlot(0, 0, 2722573683L);
        checkVoidSlot(1, 1, 2816982785L);
        checkVoidSlot(3, 0, 1139822081L);
        checkVoidSlot(4, 0, 1016030582L);
        if (!base.containsKey(2722573681L) || base.get(2722573681L).equals(base.get(2722573683L)))
            throw new AssertionError("Shadowshot variants must have their own original images");
        for (long hash : new long[]{187655373L, 1727069364L, 83039194L}) {
            if (!base.containsKey(hash) || GuardianSkillIcons.sprite(base.get(hash)) == null)
                throw new AssertionError("Missing original passive image " + hash);
        }
        String single = "1399218";
        fixture(images, single);
        var one = reload(pack);
        changed(base, one, single, Set.of(1399218L));
        if (GuardianSkillIcons.background(single) != null)
            throw new AssertionError("Per-item replacement inherited the original background");
        String shared = base.values().stream().filter(slug -> base.values().stream()
                .filter(slug::equals).count() > 1).findFirst().orElseThrow();
        fixture(images, shared);
        var two = reload(pack);
        if (!one.equals(two)) throw new AssertionError("Shared image override changed item identities");
        // Resource-pack priority also applies when the same sprite name is kept.
        var info = new PackLocationInfo("fixture", Component.literal("fixture"), PackSource.DEFAULT, Optional.empty());
        try (var resources = new MultiPackResourceManager(PackType.CLIENT_RESOURCES,
                List.of(new PathPackResources(info, pack)))) {
            var file = GuardianSkillIcons.texture(shared);
            try (var stream = resources.getResource(file).orElseThrow().open()) {
                if (ImageIO.read(stream).getRGB(0, 0) != 0xff36a97e)
                    throw new AssertionError("Shared source override did not resolve its image");
            }
        }
        fixture(images, "1399216");
        changed(two, reload(pack), "1399216", Set.of(1399216L));
        Files.delete(images.resolve("1399216.png"));
        Files.delete(images.resolve(shared + ".png"));
        Files.delete(images.resolve(single + ".png"));
        if (!reload(pack).equals(base)) throw new AssertionError("Removed resource-pack bindings survived reload");
        System.out.println("PASS GuardianSkillIconPackChecks: 435 bundled inventory bindings; four selected Void slots, "
                + "three passive sources, original foreground/background pairs, distinct Shadowshot variants, "
                + "shared source override, per-item override isolated, removed pack restored baseline");
    }
}
