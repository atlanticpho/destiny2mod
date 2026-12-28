package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.NativeBladeRootMotion;
import com.atlanticpho.destiny2mod.ability.NativeCastTranslations;
import com.atlanticpho.destiny2mod.network.CastLiftPacket;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.network.BladeBarrageFxPacket;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.GuardianActionPacket;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

/** Vertical-only local MC adapter. Both accepted141 and its paid CAST must
 * agree. Render frames never move the actor and no gravity flag is changed. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class NativeBladeRootMotionClient {
    private static LocalPlayer owner;private static ClientLevel level;private static Object connection;
    private static GuardianActionPacket accepted;private static BladeBarrageFxPacket paid;
    private static CastLiftPacket anchor;
    private static long retiredCast;private static State active,last;
    private static final class State {
        final GuardianActionPacket action;final NativeBladeRootMotion.Cursor cursor;
        NativeBladeRootMotion.Step step;double suspendedY,beforeY,afterY,applied;
        boolean inTravel,moved,collision,active=true;String end="none";
        State(GuardianActionPacket a,double y){action=a;cursor=new NativeBladeRootMotion.Cursor(a.instance(),a.start(),y,a.action());}
    }
    private static boolean sync(){
        var mc=Minecraft.getInstance();var next=mc.getConnection();
        if(connection!=next||owner!=mc.player||level!=mc.level){
            finish("owner_world_or_connection_changed");accepted=null;paid=null;anchor=null;last=null;
            if(connection!=next)retiredCast=0;connection=next;owner=mc.player;level=mc.level;
        }
        return owner!=null&&level!=null&&connection!=null;
    }
    /** Forwarded only after GuardianActionClient accepted its actual sequence. */
    public static void accepted(GuardianActionPacket p){
        if(!sync()||p.entityId()!=owner.getId())return;
        boolean lift=NativeCastTranslations.vertical(p.action());
        if(!lift&&p.action()!=NativeBladeRootMotion.ACTION){
            if(active!=null&&GuardianActionIdentity.cast(p.instance())>=GuardianActionIdentity.cast(active.action.instance()))finish("accepted_action_replaced_or_stopped");
            if(accepted!=null&&GuardianActionIdentity.cast(p.instance())>=GuardianActionIdentity.cast(accepted.instance()))accepted=null;
            return;
        }
        if(p.duration()!=(lift?NativeCastTranslations.verticalTrack(p.action()).duration:NativeBladeRootMotion.DURATION)||GuardianActionIdentity.cast(p.instance())<=retiredCast)return;
        if(accepted!=null&&p.instance()==accepted.instance())return;
        if(active!=null)finish("accepted_action_replaced");accepted=p;
    }
    public static void arrival(int actor,long cast){
        if(!sync()||owner.getId()!=actor||accepted==null||accepted.instance()!=cast)return;
        finish("storm_arrival");
        retiredCast=Math.max(retiredCast,GuardianActionIdentity.cast(cast));
        accepted=null;
    }
    public static void lift(CastLiftPacket p){
        if(!sync()||p.owner()!=owner.getId()||!Double.isFinite(p.y())||GuardianActionIdentity.cast(p.instance())<=retiredCast)return;
        if(anchor==null||GuardianActionIdentity.cast(p.instance())>GuardianActionIdentity.cast(anchor.instance()))anchor=p;
    }
    /** CAST.point is captured once at the paid server accept, not at RELEASE.
     * Never bind to the receive-time position, which can already be raised. */
    public static void lifecycle(BladeBarrageFxPacket p){
        if(!sync()||p.owner()!=owner.getId())return;
        if(p.phase()==BladeBarrageFxPacket.STOP||p.phase()==BladeBarrageFxPacket.END){
            if(active!=null&&active.action.instance()==p.cast())finish("paid_END_or_STOP");
            retiredCast=Math.max(retiredCast,GuardianActionIdentity.cast(p.cast()));
            if(paid!=null&&paid.cast()==p.cast())paid=null;return;
        }
        if(p.phase()!=BladeBarrageFxPacket.CAST||GuardianActionIdentity.cast(p.cast())<=retiredCast)return;
        if(paid==null||GuardianActionIdentity.cast(p.cast())>GuardianActionIdentity.cast(paid.cast()))paid=p;
    }
    private static boolean eligible(LocalPlayer p){return p==owner&&p.level()==level&&p.isAlive()&&!p.isRemoved()
        &&!p.isPassenger()&&!p.isSleeping()&&!p.isSpectator()&&!p.getAbilities().flying&&!p.isFallFlying()
        &&!p.isInWaterOrBubble()&&!p.isInLava()&&!p.onClimbable()&&p.containerMenu==p.inventoryMenu&&!SourcePerkBridge.suppressed(p);}
    /** Standard ground/air travel remains vanilla. Only its final SELF move Y
     * is replaced, and its original incoming vertical momentum is suspended. */
    public static void beginTravel(LocalPlayer p){
        if(!sync()||p!=owner||Minecraft.getInstance().isPaused())return;
        if(!eligible(p)||accepted==null||GuardianActionClient.actionKind(p)!=accepted.action()
            ||GuardianActionClient.actionInstance(p)!=accepted.instance()){
            finish("owner_or_action_ended");return;
        }
        if(active==null){
            if(GuardianActionIdentity.cast(accepted.instance())<=retiredCast
                ||!NativeSkillClientClock.bound(p.getId(),accepted.instance()))return;
            if(NativeCastTranslations.vertical(accepted.action())){
                if(anchor==null||anchor.instance()!=accepted.instance()||anchor.start()!=accepted.start())return;
                active=last=new State(accepted,anchor.y());
                anchor=null;
            }else{
                if(paid==null||paid.cast()!=accepted.instance()||paid.serverTick()!=accepted.start())return;
                active=last=new State(accepted,paid.point().y);
            }
        }
        double elapsed=NativeSkillClientClock.elapsedTicks(p.getId(),active.action.instance(),0);
        if(elapsed<0||elapsed>=active.action.duration()){finish("natural_SOURCE_ONCE_END");return;}
        var s=active;var step=s.cursor.consume(p.tickCount,elapsed,p.getY());
        s.step=step;s.inTravel=step!=null;s.moved=false;
        if(step!=null){s.suspendedY=p.getDeltaMovement().y;s.beforeY=p.getY();}
    }
    /** Called only at the standard branch's actual move invocation. */
    public static Vec3 movement(LocalPlayer p,Vec3 original){
        var s=active;if(p!=owner||s==null||!s.inTravel||s.moved)return original;
        s.moved=true;return new Vec3(original.x,s.step.wantedDy(),original.z);
    }
    public static void endTravel(LocalPlayer p){
        var s=active;if(p!=owner||s==null||!s.inTravel)return;s.inTravel=false;
        if(!s.moved){finish("standard_move_not_consumed");return;}
        s.afterY=p.getY();s.applied=s.afterY-s.beforeY;s.collision=Math.abs(s.applied-s.step.wantedDy())>1e-7;
        if(s.collision)s.suspendedY=0;
        var v=p.getDeltaMovement();p.setDeltaMovement(v.x,s.suspendedY,v.z);p.fallDistance=0;
        if(s.step.wantedDy()==0&&!p.level().noCollision(p,p.getBoundingBox().move(0,-1e-4,0))){p.setOnGround(true);p.verticalCollisionBelow=true;}
    }
    private static void finish(String reason){
        var s=active;if(s==null)return;
        if(s.inTravel&&owner!=null&&owner.level()==level){var v=owner.getDeltaMovement();owner.setDeltaMovement(v.x,s.suspendedY,v.z);}
        s.inTravel=false;s.active=false;s.end=reason;retiredCast=Math.max(retiredCast,GuardianActionIdentity.cast(s.action.instance()));active=null;
    }
    public static Map<String,Object> snapshot(LocalPlayer p){
        if(p==null||p!=owner||p.level()!=level||last==null)return Map.of();var s=last;var out=new LinkedHashMap<String,Object>();
        out.put("identity",s.action.instance());out.put("start",s.action.start());out.put("anchor_y",s.cursor.anchorY);
        out.put("actual_consumed_source_height",s.cursor.sourceHeight());
        out.put("active",s.active);out.put("end",s.end);out.put("suspended_vertical_momentum",s.suspendedY);out.put("no_gravity_flag_modified",false);
        out.put("paid_CAST_and_accepted_action_joined",!NativeCastTranslations.vertical(s.action.action()));out.put("horizontal_vanilla_preserved",true);out.put("original_dispatch_recovered",false);
        var step=s.cursor.last();if(step!=null){out.put("actual_tick",step.actualTick());out.put("elapsed",step.elapsed());out.put("source_frame",step.sourceFrame());
            out.put("wanted_dy",step.wantedDy());out.put("applied_dy",s.applied);out.put("before_y",s.beforeY);out.put("after_y",s.afterY);
            out.put("collision",s.collision);out.put("first_anchor_alignment",step.firstAlignment());out.put("actual_move_consumed",s.moved);}
        return Map.copyOf(out);
    }
    @SubscribeEvent public static void tick(net.neoforged.neoforge.client.event.ClientTickEvent.Pre e){
        if(sync()&&active!=null&&(!eligible(owner)||GuardianActionClient.actionKind(owner)!=active.action.action()
            ||GuardianActionClient.actionInstance(owner)!=active.action.instance()))finish("pre_tick_cancelled");
    }
    @SubscribeEvent public static void logout(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingOut e){finish("logout");owner=null;level=null;connection=null;accepted=null;paid=null;anchor=null;last=null;retiredCast=0;}
    private NativeBladeRootMotionClient(){}
}
