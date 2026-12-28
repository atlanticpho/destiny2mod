package com.atlanticpho.destiny2mod.world.quarry;

import com.atlanticpho.destiny2mod.enemy.fallen.FallenSceneTests;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class FallenLayoutTests {
    @GameTest(template="empty",batch="fallen_site_placement",timeoutTicks=600)
    public static void footprints(GameTestHelper h){
        var l=h.getLevel();var origin=h.absolutePos(new BlockPos(162,0,2));
        var rule=l.getGameRules().getRule(GameRules.RULE_DOMOBSPAWNING);
        boolean saved=rule.get();rule.set(true,l.getServer());
        var blocked=new java.util.ArrayList<String>();
        try{
            for(int turn=0;turn<4;turn++)
            for(int i=turn==0?CabalSite.FIRST_PATROL:CabalSite.START[10];i<CabalSite.START[13];i++){
                int y=-30+(i-CabalSite.FIRST_PATROL)*17;
                var p=new CabalSitePiece.Plan(i,origin.getX()+turn*160,y,origin.getZ(),turn,53812L);
                var box=p.bounds();
                // Supply the entire airway, including take-off to 40 blocks beyond either gate.
                // Only the fixture may load chunks. Production must defer a flight if the area sleeps.
                if(i==CabalSite.START[10]){
                    for(int x=-112;x<=112;x+=16)for(int z=-112;z<=112;z+=16)
                        l.getChunkAt(new BlockPos(p.x()+x,y,p.z()+z));
                }
                for(int cx=(box.minX()-24)>>4;cx<=(box.maxX()+24)>>4;cx++)for(int cz=(box.minZ()-24)>>4;cz<=(box.maxZ()+24)>>4;cz++){
                    var chunk=l.getChunk(cx,cz);
                    for(int x=cx*16;x<cx*16+16;x++)for(int z=cz*16;z<cz*16+16;z++)
                        chunk.setBlockState(new BlockPos(x,y-1,z),Blocks.STONE.defaultBlockState(),false);
                    if(cx<(box.minX()>>4)||cx>(box.maxX()>>4)||cz<(box.minZ()>>4)||cz>(box.maxZ()>>4))continue;
                    chunk.setData(QuarryFinish.PATROL,p.pack());CabalSitePiece.finish(chunk);
                }
                var site=PatrolVenues.resolve(i,p.x(),y,p.z(),p.turn());
                if(!com.atlanticpho.destiny2mod.patrol.FallenPublicTests.probe(l,site))blocked.add(site.variant());
                if(!FallenSceneTests.verifyLayout(l,site,CabalSite.scale(i),FallenPosts.resolve(p,site.first())))blocked.add(site.variant()+"-defense-"+turn);
            }
        }finally{rule.set(saved,l.getServer());}
        h.assertTrue(blocked.isEmpty(),"blocked events "+blocked);
        h.succeed();
    }
}
