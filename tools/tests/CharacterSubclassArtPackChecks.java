package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import javax.imageio.ImageIO;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.resources.MultiPackResourceManager;
import net.minecraft.util.profiling.InactiveProfiler;

/** The fixture images are one-pixel identities, written only under a caller-provided temporary pack. */
public final class CharacterSubclassArtPackChecks {
    private record Slot(String path, String tag) {}
    private static final List<Slot> SLOTS = List.of(
        new Slot("arc", "80deca81"), new Slot("solar", "80dec225"), new Slot("void", "80deb75b"),
        new Slot("stasis", "80de92e8"), new Slot("strand", "80dedad8"),
        new Slot("prismatic/background", "80df00b8"), new Slot("prismatic/titan", "80df00bf"),
        new Slot("prismatic/hunter", "80df00bb"), new Slot("prismatic/warlock", "80df00b3"),
        new Slot("marker/normal", "80c0e2a2"), new Slot("marker/titan", "80c0e29b"),
        new Slot("marker/hunter", "80c0e29e"), new Slot("marker/warlock", "80c0e2a0"),
        new Slot("decoration/dark_lattice", "80c248b8"),
        new Slot("decoration/dark_outline", "80c248bb"),
        new Slot("decoration/dark_double", "80c248bc"),
        new Slot("decoration/light_orbits", "80c248be"),
        new Slot("decoration/light_ticks", "80c248c0"),
        new Slot("decoration/light_rings", "80c248c3"),
        new Slot("decoration/light_dotted", "80c248c4"),
        new Slot("decoration/light_radial", "80c248c6"),
        new Slot("decoration/light_arcs", "80c248c8"),
        new Slot("decoration/flyout_outline", "80c248cc"),
        new Slot("decoration/collapsed_diamond", "80a9f9e6"),
        new Slot("decoration/prism_glow", "80a9f49e"),
        new Slot("decoration/prism_halo", "80c248aa"),
        new Slot("decoration/tooltip_element_0", "80a9f51c"),
        new Slot("decoration/tooltip_element_1", "80a9f51d"),
        new Slot("decoration/tooltip_element_2", "80a9f520"),
        new Slot("decoration/tooltip_element_3", "80a9f521"),
        new Slot("decoration/tooltip_element_4", "80a9f523"),
        new Slot("decoration/tooltip_element_5", "80a9f526"),
        new Slot("decoration/tooltip_element_6", "80a9f527"),
        new Slot("decoration/tooltip_prism_titan", "80a9f52b"),
        new Slot("decoration/tooltip_prism_hunter", "80a9f52d"),
        new Slot("decoration/tooltip_prism_warlock", "80a9f52f"),
        new Slot("decoration/tooltip_banner_gradient", "80a9f4ab"));
    private static final Path BASE = Path.of("src/main/resources");
    private static final String FOLDER = "assets/destiny2mod/textures/gui/subclass_card";
    private static final int NAMED = 0xff331100;
    private static final int TAGGED = 0xff77aa00;

    private static void equal(Object expected, Object actual, String message) {
        if (!Objects.equals(expected, actual)) throw new AssertionError(message + ": " + expected + " != " + actual);
    }

    private static String name(Slot slot, boolean tagged) {
        return tagged ? "source/" + slot.tag : slot.path;
    }

    private static void createPack(Path root, boolean tagged) throws IOException {
        for (int i = 0; i < SLOTS.size(); i++) {
            Path image = root.resolve(FOLDER).resolve(name(SLOTS.get(i), tagged) + ".png");
            Files.createDirectories(image.getParent());
            var pixel = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
            pixel.setRGB(0, 0, (tagged ? TAGGED : NAMED) | i);
            if (!ImageIO.write(pixel, "PNG", image.toFile())) throw new IOException("Missing PNG encoder");
        }
    }

    private static MultiPackResourceManager open(Path... roots) {
        List<PackResources> packs = new ArrayList<>();
        for (Path root : roots) {
            String id = root.getFileName().toString();
            var info = new PackLocationInfo(id, Component.literal(id), PackSource.DEFAULT, Optional.empty());
            packs.add(new PathPackResources(info, root));
        }
        return new MultiPackResourceManager(PackType.CLIENT_RESOURCES, packs);
    }

    private record Production(int count, CharacterSubclassArt cards, Map<Long,String> inventory,
                              List<GuardianElementStyle> hud, ResourceLocation guard) {}

    private static Production check(int mode, Path... roots) throws IOException {
        try (var resources = open(roots)) {
            var loader = new GuardianSkillIcons();
            var prepared = loader.prepare(resources, InactiveProfiler.INSTANCE);
            loader.apply(prepared, resources, InactiveProfiler.INSTANCE);
            var cards = GuardianSkillIcons.characterCards();
            Map<String,ResourceLocation> expected = new HashMap<>();
            for (int i = 0; i < SLOTS.size(); i++) {
                Slot slot = SLOTS.get(i);
                String key = name(slot, mode == TAGGED);
                var sprite = ResourceLocation.fromNamespaceAndPath("destiny2mod", "subclass_card/" + key);
                var file = sprite.withPath("textures/gui/" + sprite.getPath() + ".png");
                var image = resources.getResource(file);
                if (mode != 0) {
                    try (var stream = image.orElseThrow().open()) {
                        equal(mode | i, ImageIO.read(stream).getRGB(0, 0), "pack priority for " + slot.path);
                    }
                }
                if (image.isPresent()) expected.put(slot.path, sprite);
                equal(null, GuardianSkillIcons.sprite("subclass_card/" + key), "Card leaked into HUD skills");
            }
            equal(expected.get("prismatic/background"), cards.prismBackground(), "Prismatic background");
            for (var kind : GuardianClass.values()) {
                var job = kind.getSerializedName();
                for (var element : GuardianElement.values()) {
                    String role = element == GuardianElement.PRISMATIC ? "prismatic/" + job : element.getSerializedName();
                    equal(expected.get(role), cards.face(kind, element), job + "/" + role);
                }
                equal(expected.get("marker/normal"), cards.switchMarker(kind, false), "Return to ordinary family");
                equal(expected.get("marker/" + job), cards.switchMarker(kind, true), "Switch to Prismatic " + job);
            }
            var hud = new ArrayList<GuardianElementStyle>();
            for (var element : GuardianElement.values()) hud.add(GuardianElementStyle.of(element));
            return new Production(expected.size(), cards, prepared.inventory(), hud, GuardianSkillIcons.sprite("sword_guard"));
        }
    }

    private static void checkHud(Production base, Production other) {
        equal(base.inventory, other.inventory, "Combat skill identities changed");
        equal(base.hud, other.hud, "Six combat element sprites changed");
        equal(base.guard, other.guard, "Guard HUD sprite changed");
    }

    public static void main(String[] args) throws IOException {
        var temp = Path.of(args[0]);
        Path named = temp.resolve("named"), tagged = temp.resolve("tagged");
        createPack(named, false);
        createPack(tagged, true);
        var base = check(0, BASE);
        equal(SLOTS.size(), base.count, "Bundled character card artwork");
        if (base.guard == null || base.inventory.isEmpty()) throw new AssertionError("Missing baseline combat art");
        var byName = check(NAMED, BASE, named);
        var byTag = check(TAGGED, BASE, named, tagged);
        equal(SLOTS.size(), byName.count, "All named slots");
        equal(SLOTS.size(), byTag.count, "All tag slots");
        checkHud(base, byName);
        checkHud(base, byTag);
        equal(byName, check(NAMED, BASE, named), "Unloading tag pack restored named artwork");
        equal(base, check(0, BASE), "Unloading both packs restored production");
        System.out.printf("PASS CharacterSubclassArtPackChecks: %d bundled roles and their named/tag-named fixture images, "
                + "5 real reloads, 3 classes, %d stable HUD inventory bindings and 6 stable combat styles.%n", base.count, base.inventory.size());
    }
}
