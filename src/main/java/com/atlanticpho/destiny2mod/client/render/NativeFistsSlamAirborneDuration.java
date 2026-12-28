package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.client.animation.NativeSkillCastClock;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.atlanticpho.destiny2mod.network.NativeFistsHostFactPacket;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/** Real MC slam launch-to-landing quantity for C1723B76. The source name and
 * one-second consumer split are retained. Original D2 publisher identity and
 * input-event semantics are not inferred from this MC authority bridge. */
final class NativeFistsSlamAirborneDuration {
    static final class State {
        private final UUID owner;private final long paidIdentity;
        private long sequence,slamIdentity,launchTick=-1,landTick=-1;
        private NativeSkillCastClock launchClock;
        private float completed;
        private boolean terminal,missingLaunch,everMissingLaunch;
        State(NativeFistsHostFactPacket actualPaidStart){
            if(actualPaidStart.kind()!=NativeFistsHostFactPacket.PAID_START||actualPaidStart.mcAction()!=10)throw new IllegalArgumentException("Actual paid Fists start required");
            owner=actualPaidStart.ownerUuid();paidIdentity=actualPaidStart.paidIdentity();sequence=actualPaidStart.eventSequence();
        }
        /** Deliver only facts already accepted by NativeFistsHostFacts, in
         * their actual server event order, before creating landing phases. */
        void actualFact(NativeFistsHostFactPacket actual,double actualReceiptOrdinal){
            if(!actual.ownerUuid().equals(owner)||actual.paidIdentity()!=paidIdentity||GuardianActionIdentity.cast(actual.actionIdentity())!=GuardianActionIdentity.cast(paidIdentity))throw new IllegalArgumentException("Different actual slam owner/cast");
            if(actual.eventSequence()<=sequence)throw new IllegalStateException("Actual Fists facts must retain their source order");sequence=actual.eventSequence();
            if(terminal)return;
            if(actual.kind()==NativeFistsHostFactPacket.ACTION&&actual.mcAction()==12){
                slamIdentity=actual.actionIdentity();launchTick=landTick=-1;launchClock=null;completed=0f;missingLaunch=false;
            }else if(actual.kind()==NativeFistsHostFactPacket.LAUNCHED){
                if(actual.mcAction()!=12)throw new IllegalArgumentException("Actual launch must belong to slam action12");
                if(slamIdentity!=0&&slamIdentity!=actual.actionIdentity())throw new IllegalStateException("Launch belongs to a different actual accepted slam");
                if(launchTick>=0)throw new IllegalStateException("Same actual slam launched more than once");
                slamIdentity=actual.actionIdentity();launchTick=actual.serverTick();landTick=-1;completed=0f;missingLaunch=false;
                launchClock=new NativeSkillCastClock(actual.serverTick(),actual.serverTick(),actualReceiptOrdinal);
            }else if(actual.kind()==NativeFistsHostFactPacket.LANDED){
                if(actual.mcAction()!=12||launchTick<0||slamIdentity!=actual.actionIdentity()){
                    launchClock=null;completed=0;missingLaunch=true;everMissingLaunch=true;return;
                }
                if(actual.serverTick()<launchTick)throw new IllegalStateException("Actual landing precedes actual launch");
                landTick=actual.serverTick();completed=(float)(landTick-launchTick)/20.0f;launchClock=null;
            }else if(actual.kind()==NativeFistsHostFactPacket.NATURAL_END||actual.kind()==NativeFistsHostFactPacket.HARD_STOP){
                terminal=true;launchClock=null;completed=0f;missingLaunch=false;
            }
        }
        Boolean actualAirborne(long actionIdentity){
            if(terminal||slamIdentity!=actionIdentity||launchTick<0||missingLaunch)return null;
            return landTick<0;
        }
        float scalar(float actualPartialTick){
                return launchClock==null?completed:(float)(launchClock.elapsedTicks(NativeSkillClientClock.eventOrdinal(actualPartialTick))/20.0);
        }
        float[] vector(float actualPartialTick){float value=scalar(actualPartialTick);return new float[]{value,value,value,value};}
        Map<String,Object> snapshot(float actualPartialTick){
            var row=new LinkedHashMap<String,Object>();row.put("key","C1723B76");row.put("source_name","slam_airborne_duration");row.put("actual_owner_uuid",owner.toString());row.put("actual_paid_identity",paidIdentity);row.put("actual_slam_action_identity",slamIdentity);row.put("last_actual_event_sequence",sequence);row.put("actual_launch_server_tick",launchTick);row.put("actual_land_server_tick",landTick);row.put("missing_matching_launch",missingLaunch);row.put("ever_missing_matching_launch",everMissingLaunch);row.put("active_actual_launch",launchClock!=null);row.put("actual_terminal",terminal);if(!missingLaunch)row.put("MC_seconds",scalar(actualPartialTick));row.put("native_publisher_identity_captured",false);return Map.copyOf(row);
        }
    }
    private NativeFistsSlamAirborneDuration(){}
}
