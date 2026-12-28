package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Minecraft trigger policy for the three original attached Fists actors.
 * Source slots and sequences keep their original identities. Each attachment
 * owns an episode, clock and state; the D2 business-state publisher is not
 * transplanted into Minecraft or substituted with the root's quantity. */
final class NativeFistsMcModelLifecycle {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    static final int ACTIONS=0x80C333EB,LAUNCH_HELPER=0x80C333C6,SCREEN=0x80C333F1;
    static final List<Integer> WRAPPERS=List.of(ACTIONS,LAUNCH_HELPER,SCREEN);
    record Event(long actionIdentity,long sequence,int mcAction,int duration,long actionStart,long serverPublication,double receivedOrdinal){
        Event{if(actionIdentity<=0||sequence<1||duration<0||actionStart<0||serverPublication<actionStart||!Double.isFinite(receivedOrdinal))throw new IllegalArgumentException("Accepted MC attachment event required");}
        static Event from(NativeFistsHostFacts.Fact actual){var p=actual.packet();return new Event(p.actionIdentity(),p.eventSequence(),p.mcAction(),p.actionDuration(),p.actionStart(),p.serverTick(),actual.receivedOrdinal());}
    }
    private final int wrapper;
    private final long allocation;

    private NativeSkillCastClock clock;
    private int state,sequence,duration;
    private long action,event;
    private boolean terminal,retired;

    NativeFistsMcModelLifecycle(int originalWrapper,long actualAllocation,NativeFistsHostFacts.Fact birth){
        this(originalWrapper,actualAllocation,Event.from(birth));
    }
    NativeFistsMcModelLifecycle(int originalWrapper,long actualAllocation,Event birth){
        if(!WRAPPERS.contains(originalWrapper)||actualAllocation<=0)throw new IllegalArgumentException("Actual MC Fists attachment required");
        wrapper=originalWrapper;allocation=actualAllocation;
        update(birth,0,0,true,"actual_MC_attachment_created");
    }
    static int slot(int wrapper){return switch(wrapper){case ACTIONS->8;case LAUNCH_HELPER->2;case SCREEN->4;default->throw new IllegalArgumentException("Foreign Fists attachment");};}
    static int actionSequence(int action){return switch(action){case 12->0x80C3D885;case 13->0x80C3D875;default->0;};}
    static int heavySequence(boolean airborneAtRequest){return airborneAtRequest?0x80C3D889:0x80C3D885;}
    static int landingSequence(boolean airborneAtRequest){return 0x80C3D899;}
    void update(NativeFistsHostFacts.Fact actual,int ownState,int sourceSequence,boolean beginAtEvent,String cause){
        update(Event.from(actual),ownState,sourceSequence,beginAtEvent,cause);
    }
    void update(Event actual,int ownState,int sourceSequence,boolean beginAtEvent,String cause){
        if(retired||terminal)throw new IllegalStateException("A terminal MC attachment cannot accept a new episode");
        if(actual.sequence()<event||ownState<0||ownState>2)throw new IllegalArgumentException("MC attachment event order/state differs");
        state=ownState;sequence=sourceSequence;action=actual.actionIdentity();event=actual.sequence();duration=actual.duration();
        clock=beginAtEvent?new NativeSkillCastClock(0,0,actual.receivedOrdinal()):new NativeSkillCastClock(actual.actionStart(),actual.serverPublication(),actual.receivedOrdinal());

    }
    void end(NativeFistsHostFacts.Fact actual,int endSequence){
        end(Event.from(actual),endSequence);
    }
    void end(Event actual,int endSequence){
        if(terminal)return;
        update(actual,0,endSequence,true,"actual_server_paid_END");terminal=true;
    }
    void stop(){state=0;terminal=true;retired=true;}
    void retire(){retired=true;state=0;}
    boolean terminal(){return terminal;}
    int sequence(){return sequence;}
    float[] read(String key,double actualOrdinal){
        float value;
        if(key.equals("1161C1AC"))value=state;
        else if(wrapper==ACTIONS&&key.equals("72CF17DA")||wrapper==SCREEN&&key.equals("A5EE7DB9"))
            value=terminal?0f:progress(clock.elapsedTicks(actualOrdinal),duration);
        else if(wrapper==SCREEN&&key.equals("5033FF29"))value=state==0?0f:1f;
        else return null;
        return new float[]{value,value,value,value};
    }
    static float progress(double actualElapsedTicks,int actualActionDuration){
        return actualActionDuration<=0?0f:(float)Math.clamp(actualElapsedTicks/actualActionDuration,0.0,1.0);
    }
    Map<String,Object> snapshot(double actualOrdinal){
        var out=new LinkedHashMap<String,Object>();out.put("source_wrapper",hex(wrapper));out.put("source_slot",slot(wrapper));
        out.put("actual_allocation",allocation);out.put("own_state",state);out.put("selected_source_sequence",hex(sequence));
        out.put("actual_action_identity",action);out.put("actual_event_sequence",event);out.put("source_elapsed_seconds",clock.elapsedTicks(actualOrdinal)/20.0);
        out.put("MC_action_progress",progress(clock.elapsedTicks(actualOrdinal),duration));out.put("terminal",terminal);out.put("retired",retired);
        out.put("MC_adapter",true);out.put("native_business_event_mapping_recovered",false);
        return Map.copyOf(out);
    }
    private static String hex(int value){return HEX.toHexDigits(value);}
}
