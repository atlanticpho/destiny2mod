package com.atlanticpho.destiny2mod.client.bedrock.tacz;
import com.atlanticpho.destiny2mod.client.render.ResidentEntityMesh;
import com.atlanticpho.destiny2mod.client.render.DynamicMesh;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.SourceSwordMeshRender;
import com.atlanticpho.destiny2mod.client.render.SourceMeshDrawAttributes;
import com.atlanticpho.destiny2mod.client.render.IrisEntityVertexContext;

import com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.PolyMeshItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.RenderType;

/**
 * 多边形网格（W-mesh）：实现 {@link BedrockCube}，可直接挂进 {@code BedrockPart.cubes} 与立方体混排。
 *
 * <p>坐标系（与 {@link BedrockCubeBox} 对齐）：
 * <ul>
 *   <li>源 {@code positions} 为<b>模型空间像素坐标</b>（与 bone pivot 同坐标系），
 *       构造时转局部坐标：{@code x = px - pivotX}、{@code y = pivotY - py}（Y 轴翻转）、{@code z = pz - pivotZ}。</li>
 *   <li>渲染时顶点再 {@code /16} 转格，与立方体一致。</li>
 *   <li>法线随坐标系翻转 Y 分量。</li>
 * </ul>
 *
 * <p>数据按「顶点属性 + 三角形索引」存储并做角顶点去重，为后续切 VBO（一次性上传、每帧只更新骨骼矩阵）预留。
 */
public class BedrockPolyMesh implements BedrockCube {

    /** 每个顶点 8 个 float：x, y, z, u, v, nx, ny, nz。 */
    private static final int STRIDE = PreparedPolyMesh.STRIDE;

    private final float[] vertexData;
    private final int[] indices;
    private final DynamicMesh geometry;
    /** Source bone name; lets the weapon's surface profile mark this mesh as "visible only while aiming". */
    private final String boneName;
    private final Integer sourcePartFlags;
    private final java.util.Map<com.atlanticpho.destiny2mod.client.render.NativeMechanicalDeformation,
            com.atlanticpho.destiny2mod.client.render.NativeMechanicalDeformation.Binding> mechanicalBindings=new java.util.concurrent.ConcurrentHashMap<>();

    public BedrockPolyMesh(BonesItem bone, PolyMeshItem mesh, float texWidth, float texHeight) {
        this(bone, new PreparedPolyMesh(bone, mesh, texWidth, texHeight));
    }

    public BedrockPolyMesh(BonesItem bone, PreparedPolyMesh mesh) {
        boneName = bone.getName();
        sourcePartFlags = bone.getSourcePartFlags();
        vertexData = mesh.vertexData;
        indices = mesh.indices;
        geometry=new DynamicMesh(vertexData,indices,new DynamicMesh.Bounds(
            mesh.minX,mesh.minY,mesh.minZ,mesh.sizeX,mesh.sizeY,mesh.sizeZ),mesh.skinning);
    }

    public void bindSkinRig(java.util.function.Function<String,com.atlanticpho.destiny2mod.client.bedrock.BedrockPart> lookup) {
        geometry.bind(boneName,lookup);
    }

    /** Visibility, material selection and pass order belong to this model. */
    @Override
    public void compile(PoseStack.Pose pose, VertexConsumer consumer, int light, int overlay,
                        float red, float green, float blue, float alpha) {
        if (!com.atlanticpho.destiny2mod.client.render.NativePartVisibility.visible(sourcePartFlags,
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.firstPerson,
                com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.aiming())) return;
        var art=com.atlanticpho.destiny2mod.client.render.WeaponArt.part(boneName);
        if(art==com.atlanticpho.destiny2mod.client.render.WeaponArt.HIDDEN)return;
        boolean alternate=art!=null&&(art.texture()!=null||art.optical());
        if(!alternate&&boneName!=null&&boneName.startsWith("d2art_"))return;
        var mechanicalProgram=com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.activeDeformation(boneName);
        var mechanicalGeometry=com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.vertices(boneName,vertexData,
            mechanicalProgram==null?null:mechanicalBindings.get(mechanicalProgram));
        boolean mechanical=mechanicalGeometry!=vertexData;
        try(var sample=geometry.sample(pose,mechanicalGeometry)){
            boolean thermalOwned=(!geometry.weighted()||com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.needsGeometry(boneName))
                &&com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.capture(boneName,pose,sample.snapshot(),indices,light);
            // The live source thermal pass owns the complete opaque chart. A cold
            // resident copy would fight its depth and hide the heat gradient.
            // Transparent sight geometry is consumed by NativeLensRenderer above.
            // Its RGB plate encodes shader channels, never a second opaque surface.
            if(thermalOwned||alternate&&art.optical())return;
            // Sights flagged as aim-only (e.g. Sunshot's glow card) are skipped entirely while hip-firing.
            boolean aimOnly = com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.isAimOnlyBone(this.boneName);
            if (sourcePartFlags == null && aimOnly && !com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.aiming()) {
                return;
            }
            // Scoped and model-end submissions share one resident geometry and VAO.
            boolean scopedResident=SourceSwordMeshRender.active()
                &&SourceSwordMeshRender.localVerticesSupported(
                    Destiny2Mod.MESH_RENDER_TYPE,false)
                &&SourceSwordMeshRender.localPoseSupported(pose.pose());
            if (!alternate && !mechanical && !scopedResident && !geometry.weighted() && Destiny2Mod.USE_MESH_VBO && !SourceSwordMeshRender.delegating()
                && com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current == null
                && !com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.owns(Destiny2Mod.MESH_RENDER_TYPE)) {
                if(indices.length==0)return;
                var format=SourceMeshDrawAttributes.effectiveFormat();
                boolean extended=format!=com.mojang.blaze3d.vertex.DefaultVertexFormat.NEW_ENTITY;
                var entity=extended?IrisEntityVertexContext.capture():null;
                var values=SourceMeshDrawAttributes.Values.of(light,overlay,red,green,blue,alpha,entity);
                ResidentEntityMesh.Prepared ready=null;
                if(ResidentEntityMesh.residentDebug(Destiny2Mod.DEBUG_MESH_MODE)
                        &&(!extended||entity!=null)&&SourceMeshDrawAttributes.Stream.supported()){
                    ready=geometry.resident().request(format,Destiny2Mod.INVERT_MESH_V);
                }
                if(ready!=null)SourceSwordMeshRender.defer(pose.pose(),ready.vertices(),ready.attributes(),values,null);
                else SourceSwordMeshRender.defer(pose.pose(),null,null,null,
                    output->geometry.emitLocal(output,light,overlay,red,green,blue,alpha));
                return;
            }
            // 顶点消费者路径：网格用 TRIANGLES 的 RenderType，每 3 个顶点一个三角形。
            // 立方体仍走 entityCutout（QUADS），两个批次各自独立，顶点组装不会互相错位。
            VertexConsumer target = consumer;
            RenderType meshType = Destiny2Mod.MESH_RENDER_TYPE;
            var surface=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.current;
            boolean translucent=surface!=null&&(surface.translucent()
                ||com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.isTranslucentBone(this.boneName));
            if(translucent&&surface!=null)meshType=com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityTranslucentTriangles(surface.color());
            if(alternate){
                if(net.minecraft.client.Minecraft.getInstance().getTextureManager().getTexture(art.texture(),null)==null)return;
                surface=null;
                translucent=false;
                meshType=com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.entityCutoutTriangles(art.texture());
            }
            if (meshType != null) {
                target = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers().getBuffer(meshType);
            }
            boolean resident=!mechanical&&!translucent&&SourceSwordMeshRender.active()
                &&(geometry.weighted()||SourceSwordMeshRender.localVerticesSupported(meshType,false));
            if(!resident||!sample.queue(meshType,light,overlay,red,green,blue,alpha,false))
                sample.emit(target,light,overlay,red,green,blue,alpha);
            if(alternate){

                return;
            }
            boolean integratedDynamicEmission=surface!=null
                &&com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.integratesDynamicEmission(meshType,surface.color());
            boolean integratedStaticEmission=integratedDynamicEmission||surface!=null&&!translucent
                &&com.atlanticpho.destiny2mod.client.render.NativeGearRenderer.integratesStaticEmission(meshType,surface.color());
            if(surface!=null&&surface.emission()!=null&&!integratedStaticEmission){
                var glowType=com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.emissive(surface.emission());
                // A glass part still needs its original translucent base. Its
                // independent world EYES layer can use the same rigid VBO.
                boolean glowResident=resident||translucent&&!mechanical&&!geometry.weighted()
                    &&SourceSwordMeshRender.active()&&SourceSwordMeshRender.worldGun();
                if(!glowResident||!sample.queue(glowType,0xf000f0,overlay,1,1,1,alpha,true)){
                    var glow=com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers().getBuffer(glowType);
                    sample.emit(glow,0xf000f0,overlay,1,1,1,alpha);
                }
            }
            if(surface!=null&&!integratedDynamicEmission){
                var dyeType=com.atlanticpho.destiny2mod.client.render.DyeEmissionRenderer.renderType(surface.color());
                if(dyeType!=null){
                    var dye=com.atlanticpho.destiny2mod.client.render.DyeEmissionRenderer.buffer(dyeType);
                    sample.emit(dye,0xf000f0,overlay,1,1,1,alpha);
                    com.atlanticpho.destiny2mod.client.render.DyeEmissionRenderer.queued(surface.color());
                }
            }
            // Aim-only sight card: its own additive flame pass, so muzzle/heat frames never replace it.
            if(aimOnly){
                var sight=com.atlanticpho.destiny2mod.client.render.GunSurfaceProfiles.sightEmission();
                if(sight!=null){
                    var glow=com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers().getBuffer(com.atlanticpho.destiny2mod.client.render.MeshRenderTypes.emissive(sight));
                    sample.emit(glow,0xf000f0,overlay,1,1,1,alpha);
                }
            }
        }
    }

    /** Prepare the same immutable resident buffer later used by queue(). The
     * original per-pose skin compute and mechanical vertices stay draw-owned. */
    public void prepareSourceGeometry(net.minecraft.resources.ResourceLocation gun){
        var mechanical=com.atlanticpho.destiny2mod.client.render.NativeThermalWeaponParts.deformation(gun,boneName);
        if(mechanical!=null)mechanicalBindings.computeIfAbsent(mechanical,program->program.bind(boneName,vertexData));
    }
    public java.util.concurrent.CompletableFuture<Runnable> stageResident(net.minecraft.resources.ResourceLocation gun){
        var mechanical=java.util.concurrent.CompletableFuture.runAsync(()->prepareSourceGeometry(gun),net.minecraft.Util.backgroundExecutor());
        return geometry.stage(mechanical);
    }

    /** Borrowed resource geometry; animation outputs never replace these arrays. */
    public com.atlanticpho.destiny2mod.client.bedrock.BedrockModel.SourceGeometry sourceGeometry(){
        return new com.atlanticpho.destiny2mod.client.bedrock.BedrockModel.SourceGeometry(boneName,vertexData,indices);
    }

    public void close() {
        mechanicalBindings.clear();
        geometry.close();
    }

    /** 三角形数量（日志/统计用）。 */
    public int triangleCount() {
        return this.indices.length / 3;
    }

    /** 去重后顶点数（日志/统计用）。 */
    public int vertexCount() {
        return this.vertexData.length / STRIDE;
    }
}
