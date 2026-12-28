package com.atlanticpho.destiny2mod.client.sanctuary;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import net.minecraft.server.packs.resources.Resource;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.loading.json.raw.Model;
import software.bernie.geckolib.loading.json.typeadapter.KeyFramesAdapter;
import software.bernie.geckolib.loading.object.BakedModelFactory;
import software.bernie.geckolib.loading.object.GeometryTree;

/** Compare each shipped NPC against GeckoLib's general path, then simulate a reload. */
public final class NpcGeometryChecks {
    private static int bones, surfaces, faces;

    private static void check(boolean ok, String name) {
        if (!ok) throw new AssertionError(name);
    }

    private static void compare(List<GeoBone> reference, List<GeoBone> current, boolean reload)
            throws ReflectiveOperationException {
        check(reference.size() == current.size(), "bone count");
        for (int i = 0; i < reference.size(); i++) {
            var a = reference.get(i);
            var b = current.get(i);
            String name = a.getName();
            check(a != b && name.equals(b.getName()) && a.getCubes().size() == b.getCubes().size()
                && a.getPivotX() == b.getPivotX() && a.getPivotY() == b.getPivotY() && a.getPivotZ() == b.getPivotZ()
                && a.getRotationVector().equals(b.getRotationVector())
                && a.getPositionVector().equals(b.getPositionVector())
                && a.getScaleVector().equals(b.getScaleVector()), name);
            if (!reload) bones++;
            for (int k = 0; k < a.getCubes().size(); k++) {
                var x = a.getCubes().get(k).quads();
                var y = b.getCubes().get(k).quads();
                check(x != y && x.length == y.length, name);
                for (int m = 0; m < x.length; m++) {
                    check(x[m].direction() == y[m].direction() && x[m].normal().equals(y[m].normal())
                        && x[m].normal() != y[m].normal() && Arrays.equals(x[m].vertices(), y[m].vertices()), name);
                }
                if (x[0].vertices()[0].position() instanceof NpcMeshFactory.Surface source) {
                    var target = (NpcMeshFactory.Surface)y[0].vertices()[0].position();
                    check(source != target && (source.mesh == target.mesh) == reload, name);
                    if (!reload) {
                        surfaces++;
                        faces += x.length;
                        for (var field : source.mesh.getClass().getDeclaredFields()) {
                            if (!field.getType().isArray()) continue;
                            field.setAccessible(true);
                            check(java.util.Objects.deepEquals(field.get(source.mesh), field.get(target.mesh)),
                                name + " " + field.getName());
                        }
                    }
                }
            }
            compare(a.getChildBones(), b.getChildBones(), reload);
        }
    }

    private static void changedInput(Path path, NpcMeshFactory factory) throws Exception {
        String json = Files.readString(path);
        var first = NpcGeometry.prepare(new Resource(null, () -> Files.newInputStream(path)), factory);
        var edited = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
        var bones = edited.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones");
        String name = null;
        for (var element : bones) {
            var bone = element.getAsJsonObject();
            if (!bone.has("poly_mesh")) continue;
            name = bone.get("name").getAsString();
            var coords = bone.getAsJsonObject("poly_mesh").getAsJsonArray("positions");
            for (int i = 0; i < coords.size(); i += 3)
                coords.set(i, new com.google.gson.JsonPrimitive(coords.get(i).getAsDouble() + 1.0));
            break;
        }
        var bytes = edited.toString().getBytes(java.nio.charset.StandardCharsets.UTF_8);
        var opens = new java.util.concurrent.atomic.AtomicInteger();
        var changing = new Resource(null, () -> opens.incrementAndGet() == 1
            ? new java.io.ByteArrayInputStream(bytes) : Files.newInputStream(path));
        try {
            NpcGeometry.prepare(changing, factory);
            throw new AssertionError("mixed resource versions");
        } catch (java.io.UncheckedIOException expected) {
            check(expected.getMessage().contains("changed during preparation"), "unexpected version error");
        }
        var stable = new Resource(null, () -> new java.io.ByteArrayInputStream(bytes));
        var next = NpcGeometry.prepare(stable, factory);
        var a = first.getBone(name).orElseThrow().getCubes().getLast().quads()[0].vertices()[0].position();
        var b = next.getBone(name).orElseThrow().getCubes().getLast().quads()[0].vertices()[0].position();
        check(Math.abs(b.x - a.x - 1f) < 0.00001f, "stale NPC geometry");
        compare(next.topLevelBones(), NpcGeometry.prepare(stable, factory).topLevelBones(), true);
    }

    public static void main(String[] args) throws Exception {
        var factory = new NpcMeshFactory(BakedModelFactory.DEFAULT_FACTORY);
        try (var paths = Files.list(Path.of(args[0]).resolve("destiny2mod/geo/npc"))) {
            var files = paths.filter(p -> p.toString().endsWith(".geo.json")).sorted().toList();
            for (var path : files) {
                var input = new Resource(null, () -> Files.newInputStream(path));
                var model = KeyFramesAdapter.GEO_GSON.fromJson(Files.readString(path), Model.class);
                var reference = factory.constructGeoModel(GeometryTree.fromModel(model));
                var initial = NpcGeometry.prepare(input, factory);
                compare(reference.topLevelBones(), initial.topLevelBones(), false);
                var other = NpcGeometry.prepare(input, factory);
                compare(initial.topLevelBones(), other.topLevelBones(), true);
            }
            check(surfaces > 0, "no meshes");
            changedInput(files.getFirst(), factory);
            System.out.printf("PASS npc=%d bones=%d surfaces=%d quads=%d%n", files.size(), bones, surfaces, faces);
        }
    }
}
