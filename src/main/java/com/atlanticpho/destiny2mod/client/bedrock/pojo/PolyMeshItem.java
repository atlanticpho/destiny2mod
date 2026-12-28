package com.atlanticpho.destiny2mod.client.bedrock.pojo;

import com.google.gson.annotations.SerializedName;
import java.util.List;

/**
 * 多边形网格几何（Blockbench Meshy 插件导出的 {@code poly_mesh} 节点）。
 *
 * <p>与 Bedrock {@code cubes} 并列，挂在 {@link BonesItem} 下；同一骨骼可同时含 cubes 与 poly_mesh。
 *
 * <ul>
 *   <li>{@code positions} / {@code normals} / {@code uvs}：顶点属性池（positions 为<b>模型空间像素坐标</b>，
 *       与 bone pivot 同坐标系，构造时按 pivot 转局部坐标）。</li>
 *   <li>{@code polys}：面列表，每个面 3（三角）或 4（四边）个角，
 *       每个角为 {@code [position索引, normal索引, uv索引]}。</li>
 *   <li>{@code normalized_uvs}：true 时 uv 已归一化到 0~1；false 时需除以贴图宽高。</li>
 * </ul>
 */
public class PolyMeshItem {

    @SerializedName("normalized_uvs")
    private boolean normalizedUvs = false;
    @SerializedName("positions")
    private List<List<Float>> positions;
    @SerializedName("normals")
    private List<List<Float>> normals;
    @SerializedName("uvs")
    private List<List<Float>> uvs;
    @SerializedName("polys")
    private List<List<List<Integer>>> polys;
    @SerializedName("skinning") private Skinning skinning;
    public Skinning getSkinning(){return skinning;}
    /** Source weights survive atlas/UV splits; bind matrices use JSON model pixels. */
    public static final class Skinning {
        public int schema;
        public String space;
        public String bind_axes;
        public List<String> bones;
        public List<List<Float>> inverse_bind;
        public List<List<List<Float>>> weights;
    }

    public boolean isNormalizedUvs() {
        return this.normalizedUvs;
    }

    public List<List<Float>> getPositions() {
        return this.positions;
    }

    public List<List<Float>> getNormals() {
        return this.normals;
    }

    public List<List<Float>> getUvs() {
        return this.uvs;
    }

    public List<List<List<Integer>>> getPolys() {
        return this.polys;
    }

    /** 顶点数（用于容量预估与日志）。 */
    public int vertexCount() {
        return this.positions == null ? 0 : this.positions.size();
    }

    /** 面数。 */
    public int polyCount() {
        return this.polys == null ? 0 : this.polys.size();
    }
}
