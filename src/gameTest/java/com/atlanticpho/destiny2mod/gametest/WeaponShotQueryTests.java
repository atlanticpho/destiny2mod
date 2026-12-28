package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.WeaponShotGeometry;
import com.mojang.authlib.GameProfile;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("destiny2mod")
@PrefixGameTestTemplate(false)
public final class WeaponShotQueryTests {
    private static final class Shooter extends FakePlayer {
        int weaponReads;
        Shooter(ServerLevel level){super(level,new GameProfile(UUID.randomUUID(),"ShotQuery"));}
        @Override public boolean hasDisconnected(){return false;}
        @Override public ItemStack getMainHandItem(){weaponReads++;return super.getMainHandItem();}
    }
    @GameTest(template="empty")
    public static void oneDischargeSharesWeaponInputsAndPreservesExclusions(GameTestHelper helper){
        var shooter=new Shooter(helper.getLevel());var target=helper.spawn(EntityType.PIG,new BlockPos(1,2,1));target.setNoAi(true);
        shooter.weaponReads=0;var query=WeaponShotGeometry.query(shooter);
        if(shooter.weaponReads!=1)throw new AssertionError("One discharge must capture its held-weapon targeting input once");
        var box=target.getBoundingBox();float x=(float)box.maxX+.2f;
        Vec3 from=new Vec3(x,box.getCenter().y,box.minZ-.2),to=new Vec3(x,box.getCenter().y,box.maxZ+.2);
        for(int pellet=0;pellet<3;pellet++){
            var hit=WeaponShotGeometry.trace(query,from,to);
            if(!(hit instanceof EntityHitResult entity)||entity.getEntity()!=target)throw new AssertionError("Shared targeting tolerance lost the actual ordinary target");
        }
        if(WeaponShotGeometry.trace(query,from,to,Set.of(target.getId())).getType()!=HitResult.Type.MISS)
            throw new AssertionError("Shared query ignored an actual excluded target");
        if(WeaponShotGeometry.trace(new WeaponShotGeometry.Query(shooter,0),from,to).getType()!=HitResult.Type.MISS)
            throw new AssertionError("The test ray must be outside the target's unassisted geometry");
        if(shooter.weaponReads!=1)throw new AssertionError("Pellet and exclusion rays re-read the weapon instead of their discharge inputs");
        target.discard();helper.succeed();
    }
}
