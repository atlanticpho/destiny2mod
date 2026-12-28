package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.resources.ResourceLocation;
import java.util.*;

/** Cube asset exported alongside its editable Blockbench source. Units: model pixels. */
public final class PulseGrenadeModel {
    private record Cube(float[] from,float[] to,float[] origin,float[] rotation,float[] color){}
    private static volatile Map<Integer,List<Cube>> models=Map.of();
    private static final ResourceLocation MODEL=ResourceLocation.parse("destiny2mod:models/effect/pulse_grenade.json");
    @net.neoforged.bus.api.SubscribeEvent public static void reload(net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent e){
        e.registerReloadListener(new net.minecraft.server.packs.resources.SimplePreparableReloadListener<Map<Integer,List<Cube>>>(){
            @Override protected Map<Integer,List<Cube>> prepare(net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){
                var lightning=read(manager,2);
                return Map.of(0,read(manager,0),1,read(manager,1),2,lightning,7,lightning);
            }
            @Override protected void apply(Map<Integer,List<Cube>> data,net.minecraft.server.packs.resources.ResourceManager manager,net.minecraft.util.profiling.ProfilerFiller profiler){
                models=data;
            }
        });
    }
    private static float[] vector(JsonObject o,String key){var a=o.getAsJsonArray(key);float[] v=new float[a.size()];for(int i=0;i<v.length;i++)v[i]=a.get(i).getAsFloat();return v;}
    private static List<Cube> cubes(int style){
        return models.getOrDefault(style,models.getOrDefault(0,List.of()));
    }
    private static List<Cube> read(net.minecraft.server.packs.resources.ResourceManager manager,int style){
        var result=new ArrayList<Cube>();
        var resource=style==1?ResourceLocation.parse("destiny2mod:models/effect/flashbang_grenade.json"):style==2||style==7?ResourceLocation.parse("destiny2mod:models/effect/lightning_grenade.json"):MODEL;
        try(var reader=manager.openAsReader(resource)){
            for(var element:JsonParser.parseReader(reader).getAsJsonObject().getAsJsonArray("cubes")){
                var c=element.getAsJsonObject();result.add(new Cube(vector(c,"from"),vector(c,"to"),vector(c,"origin"),vector(c,"rotation"),vector(c,"color")));
            }
        }catch(Exception ex){com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.error("Cannot load pulse grenade model",ex);}
        return List.copyOf(result);
    }
    public static void render(PoseStack pose,VertexConsumer out,float age){
        render(pose,out,age,0);
    }
    public static void render(PoseStack pose,VertexConsumer out,float age,int style){
        render(pose,out,age,style,true);
    }
    /** A held/landed prop inherits its attachment transform instead of spinning inside the hand. */
    public static void renderAttached(PoseStack pose,VertexConsumer out,int style){
        render(pose,out,0,style,false);
    }
    private static final int[] FACE_CORNERS={0,1,3,2,4,6,7,5,0,4,5,1,2,3,7,6,0,2,6,4,1,5,7,3};
    private static void render(PoseStack pose,VertexConsumer out,float age,int style,boolean flying){
        if(!com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.authoredSkillEffectsAllowed())return;
        pose.pushPose();
        if(flying){pose.mulPose(Axis.YP.rotationDegrees(age*19));pose.mulPose(Axis.ZP.rotationDegrees(age*11));}
        pose.scale(1/16f,1/16f,1/16f);
        for(var c:cubes(style)){
            pose.pushPose();pose.translate(c.origin[0],c.origin[1],c.origin[2]);
            pose.mulPose(Axis.ZP.rotationDegrees(c.rotation[2]));pose.mulPose(Axis.YP.rotationDegrees(c.rotation[1]));pose.mulPose(Axis.XP.rotationDegrees(c.rotation[0]));
            pose.translate(-c.origin[0],-c.origin[1],-c.origin[2]);
            for(int i:FACE_CORNERS)vertex(out,pose,(i&1)==0?c.from[0]:c.to[0],(i&2)==0?c.from[1]:c.to[1],(i&4)==0?c.from[2]:c.to[2],c.color[0],c.color[1],c.color[2],c.color[3]);
            pose.popPose();
        }
        pose.popPose();
    }
    public static void vertex(VertexConsumer out,PoseStack p,float x,float y,float z,float r,float g,float b,float a){
        out.addVertex(p.last(),x,y,z).setColor(r,g,b,a).setUv(.5f,.5f).setLight(LightTexture.FULL_BRIGHT);
    }
    private PulseGrenadeModel(){}
}
