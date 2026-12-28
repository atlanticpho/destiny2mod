package com.atlanticpho.destiny2mod.ghost;

import com.atlanticpho.destiny2mod.patrol.PatrolData;
import com.mojang.serialization.Codec;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.ChestBlock;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import java.util.*;
import java.util.function.Predicate;
import java.util.function.Supplier;
import static com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ATTACHMENT_TYPES;

/** Server-owned targets. No text overlay or synthetic HUD. No requests for missing chunks. */
@EventBusSubscriber(modid="destiny2mod")
public final class GhostDetectors {
    private GhostDetectors(){}
    public enum Kind { RESOURCE, CACHE }
    public record Target(BlockPos at,Kind kind,double distanceSquared){}
    private record Site(Kind kind,Predicate<ServerPlayer> available){}
    private static final class View {
        int plug;
        Object dimension;
        List<Target> targets=List.of();
    }
    // Register together with the other attachment types before the deferred register fires.
    public static void register(){}
    private static final Supplier<AttachmentType<LongOpenHashSet>> NATURAL=ATTACHMENT_TYPES.register("natural_ore_positions",
        ()->AttachmentType.<LongOpenHashSet>builder(()->new LongOpenHashSet())
            .serialize(Codec.LONG_STREAM.xmap(s->new LongOpenHashSet(s.toArray()),LongOpenHashSet::longStream)).build());
    private static final Supplier<AttachmentType<Map<BlockPos,Site>>> MAP=ATTACHMENT_TYPES.register("detector_sites",
        ()->AttachmentType.<Map<BlockPos,Site>>builder(()->new HashMap<>()).build());
    private static final Supplier<AttachmentType<View>> VIEW=ATTACHMENT_TYPES.register("detector_view",
        ()->AttachmentType.builder(View::new).build());

    @SubscribeEvent public static void generated(ChunkEvent.Load event){
        if(!event.isNewChunk() || !(event.getChunk() instanceof LevelChunk c) || !(c.getLevel() instanceof ServerLevel))return;
        // Record provenance once, before player changes. Never infer natural placement on old chunks.
        var ore=new LongOpenHashSet();
        c.findBlocks(s->s.is(Tags.Blocks.ORES),(pos,state)->ore.add(pos.asLong()));
        if(!ore.isEmpty())c.setData(NATURAL.get(),ore);
    }
    private static LevelChunk loaded(ServerLevel level,BlockPos pos){
        return level.getChunkSource().getChunkNow(pos.getX()>>4,pos.getZ()>>4);
    }
    static boolean consumeNatural(ServerLevel level,BlockPos pos){
        var c=loaded(level,pos);
        if(c==null)return false;
        var set=c.getExistingDataOrNull(NATURAL.get());
        if(set==null||!set.remove(pos.asLong()))return false;
        c.setUnsaved(true);
        return true;
    }
    private static void afterChange(ServerLevel level,BlockPos pos,net.neoforged.bus.api.ICancellableEvent event){
        var c=loaded(level,pos);
        if(c==null)return;
        var set=c.getExistingDataOrNull(NATURAL.get());
        long key=pos.asLong();
        if(set==null||!set.contains(key))return;
        var server=level.getServer();
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(),()->{
            if(!event.isCanceled()&&set.remove(key))c.setUnsaved(true);
        }));
    }
    @SubscribeEvent public static void placed(BlockEvent.EntityPlaceEvent event){
        if(event.getLevel() instanceof ServerLevel level){
            if(event instanceof BlockEvent.EntityMultiPlaceEvent multi){
                for(var entry:multi.getReplacedBlockSnapshots())afterChange(level,entry.getPos(),event);
            }else afterChange(level,event.getPos(),event);
        }
    }
    @SubscribeEvent public static void mined(BlockEvent.BreakEvent event){
        if(event.getLevel() instanceof ServerLevel level)afterChange(level,event.getPos(),event);
    }
    /** The owner registers its actual loaded site and supplies per-player loot and access rules. */
    public static void registerSite(LevelChunk chunk,BlockPos at,Kind kind,Predicate<ServerPlayer> available){
        if(!chunk.getPos().equals(new net.minecraft.world.level.ChunkPos(at)))throw new IllegalArgumentException("site chunk");
        chunk.getData(MAP.get()).put(at.immutable(),new Site(Objects.requireNonNull(kind),Objects.requireNonNull(available)));
    }
    public static void unregisterSite(LevelChunk chunk,BlockPos at){
        var sites=chunk.getExistingDataOrNull(MAP.get());if(sites!=null)sites.remove(at);
    }
    private static boolean exposed(ServerLevel level,BlockPos at){
        for(Direction d:Direction.values()){
            BlockPos other=at.relative(d);var chunk=loaded(level,other);
            if(chunk!=null && chunk.getBlockState(other).isAir())return true;
        }
        return false;
    }
    private static boolean allowed(ServerPlayer p,BlockPos at){
        var level=p.serverLevel();
        return level.getWorldBorder().isWithinBounds(at)&&level.mayInteract(p,at);
    }
    private static void include(Map<BlockPos,Target> result,ServerPlayer p,BlockPos key,BlockPos pos,Kind kind,int radius){
        double ds=pos.distToCenterSqr(p.position());
        if(ds>radius*radius||!allowed(p,pos))return;
        var old=result.get(key);
        if(old==null||ds<old.distanceSquared())result.put(key,new Target(pos.immutable(),kind,ds));
    }
    private static void caches(LevelChunk chunk,ServerPlayer p,int radius,Map<BlockPos,Target> result,Map<BlockPos,Site> sites){
        for(var entity:chunk.getBlockEntities().values()){
            if(!(entity instanceof RandomizableContainerBlockEntity box)||box.isRemoved()||box.getLootTable()==null)continue;
            var pos=box.getBlockPos();
            if(sites!=null&&sites.containsKey(pos))continue;
            var key=pos;
            var state=box.getBlockState();
            if(state.getBlock() instanceof ChestBlock && state.getValue(ChestBlock.TYPE)!=ChestType.SINGLE){
                BlockPos other=pos.relative(ChestBlock.getConnectedDirection(state));
                var second=loaded(p.serverLevel(),other);
                if(second==null||!allowed(p,other))continue;
                var paired=second.getExistingDataOrNull(MAP.get());
                if(paired!=null&&paired.containsKey(other))continue;
                if(other.compareTo(pos)<0)key=other;
            }
            include(result,p,key,pos,Kind.CACHE,radius);
        }
    }
    private static final Comparator<Target> ORDER=Comparator.comparingDouble(Target::distanceSquared).thenComparing(Target::at);
    private static void veins(Map<BlockPos,Target> ores,Map<BlockPos,Target> result){
        var pending=new ArrayDeque<BlockPos>();
        while(!ores.isEmpty()){
            var best=ores.remove(ores.keySet().iterator().next());
            pending.add(best.at());
            while(!pending.isEmpty()){
                var origin=pending.remove();
                for(var dir:Direction.values()){
                    var nearby=ores.remove(origin.relative(dir));
                    if(nearby==null)continue;
                    pending.add(nearby.at());
                    if(ORDER.compare(nearby,best)<0)best=nearby;
                }
            }
            result.put(best.at(),best);
        }
    }
    private static List<Target> scan(ServerPlayer p,GhostMods.Plug mod){
        boolean cache=mod.kind()!=GhostMods.Kind.RESOURCE,resource=mod.kind()!=GhostMods.Kind.CACHE;
        int radius=mod.amount(),cap=cache&&resource?2:3;
        var level=p.serverLevel();
        var boxes=new HashMap<BlockPos,Target>();var nodes=new HashMap<BlockPos,Target>();
        var exposed=new HashMap<net.minecraft.world.level.block.Block,Map<BlockPos,Target>>();
        var here=p.blockPosition();
        for(int x=(here.getX()-radius)>>4;x<=(here.getX()+radius)>>4;x++)
            for(int z=(here.getZ()-radius)>>4;z<=(here.getZ()+radius)>>4;z++){
                var chunk=level.getChunkSource().getChunkNow(x,z);
                if(chunk==null)continue;
                var sites=chunk.getExistingDataOrNull(MAP.get());
                if(cache)caches(chunk,p,radius,boxes,sites);
                if(sites!=null)sites.forEach((pos,site)->{
                    boolean box=site.kind()==Kind.CACHE;
                    if((box?cache:resource)&&pos.distToCenterSqr(p.position())<=radius*radius&&site.available().test(p))
                        include(box?boxes:nodes,p,pos,pos,site.kind(),radius);
                });
                if(!resource)continue;
                var ore=chunk.getExistingDataOrNull(NATURAL.get());if(ore==null)continue;
                var it=ore.iterator();
                while(it.hasNext()){
                    long packed=it.nextLong();
                    if(Math.abs(BlockPos.getY(packed)-here.getY())>radius)continue;
                    var pos=BlockPos.of(packed);
                    if(pos.distToCenterSqr(p.position())>radius*radius||sites!=null&&sites.containsKey(pos))continue;
                    var state=chunk.getBlockState(pos);
                    if(!state.is(Tags.Blocks.ORES)){it.remove();chunk.setUnsaved(true);continue;}
                    if(exposed(level,pos))include(exposed.computeIfAbsent(state.getBlock(),b->new HashMap<>()),p,pos,pos,Kind.RESOURCE,radius);
                }
            }
        for(var group:exposed.values())veins(group,nodes);
        if(cache&&level.dimension()==Level.OVERWORLD){
            var data=PatrolData.get(level);var task=data.tasks.get(p.getUUID());
            if(task!=null&&task.complete&&task.chestUntil>level.getGameTime()){
                var site=data.sites.get(task.site);
                if(site!=null&&loaded(level,site.chest())!=null)include(boxes,p,site.chest(),site.chest(),Kind.CACHE,radius);
            }
        }
        return java.util.stream.Stream.concat(boxes.values().stream().sorted(ORDER).limit(cap),
            nodes.values().stream().sorted(ORDER).limit(cap)).sorted(ORDER).toList();
    }
    public static void clear(ServerPlayer p){if(p.hasData(VIEW.get()))p.removeData(VIEW.get());}
    public static List<Target> targets(ServerPlayer p){
        var view=p.getExistingDataOrNull(VIEW.get());
        return view!=null&&p.isAlive()&&!p.isSpectator()&&view.dimension==p.level().dimension()
            &&view.plug==GhostMods.state(p).get(2)?view.targets:List.of();
    }
    @SubscribeEvent public static void tick(PlayerTickEvent.Post event){
        if(event.getEntity() instanceof ServerPlayer p)refresh(p,false);
    }
    public static void refresh(ServerPlayer p,boolean force){
        var mod=GhostMods.get(GhostMods.state(p).get(2));
        if(mod==null||mod.slot()!=2||!p.isAlive()||p.isSpectator()||GhostMods.sockets(p).size()<2){clear(p);return;}
        var view=p.getData(VIEW.get());
        if(force||p.tickCount%5==0||view.plug!=mod.key()||view.dimension!=p.level().dimension()){
            view.targets=scan(p,mod);view.dimension=p.level().dimension();view.plug=mod.key();
        }
    }
}
