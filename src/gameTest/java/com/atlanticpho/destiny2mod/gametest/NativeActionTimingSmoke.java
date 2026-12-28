package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.client.gameplay.IClientPlayerGunOperator;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.*;
import java.nio.file.Files;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;

/** Loaded data parity, live per-instance handling, and actual local/server ADS progression. */
final class NativeActionTimingSmoke {
    private static final String[] GUNS={"weapon_1363238943","weapon_814876685","weapon_2399110176"};
    private static final JsonObject RESULT=new JsonObject();
    private static final JsonArray TRANSITIONS=new JsonArray();
    private static int phase=-1,tick,wait,aimTicks;
    private static volatile int equipped=-1,serverComplete=-1;
    private static float duration;
    private static boolean completed;
    private static int heldSwitchTicks;
    static void tick(Minecraft mc){
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);
        var op=IClientPlayerGunOperator.fromLocalPlayer(mc.player);
        if(phase<0){
            var all=new JsonArray();var distinct=new java.util.HashSet<Long>();
            for(var entry:ModRegistry.GENERATED_GUNS.entrySet()){
                var stack=new ItemStack(entry.getValue().value());
                var data=GunDataAccess.gunData(stack).orElseThrow();var stats=data.getNativePerkStats();
                if(stats==null||stats.curves==null||!stats.curves.containsKey("aim"))continue;
                double owned=stats.valueFor(stack,"aim",true);
                require(Double.isFinite(owned)&&owned>0,"Invalid owned duration "+entry.getKey());
                float actual=GunDataAccess.aimSeconds(stack);
                require(Math.abs(actual-owned)<.000002,"Loaded aim time differs from owned initial curve "+entry.getKey());
                require(Math.abs(data.getAimTime()-owned)<.000002,"Pack aim duration does not match source curve "+entry.getKey());
                var fast=stack.copy();fast.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty()
                    .withMasterworkStat(WeaponPerkData.MasterworkStat.HANDLING).withMasterwork(10,0,0));
                float changed=GunDataAccess.aimSeconds(fast);
                require(Math.abs(changed-actual*.9f)<.000003,"Live handling did not change ADS "+entry.getKey());
                require(GunDataAccess.aimSeconds(stack)==actual,"Changing a second instance mutated the first "+entry.getKey());
                var row=new JsonObject();row.addProperty("weapon",entry.getKey());row.addProperty("source_seconds",owned);
                row.addProperty("runtime_seconds",actual);row.addProperty("handling_10_seconds",changed);all.add(row);
                distinct.add(Math.round(owned*1000000));
            }
            require(all.size()>=51,"Not all installed non-sword weapons carry source action timing: "+all.size());
            require(distinct.size()>20,"Action timings still collapse to a shared placeholder");
            RESULT.add("loaded_weapons",all);RESULT.addProperty("distinct_aim_times",distinct.size());
        }
        if(phase==GUNS.length*2){tickHeldSwitch(mc,op);return;}
        if(phase<0||tick==90){
            if(++phase==GUNS.length*2){
                tick=wait=heldSwitchTicks=0;completed=false;serverComplete=-1;op.aim(false);
                mc.options.framerateLimit().set(60);
                var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                    var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                    for(int slot=0;slot<2;slot++){
                        var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(GUNS[slot]).value());
                        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty());
                        stack.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(stack));
                        player.getInventory().setItem(slot,stack);
                    }
                    player.getInventory().selected=0;player.inventoryMenu.broadcastChanges();equipped=GUNS.length*2;
                });return;
            }
            tick=wait=aimTicks=0;completed=false;op.aim(false);
            mc.options.framerateLimit().set(new int[]{30,60,144}[phase/2]);
            int pending=phase;String slug=GUNS[phase/2];boolean fast=phase%2==1;
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                var stack=new ItemStack(ModRegistry.GENERATED_GUNS.get(slug).value());
                stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),fast?WeaponPerkData.empty()
                    .withMasterworkStat(WeaponPerkData.MasterworkStat.HANDLING).withMasterwork(10,0,0):WeaponPerkData.empty());
                stack.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(stack));
                player.getInventory().setItem(0,stack);player.getInventory().selected=0;player.inventoryMenu.broadcastChanges();equipped=pending;
            });return;
        }
        if(equipped!=phase||tick==0&&(!mc.player.getMainHandItem().is(ModRegistry.GENERATED_GUNS.get(GUNS[phase/2]).value())
            ||mc.player.getMainHandItem().getOrDefault(ModDataComponents.WEAPON_PERK_DATA.get(),WeaponPerkData.empty()).masterworkTier()!=(phase%2==1?10:0))){
            if(++wait>1200)throw new AssertionError("Timing equip timeout");return;
        }
        tick++;
        if(tick==40){duration=GunDataAccess.aimSeconds(mc.player.getMainHandItem())
            *com.atlanticpho.destiny2mod.armor.ArmorStatRules.reload(com.atlanticpho.destiny2mod.armor.ArmorEffects.value(mc.player,com.atlanticpho.destiny2mod.armor.ArmorStat.WEAPONS));op.aim(true);}
        if(tick>40&&tick<65&&!completed){
            aimTicks++;float p=op.getClientAimingProgress(1);
            require(Float.isFinite(p)&&p>=0&&p<=1,"Invalid ADS progression");
            if(p>=.99999f){
                int expected=(int)Math.ceil(duration/.05f);
                require(Math.abs(aimTicks-expected)<=1,"Actual ADS duration skipped or used placeholder: ticks="+aimTicks+" expected="+expected);
                var row=new JsonObject();row.addProperty("weapon",GUNS[phase/2]);row.addProperty("handling_tier",phase%2==1?10:0);
                row.addProperty("duration_seconds",duration);row.addProperty("observed_ticks",aimTicks);
                row.addProperty("frame_cap",new int[]{30,60,144}[phase/2]);TRANSITIONS.add(row);completed=true;
            }
        }
        if(tick==63){int pending=phase;var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
            require(com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).getSynAimingProgress()>.999f,"Server ADS did not complete");serverComplete=pending;
        });}
        if(tick==65){require(completed,"ADS failed to complete");require(serverComplete==phase,"Server ADS not verified");op.aim(false);}
        if(tick==85)require(op.getClientAimingProgress(1)<.00001f,"ADS exit did not complete");
    }
    /** Real held right-click must survive draw's ADS reset and its ready gate.
     * Do not call op.aim(true): this case must go through ShootInputHandler. */
    private static void tickHeldSwitch(Minecraft mc,IClientPlayerGunOperator op){
        if(equipped!=phase||tick==0&&(!mc.player.getInventory().getItem(0).is(ModRegistry.GENERATED_GUNS.get(GUNS[0]).value())
            ||!mc.player.getInventory().getItem(1).is(ModRegistry.GENERATED_GUNS.get(GUNS[1]).value()))){
            if(++wait>1200)throw new AssertionError("Held ADS switch equip timeout");return;
        }
        if(tick==0)mc.player.getInventory().selected=0;
        tick++;
        mc.options.keyUse.setDown(tick>=40&&tick<130);
        if(tick==65){
            require(op.isAim()&&op.getClientAimingProgress(1)>.999f,"Real held ADS did not enter before switch");
            mc.player.getInventory().selected=1;
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                player.getInventory().selected=1;player.inventoryMenu.broadcastChanges();
            });
        }
        if(tick>65&&tick<125){
            require(mc.options.keyUse.isDown(),"Held ADS switch released the input key");
            require(op.isAim(),"Weapon draw lost the still-held ADS request");
            float progress=op.getClientAimingProgress(1);
            require(Float.isFinite(progress)&&progress>=0&&progress<=1,"Invalid held-switch ADS progression");
            if(tick==66)require(progress<.00001f,"Held ADS skipped the new weapon's draw gate");
            if(!completed&&progress>.999f){completed=true;heldSwitchTicks=tick-65;}
        }
        if(tick==125){
            require(completed,"Held right-click did not resume ADS after weapon draw");
            var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
                var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);
                require(com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(player).getSynAimingProgress()>.999f,
                    "Server lost held ADS across weapon switch");serverComplete=GUNS.length*2;
            });
        }
        if(tick==130){
            require(serverComplete==phase,"Held-switch server ADS not verified");
            var row=new JsonObject();row.addProperty("case","held_right_click_across_weapon_switch");
            row.addProperty("from_weapon",GUNS[0]);row.addProperty("weapon",GUNS[1]);
            row.addProperty("observed_ticks_from_switch",heldSwitchTicks);row.addProperty("frame_cap",60);
            TRANSITIONS.add(row);op.aim(false);
            RESULT.add("actual_ads_transitions",TRANSITIONS);
            try{Files.writeString(mc.gameDirectory.toPath().resolve("native-action-timing-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(RESULT));}
            catch(Exception error){throw new IllegalStateException(error);}
            Destiny2Mod.LOGGER.info("[NativeActionTiming] PASS weapons={} transitions={}",RESULT.getAsJsonArray("loaded_weapons").size(),TRANSITIONS);mc.stop();
        }
    }
    private static void require(boolean value,String message){if(!value)throw new AssertionError(message);}
}
