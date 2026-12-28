package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.*;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.client.render.AdsReticleMotion;
import com.google.gson.*;
import com.mojang.blaze3d.vertex.PoseStack;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import org.joml.Matrix4f;

/** Test-only observation of the already posed model, before the renderer clears its channels. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class BowAdsDiagnostic {
    private static boolean installed;
    private static long lastTick=Long.MIN_VALUE;
    private static final JsonArray rows=new JsonArray();
    private static final Gson JSON=new GsonBuilder().setPrettyPrinting().create();
    private static final Map<String,String> meshHosts=new HashMap<>();
    @SubscribeEvent public static void frame(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre event) {
        if(installed||!Boolean.getBoolean("destiny2mod.sourceWeaponClientSmoke")||!"requested_batch".equals(System.getProperty("destiny2mod.sourceSmokeScope")))return;
        installed=true;
        var previous=FirstPersonRenderGunEvent.posedModelProbe;
        FirstPersonRenderGunEvent.posedModelProbe=model->{if(previous!=null)previous.accept(model);capture(model);};
    }
    private static Object field(Object instance,Class<?> type,String name)throws ReflectiveOperationException{
        var f=type.getDeclaredField(name);f.setAccessible(true);return f.get(instance);
    }
    private static JsonArray matrix(Matrix4f value){return JSON.toJsonTree(value.get(new float[16])).getAsJsonArray();}
    private static JsonObject part(BedrockPart p){
        var row=new JsonObject();row.addProperty("name",p.name);row.addProperty("parent",p.getParent()==null?null:p.getParent().name);
        row.add("pivot",JSON.toJsonTree(new float[]{p.x,p.y,p.z}));row.add("offset",JSON.toJsonTree(new float[]{p.offsetX,p.offsetY,p.offsetZ}));
        row.add("rotation",JSON.toJsonTree(new float[]{p.xRot,p.yRot,p.zRot}));row.add("additional_quaternion",JSON.toJsonTree(new float[]{p.additionalQuaternion.x,p.additionalQuaternion.y,p.additionalQuaternion.z,p.additionalQuaternion.w}));
        var chain=new ArrayDeque<BedrockPart>();for(var at=p;at!=null;at=at.getParent())chain.push(at);
        var pose=new PoseStack();while(!chain.isEmpty())chain.pop().translateAndRotateAndScale(pose);row.add("global",matrix(pose.last().pose()));return row;
    }
    private static void capture(BedrockGunModel model){
        var mc=Minecraft.getInstance();if(mc.player==null||mc.level==null||mc.level.getGameTime()==lastTick)return;
        var stack=mc.player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);if(gun==null)return;
        var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();if(data.getSourceBow()==null)return;
        lastTick=mc.level.getGameTime();if(lastTick%5!=0)return;
        try{
            var row=new JsonObject();row.addProperty("weapon",gun.getGunId(stack).toString());row.addProperty("game_tick",lastTick);
            row.addProperty("aim",com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(mc.player).getSynAimingProgress());row.addProperty("attack",mc.options.keyAttack.isDown());
            var display=TimelessAPI.getGunDisplay(stack).orElseThrow();var controller=display.getAnimationStateMachine().getAnimationController();var tracks=new JsonArray();
            for(int i=0;i<40;i++){var runner=controller.getAnimation(i);if(runner==null)continue;var t=new JsonObject();t.addProperty("track",i);t.addProperty("animation",runner.getAnimation().name);t.addProperty("seconds",runner.getProgressNs()/1e9);if(runner.getTransitionTo()!=null)t.addProperty("transition",runner.getTransitionTo().getAnimation().name);tracks.add(t);}row.add("tracks",tracks);
            var bones=new JsonArray();for(String name:new String[]{"root","native_4a0810c4","native_714755bc","view","idle_view","iron_view"}){var p=model.getNode(name);if(p!=null)bones.add(part(p));}row.add("bones",bones);
            var base=(Matrix4f)field(null,AdsReticleMotion.class,"base");if(base!=null)row.add("rendered_base",matrix(base));
            row.addProperty("optic_alignment_x",AdsReticleMotion.alignmentX);row.addProperty("optic_alignment_y",AdsReticleMotion.alignmentY);
            String id=gun.getGunId(stack).toString();
            var modelId=display.getGeoLocation();var resourceId=net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(modelId.getNamespace(),"geo_models/"+modelId.getPath()+".json");
            if(!meshHosts.containsKey(id))try(var reader=mc.getResourceManager().openAsReader(resourceId)){
                var geo=JSON.fromJson(reader,JsonObject.class);
                for(var node:geo.getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject().getAsJsonArray("bones")){
                    var b=node.getAsJsonObject();if(b.has("poly_mesh")&&b.getAsJsonObject("poly_mesh").has("skinning")){meshHosts.put(id,b.get("name").getAsString());break;}
                }
            }
            var host=model.getNode(meshHosts.get(id));
            if(host!=null&&!host.cubes.isEmpty()){
                var cube=host.cubes.getFirst();
                var original=(float[])field(cube,cube.getClass(),"vertexData");var deformed=(float[])field(cube,cube.getClass(),"deformed");
                var mesh=new JsonObject();mesh.addProperty("host",host.name);mesh.add("original",JSON.toJsonTree(Arrays.copyOf(original,3)));mesh.add("deformed",JSON.toJsonTree(Arrays.copyOf(deformed,3)));mesh.add("host_state",part(host));row.add("mesh_probe",mesh);
            }
            rows.add(row);var dest=mc.gameDirectory.toPath().resolve("bow-ads-diagnostic.json");Files.writeString(dest,JSON.toJson(rows));
        }catch(Exception e){throw new IllegalStateException("Bow ADS diagnostic failed",e);}
    }
}
