package com.atlanticpho.destiny2mod.client.bedrock.tacz;

import com.atlanticpho.destiny2mod.client.render.SourceMeshSkinning;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.PolyMeshItem;
import it.unimi.dsi.fastutil.floats.FloatArrayList;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.List;

/** Read-only CPU geometry of one bone in an admitted model resource. */
public final class PreparedPolyMesh {
    static final int STRIDE = 8;
    final float[] vertexData;
    final int[] indices;
    final float minX, minY, minZ, sizeX, sizeY, sizeZ;
    final SourceMeshSkinning.Definition skinning;

    public PreparedPolyMesh(BonesItem bone, PolyMeshItem mesh, float texWidth, float texHeight) {
        List<Float> pivot = bone.getPivot();
        float pivotX = pivot == null || pivot.size() < 3 ? 0f : pivot.get(0);
        float pivotY = pivot == null || pivot.size() < 3 ? 0f : pivot.get(1);
        float pivotZ = pivot == null || pivot.size() < 3 ? 0f : pivot.get(2);

        List<List<Float>> positions = mesh.getPositions();
        List<List<Float>> normals = mesh.getNormals();
        List<List<Float>> uvs = mesh.getUvs();
        List<List<List<Integer>>> polys = mesh.getPolys();

        // 角顶点去重：同一 (position, normal, uv) 索引组合复用一个顶点
        // This builder lives for one bone only. Avoid boxed corner keys,
        // transient per-face arrays and a second set of vertex objects.
        // Common case: one vertex per position and triangular polygon rows.
        // Split normals/UVs and n-gons can still grow the buffers.
        int faces=polys==null?0:polys.size();
        int expected=positions==null?0:(int)Math.min(positions.size(),3L*faces);
        record Corner(int position,int normal,int uv) {}
        var dedup = new Object2IntOpenHashMap<Corner>(expected);
        dedup.defaultReturnValue(-1);
        var verts = new FloatArrayList(Math.multiplyExact(expected,STRIDE));
        var positionIndices = mesh.getSkinning() == null ? null : new IntArrayList(expected);
        var idx = new IntArrayList(Math.multiplyExact(faces,3));
        int[] corners = new int[4];

        if (positions != null && polys != null) {
            for (List<List<Integer>> poly : polys) {
                if (poly == null || poly.size() < 3) {
                    continue;
                }
                if (poly.size() > corners.length) corners = new int[poly.size()];
                boolean invalid = false;
                for (int i = 0; i < poly.size(); i++) {
                    List<Integer> corner = poly.get(i);
                    if (corner == null || corner.size() < 3) {
                        invalid = true;
                        break;
                    }
                    int pi = corner.get(0);
                    int ni = corner.get(1);
                    int ui = corner.get(2);
                    if (pi < 0 || pi >= positions.size()) {
                        invalid = true;
                        break;
                    }
                    var key = new Corner(pi, ni, ui);
                    int id = dedup.getInt(key);
                    if (id < 0) {
                        List<Float> p = positions.get(pi);
                        float x = p.get(0) - pivotX;
                        float y = pivotY - p.get(1);
                        float z = p.get(2) - pivotZ;
                        float nx = 0f;
                        float ny = 1f;
                        float nz = 0f;
                        if (normals != null && ni >= 0 && ni < normals.size()) {
                            List<Float> n = normals.get(ni);
                            nx = n.get(0);
                            ny = -n.get(1);
                            nz = n.get(2);
                        }
                        float u = 0f;
                        float v = 0f;
                        if (uvs != null && ui >= 0 && ui < uvs.size()) {
                            // 存原始 UV；V 翻转在渲染时按 Destiny2Mod.INVERT_MESH_V 决定，
                            // 便于用 /d2 mesh vflip 实时对比，无需重载资源。
                            u = uvs.get(ui).get(0);
                            v = uvs.get(ui).get(1);
                            if (!mesh.isNormalizedUvs()) {
                                u /= texWidth;
                                v /= texHeight;
                            }
                        }
                        id = verts.size() / STRIDE;
                        verts.add(x); verts.add(y); verts.add(z); verts.add(u); verts.add(v);
                        verts.add(nx); verts.add(ny); verts.add(nz);
                        if (positionIndices != null) positionIndices.add(pi);
                        dedup.put(key, id);
                    }
                    corners[i] = id;
                }
                if (invalid) {
                    continue;
                }
                addTriangles(corners, poly.size(), idx);
            }
        }

        this.vertexData = verts.size()==verts.elements().length ? verts.elements() : verts.toFloatArray();
        if(mesh.getSkinning()!=null && (pivotX!=0||pivotY!=0||pivotZ!=0))
            throw new IllegalArgumentException("Source weighted mesh must use a neutral host pivot");
        this.skinning=mesh.getSkinning()==null?null:new SourceMeshSkinning.Definition(mesh.getSkinning(),positions.size(),positionIndices);
        float bx0 = Float.MAX_VALUE;
        float by0 = Float.MAX_VALUE;
        float bz0 = Float.MAX_VALUE;
        float bx1 = -Float.MAX_VALUE;
        float by1 = -Float.MAX_VALUE;
        float bz1 = -Float.MAX_VALUE;
        for (int i = 0; i < vertexData.length; i += STRIDE) {
            float x = vertexData[i], y = vertexData[i+1], z = vertexData[i+2];
            if (x < bx0) bx0 = x;
            if (x > bx1) bx1 = x;
            if (y < by0) by0 = y;
            if (y > by1) by1 = y;
            if (z < bz0) bz0 = z;
            if (z > bz1) bz1 = z;
        }
        if (verts.isEmpty()) {
            this.minX = this.minY = this.minZ = 0f;
            this.sizeX = this.sizeY = this.sizeZ = 0f;
        } else {
            this.minX = bx0;
            this.minY = by0;
            this.minZ = bz0;
            this.sizeX = bx1 - bx0;
            this.sizeY = by1 - by0;
            this.sizeZ = bz1 - bz0;
        }
        this.indices = idx.size()==idx.elements().length ? idx.elements() : idx.toIntArray();
    }

    /**
     * 面三角化：先剔除退化（重复角/相邻重复），再扇形三角化。
     * 支持三角形与四边形（Meshy 会用重复首角表示退化四边形）。
     */
    private static void addTriangles(int[] clean, int count, IntArrayList out) {
        int m = 0;
        for (int k = 0; k < count; k++) {
            int v = clean[k];
            if (m == 0 || clean[m - 1] != v) {
                clean[m++] = v;
            }
        }
        if (m > 1 && clean[m - 1] == clean[0]) {
            m--;
        }
        if (m < 3) {
            return;
        }
        for (int i = 0; i < m; i++) {
            for (int j = i + 1; j < m; j++) {
                if (clean[i] == clean[j]) {
                    return;
                }
            }
        }
        for (int i = 1; i < m - 1; i++) {
            out.add(clean[0]);
            out.add(clean[i]);
            out.add(clean[i + 1]);
        }
    }

}
