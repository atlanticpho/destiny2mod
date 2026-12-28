package com.atlanticpho.destiny2mod.world.cabal;

import com.atlanticpho.destiny2mod.building.door.*;
import java.util.*;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import static net.minecraft.world.level.block.Blocks.*;

/** A short-lived, server-thread transaction. All survey, including bridges, precedes any writes. */
final class CabalPlan {
    final ServerLevel level;
    final Map<BlockPos,BlockState> blocks=new LinkedHashMap<>();
    final List<CabalModules.Port> doors=new ArrayList<>();
    final List<BlockPos> decks=new ArrayList<>();
    private final Map<Long,Integer> surface=new HashMap<>();
    private final Set<BlockPos> doorCells=new HashSet<>();

    CabalPlan(ServerLevel level) {
        this.level=level;
        if (level.dimension()!=Level.OVERWORLD || !level.getServer().isSameThread())
            throw new IllegalArgumentException("Overworld server thread required");
    }

    // First free Y. Never treat a tree, roof, fluid, or player build as a footing.
    int ground(BlockPos p) {
        return surface.computeIfAbsent(BlockPos.asLong(p.getX(),0,p.getZ()),key->{
            require(level.hasChunkAt(p) && level.getWorldBorder().isWithinBounds(p),p,"未加载或越界");
            int y=level.getHeight(Heightmap.Types.WORLD_SURFACE,p.getX(),p.getZ());
            while (y>level.getMinBuildHeight() && foliage(level.getBlockState(p.atY(y-1)))) y--;
            BlockState s=level.getBlockState(p.atY(y-1));
            if(!(s.is(GRASS_BLOCK)||s.is(DIRT)||s.is(COARSE_DIRT)||s.is(PODZOL)||s.is(STONE)
                    ||s.is(GRAVEL)||s.is(SAND)||s.is(RED_SAND)||s.is(ANDESITE)||s.is(GRANITE)
                    ||s.is(DIORITE)||s.is(TERRACOTTA)||s.is(CALCITE)||s.is(MYCELIUM)))
                throw new IllegalArgumentException("地表不可用 "+s.getBlock()+" @ "+p.atY(y-1).toShortString());
            return y;
        });
    }
    static boolean foliage(BlockState s) {
        return s.is(SHORT_GRASS)||s.is(TALL_GRASS)||s.is(FERN)||s.is(LARGE_FERN)||s.is(SNOW)
            ||s.is(net.minecraft.tags.BlockTags.SMALL_FLOWERS);
    }

    BlockPos lot(BlockPos center,int w,int d,int height) {
        int low=Integer.MAX_VALUE, high=Integer.MIN_VALUE;
        for(int i=-w;i<=w;i++) for(int j=-d;j<=d;j++){
            int y=ground(center.offset(i,0,j));
            low=Math.min(low,y);
            high=Math.max(high,y);
        }
        require(high-low<=4 && high+height<level.getMaxBuildHeight(),center,"坡度或高度超限");
        BlockPos base=center.atY(high);
        decks.add(base);
        return base;
    }

    static void require(boolean ok,BlockPos p,String reason) {
        if(!ok) throw new IllegalArgumentException(reason+" @ "+p.toShortString());
    }

    void apply(){
        for(var port:doors) {
            var root=port.root();
            var kind=port.type();
            var right=port.face().getCounterClockWise();
            require(blocks.containsKey(root.below()) && blocks.get(root.below()).isFaceSturdy(level,root.below(),Direction.UP),root,"门槛缺失");
            for(int x=-kind.width/2;x<=kind.width/2;x++) for(int y=0;y<kind.height;y++) if(kind.cell(x,y)){
                var p=root.relative(right,x).above(y);
                require(!blocks.containsKey(p) && doorCells.add(p),p,"门洞冲突");
            }
        }
        var changes=new LinkedHashMap<BlockPos,BlockState>();
        for(var p:blocks.keySet()) preflight(p,changes);
        for(var p:doorCells) preflight(p,changes);
        // Each door checks its entire plane, including a living entity straddling its frame.
        for(var port:doors) {
            var a=port.root().relative(port.face().getCounterClockWise(),port.type().width/2);
            var b=port.root().relative(port.face().getClockWise(),port.type().width/2).above(port.type().height-1);
            require(level.getEntitiesOfClass(LivingEntity.class,AABB.encapsulatingFullBlocks(a,b),
                    e->e.isAlive()&&!e.isSpectator()).isEmpty(),port.root(),"门区被占用");
        }
        for(var p:level.getEntitiesOfClass(LivingEntity.class,bounds(),e->e.isAlive()&&!e.isSpectator())) {
            var box=p.getBoundingBox();
            for(var pos:BlockPos.betweenClosed(BlockPos.containing(box.minX,box.minY,box.minZ),
                    BlockPos.containing(box.maxX,box.maxY,box.maxZ)))
                require(!blocks.containsKey(pos),pos,"实体占用");
        }
        try {
            for(var e:changes.entrySet()) {
                BlockState state=blocks.getOrDefault(e.getKey(),AIR.defaultBlockState());
                // Replacing the lower half of tall grass may already have cleared the upper cell.
                if(level.getBlockState(e.getKey())!=state)
                    require(level.setBlock(e.getKey(),state,Block.UPDATE_CLIENTS),e.getKey(),"写入失败");
            }
            for(var port:doors)
                require(DoorKit.installInStructure(level,port.root(),port.face(),port.type()),port.root(),"门组安装失败");
        } catch(RuntimeException failure) {
            for(var port:doors) if(level.getBlockEntity(port.root()) instanceof DoorController) level.removeBlock(port.root(),false);
            changes.forEach((p,s)->level.setBlock(p,s,Block.UPDATE_CLIENTS));
            throw failure;
        }
    }
    private AABB bounds(){
        var first=decks.getFirst();
        int x0=first.getX(),y0=first.getY(),z0=first.getZ(),x1=x0,y1=y0,z1=z0;
        for(var p:blocks.keySet()){
            x0=Math.min(x0,p.getX());y0=Math.min(y0,p.getY());z0=Math.min(z0,p.getZ());
            x1=Math.max(x1,p.getX());y1=Math.max(y1,p.getY());z1=Math.max(z1,p.getZ());
        }
        return new AABB(x0,y0,z0,x1+1.,y1+1.,z1+1.);
    }
    private void preflight(BlockPos p,Map<BlockPos,BlockState> changes){
        require(level.isInWorldBounds(p)&&level.hasChunkAt(p)&&level.getWorldBorder().isWithinBounds(p),p,"越界");
        var s=level.getBlockState(p);
        if(!s.isAir()&&!foliage(s))throw new IllegalArgumentException("不可覆盖 "+s.getBlock()+" @ "+p.toShortString());
        changes.put(p,s);
        if((s.is(TALL_GRASS)||s.is(LARGE_FERN)) && level.getBlockState(p.above()).is(s.getBlock()))
            changes.putIfAbsent(p.above(),level.getBlockState(p.above()));
    }
}
