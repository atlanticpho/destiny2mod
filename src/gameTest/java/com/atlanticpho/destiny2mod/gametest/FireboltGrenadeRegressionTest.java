package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Development regression for the new MC target lock and actual swept wall path. */
@GameTestHolder("destiny2mod_firebolt") @PrefixGameTestTemplate(false)
public final class FireboltGrenadeRegressionTest {
    @GameTest(template="empty",timeoutTicks=50)
    public static void movingLockedTargetAndLateWall(GameTestHelper h){
        var level=h.getLevel();var base=h.absolutePos(new BlockPos(2,100,1));
        var owner=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"FireboltTest")){
            @Override public boolean hasDisconnected(){return false;}
        };
        owner.setPos(Vec3.atBottomCenterOf(base));owner.setGameMode(GameType.SURVIVAL);
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));level.addNewPlayer(owner);
        var near=EntityType.HUSK.create(level);var far=EntityType.HUSK.create(level);var blocked=EntityType.HUSK.create(level);
        if(near==null||far==null||blocked==null)throw new GameTestAssertException("Actual target allocation failed");
        var origin=owner.position().add(0,1,0);
        for(var t:java.util.List.of(near,far,blocked)){t.setNoAi(true);t.setNoGravity(true);level.addFreshEntity(t);}
        near.setPos(owner.position().add(0,0,1.5));far.setPos(owner.position().add(0,0,4.5));blocked.setPos(owner.position().add(0,0,5.5));
        float nearHealth=near.getHealth(),farHealth=far.getHealth(),blockedHealth=blocked.getHealth();
        var payload=new GuardianSkillProjectileEntity.Payload("grenade_child",GuardianElement.SOLAR,5,0,0,12,0,1,0,0,0,0,0,false,0,false,8,1,0);
        try{
            var bolt=GuardianSkillProjectileEntity.spawnChild(owner,2202441959L,origin,new Vec3(0,0,.75),payload,401);
            if(bolt==null)throw new GameTestAssertException("No actual child");bolt.fireboltTarget(far);bolt.tick();
            far.setPos(far.position().add(.6,0,0));
            for(int i=0;i<10&&!bolt.isRemoved();i++)bolt.tick();
            if(!bolt.isRemoved()||near.getHealth()!=nearHealth||far.getHealth()>=farHealth)
                throw new GameTestAssertException("Locked moving target was stolen by the nearer unassigned body");
            var stopped=GuardianSkillProjectileEntity.spawnChild(owner,2202441959L,origin,new Vec3(0,0,.75),payload,402);
            if(stopped==null)throw new GameTestAssertException("No actual wall-test child");stopped.fireboltTarget(blocked);stopped.tick();
            for(int x=-2;x<=2;x++)for(int y=0;y<4;y++)level.setBlock(base.offset(x,y,3),Blocks.STONE.defaultBlockState(),2);
            for(int i=0;i<10&&!stopped.isRemoved();i++)stopped.tick();
            if(!stopped.isRemoved()||blocked.getHealth()!=blockedHealth)
                throw new GameTestAssertException("Wall added after launch did not stop actual swept child");
            var cancelled=GuardianSkillProjectileEntity.spawnChild(owner,2202441959L,origin,new Vec3(0,0,.75),payload,403);
            if(cancelled==null)throw new GameTestAssertException("No actual clear-test child");cancelled.fireboltTarget(blocked);
            NativeGrenadeGameplay.clear(owner);cancelled.tick();
            if(!cancelled.isRemoved()||blocked.getHealth()!=blockedHealth)throw new GameTestAssertException("Clear retained a damaging child");
            h.succeed();
        }finally{NativeGrenadeGameplay.clear(owner);owner.discard();near.discard();far.discard();blocked.discard();}
    }
}
