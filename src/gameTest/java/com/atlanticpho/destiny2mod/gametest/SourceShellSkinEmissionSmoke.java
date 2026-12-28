package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.client.render.*;
import com.atlanticpho.destiny2mod.client.skin.ClientSkinManager;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import net.minecraft.client.*;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.opengl.GL11;

/** Optional continuation of shell_emission using real SkinApplier owners and
 * actual native Gear draws. Iris is compatibility-only; no live-view claim. */
final class SourceShellSkinEmissionSmoke {
    private record Case(String weapon,String preset,boolean ads){
        String label(){return weapon+"-"+preset.replace(':','_')+"-"+(ads?"ads":"hip");}
    }
    private static final List<Case> PLAN=plan();
    private static final JsonArray RESULTS=new JsonArray(),LIFECYCLE=new JsonArray(),REJECTED=new JsonArray();
    private static String progressState;
    private static int lastProgressAge;
    private static final Map<ResourceLocation,ClientSkinManager.MaterialSet> OWNERS=new LinkedHashMap<>();
    private static final Path OUTPUT=Path.of(System.getProperty("destiny2mod.shellSkinOutput",
        "E:/destiny2mod-workspace/research/runs/weapon-repair-20261011/shell-skin-client"));
    private static int index,stage,age,samples;
    private static long lastDraw,beginDraw,started;
    private static boolean rebuilding,iris;
    private static volatile boolean equipped;
    private static volatile String instance,failure;
    private static ResourceLocation color;
    private static ClientSkinManager.MaterialSet owner;
    private static List<net.minecraft.client.renderer.texture.AbstractTexture> retired=List.of();
    private static List<ResourceLocation> retiredColors=List.of();
    private static List<ClientSkinManager.MaterialSet> retiredOwners=List.of();
    private static List<Case> plan(){
        var result=new ArrayList<Case>();
        for(String weapon:List.of("weapon_1392919471","weapon_4230965989","weapon_370712896"))
            // Salvation's Grip is EXOTIC. Its authored factory dye is not a
            // player-selectable cosmetic; those four attempted states are explicit
            // API rejection tests below, not silently counted as rendered skins.
            for(String preset:weapon.equals("weapon_370712896")?List.of("factory"):
                    List.of("factory","destiny2_shared:2357830697","destiny2_shared:1781477733"))
                for(boolean ads:new boolean[]{false,true})result.add(new Case(weapon,preset,ads));
        return List.copyOf(result);
    }
    private static void check(boolean ok,String message){if(!ok)throw new AssertionError("Shell skin: "+message);}
    private static void progress(String state){
        if(state.equals(progressState)&&age-lastProgressAge<100)return;
        progressState=state;lastProgressAge=age;
        Destiny2Mod.LOGGER.info("[ShellSkinEmission] PROGRESS case={}/{} label={} stage={} age={} state={}",
            index+1,PLAN.size(),PLAN.get(index).label(),stage,age,state);
    }
    private static void rejectUnsupportedCosmetics(){
        for(String preset:List.of("destiny2_shared:2357830697","destiny2_shared:1781477733"))
            for(boolean plannedAds:new boolean[]{false,true}){
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get("weapon_370712896").value());
                ((GunItem)stack.getItem()).initializeStoredComponents(stack);var before=stack.copy();
                check(!com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(stack),"EXOTIC cosmetic unexpectedly supported");
                check(!com.atlanticpho.destiny2mod.item.WeaponShaderService.applyToStack(stack,preset),"EXOTIC cosmetic was accepted");
                check(ItemStack.isSameItemSameComponents(stack,before)&&!stack.has(ModDataComponents.GUN_SKIN.get()),"rejected cosmetic changed stack");
                var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
                check(com.atlanticpho.destiny2mod.client.skin.GunSkins.materialFor(stack,display.getBaseModelTexture(),display.getGeoLocation())==null,"rejected cosmetic requested a skin owner");
                var row=new JsonObject();row.addProperty("weapon","weapon_370712896");row.addProperty("fixed_rarity",((GunItem)stack.getItem()).getFixedRarity().name());
                row.addProperty("attempted_preset",preset);row.addProperty("formerly_planned_view",plannedAds?"ads":"hip");
                row.addProperty("selection_api_has_view_input",false);row.addProperty("actual_selection_api_rejected",true);
                row.addProperty("stack_components_unchanged",true);row.addProperty("no_skin_owner_requested",true);REJECTED.add(row);
            }
        Destiny2Mod.LOGGER.info("[ShellSkinEmission] UNSUPPORTED_SELECTION {} former test states rejected by the real EXOTIC policy",REJECTED.size());
    }
    private static void equip(Minecraft mc){
        equipped=false;instance=null;color=null;owner=null;age=0;stage=1;progressState=null;lastProgressAge=0;
        progress("equip_requested");
        var test=PLAN.get(index);var uuid=mc.player.getUUID();
        mc.player.getInventory().selected=0;mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        mc.getSingleplayerServer().execute(()->{try{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
            var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(test.weapon()).value());
            ((GunItem)stack.getItem()).initializeStoredComponents(stack);
            if(!test.preset().equals("factory"))check(com.atlanticpho.destiny2mod.item.WeaponShaderService.applyToStack(stack,test.preset()),"planned skin rejected by real cosmetic API");
            stack.set(ModDataComponents.GUN_AMMO.get(),8);instance=ShotContext.ensureWeaponId(stack);
            player.getInventory().clearContent();player.getInventory().setItem(0,stack);player.getInventory().selected=0;
            player.inventoryMenu.broadcastFullState();equipped=true;
        }catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("Shell skin equip failed",error);}});
    }
    private static void save(boolean complete)throws Exception{
        var report=new JsonObject();report.addProperty("status",complete?"passed":failure==null?"in_progress":"failed");
        report.addProperty("iris",iris);report.addProperty("iris_live_shell_input_recovered",false);
        report.addProperty("scope",iris?"Existing Photon skin/material compatibility; original ADS=0 fallback remains":"Static native selected skin RGB and current original shell input through actual production Gear draws");
        report.addProperty("native_full_dynamic_material_changed",false);report.addProperty("original_scene_visual_parity",false);
        report.add("cases",RESULTS);report.add("owner_lifecycle",LIFECYCLE);report.add("unsupported_cosmetic_selection",REJECTED);
        report.addProperty("planned_render_cases",PLAN.size());report.addProperty("rebuild_case_additional",true);
        if(failure!=null)report.addProperty("failure",failure);
        Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("shell-skin-client.json"),new GsonBuilder().setPrettyPrinting().create().toJson(report));
    }
    static void tick(Minecraft mc){
        try{
            if(started==0){started=System.nanoTime();iris=MeshShaders.isIrisShaderPackInUse();
                mc.setScreen(null);mc.options.setCameraType(CameraType.FIRST_PERSON);mc.options.bobView().set(false);rejectUnsupportedCosmetics();equip(mc);save(false);return;}
            check(System.nanoTime()-started<900_000_000_000L,"fixture timeout");check(failure==null,String.valueOf(failure));
            mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);
            var test=PLAN.get(index);var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);op.aim(test.ads());
            check(++age<600,"case timeout "+test.label()+" stage="+stage+" progress="+progressState);
            var stack=mc.player.getMainHandItem();
            if(!equipped){progress("await_server_equip");return;}
            if(!Objects.equals(instance,ShotContext.weaponId(stack))){progress("await_client_weapon_instance");return;}
            if(stage==1){
                var display=TimelessAPI.getGunDisplay(stack).orElseThrow();
                color=SourceOpaqueFallback.textureFor(stack,display.getBaseModelTexture(),display.getGeoLocation(),ItemDisplayContext.FIRST_PERSON_RIGHT_HAND,!iris);
                owner=ClientSkinManager.forColor(color);
                if(!test.preset().equals("factory")&&owner==null){
                    check(com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(stack),"planned rendered skin is unsupported");
                    check(test.preset().equals(stack.get(ModDataComponents.GUN_SKIN.get())),"planned skin component missing");
                    check(!com.atlanticpho.destiny2mod.client.skin.GunSkins.failed(stack,display.getBaseModelTexture(),display.getGeoLocation()),"skin synthesis failed");
                    progress("await_published_skin_owner");return;
                }
                if(owner!=null){
                    check(owner.key().request().shader().equals(test.preset()),"selected owner preset differs");
                    check(owner.nativeGbuffer()&&owner.dynamicMaterial()==null,"expected static native preset");
                    check(owner.dyeRawColor()!=null,"prepared skin lost its unnormalised RGB owner");
                    check(GL11.glIsTexture(mc.getTextureManager().getTexture(owner.dyeRawColor()).getId()),"raw RGB absent on GPU");
                    OWNERS.put(owner.color(),owner);
                }
                if(age<40||Math.abs(op.getClientAimingProgress(1)-(test.ads()?1:0))>.001){progress("await_stable_actual_ads");return;}
                beginDraw=lastDraw=NativeGearViewColor.configuredEmissionDraws();samples=0;stage=2;age=0;progress("measure_actual_render");return;
            }
            long actual=NativeGearViewColor.configuredEmissionDraws();
            if(!iris&&actual!=lastDraw){
                lastDraw=actual;check(NativeGearViewColor.lastEmissionRounds()==8,"actual rendered stack rounds differ");
                check(Math.abs(NativeGearViewColor.lastEmissionAim()-(test.ads()?1:0))<.001,"actual rendered ADS input differs");
                check(NativeGearViewColor.lastEmissionFirstPerson(),"actual first-person snapshot missing");samples++;
            }
            if(age<30){progress("measure_actual_render");return;}
            progress(iris?"verify_iris_compatibility":"verify_actual_gpu_rgb_route");
            var row=new JsonObject();row.addProperty("case",test.label());row.addProperty("rebuilt_after_clear",rebuilding);
            row.addProperty("actual_selected_color",color.toString());row.addProperty("actual_owner_published",owner!=null);
            row.addProperty("real_render_uploads",actual-beginDraw);row.addProperty("real_render_sample_ticks",samples);
            if(owner!=null){row.addProperty("source_base",owner.key().request().base().toString());row.addProperty("raw_color",owner.dyeRawColor().toString());}
            if(!iris){
                check(samples>=12,"too few actual production shell draws");
                row.add("actual_gpu_texel_probe",SourceShellPixelProbe.run(mc,stack,color,true,test.ads()?1:0,false));
            }else{
                check(actual==beginDraw,"Iris unexpectedly entered native Gear shell path");
                var fallback=MeshRenderTypes.entityCutoutTriangles(color);
                check(NativeGearRenderer.select(color,fallback,stack,true,test.ads()?1:0)==fallback,"Iris fallback changed");
                row.addProperty("existing_iris_fallback_preserved",true);
            }
            try(var screenshot=Screenshot.takeScreenshot(mc.getMainRenderTarget())){
                Files.createDirectories(OUTPUT);screenshot.writeToFile(OUTPUT.resolve(test.label()+(rebuilding?"-rebuilt":"")+".png"));
            }
            RESULTS.add(row);save(false);progress("case_saved");
            if(rebuilding){
                check(owner!=null&&retiredOwners.stream().noneMatch(old -> old == owner),"cleared owner was resurrected");
                var life=new JsonObject();life.addProperty("fresh_owner_published",true);life.addProperty("rebuild_rendered",true);LIFECYCLE.add(life);
                save(true);Destiny2Mod.LOGGER.info("[ShellSkinEmission] PASS {} cases, iris={}",RESULTS.size(),iris);mc.stop();return;
            }
            if(++index<PLAN.size()){equip(mc);return;}
            retiredOwners=List.copyOf(OWNERS.values());retiredColors=List.copyOf(OWNERS.keySet());
            retired=retiredColors.stream().map(id->mc.getTextureManager().getTexture(id)).toList();
            long before=ClientSkinManager.generation();ClientSkinManager.clearAll();
            check(ClientSkinManager.generation()>before,"clear did not advance owner generation");
            for(int i=0;i<retiredColors.size();i++){
                var old=retiredColors.get(i);check(ClientSkinManager.forColor(old)==null,"clear retained old owner");
                check(!NativeGearViewColor.hasLiveEmission(old),"metadata cache retained retired skin binding");
                check(mc.getTextureManager().getTexture(old,null)!=retired.get(i),"clear retained released colour texture");
            }
            var life=new JsonObject();life.addProperty("generation_advanced",ClientSkinManager.generation()>before);
            life.addProperty("old_owners_retired",retiredColors.size());life.addProperty("retired_skin_no_live_binding",true);LIFECYCLE.add(life);
            rebuilding=true;index=2;equip(mc);
        }catch(Exception|AssertionError error){
            failure=error.toString();
            try{
                var details=new JsonObject();details.addProperty("failure",failure);details.addProperty("case_index",index);
                details.addProperty("label",PLAN.get(Math.min(index,PLAN.size()-1)).label());details.addProperty("stage",stage);
                details.addProperty("stage_age_ticks",age);details.addProperty("progress",progressState);
                details.addProperty("actual_samples",samples);details.addProperty("expected_instance",instance);
                details.addProperty("actual_instance",ShotContext.weaponId(mc.player.getMainHandItem()));
                details.addProperty("actual_cosmetic_supported",com.atlanticpho.destiny2mod.item.WeaponShaderService.supports(mc.player.getMainHandItem()));
                details.addProperty("actual_skin_component",mc.player.getMainHandItem().get(ModDataComponents.GUN_SKIN.get()));
                details.addProperty("selected_texture",String.valueOf(color));details.addProperty("skin_owner_present",owner!=null);
                Files.createDirectories(OUTPUT);Files.writeString(OUTPUT.resolve("shell-skin-failure.json"),new GsonBuilder().setPrettyPrinting().create().toJson(details));save(false);
            }catch(Exception saveError){error.addSuppressed(saveError);}
            Destiny2Mod.LOGGER.error("[ShellSkinEmission] FAIL case={} stage={} progress={}",index,stage,progressState,error);
            if(error instanceof AssertionError assertion)throw assertion;throw new IllegalStateException("Shell skin fixture",error);
        }
    }
}
