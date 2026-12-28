package com.atlanticpho.destiny2mod.client.effects;

import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import java.util.*;

/** Draws authored effect data in the world's translucent particle phase, with hand/world depth. */
public final class SnowstormEffects extends SimplePreparableReloadListener<Map<String,SnowstormDefinition>> {
    public static final SnowstormEffects INSTANCE=new SnowstormEffects();
    private static final org.slf4j.Logger LOG=com.mojang.logging.LogUtils.getLogger();
    private static Map<String,SnowstormDefinition> definitions=Map.of();
    private static final Map<String,RenderType> materials=new HashMap<>();
    // Exact authored skill names only. Keep unrelated weapon/Walker effects and
    // all research resources intact; callers cannot re-enable these substitutes.
    private static final Set<String> AUTHORED_SKILL_EFFECTS=Set.of(
        "arc_body","arc_detonation","ball_lightning","ballistic_impact","barrier_edge",
        "chain_flash","combination_impact","d2_arc_field","d2_arc_cloud","d2_arc_shell",
        "d2_arc_bolt","d2_arc_core","d2_arc_spark","empowering_rift","flash_burst","glide_wisp",
        "grenade_core","healing_rift","kinetic_concussion","lightning_cone","orb_halo",
        "orb_of_power","pulse_shell","rocket_trail",
        "storm_aura","storm_bolt","storm_chain","storm_impact",
        "super_body_pulse","super_slam","thruster_trail","thundercrash_impact",
        "thundercrash_trail","thunder_wave");
    static boolean admitted(String name){return !AUTHORED_SKILL_EFFECTS.contains(name)
        ||GuardianElementEffects.authoredSkillEffectsAllowed();}
    private static final Vec3 X_AXIS=new Vec3(1,0,0),Y_AXIS=new Vec3(0,1,0),Z_AXIS=new Vec3(0,0,1);
    @Override protected Map<String,SnowstormDefinition> prepare(ResourceManager manager,ProfilerFiller profiler){
        Map<String,SnowstormDefinition> result=new HashMap<>();
        for(var entry:manager.listResources("guardian_effects",id->id.getNamespace().equals("destiny2mod")&&id.getPath().endsWith(".particle.json")).entrySet()){
            String path=entry.getKey().getPath();
            String name=path.substring("guardian_effects/".length(),path.length()-".particle.json".length());
            if(!admitted(name))continue;
            try(var reader=entry.getValue().openAsReader()){
                var d=new SnowstormDefinition(JsonParser.parseReader(reader).getAsJsonObject());
                var texture=texture(d);if(manager.getResource(texture).isEmpty())throw new IllegalArgumentException("Missing texture: "+texture);
                result.put(name,d);
            }catch(Exception ex){LOG.error("Cannot load Snowstorm effect {}",entry.getKey(),ex);}
        }
        return result;
    }
    @Override protected void apply(Map<String,SnowstormDefinition> data,ResourceManager manager,ProfilerFiller profiler){definitions=Map.copyOf(data);materials.clear();}
    public static SnowstormDefinition definition(String name){return definitions.get(name);}
    private static ResourceLocation texture(SnowstormDefinition d){return ResourceLocation.parse(d.texture.contains(":")?d.texture+".png":"destiny2mod:"+d.texture+".png");}
    public static RenderType material(SnowstormDefinition d){return materials.computeIfAbsent(d.texture,k->RenderType.create("destiny2mod_snowstorm_"+materials.size(),DefaultVertexFormat.PARTICLE,VertexFormat.Mode.QUADS,262144,false,true,
        RenderType.CompositeState.builder().setShaderState(new RenderStateShard.ShaderStateShard(GameRenderer::getParticleShader))
        .setTextureState(new RenderStateShard.TextureStateShard(texture(d),false,false))
        .setTransparencyState(RenderStateShard.TRANSLUCENT_TRANSPARENCY).setCullState(RenderStateShard.NO_CULL)
        .setDepthTestState(RenderStateShard.LEQUAL_DEPTH_TEST).setWriteMaskState(RenderStateShard.COLOR_WRITE)
        .setLightmapState(RenderStateShard.LIGHTMAP).setOutputState(RenderStateShard.PARTICLES_TARGET).createCompositeState(false)));}
    public static void draw(String name,float ticks,boolean repeat,long seed,PoseStack pose,MultiBufferSource buffers,Vec3 view){draw(name,ticks,repeat,seed,pose,buffers,view,java.util.function.UnaryOperator.identity());}
    public static void draw(String name,float ticks,boolean repeat,long seed,PoseStack pose,MultiBufferSource buffers,Vec3 view,java.util.function.UnaryOperator<Vec3> attachment){
        
        var d=definition(name);if(d==null||ticks<0)return;
        if(VolumetricEffects.draw(name,d,ticks,repeat,seed,pose,buffers,view,attachment))return;
        double seconds=ticks/20.;long cycle=repeat?(long)(seconds/d.period):0;
        // Keep particles from earlier emissions alive when lifetime exceeds period.
        int overlaps=repeat?Math.min(32,(int)Math.ceil(d.lifetime/d.period)):1;
        var out=buffers.getBuffer(material(d));
        for(int previous=0;previous<overlaps&&cycle-previous>=0;previous++){
            double age=seconds-(cycle-previous)*d.period;if(age>=d.lifetime)continue;
            for(int i=0;i<d.count;i++){
                var s=d.sample(age,i,seed+(cycle-previous)*104729);if(s==null||s.alpha()<.002)continue;
                var center=attachment.apply(new Vec3(s.x(),s.y(),s.z()));
                    Vec3 right,up;
                    if(d.groundPlane){right=X_AXIS;up=Z_AXIS;}
                    else {
                        Vec3 forward=view.subtract(center).normalize();
                        right=forward.cross(Y_AXIS).normalize();
                        if(right.lengthSqr()<.01)right=X_AXIS;
                        up=right.cross(forward).normalize();
                    }
                    double a=Math.toRadians(s.rotation()),cos=Math.cos(a),sin=Math.sin(a);
                    double rx=(right.x*cos+up.x*sin)*s.width(),ux=(up.x*cos-right.x*sin)*s.height();
                    double ry=(right.y*cos+up.y*sin)*s.width(),uy=(up.y*cos-right.y*sin)*s.height();
                    double rz=(right.z*cos+up.z*sin)*s.width(),uz=(up.z*cos-right.z*sin)*s.height();
                    int x=d.tileU(s.frame()),y=d.tileV(s.frame());
                    for(int k=0;k<4;k++){
                        boolean east=k==1||k==2,top=k>=2;
                        int side=east?1:-1,height=top?1:-1;
                        out.addVertex(pose.last(),(float)(center.x+side*rx+height*ux),(float)(center.y+side*ry+height*uy),
                            (float)(center.z+side*rz+height*uz)).setColor(s.r(),s.g(),s.b(),s.alpha())
                            .setUv((float)(east?x+d.tileWidth:x)/d.textureWidth,(float)(top?y:y+d.tileHeight)/d.textureHeight).setLight(LightTexture.FULL_BRIGHT);
                    }
            }
        }
    }
    /** Apply the authored flipbook and fade to the actual posed armor quad, never a solid body fill. */
    public static void surface(String name,float ticks,int index,List<Vector3f> points,int offset,MultiBufferSource buffers){
        
        var d=definition(name);if(d==null)return;double age=(ticks/20.+index*.037)%d.lifetime;
        var s=d.sample(age,index,1729);if(s==null)return;var out=buffers.getBuffer(material(d));int x=d.tileU(s.frame()),y=d.tileV(s.frame());
        for(int k=0;k<4;k++){var v=points.get(offset+k);out.addVertex(v.x,v.y,v.z).setColor(s.r(),s.g(),s.b(),s.alpha()*.8f).setUv((float)(k==1||k==2?x+d.tileWidth:x)/d.textureWidth,(float)(k>=2?y:y+d.tileHeight)/d.textureHeight).setLight(LightTexture.FULL_BRIGHT);}
    }
}
