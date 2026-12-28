package com.atlanticpho.destiny2mod.client.render.enemy;

import com.atlanticpho.destiny2mod.enemy.fallen.ShankPose;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenVariant;
import com.atlanticpho.destiny2mod.enemy.fallen.ShankEntity;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenAssets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.lwjgl.opengl.GL20;

/** Fallen infantry share the captain pipeline. Each species owns one body and its bind-space mounts. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class CaptainMeshRenderer extends MobRenderer<FallenInfantryEntity,CaptainMeshRenderer.Model> {
    private static Program program;
    private static Prepared prepared;
    private static final Set<FallenInfantryEntity> tracked=Collections.newSetFromMap(new IdentityHashMap<>());
    private static final Set<ShankEntity> drones=Collections.newSetFromMap(new IdentityHashMap<>());
    private static boolean demandDirty=true,lastResident,lastBatch,lastCloak;
    private static long outfitRevision;
    private static ClientLevel demandLevel;
    private static final Set<Part> demand=Collections.newSetFromMap(new IdentityHashMap<>());

    private static final Map<net.minecraft.world.entity.Entity,String> company=new IdentityHashMap<>();
    static final class Part {
        final CaptainMesh mesh;
        final RenderType type;
        final CaptainTexture texture;
        VertexBuffer vbo;
        CaptainIrisBatch iris;
        boolean extended;

        final ResourceLocation material;
        Part(CaptainMesh mesh,CaptainTexture texture){
            this(mesh,mesh.texture,texture);
        }
        Part(CaptainMesh mesh,ResourceLocation material,CaptainTexture texture){
            this.mesh=mesh;
            this.material=material;
            type=RenderType.entityCutoutNoCull(material);
            this.texture=texture;
        }
        void release(){
            if(vbo!=null){vbo.close();vbo=null;}
            if(iris!=null){iris.close();iris=null;}
        }
        void draw(ShaderInstance shader,float[] palette,int light,int overlay){
            type.setupRenderState();
            try {
                Program.bindDefaults(shader);
                shader.apply();
                if(palette!=null){
                    GL20.glUniform4fv(program.rows,palette);
                    GL20.glUniform4i(program.lighting,(light&65535)/16,(light>>>16)/16,overlay&65535,overlay>>>16);
                }
                vbo.bind();
                vbo.draw();
            } finally {
                VertexBuffer.unbind();
                shader.clear();
                type.clearRenderState();
            }
        }
    }

    private record Loadout(Part body,Part weapon,Part offhand) {}
    private record Drone(Part body,ShankPose.Rig rig) {}
    private record Prepared(Map<FallenVariant,Loadout> outfits,Map<ShankEntity.Kind,Drone> air,Map<String,CompanyRenderer.Skin> skins,List<Part> all,
                            Map<ResourceLocation,CaptainTexture> textures,PreparedTextureUploads.Batch transfers){
        void retire(){
            transfers.close();
            var manager=Minecraft.getInstance().getTextureManager();
            for(var part:all)part.release();
            for(var texture:textures.values())texture.retire(manager);
        }
    }

    private static final SimplePreparableReloadListener<Prepared> LOADER=new SimplePreparableReloadListener<>(){
        @Override protected Prepared prepare(ResourceManager resources,ProfilerFiller profiler){
            var parts=new LinkedHashMap<String,Part>();
            var textures=new LinkedHashMap<ResourceLocation,CaptainTexture>();
            java.util.function.Function<ResourceLocation,CaptainTexture> createTexture=k->new CaptainTexture(k,resources);
            var outfits=new IdentityHashMap<FallenVariant,Loadout>();
            try {
                for(var variant:FallenVariant.ALL.values()){
                    String species=variant.species();
                    var paths=FallenAssets.variant(variant).textures();
                    if(paths.length<2||paths.length>3)throw new IOException("Invalid mount count "+variant.id());
                    Part body=null,weapon=null,offhand=null;
                    for(int i=0;i<paths.length;i++){
                        var path=paths[i];
                        // The compiler names mesh and texture after the same source item.
                        String name=path.substring(path.lastIndexOf('/')+1,path.length()-4);

                        String key=species+"/"+name;
                        Part part=parts.get(key);
                        if(part==null){
                            var texture=CaptainMesh.resource(path);
                            var mesh=CaptainMesh.prepare(species,name,texture,resources,FallenAssets.bank(species).names().length);
                            part=new Part(mesh,textures.computeIfAbsent(texture,createTexture));
                            parts.put(key,part);
                        }

                        if(i==0)body=part;
                        else if(i==1)weapon=part;
                        else offhand=part;
                    }
                    outfits.put(variant,new Loadout(body,weapon,offhand));
                }
                var rigs=new HashMap<String,ShankPose.Rig>();
                var air=new EnumMap<ShankEntity.Kind,Drone>(ShankEntity.Kind.class);
                for(var kind:ShankEntity.Kind.values()){
                    var rig=rigs.get(kind.rig());
                    if(rig==null){
                        rig=ShankPose.Rig.load(resources,kind.rig());
                        rigs.put(kind.rig(),rig);
                    }
                    var texture=ShankRenderer.texture(kind);
                    var mesh=CaptainMesh.prepare("shank",kind.asset,texture,resources,rig.parent().length);
                    for(int i=1;i<mesh.pairs.length;i+=2)
                        if(mesh.pairs[i]!=-1)throw new IOException("Expected rigid Shank mount "+kind);
                    var part=new Part(mesh,textures.computeIfAbsent(texture,createTexture));
                    parts.put("shank/"+kind.asset,part);
                    air.put(kind,new Drone(part,rig));
                }
                var skins=CompanyRenderer.prepare(resources,parts,textures);
                return new Prepared(outfits,air,skins,List.copyOf(parts.values()),textures,new PreparedTextureUploads.Batch());
            }catch(IOException|RuntimeException|Error e){
                for(var texture:textures.values())texture.close();
                if(e instanceof IOException io)throw new UncheckedIOException(io);
                if(e instanceof RuntimeException runtime)throw runtime;
                throw (Error)e;
            }
        }
        @Override protected void apply(Prepared next,ResourceManager resources,ProfilerFiller profiler){
            demand.clear();
            if(prepared!=null)prepared.retire();
            var manager=Minecraft.getInstance().getTextureManager();
            next.textures.forEach(manager::register);
            demandDirty=true;prepared=next;
        }
    };

    static void reload(RegisterClientReloadListenersEvent event){event.registerReloadListener(LOADER);}
    static void shaders(RegisterShadersEvent event)throws IOException {
        CaptainIrisBatch.reload(event.getResourceProvider());
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
                CaptainMesh.resource("captain_skin"),DefaultVertexFormat.NEW_ENTITY),s->program=new Program(s));
    }
    private record Program(ShaderInstance shader,int rows,int lighting){
        // Same QUADS defaults as 1.21.1. Only the keys are constant across draws.
        private static final String[] SAMPLERS = new String[12];
        static {
            for (int i = 0; i < SAMPLERS.length; i++) SAMPLERS[i] = "Sampler" + i;
        }

        private static void bindDefaults(ShaderInstance shader) {
            for (int i = 0; i < SAMPLERS.length; i++) shader.setSampler(SAMPLERS[i], RenderSystem.getShaderTexture(i));
            if (shader.MODEL_VIEW_MATRIX != null) shader.MODEL_VIEW_MATRIX.set(RenderSystem.getModelViewMatrix());
            if (shader.PROJECTION_MATRIX != null) shader.PROJECTION_MATRIX.set(RenderSystem.getProjectionMatrix());
            if (shader.COLOR_MODULATOR != null) shader.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
            if (shader.GLINT_ALPHA != null) shader.GLINT_ALPHA.set(RenderSystem.getShaderGlintAlpha());
            if (shader.FOG_START != null) shader.FOG_START.set(RenderSystem.getShaderFogStart());
            if (shader.FOG_END != null) shader.FOG_END.set(RenderSystem.getShaderFogEnd());
            if (shader.FOG_COLOR != null) shader.FOG_COLOR.set(RenderSystem.getShaderFogColor());
            if (shader.FOG_SHAPE != null) shader.FOG_SHAPE.set(RenderSystem.getShaderFogShape().getIndex());
            if (shader.TEXTURE_MATRIX != null) shader.TEXTURE_MATRIX.set(RenderSystem.getTextureMatrix());
            if (shader.GAME_TIME != null) shader.GAME_TIME.set(RenderSystem.getShaderGameTime());
            if (shader.SCREEN_SIZE != null) {
                var window = Minecraft.getInstance().getWindow();
                shader.SCREEN_SIZE.set((float) window.getWidth(), (float) window.getHeight());
            }
            RenderSystem.setupShaderLights(shader);
        }

        Program(ShaderInstance shader){this(shader,location(shader,"BoneRows[0]"),location(shader,"LightOverlay"));}
        private static int location(ShaderInstance shader,String name){
            int location=GL20.glGetUniformLocation(shader.getId(),name);
            if(location<0)throw new IllegalStateException("Missing captain uniform "+name);
            return location;
        }
    }

    @SubscribeEvent public static void join(EntityJoinLevelEvent event){
        if(event.getLevel() instanceof ClientLevel && event.getEntity() instanceof FallenInfantryEntity e)demandDirty|=tracked.add(e);
        if(event.getLevel() instanceof ClientLevel && event.getEntity() instanceof ShankEntity e)demandDirty|=drones.add(e);
        if(event.getLevel() instanceof ClientLevel){
            var key=CompanyRenderer.key(event.getEntity());
            if(key!=null){company.put(event.getEntity(),key);demandDirty=true;}
        }
    }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event){
        if(event.getLevel() instanceof ClientLevel && event.getEntity() instanceof FallenInfantryEntity e)demandDirty|=tracked.remove(e);
        if(event.getLevel() instanceof ClientLevel && event.getEntity() instanceof ShankEntity e)demandDirty|=drones.remove(e);
        if(event.getLevel() instanceof ClientLevel&&company.remove(event.getEntity())!=null)demandDirty=true;
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(!(event.getLevel() instanceof ClientLevel level))return;
        tracked.removeIf(e->e.level()==level);
        company.keySet().removeIf(e->e.level()==level);
        drones.removeIf(e->e.level()==level);
        demandLevel=null;demandDirty=true;demand.clear();
        if(prepared!=null)for(var part:prepared.all)part.release();
    }

    private static void collect(Prepared state,Minecraft mc){
        demand.clear();
        for(var entity:tracked)if(entity.level()==mc.level){
            var outfit=state.outfits.get(entity.variant());
            demand.add(outfit.body);
            if(entity.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.PikeEntity)continue;
            demand.add(outfit.weapon);
            if(outfit.offhand!=null)demand.add(outfit.offhand);
        }
        for(var member:company.entrySet())if(member.getKey().level()==mc.level){
            state.skins.get(member.getValue()).request(demand);
            if(member.getKey() instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity)
                state.skins.get("wreck").request(demand);
        }
        for(var drone:drones)if(drone.level()==mc.level)demand.add(state.air.get(drone.kind).body);
    }

    @SubscribeEvent public static void riding(net.neoforged.neoforge.event.entity.EntityMountEvent event){
        if(event.getEntityMounting() instanceof FallenInfantryEntity actor&&tracked.contains(actor))demandDirty=true;
    }
    @SubscribeEvent public static void residency(RenderFrameEvent.Pre event){
        var state=prepared;
        if(state==null)return;
        var mc=Minecraft.getInstance();
        long revision=FallenInfantryEntity.clientOutfitRevision();
        boolean changed=demandDirty||demandLevel!=mc.level||outfitRevision!=revision;
        if(changed){
            collect(state,mc);
            demandDirty=false;demandLevel=mc.level;outfitRevision=revision;
        }
        boolean resident=!demand.isEmpty()&&!MeshShaders.isIrisShaderPackInUse();
        boolean batch=!demand.isEmpty()&&!resident&&CaptainIrisBatch.available();
        boolean cloak=resident&&CaptainIrisBatch.canCloak();
        if(changed||resident!=lastResident||batch!=lastBatch||cloak!=lastCloak){
            if(changed)for(var part:state.all)if(!demand.contains(part))part.release();
            if(!demand.isEmpty()){
                long bytes=RenderUploads.submitted(),start=System.nanoTime();
                try(var uploads=UploadState.textures()){
                    for(var part:demand)part.texture.request(state.transfers);
                }
                RenderUploads.chargeSince(start,bytes);
                for(var part:demand)configure(part,resident,batch,cloak);
            }
            lastResident=resident;lastBatch=batch;lastCloak=cloak;
        }
        if(state.transfers.pending())RenderUploads.offer(RenderUploads.Lane.ENTITY,CaptainMeshRenderer::advance);
    }
    private static void configure(Part part,boolean resident,boolean batch,boolean cloak){
        boolean compute=batch||cloak&&part.mesh.cloak;
        if((part.vbo!=null)==resident&&(part.iris!=null)==compute&&(!compute||part.extended==batch))return;
        part.release();
        long bytes=RenderUploads.submitted(),start=System.nanoTime();
        if(resident)part.vbo=part.mesh.upload();
        part.extended=batch;
        if(compute)part.iris=new CaptainIrisBatch(part.type,part.mesh.iris,
                part.mesh.cloak?RenderType.entityTranslucent(part.material):null,batch);
        RenderUploads.chargeSince(start,bytes);
    }
    private static void advance(FrameUploadBudget budget){
        if(prepared!=null)prepared.transfers.advanceWithin(budget);
    }

    static void drawShank(ShankEntity entity,float yaw,float partial,ShankRenderer.Pose pose,org.joml.Matrix4f matrix,
                          MultiBufferSource buffers,int light,int overlay,boolean ghost,boolean outline){
        var loadout=prepared.air.get(entity.kind);
        var part=loadout.body;
        pose.animate(entity,partial,loadout.rig,entity.shot());
        pose.palette(loadout.rig,part.mesh.pairs,matrix);
        // Iris wraps the main buffer as well as the shadow buffer. The pass,
        // not wrapper identity, determines whether attachments are visible.
        if(!ghost&&!outline&&!com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active()
                &&entity.level().getEntity(entity.getId())==entity)
            CaptainShotEffects.engines(entity,pose,loadout.rig,yaw,partial);
        submit(part,pose.rows,buffers,light,overlay,ghost,outline);
    }

    static CompanyRenderer.Skin skin(String key){return prepared.skins.get(key);}
    static void submit(Part part,float[] rows,MultiBufferSource buffers,int light,int overlay,boolean ghost,boolean outline){
        if(!ghost&&!outline){
            if(part.vbo!=null&&buffers==Minecraft.getInstance().renderBuffers().bufferSource()&&!MeshShaders.isIrisShaderPackInUse()){
                part.draw(program.shader,rows,light,overlay);
                return;
            }
            if(part.extended&&part.iris!=null&&CaptainIrisBatch.accepts(buffers)){
                var id=IrisEntityVertexContext.capture();
                if(id!=null){
                    part.iris.submit(buffers,rows,light,overlay,id);
                    return;
                }
            }
        }
        var type=outline?RenderType.outline(part.material):ghost?RenderType.itemEntityTranslucentCull(part.material):part.type;
        part.mesh.emit(buffers.getBuffer(type),rows,ghost?0x26ffffff:-1,overlay,light);
    }

    public CaptainMeshRenderer(EntityRendererProvider.Context context,String species){super(context,new Model(species),.65f);}
    @Override public ResourceLocation getTextureLocation(FallenInfantryEntity entity){return model.texture;}
    @Override protected void setupRotations(FallenInfantryEntity entity,PoseStack poses,float age,float yaw,float partial,float scale){
        poses.mulPose(Axis.YP.rotationDegrees(180-entity.firingYaw(yaw)));
    }
    @Override public void render(FallenInfantryEntity entity,float yaw,float partial,PoseStack poses,MultiBufferSource buffers,int light){
        if(entity.insideSkiff(partial))return;
        model.entity=entity;model.partial=partial;model.buffers=buffers;
        try {super.render(entity,yaw,partial,poses,buffers,light);}
        finally {model.entity=null;model.buffers=null;}
        if(!entity.cloaked())CaptainShotEffects.ward(entity,entity.ward);
    }
    @Override protected RenderType getRenderType(FallenInfantryEntity entity,boolean visible,boolean ghost,boolean outline){
        model.ghost=ghost;model.outline=!visible&&!ghost&&outline;
        if(entity.cloaked()&&visible)return RenderType.entityTranslucent(model.texture);
        if(visible&&!ghost)return prepared.outfits.get(entity.variant()).body.type;
        return super.getRenderType(entity,visible,ghost,outline);
    }
    static final class Model extends EntityModel<FallenInfantryEntity> {
        final CaptainMesh.Pose pose;
        final ResourceLocation texture;
        Model(String species){
            pose=new CaptainMesh.Pose(species);
            texture=CaptainMesh.resource(FallenAssets.variant(FallenVariant.defaultFor(species)).textures()[0]);
        }
        private final org.joml.Matrix4f modelPose=new org.joml.Matrix4f();
        FallenInfantryEntity entity;
        MultiBufferSource buffers;
        float partial;
        boolean ghost,outline;
        @Override public void setupAnim(FallenInfantryEntity entity,float swing,float amount,float time,float yaw,float pitch){}
        @Override public void renderToBuffer(PoseStack stack,VertexConsumer buffer,int light,int overlay,int color){
            var outfit=prepared.outfits.get(entity.variant());
            var body=outfit.body;
            boolean seated=entity.getVehicle() instanceof com.atlanticpho.destiny2mod.mobility.PikeEntity;
            var weapon=outfit.weapon;
            var offhand=outfit.offhand;
            // Undo LivingEntityRenderer's origin for vanilla pixel-space models.
            modelPose.set(stack.last().pose()).translate(0,1.501f,0).scale(-1,-1,1);
            pose.sample(entity,partial,body.mesh.pairs,modelPose);
            if(body.vbo!=null&&(seated||weapon.vbo!=null&&(offhand==null||offhand.vbo!=null))&&color==-1&&!entity.cloaked()&&!outline&&!ghost
                    &&buffers==Minecraft.getInstance().renderBuffers().bufferSource()&&!MeshShaders.isIrisShaderPackInUse()){
                body.draw(program.shader,pose.rows,light,overlay);
                if(seated)return;
                weapon.draw(program.shader,null,light,overlay);
                if(offhand!=null)offhand.draw(program.shader,null,light,overlay);
                return;
            }
            if(entity.cloaked()&&body.mesh.cloak&&color==-1&&!outline&&!ghost&&buffer instanceof BufferBuilder
                    &&body.iris!=null&&(seated||weapon.iris!=null&&(offhand==null||offhand.iris!=null))){
                boolean vanilla=!body.extended&&buffers==Minecraft.getInstance().renderBuffers().bufferSource()
                        &&!MeshShaders.isIrisShaderPackInUse();
                var context=body.extended&&CaptainIrisBatch.accepts(buffers)?IrisEntityVertexContext.capture():null;
                if(vanilla||context!=null){
                    body.iris.submitCloak(buffers,pose.rows,light,overlay,context);
                    if(seated)return;
                    weapon.iris.submitCloak(buffers,pose.rows,light,overlay,context);
                    if(offhand!=null)offhand.iris.submitCloak(buffers,pose.rows,light,overlay,context);
                    return;
                }
            }
            if(body.extended&&body.iris!=null&&(seated||weapon.iris!=null&&(offhand==null||offhand.iris!=null))&&color==-1&&!entity.cloaked()&&!outline&&!ghost
                    &&buffer instanceof BufferBuilder&&CaptainIrisBatch.accepts(buffers)){
                var context=IrisEntityVertexContext.capture();
                if(context!=null){
                    body.iris.submit(buffers,pose.rows,light,overlay,context);
                    if(seated)return;
                    weapon.iris.submit(buffers,pose.rows,light,overlay,context);
                    if(offhand!=null)offhand.iris.submit(buffers,pose.rows,light,overlay,context);
                    return;
                }
            }
            if(entity.cloaked())color=0x5ab4cde1;
            body.mesh.emit(buffer,pose.rows,color,overlay,light);
            if(seated)return;
            emitWeapon(weapon,color,overlay,light);
            if(offhand!=null)emitWeapon(offhand,color,overlay,light);
        }
        private void emitWeapon(Part weapon,int color,int overlay,int light){
            var key=weapon.mesh.texture;
            var type=outline?RenderType.outline(key):ghost?RenderType.itemEntityTranslucentCull(key)
                    :entity.cloaked()?RenderType.entityTranslucent(key):weapon.type;
            weapon.mesh.emit(buffers.getBuffer(type),pose.rows,color,overlay,light);
        }
    }
}
