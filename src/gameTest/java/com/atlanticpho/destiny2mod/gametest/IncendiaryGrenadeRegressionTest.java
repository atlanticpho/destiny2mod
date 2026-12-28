package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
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

/** Real collision/fuse cancellation regression; numerical policy is MC-only. */
@GameTestHolder("destiny2mod_incendiary") @PrefixGameTestTemplate(false)
public final class IncendiaryGrenadeRegressionTest {
    @GameTest(template="empty",timeoutTicks=70)
    public static void wallBounceAndClearCannotProduceLateDamage(GameTestHelper h){
        var level=h.getLevel();var base=h.absolutePos(new BlockPos(2,100,1));
        var owner=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"IncendiaryTest")){
            @Override public boolean hasDisconnected(){return false;}
        };
        owner.setPos(Vec3.atBottomCenterOf(base));owner.setYRot(0);owner.setXRot(0);owner.setGameMode(GameType.SURVIVAL);
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.TITAN,GuardianElement.SOLAR));level.addNewPlayer(owner);
        var choices=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.SOLAR);
        for(int i=0;i<choices.size();i++)if(choices.get(i).inventoryHash()==2581086849L)NativeGrenadeAnimations.select(owner,i);
        for(int x=-1;x<=1;x++)for(int y=0;y<4;y++)level.setBlock(base.offset(x,y,2),Blocks.STONE.defaultBlockState(),2);
        var target=EntityType.IRON_GOLEM.create(level);target.setNoAi(true);target.setNoGravity(true);target.setPos(owner.position().add(1.5,0,0));level.addFreshEntity(target);float health=target.getHealth();
        NativeGrenadeGameplay.release(owner,2581086849L,301);
        GuardianSkillProjectileEntity actual=null;for(var e:level.getAllEntities())if(e instanceof GuardianSkillProjectileEntity g&&g.getOwner()==owner)actual=g;
        if(actual==null)throw new GameTestAssertException("No actual released projectile");
        var grenade=actual;
        try{
            for(int i=0;i<6&&grenade.grenadeBounceCount()==0;i++)grenade.tick();
            if(grenade.isRemoved()||grenade.grenadeBounceCount()!=1||grenade.getDeltaMovement().z>=0||target.getHealth()!=health)
                throw new GameTestAssertException("Swept wall contact must reflect the live grenade without early damage");
            NativeGrenadeGameplay.clear(owner);if(!grenade.isRemoved())throw new GameTestAssertException("Clear retained the actual grenade");
            h.runAfterDelay(42,()->{try{
                if(target.getHealth()!=health||new SourcePerkBridge().scorched(target))throw new GameTestAssertException("Cleared fuse produced late damage/status");h.succeed();
            }finally{NativeGrenadeGameplay.clear(owner);owner.discard();target.discard();}});
        }catch(Throwable t){NativeGrenadeGameplay.clear(owner);owner.discard();target.discard();throw t;}
    }
}
