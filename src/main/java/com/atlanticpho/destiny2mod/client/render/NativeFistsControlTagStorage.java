package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Actual D77F6185+15D8 storage / current1008D20, in the explicit real-MC-player
 * world domain. Source tags select input contexts, not VFX or damage outcomes. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NativeFistsControlTagStorage {
    private static final HexFormat HEX=HexFormat.of().withUpperCase();
    private static final byte[] ORIGINAL20=HexFormat.of().parseHex("00000000c59d1c8100000000c59d1c8100000000");
    private static final int EMPTY=0x811C9DC5;
    private static final Map<UUID,State> PLAYERS=new LinkedHashMap<>();
    private static Object world;
    private static void syncActualWorld(){var actual=Minecraft.getInstance().level;if(world!=actual){PLAYERS.clear();world=actual;}
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel()!=world||!(event.getEntity() instanceof AbstractClientPlayer player))return;
        var state=PLAYERS.get(player.getUUID());
        if(state!=null&&state.actor==player)PLAYERS.remove(player.getUUID());
    }
    static State forActualPlayer(LivingEntity actual){
        syncActualWorld();if(!(actual instanceof AbstractClientPlayer player)||world==null||player.level()!=world
                ||Minecraft.getInstance().level.getEntity(player.getId())!=player)throw new IllegalStateException("Actual current MC player control owner required");
        var state=PLAYERS.get(player.getUUID());if(state==null||state.actor!=player){state=new State(player);PLAYERS.put(player.getUUID(),state);}return state;
    }
    static final class State {
        final AbstractClientPlayer actor;
        private final ByteBuffer storage=ByteBuffer.wrap(ORIGINAL20.clone()).order(ByteOrder.LITTLE_ENDIAN);
        private long actualCalls,heldCalls,releasedCalls,ignoredEmpty,ignoredCapacity,unmatchedRelease;
        private long actualInputReads,actualInputPresentReturns,actualInputAbsentReturns;
        private State(AbstractClientPlayer actual){actor=actual;}
        /** Original1008D20. No sync, cleanup, actor resolution or native query. */
        void actualChange(int name,boolean held){
            actualCalls++;if(held)heldCalls++;else releasedCalls++;
            int count=storage.getInt(0);
            if(held){
                if(name==EMPTY){ignoredEmpty++;return;}
                for(int i=0;i<count;i++){
                    int current=storage.getInt(4+8*i);if(current==EMPTY)continue;
                    if(current==name){storage.putInt(8+8*i,storage.getInt(8+8*i)+1);return;}
                }
                if(count==2){ignoredCapacity++;return;}
                storage.putInt(0,count+1);storage.putInt(4+8*count,name);storage.putInt(8+8*count,1);return;
            }
            for(int i=0;i<count;i++){
                int current=storage.getInt(4+8*i);if(current==EMPTY||current!=name)continue;
                int after=storage.getInt(8+8*i)-1;storage.putInt(8+8*i,after);if(after>0)return;
                // Native swap-removal preserves the released row in the last
                // inactive slot; it does not replace it with an invented zero.
                int last=count-1,lastName=storage.getInt(4+8*last),lastRef=storage.getInt(8+8*last);
                storage.putInt(4+8*i,lastName);storage.putInt(8+8*i,lastRef);
                storage.putInt(4+8*last,current);storage.putInt(8+8*last,after);storage.putInt(0,count-1);return;
            }
            unmatchedRelease++;
        }
        private boolean actualInputTagPresent(int name){
            actualInputReads++;int count=storage.getInt(0);
            for(int i=0;i<count;i++)if(storage.getInt(4+8*i)==name){actualInputPresentReturns++;return true;}
            actualInputAbsentReturns++;return false;
        }
        /** Pure actual storage view, including both inactive original slots. */
        Map<String,Object> snapshot(){
            int count=storage.getInt(0);var rows=new ArrayList<Map<String,Object>>();
            for(int i=0;i<2;i++)rows.add(Map.of("row",i,"inside_actual_active_count",i<count,"name",HEX.toHexDigits(storage.getInt(4+8*i)),"refcount",storage.getInt(8+8*i)));
            var out=new LinkedHashMap<String,Object>();out.put("actual_player_uuid",actor.getUUID().toString());out.put("actual_client_level_object",System.identityHashCode(actor.level()));
            out.put("source_template","80C0D77F/80806185/instanceB0+15D8");out.put("source_initial_storage20",HexFormat.of().formatHex(ORIGINAL20));
            out.put("actual_current_storage20",HexFormat.of().formatHex(storage.array()));out.put("actual_active_row_count",count);out.put("actual_stored_rows",List.copyOf(rows));
            out.put("actual_callback_calls",actualCalls);out.put("actual_hold_calls",heldCalls);out.put("actual_release_calls",releasedCalls);
            out.put("original_ignored_empty_name_calls",ignoredEmpty);out.put("original_capacity_ignored_calls",ignoredCapacity);out.put("original_unmatched_release_calls",unmatchedRelease);
            out.put("actual_input_storage_lookup_reads",actualInputReads);out.put("actual_input_present_returns",actualInputPresentReturns);out.put("actual_input_absent_returns",actualInputAbsentReturns);
            out.put("native_live_player_control_instance_captured",false);out.put("native_complete_input_context_engine",false);
            out.put("MC_input_and_gameplay_authority","existing accepted Fists abilities/input facility");out.put("source_initial_values_are_permanent_constants",false);return Map.copyOf(out);
        }
    }
    public static boolean swordContext(LivingEntity actual){
        if(PLAYERS.isEmpty())return false;
        syncActualWorld();
        if(actual==null||actual.level()!=world)return false;
        var state=PLAYERS.get(actual.getUUID());
        return state!=null&&state.actor==actual&&state.actualInputTagPresent(0x67769F74);
    }
    /** This original named input context captures ordinary MC weapon input.
     * The accepted MC super/gameplay owner still decides super attacks/budgets.
     * It reads current source storage, never a snapshot or synthetic tag event. */
    public static boolean actualFistsInputContext(LivingEntity actual){
        syncActualWorld();if(actual==null||actual.level()!=world)return false;
        var state=PLAYERS.get(actual.getUUID());return state!=null&&state.actor==actual&&state.actualInputTagPresent(0xD337E570);
    }
    /** Passive observer view after actual owners/renderers have run. */
    static Map<String,Object> passiveSnapshot(){return Map.of("actual_source_player_control",PLAYERS.values().stream().map(State::snapshot).toList(),
        "allocated_provider_world_object",world==null?0:System.identityHashCode(world),"snapshot_dispatched_sync_or_retirement",false,
        "native_complete_input_context_engine",false,"source_parameter_resource_required",false);}
    static void clear(){PLAYERS.clear();world=null;}
    private NativeFistsControlTagStorage(){}
}
