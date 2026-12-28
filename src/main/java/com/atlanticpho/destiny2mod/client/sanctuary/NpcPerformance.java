package com.atlanticpho.destiny2mod.client.sanctuary;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.sanctuary.NpcActionAssets.*;
import com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcEntity;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.joml.Quaternionf;

import software.bernie.geckolib.model.GeoModel;

/** Visual state belongs to a single local viewer and entity. No server AI or shared clip clock. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class NpcPerformance {
    private static final Map<SanctuaryNpcEntity,NpcPerformance> active=new WeakHashMap<>();
    static void reset() { active.clear(); }
    @SubscribeEvent public static void leave(EntityLeaveLevelEvent event) {
        if(event.getEntity() instanceof SanctuaryNpcEntity npc && npc.level().isClientSide) active.remove(npc);
    }
    @SubscribeEvent public static void tick(EntityTickEvent.Post event) {
        if(!(event.getEntity() instanceof SanctuaryNpcEntity npc) || !npc.level().isClientSide) return;
        var player=Minecraft.getInstance().player;
        if(player==null || player.level()!=npc.level()) return;
        // MC interpretation of the sensor's 6.0 field. Local feet to stationary anchor.
        var state=of(npc);
        boolean near=player.isAlive() && npc.distanceToSqr(player)<=36;
        if(npc.takeInteractionRequest() && near && state.branch.shop().length>0)
            state.preview=true;
        if(!near || npc.vendorPresentation() || (state.phase==Phase.SHOP && state.ticks*.05f>=state.clip.duration()))
            state.preview=false;
        state.advance(near,npc.vendorPresentation() || state.preview);
    }
    static NpcPerformance of(SanctuaryNpcEntity npc) {
        return active.computeIfAbsent(npc,e->new NpcPerformance(NpcActionAssets.get(e.characterId()),e.getUUID().hashCode()));
    }
    enum Phase { IDLE, ENTER, AWARE, EXIT, SHOP }
    final Rig rig;
    final Branch branch;
    Phase phase=Phase.IDLE;
    Clip clip;
    private int ticks,nearTicks,farTicks,entries,exits,gesture,coin;
    private boolean reentry,preview;
    boolean aware;
    private final Quaternionf from=new Quaternionf(),to=new Quaternionf();
    private int awareTicks;

    NpcPerformance(Rig rig,int seed) {
        this.rig=rig;
        branch=rig.branches()[Math.floorMod(seed,rig.branches().length)];
        clip=branch.idle()[0];
    }
    private void start(Phase next, Clip value) {
        clip=value;
        if(phase!=next) { gesture=0; awareTicks=0; }
        phase=next;
        ticks=0;
        for(var prop:value.props()) if(prop.variant()!=0) { coin=coin%5+1;break; }
    }
    private void enter() {
        reentry=false;
        start(Phase.ENTER,branch.enter()[entries]);
        entries=(entries+1)%branch.enter().length;
    }
    // MC selection: return to the base loop between compatible full-body gestures.
    private void cycle(Clip[] list) {
        if(ticks*.05f<clip.duration())return;
        if(list.length>1 && clip==list[0] && (phase==Phase.SHOP ||
                (phase==Phase.IDLE ? nearTicks==0 : farTicks==0))) {
            start(phase,list[1+gesture]);
            gesture=(gesture+1)%(list.length-1);
        } else start(phase,list[0]);
    }
    void advance(boolean near,boolean shop) {
        ticks++;
        near=near || shop;
        if(near) { if(nearTicks<Integer.MAX_VALUE)nearTicks++;farTicks=0; }
        else { if(farTicks<Integer.MAX_VALUE)farTicks++;nearTicks=0;reentry=false; }
        // Tess has no shop actor. Her world performance stays on the proximity branch.
        if(shop && branch.shop().length>0) {
            if(phase!=Phase.SHOP) { aware=true;start(Phase.SHOP,branch.shop()[0]); }
            else cycle(branch.shop());
            return;
        }
        float time=ticks*.05f;
        switch(phase) {
            case SHOP -> start(Phase.AWARE,branch.aware()[0]);
            case IDLE -> {
                if(clip!=branch.idle()[0]) nearTicks=0;
                if(near && nearTicks*.05f>=(reentry?branch.reenter():branch.rise())) enter();
                else cycle(branch.idle());
            }
            case AWARE -> {
                // The second return writer runs only inside the unlocked reception group.
                if(clip!=branch.aware()[0]) farTicks=0;
                else awareTicks++;
                if((!near && farTicks*.05f>=branch.fall()) || awareTicks*.05f>=branch.timeout()) {
                    start(Phase.EXIT,branch.exit()[exits]);
                    exits=(exits+1)%branch.exit().length;
                } else cycle(branch.aware());
            }
            case ENTER, EXIT -> {
                if(time>=clip.event()) aware=phase==Phase.ENTER;
                if(phase==Phase.EXIT && near) reentry=true;
                if(time>=Math.max(clip.duration(),clip.unlock())) {
                    if(aware) { start(Phase.AWARE,branch.aware()[0]); farTicks=0; }
                    else if(reentry && nearTicks*.05f>=branch.reenter()) enter();
                    else start(Phase.IDLE,branch.idle()[0]);
                }
            }
        }
    }
    boolean selected(Prop p) { return p.variant()==0 || p.variant()==coin; }
    float frame(float partial) { return Math.min(clip.frames()-1,(ticks+partial)*1.5f); }
    // Late sequence writes (notably Cayde) must survive the last authored frame.
    Clip display(float partial) {
        if((ticks+partial)*.05f>clip.duration() && aware==(phase==Phase.ENTER)) {
            if(phase==Phase.ENTER)return branch.aware()[0];
            if(phase==Phase.EXIT)return branch.idle()[0];
        }
        return clip;
    }
    float sample(Clip displayed,float partial) {
        return displayed==clip?frame(partial):((ticks+partial)*1.5f-(clip.frames()-1))%(displayed.frames()-1);
    }
    Quaternionf rotation(float[] data,int i,int j,float fraction) {
        from.set(data[i],data[i+1],data[i+2],data[i+3]);
        to.set(data[j],data[j+1],data[j+2],data[j+3]);
        return from.slerp(to,fraction).normalize();
    }
    static float lerp(float[] data,int i,int j,float fraction) { return Mth.lerp(fraction,data[i],data[j]); }
    void pose(GeoModel<SanctuaryNpcEntity> model,float partial) {
        Clip visible=display(partial);
        float frame=sample(visible,partial);
        int f=(int)frame, stride=3+4*rig.names().length;
        int i=f*stride,j=Math.min(f+1,visible.frames()-1)*stride;
        float t=frame-f;
        var data=visible.poses();
        for(int k=0;k<rig.names().length;k++) {
            var b=model.getAnimationProcessor().getBone(rig.names()[k]);
            if(k==0) {
                b.setPosX(-lerp(data,i,j,t));
                b.setPosY(lerp(data,i+1,j+1,t));
                b.setPosZ(lerp(data,i+2,j+2,t));
            }
            int r=3+k*4;
            var q=rotation(data,i+r,j+r,t);
            // Gecko multiplies Z,Y,X. JOML 1.10.5's ZYX helper adds y² in the roll denominator.
            // Extract from the rotation matrix and collapse the coupled axes at gimbal lock.
            double sin=2.0*(q.w*q.y-q.z*q.x);
            if(Math.abs(sin)>=.9999999) {
                b.setRotX(0);
                b.setRotY(Math.copySign(Mth.HALF_PI,(float)sin));
                b.setRotZ((float)(2*Math.atan2(q.z,q.w)));
            } else {
                b.setRotX((float)Math.atan2(q.w*q.x+q.y*q.z,.5-q.x*q.x-q.y*q.y));
                b.setRotY((float)Math.asin(sin));
                b.setRotZ((float)Math.atan2(q.w*q.z+q.x*q.y,.5-q.y*q.y-q.z*q.z));
            }
        }
    }
}