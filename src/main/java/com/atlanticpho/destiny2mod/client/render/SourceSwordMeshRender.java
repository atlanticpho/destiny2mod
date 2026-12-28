package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.item.SourceSwordItem;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.atlanticpho.destiny2mod.Destiny2Mod;
import net.minecraft.client.renderer.ShaderInstance;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix3f;

/** Retained rigid geometry shared by swords and first-person guns. Draws belong
 * to their item/hand scope, never to a later global world flush. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT,
    bus=net.neoforged.fml.common.EventBusSubscriber.Bus.MOD)
public final class SourceSwordMeshRender implements AutoCloseable {
    public interface VertexPreparation {
        boolean compatible(VertexBuffer vertices);
        void prepare(VertexBuffer vertices);
    }
    private record Draw(VertexBuffer vertices,RenderType type,Matrix4f modelView,Matrix4f projection,boolean emission,Matrix4f meshPose,Matrix3f meshNormal,VertexPreparation preparation,Object temporalMesh,SourceMeshDrawAttributes.Stream attributeStream,SourceMeshDrawAttributes.Values attributes) {}
    private static SourceSwordMeshRender current;
    private static final java.util.Map<net.minecraft.client.renderer.ShaderInstance,Boolean> NORMAL_SPACE_CONTRACTS=new java.util.WeakHashMap<>();
    public static long uploadedMeshes,uploadedVertices,cacheHits,drawnMeshes,attributeDraws;
    private final SourceSwordMeshRender previous;
    private final boolean enabled;
    private enum Kind { SWORD, FIRST_PERSON_GUN, WORLD_GUN }
    private final Kind kind;
    private final ItemStack item;
    private final net.minecraft.world.entity.LivingEntity temporalOwner;
    private boolean accepting=true;
    private final List<Draw> draws=new ArrayList<>();
    private boolean closed;
    private boolean groupActive;
    private RenderType groupType;
    private NativeGearShader groupShader;
    private long groupLease;

    private SourceSwordMeshRender(ItemStack stack,Kind kind) {
        previous=current;this.kind=kind;
        item=stack;
        var held=HeldWeaponRenderContext.current();
        temporalOwner=kind==Kind.FIRST_PERSON_GUN?net.minecraft.client.Minecraft.getInstance().player
            :held==null?null:held.owner();
        enabled=kind==Kind.SWORD?stack.getItem() instanceof SourceSwordItem:stack.getItem() instanceof IGun;
        current=this;
    }
    /** Existing sword close timing and pose admission remain unchanged. */
    public static SourceSwordMeshRender begin(ItemStack stack){return new SourceSwordMeshRender(stack,Kind.SWORD);}
    /** Only called inside GunHandRenderContext and the current hand projection. */
    public static SourceSwordMeshRender beginFirstPersonGun(ItemStack stack){return new SourceSwordMeshRender(stack,Kind.FIRST_PERSON_GUN);}
    /** Opaque rigid geometry only; world additive/translucent batches keep their original phase. */
    public static SourceSwordMeshRender beginWorldGun(ItemStack stack){return new SourceSwordMeshRender(stack,Kind.WORLD_GUN);}
    /** During a swap the hand animation can still be drawing the previous
     * weapon. Scope identity also applies to CPU/skinned lens geometry. */
    static ItemStack renderedGun(net.minecraft.world.entity.LivingEntity owner){
        var scope=current;
        return scope!=null&&scope.kind!=Kind.SWORD&&!scope.closed&&scope.temporalOwner==owner
                ?scope.item:owner.getMainHandItem();
    }
    public static boolean active(){return current!=null&&current.enabled&&current.accepting&&!current.closed;}
    /** Keep native opaque/lens layers, skinning and transparent surfaces on their
     * original paths. A positive similarity transform also preserves the local
     * Iris tangent frame; nonuniform scales/shears and reflections stream. */
    public static boolean localPoseSupported(Matrix4f pose){
        return current==null||current.kind==Kind.SWORD||similarity(pose);
    }
    static boolean similarity(Matrix4f pose){
        float x=pose.m00()*pose.m00()+pose.m01()*pose.m01()+pose.m02()*pose.m02();
        float y=pose.m10()*pose.m10()+pose.m11()*pose.m11()+pose.m12()*pose.m12();
        float z=pose.m20()*pose.m20()+pose.m21()*pose.m21()+pose.m22()*pose.m22();
        float epsilon=Math.max(x,Math.max(y,z))*2e-5f;
        if(!Float.isFinite(x+y+z)||x<1e-12f||Math.abs(x-y)>epsilon||Math.abs(x-z)>epsilon)return false;
        if(Math.abs(pose.m00()*pose.m10()+pose.m01()*pose.m11()+pose.m02()*pose.m12())>epsilon
            ||Math.abs(pose.m00()*pose.m20()+pose.m01()*pose.m21()+pose.m02()*pose.m22())>epsilon
            ||Math.abs(pose.m10()*pose.m20()+pose.m11()*pose.m21()+pose.m12()*pose.m22())>epsilon)return false;
        float determinant=pose.m00()*(pose.m11()*pose.m22()-pose.m21()*pose.m12())
            -pose.m10()*(pose.m01()*pose.m22()-pose.m21()*pose.m02())
            +pose.m20()*(pose.m01()*pose.m12()-pose.m11()*pose.m02());
        return determinant>0&&Float.isFinite(determinant)
            &&pose.m03()==0&&pose.m13()==0&&pose.m23()==0&&pose.m33()==1
            &&Float.isFinite(pose.m30()+pose.m31()+pose.m32());
    }
    /** BedrockModel calls body before its original emission batches and calls
     * emission before delegates. Unsupported delegates cannot leave late draws. */
    public static void flushFirstPersonGun(boolean emission){
        if(current!=null&&current.kind==Kind.FIRST_PERSON_GUN)flushGunStage(emission);
    }
    /** FP flushes body then eyes; WORLD flushes body only and seals before delegates.
     * Iris world endBatch(RenderType) is not a guarantee of streamed batch completion. */
    public static void flushGunStage(boolean emission){
        if(current==null||current.kind==Kind.SWORD||current.closed)return;
        if(!emission||current.kind==Kind.FIRST_PERSON_GUN)current.flush(emission);
        if(emission)current.accepting=false;
    }
    private void flush(boolean emission){
        // This stage already owns the original gun body/emission ordering. Keep
        // only consecutive equal RenderTypes together, without sorting meshes
        // or crossing another shader/material, a stage boundary or a delegate.
        if(draws.isEmpty())return;
        boolean outer=groupActive;
        var oldType=groupType;var oldShader=groupShader;var oldLease=groupLease;
        groupActive=true;groupType=null;groupShader=null;groupLease=0;
        try {
            try{
                for(var draw:draws)if(draw.emission==emission)draw(draw);
                draws.removeIf(draw->draw.emission==emission);
            }finally{finishGroup();}
        }catch(RuntimeException|Error error){
            accepting=false;draws.clear();throw error;
        }finally{groupActive=outer;groupType=oldType;groupShader=oldShader;groupLease=oldLease;}
    }
    /** A shader change ends the lease even when the RenderType is unchanged. */
    private void selectGroup(RenderType nextType,NativeGearShader nextShader){
        if(groupType==nextType&&groupShader==nextShader&&groupLease!=0)return;
        finishGroup();groupType=nextType;groupShader=nextShader;groupLease=nextShader.beginResidentGroup();
    }
    private void finishGroup(){
        try{if(groupLease!=0)groupShader.endResidentGroup(groupLease);}finally{groupLease=0;groupType=null;groupShader=null;}
    }
    // Unwrapped, unsorted local triangle charts use the same shader, VAO
    // attributes and submit path as item meshes. No global buffer flush.
    static boolean drawChart(ResidentEntityMesh.Prepared mesh,
            RenderType type,PoseStack.Pose pose,int light,int overlay){
        type.setupRenderState();
        try{
            if(!(RenderSystem.getShader() instanceof ResidentEntityShader shader))return false;
            shader.pose(pose.pose(),pose.normal());
            try{
                submit(mesh.vertices(),mesh.attributes(),new SourceMeshDrawAttributes.Values(light,overlay,-1,null),
                    RenderSystem.getModelViewMatrix(),RenderSystem.getProjectionMatrix(),shader);
                return true;
            }finally{shader.resetPose();}
        }finally{VertexBuffer.unbind();type.clearRenderState();}
    }

    private static void submit(VertexBuffer vertices,SourceMeshDrawAttributes.Stream stream,
            SourceMeshDrawAttributes.Values values,Matrix4f modelView,Matrix4f projection,ShaderInstance shader){
        vertices.bind();
        if(values!=null){
            stream.update(values);
            attributeDraws++;
        }
        vertices.drawWithShader(modelView,projection,shader);
        drawnMeshes++;
    }

    // A model's cube batch has to end before local meshes can change the VAO.
    // The transient stream is only for diagnostic vertex colours and cold data.
    private record ModelDraw(Matrix4f pose,VertexBuffer vertices,SourceMeshDrawAttributes.Stream stream,
            SourceMeshDrawAttributes.Values values,java.util.function.Consumer<VertexConsumer> dynamic){}
    private static final List<ModelDraw> modelDraws=new ArrayList<>();
    private static VertexBuffer transientBuffer;
    private static ByteBufferBuilder transientMemory;
    private static int delegateDepth;
    public static boolean delegating(){return delegateDepth!=0;}
    public static void enterDelegate(){delegateDepth++;}
    public static void leaveDelegate(){delegateDepth--;}
    public static void defer(Matrix4f pose,VertexBuffer vertices,SourceMeshDrawAttributes.Stream stream,
            SourceMeshDrawAttributes.Values values,java.util.function.Consumer<VertexConsumer> dynamic){
        modelDraws.add(new ModelDraw(new Matrix4f(pose),vertices,stream,values,dynamic));
    }
    public static void flushModel(RenderType type){
        if(modelDraws.isEmpty())return;
        type.setupRenderState();
        try{
            var shader=RenderSystem.getShader();
            var pbr=Destiny2Mod.USE_MESH_PBR?MeshShaders.getMeshShader():null;
            var normal=Destiny2Mod.MESH_NORMAL_TEXTURE;
            var rough=Destiny2Mod.MESH_ROUGH_TEXTURE;
            var metal=Destiny2Mod.MESH_METAL_TEXTURE;
            if(pbr!=null&&normal!=null&&rough!=null&&metal!=null&&!MeshShaders.isIrisShaderPackInUse()){
                RenderSystem.setShaderTexture(3,normal);
                RenderSystem.setShaderTexture(4,rough);
                RenderSystem.setShaderTexture(5,metal);
                pbr.safeGetUniform("LabPbrNormal").set(MeshShaders.isLabPbrNormal(normal)?1f:0f);
                shader=pbr;
            }
            var view=new Matrix4f(RenderSystem.getModelViewMatrix());
            var projection=new Matrix4f(RenderSystem.getProjectionMatrix());
            var modelView=new Matrix4f();
            for(var draw:modelDraws){
                var vertices=draw.vertices;
                if(draw.dynamic!=null){
                    if(transientBuffer==null)transientBuffer=new VertexBuffer(VertexBuffer.Usage.DYNAMIC);
                    if(transientMemory==null)transientMemory=new ByteBufferBuilder(65536);
                    vertices=transientBuffer;
                    try{
                        var builder=MeshShaders.entityBuilder(transientMemory,SourceMeshDrawAttributes.effectiveFormat());
                        draw.dynamic.accept(builder);
                        vertices.bind();
                        vertices.upload(builder.buildOrThrow());
                    }finally{transientMemory.clear();}
                }
                submit(vertices,draw.stream,draw.values,modelView.set(view).mul(draw.pose),projection,shader);
            }
        }finally{
            modelDraws.clear();
            VertexBuffer.unbind();
            type.clearRenderState();
        }
    }

    private static void draw(Draw draw){
        var scope=current;
        try(var temporal=IrisWeaponMotionBridge.begin(scope==null?ItemStack.EMPTY:scope.item,
            scope==null?null:scope.temporalOwner,!draw.emission?draw.temporalMesh:null,
            scope!=null&&scope.kind==Kind.FIRST_PERSON_GUN,
            new Matrix4f(draw.projection).mul(draw.modelView),false)){
        // GPU skinning writes this draw's captured pose immediately before its
        // draw; queued owners/poses must never overwrite a shared VBO early.
        if(draw.preparation!=null){IrisWeaponMotionBridge.expectSkin();draw.preparation.prepare(draw.vertices);}
        var group=current!=null&&current.groupActive?current:null;
        if(group!=null&&(group.groupType!=draw.type||draw.meshPose==null))group.finishGroup();
        draw.type.setupRenderState();
        try {
            var shader=RenderSystem.getShader();
            if(draw.meshPose!=null){
                if(shader instanceof NativeGearShader nativeGear){
                    if(group!=null)group.selectGroup(draw.type,nativeGear);
                    nativeGear.residentMeshPose(draw.meshPose,draw.meshNormal);
                }else if(shader instanceof ResidentEntityShader resident)resident.pose(draw.meshPose,draw.meshNormal);
                else throw new IllegalStateException("Resident material changed shader contract");
            }
            submit(draw.vertices,draw.attributeStream,draw.attributes,draw.modelView,draw.projection,shader);
        } finally {
            VertexBuffer.unbind();
            if(draw.meshPose!=null&&RenderSystem.getShader() instanceof NativeGearShader nativeGear)nativeGear.resetResidentMeshPose();
            if(draw.meshPose!=null&&RenderSystem.getShader() instanceof ResidentEntityShader resident)resident.resetPose();
            draw.type.clearRenderState();
        }
        }
    }
    public static int pendingDraws(){int count=0;for(var scope=current;scope!=null;scope=scope.previous)count+=scope.draws.size();return count;}
    public static boolean worldGun(){return current!=null&&current.kind==Kind.WORLD_GUN;}

    /** Reuse immutable corners without advancing world EYES to the item's
     * opaque flush. The original batch owner still chooses when to draw them. */
    private static final java.util.Map<RenderType,WorldEmission> WORLD_EMISSION=new java.util.IdentityHashMap<>();
    static boolean worldEmission(RenderType material,ResidentEntityMesh.Prepared mesh,Matrix4f pose,
                                 SourceMeshDrawAttributes.Values values){
        var buffers=GunHandRenderContext.buffers();
        var batch=MeshShaders.IRIS_BATCH;
        boolean iris=values.entity()!=null;
        if(iris ? batch==null||!batch.accepts(buffers)
                : buffers.getClass()!=net.minecraft.client.renderer.MultiBufferSource.BufferSource.class)return false;
        WorldEmission type=WORLD_EMISSION.get(material);
        if(type==null||type.iris!=iris){
            type=new WorldEmission(material,iris);
            try{if(iris)batch.copyPass(material,type);}
            catch(ReflectiveOperationException e){throw new IllegalStateException("Iris emission pass unavailable",e);}
            WORLD_EMISSION.put(material,type);
        }
        type.record(buffers.getBuffer(type),mesh.handle(),pose,values);
        return true;
    }

    public static void endEmission(net.minecraft.client.renderer.MultiBufferSource.BufferSource buffers,RenderType material){
        buffers.endBatch(material);
        if(worldGun()){
            var recorded=WORLD_EMISSION.get(material);
            // Iris controls its own segment flush. A plain source ends the
            // current glow at exactly the same boundary as the streamed type.
            if(recorded!=null&&!recorded.iris)buffers.endBatch(recorded);
        }
    }

    // Three unsorted POSITION triangles carry one complete record in the owner's
    // own segment. Split integer fields into exact shorts (no NaN bit casts).
    // No side queue or per-player geometry survives a flush or a skipped pass.
    private static final class WorldEmission extends RenderType {
        private static final int BYTES=27*Float.BYTES;
        private final boolean iris;
        WorldEmission(RenderType material,boolean iris){
            super("destiny2mod_mesh_emission",DefaultVertexFormat.POSITION,VertexFormat.Mode.TRIANGLES,
                4096,material.affectsCrumbling(),false,material::setupRenderState,material::clearRenderState);
            this.iris=iris;
        }
        void record(VertexConsumer out,int handle,Matrix4f m,SourceMeshDrawAttributes.Values values){
            out.addVertex(m.m00(),m.m01(),m.m02());
            out.addVertex(m.m03(),m.m10(),m.m11());
            out.addVertex(m.m12(),m.m13(),m.m20());
            out.addVertex(m.m21(),m.m22(),m.m23());
            out.addVertex(m.m30(),m.m31(),m.m32());
            out.addVertex(m.m33(),handle&65535,handle>>>16);
            int light=values.light(),overlay=values.overlay(),color=values.rgba();
            out.addVertex(light&65535,light>>>16,overlay&65535);
            out.addVertex(overlay>>>16,color&65535,color>>>16);
            var id=values.entity();
            if(iris)out.addVertex(id.entity(),id.blockEntity(),id.item());
            else out.addVertex(0,0,0);
        }
        private static int pair(java.nio.ByteBuffer b,int at){
            return (int)b.getFloat(at)|((int)b.getFloat(at+4)<<16);
        }
        @Override public void draw(MeshData data){
            // Iris has already applied the original EYES texture, blend, depth
            // and entity state, including the current shadow or camera view.
            try(data){
                var bytes=data.vertexBuffer().order(java.nio.ByteOrder.nativeOrder());
                if(bytes.remaining()%BYTES!=0)throw new IllegalStateException("Split world emission record");
                if(!iris)setupRenderState();
                BufferUploader.invalidate();
                var shader=RenderSystem.getShader();
                var view=RenderSystem.getModelViewMatrix();
                var projection=RenderSystem.getProjectionMatrix();
                var pose=new Matrix4f();
                var modelView=new Matrix4f();
                for(int i=bytes.position();i<bytes.limit();i+=BYTES){
                    var mesh=ResidentEntityMesh.recorded(pair(bytes,i+64));
                    if(mesh==null)throw new IllegalStateException("Released world emission geometry");
                    var entity=iris?new IrisEntityVertexContext.Snapshot((short)bytes.getFloat(i+96),
                        (short)bytes.getFloat(i+100),(short)bytes.getFloat(i+104)):null;
                    var values=new SourceMeshDrawAttributes.Values(pair(bytes,i+72),pair(bytes,i+80),pair(bytes,i+88),entity);
                    pose.set(i,bytes);
                    if(iris)modelView.set(view).mul(pose);
                    else ((ResidentEntityShader)shader).eyesPose(pose);
                    submit(mesh.vertices(),mesh.attributes(),values,iris?modelView:view,projection,shader);
                }
            }finally{
                VertexBuffer.unbind();
                if(!iris){
                    if(RenderSystem.getShader() instanceof ResidentEntityShader shader)shader.resetPose();
                    clearRenderState();
                }
            }
        }
    }

    /** NativeGear reconstructs the exact pre-model-view CPU attribute space.
     * Unidentified vanilla shaders retain their existing streaming consumer. */
    public static boolean localVerticesSupported(RenderType type,boolean emission){
        if(emission&&worldGun())return MeshShaders.isIrisShaderPackInUse()
            ?MeshShaders.IRIS_BATCH!=null&&irisLocalVerticesSupported(true)
            :MeshRenderTypes.residentSupported(type,true);
        if(!MeshShaders.isIrisShaderPackInUse()&&NativeGearRenderer.owns(type))
            return !emission&&NativeGearRenderer.supportsResidentVertices();
        if(MeshRenderTypes.residentSupported(type,emission))return true;
        return localVerticesSupported(emission);
    }
    public static boolean localVerticesSupported(boolean emission){
        if(emission&&worldGun())return false;
        return irisLocalVerticesSupported(emission);
    }
    private static boolean irisLocalVerticesSupported(boolean emission){
        // Iris derives NormalMat from the captured model-view/bone product.
        if(!MeshShaders.isIrisShaderPackInUse())return false;
        var shader=emission?net.minecraft.client.renderer.GameRenderer.getRendertypeEyesShader()
            :net.minecraft.client.renderer.GameRenderer.getRendertypeEntityCutoutShader();
        if(shader==null||!shader.getClass().getName().equals("net.irisshaders.iris.pipeline.programs.ExtendedShader")
            ||shader.getUniform("ModelViewMat")==null)return false;
        var known=NORMAL_SPACE_CONTRACTS.get(shader);
        if(known!=null)return known;
        boolean supported=linkedNormalSpaceSupported(shader.getId(),shader.getUniform("NormalMat")!=null);
        NORMAL_SPACE_CONTRACTS.put(shader,supported);
        return supported;
    }
    /** Iris's real linked inputs determine whether a normal transform is needed.
     * Its extra tangent is named at_tangent; only the standard Normal input
     * receives the constructor-time iris_ prefix. An unused direction stream
     * cannot change the existing position/model-view contract. */
    static boolean linkedNormalSpaceSupported(int program,boolean normalMatrixPresent){
        return normalMatrixPresent
            ||org.lwjgl.opengl.GL20.glGetAttribLocation(program,"iris_Normal")<0
                &&org.lwjgl.opengl.GL20.glGetAttribLocation(program,"Normal")<0
                &&org.lwjgl.opengl.GL20.glGetAttribLocation(program,"at_tangent")<0;
    }
    public static boolean queued(VertexBuffer vertices){
        for(var scope=current;scope!=null;scope=scope.previous)
            for(var draw:scope.draws)if(draw.vertices==vertices)return true;
        return false;
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void reload(net.neoforged.neoforge.client.event.RegisterShadersEvent ignored){
        NORMAL_SPACE_CONTRACTS.clear();WORLD_EMISSION.clear();
        modelDraws.clear();
        if(transientBuffer!=null){transientBuffer.close();transientBuffer=null;}
        if(transientMemory!=null){transientMemory.close();transientMemory=null;}
        IrisWeaponMotionBridge.reload();
        ResidentEntityMesh.clearAll();
        com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.reload(ignored.getResourceProvider());
    }
    public static void enqueue(VertexBuffer vertices,RenderType type,Matrix4f pose,boolean emission) {
        if(!active())throw new IllegalStateException("Rigid sword draw outside its item scope");
        enqueue(vertices,type,pose,new Matrix3f(pose).invert().transpose(),emission);
    }
    public static void enqueue(VertexBuffer vertices,RenderType type,Matrix4f pose,Matrix3f normal,boolean emission) {
        enqueue(vertices,type,pose,normal,emission,null);
    }
    public static void enqueue(VertexBuffer vertices,RenderType type,Matrix4f pose,Matrix3f normal,boolean emission,VertexPreparation preparation) {
        enqueue(vertices,type,pose,normal,emission,preparation,null);
    }
    public static void enqueue(VertexBuffer vertices,RenderType type,Matrix4f pose,Matrix3f normal,boolean emission,VertexPreparation preparation,Object temporalMesh) {
        enqueue(vertices,type,pose,normal,emission,preparation,temporalMesh,null,null);
    }
    public static void enqueue(VertexBuffer vertices,RenderType type,Matrix4f pose,Matrix3f normal,boolean emission,VertexPreparation preparation,Object temporalMesh,
                               SourceMeshDrawAttributes.Stream attributeStream,SourceMeshDrawAttributes.Values attributes) {
        if(!active())throw new IllegalStateException("Rigid draw outside its item scope");
        if(emission&&current.kind==Kind.WORLD_GUN)throw new IllegalArgumentException("World gun emission must use the original world batch");
        boolean nativeSpace=!MeshShaders.isIrisShaderPackInUse()&&(NativeGearRenderer.owns(type)||MeshRenderTypes.residentSupported(type,emission));
        var modelView=new Matrix4f(RenderSystem.getModelViewMatrix());
        if(!nativeSpace)modelView.mul(pose);
        current.draws.add(new Draw(vertices,type,modelView,new Matrix4f(RenderSystem.getProjectionMatrix()),emission,
            nativeSpace?new Matrix4f(pose):null,nativeSpace?new Matrix3f(normal):null,preparation,temporalMesh,attributeStream,attributes));
    }
    @Override public void close() {
        if(closed)return;closed=true;
        try {
            draws.sort(java.util.Comparator.comparing(Draw::emission));
            for(var draw:draws)draw(draw);
        } finally {
            draws.clear();current=previous;
        }
    }
}
