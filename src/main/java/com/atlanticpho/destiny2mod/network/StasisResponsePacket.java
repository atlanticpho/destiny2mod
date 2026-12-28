package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.GuardianElementFx;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import com.atlanticpho.destiny2mod.difficulty.EnemyRank;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Victim-side state changes. No position, gain or media ID is sent by the caster. */
public record StasisResponsePacket(int target,int branch,int change,long event,long tick,long until) implements CustomPacketPayload {
    public static final int SLOW=0, FREEZE=1, CLEAR_SLOW=2, THAW=3, SHATTER=4, CANCEL=5, MOVEMENT=6;
    public static final int COMBATANT=0, HEAVY=1, GUARDIAN=2;
    public static final Type<StasisResponsePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:stasis_response"));
    public static final StreamCodec<ByteBuf,StasisResponsePacket> STREAM_CODEC=StreamCodec.composite(
        ByteBufCodecs.VAR_INT,StasisResponsePacket::target,ByteBufCodecs.VAR_INT,StasisResponsePacket::branch,
        ByteBufCodecs.VAR_INT,StasisResponsePacket::change,ByteBufCodecs.VAR_LONG,StasisResponsePacket::event,
        ByteBufCodecs.VAR_LONG,StasisResponsePacket::tick,ByteBufCodecs.VAR_LONG,StasisResponsePacket::until,StasisResponsePacket::new);
    public StasisResponsePacket {
        if(target<0||branch<0||branch>GUARDIAN||change<0||change>MOVEMENT||event<=0||tick<0||until<tick)
            throw new IllegalArgumentException("Invalid Stasis response");
    }
    // 80C3D130 +15616 BCDF (base, elite, miniboss, enforcer), +16024 BD00 (boss, vehicle).
    // ULTRA represents the MC miniboss tier. Player status owns BCA6 separately.
    public static int branch(LivingEntity target){
        if(target instanceof Player)return GUARDIAN;
        return target instanceof com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity||EnemyAttachmentTypes.getRank(target)==EnemyRank.BOSS||target instanceof net.minecraft.world.entity.boss.enderdragon.EnderDragon
            ||target instanceof net.minecraft.world.entity.boss.wither.WitherBoss?HEAVY:COMBATANT;
    }
    public static void send(LivingEntity target,int change,long until){
        if(target.isRemoved()||target.level().isClientSide)return;
        long now=target.level().getGameTime();
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(target,new StasisResponsePacket(
                target.getId(),branch(target),change,GuardianElementFx.nextId(),now,Math.max(now,until)));
    }
    public static void movement(net.minecraft.server.level.ServerPlayer player,long until){
        long now=player.level().getGameTime();
        PacketDistributor.sendToPlayer(player,new StasisResponsePacket(player.getId(),GUARDIAN,MOVEMENT,
                GuardianElementFx.nextId(),now,Math.max(now,until)));
    }
    public Type<StasisResponsePacket> type(){return TYPE;}
    public static void handle(StasisResponsePacket p,IPayloadContext c){
        if(p.change()!=MOVEMENT){com.atlanticpho.destiny2mod.client.render.NativeArcSkillAudio.response(p);return;}
        var player=net.minecraft.client.Minecraft.getInstance().player;
        if(player!=null&&player.getId()==p.target())player.getPersistentData().putLong("d2_move_frozen_until",p.until());
    }
}
