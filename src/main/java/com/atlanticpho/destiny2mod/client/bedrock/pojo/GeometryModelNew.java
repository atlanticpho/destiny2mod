package com.atlanticpho.destiny2mod.client.bedrock.pojo;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import java.util.ArrayList;
import java.util.function.BiFunction;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockCube;
import java.util.IdentityHashMap;
import java.util.Map;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.PreparedPolyMesh;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.client.resource.pojo.model.GeometryModelNew 逐字一致。 */
public class GeometryModelNew {
    @SerializedName("description")
    private Description description;
    @SerializedName("bones")
    @Nullable
    private List<BonesItem> bones;

    private transient Map<BonesItem, PreparedPolyMesh> polygons;
    private transient List<BedrockCube> cubes;

    /** Geometry belongs to this decoded resource. Only build it for models actually bound. */
    public synchronized List<BedrockCube> prepareCubes(BiFunction<BonesItem, CubesItem, BedrockCube> build) {
        if (cubes == null) {
            deco();
            var result = new ArrayList<BedrockCube>();
            if (bones != null) {
                for (var bone : bones) {
                    if (bone.getCubes() == null) continue;
                    for (var cube : bone.getCubes()) result.add(build.apply(bone, cube));
                }
            }
            cubes = List.copyOf(result);
        }
        return cubes;
    }

    /** Prepared once on the loader worker. Multiple displays can bind the same model. */
    public synchronized Map<BonesItem, PreparedPolyMesh> preparePolygons() {
        if (polygons == null) {
            var prepared = new IdentityHashMap<BonesItem, PreparedPolyMesh>();
            if (bones != null) {
                for (var bone : bones) {
                    var mesh = bone.getPolyMesh();
                    if (mesh != null && mesh.getPositions() != null) {
                        prepared.put(bone, new PreparedPolyMesh(bone, mesh,
                                description.getTextureWidth(), description.getTextureHeight()));
                    }
                }
            }
            polygons = Map.copyOf(prepared);
            // Commit only after every bone succeeded. A failed conversion must
            // leave all source lists intact. Further bindings use polygons.
            polygons.keySet().forEach(BonesItem::releaseMeshInput);
        }
        return polygons;
    }

    public Description getDescription() {
        return this.description;
    }

    @Nullable
    public List<BonesItem> getBones() {
        return this.bones;
    }

    public GeometryModelNew deco() {
        if (this.bones != null) {
            this.bones.forEach(bonesItem -> {
                if (bonesItem.getCubes() != null) {
                    bonesItem.getCubes().forEach(cubesItem -> {
                        if (!cubesItem.isHasMirror()) {
                            cubesItem.setMirror(bonesItem.isMirror());
                        }
                    });
                }
            });
        }
        return this;
    }
}
