package com.atlanticpho.destiny2mod.enemy.cabal;

import com.atlanticpho.destiny2mod.enemy.fallen.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_patrol")
@PrefixGameTestTemplate(false)
public final class CabalAiTests {
    @GameTest(template="empty",batch="cabal_tactics")
    public static void tactics(GameTestHelper h){
        var l=h.getLevel();
        var base=h.absolutePos(new BlockPos(2,12,2));
        for(int x=-10;x<=10;x++)for(int z=-8;z<=22;z++)
            l.setBlock(base.offset(x,-1,z),Blocks.STONE.defaultBlockState(),2);
        var origin=Vec3.atBottomCenterOf(base);
        var enemy=EntityType.IRON_GOLEM.create(l);
        enemy.setPos(origin.add(0,0,6));
        var psion=unit(l,"psion",origin);
        var ai=new CabalTactics(psion);
        h.assertTrue(ai.hostile(enemy)&&!ai.hostile(psion),"faction");
        h.assertTrue(ai.observe(enemy),"contact");
        ai.position(enemy,36);
        var path=psion.getNavigation().getPath();
        h.assertTrue(path!=null&&path.getTarget().getZ()<base.getZ(),"Psion backpedal");
        enemy.setDeltaMovement(.3,0,0);
        h.assertTrue(ai.aim(enemy,psion.getEyePosition(),CaptainRound.CABAL_SNIPER).x>enemy.getX(),"lead");
        psion.setTarget(enemy);
        for(int y=0;y<5;y++)l.setBlock(base.offset(0,y,3),Blocks.STONE.defaultBlockState(),2);
        psion.getSensing().tick();
        h.assertTrue(!ai.observe(enemy),"occluded");
        for(int n=0;n<50;n++)ai.observe(enemy);
        h.assertTrue(psion.getTarget()==null,"forget contact");
        for(int y=0;y<5;y++)l.setBlock(base.offset(0,y,3),Blocks.AIR.defaultBlockState(),2);
        h.assertTrue(ai.safeStep(new Vec3(3,0,0)),"clear side");
        l.setBlock(base.east(2).below(),Blocks.AIR.defaultBlockState(),2);
        h.assertTrue(!ai.safeStep(new Vec3(3,0,0)),"ledge");
        var gun=unit(l,"scorpius",origin);
        var tactics=new CabalTactics(gun);
        tactics.position(enemy,1600);
        h.assertTrue(gun.getNavigation().isDone(),"fixed Scorpius");
        var muzzle=origin.add(0,1,1.1);
        l.setBlock(base.south(2).above(),Blocks.STONE.defaultBlockState(),2);
        h.assertTrue(!tactics.clear(muzzle,enemy.getEyePosition(),CaptainRound.CABAL_SCORPIUS),"muzzle blocked");
        l.setBlock(base.south(2).above(),Blocks.AIR.defaultBlockState(),2);
        h.assertTrue(tactics.clear(muzzle,enemy.getEyePosition(),CaptainRound.CABAL_SCORPIUS),"muzzle clear");
        var gunner=unit(l,"legionary",origin);
        gunner.setTarget(enemy);
        for(int i=0;i<28;i++)gunner.customServerAiStep();
        System.out.println("[Gun] "+gunner.track()+" enemy="+gunner.getTarget()+" yaw="+gunner.getYRot()+" sight="+gunner.getSensing().hasLineOfSight(enemy));
        var shots=l.getEntitiesOfClass(CaptainProjectileEntity.class,gunner.getBoundingBox().inflate(4));
        h.assertTrue(!shots.isEmpty(),"rifle release");
        shots.forEach(s->s.discard());
        var brute=unit(l,"gladiator",origin);
        enemy.setPos(origin.add(0,0,2));brute.setTarget(enemy);
        for(int i=0;i<30;i++)brute.customServerAiStep();
        h.assertTrue(enemy.getHealth()<enemy.getMaxHealth(),"melee");
        var champion=unit(l,"unstoppable_incendior",origin);
        champion.stagger();champion.setTarget(enemy);
        for(int i=0;i<40;i++)champion.customServerAiStep();
        h.assertTrue(champion.track().equals("idle"),"stun interrupts");
        System.out.println("[CabalAI] retreat, ledge, aim, LOS, muzzle, stationary turret, live rifle, melee and stun passed");
        h.succeed();
    }
    private static CabalEntity unit(ServerLevel l,String name,Vec3 pos){
        var mob=CabalRegistry.ALL.get("cabal_"+name+"_base").get().create(l);
        mob.moveTo(pos,0,0);mob.setOnGround(true);return mob;
    }
}
