package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.security.MessageDigest;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.joml.Quaterniond;

/** Real reload inputs and rendered final bones against original NPZ expectations.
 * The external fixture is read only; no runtime curves or clocks are injected. */
final class SourceTraceArmsClientSmoke {
    private static JsonArray cases;
    private static final JsonArray results=new JsonArray();
    private static JsonObject fixture,row;
    private static int index=-1,age,wait,frames,timeout;
    private static volatile boolean equipped;
    private static boolean requested,sawSyncedReload;
    private static double minPhase,maxPhase,maxPosition,maxRotation,maxScale;
    private static final BitSet bins=new BitSet(10);
    private static final Map<String,double[]> extents=new TreeMap<>();
    private static String slug;

    private static void save(Minecraft mc){
        try{Files.writeString(mc.gameDirectory.toPath().resolve("source-trace-arms-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(results));}
        catch(Exception error){throw new IllegalStateException(error);}
    }
    private static void require(boolean condition,String message){
        if(condition)return;
        if(row!=null){row.addProperty("passed",false);row.addProperty("failure",message);row.addProperty("frames",frames);row.addProperty("minimum_phase",minPhase);row.addProperty("maximum_phase",maxPhase);results.add(row);save(Minecraft.getInstance());}
        throw new AssertionError(slug+": "+message);
    }
    private static String hash(byte[] bytes)throws Exception{return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));}
    private static double[] sample(JsonArray values,int lo,int hi,double alpha){
        double[] result=new double[3];for(int k=0;k<3;k++){
            double a=values.get(lo).getAsJsonArray().get(k).getAsDouble();
            result[k]=a+(values.get(hi).getAsJsonArray().get(k).getAsDouble()-a)*alpha;
        }return result;
    }
    private static void rendered(BedrockGunModel model){
        if(!requested||fixture==null||Minecraft.getInstance().player==null)return;
        var display=TimelessAPI.getGunDisplay(Minecraft.getInstance().player.getMainHandItem()).orElseThrow();
        require(display.getGunModel()==model,"Foreign model supplied rendered reload pose");
        var runner=display.getAnimationStateMachine().getAnimationController().getAnimation(0);
        if(runner==null||runner.isTransitioning()||runner.getTransitionTo()!=null)return;
        if(!runner.getAnimation().name.equals(fixture.get("clip").getAsString()))return;
        double time=runner.getProgressNs()/1e9,length=fixture.get("length").getAsDouble();
        double phase=Math.clamp(time/length,0,1);minPhase=Math.min(minPhase,phase);maxPhase=Math.max(maxPhase,phase);
        bins.set(Math.min(9,(int)(phase*10)));frames++;
        var times=fixture.getAsJsonArray("times");int hi=0;
        while(hi<times.size()-1&&times.get(hi).getAsDouble()<time)hi++;
        int lo=Math.max(0,hi-1);double start=times.get(lo).getAsDouble(),end=times.get(hi).getAsDouble();
        double alpha=end==start?0:Math.clamp((time-start)/(end-start),0,1);
        for(var entry:fixture.getAsJsonObject("nodes").entrySet()){
            String name=entry.getKey();var node=model.getNode(name);require(node!=null,"Missing actual rendered bone "+name);
            var expected=entry.getValue().getAsJsonObject();
            double[] position=sample(expected.getAsJsonArray("position"),lo,hi,alpha);
            double[] rotation=sample(expected.getAsJsonArray("rotation"),lo,hi,alpha);
            double[] scale=sample(expected.getAsJsonArray("scale"),lo,hi,alpha);
            double[] actual={node.offsetX*16,-node.offsetY*16,node.offsetZ*16};
            double[] actualScale={node.xScale,node.yScale,node.zScale};
            for(int k=0;k<3;k++){maxPosition=Math.max(maxPosition,Math.abs(actual[k]-position[k]));maxScale=Math.max(maxScale,Math.abs(actualScale[k]-scale[k]));}
            // MathUtil's XYZ Euler contract is Rz * Ry * Rx, identical to source mapping.
            var q=new Quaterniond().rotationZYX(Math.toRadians(rotation[2]),Math.toRadians(rotation[1]),Math.toRadians(rotation[0]));
            var a=new Quaterniond(node.additionalQuaternion).normalize();double sign=q.dot(a)<0?-1:1;
            double difference=Math.sqrt(Math.pow(a.x-sign*q.x,2)+Math.pow(a.y-sign*q.y,2)+Math.pow(a.z-sign*q.z,2)+Math.pow(a.w-sign*q.w,2));
            double angle=Math.toDegrees(4*Math.asin(Math.min(1,difference/2)));maxRotation=Math.max(maxRotation,angle);
            double[] range=extents.computeIfAbsent(name,ignored->new double[]{Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.POSITIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY,Double.NEGATIVE_INFINITY});
            for(int k=0;k<3;k++){range[k]=Math.min(range[k],actual[k]);range[k+3]=Math.max(range[k+3],actual[k]);}
            require(maxPosition<.012&&maxRotation<.04&&maxScale<.006,"Rendered/source TRS mismatch bone="+name+" phase="+phase+" position="+maxPosition+" angle="+maxRotation+" scale="+maxScale);
        }
    }
    private static void finish(Minecraft mc){
        require(frames>=40&&minPhase<.2&&maxPhase>.94,"Incomplete actual reload phase coverage: "+frames+" "+minPhase+".."+maxPhase);
        for(int bin=1;bin<9;bin++)require(bins.get(bin),"Missing rendered reload phase bin "+bin);
        var ranges=new JsonObject();for(var entry:extents.entrySet()){
            var e=entry.getValue();double span=Math.max(e[3]-e[0],Math.max(e[4]-e[1],e[5]-e[2]));ranges.addProperty(entry.getKey(),span);
            if(entry.getKey().equals("lefthand")||entry.getKey().equals("righthand")||entry.getKey().equals("native_52ede88c"))require(span>.2,"Original dynamic reload bone was frozen: "+entry.getKey());
        }
        row.addProperty("passed",true);row.addProperty("rendered_frames",frames);row.addProperty("minimum_phase",minPhase);row.addProperty("maximum_phase",maxPhase);
        row.addProperty("maximum_source_position_error_mc38",maxPosition);row.addProperty("maximum_source_rotation_error_degrees",maxRotation);row.addProperty("maximum_source_scale_error",maxScale);
        row.add("rendered_translation_spans_mc38",ranges);row.addProperty("original_runtime_curve_injected",false);row.addProperty("actual_final_mc_consumer",true);
        results.add(row);save(mc);fixture=null;requested=false;
    }
    static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.player.getInventory().selected=0;
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        try{
            if(cases==null){
                Path path=Path.of(System.getProperty("destiny2mod.traceArmsFixture",mc.gameDirectory.toPath().toAbsolutePath().normalize().getParent().resolve("weapon-visual-repair-20261008/trace-arms/reload-client-fixture.json").toString()));
                var document=JsonParser.parseString(Files.readString(path)).getAsJsonObject();require(!document.get("inject_runtime").getAsBoolean(),"Fixture must not replace production animation");cases=document.getAsJsonArray("cases");
                FirstPersonRenderGunEvent.posedModelProbe=SourceTraceArmsClientSmoke::rendered;
            }
            if(fixture==null){
                if(++index==cases.size()){
                    FirstPersonRenderGunEvent.posedModelProbe=null;NativeObjectSessionSmoke.verify(mc);
                    Destiny2Mod.LOGGER.info("[SourceTraceArms] PASS {} original reload cases and current object-session isolation",results.size());mc.stop();return;
                }
                fixture=cases.get(index).getAsJsonObject();slug=fixture.get("weapon").getAsString();age=wait=frames=0;requested=sawSyncedReload=false;equipped=false;
                minPhase=Double.POSITIVE_INFINITY;maxPhase=maxPosition=maxRotation=maxScale=0;bins.clear();extents.clear();
                row=new JsonObject();row.addProperty("weapon",slug);row.addProperty("initial_rounds",fixture.get("ammo").getAsInt());row.addProperty("source_clip",fixture.get("clip").getAsString());row.add("source",fixture.get("source"));
                var resource=ResourceLocation.parse("destiny2_gunpack:animations/"+slug+"_native.animation.json");
                try(var stream=mc.getResourceManager().getResourceOrThrow(resource).open()){
                    require(hash(stream.readAllBytes()).equals(fixture.getAsJsonObject("source").get("installed_animation_sha256").getAsString()),"Runtime animation differs from independent source fixture");
                }
                op.aim(false);var uuid=mc.player.getUUID();int ammo=fixture.get("ammo").getAsInt();String selected=slug;
                mc.getSingleplayerServer().execute(()->{
                    var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(selected).value());
                    com.atlanticpho.destiny2mod.combat.ShotContext.ensureWeaponId(stack);stack.set(ModDataComponents.GUN_AMMO.get(),ammo);
                    player.getInventory().setItem(0,stack);player.getInventory().selected=0;player.inventoryMenu.broadcastChanges();equipped=true;
                });return;
            }
            if(!equipped||!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(slug).value())){require(++wait<1800,"Trace arm equip timeout");return;}
            age++;
            if(age==70){timeout=70+Math.max(160,3*com.atlanticpho.destiny2mod.item.GunDataAccess.reloadTicks(mc.player.getMainHandItem(),mc.player)+100);requested=true;op.reload();}
            if(requested){
                var stack=mc.player.getMainHandItem();
                var synced=IGunOperator.fromLivingEntity(mc.player).getSynReloadState().getStateType();
                sawSyncedReload|=synced.isReloading();
                int ammo=IGun.getIGunOrNull(stack).getCurrentAmmoCount(stack);
                int capacity=com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack);
                var runner=TimelessAPI.getGunDisplay(stack).orElseThrow().getAnimationStateMachine().getAnimationController().getAnimation(0);
                String playing=runner==null?"":runner.getAnimation().name;
                // clientReloading is a local intent flag, not the normal reload completion acknowledgement.
                // Require the real server state and synchronized ammo, plus the actual final animation exit.
                boolean exited=runner!=null&&!runner.isTransitioning()&&runner.getTransitionTo()==null&&!playing.equals(fixture.get("clip").getAsString());
                row.addProperty("observed_synced_reload",sawSyncedReload);row.addProperty("final_synced_reload_state",synced.name());
                row.addProperty("final_rounds",ammo);row.addProperty("magazine_capacity",capacity);row.addProperty("final_runner",playing);
                row.addProperty("final_client_reload_intent",op.getDataHolder().clientReloading);
                if(age>80&&sawSyncedReload&&!synced.isReloading()&&capacity>0&&ammo>=capacity&&exited&&frames>0)finish(mc);
                else require(age<timeout,"Actual reload did not complete: synced="+synced+" rounds="+ammo+"/"+capacity+" runner="+playing+" exited="+exited);
            }
        }catch(RuntimeException|Error error){throw error;}
        catch(Exception error){throw new IllegalStateException(error);}
    }
}
