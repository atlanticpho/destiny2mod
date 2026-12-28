package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.fallen.FallenEncounters;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.ChunkEvent;

/** Only the owning start chunk registers the site, never a neighbour's structure reference. */
@EventBusSubscriber(modid=Destiny2Mod.MODID)
public final class FallenSites {
    @SubscribeEvent public static void load(ChunkEvent.Load event){
        if(!(event.getLevel() instanceof ServerLevel l)||!(event.getChunk() instanceof LevelChunk c))return;
        for(var start:c.getAllStarts().values()){
            if(!start.isValid())continue;
            for(var piece:start.getPieces())if(piece instanceof CabalSitePiece site){
                var p=site.plan;
                if(p.index()>=CabalSite.FIRST_PATROL&&p.index()<CabalSite.START[13]){
                    var venue=PatrolVenues.resolve(p.index(),p.x(),p.y(),p.z(),p.turn());
                    FallenEncounters.watch(l,c.getPos().toLong(),venue,CabalSite.scale(p.index()),FallenPosts.resolve(p,venue.first()));
                }
            }
        }
    }
    @SubscribeEvent public static void unload(ChunkEvent.Unload event){
        if(event.getLevel() instanceof ServerLevel l)FallenEncounters.forget(l,event.getChunk().getPos().toLong());
    }
    private FallenSites(){}
}