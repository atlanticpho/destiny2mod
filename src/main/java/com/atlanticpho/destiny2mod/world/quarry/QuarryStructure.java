package com.atlanticpho.destiny2mod.world.quarry;

import com.mojang.serialization.MapCodec;
import java.util.*;
import java.util.function.Supplier;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.core.*;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.*;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class QuarryStructure extends Structure {
    private static final String ID="destiny2mod", NAME="cabal_quarry";
    private static final DeferredRegister<StructureType<?>> TYPES=DeferredRegister.create(Registries.STRUCTURE_TYPE,ID);
    private static final DeferredRegister<StructurePieceType> PIECES=DeferredRegister.create(Registries.STRUCTURE_PIECE,ID);
    private static final DeferredRegister<StructurePlacementType<?>> PLACEMENTS=DeferredRegister.create(Registries.STRUCTURE_PLACEMENT,ID);
    private static final MapCodec<QuarryStructure> CODEC=simpleCodec(QuarryStructure::new);
    private static final MapCodec<Placement> PLACEMENT_CODEC=MapCodec.unit(Placement::new);
    private static final Supplier<StructureType<QuarryStructure>> TYPE=TYPES.register(NAME,()->()->CODEC);
    static final Supplier<StructurePieceType> PIECE=PIECES.register(NAME,()->QuarryPiece::new);
    private static final Supplier<StructurePlacementType<Placement>> PLACEMENT=PLACEMENTS.register(NAME,()->()->PLACEMENT_CODEC);
    private static final TagKey<Biome> PREFERRED=TagKey.create(Registries.BIOME,ResourceLocation.fromNamespaceAndPath(ID,"quarry_preferred"));
    private static final TagKey<Biome> EXCLUDED=TagKey.create(Registries.BIOME,ResourceLocation.fromNamespaceAndPath(ID,"quarry_excluded"));
    static final Supplier<StructurePieceType> MINE_PIECE=PIECES.register("cabal_quarry_v11",()->MinePiece::new);
    static final Supplier<StructureType<CabalSiteStructure>> SITE=TYPES.register("cabal_site",()->()->CabalSiteStructure.CODEC);
    static final Supplier<StructureType<CabalSiteStructure>> PATROL=TYPES.register("patrol_site",()->()->CabalSiteStructure.PATROL_CODEC);
    static final Supplier<StructurePieceType> SITE_PIECE=PIECES.register("cabal_site",()->CabalSitePiece::new);
    static MineData mine;
    static QuarryData data;
    static BlockState[][] palette;

    public static void register(IEventBus bus) {
        TYPES.register(bus);
        PIECES.register(bus);
        PLACEMENTS.register(bus);
        QuarryRing.register(bus);
        bus.addListener(QuarryStructure::setup);
    }
    private static void setup(FMLCommonSetupEvent event) {
        event.enqueueWork(()->{
            try {
                mine=new MineData();
                data=new QuarryData();
                palette=new BlockState[4][data.palette.length];
                for(int i=0;i<data.palette.length;i++) {
                    var state=BlockStateParser.parseForBlock(BuiltInRegistries.BLOCK.asLookup(),data.palette[i],false).blockState();
                    for(var rot:Rotation.values()) palette[rot.ordinal()][i]=state.rotate(rot);
                }
                QuarryRing.prepare();
                CabalSite.prepare();
                PatrolVenues.prepare();
                MineSector.prepare();
                for (var site:QuarryRing.sites) for (var point:site.path())
                    data.protectFlight(site.x()+(int)Math.round(point.x),site.z()+(int)Math.round(point.z));
            } catch(Exception e) { throw new IllegalStateException("Invalid static quarry blueprint",e); }
        });
    }
    private QuarryStructure(StructureSettings settings) { super(settings); }
    @Override public StructureType<?> type() { return TYPE.get(); }

    // Vanilla references only scan eight chunks. The four quadrants own disjoint chunks.
    private static final class Placement extends StructurePlacement {
        Placement() { super(Vec3i.ZERO,FrequencyReductionMethod.DEFAULT,1f,QuarryPlan.SALT,Optional.empty()); }
        @Override public StructurePlacementType<?> type() { return PLACEMENT.get(); }
        @Override protected boolean isPlacementChunk(ChunkGeneratorStructureState state,int x,int z) {
            int rx=Math.floorDiv(x,QuarryPlan.REGION),rz=Math.floorDiv(z,QuarryPlan.REGION);
            int[] centers=QuarryPlan.candidates(state.getLevelSeed(),rx,rz);
            for(int i=0;i<8;i+=2) {
                int a=Math.abs(x-centers[i]), b=Math.abs(z-centers[i+1]);
                if (a==5 && b==5) return true;
            }
            return false;
        }
    }
    @Override protected Optional<GenerationStub> findGenerationPoint(GenerationContext c) {
        if (!(c.chunkGenerator() instanceof NoiseBasedChunkGenerator gen) || !gen.stable(NoiseGeneratorSettings.OVERWORLD))
            return Optional.empty();
        var cp=c.chunkPos();
        int rx=Math.floorDiv(cp.x,QuarryPlan.REGION), rz=Math.floorDiv(cp.z,QuarryPlan.REGION);
        var samples=new QuarryHeights.Samples(gen.generatorSettings().value(),c.randomState());
        var plan=MinePlan.choose(c.seed(),rx,rz,samples,(x,z,h)->{
            var b=c.biomeSource().getNoiseBiome(x>>2,h>>2,z>>2,c.randomState().sampler());
            return b.is(EXCLUDED)?-1:b.is(PREFERRED)?1:0;
        },mine,c.heightAccessor().getMinBuildHeight(),c.heightAccessor().getMaxBuildHeight(),new MineConflicts(c)::intersects);
        if(plan.isEmpty()) return Optional.empty();
        var p=plan.get();
        int dx=cp.x-(p.x()>>4), dz=cp.z-(p.z()>>4);
        if (Math.abs(dx)!=5 || Math.abs(dz)!=5) return Optional.empty();
        return Optional.of(new GenerationStub(new BlockPos(p.x(),p.y()+54,p.z()),builder->builder.addPiece(new MinePiece(p,dx<0,dz<0))));
    }
}
