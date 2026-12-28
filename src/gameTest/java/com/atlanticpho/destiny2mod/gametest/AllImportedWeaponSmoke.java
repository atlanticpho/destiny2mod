package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import java.nio.file.*;
import java.util.*;

/** One real client, every installed source inventory. Failures remain per-gun evidence. */
final class AllImportedWeaponSmoke {
    private static List<String> weapons;
    private static int index=-1,tick;
    private static volatile boolean equipped;
    private static JsonObject row;
    private static final JsonArray results=new JsonArray();
    private static long flashBaseline;
    private static boolean flashCaptured;
    private static float reticlePeak;
    private static float aimPitch;
    private static long recoilStart;
    private static double recoilPitchStart;
    private static double recoilPeak;
    private static JsonArray focusSamples;
    private static String slug;
    private static final Map<String,float[]> partExtents=new TreeMap<>();
    private static final Set<String> staticAdsParts=new HashSet<>();
    private static final Map<String,float[]> equippedParts=new TreeMap<>();
    private static final Map<String,org.joml.Quaternionf> deployedParts=new TreeMap<>();
    private static int deployedSamples,equippedSamples,probeWait;
    private static void sampleParts(com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel model) {
        if(tick>=51&&tick<=54)for(var e:equippedParts.entrySet()) {
            var node=model.getNode(e.getKey());float[] actual={node.offsetX*16,-node.offsetY*16,node.offsetZ*16};
            for(int i=0;i<3;i++)if(Math.abs(actual[i]-e.getValue()[i])>.03f)
                throw new AssertionError("Equipped part misplaced "+slug+" "+e.getKey()+" "+Arrays.toString(actual));
            equippedSamples++;
        }
        if(tick==125)for(var e:deployedParts.entrySet())e.setValue(new org.joml.Quaternionf(model.getNode(e.getKey()).additionalQuaternion));
        if(tick>=131&&tick<=164)for(var e:deployedParts.entrySet()) {
            if(e.getValue()==null)throw new AssertionError("No ADS reference sample "+slug);
            float dot=Math.abs(e.getValue().dot(model.getNode(e.getKey()).additionalQuaternion));
            if(dot<.99999f)throw new AssertionError("ADS sight folded during fire "+slug+" "+e.getKey()+" dot="+dot);
            deployedSamples++;
        }
        if(!(tick>=56&&tick<=84||tick>=131&&tick<=164))return;
        for(var entry:partExtents.entrySet()) {
            var node=model.getNode(entry.getKey());
            if(node==null)throw new AssertionError("Missing animated part "+entry.getKey());
            float[] value={node.offsetX*16,-node.offsetY*16,node.offsetZ*16};
            var extent=entry.getValue();
            for(int i=0;i<3;i++){extent[i]=Math.min(extent[i],value[i]);extent[i+3]=Math.max(extent[i+3],value[i]);}
        }
    }
    private static void finishParts(String phase) {
        var values=new JsonObject();
        for(var entry:partExtents.entrySet()) {
            var e=entry.getValue();float travel=0;
            for(int i=0;i<3;i++)travel=Math.max(travel,e[i+3]-e[i]);
            values.addProperty(entry.getKey(),travel);
            // Original iron_sight_fire may deliberately hold a mechanism that
            // moves in ordinary fire. Check against the selected source clip,
            // not an assumption that hip and ADS use the same part curve.
            if(!Float.isFinite(travel)||(travel<.01f&&!(phase.equals("ads")&&staticAdsParts.contains(entry.getKey()))))throw new AssertionError("Source part stayed still: "+slug+" "+phase+" "+entry.getKey()+" "+Arrays.toString(e));
            Arrays.fill(e,0,3,Float.POSITIVE_INFINITY);Arrays.fill(e,3,6,Float.NEGATIVE_INFINITY);
        }
        row.add(phase+"_part_travel",values);
    }
    private static long flashSamples(){return NativeMuzzleFlash.passedDepthSamples+NativeWeaponEffects.localFlashDepthSamples;}
    private static JsonObject read(Minecraft mc,String path){
        try(var r=mc.getResourceManager().getResourceOrThrow(ResourceLocation.parse("destiny2_gunpack:"+path)).openAsReader()){
            return JsonParser.parseReader(r).getAsJsonObject();
        }catch(Exception e){throw new IllegalStateException(path,e);}
    }
    private static boolean exists(Minecraft mc,String path){return mc.getResourceManager().getResource(ResourceLocation.parse("destiny2_gunpack:"+path)).isPresent();}
    private static void capture(Minecraft mc,String phase){
        try(var image=net.minecraft.client.Screenshot.takeScreenshot(mc.getMainRenderTarget())){
            var dir=mc.gameDirectory.toPath().resolve("screenshots/all-imported");Files.createDirectories(dir);
            image.writeToFile(dir.resolve(slug+"-"+phase+".png"));
        }catch(Exception e){throw new IllegalStateException(e);}
    }
    private static void save(Minecraft mc){
        try{Files.writeString(mc.gameDirectory.toPath().resolve("all-imported-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(results));}
        catch(Exception e){throw new IllegalStateException(e);}
    }
    static void tick(Minecraft mc){
        if(weapons==null){
            com.atlanticpho.destiny2mod.client.event.FirstPersonRenderGunEvent.posedModelProbe=AllImportedWeaponSmoke::sampleParts;
            weapons=mc.getResourceManager().listResources("native",id->id.getNamespace().equals("destiny2_gunpack")&&id.getPath().endsWith("_inventory.json"))
                .keySet().stream().map(id->id.getPath().substring(7).replace("_inventory.json","")).sorted().toList();
            String filter=System.getProperty("destiny2mod.sourceSmokeWeapon","");
            if(filter.contains(",")) {
                var selected=Set.of(filter.split(","));
                weapons=weapons.stream().filter(selected::contains).toList();
                if(weapons.size()!=selected.size())throw new IllegalArgumentException("Unknown smoke selection: "+filter);
            }
            Destiny2Mod.LOGGER.info("[AllImported] inventory count={}",weapons.size());
        }
        if(index==-1||tick>=190){
            if(index>=0){
                row.addProperty("source_shot_material_gate_unresolved",NativeLensRenderer.blockedSourceShotGates.contains("destiny2_gunpack:"+slug));
                results.add(row);save(mc);Destiny2Mod.LOGGER.info("[AllImported] {}",row);
            }
            if(++index>=weapons.size()){Destiny2Mod.LOGGER.info("[AllImported] COMPLETE count={} (inspect per-gun failures)",results.size());mc.stop();return;}
            slug=weapons.get(index);tick=0;equipped=false;reticlePeak=0;row=new JsonObject();row.addProperty("weapon",slug);
            equippedParts.clear();deployedParts.clear();equippedSamples=deployedSamples=probeWait=0;
            focusSamples=new JsonArray();row.add("camera_focus_samples",focusSamples);
            mc.options.keyAttack.setDown(false);IClientPlayerGunOperator.fromLocalPlayer(mc.player).aim(false);
            String next=slug;var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var gun=new ItemStack(next.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(next).value());
                gun.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun));
                player.getInventory().setItem(0,gun);player.inventoryMenu.broadcastChanges();equipped=true;
            });return;
        }
        if(!equipped)return;
        tick++;
        // A client can process several ticks before rendering after a large model
        // upload. Wait for the actual rendered pose instead of silently skipping
        // the four-tick idle probe or single-tick deployed-sight reference.
        boolean needsIdle=tick==55&&!equippedParts.isEmpty()&&equippedSamples==0;
        boolean needsAds=tick==126&&deployedParts.values().stream().anyMatch(Objects::isNull);
        if(needsIdle||needsAds){
            if(++probeWait>200)throw new AssertionError("No rendered pose at sampling barrier "+slug);
            tick--;return;
        }
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(tick>=91&&tick<=185&&(tick%5==0||tick<=100||tick>=166&&tick<=174)){
            var camera=TimelessAPI.getGunDisplay(mc.player.getMainHandItem()).orElseThrow().getNativeHandFov();
            if(camera!=null&&camera.focusBinding()!=null){
                double depth=NativeFocusProjection.lastFocusMetres,ratio=NativeFocusProjection.lastRatio;
                if(!Double.isFinite(depth)||!Double.isFinite(ratio)||depth<=0||ratio<=0)
                    throw new AssertionError("Invalid animated focus "+slug+" tick="+tick+": "+depth+", "+ratio+" "+NativeFocusProjection.invalidFocusDetail);
                var sample=new JsonObject();sample.addProperty("tick",tick);sample.addProperty("phase",op.getClientAimingProgress(1));
                sample.addProperty("focus_metres",depth);sample.addProperty("tangent_ratio",ratio);focusSamples.add(sample);
            }
        }
        if(tick==50){
            // Each weapon starts away from the pitch clamp, independently of
            // the recoil accumulated while testing the previous weapon.
            mc.player.setXRot(0);mc.player.xRotO=0;
            // Uneven rise/recovery spacing must never invent a larger peak.
            var curve=new Gson().fromJson("{\"pitch\":[{\"time\":0,\"value\":[2,2]},{\"time\":0.3,\"value\":[0,0]}]}",
                com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunRecoil.class).genPitchSplineFunction(1);
            for(int ms=0;ms<=330;ms++)if(curve.value(ms)<-1e-6||curve.value(ms)>2.000001)
                throw new AssertionError("Legacy aim curve invented recoil overshoot");
            capture(mc,"idle");
            var stack=mc.player.getMainHandItem();var gun=IGun.getIGunOrNull(stack);
            row.addProperty("actual_id",gun.getGunId(stack).getPath());row.addProperty("mode",gun.getFireMode(stack).name());
            var data=TimelessAPI.getCommonGunIndex(gun.getGunId(stack)).orElseThrow().getGunData();
            row.addProperty("shot_interval_ms",data.getShootInterval(mc.player,gun.getFireMode(stack)));
            row.addProperty("magazine",com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(stack));
            int mismatch=0,checked=0;
            if(exists(mc,"native/"+slug+"_runtime.json")){
                var runtime=read(mc,"native/"+slug+"_runtime.json");var names=new HashSet<String>();
                if(runtime.has("mc_holding_parts"))for(var e:runtime.getAsJsonArray("mc_holding_parts")){
                    var part=e.getAsJsonObject();String name=part.get("bone").getAsString();if(!names.add(name))continue;
                    var node=TimelessAPI.getGunDisplay(stack).orElseThrow().getGunModel().getNode(name);
                    var expected=part.getAsJsonObject("after").getAsJsonArray("position");checked++;
                    equippedParts.put(name,new float[]{expected.get(0).getAsFloat(),expected.get(1).getAsFloat(),expected.get(2).getAsFloat()});
                    float[] actual={node.offsetX*16,-node.offsetY*16,node.offsetZ*16};
                    for(int i=0;i<3;i++)if(Math.abs(actual[i]-expected.get(i).getAsFloat())>.03)mismatch++;
                }
                if(runtime.has("mc_ads_static_parts"))for(var clip:runtime.getAsJsonArray("mc_ads_static_parts"))
                    for(var part:clip.getAsJsonObject().getAsJsonArray("parts"))deployedParts.put(part.getAsJsonObject().get("bone").getAsString(),null);
            }
            row.addProperty("corrected_parts_checked",checked);row.addProperty("part_axis_mismatches",mismatch);
            partExtents.clear();staticAdsParts.clear();
            if(exists(mc,"animations/"+slug+".animation.json")) {
                var allAnimations=read(mc,"animations/"+slug+".animation.json").getAsJsonObject("animations");
                var animation=allAnimations.getAsJsonObject("shoot");
                var geo=read(mc,"geo_models/gun/"+slug+"_geo.json").getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                var children=new HashSet<String>();
                for(var b:geo.getAsJsonArray("bones")) {
                    var bone=b.getAsJsonObject();
                    if(bone.has("parent")&&bone.get("parent").getAsString().startsWith("native_"))children.add(bone.get("name").getAsString());
                }
                for(var b:animation.getAsJsonObject("bones").entrySet()) {
                    if(!children.contains(b.getKey())||!b.getValue().getAsJsonObject().has("position"))continue;
                    var position=b.getValue().getAsJsonObject().get("position");if(!position.isJsonObject())continue;
                    float[] extent={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
                    for(var sample:position.getAsJsonObject().entrySet()) {
                        if(!sample.getValue().isJsonArray())continue;
                        for(int i=0;i<3;i++){float v=sample.getValue().getAsJsonArray().get(i).getAsFloat();extent[i]=Math.min(extent[i],v);extent[i+3]=Math.max(extent[i+3],v);}
                    }
                    if(Math.max(extent[3]-extent[0],Math.max(extent[4]-extent[1],extent[5]-extent[2]))>.05f) {
                        Arrays.fill(extent,0,3,Float.POSITIVE_INFINITY);Arrays.fill(extent,3,6,Float.NEGATIVE_INFINITY);partExtents.put(b.getKey(),extent);
                    }
                }
                if(exists(mc,"native/"+slug+"_runtime.json")) {
                    var profile=read(mc,"native/"+slug+"_runtime.json");
                    if(profile.has("mc_ads_fire_clips"))for(String part:partExtents.keySet()) {
                        boolean observed=false,animated=false;
                        for(var clip:profile.getAsJsonObject("mc_ads_fire_clips").entrySet()) {
                            var source=allAnimations.getAsJsonObject(clip.getValue().getAsString());
                            if(source==null)throw new AssertionError("Missing selected ADS source "+clip.getValue());
                            var bone=source.getAsJsonObject("bones").getAsJsonObject(part);if(bone==null)continue;
                            observed=true;if(!bone.has("position")||!bone.get("position").isJsonObject())continue;
                            float[] lo={Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY,Float.POSITIVE_INFINITY},hi={Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY,Float.NEGATIVE_INFINITY};
                            for(var sample:bone.getAsJsonObject("position").entrySet())if(sample.getValue().isJsonArray())for(int axis=0;axis<3;axis++) {
                                float v=sample.getValue().getAsJsonArray().get(axis).getAsFloat();lo[axis]=Math.min(lo[axis],v);hi[axis]=Math.max(hi[axis],v);
                            }
                            for(int axis=0;axis<3;axis++)animated|=hi[axis]-lo[axis]>.01f;
                        }
                        if(observed&&!animated)staticAdsParts.add(part);
                    }
                    row.add("source_static_ads_parts",new Gson().toJsonTree(staticAdsParts));
                }
            }
            row.addProperty("flash_profile",exists(mc,"native/"+slug+"_muzzle_flash.json"));
            flashBaseline=flashSamples();flashCaptured=false;
        }
        if(tick==55&&row.get("magazine").getAsInt()>3)mc.options.keyAttack.setDown(true);
        if(tick==78)mc.options.keyAttack.setDown(false);
        if(tick>55&&tick<85&&!flashCaptured&&flashSamples()>flashBaseline){capture(mc,"flash-hip");flashCaptured=true;}
        if(tick==85){mc.options.keyAttack.setDown(false);row.addProperty("hip_flash_depth_samples",flashSamples()-flashBaseline);if(row.get("magazine").getAsInt()>3)finishParts("hip");}
        if(tick==90){
            // Refill to exercise ADS flash even on single-shot weapons.
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);var gun=p.getMainHandItem();
                gun.set(ModDataComponents.GUN_AMMO.get(),com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(gun));p.inventoryMenu.broadcastChanges();
            });op.aim(true);
        }
        if(tick==120){NativeLensRenderer.lastProbePixels=-1;NativeLensRenderer.requestPixelProbe("all-"+slug);}
        if(tick==125){
            aimPitch=mc.player.getXRot();
            recoilStart=com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.appliedShots;
            recoilPitchStart=com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.appliedPitchDegrees;
            recoilPeak=0;
            // Gameplay recoil must work with cosmetic view bob disabled.
            mc.options.bobView().set(false);
            capture(mc,"ads");var center=AdsReticleMotion.neutralOpticNdc;
            row.addProperty("ads_progress",op.getClientAimingProgress(1));
            row.addProperty("optical_center_ndc",center==null?null:center.length());
            row.addProperty("authored_eye",AdsReticleMotion.authoredEyeThisFrame);
            row.addProperty("artwork_alignment_x",AdsReticleMotion.alignmentX);
            row.addProperty("artwork_alignment_y",AdsReticleMotion.alignmentY);
            if(AdsReticleMotion.authoredEyeThisFrame&&(AdsReticleMotion.alignmentX!=0||AdsReticleMotion.alignmentY!=0))
                throw new AssertionError("Authored source eye was overridden: "+slug);
            if(AdsReticleMotion.appliedThisFrame){
                float rest=(float)Math.hypot(AdsReticleMotion.lastX,AdsReticleMotion.lastY);
                row.addProperty("reticle_rest_offset_gui_pixels",rest);
                // Source idle clips can breathe; only the reference pose is
                // exactly centered, not every sample in the idle animation.
            }
            row.addProperty("lens_changed_pixels",NativeLensRenderer.lastProbePixels);
            if(exists(mc,"native/"+slug+"_lens.json"))row.addProperty("declared_lens_layers",read(mc,"native/"+slug+"_lens.json").getAsJsonArray("layers").size());
            flashBaseline=flashSamples();flashCaptured=false;
        }
        if(tick==130)mc.options.keyAttack.setDown(true);
        if(tick==156) {
            var data=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(mc.player.getMainHandItem()).orElseThrow();
            if(data.getChargeTrigger()!=null&&data.getChargeTrigger().fireOnRelease)mc.options.keyAttack.setDown(false);
        }
        if(tick==145)mc.options.keyJump.setDown(true);
        if(tick==147)mc.options.keyJump.setDown(false);
        if(tick>130&&tick<165)recoilPeak=Math.max(recoilPeak,Math.abs(mc.player.getXRot()-aimPitch));
        if(tick>130&&tick<165&&AdsReticleMotion.appliedThisFrame){
            reticlePeak=Math.max(reticlePeak,(float)Math.hypot(AdsReticleMotion.lastX,AdsReticleMotion.lastY));
            var actual=AdsReticleMotion.actualOpticNdc;var neutral=AdsReticleMotion.neutralOpticNdc;
            if(actual!=null&&neutral!=null){
                var w=mc.getWindow();
                if(Math.abs(AdsReticleMotion.lastX-(actual.x-neutral.x)*w.getGuiScaledWidth()*.5f)>.05
                    ||Math.abs(AdsReticleMotion.lastY+(actual.y-neutral.y)*w.getGuiScaledHeight()*.5f)>.05)
                    throw new AssertionError("HUD reticle lost source surface motion: "+slug);
            }
        }
        if(tick>130&&tick<165&&!flashCaptured&&flashSamples()>flashBaseline){capture(mc,"flash-ads");flashCaptured=true;}
        if(tick==165){
            finishParts("ads");
            row.addProperty("equipped_part_render_samples",equippedSamples);
            row.addProperty("deployed_sight_render_samples",deployedSamples);
            if(!equippedParts.isEmpty()&&equippedSamples==0||!deployedParts.isEmpty()&&deployedSamples==0)
                throw new AssertionError("Missing rendered mechanism samples "+slug);
            var recoil=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(mc.player.getMainHandItem()).orElseThrow().getSourceRecoil();
            long shots=com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.appliedShots-recoilStart;
            double applied=com.atlanticpho.destiny2mod.client.gameplay.LocalPlayerRecoil.appliedPitchDegrees-recoilPitchStart;
            row.addProperty("gameplay_recoil_shots",shots);
            row.addProperty("gameplay_pitch_delta",mc.player.getXRot()-aimPitch);
            row.addProperty("gameplay_pitch_applied",applied);
            row.addProperty("gameplay_pitch_peak",recoilPeak);
            row.addProperty("source_recoil",recoil!=null&&recoil.supported());
            if(recoil!=null&&recoil.supported()&&(shots<=0||Math.abs(applied)<.001||Math.abs(mc.player.getXRot()-aimPitch-applied)>.001))
                throw new AssertionError("Gameplay recoil did not change actual aim with bob disabled: "+slug);
            var legacy=com.atlanticpho.destiny2mod.item.GunDataAccess.gunData(mc.player.getMainHandItem()).orElseThrow().getRecoil();
            if(recoil==null&&legacy!=null&&legacy.getPitch()!=null&&legacy.getPitch().length>0&&(shots<=0||recoilPeak<.001))
                throw new AssertionError("Authored legacy recoil curve was not consumed: "+slug);
            mc.options.keyAttack.setDown(false);row.addProperty("ads_flash_depth_samples",flashSamples()-flashBaseline);row.addProperty("reticle_motion_peak_gui_pixels",reticlePeak);op.aim(false);
        }
        if(tick==185)capture(mc,"returned-idle");
        if(tick==186)mc.options.setCameraType(net.minecraft.client.CameraType.THIRD_PERSON_FRONT);
        if(tick==188)capture(mc,"third-person");
        if(tick==189)mc.options.setCameraType(net.minecraft.client.CameraType.FIRST_PERSON);
    }
}
