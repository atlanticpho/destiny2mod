package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.resource.manager.PreparedContent;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.atlanticpho.destiny2mod.resource.manager.GeometryReader;
import com.atlanticpho.destiny2mod.resource.manager.ResourceNumbers;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.server.packs.resources.Resource;
import software.bernie.geckolib.cache.object.BakedGeoModel;
import software.bernie.geckolib.loading.json.raw.Model;
import software.bernie.geckolib.loading.json.typeadapter.KeyFramesAdapter;
import software.bernie.geckolib.loading.object.GeometryTree;

/**
 * Decoder for the bundled Sanctuary exporter. Keep GeckoLib's skeleton decoder
 * and factory, but stream the dense, normalized poly_mesh data directly into
 * indexed meshes. Resource pack overrides go through GeckoLib's general loader.
 */
public final class NpcGeometry {
    private static final PreparedContent<NpcGeometry> CONTENT = new PreparedContent<>();
    private final JsonObject skeleton = new JsonObject();
    private final Map<String, NpcMeshFactory.Topology> surfaces = new HashMap<>();

    public static BakedGeoModel prepare(String key,Resource resource, NpcMeshFactory factory) {
        try {
            PreparedContent.Decoder<NpcGeometry,IOException> decode=()->{
                try(var reader=new GeometryReader(resource.openAsReader())){return new NpcGeometry(reader);}
            };
            var definition=CONTENT.resolve(key,decode);
            return definition.bake(factory);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private BakedGeoModel bake(NpcMeshFactory factory) {
        // Bones, snapshots, quad vectors and cube lists are mutable per generation.
        Model model = KeyFramesAdapter.GEO_GSON.fromJson(skeleton, Model.class);
        var tree = GeometryTree.fromModel(model);
        var baked = factory.constructGeoModel(tree);
        surfaces.forEach((name, surface) ->
            baked.getBone(name).orElseThrow().getCubes().add(surface.cube(this)));
        return baked;
    }

    private NpcGeometry(JsonReader in) throws IOException {
        in.beginObject();
        while (in.hasNext()) {
            String key = in.nextName();
            if (!key.equals("minecraft:geometry")) {
                skeleton.add(key, JsonParser.parseReader(in));
                continue;
            }
            var geometries = new JsonArray();
            var geometry = new JsonObject();
            in.beginArray();
            in.beginObject();
            while (in.hasNext()) {
                String property = in.nextName();
                geometry.add(property, property.equals("bones") ? readBones(in) : JsonParser.parseReader(in));
            }
            in.endObject();
            in.endArray();
            geometries.add(geometry);
            skeleton.add(key, geometries);
        }
        in.endObject();
    }

    private JsonArray readBones(JsonReader in) throws IOException {
        var bones = new JsonArray();
        in.beginArray();
        while (in.hasNext()) {
            var bone = new JsonObject();
            NpcMeshFactory.Topology mesh = null;
            in.beginObject();
            while (in.hasNext()) {
                String key = in.nextName();
                if (key.equals("poly_mesh")) mesh = readMesh(in);
                else bone.add(key, JsonParser.parseReader(in));
            }
            in.endObject();
            if(mesh!=null)surfaces.put(bone.get("name").getAsString(),mesh);
            bones.add(bone);
        }
        in.endArray();
        return bones;
    }

    private static float[] readFloats(JsonReader in) throws IOException {
        float[] values = ResourceNumbers.floats(in, true);
        return values;
    }

    private static NpcMeshFactory.Topology readMesh(JsonReader in) throws IOException {
        float[] points = null, normals = null, tex = null;
        boolean normalized = false;
        var p = new IntArrayList();
        var n = new IntArrayList();
        var t = new IntArrayList();
        in.beginObject();
        while (in.hasNext()) {
            switch (in.nextName()) {
                case "positions" -> points = readFloats(in);
                case "normals" -> normals = readFloats(in);
                case "uvs" -> tex = readFloats(in);
                case "normalized_uvs" -> normalized = in.nextBoolean();
                case "polys" -> {
                    in.beginArray();
                    while (in.hasNext()) {
                        in.beginArray();
                        for (int i = 0; i < 4; i++) {
                            in.beginArray();
                            p.add(in.nextInt());
                            n.add(in.nextInt());
                            t.add(in.nextInt());
                            in.endArray();
                        }
                        in.endArray();
                    }
                    in.endArray();
                }
                default -> throw new IOException("Unexpected NPC mesh field");
            }
        }
        in.endObject();
        if (!normalized || points == null || normals == null || tex == null || tex.length % 2 != 0 || p.isEmpty())
            throw new IOException("Incomplete NPC mesh");
        var uv = new float[2 * p.size()];
        for (int k = 0; k < p.size(); k++) {
            int offset = 2 * java.util.Objects.checkIndex(t.getInt(k), tex.length / 2);
            uv[2*k] = tex[offset];
            uv[2*k+1] = tex[offset+1];
        }
        return NpcMeshFactory.topology(points, normals, p.toIntArray(), n.toIntArray(), uv);
    }
}
