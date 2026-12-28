package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample;
import com.atlanticpho.destiny2mod.network.ArcAspectEvent;
import com.atlanticpho.destiny2mod.network.ArcAspectEvent.Kind;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** The network owns companion lifetime. Body clips use the resource reload listener's
 * converted tracks. No Arc Staff super, HUD, or audio lease is created by Ascension. */
public final class ArcAspectView {
    private static final Map<Player,ArcAspectEvent> actions=new IdentityHashMap<>();
    private static final Map<Long,ArcAspectEvent> actors=new HashMap<>();
    private static ClientLevel world;
    private static String clip(Kind k){
        return switch(k){
            case ASCEND -> "arc_aspects/80a8acd6";
            case TEMPEST -> "arc_aspects/80a8aae4";
            case SURGE -> "arc_aspects/80a8abfa";
            case SENTRY -> "arc_aspects/80a8ad13";
            default -> null;
        };
    }
    private static boolean live(Player p){return p.level()==world&&p.isAlive()&&!p.isRemoved()&&!p.isSpectator();}
    private static void level(ClientLevel current){
        if(world!=current){actions.clear();actors.clear();world=current;}
    }
    public static void receive(ArcAspectEvent e){
        level(Minecraft.getInstance().level);
        if(world==null||!(world.getEntity(e.owner()) instanceof AbstractClientPlayer p)||!p.getUUID().equals(e.uuid()))return;

        if(e.kind()==Kind.STOP||e.kind()==Kind.SHIELD_BROKEN){
            var prev=actors.remove(e.id());
            actions.computeIfPresent(p,(key,v)->v.id()==e.id()?null:v);
            NativeArcGrenadePhases.endAspect(p,e.id(),e.kind()==Kind.SHIELD_BROKEN);
            if(prev!=null&&prev.kind()==Kind.SOUL&&live(p))
                NativeArcGrenadePhases.soulExit(p,prev.id(),soulPoint(p));
            return;
        }
        if(!live(p))return;
        if(clip(e.kind())!=null)actions.put(p,e);
        switch(e.kind()){
            case SOUL, SHIELD, TRACE, SENTRY -> actors.put(e.id(),e);
            default -> {}
        }
        NativeArcGrenadePhases.aspect(p,e,e.kind()==Kind.SOUL?soulPoint(p):e.point());
    }
    static Vec3 soulPoint(net.minecraft.world.entity.Entity p){
        return p.getEyePosition().add(new Vec3(-.62,.22,0).yRot((float)Math.toRadians(-p.getYRot())));
    }
    static void tick(ClientLevel current){
        level(current);
        actions.entrySet().removeIf(row->!running(row.getKey(),row.getValue()));
        actors.values().removeIf(e->!(world.getEntity(e.owner()) instanceof Player p)||!live(p)||!p.getUUID().equals(e.uuid()));
    }
    static void rebind(){
        level(Minecraft.getInstance().level);
        for(var e:actors.values())if(world.getEntity(e.owner()) instanceof AbstractClientPlayer p
                &&p.getUUID().equals(e.uuid())&&live(p))NativeArcGrenadePhases.restoreAspect(p,e,e.kind()==Kind.SOUL?soulPoint(p):e.point());
    }
    private static boolean running(Player p,ArcAspectEvent event){
        if(!live(p))return false;
        var clip=GuardianMotionClips.get(clip(event.kind()));
        return clip!=null&&Math.max(0,p.level().getGameTime()-event.start())<clip.length();
    }
    public static Sample sample(Player p,float partial){
        var e=actions.get(p);
        if(e==null||!live(p))return null;
        var clip=GuardianMotionClips.get(clip(e.kind()));
        float age=Math.max(0,p.level().getGameTime()-e.start()+partial);
        return clip==null||age>=clip.length()?null:new Sample(clip,age,1);
    }
    static String motionName(Player p){return clip(actions.get(p).kind());}
    static long staff(Player p){
        var e=actions.get(p);
        return e!=null&&(e.kind()==Kind.ASCEND||e.kind()==Kind.TEMPEST)&&running(p,e)?e.id():0;
    }
    private ArcAspectView(){}
}
