package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.enemy.cabal.CabalDeploymentTests;
import net.minecraft.core.BlockPos;
import java.util.HashSet;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class CabalPostTests {
    @GameTest(template="empty",batch="cabal_sites",timeoutTicks=1200)
    public static void templates(GameTestHelper h){
        var l=h.getLevel();var base=h.absolutePos(new BlockPos(-310,0,0));
        // Terrain can be present before a chunk starts tracking new entities.
        // Preload only in this test and let the server publish its entity sections before placing troops.
        var forced=new HashSet<net.minecraft.world.level.ChunkPos>();
        for(int turn=0;turn<4;turn++){
            int x0=(base.getX()-turn*192)>>4,z0=base.getZ()>>4;
            for(int x=-4;x<=4;x++)for(int z=-4;z<=4;z++){
                var cp=new net.minecraft.world.level.ChunkPos(x0+x,z0+z);
                if(l.setChunkForced(cp.x,cp.z,true))forced.add(cp);
            }
            for(int x=-6;x<=6;x++)for(int z=-6;z<=6;z++)l.getChunk(x0+x,z0+z);
        }
        h.startSequence().thenWaitUntil(()->{
            for(var cp:forced)h.assertTrue(l.isPositionEntityTicking(cp.getMiddleBlockPosition(64)),"wait for tracking "+cp);
        }).thenExecute(()->check(h,base,forced)).thenSucceed();
    }
    private static void check(GameTestHelper h,BlockPos base,HashSet<net.minecraft.world.level.ChunkPos> forced){
        var l=h.getLevel();
        var rule=l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
        boolean saved=rule.get();rule.set(true,l.getServer());
        var errors=new java.util.ArrayList<String>();
        try{
            for(int turn=0;turn<4;turn++)for(int i=0;i<CabalSite.FIRST_PATROL;i++){
                int y=-33+i*21;
                var p=new CabalSitePiece.Plan(i,base.getX()-turn*192,y,base.getZ(),turn,18316);
                var b=p.bounds();
                int boxes=0;
                CabalPosts plan=null;
                for(int cx=b.minX()>>4;cx<=b.maxX()>>4;cx++)for(int cz=b.minZ()>>4;cz<=b.maxZ()>>4;cz++){
                    var chunk=l.getChunk(cx,cz);
                    for(int x=cx*16;x<cx*16+16;x++)for(int z=cz*16;z<cz*16+16;z++){
                        for(int d=1;d<=3;d++)chunk.setBlockState(new BlockPos(x,y-d,z),Blocks.STONE.defaultBlockState(),false);
                    }
                    chunk.removeData(QuarryFinish.VENUE);
                    chunk.setData(QuarryFinish.PATROL,p.pack());CabalSitePiece.finish(chunk);
                    var s=PatrolVenues.read(chunk);
                    if(s!=null){
                        h.assertTrue(plan==null,"duplicate owner");plan=CabalPosts.resolve(s);
                    }
                    for(var pos:chunk.getBlockEntitiesPos()){
                        if(pos.getY()<y-10||pos.getY()>y+p.site().maxY)continue;
                        if(chunk.getBlockEntity(pos) instanceof ChestBlockEntity chest){
                            String key=i<12?"cabal_field":i==12?"cabal_station":"cabal_outpost";
                            h.assertTrue(chest.getLootTable()!=null&&chest.getLootTable().location().getPath().equals("chests/"+key)
                                &&chunk.getBlockState(pos.above()).isAir()&&chunk.getBlockState(pos.below()).isSolid(),"cache "+i+" "+pos);
                            boxes++;
                        }
                    }
                }
                h.assertTrue(plan!=null&&boxes==1+plan.size()*2,"registration or loot count "+i+" "+boxes);
                if(!CabalDeploymentTests.check(l,plan))errors.add(plan.site().variant()+"/"+turn);
            }
        }finally{
            rule.set(saved,l.getServer());
            forced.forEach(cp->l.setChunkForced(cp.x,cp.z,false));
        }
        h.assertTrue(errors.isEmpty(),"Cabal defense "+errors);
    }
}
