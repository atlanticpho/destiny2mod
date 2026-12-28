package com.atlanticpho.destiny2mod.client.shader;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.regex.*;

/** D2 shader synth (RS6 port, no MC deps, CLI + runtime shared). */
public class D2ShaderSynth {
    private static final String[] FACES={"north","south","east","west","up","down"};
    private static final String[] PART_NAMES={"Part0","Part1","Part2"};
    static float s2l(int v) { float c = v / 255f; return c <= 0.04045f ? c / 12.92f : (float) Math.pow((c + 0.055) / 1.055, 2.4); }
    static int l2s(float c) { c = Math.max(0f, Math.min(1f, c)); return Math.round((c <= 0.0031308f ? c * 12.92f : (float) (1.055 * Math.pow(c, 1 / 2.4) - 0.055)) * 255f); }
    static float frac(float v) { return v - (float) Math.floor(v); }

    /** 合成染色 diffuse。tris 每行 21 floats: atlasUV×6, uv1×6, origUV×6, region, partIdx, objNameIdx */
    public static BufferedImage synthDiffuse(BufferedImage baseColor, BufferedImage detail, BufferedImage dyeMask,
                                             float[][] tris, float[][] dyes, Set<Integer> partNoDye,
                                             Set<String> keepObjects, List<String> objNames,
                                             float detailScale, float detailBlend) {
        int S = baseColor.getWidth();
        BufferedImage out = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        int dS = detail.getWidth();
        for (float[] t : tris) {
            float x0 = t[0] * S, y0 = (1 - t[1]) * S, x1 = t[2] * S, y1 = (1 - t[3]) * S, x2 = t[4] * S, y2 = (1 - t[5]) * S;
            float[] dye = dyes[(int) t[18]];
            boolean partNo = partNoDye.contains((int) t[19]);
            String objName = objNames.get((int) t[20]);
            for (String keep : keepObjects) if (objName.contains(keep)) { partNo = true; break; }
            int minX = Math.max(0, (int) Math.min(x0, Math.min(x1, x2)));
            int maxX = Math.min(S - 1, (int) Math.ceil(Math.max(x0, Math.max(x1, x2))));
            int minY = Math.max(0, (int) Math.min(y0, Math.min(y1, y2)));
            int maxY = Math.min(S - 1, (int) Math.ceil(Math.max(y0, Math.max(y1, y2))));
            float d = (y1 - y2) * (x0 - x2) + (x2 - x1) * (y0 - y2);
            if (Math.abs(d) < 1e-9) continue;
            for (int y = minY; y <= maxY; y++)
                for (int x = minX; x <= maxX; x++) {
                    float fx = x + 0.5f, fy = y + 0.5f;
                    float w0 = ((y1 - y2) * (fx - x2) + (x2 - x1) * (fy - y2)) / d;
                    float w1 = ((y2 - y0) * (fx - x2) + (x0 - x2) * (fy - y2)) / d;
                    float w2 = 1 - w0 - w1;
                    if (w0 < -0.001f || w1 < -0.001f || w2 < -0.001f) continue;
                    float u0 = w0 * t[0] + w1 * t[2] + w2 * t[4];
                    float v0 = w0 * t[1] + w1 * t[3] + w2 * t[5];
                    int pc = baseColor.getRGB((int) (u0 * S) % S, (int) ((1 - v0) * S) % S);
                    if ((pc & 0xFFFFFF) == 0) continue;
                    // 染色遮罩：gstack_atlas 与输出 atlas 同空间（逐像素查询），
                    // 语义 = 有颜色（非黑）→ 染色；黑 → 保持原厂材质（已用探针穷举 8 种
                    // 查询空间/判定方向/detail 坐标组合对 mod_output_diffuse 参考图验证，此组合最优）。
                    int mv = dyeMask.getRGB(x, y);
                    boolean keep = (mv & 0xFFFFFF) == 0;
                    if (keep || partNo) { out.setRGB(x, y, pc | 0xFF000000); continue; }
                    float aR = s2l((pc >> 16) & 0xFF), aG = s2l((pc >> 8) & 0xFF), aB = s2l(pc & 0xFF);
                    // detail 平铺必须用原始 gear UV（origUV）：印花是美术按部件原始 UV 比例绘制的，
                    // 用重排堆叠坐标（uv1）采样会因堆叠空间长宽比不同把印花拉伸扭曲（黄框人物变形问题）
                    float uu = w0 * t[12] + w1 * t[14] + w2 * t[16];
                    float vv = w0 * t[13] + w1 * t[15] + w2 * t[17];
                    int dx = (int) (frac(uu * detailScale) * dS) % dS;
                    int dy = (int) ((1f - frac(vv * detailScale)) * dS) % dS;
                    if (dx < 0) dx += dS;
                    if (dy < 0) dy += dS;
                    int pd = detail.getRGB(dx, dy);
                    float dR = s2l((pd >> 16) & 0xFF), dG = s2l((pd >> 8) & 0xFF), dB = s2l(pd & 0xFF);
                    float bR = aR + (dR - aR) * detailBlend;
                    float bG = aG + (dG - aG) * detailBlend;
                    float bB = aB + (dB - aB) * detailBlend;
                    out.setRGB(x, y, (l2s(bR * dye[0]) << 16) | (l2s(bG * dye[1]) << 8) | l2s(bB * dye[2]));
                }
        }
        return out;
    }


    /** CLI: java D2ShaderSynth <inDir> <outDir> 或 geo 模式 <geo> <color> <gstack> <regions> <detail> <shaderJson> <out> [base_s] */
    public static void main(String[] a) throws Exception {
        if (a.length >= 8) {
            BufferedImage[] out;
            try (InputStream geoIn = Files.newInputStream(Paths.get(a[0]));
                 InputStream colorIn = Files.newInputStream(Paths.get(a[1]));
                 InputStream gstackIn = Files.newInputStream(Paths.get(a[2]));
                 InputStream regionsIn = Files.newInputStream(Paths.get(a[3]));
                 InputStream detailIn = Files.newInputStream(Paths.get(a[4]));
                 InputStream baseSIn = Files.newInputStream(Paths.get(a[7]))) {
                out = synthesizeGeoCoreFull(geoIn, colorIn, gstackIn, regionsIn, detailIn, baseSIn,
                    Files.readString(Paths.get(a[5])));
            }
            ImageIO.write(out[0], "png", Paths.get(a[6]).toFile());
            ImageIO.write(out[1], "png", Paths.get(a[6].replace(".png", "_s.png")).toFile());
            System.out.println("geo synth written to " + a[6] + " (+_s)");
            return;
        }
        if (a.length >= 7) {
            synthesizeGeo(Paths.get(a[0]), Paths.get(a[1]), Paths.get(a[2]), Paths.get(a[3]),
                Paths.get(a[4]), Paths.get(a[5]), Paths.get(a[6]));
            return;
        }
        synthesize(Paths.get(a[0]), Paths.get(a[1]));
    }

    /**
     * Geo 驱动合成（无 obj）：解析 bedrock geo 的逐面 UV 矩形，逐像素套用染色规则。
     * 输入全部来自 JAR（原厂色/gstack/区域遮罩贴图 + geo json）与外挂皮肤定义（dyes/detail）。
     */
    public static void synthesizeGeo(Path geoJson, Path colorPng, Path gstackPng, Path regionsPng,
                                     Path detailPng, Path shaderJson, Path outFile) throws Exception {
        BufferedImage out;
        try (InputStream geoIn = Files.newInputStream(geoJson);
             InputStream colorIn = Files.newInputStream(colorPng);
             InputStream gstackIn = Files.newInputStream(gstackPng);
             InputStream regionsIn = Files.newInputStream(regionsPng);
             InputStream detailIn = Files.newInputStream(detailPng)) {
            out = synthesizeGeoCore(geoIn, colorIn, gstackIn, regionsIn, detailIn,
                Files.readString(shaderJson));
        }
        ImageIO.write(out, "png", outFile.toFile());
        System.out.println("geo synth written to " + outFile);
    }

    /** synthesizeGeo 的内存入口（游戏运行时用，无临时文件）。 */
    public static BufferedImage synthesizeGeoCore(InputStream geoIn, InputStream colorIn, InputStream gstackIn,
                                                  InputStream regionsIn, InputStream detailIn,
                                                  String shaderJson) throws Exception {
        return synthesizeGeoCoreFull(geoIn, colorIn, gstackIn, regionsIn, detailIn, null, shaderJson)[0];
    }

    /**
     * 完整输出：[0]=diffuse, [1]=_s（R=光滑度, G=金属度, keep 区=base_s 原样）。
     * baseSIn 为 D2 原始 specular 贴图（可选）。
     */
    public static BufferedImage[] synthesizeGeoCoreFull(InputStream geoIn, InputStream colorIn, InputStream gstackIn,
                                                        InputStream regionsIn, InputStream detailIn,
                                                        InputStream baseSIn, String shaderJson) throws Exception {
        BufferedImage color = ImageIO.read(colorIn);
        BufferedImage gstack = ImageIO.read(gstackIn);
        BufferedImage regions = ImageIO.read(regionsIn);
        BufferedImage detail = ImageIO.read(detailIn);
        BufferedImage baseS = baseSIn != null ? ImageIO.read(baseSIn) : null;
        return synthesizeGeoCoreFull(geoIn,color,gstack,regions,detail,baseS,
                com.google.gson.JsonParser.parseString(shaderJson).getAsJsonObject());
    }
    public static BufferedImage[] synthesizeGeoCoreFull(InputStream geoIn, BufferedImage color, BufferedImage gstack,
            BufferedImage regions, BufferedImage detail, BufferedImage baseS, com.google.gson.JsonObject sjRoot) throws Exception {
        int S = color.getWidth();
        int dS = detail.getWidth();

        var colors = sjRoot.getAsJsonArray("dyes");
        float[][] dyes = new float[colors == null ? 0 : colors.size()][3];
        for (int i = 0; i < dyes.length; i++) {
            var rgb = colors.get(i).getAsJsonArray();
            for (int channel = 0; channel < 3; channel++) dyes[i][channel] = rgb.get(channel).getAsFloat();
        }
        float dScale = sjRoot.has("detailScale") ? sjRoot.get("detailScale").getAsFloat() : 5f;
        float dBlend = sjRoot.has("detailBlend") ? sjRoot.get("detailBlend").getAsFloat() : .5f;
        // 每槽位官方参数（来自 D2 着色器 dump）：detailBlend / roughness remap [X,Y] / metalness
        float[] slotBlend = null;
        float[][] slotRough = null;
        float[] slotMetal = null;
        {
            if (sjRoot.has("slots")) {
                var arr = sjRoot.getAsJsonArray("slots");
                int n = arr.size();
                slotBlend = new float[n];
                slotRough = new float[n][2];
                slotMetal = new float[n];
                for (int i = 0; i < n; i++) {
                    var o = arr.get(i).getAsJsonObject();
                    slotBlend[i] = o.has("detailBlend") ? o.get("detailBlend").getAsFloat() : dBlend;
                    slotRough[i][0] = 1f;
                    slotRough[i][1] = 0f;
                    if (o.has("rough")) {
                        var ra = o.getAsJsonArray("rough");
                        slotRough[i][0] = ra.get(0).getAsFloat();
                        slotRough[i][1] = ra.get(1).getAsFloat();
                    }
                    slotMetal[i] = o.has("metal") ? o.get("metal").getAsFloat() : 0f;
                }
            }
        }
        BufferedImage sOut = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        if (baseS != null) {
            for (int y = 0; y < S; y++) for (int x = 0; x < S; x++) sOut.setRGB(x, y, baseS.getRGB(x, y) & 0xFFFFFF);
        } else {
            for (int y = 0; y < S; y++) for (int x = 0; x < S; x++) sOut.setRGB(x, y, 0x800000);
        }

        com.google.gson.JsonObject geoRoot = com.google.gson.JsonParser.parseReader(
            new java.io.InputStreamReader(geoIn, StandardCharsets.UTF_8)).getAsJsonObject();
        com.google.gson.JsonObject geo = geoRoot.getAsJsonArray("minecraft:geometry")
            .get(0).getAsJsonObject();
        com.google.gson.JsonObject desc = geo.getAsJsonObject("description");
        int texW = desc != null && desc.has("texture_width") ? desc.get("texture_width").getAsInt() : S;
        int texH = desc != null && desc.has("texture_height") ? desc.get("texture_height").getAsInt() : S;
        float sx = (float) S / texW, sy = (float) S / texH;
        BufferedImage out = new BufferedImage(S, S, BufferedImage.TYPE_INT_RGB);
        for (var boneEl : geo.getAsJsonArray("bones")) {
            var bone = boneEl.getAsJsonObject();
            // poly_mesh（W-mesh 详细几何）：positions/uvs/polys，uv 为 tex 空间（>2 判定）或归一化
            if (bone.has("poly_mesh")) {
                var pmEl = bone.get("poly_mesh");
                var pm = pmEl.isJsonArray() ? pmEl.getAsJsonArray().get(0).getAsJsonObject() : pmEl.getAsJsonObject();
                var posArr = pm.getAsJsonArray("positions");
                var uvArr = pm.getAsJsonArray("uvs");
                var polyArr = pm.getAsJsonArray("polys");
                float maxUv = 0f;
                for (var u : uvArr) {
                    float uu = u.getAsJsonArray().get(0).getAsFloat();
                    float vv = u.getAsJsonArray().get(1).getAsFloat();
                    maxUv = Math.max(maxUv, Math.max(uu, vv));
                }
                boolean texSpace = maxUv > 2f;
                for (var polyEl : polyArr) {
                    var corners = polyEl.getAsJsonArray();
                    int cn = corners.size();
                    if (cn < 3) continue;
                    float[][] cuv = new float[cn][2];
                    for (int i = 0; i < cn; i++) {
                        var c = corners.get(i).getAsJsonArray();
                        float uu = uvArr.get(c.get(2).getAsInt()).getAsJsonArray().get(0).getAsFloat();
                        float vv = uvArr.get(c.get(2).getAsInt()).getAsJsonArray().get(1).getAsFloat();
                        cuv[i][0] = texSpace ? uu * sx : uu * S;
                        // poly_mesh 归一化 v 为左下原点（同 obj/GL），图像空间需翻转
                        cuv[i][1] = S - (texSpace ? vv * sy : vv * S);
                    }
                    for (int i = 1; i + 1 < cn; i++) {
                        float[] uvA = cuv[0], uvB = cuv[i], uvC = cuv[i + 1];
                        int minX = S, minY = S, maxX = -1, maxY = -1;
                        for (int corner = 0; corner < 3; corner++) {
                            float[] uv = corner == 0 ? uvA : corner == 1 ? uvB : uvC;
                            minX = Math.min(minX, (int) uv[0]); maxX = Math.max(maxX, (int) uv[0]);
                            minY = Math.min(minY, (int) uv[1]); maxY = Math.max(maxY, (int) uv[1]);
                        }
                        float d = (uvB[0] - uvA[0]) * (uvC[1] - uvA[1])
                            - (uvC[0] - uvA[0]) * (uvB[1] - uvA[1]);
                        if (Math.abs(d) < 1e-9f) continue;
                        for (int y = Math.max(0, minY); y <= Math.min(S - 1, maxY); y++)
                            for (int x = Math.max(0, minX); x <= Math.min(S - 1, maxX); x++) {
                                float fx = x + 0.5f, fy = y + 0.5f;
                                float w0 = ((uvB[1] - uvC[1]) * (fx - uvC[0]) + (uvC[0] - uvB[0]) * (fy - uvC[1])) / d;
                                float w1 = ((uvC[1] - uvA[1]) * (fx - uvC[0]) + (uvA[0] - uvC[0]) * (fy - uvC[1])) / d;
                                float w2 = 1 - w0 - w1;
                                if (w0 < -0.001f || w1 < -0.001f || w2 < -0.001f) continue;
                                float du = w0 * uvA[0] + w1 * uvB[0] + w2 * uvC[0];
                            float dv = w0 * uvA[1] + w1 * uvB[1] + w2 * uvC[1];
                            // du/dv 是图像空间(0..S)，detail 采样坐标必须归一化到 0..1（v 为 obj约定左下原点）
                            paint(out, color, gstack, regions, detail, dyes, dScale, slotBlend, slotRough,
                                slotMetal, sOut, baseS, x, y, du / S, 1f - dv / S, S, dS);
                            }
                    }
                }
            }
            if (!bone.has("cubes")) continue;
            for (var cubeEl : bone.getAsJsonArray("cubes")) {
                var cube = cubeEl.getAsJsonObject();
                if (!cube.has("uv") || !cube.get("uv").isJsonObject()) continue;
                var faces = cube.getAsJsonObject("uv");
                for (String face : FACES) {
                    if (!faces.has(face)) continue;
                    var f = faces.getAsJsonObject(face);
                    float u = f.getAsJsonArray("uv").get(0).getAsFloat();
                    float v = f.getAsJsonArray("uv").get(1).getAsFloat();
                    float w = f.getAsJsonArray("uv_size").get(0).getAsFloat();
                    float h = f.getAsJsonArray("uv_size").get(1).getAsFloat();
                    // geo UV 空间（texture_width/height，如 128）→ atlas 像素空间
                    int x0 = Math.round(Math.min(u,u+w) * sx), y0 = Math.round(Math.min(v,v+h) * sy);
                    int x1 = Math.round(Math.max(u,u+w) * sx), y1 = Math.round(Math.max(v,v+h) * sy);
                    for (int y = Math.max(0, y0); y < Math.min(S, y1); y++)
                        for (int x = Math.max(0, x0); x < Math.min(S, x1); x++) {
                            paint(out, color, gstack, regions, detail, dyes, dScale, slotBlend, slotRough,
                                slotMetal, sOut, baseS, x, y, (x + 0.5f) / S, (y + 0.5f) / S, S, dS);
                        }
                }
            }
        }
        return new BufferedImage[]{out, sOut};
    }

    /**
     * synthesizeGeoCore 的逐像素染色规则（官方染料映射 + 槽位 PBR 参数）：
     * regions R=keep / 黑=partIdx 缺失（保持原厂）；
     * G=255（Index0 枪身）→ 染料槽 1（青 Cloth Secondary），G=64（Index4/8）→ 槽 0（紫粉 Suit Primary）；
     * gstack 黑=保持原厂；每槽位 detailBlend/roughness remap/metalness 来自着色器 dump。
     * 同时写 sOut：R=光滑度(1-rough)，G=金属度（labPBR _s 语义）。
     */
    private static void paint(BufferedImage out, BufferedImage color, BufferedImage gstack, BufferedImage regions,
                              BufferedImage detail, float[][] dyes, float dScale, float[] slotBlend,
                              float[][] slotRough, float[] slotMetal, BufferedImage sOut, BufferedImage baseS,
                              int x, int y, float u, float v, int S, int dS) {
        int pc = color.getRGB(x % color.getWidth(), y % color.getHeight()) & 0xFFFFFF;
        if ((pc & 0xFFFFFF) == 0) return;
        int rv = regions.getRGB(x % regions.getWidth(), y % regions.getHeight()) & 0xFFFFFF;
        if (rv == 0 || (rv & 0xFF0000) != 0) { out.setRGB(x, y, pc | 0xFF000000); return; }
        int mv = gstack.getRGB(x % gstack.getWidth(), y % gstack.getHeight()) & 0xFFFFFF;
        if (mv == 0) { out.setRGB(x, y, pc | 0xFF000000); return; }
        int slot = ((rv >> 8) & 0xFF) >= 192 ? 1 : 0;
        if (slot >= dyes.length) slot = 0;
        float[] dye = dyes[slot];
        float sBlend = slotBlend != null && slot < slotBlend.length ? slotBlend[slot] : 0.8f;
        float roughX = slotRough != null && slot < slotRough.length ? slotRough[slot][0] : 1f;
        float roughY = slotRough != null && slot < slotRough.length ? slotRough[slot][1] : 0f;
        float metal = slotMetal != null && slot < slotMetal.length ? slotMetal[slot] : 0f;
        float aR = s2l((pc >> 16) & 0xFF), aG = s2l((pc >> 8) & 0xFF), aB = s2l(pc & 0xFF);
        int dx = (int) (frac(u * dScale) * dS) % dS;
        int dy = (int) ((1f - frac(v * dScale)) * dS) % dS;
        if (dx < 0) dx += dS;
        if (dy < 0) dy += dS;
        int pd = detail.getRGB(dx, dy);
        float dR = s2l((pd >> 16) & 0xFF), dG = s2l((pd >> 8) & 0xFF), dB = s2l(pd & 0xFF);
        float bR = aR + (dR - aR) * sBlend;
        float bG = aG + (dG - aG) * sBlend;
        float bB = aB + (dB - aB) * sBlend;
        out.setRGB(x, y, (l2s(bR * dye[0]) << 16) | (l2s(bG * dye[1]) << 8) | l2s(bB * dye[2]));
        // _s：roughness = clamp(base_rough × X + Y)，R = 光滑度(1-rough)，G = 金属度
        float baseRough = 0.5f;
        if (baseS != null) baseRough = 1f - s2l(baseS.getRGB(x % baseS.getWidth(), y % baseS.getHeight()) >> 16 & 0xFF);
        float rough = Math.max(0f, Math.min(1f, baseRough * roughX + roughY));
        sOut.setRGB(x, y, (Math.round((1f - rough) * 255f) << 16) | (Math.round(metal * 255f) << 8));
    }

    /** 进程内合成入口（旧 obj 管线，CLI 用）：inDir = 枪 atlas 数据 + 皮肤定义的合并目录，输出 diffuse/_n/_s 到 outDir。 */
    public static void synthesize(Path in, Path outDir) throws Exception {
        Files.createDirectories(outDir);
        BufferedImage diffuse;
        try (InputStream mesh = Files.newInputStream(in.resolve("mesh.obj"));
             InputStream corners = Files.newInputStream(in.resolve("uv1corners.json"));
             InputStream color = Files.newInputStream(in.resolve("base_color.png"));
             InputStream gstack = Files.newInputStream(in.resolve("gstack_atlas.png"));
             InputStream detail = Files.newInputStream(in.resolve("detail.png"))) {
            String shaderJson = Files.readString(in.resolve("shader.json"));
            diffuse = synthesizeCore(mesh, corners, color, gstack, detail, shaderJson);
        }
        ImageIO.write(diffuse, "png", outDir.resolve("diffuse.png").toFile());
        ImageIO.write(ImageIO.read(in.resolve("base_normal.png").toFile()), "png", outDir.resolve("diffuse_n.png").toFile());
        ImageIO.write(ImageIO.read(in.resolve("base_s.png").toFile()), "png", outDir.resolve("diffuse_s.png").toFile());
        System.out.println("written to " + outDir);
    }

    /**
     * 内存合成入口（游戏运行时用）：与 synthesize 完全相同的已验证 obj 管线，
     * 输入全部来自流（mesh.obj / uv1corners.json / 原厂色 / gstack_atlas / 皮肤 detail），无临时文件。
     */
    public static BufferedImage synthesizeCore(InputStream meshObj, InputStream uv1corners, InputStream colorIn,
                                               InputStream gstackIn, InputStream detailIn, String shaderJson) throws Exception {
        BufferedImage baseColor = ImageIO.read(colorIn);
        BufferedImage detail = ImageIO.read(detailIn);
        BufferedImage dyeMask = ImageIO.read(gstackIn);

        float[][] dyes = new float[3][3];
        Matcher dm = Pattern.compile("\"dyes\"\\s*:\\s*\\[\\s*\\[\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*\\]\\s*,\\s*\\[\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*,\\s*([\\d.]+)\\s*\\]\\s*\\]").matcher(shaderJson);
        if (dm.find())
            for (int k = 0; k < 3; k++)
                for (int c = 0; c < 3; c++)
                    dyes[k][c] = Float.parseFloat(dm.group(k * 3 + c + 1));
        Set<Integer> partNoDye = new HashSet<>();
        Matcher pm = Pattern.compile("\"partNoDye\"\\s*:\\s*\\[([\\d\\s,]*)\\]").matcher(shaderJson);
        if (pm.find())
            for (String s : pm.group(1).split(",")) if (!s.trim().isEmpty()) partNoDye.add(Integer.parseInt(s.trim()));
        // 子网格例外清单（皮肤数据的一部分，非全局规则）：命中子串的网格保持原厂色
        // （DARE 导出的 slots 属性未保留到 mesh.obj，个别子网格的染色归属只能按名字标注）
        Set<String> keepObjects = new HashSet<>();
        Matcher km = Pattern.compile("\"keepObjects\"\\s*:\\s*\\[([^\\]]*)\\]").matcher(shaderJson);
        if (km.find())
            for (String s : km.group(1).split(","))
                if (!s.trim().isEmpty()) keepObjects.add(s.trim().replace("\"", ""));
        float dScale = 0.7f, dBlend = 0.8f;
        Matcher sm = Pattern.compile("\"detailScale\"\\s*:\\s*([\\d.]+)").matcher(shaderJson);
        if (sm.find()) dScale = Float.parseFloat(sm.group(1));
        sm = Pattern.compile("\"detailBlend\"\\s*:\\s*([\\d.]+)").matcher(shaderJson);
        if (sm.find()) dBlend = Float.parseFloat(sm.group(1));

        // MARKER_MAIN2
        record Corner(int x,int y,int z) {}
        Map<Corner, float[]> cmap = new HashMap<>();
        String cjson = new String(uv1corners.readAllBytes(), StandardCharsets.UTF_8);
        Matcher cm2 = Pattern.compile("\"(-?[0-9]+),(-?[0-9]+),(-?[0-9]+)\":\\s*\\[\\s*([\\d.-]+)\\s*,\\s*([\\d.-]+)\\s*,\\s*([\\d.-]+)\\s*,\\s*([\\d.-]+)\\s*\\]").matcher(cjson);
        while (cm2.find())
            cmap.put(new Corner(Integer.parseInt(cjson,cm2.start(1),cm2.end(1),10),Integer.parseInt(cjson,cm2.start(2),cm2.end(2),10),Integer.parseInt(cjson,cm2.start(3),cm2.end(3),10)), new float[]{Float.parseFloat(cm2.group(4)), Float.parseFloat(cm2.group(5)), Float.parseFloat(cm2.group(6)), Float.parseFloat(cm2.group(7))});

        List<float[]> verts = new ArrayList<>(), uvs = new ArrayList<>(), tris = new ArrayList<>();
        List<String> objNames = new ArrayList<>();
        int region = -1, partIdx = -1, miss = 0;
        String curObj = "";
        var lines = new java.io.BufferedReader(new java.io.InputStreamReader(meshObj, StandardCharsets.UTF_8));
        for (String line; (line = lines.readLine()) != null;) {
            if (line.startsWith("v ")) {
                String[] t = line.trim().split("\\s+");
                verts.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2]), Float.parseFloat(t[3])});
            } else if (line.startsWith("vt ")) {
                String[] t = line.trim().split("\\s+");
                uvs.add(new float[]{Float.parseFloat(t[1]), Float.parseFloat(t[2])});
            } else if (line.startsWith("o ")) {
                Matcher m = Pattern.compile("Index(\\d+)").matcher(line);
                int rawIndex = m.find() ? Integer.parseInt(m.group(1)) : 0;
                // D2 官方染料槽位映射（Coney Pink Print_weapon.py 染料表，原 Index/4 映射与官方错位）：
                //   Index0 → Cloth Secondary（青）；Index4 / Index8 → Suit Primary（紫粉）
                region = rawIndex == 0 ? 1 : 0;
                partIdx = -1;
                for (int k = 0; k < 3; k++) if (line.contains(PART_NAMES[k])) partIdx = k;
                curObj = line.substring(2).trim();
            } else if (line.startsWith("f ") && region >= 0 && partIdx >= 0) {
                String[] t = line.trim().split("\\s+");
                int cn = t.length - 1;
                float[] w = new float[cn * 2], o0 = new float[cn * 2];
                float[][] cuv = new float[cn][];
                boolean ok = cn >= 3;
                for (int i = 1; i < t.length; i++) {
                    String[] seg = t[i].split("/");
                    float[] v3 = verts.get(Integer.parseInt(seg[0]) - 1);
                    cuv[i - 1] = uvs.get(Integer.parseInt(seg[1]) - 1);
                    int qx=Math.round(v3[0]*100000),qy=Math.round(v3[1]*100000),qz=Math.round(v3[2]*100000);
                    float[] c = cmap.get(new Corner(qx,qy,qz));
                    if (c == null)
                        for (int ox = -1; ox <= 1 && c == null; ox++)
                            for (int oy = -1; oy <= 1 && c == null; oy++)
                                for (int oz = -1; oz <= 1 && c == null; oz++) {
                                    if (ox == 0 && oy == 0 && oz == 0) continue;
                                    c = cmap.get(new Corner(qx+ox,qy+oy,qz+oz));
                                }
                    if (c == null) { ok = false; miss++; continue; }
                    w[(i - 1) * 2] = c[0]; w[(i - 1) * 2 + 1] = c[1];
                    o0[(i - 1) * 2] = c[2]; o0[(i - 1) * 2 + 1] = c[3];
                }
                if (!ok) continue;
                int nameIdx = objNames.indexOf(curObj);
                if (nameIdx < 0) { objNames.add(curObj); nameIdx = objNames.size() - 1; }
                for (int i = 1; i + 1 < cn; i++) {
                    float[] A = cuv[0], B = cuv[i], C = cuv[i + 1];
                    tris.add(new float[]{A[0], A[1], B[0], B[1], C[0], C[1],
                        w[0], w[1], w[i * 2], w[i * 2 + 1], w[(i + 1) * 2], w[(i + 1) * 2 + 1],
                        o0[0], o0[1], o0[i * 2], o0[i * 2 + 1], o0[(i + 1) * 2], o0[(i + 1) * 2 + 1], region, partIdx, nameIdx});
                }
            }
        }
        System.out.println("tris: " + tris.size() + " miss: " + miss);

        return synthDiffuse(baseColor, detail, dyeMask, tris.toArray(new float[0][]), dyes, partNoDye,
            keepObjects, objNames, dScale, dBlend);
    }
}
