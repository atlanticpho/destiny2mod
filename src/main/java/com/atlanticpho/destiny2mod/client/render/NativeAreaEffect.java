package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.network.ServerAreaEffect;
import com.google.gson.JsonObject;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import java.io.IOException;
import java.util.*;

/** Source area mesh and material controls. The source visual scale is independent of the MC damage radius. */
public final class NativeAreaEffect {
    private NativeAreaEffect(){}
    private static final String[] SLOTS={"Noise","Palette","Mask","Edge"};
    private static ShaderInstance shader;
    // CPU-only validation of an area profile must not initialize client render state.
    private static final class AreaPass {
        private static final RenderType TYPE=RenderType.create("native_perk_area",DefaultVertexFormat.NEW_ENTITY,
            VertexFormat.Mode.TRIANGLES,2048,false,false,RenderType.CompositeState.builder()
                .setShaderState(new RenderStateShard.ShaderStateShard(()->shader))
                .setTransparencyState(NativePerkParticles.ADD).setCullState(RenderStateShard.NO_CULL)
                .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
                .setOutputState(RenderStateShard.MAIN_TARGET).createCompositeState(false));
    }
    static final class Mesh {
        float visualScale;
        float[][] points;
        int[] indices;
        NativeMuzzleFlash.Texture[] textures;
        NativeParticleUniforms.Expression[] controls;
        transient NativeMipTexture.Sampler[] samplers;
        transient VertexBuffer vbo;
        private transient boolean[] perImpact;
        private transient String[] controlNames;

        void prepare(ResourceManager manager){
            perImpact=new boolean[controls.length];controlNames=new String[controls.length];
            for(int i=0;i<controls.length;i++){

                controlNames[i]="Control"+i;
                perImpact[i]=controls[i].reads("beam_length")||controls[i].reads("age");
            }
            samplers=new NativeMipTexture.Sampler[textures.length];
            for(int i=0;i<textures.length;i++)samplers[i]=NativePerkParticles.prepareSampler(manager,textures[i]);
        }
        void upload(){
            if(vbo!=null)return;
            try(var memory=new ByteBufferBuilder(Math.multiplyExact(indices.length,DefaultVertexFormat.NEW_ENTITY.getVertexSize()))){
                var buf=new BufferBuilder(memory,VertexFormat.Mode.TRIANGLES,DefaultVertexFormat.NEW_ENTITY);
                for(int i:indices){
                    var v=points[i];
                    buf.addVertex(v[0],v[1],v[2]).setColor(0xffffffff).setUv(v[6],v[7])
                        .setOverlay(0).setLight(0xf000f0).setNormal(v[3],v[4],v[5]);
                }
                vbo=ResidentMeshBuffers.upload(buf.buildOrThrow());
                points=null;indices=null;
            }
        }
        void close(){if(vbo!=null){vbo.close();vbo=null;}}
    }
    static void register(RegisterShadersEvent event)throws IOException{
        shader=null;
        event.registerShader(new ShaderInstance(event.getResourceProvider(),
            ResourceLocation.withDefaultNamespace("d2_perk_area"),DefaultVertexFormat.NEW_ENTITY),s->shader=s);
    }
    private record Impact(ServerAreaEffect packet,long start,Map<String,Float> inputs){}
    private static final List<Impact> active=new ArrayList<>();
    public static long draws,received;
    public static float lastRadius,lastIntensity;
    static void clear(){active.clear();}
    public static void receive(ServerAreaEffect packet){
        NativePerkParticles.worldChanged();
        var level=Minecraft.getInstance().level;
        if(level==null||packet.ticks()<=0||!(packet.radius()>0)||!Float.isFinite(packet.radius())
            ||!Double.isFinite(packet.point().lengthSqr()))return;
        var profile=NativeWeaponEffectDefinitions.perk(packet.gun());
        if(profile==null||profile.area==null)return;
        WeaponResourcePreparation.requestEffects(packet.gun());
        var inputs=new HashMap<String,Float>();

        active.add(new Impact(packet,level.getGameTime(),inputs));received++;
    }
    static void render(RenderLevelStageEvent event,PoseStack pose){
        if(active.isEmpty())return;
        double now=Minecraft.getInstance().level.getGameTime()+(double)event.getPartialTick().getGameTimeDeltaPartialTick(false);
        active.removeIf(i->now-i.start>=i.packet.ticks());
        if(active.isEmpty()||shader==null)return;
        AreaPass.TYPE.setupRenderState();
        try{
            // Clock-only registers are identical for all impacts sharing this mesh in this pass.
            var clocks=new IdentityHashMap<Mesh,float[][]>();
            for(var impact:active){
                var p=NativeWeaponEffectDefinitions.perk(impact.packet.gun());
                if(p==null||p.area==null||p.area.vbo==null)continue;
                draw(p.area,impact,now,pose,clocks.computeIfAbsent(p.area,m->new float[m.controls.length][]));
            }
        }finally{
            VertexBuffer.unbind();AreaPass.TYPE.clearRenderState();
        }
    }
    private static void draw(Mesh mesh,Impact impact,double now,PoseStack pose,float[][] clock){
        for(int i=0;i<SLOTS.length;i++){
            var tex=NativeMuzzleFlash.residentTexture(NativeMipTexture.resident(mesh.samplers[i]));
            if(tex==null)return;
            shader.setSampler(SLOTS[i],tex.getId());
        }
        impact.inputs.put("beam_length",mesh.visualScale);
        impact.inputs.put("age",(float)Math.max(0,(now-impact.start)/impact.packet.ticks()));
        for(int i=0;i<mesh.controls.length;i++){
            float[] v=clock[i];
            if(v==null){
                v=NativeParticleUniforms.evaluate(mesh.controls[i],(float)(now/20%28800),impact.inputs);
                if(!mesh.perImpact[i])clock[i]=v;
            }
            for(float x:v)if(!Float.isFinite(x))return;
            shader.safeGetUniform(mesh.controlNames[i]).set(v[0],v[1],v[2],v[3]);
            if(i==5){lastRadius=v[0];lastIntensity=v[1];}
        }
        var point=impact.packet.point();
        var modelView=new Matrix4f(RenderSystem.getModelViewMatrix()).mul(pose.last().pose())
            .translate((float)point.x,(float)point.y,(float)point.z);
        mesh.vbo.bind();
        mesh.vbo.drawWithShader(modelView,RenderSystem.getProjectionMatrix(),shader);
        draws++;
    }
}
