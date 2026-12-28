package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.enemy.EnemyEntities;
import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import com.atlanticpho.destiny2mod.enemy.skiff.SkiffFlightPlan;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder("destiny2mod_walker")
@PrefixGameTestTemplate(false)
public final class SkiffIntegrationTests {
    @GameTest(template="empty",timeoutTicks=20)
    public static void carrierPersistsReleaseWithoutDuplicatingCargo(GameTestHelper helper) {
        var level=helper.getLevel();
        var walker=EnemyEntities.FALLEN_WALKER.get().create(level);
        var skiff=EnemyEntities.FALLEN_SKIFF.get().create(level);
        helper.assertTrue(walker!=null&&skiff!=null,"Both entity types registered");
        helper.assertTrue(Math.abs(walker.getScale()-2)<1e-6,"Exercise the default doubled Walker");
        helper.assertTrue(Math.abs(walker.effectiveEmpRadius()-14)<1e-6,
                "Doubled cargo has the same 14-block EMP radius used by the visual scale contract");
        Vec3 landing=Vec3.atBottomCenterOf(helper.absolutePos(new BlockPos(2,2,2)));
        helper.assertTrue(skiff.configureDrop(landing,0,walker),"Carrier accepts doubled cargo");
        helper.assertTrue(Math.abs(FallenSkiffEntity.MODEL_SCALE*10.5-16)<1e-5,
                "Carrier uses the same blocks per source metre as the doubled Walker");
        helper.assertTrue(Math.abs(skiff.cargoPosition().z-skiff.getZ()-7.7)<1e-5,
                "Cargo longitudinal offset uses source metres, not authoring pixels");
        double expectedOriginOffset=FallenSkiffEntity.BELLY_MOUNT_Y
                -FallenSkiffEntity.CARGO_HANGING_TOP*walker.getScale()-FallenSkiffEntity.CARGO_CLEARANCE;
        helper.assertTrue(Math.abs(skiff.cargoPosition().y-skiff.getY()-expectedOriginOffset)<1e-8,
                "Doubled native hanging top remains below belly by the fixed clearance");
        helper.assertTrue(walker.position().distanceToSqr(skiff.cargoPosition())<1e-12,
                "Actual cargo entity origin uses the doubled hanging offset");
        // This isolated test explicitly loads the flight corridor; gameplay never forces chunks.
        for(int z=-2;z<=3;z++)level.getChunk(BlockPos.containing(landing.add(0,0,z*16)));
        level.addFreshEntity(walker);
        for(int tick=0;tick<70;tick++)skiff.tick();
        var saved=skiff.saveWithoutId(new CompoundTag());
        helper.assertTrue(Math.abs(saved.getFloat("CargoScale")-2)<1e-6,"Cargo scale is persisted before release");
        double expectedHover=landing.y+16+FallenSkiffEntity.scaleHeight();
        helper.assertTrue(Math.abs(saved.getDouble("HoverY")-expectedHover)<1e-8,
                "Doubled cargo raises the route to compensate for the full exit displacement");
        var resumed=EnemyEntities.FALLEN_SKIFF.get().create(level);resumed.load(saved);
        helper.assertTrue(resumed.cargoPosition().distanceToSqr(skiff.cargoPosition())<1e-12,
                "Reload preserves scaled cargo mount even before cargo is looked up again");
        helper.assertTrue(resumed.getUUID().equals(skiff.getUUID()),"Carrier identity persists for cargo link");
        helper.assertTrue(resumed.getPhaseAge(0)==70,"Flight resumes at saved tick");
        helper.assertTrue(!resumed.hasReleasedCargo(),"Loading does not prematurely release");
        for(int tick=70;tick<SkiffFlightPlan.RELEASE_TICK;tick++)resumed.tick();
        helper.assertTrue(!resumed.hasReleasedCargo(),"Cargo held until release boundary");
        resumed.tick();
        helper.assertTrue(resumed.hasReleasedCargo(),"Cargo released on server once");
        double expectedRelease=landing.y+16+FallenSkiffEntity.BELLY_MOUNT_Y
                -FallenSkiffEntity.scaleHeight()-FallenSkiffEntity.CARGO_CLEARANCE;
        helper.assertTrue(Math.abs(walker.getY()-expectedRelease)<1e-8,
                "Hover compensation preserves the original release origin at scale two");
        var after=resumed.saveWithoutId(new CompoundTag());
        var departing=EnemyEntities.FALLEN_SKIFF.get().create(level);departing.load(after);
        helper.assertTrue(Math.abs(after.getFloat("CargoScale")-2)<1e-6,
                "Doubled cargo scale is retained after release/save");
        helper.assertTrue(departing.cargoPosition().distanceToSqr(resumed.cargoPosition())<1e-12,
                "Post-release reload does not revert the remembered mount to scale one");
        helper.assertTrue(departing.hasReleasedCargo(),"Release flag survives save/reload");
        helper.assertTrue(after.getUUID("Cargo").equals(walker.getUUID()),"Same cargo UUID is retained, never regenerated");
        for(int tick=0;tick<SkiffFlightPlan.DEPART_TICKS+2;tick++)departing.tick();
        helper.assertTrue(departing.isRemoved(),"Carrier despawns at route end");
        helper.assertTrue(!walker.isRemoved(),"Departing carrier retains dropped walker");
        walker.discard();skiff.discard();resumed.discard();departing.discard();helper.succeed();
    }
}
