package com.atlanticpho.destiny2mod.client.ghost;

import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import java.util.*;
import net.minecraft.world.phys.Vec3;

/** Presentation-only hand-to-world travel. The server scan ledger stays authoritative. */
public final class GhostTravel {
    public static final double TRAVEL_TICKS=10;
    private static Object world;
    private static final Map<UUID,State> STATES=new HashMap<>();
    private static final class State {Vec3 held,from;double captured=-100,started;long phase=Long.MIN_VALUE;}
    public static long departures;
    private static State state(GhostEntity ghost){
        if(world!=ghost.level()){STATES.clear();world=ghost.level();}
        return STATES.computeIfAbsent(ghost.getUUID(),id->new State());
    }
    public static void capture(GhostEntity ghost,Vec3 position,float partial){
        var state=state(ghost);state.held=position;state.captured=ghost.level().getGameTime()+partial;
    }
    private static State flight(GhostEntity ghost,float partial){
        var state=state(ghost);double now=ghost.level().getGameTime()+partial;
        if(ghost.phase()!=GhostEntity.SCANNING){state.from=null;state.phase=Long.MIN_VALUE;return state;}
        if(GhostHands.ownsProjection(ghost)||GhostThirdPerson.ownsProjection(ghost,partial))return state;
        if(state.phase!=ghost.phaseStarted()){
            state.phase=ghost.phaseStarted();state.from=now-state.captured<3?state.held:null;state.started=now;
            if(state.from!=null)departures++;
        }
        return state;
    }
    public static double phaseAge(GhostEntity ghost,float partial,double fallback){
        if(ghost.phase()!=GhostEntity.SCANNING)return fallback;
        var s=flight(ghost,partial);
        if(s.from==null)return fallback;
        return Math.max(0,(ghost.level().getGameTime()+partial-s.started-TRAVEL_TICKS)/20);
    }
    public static Vec3 center(GhostEntity ghost,float partial,Vec3 animatedDestination){
        var s=flight(ghost,partial);if(s.from==null||ghost.phase()!=GhostEntity.SCANNING)return animatedDestination;
        double t=Math.clamp((ghost.level().getGameTime()+partial-s.started)/TRAVEL_TICKS,0,1);
        double smooth=t*t*(3-2*t);
        // Keep the original animation's destination; only bridge the missing world translation.
        return s.from.lerp(animatedDestination,smooth);
    }
    public static void releaseWorld(Object world){if(GhostTravel.world==world){STATES.clear();GhostTravel.world=null;}}
    static void leave(GhostEntity ghost){if(ghost.level()==world)STATES.remove(ghost.getUUID());}
}
