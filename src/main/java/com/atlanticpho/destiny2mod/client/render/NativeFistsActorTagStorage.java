package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Original9779/9775 storage in an explicit actual-MC-player allocation domain.
 * These are mutable per-player source buffers, not invented permanent tag values.
 * Native gameplay publishers and an MC-mob source-type correspondence are separate. */
@net.neoforged.fml.common.EventBusSubscriber(modid="destiny2mod",value=net.neoforged.api.distmarker.Dist.CLIENT)
public final class NativeFistsActorTagStorage {
    private static byte[] originalRuntime,originalDefinition;
    private static Object world;
    private static final Map<UUID,State> PLAYERS=new LinkedHashMap<>();
    static void install(NativeSolarSourceAssets assets)throws IOException {
        var p=assets.parameter("arc_fists_actual_player_tag_storage");
        var r=HexFormat.of().parseHex(p.get("runtime160").getAsString());var d=HexFormat.of().parseHex(p.get("definition272").getAsString());
        clear();originalRuntime=r;originalDefinition=d;
    }
    private static void sync(){var actual=Minecraft.getInstance().level;if(world!=actual){PLAYERS.clear();world=actual;}
    }
    @net.neoforged.bus.api.SubscribeEvent
    public static void leave(net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent event){
        if(event.getLevel()!=world||!(event.getEntity() instanceof AbstractClientPlayer player))return;
        var state=PLAYERS.get(player.getUUID());
        if(state!=null&&state.actualPlayer==player)PLAYERS.remove(player.getUUID());
    }
    /** Unsupported, original storage, and exact MC identity quantities stay distinct. */
    static NativeFistsActionTagPredicates.ActualTags resolve(LivingEntity actualSourceActor) {
        Objects.requireNonNull(actualSourceActor,"Actual sequence entityRoot2C actor required");
        if(!(actualSourceActor instanceof AbstractClientPlayer player)){
            var type=net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(actualSourceActor.getType());
            if(type.getNamespace().equals("minecraft")||actualModLivingIdentity(actualSourceActor))
                return NativeFistsActionTagPredicates.ActualTags.actualMCIdentity(actualSourceActor.getId(),false,false);
            throw new IllegalStateException("Unresolved source actor tag domain for "+type);
        }
        // Registry/species identity above belongs to the actual actor object,
        // including an FX tail after that actor has left the level. Mutable
        // original player tag storage below belongs to the live world instance.
        // Losing world membership does not turn a known MC identity into an
        // unknown native tag query, nor does it stop independent source tails.
        sync();
        if(world==null||player.level()!=world||player.isRemoved()||Minecraft.getInstance().level.getEntity(player.getId())!=player)
            throw new IllegalStateException("Actual source actor not in current world");
        if(originalRuntime==null||originalDefinition==null)throw new IllegalStateException("Original actual-player tag source not installed");
        var state=PLAYERS.get(player.getUUID());if(state==null||state.actualPlayer!=player){state=new State(player,originalRuntime,originalDefinition);PLAYERS.put(player.getUUID(),state);}
        return state.readCurrentStorage();
    }
    /** Read the actual typed registry/species/variant domain. No EnemyRank,
     * Monster category, range flag, death, or damage event is a native identity. */
    private static boolean actualModLivingIdentity(LivingEntity actor){
        if(actor instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity infantry){
            String species=infantry.species();var actualType=com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.SPECIES.get(species);
            var variant=infantry.variant();
            if(actualType!=null&&actor.getType()==actualType.get()&&variant!=null
                    &&variant.species().equals(species)&&com.atlanticpho.destiny2mod.enemy.fallen.FallenVariant.ALL.get(variant.id())==variant){
                return true;
            }
        }
        return actor.getClass()==com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity.class
                &&actor.getType()==com.atlanticpho.destiny2mod.enemy.EnemyEntities.FALLEN_WALKER.get();
    }
    static final class State {
        final AbstractClientPlayer actualPlayer;private final ByteBuffer runtime,definition;
        private long reads;
        private State(AbstractClientPlayer player,byte[] originalRuntime,byte[] originalDefinition){actualPlayer=player;runtime=ByteBuffer.wrap(originalRuntime.clone()).order(ByteOrder.LITTLE_ENDIAN);definition=ByteBuffer.wrap(originalDefinition.clone()).order(ByteOrder.LITTLE_ENDIAN);}
        private static int[] words(ByteBuffer bytes,int offset){int[] values=new int[14];for(int i=0;i<14;i++)values[i]=bytes.getInt(offset+4*i);return values;}
        NativeFistsActionTagPredicates.ActualTags readCurrentStorage(){sync();if(PLAYERS.get(actualPlayer.getUUID())!=this)throw new IllegalStateException("Actual tag storage retired with its real player/world identity");reads++;return new NativeFistsActionTagPredicates.ActualTags(actualPlayer.getId(),true,words(runtime,0x30),words(runtime,0x68),words(definition,0x68));}
        private static List<Integer> bits(int[] words){var out=new ArrayList<Integer>();for(int i=0;i<words.length;i++)for(int j=0;j<32;j++)if((words[i]&(1<<j))!=0)out.add(32*i+j);return List.copyOf(out);}
        Map<String,Object> snapshot(){var row=new LinkedHashMap<String,Object>();row.put("actual_player_uuid",actualPlayer.getUUID().toString());row.put("component30_bits",bits(words(runtime,0x30)));row.put("component68_bits",bits(words(runtime,0x68)));row.put("definition68_bits",bits(words(definition,0x68)));row.put("actual_storage_reads",reads);row.put("source_conditional_tag_rows",definition.getInt(0xA0));row.put("native_postallocation_writers_captured",false);row.put("MC_postallocation_gameplay_writers_bound",false);row.put("source_initial_values_are_permanent_constants",false);return Map.copyOf(row);}
    }
    static Map<String,Object> snapshot(){sync();return Map.of("actual_player_storage",PLAYERS.values().stream().map(State::snapshot).toList(),"MC_mob_template_borrowing",false,"MC_vanilla_identity_label_scope",List.of(326,345),"native_tag_gameplay_semantics_complete",false);}
    static void clear(){PLAYERS.clear();world=null;}
    static void clearResources(){clear();originalRuntime=null;originalDefinition=null;}
    private NativeFistsActorTagStorage(){}
}
