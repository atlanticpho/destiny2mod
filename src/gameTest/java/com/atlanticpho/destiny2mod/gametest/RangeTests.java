package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.range.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_range")
@PrefixGameTestTemplate(false)
public final class RangeTests {
    private static void check(boolean ok,String message){if(!ok)throw new GameTestAssertException(message);}
    @GameTest(template="empty") public static void exportedStairsMatchNativeCollision(GameTestHelper helper) throws java.io.IOException {
        try(var stream=RangeTests.class.getResourceAsStream("/data/destiny2mod_range/stair_geometry.json");var reader=new java.io.InputStreamReader(java.util.Objects.requireNonNull(stream),java.nio.charset.StandardCharsets.UTF_8)){
            var root=com.google.gson.JsonParser.parseReader(reader).getAsJsonObject();
            for(var row:root.entrySet()){
                var state=RangeBlocks.STAIRS.get().defaultBlockState();
                for(var pair:row.getKey().split(",")){var parts=pair.split("=");state=setProperty(state,parts[0],parts[1]);}
                var expected=net.minecraft.world.phys.shapes.Shapes.empty();
                for(var value:row.getValue().getAsJsonArray()){var a=value.getAsJsonArray();expected=net.minecraft.world.phys.shapes.Shapes.or(expected,net.minecraft.world.phys.shapes.Shapes.box(a.get(0).getAsDouble(),a.get(1).getAsDouble(),a.get(2).getAsDouble(),a.get(3).getAsDouble(),a.get(4).getAsDouble(),a.get(5).getAsDouble()));}
                check(!net.minecraft.world.phys.shapes.Shapes.joinIsNotEmpty(expected,state.getCollisionShape(helper.getLevel(),BlockPos.ZERO),net.minecraft.world.phys.shapes.BooleanOp.NOT_SAME),"rendered stair differs from native collision: "+row.getKey());
            }
        }
        helper.succeed();
    }
    private static <T extends Comparable<T>> net.minecraft.world.level.block.state.BlockState withValue(net.minecraft.world.level.block.state.BlockState s,net.minecraft.world.level.block.state.properties.Property<T> p,String v){return s.setValue(p,p.getValue(v).orElseThrow());}
    private static net.minecraft.world.level.block.state.BlockState setProperty(net.minecraft.world.level.block.state.BlockState s,String key,String value){return withValue(s,s.getBlock().getStateDefinition().getProperty(key),value);}
    @GameTest(template="empty",timeoutTicks=6000) public static void registryGenerationAndRewardIsolation(GameTestHelper helper){
        var level=helper.getLevel().getServer().getLevel(RangeService.DIMENSION);check(level!=null,"data-driven range dimension must load");
        var legacyMarker=new BlockPos(0,64,-20);level.setBlock(legacyMarker,RangeBlocks.CRATE.get().defaultBlockState(),3);
        RangeArchitecture.build(level);check(level.getBlockState(legacyMarker).is(RangeBlocks.CRATE.get()),"new layout must preserve old build area");RangeService.clear(level);
        var player=new FakePlayer(level,new GameProfile(UUID.randomUUID(),"RangeTest"));player.setPos(RangeArchitecture.ORIGIN.getX()+.5,65,10.5);level.addNewPlayer(player);
        for(int x=RangeArchitecture.minChunkX();x<=RangeArchitecture.maxChunkX();x++)for(int z=RangeArchitecture.minChunkZ();z<=RangeArchitecture.maxChunkZ();z++)level.setChunkForced(x,z,true);
        helper.startSequence().thenWaitUntil(()->check(RangeService.ready(level),"waiting for saved range entities")).thenExecute(()->verify(helper,level,player));
    }
    private static void verify(GameTestHelper helper,ServerLevel level,FakePlayer player){
        var data=RangeData.get(level);data.reset();data.ai=false;data.attack=false;data.movement=true;data.immortal=true;
        check(!level.dimensionType().hasSkyLight()&&Math.abs(level.dimensionType().ambientLight()-.08f)<.001,"indoor range disables skylight and reduces ambient light");
        for(var pos:BlockPos.betweenClosed(RangeArchitecture.ORIGIN.offset(-29,62,-18),RangeArchitecture.ORIGIN.offset(29,86,82)))check(!level.getBlockState(pos).is(Blocks.LIGHT),"no invisible light blocks in arena");
        var catalog=RangeService.catalog(level);check(catalog.contains(EntityType.ZOMBIE),"vanilla hostiles discovered");check(!catalog.contains(EntityType.COW),"passive animals excluded");check(catalog.stream().anyMatch(t->net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(t).getNamespace().equals("destiny2mod")),"modded enemies discovered without an ID list");
        data.selection="minecraft:zombie";
        check(RangeService.spawn(player,1)==1,"nearest pad allows a real entity spawn");var target=RangeService.targets(level).getFirst();check(target instanceof Zombie,"selected registry entry spawned");check(((Mob)target).isNoAi(),"AI off applied");
        check(target.spawnAtLocation(new net.minecraft.world.item.ItemStack(net.minecraft.world.item.Items.DIAMOND))==null,"direct target drops must be blocked");
        ((Mob)target).setTarget(player);check(((Mob)target).getTarget()==null,"passive mode cannot acquire attack target");
        data.ai=true;data.attack=true;RangeService.applySettings(level);check(!((Mob)target).isNoAi(),"AI can be reenabled");((Mob)target).setTarget(player);check(((Mob)target).getTarget()==player,"combat mode can acquire target");
        data.attack=false;RangeService.applySettings(level);check(((Mob)target).getTarget()==null,"turning attack off clears target");
        target.hurt(level.damageSources().playerAttack(player),4);check(data.team.total>0,"post-mitigation damage recorded");check(target.getHealth()==target.getMaxHealth(),"training health is restored after damage");
        var board=(RangeBoardEntity)level.getBlockEntity(RangeArchitecture.ORIGIN.offset(0,70,17));check(board!=null,"team board owns a block entity");board.refresh();
        check(board.damage()==data.team.total,"board reads actual registered hit damage");
        var replica=new RangeBoardEntity(board.getBlockPos(),board.getBlockState());replica.loadWithComponents(board.getUpdateTag(level.registryAccess()),level.registryAccess());
        check(replica.damage()==board.damage()&&replica.title().equals(board.title()),"network update tag preserves displayed damage and title");
        check(board.digits(true).length()==6&&board.digits(false).length()==7,"source counter widths: six above, seven below");
        check(Long.parseLong(board.digits(false))==(long)Math.floor(data.team.total),"source atlas receives post-mitigation damage, not placeholder display text");
        check(board.getUpdatePacket()!=null,"board supplies native synchronization packet");
        for(var entity:level.getAllEntities())check(!(entity instanceof Display.TextDisplay),"map labels must be block-owned, not text display entities");
        var distance=(RangeBoardEntity)level.getBlockEntity(RangeArchitecture.ORIGIN.offset(-8,64,23));check(distance!=null&&distance.number().equals("8 m"),"physical marker measures from firing line");
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(-8,72,18)).getLightEmission(level,RangeArchitecture.ORIGIN.offset(-8,72,18))==15,"source strip emits real block light");
        var advancement=level.getServer().getAdvancements().get(net.minecraft.resources.ResourceLocation.parse("minecraft:adventure/kill_a_mob"));check(advancement!=null,"test advancement exists");
        var criterion=advancement.value().criteria().keySet().iterator().next();check(!player.getAdvancements().award(advancement,criterion),"even partial advancement criteria must be blocked");
        data.immortal=false;target.invulnerableTime=0;target.hurt(level.damageSources().playerAttack(player),10000);check(target.isRemoved(),"defeated simulation is removed");
        for(var entity:level.getAllEntities())check(!(entity instanceof net.minecraft.world.entity.item.ItemEntity)&&!(entity instanceof ExperienceOrb),"training must not spawn loot or XP");
        check(!level.addFreshEntity(new ExperienceOrb(level,0,65,20,10)),"direct XP spawns must also be blocked (e.g. boss death animation)");
        check(RangeService.spawn(player,5)==5,"batch spawning works");check(RangeService.spawn(player,5)==5,"second batch");check(RangeService.spawn(player,5)==5,"third batch");check(RangeService.spawn(player,1)==0,"capacity cannot be exceeded");
        var stale=RangeService.targets(level).getFirst().saveWithoutId(new net.minecraft.nbt.CompoundTag());
        RangeService.clear(level);check(RangeService.targets(level).isEmpty(),"clear removes all training entities");
        var restored=EntityType.ZOMBIE.create(level);restored.load(stale);check(!level.addFreshEntity(restored),"late-loading saved targets cannot resurrect after clear");
        var stats=new RangeStats();stats.add(100,10);stats.add(100,30);check(stats.total==200,"damage adds exactly once");check(stats.dps(300)==stats.dps(400),"idle DPS freezes");stats.reset();check(stats.total==0&&stats.dps(500)==0,"reset starts empty");
        check(level.getBlockState(RangeArchitecture.EXIT).is(RangeBlocks.EXIT.get()),"return terminal exists in new layout");
        check(RangeArchitecture.current(level),"layout version marked complete");
        var entrance=RangeArchitecture.ORIGIN.offset(0,65,-18);check(level.getBlockState(entrance).is(RangeBlocks.WALL.get()),"entrance shell closes the former void opening");
        for(var p:List.of(new BlockPos(-9,64,-12),new BlockPos(-9,64,-7),new BlockPos(4,64,8),new BlockPos(-4,64,8),new BlockPos(-1,64,8),new BlockPos(1,64,8),new BlockPos(13,64,4),new BlockPos(16,64,4)))check(level.getBlockState(p.offset(RangeArchitecture.ORIGIN)).is(RangeBlocks.RAIL_STAIRS.get()),"source stair rail installed: "+p);
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(4,65,9)).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.NORTH),"upper landing connects down to stair rail");
        // Replay the incremental upgrade with both an unedited opening and a
        // user-modified cell. Only the former may be repaired.
        var protectedCell=RangeArchitecture.ORIGIN.offset(1,65,-18);level.removeBlock(entrance,false);level.setBlock(protectedCell,Blocks.GOLD_BLOCK.defaultBlockState(),3);data.boundaryRevision=0;
        RangeArchitecture.repairBoundaries(level);check(level.getBlockState(entrance).is(RangeBlocks.WALL.get()),"existing v3 world receives boundary repair");check(level.getBlockState(protectedCell).is(Blocks.GOLD_BLOCK),"boundary repair preserves user edits");
        // Simulate the preceding map revision, including multi-cell controls.
        for(int x:new int[]{-4,4}){
            var old=RangeArchitecture.ORIGIN.offset(x,65,7);var next=RangeArchitecture.ORIGIN.offset(x,65,13);
            check(level.getBlockState(next).is(RangeBlocks.CONSOLE.get()),"new map places selected control by scoreboard");level.removeBlock(next,false);
            var state=RangeBlocks.CONSOLE.get().defaultBlockState().setValue(RangeModelBlock.FACING,x<0?net.minecraft.core.Direction.EAST:net.minecraft.core.Direction.WEST);
            level.setBlock(old,state,3);RangeFixtureBlock.placeParts(level,old,state);
        }
        var blocked=RangeArchitecture.ORIGIN.offset(4,66,13);level.setBlock(blocked,Blocks.GOLD_BLOCK.defaultBlockState(),3);data.boundaryRevision=1;RangeArchitecture.repairBoundaries(level);
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(-4,65,7)).isAir()&&level.getBlockState(RangeArchitecture.ORIGIN.offset(-4,66,7)).isAir(),"moving control removes old root and interaction proxy");
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(-4,65,13)).is(RangeBlocks.CONSOLE.get())&&level.getBlockState(RangeArchitecture.ORIGIN.offset(-4,66,13)).is(RangeBlocks.PART.get()),"moved control has new upper interaction proxy");
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(4,65,7)).is(RangeBlocks.CONSOLE.get())&&level.getBlockState(blocked).is(Blocks.GOLD_BLOCK),"occupied destination preserves both user block and original control");
        var restoredData=RangeData.load(data.save(new net.minecraft.nbt.CompoundTag(),level.registryAccess()),level.registryAccess());
        check(restoredData.layoutVersion==RangeArchitecture.VERSION,"layout version survives world reload");
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(0,64,10)).is(RangeBlocks.METAL.get()),"source shooting platform is raised");
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(0,64,24)).isAir(),"target lanes remain walkable above the lower floor");
        check(level.getBlockState(RangeArchitecture.ORIGIN.offset(7,72,30)).is(RangeBlocks.TRACK.get()),"outer track is installed above target lane");
        verifyStationaryCombat(helper,level,player);
    }

    private static void verifyStationaryCombat(GameTestHelper helper,ServerLevel level,FakePlayer player){
        var data=RangeData.get(level);data.ai=true;data.attack=true;data.movement=false;data.immortal=true;data.selection="minecraft:skeleton";
        player.setPos(RangeArchitecture.ORIGIN.getX()+3.5,65,15.5);
        check(RangeService.spawn(player,5)==5,"spawn a spread of targets facing an off-axis player");
        for(var target:RangeService.targets(level)){
            var expected=player.position().subtract(target.position()).multiply(1,0,1).normalize();
            check(target.getViewVector(1).dot(expected)>.999,"each target faces summoner, not a shared fixed yaw");
            check(target.yBodyRot==target.getYRot()&&target.getYHeadRot()==target.getYRot(),"body and head agree on spawn orientation");
        }
        RangeService.clear(level);check(RangeService.spawn(player,1)==1,"stationary ranged target spawned");
        var skeleton=(net.minecraft.world.entity.monster.Skeleton)RangeService.targets(level).getFirst();
        var anchor=skeleton.position();skeleton.setTarget(player);
        check(!skeleton.isNoAi(),"stationary combat must leave AI enabled");
        skeleton.move(MoverType.SELF,new net.minecraft.world.phys.Vec3(1,0,0));
        check(skeleton.position().distanceToSqr(anchor)<1.0E-8,"movement is blocked immediately, not rewound after walking");
        var saved=data.save(new net.minecraft.nbt.CompoundTag(),level.registryAccess());
        check(!RangeData.load(saved,level.registryAccess()).movement,"movement switch survives save/load");
        saved.remove("Movement");check(RangeData.load(saved,level.registryAccess()).movement,"old saves keep their existing mobile AI behavior");
        helper.startSequence().thenWaitUntil(()->{
            check(skeleton.position().distanceToSqr(anchor)<1.0E-8,"ranged target stays at its anchor while attacking");
            boolean fired=false;for(var e:level.getAllEntities())if(e instanceof net.minecraft.world.entity.projectile.Projectile shot&&shot.getOwner()==skeleton&&shot.position().distanceToSqr(skeleton.getEyePosition())>.5)fired=true;
            check(fired,"waiting for actual AI-fired projectile moving away from stationary skeleton");
        }).thenExecute(()->{
            data.movement=true;RangeService.applySettings(level);skeleton.move(MoverType.SELF,new net.minecraft.world.phys.Vec3(.5,0,0));
            check(skeleton.position().distanceToSqr(anchor)>.1,"reenabling movement releases position immediately");
            data.attack=false;RangeService.applySettings(level);check(skeleton.getTarget()==null,"attack switch remains independent");
            RangeService.clear(level);player.discard();helper.succeed();
        });
    }

    @GameTest(template="empty",timeoutTicks=60) public static void liveConnectionsAndFixtureParts(GameTestHelper helper){
        var level=helper.getLevel();var pos=helper.absolutePos(new BlockPos(1,2,1));
        level.setBlock(pos,RangeBlocks.RAIL.get().defaultBlockState(),3);
        level.setBlock(pos.east(),RangeBlocks.RAIL.get().defaultBlockState(),3);
        check(level.getBlockState(pos).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST),"rail connects after placement");
        level.removeBlock(pos.east(),false);
        check(!level.getBlockState(pos).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST),"rail returns to closed end after removal");
        level.removeBlock(pos,false);
        var low=pos.west();var high=pos.east().above();
        level.setBlock(low,RangeBlocks.RAIL.get().defaultBlockState(),3);level.setBlock(high,RangeBlocks.RAIL.get().defaultBlockState(),3);
        level.setBlock(pos,RangeBlocks.RAIL_STAIRS.get().defaultBlockState(),3);
        check(level.getBlockState(low).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.EAST),"low rail connects to stair assembly");
        check(level.getBlockState(high).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST),"high rail connects across the vertical step");
        level.removeBlock(pos,false);check(!level.getBlockState(high).getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.WEST),"removing inclined rail refreshes upper landing");
        level.removeBlock(low,false);level.removeBlock(high,false);
        for(var facing:net.minecraft.core.Direction.Plane.HORIZONTAL){
            var root=RangeBlocks.CONSOLE.get().defaultBlockState().setValue(RangeModelBlock.FACING,facing);
            level.setBlock(pos,root,3);RangeFixtureBlock.placeParts(level,pos,root);
            check(level.getBlockState(pos.above()).is(RangeBlocks.PART.get()),"upper lever model has an occupied cell for "+facing);
            check(!level.getBlockState(pos.above()).getShape(level,pos.above()).isEmpty(),"upper panel is ray traceable for "+facing);
            level.removeBlock(pos,false);
            check(level.getBlockState(pos.above()).isAir(),"removing anchor cleans upper cell");
        }
        var board=RangeBlocks.PANEL.get().defaultBlockState();level.setBlock(pos,board,3);RangeFixtureBlock.placeParts(level,pos,board);
        check(level.getBlockState(pos.east()).is(RangeBlocks.PART.get())&&level.getBlockState(pos.west()).is(RangeBlocks.PART.get()),"single wide board owns both overhanging cells");
        level.removeBlock(pos,false);check(level.getBlockState(pos.east()).isAir()&&level.getBlockState(pos.west()).isAir(),"wide board cleans its side cells");
        helper.succeed();
    }
}
