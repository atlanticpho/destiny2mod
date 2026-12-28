package com.atlanticpho.destiny2mod.world;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessor;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;

/**
 * Server-thread placement on a surveyed, unbuilt overworld site. The origin is the
 * NW corner at deck height. Uses the server's reloadable template manager. No tick
 * hooks, client assets, automatic generation or extra block entities.
 */
public final class OverworldSitePlacement {
    private OverworldSitePlacement() {}

    public record Earthwork(int cut, int fill, int supports, int graded, int logs, int approaches, int trees, int leaves, int banks, int steepBefore, int steepAfter) {}

    public static Earthwork place(ServerLevel level, String site, BlockPos origin) {
        if (level.dimension() != Level.OVERWORLD || !site.matches("[a-z0-9_]+")) {
            throw new IllegalArgumentException("Expected an overworld site");
        }
        var manager = level.getStructureManager();
        var structure = manager.get(ResourceLocation.fromNamespaceAndPath("destiny2mod", "overworld/" + site)).orElseThrow();
        var trails = manager.get(ResourceLocation.fromNamespaceAndPath("destiny2mod", "overworld_trails/" + site)).orElseThrow();
        if (structure.getSize().getX() != trails.getSize().getX() || structure.getSize().getZ() != trails.getSize().getZ()) {
            throw new IllegalArgumentException("Trail dimensions differ from " + site);
        }
        var settings = new StructurePlaceSettings().setIgnoreEntities(true);
        var terrain = new Terrain(level, origin.getY(), site.startsWith("cabal_"), site.startsWith("vex_"));
        for (var info : trails.filterBlocks(origin, settings, Blocks.STONE)) terrain.paths.add(info.pos());
        for (var info : trails.filterBlocks(origin, settings, Blocks.STONE_STAIRS)) {
            terrain.paths.add(info.pos());
            terrain.exits.put(info.pos(), info.state().getValue(StairBlock.FACING));
        }
        try {
            if (!structure.placeInWorld(level, origin, origin, settings.addProcessor(terrain), level.random, Block.UPDATE_CLIENTS)) {
                throw new IllegalStateException("Could not place " + site);
            }
        } catch (RuntimeException | Error failure) {
            terrain.rollback(failure);
            throw failure;
        }
        return new Earthwork(terrain.cut, terrain.fill, terrain.supports, terrain.graded, terrain.wood.logs, terrain.exits.size(),
                terrain.wood.trees, terrain.wood.leaves, terrain.banks.size(), terrain.before, terrain.after);
    }

    // One placement only. Every map is keyed by the world column at deck height.
    private static final class Terrain extends StructureProcessor {
        final ServerLevel level;
        final int deck;
        final boolean industrial;
        final Block foot, pavement;
        final Map<BlockPos, Integer> ground = new HashMap<>();
        final Set<BlockPos> paths = new HashSet<>();
        final Map<BlockPos, Direction> exits = new HashMap<>();
        final SiteVegetation wood;
        final Map<BlockPos,Integer> floor = new HashMap<>();
        final Map<BlockPos,BlockState> steps = new HashMap<>();
        final Map<BlockPos,Integer> banks = new HashMap<>();
        final Set<BlockPos> ramps = new HashSet<>();
        int cut, fill, supports, graded, before, after;

        Terrain(ServerLevel level, int deck, boolean industrial, boolean garden) {
            this.level = level;
            wood = new SiteVegetation(level);
            this.deck = deck;
            this.industrial = industrial;
            foot = industrial ? Blocks.POLISHED_DEEPSLATE : garden ? Blocks.MOSSY_STONE_BRICKS : Blocks.TUFF;
            pavement = industrial ? Blocks.POLISHED_ANDESITE : garden ? Blocks.MOSS_BLOCK : Blocks.COARSE_DIRT;
        }

        @Override
        protected StructureProcessorType<?> getType() {
            throw new UnsupportedOperationException("Placement-local processor, never serialized");
        }

        int surface(BlockPos p) {
            return ground.computeIfAbsent(p, key -> {
                int x = key.getX(), z = key.getZ();
                var chunk = loaded(key);
                int y = chunk.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, x & 15, z & 15);
                while (y > level.getMinBuildHeight()) {
                    var b = level.getBlockState(key.atY(y));
                    if (!b.getFluidState().isEmpty() || b.isSolid() && !b.is(BlockTags.LOGS)
                            && !b.is(BlockTags.LEAVES) && !b.is(Blocks.CACTUS) && !b.is(Blocks.MUSHROOM_STEM)
                            && !b.is(Blocks.RED_MUSHROOM_BLOCK) && !b.is(Blocks.BROWN_MUSHROOM_BLOCK)) break;
                    y--;
                }
                return y;
            });
        }

        private final java.util.LinkedHashMap<BlockPos,net.neoforged.neoforge.common.util.BlockSnapshot> beforeWrite =
                new java.util.LinkedHashMap<>();

        void remember(BlockPos p) {
            beforeWrite.computeIfAbsent(p.immutable(), key ->
                    net.neoforged.neoforge.common.util.BlockSnapshot.create(level.dimension(),level,key,Block.UPDATE_CLIENTS));
        }

        void rollback(Throwable failure) {
            boolean restoring=level.restoringBlockSnapshots;
            level.restoringBlockSnapshots=true;
            try {
                for(var snapshot:beforeWrite.reversed().values()) {
                    try {
                        if(!snapshot.restore()) snapshot.restoreBlockEntity(level,snapshot.getPos());
                    } catch(RuntimeException ex) { failure.addSuppressed(ex); }
                }
            } finally {
                level.restoringBlockSnapshots=restoring;
            }
        }

        void put(BlockPos p, BlockState state) {
            if(level.getBlockState(p)==state)return;
            remember(p);
            if(!level.setBlock(p,state,Block.UPDATE_CLIENTS))
                throw new IllegalStateException("Could not shape terrain at "+p);
        }

        // Leave intact ground under raised decks. Beams span between piers, with
        // a continuous edge girder wherever the deck meets air.
        void fit(BlockPos p, int target, boolean bridge, boolean edge, boolean walk, int headroom) {
            int natural = surface(p);
            int delta = target - natural;
            int limit = Math.min(top(p), Math.max(natural, target + headroom));
            for (int y = target + 1; y <= limit; y++) {
                var pos = p.atY(y);
                var state = level.getBlockState(pos);
                if (!state.isAir() && !state.is(BlockTags.LEAVES) && !state.is(BlockTags.LOGS))
                    put(pos, Blocks.AIR.defaultBlockState());
            }
            if (delta != 0) graded++;
            if (delta < 0) cut -= delta;
            boolean span = bridge && delta > 1;
            int x = p.getX(), z = p.getZ();
            boolean pier = Math.floorMod(x, 6) < 2 && Math.floorMod(z, 6) < 2;
            boolean beam = x % 6 == 0 || z % 6 == 0;
            for (int y = target - 1; y > natural; y--) {
                if (span && !pier && !(y == target - 1 && (edge || beam))) break;
                put(p.atY(y), foot.defaultBlockState());
                supports++;
            }
            if (delta > 0) fill += span ? 1 : delta;
            if (delta != 0 || !level.getBlockState(p.atY(target)).isSolid()) {
                put(p.atY(target), (walk ? pavement : foot).defaultBlockState());
            }
        }

        // Narrow 3-wide tie-ins. All three cells share a cross-section, each
        // change in height has stairs facing the higher end of the path.
        void approach(BlockPos p, Direction out) {
            var across = out.getClockWise();
            int length = 4;
            while (length < 16 && Math.abs(surface(p.relative(out, length)) - deck) > length - 2) length++;
            int end = surface(p.relative(out, length));
            if(Math.abs(end-deck)>length-1)throw new IllegalStateException("Unreachable approach at "+p);
            int prev = deck;
            for (int i = 1; i <= length; i++) {
                int height = deck + Math.round((float)(end - deck) * (i - 1) / (length - 1));
                int next = deck + Math.round((float)(end - deck) * i / (length - 1));
                var stair = height < prev ? out.getOpposite() : i < length && next > height ? out : null;
                for (int j = -1; j <= 1; j++) {
                    var cell = p.relative(out, i).relative(across, j);
                    floor.put(cell, height);
                    ramps.add(cell);
                    if (stair != null) {
                        steps.put(cell.atY(height + 1), Blocks.ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, stair));
                    }
                }
                prev = height;
            }
        }

        private net.minecraft.world.level.chunk.LevelChunk loaded(BlockPos p) {
            var chunk=level.getChunkSource().getChunkNow(p.getX()>>4,p.getZ()>>4);
            if(chunk==null)throw new IllegalStateException("Unloaded survey column "+p);
            return chunk;
        }

        int top(BlockPos p) {
            return loaded(p).getHeight(Types.WORLD_SURFACE, p.getX() & 15, p.getZ() & 15);
        }

        // A hard edge inside a real cut needs a bank. Relax only steep contacts;
        // never raise the valley under a bridge, move rooted neighbours or dam water.
        void planBanks() {
            var frontier = new HashSet<>(floor.keySet());
            for (int ring=1; ring<=6 && !frontier.isEmpty(); ring++) {
                var next = new HashMap<BlockPos,Integer>();
                for (var p : frontier) {
                    int grade = floor.containsKey(p) ? floor.get(p) : banks.get(p);
                    if (ring==1 && grade==surface(p) && !paths.contains(p) && !ramps.contains(p)) continue;
                    for (var dir : Direction.Plane.HORIZONTAL) {
                        var q = p.relative(dir);
                        if (floor.containsKey(q) || banks.containsKey(q)) continue;
                        int raw = surface(q);
                        int difference = raw - grade;
                        if (Math.abs(difference)<2) continue;
                        if (difference<0 && (industrial && !ramps.contains(p) || difference < -5)) continue;
                        // Stagger the toe of a long bank, then rise one block per step.
                        int stride = ring==1 && Math.floorMod(q.getX()*3+q.getZ()*5,11)<3 ? 0 : 1;
                        int proposed = grade + Integer.signum(difference)*stride;
                        var soil = level.getBlockState(q.atY(raw));
                        if (!soil.getFluidState().isEmpty() || !soil.isSolid() ||
                                level.getBlockState(q.atY(raw+1)).is(BlockTags.LOGS)) continue;
                        if (proposed>raw && !level.getBlockState(q.atY(proposed)).getFluidState().isEmpty()) continue;
                        if (difference>0 && !level.getBlockState(q.atY(proposed)).isSolid()) continue;
                        next.merge(q,proposed,(a,b)->Math.abs(raw-a)>Math.abs(raw-b) ? a : b);
                    }
                }
                banks.putAll(next);
                frontier=new HashSet<>(next.keySet());
            }
            // Count exposed floor-to-soil transitions, excluding open spans over valleys.
            for (var p : floor.keySet()) for (var dir : Direction.Plane.HORIZONTAL) {
                var q = p.relative(dir);
                if (floor.containsKey(q)) continue;
                int y = floor.get(p);
                int raw = surface(q);
                if (industrial && !ramps.contains(p) && raw<y) continue;
                if (Math.abs(raw-y)>1) before++;
                if (Math.abs(banks.getOrDefault(q,raw)-y)>1) after++;
            }
        }

        void shapeBank(BlockPos p, int height) {
            int raw = surface(p);
            var old = level.getBlockState(p.atY(raw));
            boolean sand = old.is(Blocks.SAND) || old.is(Blocks.SANDSTONE);
            boolean turf = old.is(BlockTags.DIRT) || old.is(Blocks.GRASS_BLOCK);
            BlockState surface = sand ? Blocks.SAND.defaultBlockState() :
                    turf ? Blocks.GRASS_BLOCK.defaultBlockState() : old;
            var under = sand ? Blocks.SANDSTONE : turf ? Blocks.DIRT : Blocks.STONE;
            for (int h=raw+1; h<height; h++) put(p.atY(h),under.defaultBlockState());
            for (int h=height+1; h<=raw; h++) put(p.atY(h),Blocks.AIR.defaultBlockState());
            for (int h=Math.max(raw,height)+1; h<=Math.max(raw,height)+2; h++) {
                var pos = p.atY(h);
                var s = level.getBlockState(pos);
                if (s.isAir() || s.is(BlockTags.LOGS) || s.is(BlockTags.LEAVES) || !s.getFluidState().isEmpty()) break;
                if (s.is(Blocks.SHORT_GRASS) || s.is(Blocks.TALL_GRASS) || s.is(BlockTags.FLOWERS)
                        || s.is(Blocks.FERN) || s.is(Blocks.SNOW) || s.is(Blocks.DEAD_BUSH)) put(pos,Blocks.AIR.defaultBlockState());
            }
            if (height>raw && turf) put(p.atY(raw),under.defaultBlockState());
            put(p.atY(height),surface);
            graded++;
            fill+=Math.max(0,height-raw);
            cut+=Math.max(0,raw-height);
        }

        @Override
        public List<StructureBlockInfo> finalizeProcessing(ServerLevelAccessor accessor, BlockPos offset, BlockPos pivot,
                List<StructureBlockInfo> original, List<StructureBlockInfo> placed, StructurePlaceSettings settings) {
            var rigid = new HashSet<>(paths);
            var clearance = new HashMap<BlockPos,Integer>();
            for (var info : placed) {
                var p = info.pos().atY(deck);
                int height = info.pos().getY() - deck;
                if (height == 1 || industrial && height == 0) rigid.add(p);
                clearance.merge(p, height, Math::max);
            }
            rigid.forEach(p -> floor.put(p,deck));
            exits.forEach(this::approach);
            clearance.keySet().forEach(this::surface);
            floor.keySet().forEach(this::surface);
            planBanks();

            // Survey the actual contact envelope. A high floating platform must
            // not create a rectangular hole in a crown far below its underside.
            var headroom = new HashMap<BlockPos,Integer>();
            for (var p : floor.keySet()) {
                int height = floor.get(p);
                int h = paths.contains(p) ? 10 : ramps.contains(p) ? 5 : 3;
                if (industrial) h = Math.max(h, clearance.getOrDefault(p,0));
                headroom.put(p,h);
                int ceiling = Math.min(top(p), Math.max(surface(p)+1,height+h));
                for (int y=Math.min(height,surface(p))+1; y<=ceiling; y++) wood.intersect(p.atY(y));
            }
            for (var e : banks.entrySet()) {
                var p = e.getKey();
                for (int y=surface(p)+1; y<=e.getValue(); y++) wood.intersect(p.atY(y));
            }
            for (var info : placed) {
                if (info.pos().getY()>deck) wood.intersect(info.pos());
            }
            wood.clear(this::put);
            banks.forEach(this::shapeBank);
            for (var p : floor.keySet()) {
                boolean edge = !floor.containsKey(p.east()) || !floor.containsKey(p.west())
                        || !floor.containsKey(p.north()) || !floor.containsKey(p.south());
                fit(p, floor.get(p), industrial && !ramps.contains(p), edge,
                        paths.contains(p) || ramps.contains(p), headroom.get(p));
            }
            steps.forEach(this::put);
            var result = new ArrayList<StructureBlockInfo>(placed.size());
            for (var info : placed) {
                var p = info.pos();
                if (p.getY() == deck && !rigid.contains(p)) {
                    var where = p.atY(banks.getOrDefault(p,surface(p)));
                    if (!level.getBlockState(where).getFluidState().isEmpty()
                            || level.getBlockState(where.above()).is(BlockTags.LOGS)) continue;
                    result.add(new StructureBlockInfo(where, info.state(), info.nbt()));
                } else result.add(info);
            }
            for(var info:result)remember(info.pos());
            return result;
        }
    }
}
