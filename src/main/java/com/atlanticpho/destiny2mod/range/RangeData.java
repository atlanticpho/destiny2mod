package com.atlanticpho.destiny2mod.range;

import java.util.*;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

/** Persisted world settings; damage sessions deliberately restart on server restart. */
public final class RangeData extends SavedData {
    boolean ticketsHeld;
    public boolean built,ai,attack,immortal=true,movement=true;
    public String selection="";
    public String displayGeneration="";
    public long targetEpoch;
    public int layoutVersion;
    public int boundaryRevision;
    public final Map<UUID,RangeStats> players=new LinkedHashMap<>();
    public final RangeStats team=new RangeStats();
    public final Map<UUID,Long> rallyAt=new HashMap<>();
    /** Rebuilt by actual entity join/leave, never serialized or position-limited. */
    final Set<UUID> loadedTargets=new HashSet<>();
    public static RangeData get(ServerLevel level){return level.getDataStorage().computeIfAbsent(new Factory<>(RangeData::new,RangeData::load),"destiny2_firing_range");}
    public static RangeData load(CompoundTag n,HolderLookup.Provider lookup){var d=new RangeData();d.built=n.getBoolean("Built");d.layoutVersion=n.getInt("LayoutVersion");d.boundaryRevision=n.getInt("BoundaryRevision");d.ai=n.getBoolean("AI");d.attack=n.getBoolean("Attack");d.movement=!n.contains("Movement")||n.getBoolean("Movement");d.immortal=!n.contains("Immortal")||n.getBoolean("Immortal");d.selection=n.getString("Selection");d.displayGeneration=n.getString("Displays");d.targetEpoch=n.getLong("Epoch");return d;}
    @Override public CompoundTag save(CompoundTag n,HolderLookup.Provider lookup){n.putBoolean("Built",built);n.putInt("LayoutVersion",layoutVersion);n.putInt("BoundaryRevision",boundaryRevision);n.putBoolean("AI",ai);n.putBoolean("Attack",attack);n.putBoolean("Movement",movement);n.putBoolean("Immortal",immortal);n.putString("Selection",selection);n.putString("Displays",displayGeneration);n.putLong("Epoch",targetEpoch);return n;}
    public void reset(){players.values().forEach(RangeStats::reset);team.reset();}
}
