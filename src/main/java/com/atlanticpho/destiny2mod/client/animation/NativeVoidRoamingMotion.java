package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.ability.NativeRoamingSupers;
import com.atlanticpho.destiny2mod.ability.NativeRoamingSupers.VoidAction;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient;
import com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Sample;
import com.atlanticpho.destiny2mod.network.GuardianRoamingSuperStatePacket;
import net.minecraft.world.entity.player.Player;
import java.util.Map;
import java.util.WeakHashMap;

/** The server owns accepted edges, including remote players. Body clips are
 * resolved by the animation reload listener. The MC clock fits attacks to
 * the paid cooldown. Idle/charge use the 1161 layered conversion. */
public final class NativeVoidRoamingMotion {
    private record Frame(long cast,VoidAction action,long start,SourceSwordPoseCache<Sample> samples){}
    private static final Map<Player,Frame> FRAMES=new WeakHashMap<>();
    static void clear(){FRAMES.clear();}
    private static String action(VoidAction action){
        return switch(action){
            case SLASH -> "80a8aac8";
            case BACKHAND -> "80a8aac7";
            case UPPERCUT -> "80a8aac5";
            case AERIAL_SLASH -> "80a8aaf8";
            case AERIAL_HEAVY -> "80a8aae5";
            case BASH -> "80a8a7d1";
            case SWEEP -> "80a8a7e6";
            case FINISHER -> "80a8a97d";
            case AIR_BASH -> "80a8a7e7";
            case AIR_FINISHER -> "80a8a983";
            case GUARD -> "80a8a967";
            case THROW -> "80a8a924";
            case CHARGE -> "warp_charge";
            case BURST -> "warp_burst";
            case WARP_FORWARD -> "80a8a968";
            case WARP_BACK -> "80a8a96c";
            case WARP_LEFT -> "80a8a96a";
            case WARP_RIGHT -> "80a8a969";
            case NONE,QUAKE_STRIKE,QUAKE_SLAM,QUAKE_AIR_STRIKE,QUAKE_AIR_SLAM,WRATH_FIRE,WRATH_SHATTER,QUAKE_END -> null;
        };
    }
    private static GuardianMotionClips.Clip clip(String name){return GuardianMotionClips.get("void_roaming/"+name);}
    /** Movement selector 80C2FF9E, family 924E78C4 → group 15, idle 80A8A62E.
     * TP consumes the socket blended with the body by the locomotion player. */
    public static Sample relicSample(Player player,com.atlanticpho.destiny2mod.network.VoidAspectEvent swing,float partial){
        if(swing==null){
            var motion=NativeGuardianGroundPose.base(player,partial);
            if(motion!=null&&motion.tracks().containsKey("weapon.rotation"))return new Sample(motion,0,1);
            // The MC first-person hand has no rendered ground body.
            var rest=GuardianMotionClips.get("swords/80a8a62e");
            return rest==null?null:new Sample(rest,player.level().getGameTime()%rest.length()+partial,1);
        }
        // Support comes from the server. Ammo parity chooses the ground row in MC.
        var action=clip(switch(swing.kind()){
            case SLASH -> ((int)swing.amount()&1)==1?"80a8a79a":"80a8a7b7";
            case CLASH -> "80a8a8fc";
            case AIR_SLASH -> "80a8a79d";
            case AIR_THROW -> "80a8ac99";
            case THROW -> "80a8accf";
            default -> throw new IllegalStateException("Unexpected Twilight action");
        });
        float elapsed=player.level().getGameTime()-swing.start()+partial;
        return action==null?null:new Sample(action,action.length()*Math.clamp(elapsed/(swing.end()-swing.start()),0,1),1);
    }
    static Sample presentation(Player player,float partial){
        var guard=com.atlanticpho.destiny2mod.client.render.VoidAspectView.get(player,
                com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.GUARD);
        if(guard!=null){
            float elapsed=Math.max(0,player.level().getGameTime()-guard.start()+partial);
            var raise=clip("80a8accb");
            var sustain=clip("80a8acaf");
            if(raise!=null&&sustain!=null)return elapsed<raise.length()?new Sample(raise,elapsed,1)
                    :new Sample(sustain,(elapsed-raise.length())%sustain.length(),1);
        }
        var wave=com.atlanticpho.destiny2mod.client.render.VoidAspectView.get(player,
                com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.WAVE);
        if(wave!=null){
            var release=clip("80a8acae");
            if(release!=null)return new Sample(release,Math.clamp(player.level().getGameTime()-wave.start()+partial,0,release.length()),1);
        }
        var swing=com.atlanticpho.destiny2mod.client.render.VoidAspectView.relicAction(player);
        if(swing!=null)return relicSample(player,swing,partial);
        if(com.atlanticpho.destiny2mod.client.render.VoidAspectView.get(player,
                com.atlanticpho.destiny2mod.network.VoidAspectEvent.Kind.CARRY)!=null){
            return relicSample(player,null,partial);
        }
        var state=NativeRoamingSuperClient.state(player);
        if(state==null||state.inventoryHash()!=1656118680L&&state.inventoryHash()!=4260353952L&&state.inventoryHash()!=2722573682L){
            if(!FRAMES.isEmpty())FRAMES.remove(player);
            return null;
        }
        if(state.action()==VoidAction.NONE&&GuardianActionClient.motion(player)!=null)return null;
        var frame=FRAMES.get(player);
        if(frame==null||frame.cast()!=state.castId()||frame.action()!=state.action()||frame.start()!=state.actionStart()){
            frame=new Frame(state.castId(),state.action(),state.actionStart(),new SourceSwordPoseCache<>());
            FRAMES.put(player,frame);
        }
        var cache=frame.samples();
        cache.begin(player.level().getGameTime());
        partial=SourceSwordPoseCache.partial(partial);
        var saved=cache.get(partial);
        if(saved!=null)return saved;
        var result=sample(player,state,partial);
        if(result!=null)cache.put(partial,result);
        return result;
    }
    private static Sample sample(Player player,GuardianRoamingSuperStatePacket state,float partial){
        long tick=player.level().getGameTime();
        float elapsed=Math.max(0,tick-state.actionStart()+partial);
        var edge=state.action();
        if(edge!=VoidAction.NONE){
            var selected=clip(action(edge));
            if(selected==null)return null;
            var profile=NativeRoamingSupers.profile(state.inventoryHash());
            float duration=switch(edge){
                case CHARGE -> profile.chargeTicks();
                case SLASH,BACKHAND,AERIAL_SLASH,BASH,SWEEP,FINISHER,AIR_BASH,AIR_FINISHER,BURST -> profile.primaryCooldown();
                case UPPERCUT,AERIAL_HEAVY,WARP_FORWARD,WARP_BACK,WARP_LEFT,WARP_RIGHT -> profile.secondaryCooldown();
                default -> selected.length();
            };
            if(edge==VoidAction.GUARD&&state.blocking()){
                var base=NativeGuardianGroundPose.base(player,partial);
                if(base==null)return new Sample(selected,0,1);
                return new Sample(GuardianPoseComposition.upperBody(base,selected,0,1),0,1);
            }
            if(edge==VoidAction.CHARGE&&state.charging())
                return new Sample(selected,14*Math.clamp(elapsed/duration,0,1),1);
            if(edge!=VoidAction.GUARD&&edge!=VoidAction.CHARGE&&elapsed<duration)
                return new Sample(selected,elapsed/duration*selected.length(),1);
        }
        if(state.inventoryHash()!=1656118680L)return null;
        if(state.charging())return new Sample(clip("warp_charge"),14*Math.clamp((tick-state.chargeStart()+partial)/
                NativeRoamingSupers.profile(state.inventoryHash()).chargeTicks(),0,1),1);
        var idle=clip("warp_idle");
        if(idle==null)return null;
        float time=(float)(((tick%148)+partial)%(148.0/3));
        double dx=player.getX()-player.xo,dz=player.getZ()-player.zo;
        double distance=Math.hypot(dx,dz);
        if(distance<.002||distance>1.5)return new Sample(idle,time,1);
        // Continuous drift uses the entry poses of this actor's four authored
        // directional warps. Only an accepted blink plays a whole travel clip.
        double yaw=Math.toRadians(player.yRotO);
        double f=dz*Math.cos(yaw)-dx*Math.sin(yaw),l=dx*Math.cos(yaw)+dz*Math.sin(yaw);
        var primary=clip(action(f==0?(l>=0?VoidAction.WARP_LEFT:VoidAction.WARP_RIGHT)
                :(f>=0?VoidAction.WARP_FORWARD:VoidAction.WARP_BACK)));
        var secondary=l==0||f==0?null:clip(action(l>=0?VoidAction.WARP_LEFT:VoidAction.WARP_RIGHT));
        float blend=l==0||f==0?0:(float)(Math.abs(l)/(Math.abs(l)+Math.abs(f)));
        return new Sample(GuardianPoseComposition.drift(idle,time,primary,secondary,blend,
                (float)Math.min(1,distance/.24)),0,1);
    }
    private NativeVoidRoamingMotion(){}
}
