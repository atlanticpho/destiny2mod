package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.compat.IrisShadowPass;
import com.atlanticpho.destiny2mod.client.event.ClientEvent;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL32;
import org.lwjgl.opengl.GL43;
import org.lwjgl.system.MemoryStack;

/** A temporary private MRT attachment on an already-owned, actual Iris draw.
 * No second geometry pass, CPU mesh upload, depth copy, or GPU readback is involved. */
public final class IrisWeaponMotionBridge {
    private static final int SLOT = PhotonWeaponMotionPatch.OUTPUT;
    private static final WeaponMeshTemporalHistory HISTORY = new WeaponMeshTemporalHistory();
    private static final WeaponSkinTemporalHistory SKIN_HISTORY = new WeaponSkinTemporalHistory();
    private static long historyEpoch;
    private static final WeaponMotionFrameGate FRAME_GATE = new WeaponMotionFrameGate();
    private static final Map<ShaderInstance, Locations> PROGRAMS = new IdentityHashMap<>();
    private static Scope current;
    private static Lease lease, scratch;

    // One attachment is borrowed at a time. Only context limits and scratch
    // storage are stable. Read the actual attachment and mask on every draw.
    static void prepareDrawState(){
        if(scratch!=null)return;
        RenderSystem.assertOnRenderThread();
        lastMaxDrawBuffers=GL11.glGetInteger(GL20.GL_MAX_DRAW_BUFFERS);
        lastMaxAttachments=GL11.glGetInteger(GL30.GL_MAX_COLOR_ATTACHMENTS);
        scratch=new Lease(lastMaxDrawBuffers);
    }
    private static final float[] ZERO_COLOR=new float[4];
    private static int texture, width, height, clearFbo;
    private static long textureFrame = Long.MIN_VALUE, validFrame = Long.MIN_VALUE;
    private static Object textureWorld;
    private static long sourceGeneration, appliedGeneration;
    public static long patchedPairs, samplerRegistrations, ownedDraws, validDraws, armDraws, meshDraws;
    public static long rejectedPrograms, rejectedTargets, attachmentRestores, textureClears, compositeReads;
    public static long restoresFailed, restoreAudits, shaderApplies;
    public static long firstPersonMeshDraws, worldMeshDraws, targetResizes;
    public static long validArmDraws, validFirstPersonMeshDraws, validWorldMeshDraws;
    public static long shaderReloadInvalidations;
    public static long skinPrepared, skinDraws, validSkinDraws, rejectedSkinPrograms;
    private static final java.util.Set<String> PATCHED_NAMES=new java.util.LinkedHashSet<>();
    private static final java.util.Set<String> REJECTED_NAMES=new java.util.LinkedHashSet<>();
    public static int lastFramebuffer, lastMaxDrawBuffers, lastMaxAttachments;

    private IrisWeaponMotionBridge() {}
    private record Locations(int enabled, int matrix, int output, int skin, int count, int block, int binding) {}

    // Shared by consecutive arm and body passes. Never cache an owner or
    // ItemStack here, and compare both mutable identity components each time.
    private static net.minecraft.resources.ResourceLocation lastGun;
    private static String lastInstance,lastMotionKey;
    static String motionKey(net.minecraft.resources.ResourceLocation gun,String instance) {
        if(!gun.equals(lastGun)||!instance.equals(lastInstance)){
            lastGun=gun;
            lastInstance=instance;
            lastMotionKey=new StringBuilder().append(gun).append('/').append(instance).toString();
        }
        return lastMotionKey;
    }

    public static Scope begin(ItemStack stack, LivingEntity owner, Object mesh, boolean firstPerson, Matrix4f clip, boolean arm) {
        var mc = Minecraft.getInstance();
        var gun = IGun.getIGunOrNull(stack);
        String weapon = gun == null ? "" : ShotContext.weaponId(stack);
        boolean eligible = mesh != null && owner != null && mc.level != null && owner.level() == mc.level
            && MeshShaders.isIrisShaderPackInUse() && !IrisShadowPass.active() && !weapon.isEmpty()
            && NativeWeaponInstance.same(stack, owner.getMainHandItem())
            && (!firstPerson || owner == mc.player && mc.options.getCameraType().isFirstPerson()
                && mc.gameRenderer.getMainCamera().getEntity() == owner)
            && clip != null && clip.isFinite();
        int slot = owner instanceof Player player ? player.getInventory().selected : 0;
        return new Scope(eligible, mc.level, owner, mesh, slot,
            eligible ? motionKey(gun.getGunId(stack),weapon) : "", firstPerson, clip, arm);
    }

    public static final class Scope implements AutoCloseable {
        private final Scope previous;
        private final boolean eligible, firstPerson, arm;
        private final Object world, owner, mesh;
        private final int slot;
        private final String weapon;
        private final Matrix4f clip;
        private boolean closed;
        private boolean skinPrepared, skinAccepted, skinValid, skinRepeated;
        private int skinBuffer, skinCount;
        private long skinEpoch;
        private Scope(boolean eligible, Object world, Object owner, Object mesh, int slot, String weapon,
                      boolean firstPerson, Matrix4f clip, boolean arm) {
            this.previous=current; this.eligible=eligible; this.world=world; this.owner=owner; this.mesh=mesh;
            this.slot=slot; this.weapon=weapon; this.firstPerson=firstPerson; this.clip=clip; this.arm=arm;
            current=this;
        }
        @Override public void close() {
            if(closed)return; closed=true;
            try { beforeShaderClear(); } finally {
                if (skinPrepared && !skinAccepted) {
                    SKIN_HISTORY.invalidate(owner,mesh,slot,weapon,firstPerson);
                    if(skinRepeated)suppressFrame();
                }
                current=previous;
            }
        }
    }

    /** Existing captured palette and pose: no additional skeleton evaluation. */
    public static void expectSkin() { if(current!=null && current.eligible)current.skinPrepared=true; }
    public static WeaponSkinTemporalHistory.Sample captureSkin(float[] palette, Matrix4fc pose) {
        var draw=current;
        if(draw==null || !draw.eligible)return null;
        draw.skinPrepared=true;draw.skinEpoch=historyEpoch;skinPrepared++;
        var sample=SKIN_HISTORY.capture(ClientEvent.frameSeq(),draw.world,draw.owner,draw.mesh,draw.slot,
            draw.weapon,draw.firstPerson,palette,new Matrix4f(draw.clip).mul(pose));
        draw.skinRepeated=sample.repeated();
        if(sample.conflicted())suppressFrame();
        return sample;
    }
    public static void publishSkinBuffer(int buffer,int count,boolean valid) {
        var draw=current;
        if(draw==null || !draw.skinPrepared)return;
        draw.skinBuffer=buffer;draw.skinCount=count;draw.skinValid=valid;
    }

    private static void clearHistory() { HISTORY.clear();SKIN_HISTORY.clear();historyEpoch++; }
    private static void suppressFrame() {
        FRAME_GATE.suppress(ClientEvent.frameSeq());
    }
    private static Locations locations(ShaderInstance shader) {
        int block=-1,binding=-1;
        if(org.lwjgl.opengl.GL.getCapabilities().OpenGL43){
            int found=GL43.glGetProgramResourceIndex(shader.getId(),GL43.GL_SHADER_STORAGE_BLOCK,PhotonWeaponMotionPatch.SKIN_BLOCK);
            if(found!=GL43.GL_INVALID_INDEX
                && GL43.glGetProgramInterfacei(shader.getId(),GL43.GL_SHADER_STORAGE_BLOCK,GL43.GL_ACTIVE_RESOURCES)==1){
                block=found;binding=GL11.glGetInteger(GL43.GL_MAX_SHADER_STORAGE_BUFFER_BINDINGS)-1;
            }
        }
        return new Locations(GL20.glGetUniformLocation(shader.getId(),PhotonWeaponMotionPatch.ENABLED),
            GL20.glGetUniformLocation(shader.getId(),PhotonWeaponMotionPatch.MATRIX),
            GL30.glGetFragDataLocation(shader.getId(),"d2OwnedMotion"),
            GL20.glGetUniformLocation(shader.getId(),PhotonWeaponMotionPatch.SKIN_ENABLED),
            GL20.glGetUniformLocation(shader.getId(),PhotonWeaponMotionPatch.SKIN_COUNT),block,binding);
    }

    /** VertexBuffer hook: ExtendedShader.apply has now selected the real Iris FBO and program. */
    public static void afterShaderApply(ShaderInstance shader) {
        var draw=current;
        if(draw==null || !draw.eligible)return;
        shaderApplies++;
        if(lease!=null)beforeShaderClear();
        if(appliedGeneration!=sourceGeneration){
            clearHistory();PROGRAMS.clear();destroyTargets();appliedGeneration=sourceGeneration;shaderReloadInvalidations++;
        }
        if(!shader.getClass().getName().equals("net.irisshaders.iris.pipeline.programs.ExtendedShader"))return;
        var locations=PROGRAMS.get(shader);
        if(locations==null){
            locations=locations(shader);
            PROGRAMS.put(shader,locations);
        }
        if(locations.enabled<0 || locations.matrix<0 || locations.output!=SLOT){rejectedPrograms++;REJECTED_NAMES.add(shader.getName());return;}
        GL20.glUniform1i(locations.enabled,0);
        if(locations.skin>=0)GL20.glUniform1i(locations.skin,0);
        if(draw.skinPrepared && (draw.skinBuffer<=0 || draw.skinCount<=0 || locations.skin<0 || locations.count<0
            || locations.block<0 || locations.binding<0)){rejectedSkinPrograms++;return;}
        prepareDrawState();
        int max=lastMaxDrawBuffers,attachments=lastMaxAttachments;
        int fbo=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);lastFramebuffer=fbo;
        if(max<=SLOT || attachments<=SLOT || fbo==0 || !GL11.glIsEnabled(GL11.GL_DEPTH_TEST)
            || !GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK)
            || GL30.glGetFramebufferAttachmentParameteri(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0+SLOT,
                GL30.GL_FRAMEBUFFER_ATTACHMENT_OBJECT_TYPE)!=GL11.GL_NONE){rejectedTargets++;return;}
        int[] buffers=scratch.buffers;
        for(int i=0;i<max;i++){
            buffers[i]=GL11.glGetInteger(GL20.GL_DRAW_BUFFER0+i);
            if(buffers[i]==GL30.GL_COLOR_ATTACHMENT0+SLOT){rejectedTargets++;return;}
        }
        if(buffers[SLOT]!=GL11.GL_NONE){rejectedTargets++;return;}
        var mc=Minecraft.getInstance();
        try(var stack=MemoryStack.stackPush()){
            var viewport=stack.mallocInt(4);GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
            if(viewport.get(0)!=0 || viewport.get(1)!=0 || viewport.get(2)!=mc.getMainRenderTarget().width
                || viewport.get(3)!=mc.getMainRenderTarget().height){rejectedTargets++;return;}
            ensureTexture(viewport.get(2),viewport.get(3),draw.world);
            var mask=stack.malloc(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,SLOT,mask);
            for(int i=0;i<4;i++)scratch.mask[i]=mask.get(i)!=0;
            scratch.fbo=fbo;scratch.uniform=locations.enabled;scratch.skinUniform=locations.skin;
            scratch.blend=GL30.glIsEnabledi(GL11.GL_BLEND,SLOT);
            scratch.storage=null;
            lease=scratch;
            GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0+SLOT,GL11.GL_TEXTURE_2D,texture,0);
            buffers[SLOT]=GL30.GL_COLOR_ATTACHMENT0+SLOT;
            try{GL20.glDrawBuffers(buffers);}finally{buffers[SLOT]=GL11.GL_NONE;}
            GL30.glDisablei(GL11.GL_BLEND,SLOT);GL30.glColorMaski(SLOT,true,true,true,true);
            if(GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER)!=GL30.GL_FRAMEBUFFER_COMPLETE){
                rejectedTargets++;beforeShaderClear();return;
            }
            long now=ClientEvent.frameSeq();
            boolean valid;
            if(draw.skinPrepared){
                int point=locations.binding;
                int old=GL30.glGetIntegeri(GL43.GL_SHADER_STORAGE_BUFFER_BINDING,point);
                long start=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_START,point);
                long size=GL32.glGetInteger64i(GL43.GL_SHADER_STORAGE_BUFFER_SIZE,point);
                int generic=GL11.glGetInteger(GL43.GL_SHADER_STORAGE_BUFFER_BINDING);
                var prior=stack.mallocInt(1);
                GL43.glGetProgramResourceiv(shader.getId(),GL43.GL_SHADER_STORAGE_BLOCK,locations.block,
                    stack.ints(GL43.GL_BUFFER_BINDING),null,prior);
                lease.storage=new Storage(point,old,start,size,generic,shader.getId(),locations.block,prior.get(0));
                GL43.glShaderStorageBlockBinding(shader.getId(),locations.block,point);
                GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,point,draw.skinBuffer);
                org.lwjgl.opengl.GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,generic);
                GL20.glUniform1i(locations.skin,1);GL20.glUniform1i(locations.count,draw.skinCount);
                valid=draw.skinValid && draw.skinEpoch==historyEpoch;
                draw.skinAccepted=true;skinDraws++;if(valid)validSkinDraws++;
            }else{
                var history=HISTORY.capture(now,draw.world,draw.owner,draw.mesh,draw.slot,draw.weapon,draw.firstPerson,draw.clip);
                if(HISTORY.conflicted(now))suppressFrame();
                GL20.glUniformMatrix4fv(locations.matrix,false,history.writeMatrix(stack.mallocFloat(16)));
                valid=history.valid(now);
            }
            GL20.glUniform1i(locations.enabled,valid?1:0);
            ownedDraws++;if(draw.arm)armDraws++;else{meshDraws++;if(draw.firstPerson)firstPersonMeshDraws++;else worldMeshDraws++;}
            if(valid){
                validDraws++;validFrame=now;
                if(draw.arm)validArmDraws++;else if(draw.firstPerson)validFirstPersonMeshDraws++;else validWorldMeshDraws++;
            }
        } catch(RuntimeException ex) {
            beforeShaderClear();clearHistory();validFrame=Long.MIN_VALUE;throw ex;
        }
    }

    /** Runs before ShaderInstance.clear, and again in the owned scope's finally on exceptional exits. */
    public static void beforeShaderClear() {
        var saved=lease;if(saved==null)return;lease=null;
        GL20.glUniform1i(saved.uniform,0);
        if(saved.skinUniform>=0)GL20.glUniform1i(saved.skinUniform,0);
        if(saved.storage!=null){
            var s=saved.storage;
            GL43.glShaderStorageBlockBinding(s.program,s.block,s.blockBinding);
            if(s.buffer!=0 && s.size>0)GL30.glBindBufferRange(GL43.GL_SHADER_STORAGE_BUFFER,s.point,s.buffer,s.start,s.size);
            else GL30.glBindBufferBase(GL43.GL_SHADER_STORAGE_BUFFER,s.point,s.buffer);
            org.lwjgl.opengl.GL15.glBindBuffer(GL43.GL_SHADER_STORAGE_BUFFER,s.generic);
        }
        int bound=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        if(bound!=saved.fbo)GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,saved.fbo);
        GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0+SLOT,GL11.GL_TEXTURE_2D,0,0);
        GL20.glDrawBuffers(saved.buffers);
        if(saved.blend)GL30.glEnablei(GL11.GL_BLEND,SLOT);else GL30.glDisablei(GL11.GL_BLEND,SLOT);
        GL30.glColorMaski(SLOT,saved.mask[0],saved.mask[1],saved.mask[2],saved.mask[3]);
        if(bound!=saved.fbo)GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,bound);
        attachmentRestores++;
    }
    /** The fixture audits actual driver state. Normal draws perform the same
     * restoration without repeatedly reading it back solely for counters. */

    private record Storage(int point,int buffer,long start,long size,int generic,int program,int block,int blockBinding) {}
    private static final class Lease {
        int fbo,uniform,skinUniform;
        final int[] buffers;
        boolean blend;
        final boolean[] mask=new boolean[4];
        Storage storage;
        Lease(int count){buffers=new int[count];}
    }

    private static boolean directClear(){
        var caps=org.lwjgl.opengl.GL.getCapabilities();
        return caps.OpenGL44||caps.GL_ARB_clear_texture;
    }

    private static void ensureTexture(int w,int h,Object world) {
        RenderSystem.assertOnRenderThread();
        if(textureWorld!=world || width!=w || height!=h){
            destroyTargets();clearHistory();textureWorld=world;width=w;height=h;targetResizes++;
        }
        if(texture==0){
            int old=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
            texture=GL11.glGenTextures();GL11.glBindTexture(GL11.GL_TEXTURE_2D,texture);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MIN_FILTER,GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_MAG_FILTER,GL11.GL_NEAREST);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_S,GL12_CLAMP_TO_EDGE);
            GL11.glTexParameteri(GL11.GL_TEXTURE_2D,GL11.GL_TEXTURE_WRAP_T,GL12_CLAMP_TO_EDGE);
            GL11.glTexImage2D(GL11.GL_TEXTURE_2D,0,GL30.GL_RGBA32F,w,h,0,GL11.GL_RGBA,GL11.GL_FLOAT,(java.nio.ByteBuffer)null);
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,old);
            if(!directClear())clearFbo=GL30.glGenFramebuffers();
        }
        long now=ClientEvent.frameSeq();
        if(textureFrame==now)return;
        // Clear the owned RGBA32F image without switching the active Iris framebuffer.
        // NULL supplies zero for every component. No scissor, viewport or color mask is touched.
        if(directClear()){
            org.lwjgl.opengl.GL44.glClearTexImage(texture,0,GL11.GL_RGBA,GL11.GL_FLOAT,(java.nio.ByteBuffer)null);
            textureFrame=now;validFrame=Long.MIN_VALUE;textureClears++;
            return;
        }
        int previous=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        boolean scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        try(var stack=MemoryStack.stackPush()){
            var mask=stack.malloc(4);GL30.glGetBooleani_v(GL11.GL_COLOR_WRITEMASK,0,mask);
            try {
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,clearFbo);
                GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER,GL30.GL_COLOR_ATTACHMENT0,GL11.GL_TEXTURE_2D,texture,0);
                GL11.glDrawBuffer(GL30.GL_COLOR_ATTACHMENT0);
                GL11.glDisable(GL11.GL_SCISSOR_TEST);GL30.glColorMaski(0,true,true,true,true);
                GL30.glClearBufferfv(GL11.GL_COLOR,0,ZERO_COLOR);
                textureFrame=now;validFrame=Long.MIN_VALUE;textureClears++;
            } finally {
                GL30.glColorMaski(0,mask.get(0)!=0,mask.get(1)!=0,mask.get(2)!=0,mask.get(3)!=0);
                if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);
                GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,previous);
            }
        }
    }
    private static final int GL12_CLAMP_TO_EDGE=0x812F;
    private static void destroyTargets() {
        if(texture!=0)GL11.glDeleteTextures(texture);
        if(clearFbo!=0)GL30.glDeleteFramebuffers(clearFbo);
        texture=clearFbo=width=height=0;textureFrame=validFrame=Long.MIN_VALUE;textureWorld=null;
    }
    public static int texture() { return texture; }
    /** Called only by the actual composite uniform supplier. */
    public static boolean available() {
        var mc=Minecraft.getInstance();
        boolean valid=texture!=0 && textureWorld==mc.level && textureFrame==ClientEvent.frameSeq()
            && validFrame==textureFrame && FRAME_GATE.allows(textureFrame)
            && width==mc.getMainRenderTarget().width && height==mc.getMainRenderTarget().height
            && MeshShaders.isIrisShaderPackInUse();
        if(valid)compositeReads++;
        return valid;
    }
    public static long capturedFrame() { return textureFrame; }
    public static int historySize() { return HISTORY.size(); }
    public static void recordPatchedProgram(String name){patchedPairs++;PATCHED_NAMES.add(name);sourceGeneration++;}
    /** Read-only CPU counters; does not evaluate the live composite supplier or touch GL. */
    public static Map<String,Object> diagnostics(){
        var values=new java.util.LinkedHashMap<String,Object>();
        values.put("patched_pairs",patchedPairs);values.put("patched_names",new java.util.ArrayList<>(PATCHED_NAMES));
        values.put("sampler_registrations",samplerRegistrations);values.put("shader_applies",shaderApplies);
        values.put("owned_draws",ownedDraws);values.put("valid_draws",validDraws);values.put("arm_draws",armDraws);
        values.put("mesh_draws",meshDraws);values.put("fp_mesh_draws",firstPersonMeshDraws);values.put("world_mesh_draws",worldMeshDraws);
        values.put("valid_arm_draws",validArmDraws);values.put("valid_fp_mesh_draws",validFirstPersonMeshDraws);values.put("valid_world_mesh_draws",validWorldMeshDraws);
        values.put("rejected_programs",rejectedPrograms);values.put("rejected_program_names",new java.util.ArrayList<>(REJECTED_NAMES));
        values.put("rejected_targets",rejectedTargets);values.put("attachment_restores",attachmentRestores);
        values.put("restores_failed",restoresFailed);values.put("texture_clears",textureClears);values.put("composite_reads",compositeReads);
        values.put("target_resizes",targetResizes);values.put("texture_frame",textureFrame);values.put("valid_frame",validFrame);
        values.put("skin_prepared",skinPrepared);values.put("skin_draws",skinDraws);values.put("valid_skin_draws",validSkinDraws);
        values.put("rejected_skin_programs",rejectedSkinPrograms);values.put("skin_history_size",SKIN_HISTORY.size());
        values.put("suppressed_frame",FRAME_GATE.frame());values.put("suppressed_frames",FRAME_GATE.suppressions());
        values.put("shader_reload_invalidations",shaderReloadInvalidations);
        values.put("width",width);values.put("height",height);values.put("last_fbo",lastFramebuffer);
        values.put("max_draw_buffers",lastMaxDrawBuffers);values.put("max_attachments",lastMaxAttachments);values.put("history_size",HISTORY.size());
        values.put("gpu_dispatches",com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.dispatches);
        values.put("gpu_palette_uploads",com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.paletteUploads);
        values.put("gpu_previous_palette_uploads",com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.previousPaletteUploads);
        values.put("gpu_previous_palette_bytes",com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.previousPaletteBytes);
        values.put("gpu_previous_vertices",com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.previousVertices);
        values.put("gpu_vertices_readbacks",com.atlanticpho.destiny2mod.client.render.SourceSkinGpu.verticesReadbacks);
        values.put("resident_uploads",SourceSwordMeshRender.uploadedMeshes);values.put("resident_vertices",SourceSwordMeshRender.uploadedVertices);
        values.put("cpu_deformations",com.atlanticpho.destiny2mod.client.render.SourceMeshSkinning.cpuDeformations);
        return values;
    }
    public static void releaseWorld() {
        IrisWeaponTemporalBridge.clearHandHistory();
        lastGun=null;lastInstance=lastMotionKey=null;
        beforeShaderClear();clearHistory();PROGRAMS.clear();destroyTargets();scratch=null;
    }
    public static void reload() {
        releaseWorld();appliedGeneration=sourceGeneration;shaderReloadInvalidations++;
    }
}
