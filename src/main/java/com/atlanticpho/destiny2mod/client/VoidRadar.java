package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;

/** Dilation HUD. Compute world directions once per simulation tick. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class VoidRadar {
    private static final int SECTORS=16;
    private static int occupied,restoreTick;
    private static Player viewer;
    private static boolean suppressed;
    private static boolean active(Player p){
        var l=GuardianSkillClient.elementalLoadout;
        return p!=null&&p.isAlive()&&!p.isSpectator()&&p.isCrouching()&&l!=null
            &&l.element()==GuardianElement.VOID&&l.fragments().contains(VoidKeywords.DILATION);
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        occupied=0;
        var p=Minecraft.getInstance().player;
        if(viewer!=p){viewer=p;restoreTick=0;}
        if(p==null)return;
        var mod=com.atlanticpho.destiny2mod.workshop.WeaponMods.current(p.getMainHandItem());
        long hash=mod==null?0:mod.hash();
        boolean aiming=com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).getSynIsAiming();
        if(aiming)restoreTick=p.tickCount+(hash==371216963L||hash==4068571787L?1:10);
        suppressed=aiming||p.tickCount<restoreTick;
        if(!active(p)||suppressed)return;
        int range=hash==3785661089L||hash==4068571787L?32:24;
        for(var entity:p.level().getEntities(p,p.getBoundingBox().inflate(range),e->e instanceof Mob||e instanceof Player)){
            if(!entity.isAlive()||entity.isSpectator()||p.isAlliedTo(entity)||entity.isInvisibleTo(p)
                ||entity.distanceToSqr(p)>range*range||entity instanceof Player other&&!p.canHarmPlayer(other))continue;
            var delta=entity.position().subtract(p.position());
            double angle=Math.atan2(-delta.x,delta.z)-Math.toRadians(p.getYRot());
            occupied|=1<<Math.floorMod((int)Math.round(angle*SECTORS/(Math.PI*2)),SECTORS);
        }
    }
    @SubscribeEvent public static void draw(RenderGuiEvent.Post e){
        var mc=Minecraft.getInstance();
        if(suppressed||mc.options.hideGui||mc.screen!=null||!active(mc.player))return;
        var g=e.getGuiGraphics();
        for(int i=0;i<SECTORS;i++){
            double angle=i*Math.PI*2/SECTORS;
            int x=33+(int)Math.round(22*Math.sin(angle)),y=34-(int)Math.round(22*Math.cos(angle));
            g.fill(x-2,y-2,x+2,y+2,(occupied&(1<<i))!=0?0xffef91ff:0x806e5985);
        }
        g.fill(32,31,34,36,0xffdfd5fa);g.fill(30,33,36,35,0xffdfd5fa);
    }
    @SubscribeEvent public static void logout(ClientPlayerNetworkEvent.LoggingOut event){occupied=0;viewer=null;restoreTick=0;suppressed=false;}
    private VoidRadar(){}
}
