package com.atlanticpho.destiny2mod.client.render;

import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Work61/379A actual equipped-item suppression, separate from body rendering.
 * 80C2FEA3 row18 ->31E9 method21 ->E83720; per-real-player source counters.
 * Native instantiated item actors are an explicit MC equipped-item bridge. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NativeFistsEquipmentSuppression {
    private static int[] originalCounters;
    private static int beginMasks;
    private static Object world;
    private static final Map<UUID,State> PLAYERS=new LinkedHashMap<>();
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var p=assets.parameter("arc_fists_equipment_suppression_work61");
        byte[] raw=HexFormat.of().parseHex(p.get("original_work_bytes").getAsString());
        var values=p.getAsJsonArray("source_initial_counter_bytes");
        clear();originalCounters=new int[3];for(int i=0;i<3;i++)originalCounters[i]=(byte)values.get(i).getAsInt();
        beginMasks=(raw[36]!=0?3:0)|(raw[37]!=0?4:0);
    }
    private static void sync(){var actual=Minecraft.getInstance().level;if(world!=actual){PLAYERS.clear();world=actual;}
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel()!=world||!(event.getEntity() instanceof AbstractClientPlayer player))return;
        var state=PLAYERS.get(player.getUUID());
        if(state!=null&&state.actor==player)PLAYERS.remove(player.getUUID());
    }
    private static State actualState(LivingEntity actor){
        sync();if(originalCounters==null)throw new IllegalStateException("Original Work61 source is not installed");
        if(!(actor instanceof AbstractClientPlayer player)||world==null||player.level()!=world
                ||Minecraft.getInstance().level.getEntity(player.getId())!=player)throw new IllegalStateException("Actual current source player equipment actor required");
        var state=PLAYERS.get(player.getUUID());if(state==null||state.actor!=player){state=new State(player,originalCounters);PLAYERS.put(player.getUUID(),state);}return state;
    }
    private static final class State {
        final AbstractClientPlayer actor;final int[] counters;long originalCalls,renderReads;
        State(AbstractClientPlayer actor,int[] source){this.actor=actor;counters=source.clone();}
        void originalCounterCall(int mask,boolean enable){
            // E83790..BC uses signed-byte addition and clamps nonpositive values.
            int delta=enable?-1:1;for(int i=0;i<3;i++)if((mask&(1<<i))!=0){int next=(byte)(counters[i]+delta);counters[i]=Math.max(next,0);}originalCalls++;
        }
        boolean equippedSuppressed(){renderReads++;
            // This admitted Work69 always changes mask3 together. The native
            // 17E4980 selected-item branch therefore sees the same quantity
            // on both sides; no native camera classification is manufactured.
            if(counters[0]!=counters[1])throw new IllegalStateException("Equipment counters outside actual Work69 domain");return counters[0]!=0;
        }
        Map<String,Object> snapshot(){return Map.of("actual_player_uuid",actor.getUUID().toString(),"actual_client_level_object",System.identityHashCode(actor.level()),"source_counter_offsets",List.of(0x251,0x252,0x253),
            "actual_counter_values",List.of(counters[0],counters[1],counters[2]),"original_counter_calls",originalCalls,"actual_render_reads",renderReads,
            "native_equipment_instance_capture",false,"MC_equipped_item_bridge",true,"MC_stowed_model_admission_count",0);}
    }
    static final class Unit {
        private final int sequence,workIndex;
        private final LivingEntity actor;private final int masks;private State state;private boolean active;private long begins,restores;
        Unit(int sequence,NativeThermiteSourceTimeline.Work work,LivingEntity actualControlledActor){
            this(sequence,work,actualControlledActor,beginMasks);
            if(sequence!=0x80C3D844||work.index()!=69||work.kind()!=61||work.source().get("offset").getAsInt()!=64580)throw new IllegalArgumentException("Foreign Work61 source");
        }
        Unit(int sequence,NativeThermiteSourceTimeline.Work work,LivingEntity actualControlledActor,int preparedMasks){
            this.sequence=sequence;workIndex=work.index();
            if(originalCounters==null)throw new IllegalStateException("Original Work61 source is not installed");actor=Objects.requireNonNull(actualControlledActor);masks=preparedMasks;
        }
        NativeSolarSequenceOwner.Callbacks callbacks(){return new NativeSolarSequenceOwner.Callbacks(null,(i,s,e)->begin(),(i,s)->restore(),(i,s)->restore(),null,null);}
        private void begin(){state=actualState(actor);active=true;begins++;if((masks&3)!=0)state.originalCounterCall(3,false);if((masks&4)!=0)state.originalCounterCall(4,false);}
        private void restore(){if(!active)return;active=false;restores++;if((masks&3)!=0)state.originalCounterCall(3,true);if((masks&4)!=0)state.originalCounterCall(4,true);}
        boolean active(){return active;}
        Map<String,Object> snapshot(){return Map.of("sequence",String.format("%08X",sequence),"work",workIndex,"callback","80C2FEA3/18/808031E9/21/E83720","begins",begins,"restores",restores,"active",active,
            "actual_source_equipment_state",state==null?Map.of("source_Work61_not_begun",true):state.snapshot(),"body_visibility_modified",false);}
    }
    /** The actual item-in-hand render consumers read the two equal source gates. */
    public static boolean actualEquippedItemsSuppressed(LivingEntity actor){sync();if(actor==null)return false;var state=PLAYERS.get(actor.getUUID());return state!=null&&state.actor==actor&&state.equippedSuppressed();}
    static Map<String,Object> snapshot(){sync();return Map.of("actual_source_player_equipment",PLAYERS.values().stream().map(State::snapshot).toList(),"native_equipment_instances_captured",false,"MC_stowed_model_admission_count",0);}
    /** Pure observation of already allocated state. No sync, source getter,
     * actor allocation, retirement, source clock or render operation is called. */
    static Map<String,Object> passiveSnapshot(){return Map.of("actual_source_player_equipment",PLAYERS.values().stream().map(State::snapshot).toList(),
        "allocated_provider_world_object",world==null?0:System.identityHashCode(world),"original_source_installed",originalCounters!=null,
        "snapshot_dispatched_sync_or_retirement",false,"native_equipment_instances_captured",false,"MC_stowed_model_admission_count",0);}
    static void clear(){PLAYERS.clear();world=null;}
    static void clearResources(){clear();originalCounters=null;beginMasks=0;}
    private NativeFistsEquipmentSuppression(){}
}
