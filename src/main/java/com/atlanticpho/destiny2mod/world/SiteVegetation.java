package com.atlanticpho.destiny2mod.world;

import java.util.HashSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;

/** A placement-local survey of natural wood. Run before any foundation or template writes. */
final class SiteVegetation {
    private static final Direction[] FACES = Direction.values();
    private final ServerLevel level;
    private final Set<BlockPos> hits = new HashSet<>();
    private final Set<BlockPos> clipped = new HashSet<>();
    int trees, logs, leaves;

    SiteVegetation(ServerLevel level) {
        this.level = level;
    }

    void intersect(BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.is(BlockTags.LOGS)) hits.add(pos.immutable());
        if (naturalLeaf(state)) clipped.add(pos.immutable());
    }

    private static boolean naturalLeaf(BlockState state) {
        return state.is(BlockTags.LEAVES) && state.hasProperty(LeavesBlock.PERSISTENT)
                && !state.getValue(LeavesBlock.PERSISTENT);
    }

    // Only cells intersected by the placement belong to this operation.
    // Connectivity alone cannot distinguish a tree from an adjoining build.
    // Count the vertical trunk sections actually cut, without tracing off-site logs.
    // Natural leaves can be supported by a neighbouring tree. Flood only the
    // affected canopy, including enough context for Minecraft's six-block rule.
    void clear(java.util.function.BiConsumer<BlockPos,BlockState> put) {
        logs = hits.size();
        for (var p : hits) if (!hits.contains(p.below())) trees++;
        java.util.Collection<BlockPos> frontier = new HashSet<>(hits);
        frontier.addAll(clipped);
        var canopy = new HashSet<BlockPos>();
        var suspect = new HashSet<BlockPos>();
        var live = new HashSet<BlockPos>();
        for (int distance=1; distance<=12 && !frontier.isEmpty(); distance++) {
            var next = new java.util.ArrayList<BlockPos>();
            for (var p : frontier) for (var face : FACES) {
                var q = p.relative(face);
                if (canopy.contains(q) || clipped.contains(q)) continue;
                var chunk = level.getChunkSource().getChunkNow(q.getX() >> 4, q.getZ() >> 4);
                if (chunk != null && naturalLeaf(chunk.getBlockState(q))) {
                    next.add(q);
                    canopy.add(q);
                    if (distance<=6) suspect.add(q);
                }
            }
            frontier=next;
        }
        for (var p : canopy) for (var face : FACES) {
            var q = p.relative(face);
            var chunk = level.getChunkSource().getChunkNow(q.getX() >> 4, q.getZ() >> 4);
            if (chunk == null || (!hits.contains(q) && chunk.getBlockState(q).is(BlockTags.LOGS))) {
                live.add(p);
                break;
            }
        }
        frontier = new HashSet<>(live);
        for (int d=2; d<=6 && !frontier.isEmpty(); d++) {
            var next = new java.util.ArrayList<BlockPos>();
            for (var p : frontier) for (var face : FACES) {
                var q = p.relative(face);
                if (canopy.contains(q) && live.add(q)) next.add(q);
            }
            frontier = next;
        }
        suspect.removeAll(live);
        suspect.addAll(clipped);
        leaves = suspect.size();
        suspect.addAll(hits);
        for (var p : suspect) {
            put.accept(p, Blocks.AIR.defaultBlockState());
            for (var face : FACES) {
                var q = p.relative(face);
                var chunk = level.getChunkSource().getChunkNow(q.getX() >> 4, q.getZ() >> 4);
                if (chunk == null) continue;
                var state = chunk.getBlockState(q);
                if ((state.is(Blocks.VINE) || state.is(Blocks.COCOA)
                        || state.is(Blocks.MOSS_CARPET) || state.is(Blocks.SNOW)) && !state.canSurvive(level,q)) {
                    put.accept(q, Blocks.AIR.defaultBlockState());
                }
            }
        }
    }
}
