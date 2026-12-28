package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.world.vex.*;
import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelHeightAccessor;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class PatrolBlueprintTests {
    @GameTest(template="empty",timeoutTicks=600)
    public static void rotations(GameTestHelper test) {
        var reg=test.getLevel().registryAccess();
        var biomes=reg.registryOrThrow(Registries.BIOME);
        var dim=LevelHeightAccessor.create(-64,384);
        var pos=new BlockPos.MutableBlockPos();
        var rock=net.minecraft.world.level.block.Blocks.STONE.defaultBlockState();
        int all=0, ch=0, cf=0, no=0, pl=0, plans=0, chunks=0;
        for(int i=CabalSite.FIRST_PATROL;i<CabalSite.sites.length;i++) for(int t=0;t<4;t++) {
            var site=CabalSite.sites[i];
            var p=new CabalSitePiece.Plan(i,-8,80,24,t,456111L+i*55+t);
            var box=p.bounds();
            if(!new CabalSitePiece.Plan(p.pack()).equals(p)) throw new AssertionError("pack");
            int previousChests=ch;
            int cells=0, expected=0, mask=0;
            for(var row:site.grid)for(var c:row)if(c!=null)expected+=c.levels().length;
            for(int cx=box.minX()>>4;cx<=box.maxX()>>4;cx++)for(int cz=box.minZ()>>4;cz<=box.maxZ()>>4;cz++){
                var cp=new ChunkPos(cx,cz);
                var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,dim,biomes,null);
                for(int x=cx*16;x<cx*16+16;x++)for(int z=cz*16;z<cz*16+16;z++) {
                    int h=80+Math.floorDiv(x,9)-Math.floorDiv(z,11);
                    for(int y=h-4;y<h;y++)chunk.setBlockState(pos.set(x,y,z),rock,false);
                }
                Heightmap.primeHeightmaps(chunk,EnumSet.of(Heightmap.Types.WORLD_SURFACE));
                chunk.setData(QuarryFinish.PATROL,p.pack());
                CabalSitePiece.finish(chunk);
                if(chunk.hasData(QuarryFinish.PATROL))throw new AssertionError("pending");
                chunks++;
                for(int x=cx*16;x<cx*16+16;x++)for(int z=cz*16;z<cz*16+16;z++) {
                    var c=p.column(x,z);
                    if(c==null)continue;
                    if(c.fringe()==0 && (c.levels().length==0 || c.levels()[0]>c.h())) {
                        pos.set(x,p.y()+c.h()-1,z);
                        if(chunk.getBlockState(pos).isAir() || !chunk.getBlockState(pos.above()).isAir())
                            throw new AssertionError("terrain "+site.id+" at "+pos);
                    }
                    for(int j=0;j<c.levels().length;j++) {
                        pos.set(x,80+c.levels()[j],z);
                        var s=site.palette[t][c.states()[j]];
                        if(chunk.getBlockState(pos)!=s || !box.isInside(pos))throw new AssertionError(site.id+" "+pos+" expected="+s+" got="+chunk.getBlockState(pos));
                        cells++;
                        if(s.is(com.atlanticpho.destiny2mod.world.plasma.VexPlasma.BLOCK.get())) {
                            if(!s.getFluidState().isSource())throw new AssertionError("fluid");
                            pl++;
                        }
                        if(!s.hasBlockEntity())continue;
                        var be=chunk.getBlockEntity(pos);
                        if(be==null)throw new AssertionError("missing BE "+pos+" "+s);
                        var nbt=be.saveWithoutMetadata(reg);
                        if(be instanceof net.minecraft.world.level.block.entity.ChestBlockEntity chest) {
                            if(chest.getLootTable()==null || !chest.getLootTable().location().getPath().startsWith("chests/patrol_"))throw new AssertionError("loot "+site.id);
                            if(test.getLevel().getServer().reloadableRegistries().getLootTable(chest.getLootTable())==net.minecraft.world.level.storage.loot.LootTable.EMPTY)throw new AssertionError("missing loot "+site.id);
                            if(!chunk.getBlockState(pos.above()).isAir() || chunk.getBlockState(pos.below()).isAir())throw new AssertionError("blocked "+site.id);
                            ch++;
                        }
                        if(be instanceof VexNodeBlockEntity n) {
                            if(n.groupSize()!=site.nodes.size())throw new AssertionError("group "+site.id);
                            if(n.groupSize()==3&&!nbt.getUUID("Trio").equals(new UUID(p.salt(),BlockPos.asLong(p.x(),p.y(),p.z()))))throw new AssertionError("uuid "+site.id);
                            mask|=1<<n.ordinal();
                            no++;
                        }
                        if(be instanceof VexConfluxBlockEntity)cf++;
                    }
                }
            }
            if(cells!=expected || mask!=(1<<site.nodes.size())-1)throw new AssertionError(site.id+" "+cells+"/"+expected+" mask="+mask);
            if(i<CabalSite.START[13]&&ch-previousChests!=1+2*CabalSite.scale(i))throw new AssertionError("cache count "+site.id);
            all+=cells;plans++;
            if(t==0)System.out.println("[SITE] "+site.id+" "+cells+" radius="+site.radius+" y="+site.minY+".."+site.maxY);
        }
        System.out.println("[VERIFY] plans="+plans+" chunks="+chunks+" cells="+all+" chests="+ch+" nodes="+no+" conflux="+cf+" plasma="+pl);
        if(plans!=128 || ch!=232 || no!=28 || cf!=28 || pl!=3632 || all!=641544)
            throw new AssertionError("Unexpected patrol manifest totals");
        test.succeed();
    }

    @GameTest(template="empty")
    public static void devices(GameTestHelper test) {
        var level=test.getLevel();
        var shooter=net.neoforged.neoforge.common.util.FakePlayerFactory.getMinecraft(level);
        var pos=test.absolutePos(new BlockPos(1,1,1));
        level.setBlockAndUpdate(pos,VexDevices.CONFLUX.get().defaultBlockState());
        var device=(VexConfluxBlockEntity)level.getBlockEntity(pos);
        if(!device.setCharge(100) || !device.charged() || device.saveWithoutMetadata(level.registryAccess()).getInt("Charge")!=100)
            throw new AssertionError("Conflux failed to charge");
        var id=UUID.randomUUID();
        for(int i=0;i<3;i++) {
            level.setBlockAndUpdate(pos,VexDevices.NODE.get().defaultBlockState());
            var node=(VexNodeBlockEntity)level.getBlockEntity(pos);
            node.assignTrio(id,i);
            if(!VexNodeBlockEntity.tryHit(level,pos,shooter) || !level.isEmptyBlock(pos)
                    || VexNodeBlockEntity.tryHit(level,pos,shooter))throw new AssertionError("Node hit "+i);
        }
        test.succeed();
    }

    @GameTest(template="empty",timeoutTicks=600)
    public static void venueAnchors(GameTestHelper test){
        var biomes=test.getLevel().registryAccess().registryOrThrow(Registries.BIOME);
        var dim=LevelHeightAccessor.create(-64,384);
        int checked=0;
        var errors=new java.util.ArrayList<String>();
        for(int i=0;i<=CabalSite.sites.length;i++)for(int t=0;t<4;t++){
            var site=PatrolVenues.resolve(i,-8,80,24,t);
            var points=new java.util.ArrayList<>(java.util.List.of(site.beacon(),site.first(),site.second(),site.chest()));
            points.addAll(site.entrances());
            var centers=points.stream().map(ChunkPos::new).distinct().toList();
            int attached=0;
            for(var cp:centers){
                var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,dim,biomes,null);
                if(PatrolVenues.read(chunk)!=null)throw new AssertionError("unrelated terrain has a beacon");
                if(i<CabalSite.sites.length){
                    var pos=new BlockPos.MutableBlockPos();
                    for(int x=cp.getMinBlockX();x<=cp.getMaxBlockX();x++)for(int z=cp.getMinBlockZ();z<=cp.getMaxBlockZ();z++)
                        for(int y=65;y<80;y++)chunk.setBlockState(pos.set(x,y,z),net.minecraft.world.level.block.Blocks.STONE.defaultBlockState(),false);
                    Heightmap.primeHeightmaps(chunk,EnumSet.of(Heightmap.Types.WORLD_SURFACE));
                    chunk.setData(QuarryFinish.PATROL,new CabalSitePiece.Plan(i,-8,80,24,t,4201L).pack());
                    CabalSitePiece.finish(chunk);
                }else{
                    var mine=new QuarryPlan(-8,80,24,t,134,134);
                    for(var pos:points)if(cp.equals(new ChunkPos(pos)))MinePiece.restore(chunk,pos.mutable(),80,t,
                            mine.u(pos.getX(),pos.getZ()),mine.v(pos.getX(),pos.getZ()));
                    PatrolVenues.bind(chunk,i,-8,80,24,t);
                }
                var actual=PatrolVenues.read(chunk);
                if(actual!=null){
                    attached++;
                    if(!actual.equals(site))throw new AssertionError("incorrect binding "+actual);
                }
                for(var point:points)if(new ChunkPos(point).equals(cp)){
                    var floor=chunk.getBlockState(point.below());
                    var s=chunk.getBlockState(point);
                    var above=chunk.getBlockState(point.above());
                    if(floor.hasBlockEntity()||!floor.isFaceSturdy(chunk,point.below(),net.minecraft.core.Direction.UP)
                            ||!floor.getFluidState().isEmpty()||!s.isAir()||!above.isAir()
                            ||site.entrances().contains(point)&&!chunk.getBlockState(point.above(2)).isAir())
                        errors.add(site.variant()+"/"+t+"#"+points.indexOf(point)+" "+point+" "+floor+" "+s+" "+above);
                    checked++;
                }
            }
            if(attached!=1)throw new AssertionError("binding count "+site.variant()+" "+attached);
        }
        if(!errors.isEmpty())throw new AssertionError(errors.toString());
        System.out.println("[PatrolVenues] 47 layouts x 4 rotations; "+checked+" supported points");
        test.succeed();
    }

    @GameTest(template="empty")
    public static void promotionAndRevisit(GameTestHelper h){
        var l=h.getLevel();
        var site=PatrolVenues.resolve(0,108,80,204,1);
        var cp=new ChunkPos(site.beacon());
        var chunk=new ProtoChunk(cp,UpgradeData.EMPTY,l,l.registryAccess().registryOrThrow(Registries.BIOME),null);
        PatrolVenues.bind(chunk,0,108,80,204,1);
        var promoted=new LevelChunk(l,chunk,null);
        if(!site.equals(PatrolVenues.read(promoted)))throw new AssertionError("lost on promotion");
        var data=com.atlanticpho.destiny2mod.patrol.PatrolData.get(l);
        int before=data.sites.size();
        for(boolean fresh:new boolean[]{true,false}){
            com.atlanticpho.destiny2mod.patrol.PatrolService.chunk(new net.neoforged.neoforge.event.level.ChunkEvent.Load(promoted,fresh));
            if(data.sites.size()!=before+1||!site.equals(data.sites.get(site.id())))throw new AssertionError("site load");
            com.atlanticpho.destiny2mod.patrol.PatrolService.unload(new net.neoforged.neoforge.event.level.ChunkEvent.Unload(promoted));
        }
        data.sites.remove(site.id());h.succeed();
    }
}
