package com.atlanticpho.destiny2mod.client.bedrock;

import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockModelPOJO;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BedrockVersion;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.CubesItem;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.Description;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.FaceUVsItem;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockCubeBox;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockCubePerFace;
import com.atlanticpho.destiny2mod.client.bedrock.tacz.BedrockPolyMesh;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

/**
 * 与 TACZ com.tacz.guns.client.model.bedrock.BedrockModel 逐字一致。
 * 1.21.1 适配：com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers()、pushPose/popPose、
 * bufferSource.getBuffer/endBatch；裁剪了 OculusCompat（OptiFine 兼容，直接 endBatch）。
 */
public class BedrockModel {
    public static BedrockModel dummyModel = new BedrockModel();
    protected final HashMap<String, ModelRendererWrapper> modelMap = new HashMap<>();
    protected final HashMap<String, BonesItem> indexBones = new HashMap<>();
    protected final List<BedrockPart> shouldRender = new LinkedList<>();
    @FunctionalInterface
    public interface Delegate { void render(ItemDisplayContext context,int light,int overlay); }
    protected final List<Delegate> delegateRenderers=new ArrayList<>();
    @Nullable
    protected Vec3 offset = null;
    @Nullable
    protected Vec2 size = null;

    public BedrockModel(BedrockModelPOJO pojo, BedrockVersion version) {
        if (version == BedrockVersion.LEGACY) {
            this.loadLegacyModel(pojo);
        }
        if (version == BedrockVersion.NEW) {
            this.loadNewModel(pojo);
        }
        for (ModelRendererWrapper rendererWrapper : this.modelMap.values()) {
            if (rendererWrapper.getModelRenderer().name == null || !rendererWrapper.getModelRenderer().name.endsWith("_illuminated")) {
                continue;
            }
            rendererWrapper.getModelRenderer().illuminated = true;
        }
    }

    protected BedrockModel() {
    }

    public void delegateRender(Delegate renderer) {
        this.delegateRenderers.add(renderer);
    }

    private void setRotationAngle(BedrockPart modelRenderer, float x, float y, float z) {
        modelRenderer.xRot = x;
        modelRenderer.yRot = y;
        modelRenderer.zRot = z;
        modelRenderer.setInitRotationAngle(x, y, z);
    }

    protected void loadNewModel(BedrockModelPOJO pojo) {
        assert pojo.getGeometryModelNew() != null;
        if (pojo.getGeometryModelNew().getBones() == null) {
            return;
        }
        var polygons = pojo.getGeometryModelNew().preparePolygons();
        var meshes = new java.util.ArrayList<BedrockPolyMesh>(polygons.size());
        Description description = pojo.getGeometryModelNew().getDescription();
        int texWidth = description.getTextureWidth();
        int texHeight = description.getTextureHeight();
        var cubes = pojo.getGeometryModelNew().prepareCubes((bone, cube) -> {
            boolean rotated = cube.getRotation() != null;
            float x = rotated ? convertOrigin(cube, 0) : convertOrigin(bone, cube, 0);
            float y = rotated ? convertOrigin(cube, 1) : convertOrigin(bone, cube, 1);
            float z = rotated ? convertOrigin(cube, 2) : convertOrigin(bone, cube, 2);
            List<Float> size = cube.getSize();
            FaceUVsItem faceUv = cube.getFaceUv();
            if (faceUv != null) {
                return new BedrockCubePerFace(x, y, z, size.get(0), size.get(1), size.get(2),
                        cube.getInflate(), texWidth, texHeight, faceUv);
            }
            List<Float> uv = cube.getUv();
            return new BedrockCubeBox(uv.get(0), uv.get(1), x, y, z, size.get(0), size.get(1), size.get(2),
                    cube.getInflate(), cube.isMirror(), texWidth, texHeight);
        });
        int cubeIndex = 0;
        List<Float> offset = description.getVisibleBoundsOffset();
        float offsetX = offset.get(0);
        float offsetY = offset.get(1);
        float offsetZ = offset.get(2);
        this.offset = new Vec3(offsetX, offsetY, offsetZ);
        float width = description.getVisibleBoundsWidth() / 2.0f;
        float height = description.getVisibleBoundsHeight() / 2.0f;
        this.size = new Vec2(width, height);
        for (BonesItem bones : pojo.getGeometryModelNew().getBones()) {
            this.indexBones.putIfAbsent(bones.getName(), bones);
            this.modelMap.putIfAbsent(bones.getName(), new ModelRendererWrapper(new BedrockPart(bones.getName())));
        }
        for (BonesItem bones : pojo.getGeometryModelNew().getBones()) {
            String name = bones.getName();
            List<Float> rotation = bones.getRotation();
            String parent = bones.getParent();
            BedrockPart model = this.modelMap.get(name).getModelRenderer();
            model.mirror = bones.isMirror();
            model.setPos(this.convertPivot(bones, 0), this.convertPivot(bones, 1), this.convertPivot(bones, 2));
            if (rotation != null) {
                this.setRotationAngle(model, this.convertRotation(rotation.get(0)), this.convertRotation(rotation.get(1)), this.convertRotation(rotation.get(2)));
            }
            if (parent != null) {
                BedrockPart parentPart = this.modelMap.get(parent).getModelRenderer();
                parentPart.addChild(model);

            } else {
                this.shouldRender.add(model);
                model.parent = null;
            }
            // W-mesh：poly_mesh 与 cubes 并存（部位可只含网格，故放在 cubes 的 continue 之前）
            var polygon = polygons.get(bones);
            if (polygon != null) {
                var mesh = new BedrockPolyMesh(bones, polygon);
                if (mesh.triangleCount() > 0) {
                    model.cubes.add(mesh);
                    meshes.add(mesh);
                }
            }
            if (bones.getCubes() == null) {
                continue;
            }
            for (CubesItem cube : bones.getCubes()) {
                var geometry = cubes.get(cubeIndex++);
                if (geometry instanceof BedrockCubePerFace faces) geometry = new BedrockCubePerFace(faces);
                List<Float> cubeRotation = cube.getRotation();
                if (cubeRotation == null) {
                    model.cubes.add(geometry);
                } else {
                    BedrockPart cubeRenderer = new BedrockPart(null);
                    cubeRenderer.setPos(this.convertPivot(bones, cube, 0), this.convertPivot(bones, cube, 1), this.convertPivot(bones, cube, 2));
                    this.setRotationAngle(cubeRenderer, this.convertRotation(cubeRotation.get(0)), this.convertRotation(cubeRotation.get(1)), this.convertRotation(cubeRotation.get(2)));
                    cubeRenderer.cubes.add(geometry);
                    model.addChild(cubeRenderer);
                }
            }
        }
        // Parent bones may follow their children in the model.
        java.util.function.Function<String,BedrockPart> lookup=this::getNode;
        for (var mesh : meshes) mesh.bindSkinRig(lookup);
    }

    protected void loadLegacyModel(BedrockModelPOJO pojo) {
        assert pojo.getGeometryModelLegacy() != null;
        pojo.getGeometryModelLegacy().deco();
        if (pojo.getGeometryModelLegacy().getBones() == null) {
            return;
        }
        int texWidth = pojo.getGeometryModelLegacy().getTextureWidth();
        int texHeight = pojo.getGeometryModelLegacy().getTextureHeight();
        List<Float> offset = pojo.getGeometryModelLegacy().getVisibleBoundsOffset();
        float offsetX = offset.get(0);
        float offsetY = offset.get(1);
        float offsetZ = offset.get(2);
        this.offset = new Vec3(offsetX, offsetY, offsetZ);
        float width = pojo.getGeometryModelLegacy().getVisibleBoundsWidth() / 2.0f;
        float height = pojo.getGeometryModelLegacy().getVisibleBoundsHeight() / 2.0f;
        this.size = new Vec2(width, height);
        for (BonesItem bones : pojo.getGeometryModelLegacy().getBones()) {
            this.indexBones.putIfAbsent(bones.getName(), bones);
            this.modelMap.putIfAbsent(bones.getName(), new ModelRendererWrapper(new BedrockPart(bones.getName())));
        }
        for (BonesItem bones : pojo.getGeometryModelLegacy().getBones()) {
            String name = bones.getName();
            List<Float> rotation = bones.getRotation();
            String parent = bones.getParent();
            BedrockPart model = this.modelMap.get(name).getModelRenderer();
            model.mirror = bones.isMirror();
            model.setPos(this.convertPivot(bones, 0), this.convertPivot(bones, 1), this.convertPivot(bones, 2));
            if (rotation != null) {
                this.setRotationAngle(model, this.convertRotation(rotation.get(0)), this.convertRotation(rotation.get(1)), this.convertRotation(rotation.get(2)));
            }
            if (parent != null) {
                this.modelMap.get(parent).getModelRenderer().addChild(model);
            } else {
                this.shouldRender.add(model);
            }
            if (bones.getCubes() == null) {
                continue;
            }
            for (CubesItem cube : bones.getCubes()) {
                List<Float> uv = cube.getUv();
                List<Float> size = cube.getSize();
                boolean mirror = cube.isMirror();
                float inflate = cube.getInflate();
                model.cubes.add(new BedrockCubeBox(uv.get(0), uv.get(1), this.convertOrigin(bones, cube, 0), this.convertOrigin(bones, cube, 1), this.convertOrigin(bones, cube, 2), size.get(0), size.get(1), size.get(2), inflate, mirror, texWidth, texHeight));
            }
        }
    }

    protected float convertPivot(BonesItem bones, int index) {
        if (bones.getParent() != null) {
            if (index == 1) {
                return this.indexBones.get(bones.getParent()).getPivot().get(index) - bones.getPivot().get(index);
            }
            return bones.getPivot().get(index) - this.indexBones.get(bones.getParent()).getPivot().get(index);
        }
        if (index == 1) {
            return 24.0f - bones.getPivot().get(index);
        }
        return bones.getPivot().get(index);
    }

    protected float convertPivot(BonesItem parent, CubesItem cube, int index) {
        assert cube.getPivot() != null;
        if (index == 1) {
            return parent.getPivot().get(index) - cube.getPivot().get(index);
        }
        return cube.getPivot().get(index) - parent.getPivot().get(index);
    }

    protected float convertOrigin(BonesItem bone, CubesItem cube, int index) {
        if (index == 1) {
            return bone.getPivot().get(index) - cube.getOrigin().get(index) - cube.getSize().get(index);
        }
        return cube.getOrigin().get(index) - bone.getPivot().get(index);
    }

    protected float convertOrigin(CubesItem cube, int index) {
        assert cube.getPivot() != null;
        if (index == 1) {
            return cube.getPivot().get(index) - cube.getOrigin().get(index) - cube.getSize().get(index);
        }
        return cube.getOrigin().get(index) - cube.getPivot().get(index);
    }

    protected float convertRotation(float degree) {
        return (float) ((double) degree * Math.PI / 180.0);
    }

    @Nullable
    public BedrockPart getNode(String nodeName) {
        ModelRendererWrapper rendererWrapper = this.modelMap.get(nodeName);
        if (rendererWrapper != null) {
            return rendererWrapper.getModelRenderer();
        }
        return null;
    }

    /** Actual model meshes, one upload unit at a time; no pose traversal or draw. */
    public java.util.List<java.util.concurrent.CompletableFuture<Runnable>> residentPreparation(net.minecraft.resources.ResourceLocation gun){
        var work=new java.util.ArrayList<java.util.concurrent.CompletableFuture<Runnable>>();
        for(var wrapper:modelMap.values())for(var cube:wrapper.getModelRenderer().cubes)
            if(cube instanceof BedrockPolyMesh mesh)work.add(mesh.stageResident(gun));
        return java.util.List.copyOf(work);
    }
    public record SourceGeometry(String bone,float[] vertices,int[] indices){}
    public java.util.List<SourceGeometry> sourceGeometry(){
        var geometry=new java.util.ArrayList<SourceGeometry>();
        for(var wrapper:modelMap.values())for(var cube:wrapper.getModelRenderer().cubes)
            if(cube instanceof BedrockPolyMesh mesh)geometry.add(mesh.sourceGeometry());
        return java.util.List.copyOf(geometry);
    }

    @Nullable
    public BonesItem getBone(String name) {
        return this.indexBones.get(name);
    }

    public void render(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay) {
        this.render(matrixStack, transformType, renderType, light, overlay, 1.0f, 1.0f, 1.0f, 1.0f);
    }

    public void render(PoseStack matrixStack, ItemDisplayContext transformType, RenderType renderType, int light, int overlay, float red, float green, float blue, float alpha) {
        try {
        MultiBufferSource.BufferSource bufferSource = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers();
        VertexConsumer builder = bufferSource.getBuffer(renderType);
        matrixStack.pushPose();
        try {
        for (BedrockPart model : this.shouldRender) {
            model.render(matrixStack, transformType, builder, light, overlay, red, green, blue, alpha);
        }
        } finally {matrixStack.popPose();}
        bufferSource.endBatch(renderType);
        // 网格走的 TRIANGLES 批次（非 VBO 路径），需单独刷新
        RenderType meshType = com.atlanticpho.destiny2mod.Destiny2Mod.MESH_RENDER_TYPE;
        if (meshType != null) {
            bufferSource.endBatch(meshType);
        }
        // Cached opaque geometry writes depth before native lens/delegates.
        // WORLD keeps additive streams in their existing world phase.
        com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.flushGunStage(false);
        var surface=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current;
        if(surface!=null&&com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.hasTranslucentBones())
            bufferSource.endBatch(com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityTranslucentTriangles(surface.color()));
        if(surface!=null&&surface.emission()!=null)
            com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.endEmission(bufferSource,
                com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.emissive(surface.emission()));
        if(surface!=null)com.atlanticpho.destiny2mod.client.render.DyeEmissionRenderer.flush(bufferSource,surface.color());
        // Aim-only sight flame is a separate additive batch and needs its own flush.
        var sightGlow=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.sightEmission();
        if(sightGlow!=null)bufferSource.endBatch(com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.emissive(sightGlow));
        com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.flushGunStage(true);
        // VBO 路径：立方体批次已刷新，此时绘制网格 VBO 才安全
        com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.flushModel(renderType);
        com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current = null;
        try {
            // delegate 阶段在 flushModel 之后：暂停 VBO 延迟绘制，避免网格滞留到下一帧被画到错误位置
            com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.enterDelegate();
            for (Delegate renderer:this.delegateRenderers) renderer.render(transformType,light,overlay);
        } finally {
            com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender.leaveDelegate();
            com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current = surface;
        }
        }finally{delegateRenderers.clear();}
    }

    @Nullable
    public List<BedrockPart> getPath(@Nullable ModelRendererWrapper rendererWrapper) {
        if (rendererWrapper == null) {
            return null;
        }
        BedrockPart part = rendererWrapper.getModelRenderer();
        ArrayList<BedrockPart> path = new ArrayList<>();
        for (int remaining = modelMap.size(); part != null && remaining > 0; remaining--) {
            path.add(part);
            part = part.getParent();
        }
        if (part != null) return null;
        java.util.Collections.reverse(path);
        return path;
    }

    @Nullable
    public Vec3 getOffset() {
        return this.offset;
    }

    @Nullable
    public Vec2 getSize() {
        return this.size;
    }

    public List<BedrockPart> getShouldRender() {
        return this.shouldRender;
    }

    public HashMap<String, BonesItem> getIndexBones() {
        return this.indexBones;
    }
}
