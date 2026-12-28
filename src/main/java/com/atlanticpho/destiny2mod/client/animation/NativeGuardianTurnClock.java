package com.atlanticpho.destiny2mod.client.animation;

import java.util.List;

/** Visual MC scheduler for authored root-yaw turns. Never changes an entity's
 * server position or facing. Partial-tick reads cannot start/restart a turn. */
public final class NativeGuardianTurnClock {
    public record Key(float tick,float yaw){}
    public record Turn(String clip,float duration,float delta,List<Key> keys) {
        public float yaw(float elapsed) {
            var first=keys.getFirst();if(elapsed<=first.tick())return first.yaw();
            for(int i=1;i<keys.size();i++) {
                var next=keys.get(i);
                if(elapsed<=next.tick()) {
                    float weight=Math.clamp((elapsed-first.tick())/(next.tick()-first.tick()),0,1);
                    return first.yaw()+(next.yaw()-first.yaw())*weight;
                }
                first=next;
            }
            return first.yaw();
        }
    }
    private boolean initialized;
    private long observed,started;
    private float bodyYaw,previousView;
    private Turn turn;
    public Turn turn(){return turn;}
    public long started(){return started;}
    public float time(long tick,float partial){return turn==null?0:Math.clamp((float)(tick-started)+partial,0,turn.duration());}
    public float facing(long tick,float partial){return wrap(bodyYaw+(turn==null?0:turn.yaw(time(tick,partial))));}
    public void observe(long tick,float viewYaw,boolean moving,List<Turn> choices,float threshold,float fastRate) {
        if(initialized&&tick==observed)return;
        if(!initialized||tick<observed||tick-observed>2) {
            initialized=true;observed=tick;bodyYaw=previousView=viewYaw;turn=null;return;
        }
        float rate=Math.abs(wrap(viewYaw-previousView))/(tick-observed);
        observed=tick;previousView=viewYaw;
        if(moving||choices.isEmpty()) {bodyYaw=viewYaw;turn=null;return;}
        if(turn!=null) {
            float current=facing(tick,0),error=wrap(viewYaw-current);
            if(tick-started>=turn.duration() || error*turn.delta()<0&&Math.abs(error)>=threshold) {
                bodyYaw=current;turn=null;
            }
        }
        if(turn!=null)return;
        float error=wrap(viewYaw-bodyYaw);if(Math.abs(error)<threshold)return;
        Turn selected=null;float nearest=Float.POSITIVE_INFINITY;
        boolean fast=rate>=fastRate;
        for(var candidate:choices) {
            if(candidate.delta()*error<=0)continue;
            float difference=Math.abs(Math.abs(candidate.delta())-Math.abs(error));
            if(difference>=Math.abs(error))continue;
            if(difference<nearest-.01f || Math.abs(difference-nearest)<.01f&&selected!=null
                    &&(fast?candidate.duration()<selected.duration():candidate.duration()>selected.duration())) {
                selected=candidate;nearest=difference;
            }
        }
        turn=selected;started=tick;
    }
    private static float wrap(float angle){angle%=360;return angle>=180?angle-360:angle< -180?angle+360:angle;}
}
