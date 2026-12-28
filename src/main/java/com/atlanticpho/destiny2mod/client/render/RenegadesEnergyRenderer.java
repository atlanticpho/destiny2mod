package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeResourceIndex;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.combat.RenegadesExotics;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.google.gson.Gson;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL14;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import java.util.*;
import java.util.function.Consumer;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;

/** Owned original PS atlases and particle curves on MC camera-facing geometry.
 * The original emitter scheduler and scene lighting are not executed here.
 * Held and thrown swords use the same anchor, extent and atlases. */
public final class RenegadesEnergyRenderer {
    private static final class Profile {int schema;float lifetime,length,width;float[] anchor;String[] frames;transient ResourceLocation[] textures;}
    private static final class Secondary {String kind;float lifetime;String[] frames;float[][] sizes;transient Profile strip;}
    private static final class SecondaryProfile {int schema;Secondary[] layers;}
    record Definitions(Map<ResourceLocation,Profile> strips,Map<ResourceLocation,SecondaryProfile> secondary){}
    private static Definitions definitions=new Definitions(Map.of(),Map.of());
    public static final SimplePreparableReloadListener<Definitions> DEFINITIONS=new SimplePreparableReloadListener<>(){
        @Override protected Definitions prepare(ResourceManager manager,ProfilerFiller profiler){return prepareDefinitions(manager);}
        @Override protected void apply(Definitions value,ResourceManager manager,ProfilerFiller profiler){definitions=value;}
    };
    public static long bladeDraws,boltDraws,secondaryDraws,resolvedStrips;
    // These are per-view positions, never static texture data or weapon state.
    private record Strip(int texture,Vector3f[] points,float gain){}
    private static final List<Strip> strips=new ArrayList<>();
    private static final float[][] UV={{0,0},{0,1},{1,1},{1,0}};
    private static final int[] TRIANGLES={0,1,2,0,2,3};
    static void beginFrame(){strips.clear();}
    /** Called inside NativeWeaponEffects' world projection scope after Iris
     * resolves the sky and entities. Keep scene depth, never write to it. */
    static void resolve(){
        if(strips.isEmpty())return;
        var shader=RenderSystem.getShader();
        int texture=RenderSystem.getShaderTexture(0);
        boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),depth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),
            cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),mask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB),
            sa=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),da=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        try{
            RenderSystem.enableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableCull();
            RenderSystem.enableBlend();RenderSystem.blendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE,GL11.GL_ZERO,GL11.GL_ONE);
            RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexColorShader);
            for(var strip:strips){
                RenderSystem.setShaderTexture(0,strip.texture);
                var b=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
                for(int i=0;i<4;i++){
                    var v=strip.points[i];
                    b.addVertex(v.x,v.y,v.z).setUv(UV[i][0],UV[i][1]).setColor(strip.gain,strip.gain,strip.gain,1f);
                }
                BufferUploader.drawWithShader(b.buildOrThrow());
                resolvedStrips++;
            }
        }finally{
            strips.clear();RenderSystem.setShader(()->shader);RenderSystem.setShaderTexture(0,texture);
            RenderSystem.depthMask(mask);RenderSystem.blendFuncSeparate(src,dst,sa,da);
            if(!blend)RenderSystem.disableBlend();
            if(cull)RenderSystem.enableCull();
            if(!depth)RenderSystem.disableDepthTest();
        }
    }
    private static Profile profile(ResourceLocation id){
        return definitions.strips().get(id);
    }
    static Definitions prepareDefinitions(ResourceManager manager){
        var gson=new Gson();
        var strips=new HashMap<ResourceLocation,Profile>();var extras=new HashMap<ResourceLocation,SecondaryProfile>();
        NativeResourceIndex.json(manager,id->id.getPath().endsWith("_energy.json")).forEach((id,file)->{
            boolean secondary=id.getPath().endsWith("_secondary_energy.json");
            String suffix=secondary?"_secondary_energy.json":"_energy.json";
            var key=ResourceLocation.fromNamespaceAndPath(id.getNamespace(),id.getPath().substring("native/".length(),id.getPath().length()-suffix.length()));
            try(var reader=file.openAsReader()){
                if(secondary){
                    var p=gson.fromJson(reader,SecondaryProfile.class);
                    if(p.schema!=1||p.layers==null||p.layers.length>8)throw new IllegalArgumentException("Invalid secondary profile");
                    for(var l:p.layers){
                        if(!Float.isFinite(l.lifetime)||l.lifetime<=0||l.lifetime>5||l.frames==null||l.frames.length!=32||l.sizes==null||l.sizes.length!=32)throw new IllegalArgumentException("Invalid secondary clock");
                        l.strip=new Profile();l.strip.frames=l.frames;l.strip.textures=textures(manager,l.frames);
                        for(var size:l.sizes){if(size==null||size.length!=3)throw new IllegalArgumentException("Invalid secondary size");for(float v:size)if(!Float.isFinite(v)||Math.abs(v)>4)throw new IllegalArgumentException("Invalid secondary size");}
                    }
                    extras.put(key,p);return;
                }
                var p=gson.fromJson(reader,Profile.class);
                if(p.schema!=1||p.frames==null||p.frames.length!=32||p.anchor==null||p.anchor.length!=3
                    ||!Float.isFinite(p.length)||p.length<=0||p.length>4||!Float.isFinite(p.width)||p.width<=0||p.width>1
                    ||!Float.isFinite(p.lifetime)||p.lifetime<=0||p.lifetime>5)throw new IllegalArgumentException("Invalid owned energy strip");
                for(float anchor:p.anchor)if(!Float.isFinite(anchor))throw new IllegalArgumentException("Nonfinite energy anchor");
                p.textures=textures(manager,p.frames);strips.put(key,p);
            }catch(Exception e){throw new IllegalStateException("Cannot prepare energy definition "+id,e);}
        });
        return new Definitions(Map.copyOf(strips),Map.copyOf(extras));
    }
    private static ResourceLocation[] textures(ResourceManager manager,String[] frames)throws java.io.IOException{
        var result=new ResourceLocation[frames.length];for(int i=0;i<frames.length;i++){result[i]=ResourceLocation.parse(frames[i]);manager.getResourceOrThrow(result[i]);}return result;
    }
    public static void directReads(ResourceLocation gun,Consumer<ResourceLocation> read){
        var p=profile(gun);if(p!=null)for(var texture:p.textures)read.accept(texture);
        var extra=definitions.secondary().get(gun);if(extra!=null)for(var layer:extra.layers)for(var texture:layer.strip.textures)read.accept(texture);
    }
    public static void blade(ItemStack stack,PoseStack pose,MultiBufferSource buffers){
        if(!RenegadesExotics.is(stack,RenegadesExotics.PRAXIC))return;
        boolean deferred=MeshShaders.isIrisShaderPackInUse()&&NativeWeaponEffects.inWorldPass();
        if(deferred&&com.atlanticpho.destiny2mod.client.compat.IrisShadowPass.active())return;
        var id=((IGun)stack.getItem()).getGunId(stack);
        var p=profile(id);if(p==null)return;
        var camera=camera(pose);
        var axis=new Vector3f(0,-1,0);
        var origin=new Vector3f(p.anchor[0]/16,1.5f-p.anchor[1]/16,p.anchor[2]/16);
        float seconds=NativeWeaponEffects.effectTimeSeconds();
        // Two staggered MC births keep the light blade continuous while retaining
        // the original age-dependent colour, masks and lifetime in both layers.
        for(int i=0;i<2;i++)strip(p,pose,buffers,camera,origin,axis,p.length,p.width,
            (seconds/p.lifetime+i*.5f)%1,.85f,deferred);
        var extra=definitions.secondary().get(id);
        if(extra!=null){
            float anchorY=origin.y;
            for(var l:extra.layers)for(int i=0;i<2;i++){
                float age=(seconds/l.lifetime+i*.5f)%1;int frame=Math.clamp((int)(age*32),0,31);var size=l.sizes[frame];
                if(size[0]<=0||size[1]<=0)continue;
                origin.y=anchorY-size[2];
                strip(l.strip,pose,buffers,camera,origin,axis,size[0],size[1],age,.85f,deferred);
                secondaryDraws++;
            }
        }
        bladeDraws++;
    }
    public static boolean bolt(MountaintopGrenade entity,float partial,PoseStack pose,MultiBufferSource buffers){
        if(!entity.gunId().getPath().equals("weapon_1685137410"))return false;
        var p=profile(entity.gunId());if(p==null)return false;
        var motion=entity.getDeltaMovement();if(motion.lengthSqr()<1e-8)return true;
        var direction=new Vector3f((float)-motion.x,(float)-motion.y,(float)-motion.z).normalize();
        float length=Math.min(p.length,(float)(motion.length()*(entity.tickCount+partial)));
        if(length>.01f){
            // Entity head is the newest sample; a short source trail follows its
            // actual motion. Each shot owns its own clock and vanishes on impact.
            strip(p,pose,buffers,camera(pose),new Vector3f(),direction,length,p.width,
                ((entity.tickCount+partial)/20/p.lifetime)%1,1,false);
            boltDraws++;
        }
        return true;
    }
    private static Vector3f camera(PoseStack pose){return new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose()).invert().transformPosition(new Vector3f());}
    private static void strip(Profile p,PoseStack pose,MultiBufferSource buffers,Vector3f camera,Vector3f origin,Vector3f axis,float length,float width,float age,float gain,boolean deferred){
        var texture=p.textures[Math.clamp((int)(age*p.textures.length),0,p.textures.length-1)];
        var resident=Minecraft.getInstance().getTextureManager().getTexture(texture,null);
        if(resident==null||!PreparedTextureUploads.ready(resident))return;
        var side=new Vector3f(camera).sub(origin).cross(axis).negate();
        if(side.lengthSquared()<1e-8)side.set(1,0,0);else side.normalize();side.mul(width*.5f);
        var end=new Vector3f(axis).mul(length).add(origin);
        Vector3f[] points={new Vector3f(origin).sub(side),new Vector3f(origin).add(side),new Vector3f(end).add(side),new Vector3f(end).sub(side)};
        if(deferred){
            for(var point:points)pose.last().pose().transformPosition(point);
            strips.add(new Strip(resident.getId(),points,gain));
            return;
        }
        var type=MeshRenderTypes.emissiveTriangles(texture);
        var vertices=buffers.getBuffer(type);
        for(int i:TRIANGLES)vertices.addVertex(pose.last().pose(),points[i].x,points[i].y,points[i].z)
            .setColor(gain,gain,gain,1).setUv(UV[i][0],UV[i][1]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(15728880).setNormal(pose.last(),0,0,1);
    }
    private RenegadesEnergyRenderer(){}
}
