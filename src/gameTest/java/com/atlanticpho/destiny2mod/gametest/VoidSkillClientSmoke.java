package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.GuardianSkillIcons;
import com.atlanticpho.destiny2mod.client.render.NativeSkillMeshAssets;
import com.atlanticpho.destiny2mod.client.animation.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Uses the live GUI atlas and motion catalogue. No player or saved world needed. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class VoidSkillClientSmoke {
    private static final boolean ENABLED=Boolean.getBoolean("destiny2mod.voidSkillClientSmoke");
    private static CompletableFuture<Void> reload;
    private static final Map<String,Object> previous=new HashMap<>();
    private static int ticks;
    private static boolean done;
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static void generation(String key,Object value){
        check(value!=null,key+" not prepared");
        var old=previous.put(key,value);
        check(reload==null?old==null:old!=null&&old!=value,key+" generation mismatch");
    }
    private static void sprite(Minecraft mc,ResourceLocation id,long hash){
        check(id!=null&&mc.getGuiSprites().getSprite(id).contents().name().equals(id),"atlas miss "+hash+" "+id);
    }
    private static void verify(Minecraft mc){
        check(mc.getMobEffectTextures().get(com.atlanticpho.destiny2mod.ability.VoidStatusEffects.PROWL)
            .contents().name().toString().equals("destiny2mod:void_prowl"),"missing priority buff atlas sprite");
        Set<Long> items=new HashSet<>();int aspects=0;
        for(var entry:GuardianSkillDefinitions.entries()){
            long hash=entry.inventoryHash();
            if(entry.element()!=GuardianElement.VOID||!items.add(hash))continue;
            if(entry.category().equals("aspect")||entry.category().equals("fragment"))
                check(entry.runtimeAvailable(),"missing Void passive "+hash);
            var icon=GuardianSkillIcons.icon(hash);
            sprite(mc,GuardianSkillIcons.sprite(icon),hash);
            sprite(mc,GuardianSkillIcons.background(icon),hash);
            if(entry.category().equals("aspect")&&entry.runtimeAvailable()){
                var choice=GuardianSkillIcons.aspect(hash);
                generation("aspect/"+hash,choice);
                check(choice.inventoryHash()==hash&&icon.equals(choice.icon()),"HUD binding "+hash);
                aspects++;
            }
        }
        check(items.size()==65&&aspects==12,"Void catalogue coverage");
        var body=NativeSequenceAnimations.bindings(GuardianClass.HUNTER,GuardianElement.VOID,"aspect",TrappersAmbush.INVENTORY);
        check(body.size()==3,"ambush body binding count");
        for(var binding:body){
            var action=NativeSequenceAnimations.action(binding.action());
            var def=GuardianActionDefinitions.resolve(action.id(),action.id(),false,false,0,0,0);
            check(def!=null&&def.clip().equals(action.clip()),"playback binding "+action.id());
            var clip=GuardianMotionClips.get(def.clip());
            generation(def.clip(),clip);
            check(!clip.tracks().isEmpty(),"empty motion "+def.clip());
            boolean fall=TrappersAmbush.descent(action);
            var sample=GuardianActionPlayback.sample(def.mode(),clip,fall?12:2,fall?24:action.duration(),false);
            check(sample.active()&&sample.weight()>0&&(!fall||sample.time()==clip.length()),"phase sample "+action.id());
        }
        int grips=0;
        for(var mount:NativeSkillMeshAssets.bindings()){
            if(!items.contains(mount.inventoryHash()))continue;
            generation("mount/"+mount.bodyClip()+"/"+mount.hand(),mount);
            check(mount.gripInLocator()!=null||mount.shieldMount()!=null,"missing mount "+mount.bodyClip());
            grips++;
        }
        check(grips==7,"Void mount count "+grips);
        Destiny2Mod.LOGGER.info("[VoidSkillClientSmoke] {} icons={} layers={} aspects={} clips={} mounts={}",
                reload==null?"initial":"reloaded",items.size(),items.size()*2,aspects,body.size(),grips);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!ENABLED||done)return;
        var mc=Minecraft.getInstance();
        try{
            check(++ticks<3600,"title screen timeout");
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.getOverlay()!=null||!(mc.screen instanceof TitleScreen))return;
            if(reload==null){verify(mc);reload=mc.reloadResourcePacks();return;}
            if(!reload.isDone())return;
            reload.join();verify(mc);
            Destiny2Mod.LOGGER.info("[VoidSkillClientSmoke] PASS");
        }catch(Throwable failure){
            Destiny2Mod.LOGGER.error("[VoidSkillClientSmoke] FAIL",failure);
        }
        done=true;previous.clear();mc.stop();
    }
    private VoidSkillClientSmoke(){}
}
