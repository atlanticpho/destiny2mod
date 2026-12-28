package com.atlanticpho.destiny2mod.enemy;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.enemy.skiff.FallenSkiffEntity;
import com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerLifecycle;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterConfig;
import com.atlanticpho.destiny2mod.enemy.walker.WalkerEncounterSupport;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import java.util.Comparator;

/** Operator-only integration entry points. Does not enable natural or recurring spawns. */
@EventBusSubscriber(modid = Destiny2Mod.MODID)
public final class WalkerCommands {
    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        var root=Commands.literal("d2walker").requires(source->source.hasPermission(2));
        for (String mode : new String[]{"spawn","drop","elite","boss","drop_elite","drop_boss"}) {
            boolean deliver=mode.startsWith("drop");
            WalkerEncounterConfig profile=mode.endsWith("boss")?WalkerEncounterConfig.BOSS:
                mode.endsWith("elite")?WalkerEncounterConfig.ELITE:WalkerEncounterConfig.STANDARD;
            root.then(Commands.literal(mode)
                .executes(c->spawn(c.getSource(),defaultTarget(c.getSource()),deliver,profile))
                .then(Commands.argument("position",Vec3Argument.vec3()).executes(c->spawn(c.getSource(),Vec3Argument.getVec3(c,"position"),deliver,profile))));
        }
        root.then(Commands.literal("break").then(Commands.argument("leg",IntegerArgumentType.integer(0,5)).executes(c->{
            FallenWalkerEntity walker=nearest(c.getSource()); if(walker==null)return 0;
            int leg=IntegerArgumentType.getInteger(c,"leg");
            if(!walker.damageLeg(WalkerLifecycle.Leg.values()[leg],10000F)) {
                c.getSource().sendFailure(Component.literal("这条腿甲已经破坏，或当前运输／死亡状态不能破坏腿甲。"));return 0;
            }
            c.getSource().sendSuccess(()->Component.literal("测试腿甲破坏："+WalkerLifecycle.Leg.values()[leg]),false);return 1;
        })));
        root.then(Commands.literal("status").executes(c->{
            FallenWalkerEntity walker=nearest(c.getSource());if(walker==null)return 0;
            c.getSource().sendSuccess(()->Component.literal("地行者：HP "+walker.getHealth()+" / "+walker.getMaxHealth()
                +"，阶段="+walker.getPhase()+"，等级="+WalkerEncounterSupport.config(walker).rank()
                +"，破坏腿甲 mask="+walker.getBrokenLegMask()+"，核心暴露="+walker.isCoreExposed()),false);return 1;
        }));
        event.getDispatcher().register(root);
    }
    private static Vec3 defaultTarget(CommandSourceStack source) throws CommandSyntaxException {
        var player=source.getPlayerOrException();
        Vec3 forward=player.getLookAngle().multiply(1,0,1).normalize();
        if(forward.lengthSqr()<0.1)forward=new Vec3(0,0,1);
        Vec3 p=player.position().add(forward.scale(14));
        BlockPos column=BlockPos.containing(p);
        if(!source.getLevel().hasChunkAt(column))return p;
        return new Vec3(p.x,source.getLevel().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,column.getX(),column.getZ()),p.z);
    }
    private static int spawn(CommandSourceStack source,Vec3 landing,boolean deliver,WalkerEncounterConfig profile) {
        ServerLevel level=source.getLevel();
        if(!level.hasChunkAt(BlockPos.containing(landing)) || !level.getWorldBorder().isWithinBounds(BlockPos.containing(landing))
            || landing.y<level.getMinBuildHeight() || landing.y+35>=level.getMaxBuildHeight()) {
            source.sendFailure(Component.literal("请选择已加载、世界边界内且上方有足够空间的位置。"));return 0;
        }
        FallenWalkerEntity walker=EnemyEntities.FALLEN_WALKER.get().create(level);
        if(walker==null)return 0;
        walker.moveTo(landing.x,landing.y,landing.z,source.getRotation().y,0);
        walker.setPersistenceRequired();
        WalkerEncounterSupport.configure(walker,walker.getUUID(),profile);
        AABB volume=walker.getBoundingBox();
        if(deliver)volume=volume.expandTowards(0,Math.max(0,landing.y+23-volume.maxY),0);
        if(!level.hasChunksAt(BlockPos.containing(volume.minX,volume.minY,volume.minZ),
                BlockPos.containing(volume.maxX,volume.maxY,volume.maxZ))
                ||!level.getWorldBorder().isWithinBounds(volume)||!level.noCollision(volume)) {
            source.sendFailure(Component.literal("落地区域有遮挡或未加载，请选择开阔地面。"));return 0;
        }
        FallenSkiffEntity skiff=null;
        if(deliver) {
            skiff=EnemyEntities.FALLEN_SKIFF.get().create(level);if(skiff==null)return 0;
            if(!skiff.configureDrop(landing,source.getRotation().y,walker))return 0;
            if(!level.hasChunkAt(skiff.blockPosition()) || !level.getWorldBorder().isWithinBounds(skiff.blockPosition())) {
                source.sendFailure(Component.literal("运输舰进场起点尚未加载或超出边界，请换到更开阔的区域。"));return 0;
            }
        }
        if(!level.addFreshEntity(walker))return 0;
        if(skiff!=null&&!level.addFreshEntity(skiff)){walker.discard();return 0;}
        source.sendSuccess(()->Component.literal(deliver?"运输舰已进场：舰腹倒挂 → 释放 → 翻正落地。":"地行者已生成。"),true);
        return 1;
    }
    private static FallenWalkerEntity nearest(CommandSourceStack source) {
        Vec3 p=source.getPosition();
        var walker=source.getLevel().getEntitiesOfClass(FallenWalkerEntity.class,AABB.ofSize(p,96,96,96),e->e.isAlive())
            .stream().min(Comparator.comparingDouble(e->e.distanceToSqr(p))).orElse(null);
        if(walker==null)source.sendFailure(Component.literal("48 格内没有存活的地行者。"));
        return walker;
    }
    private WalkerCommands() {}
}
