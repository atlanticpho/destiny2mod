package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import com.atlanticpho.destiny2mod.client.skin.ArmorDyes;
import java.util.IdentityHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.level.LevelEvent;

/** Change notifications coalesce until the end of the client tick. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class WornArmor {
    private WornArmor(){}
    private static final ArmorSlot[] slots=ArmorSlot.values();
    private static final int ALL=(1<<slots.length)-1;
    private static final int VANILLA=(1<<ArmorSlot.HEAD.ordinal())|(1<<ArmorSlot.CHEST.ordinal())|(1<<ArmorSlot.LEGS.ordinal());
    private static final class Worn {
        final ArmorDyes.Binding[] bindings=new ArmorDyes.Binding[slots.length];
        int changed;
    }
    private static final IdentityHashMap<AbstractClientPlayer,Worn> current=new IdentityHashMap<>();
    private static final java.util.ArrayDeque<AbstractClientPlayer> changes=new java.util.ArrayDeque<>();
    private static ClientLevel level;
    private static int revision;
    private static long epoch;

    public static void tracking(AbstractClientPlayer player,boolean add){
        if(add)mark(player,ALL);
        else remove(player);
    }
    public static void accessories(Entity entity){
        if(entity instanceof AbstractClientPlayer player)mark(player,ALL & ~VANILLA);
    }
    public static void equipment(AbstractClientPlayer player,EquipmentSlot slot){
        for(var part:slots)if(part.vanilla==slot){mark(player,1<<part.ordinal());return;}
    }
    public static void local(){
        var player=Minecraft.getInstance().player;
        if(player!=null)mark(player,VANILLA);
    }
    private static void mark(AbstractClientPlayer player,int mask){
        if(player.level()!=level||player.isRemoved())return;
        var state=current.computeIfAbsent(player,p->new Worn());
        if(state.changed==0)changes.add(player);
        state.changed|=mask;
    }
    private static void remove(AbstractClientPlayer player){
        var state=current.remove(player);
        if(state==null)return;
        for(var binding:state.bindings)ArmorDyes.release(binding);
        ArmorClothRenderer.forget(player);
    }
    private static void reset(){
        current.forEach((player,state)->{
            for(var binding:state.bindings)ArmorDyes.release(binding);
            ArmorClothRenderer.forget(player);
        });
        current.clear();changes.clear();level=null;
    }
    @SubscribeEvent public static void unload(LevelEvent.Unload event){
        if(event.getLevel()==level)reset();
    }
    @SubscribeEvent public static void update(ClientTickEvent.Post event){
        var world=Minecraft.getInstance().level;
        if(world!=level||revision!=ArmorArtAssets.revision()||epoch!=ArmorDyes.epoch()){
            reset();
            level=world;revision=ArmorArtAssets.revision();epoch=ArmorDyes.epoch();
            if(world!=null)for(var p:world.players())mark(p,ALL);
        }
        if(world==null)return;
        while(!changes.isEmpty()){
            var player=changes.remove();
            var state=current.get(player);
            if(state==null)continue;
            if(player.isRemoved()){remove(player);continue;}
            int bits=state.changed;
            state.changed=0;
            while(bits!=0){
                int i=Integer.numberOfTrailingZeros(bits);bits&=bits-1;
                var slot=slots[i];
                var stack=ArmorPlayerLayer.visibleStack(player,slot);
                var base=ArmorPlayerLayer.baseArt(player,stack);
                state.bindings[i]=ArmorDyes.replace(state.bindings[i],stack,base);
                var art=ArmorDyes.selected(stack,base);
                ArmorClothRenderer.equipped(player,slot,art);
                ArmorArtAssets.prepareDisplay(art);
            }
        }
        ArmorDyes.drain();
    }
}