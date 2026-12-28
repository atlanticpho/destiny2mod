package com.atlanticpho.destiny2mod.client.bedrock.pojo;

import com.google.gson.annotations.SerializedName;
import java.util.List;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.client.resource.pojo.model.BonesItem 逐字一致。 */
public class BonesItem {
    @SerializedName("cubes")
    private List<CubesItem> cubes;
    @SerializedName("name")
    private String name;
    @SerializedName("pivot")
    private List<Float> pivot;
    @SerializedName("rotation")
    private List<Float> rotation;
    @SerializedName("parent")
    private String parent;
    @SerializedName("mirror")
    private boolean mirror = false;
    /** W-mesh：Blockbench Meshy 导出的多边形网格（与 cubes 并存）。 */
    @SerializedName("poly_mesh")
    private PolyMeshItem polyMesh;

    @SerializedName("source_part_flags")
    private Integer sourcePartFlags;

    @Nullable
    public Integer getSourcePartFlags() { return sourcePartFlags; }

    @Nullable
    public List<CubesItem> getCubes() {
        return this.cubes;
    }

    @Nullable
    public PolyMeshItem getPolyMesh() {
        return this.polyMesh;
    }

    // The mesh is decoder input. GeometryModelNew owns the compiled vertices,
    // indices and skinning after a successful, complete preparation.
    void releaseMeshInput() {
        polyMesh = null;
    }

    public String getName() {
        return this.name;
    }

    public List<Float> getPivot() {
        return this.pivot;
    }

    public List<Float> getRotation() {
        return this.rotation;
    }

    public String getParent() {
        return this.parent;
    }

    public boolean isMirror() {
        return this.mirror;
    }

    public String toString() {
        return "BonesItem{cubes = '" + this.cubes + "',name = '" + this.name + "',pivot = '" + this.pivot + "',rotation = '" + this.rotation + "',parent = '" + this.parent + "'}";
    }
}
