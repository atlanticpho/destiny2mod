package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Explicit MC player/world domain for the two actually consumed30362
 * quantities. It outlives individual paid casts; a contact target uses its own
 * actual player context. This does not assign player graph values to mobs. */
final class NativeFistsPlayerParentChannels {
    private static NativeFistsVisualChannels.Graph original;
    private static Object world;
    private static final Map<UUID,Entry> entries=new LinkedHashMap<>();
    private static long lastWorldFrame=Long.MIN_VALUE;
    private static final class Entry {
        final AbstractClientPlayer actualPlayer;
        final NativeFistsVisualSourcePrograms programs;
        final NativeFistsVisualChannels.Context context;
        double previousOrdinal=Double.NaN;
        Entry(AbstractClientPlayer player,NativeSolarFloatMath actualMath,NativeSolarSourceInputs.OriginalLength actualLength){
            actualPlayer=player;
            programs=new NativeFistsVisualSourcePrograms(actualMath,actual->{
                double now=NativeSkillClientClock.eventOrdinal(Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false));
                float delta=Double.isNaN(previousOrdinal)?0f:(float)Math.max(0,(now-previousOrdinal)/20.0);previousOrdinal=now;return delta;
            });
            context=new NativeFistsVisualChannels.Context("actual_MC_player_namespace:"+player.getUUID(),0x80C30362,Objects.requireNonNull(original),null,Map.of(),(actual,key)->{
                if(player.isRemoved()||player.level()!=world)return null;
                if(key.equals("5C6FEDF6")){float speed=NativeFistsNamedSemanticInputs.mcEntityPhysics(player,actualLength).sourceLinearSpeed();return new float[]{speed,speed,speed,speed};}
                return null;
            },programs);
            context.limitMcExportedKeys(java.util.Set.of("CD6FA091","E0862153"));
        }
    }
    static void install(NativeSolarSourceAssets assets)throws IOException{
        var catalog=assets.installationParameter("arc_fists_player_parent_visual");
        var graph=catalog.getAsJsonObject("graph");
        // Compile the shared immutable definition once per resource version.
        // Each player still owns its evaluator, interpolation history and context.
        clear();original=new NativeFistsVisualChannels.Graph(graph);
    }
    /** Call on ordinary real MC frames even when no Fists paid cast is live.
     * This preserves the original speed-history quantity across casts. */
    static void actualWorldFrame(float actualPartialTick,NativeSolarFloatMath actualMath,
                                 NativeSolarSourceInputs.OriginalLength actualLength){
        Objects.requireNonNull(actualMath);Objects.requireNonNull(actualLength);
        var mc=Minecraft.getInstance();if(mc.level==null){clear();return;}
        if(world!=mc.level){clear();world=mc.level;}
        long frame=GuardianPoseSockets.frame();
        if(frame==lastWorldFrame)return;
        lastWorldFrame=frame;
        Objects.requireNonNull(original,"Fists player source namespace not installed");

        entries.entrySet().removeIf(row->{var e=row.getValue();boolean remove=e.actualPlayer.isRemoved()||e.actualPlayer.level()!=world||mc.level.getEntity(e.actualPlayer.getId())!=e.actualPlayer;if(remove)e.programs.retireActualContext(e.context);return remove;});
        double now=NativeSkillClientClock.eventOrdinal(actualPartialTick);
        for(var player:mc.level.players()){
            var entry=entries.get(player.getUUID());
            if(entry==null||entry.actualPlayer!=player){if(entry!=null)entry.programs.retireActualContext(entry.context);entry=new Entry(player,actualMath,actualLength);entry.previousOrdinal=now;entries.put(player.getUUID(),entry);}
            entry.context.beginFrame(GuardianPoseSockets.frame());
        }
    }
    static NativeFistsVisualChannels.Context actualPlayerContext(AbstractClientPlayer actualTarget){
        var mc=Minecraft.getInstance();var entry=entries.get(actualTarget.getUUID());
        if(mc.level==null||world!=mc.level||entry==null||entry.actualPlayer!=actualTarget||actualTarget.isRemoved())throw new IllegalStateException("Actual player namespace has not received its normal world frame");
        return entry.context;
    }
    static NativeFistsVisualChannels.Context publishedContext(AbstractClientPlayer player){
        var entry=entries.get(player.getUUID());
        return entry!=null&&entry.actualPlayer==player&&world==player.level()&&!player.isRemoved()?entry.context:null;
    }
    static Map<String,Object> snapshot(){return Map.of("actual_MC_player_contexts",entries.values().stream().map(e->e.context.snapshot()).toList(),"native_defaultplayer_namespace_instance_captured",false,"MC_player_quantity_domain",true,"used_source_keys",List.of("CD6FA091","E0862153"),"mob_uses_default_player_values",false);}
    static void clear(){for(var entry:entries.values())entry.programs.retireActualContext(entry.context);entries.clear();world=null;lastWorldFrame=Long.MIN_VALUE;}
    static void clearResources(){clear();original=null;}
    private NativeFistsPlayerParentChannels(){}
}
