package com.atlanticpho.destiny2mod.network;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Accepted Song lifecycle. A late tracking snapshot cannot replay activation. */
public record SongOfFlameFxPacket(int phase,int owner,long cast,long sourceTick,long publicationTick,
        int projectile,int target,Vec3 point,Vec3 direction)
        implements CustomPacketPayload {
    public static final long INVENTORY=2274196884L;
    public static final int START=0,STOP=1,SECONDARY_RELEASE=2,SECONDARY_CONTACT=3,SECONDARY_REMOVED=4,PRIMARY=5,RESUME=6;
    public static final Type<SongOfFlameFxPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:song_of_flame_fx"));
    public SongOfFlameFxPacket {
        if(phase<0||phase>RESUME||owner<0||cast<=0||sourceTick<0||publicationTick<sourceTick||projectile< -1||target< -1
            ||point==null||direction==null||!Double.isFinite(point.lengthSqr())||!Double.isFinite(direction.lengthSqr()))
            throw new IllegalArgumentException("Invalid accepted Song lifecycle");
    }
    public static final StreamCodec<ByteBuf,SongOfFlameFxPacket> STREAM_CODEC=new StreamCodec<>() {
        public SongOfFlameFxPacket decode(ByteBuf b){
            try{return new SongOfFlameFxPacket(ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b),
                ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
                ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b),
                new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()));}
            catch(IllegalArgumentException|IndexOutOfBoundsException e){throw new DecoderException("Invalid Song lifecycle",e);}
        }
        public void encode(ByteBuf b,SongOfFlameFxPacket p){
            ByteBufCodecs.VAR_INT.encode(b,p.phase);ByteBufCodecs.VAR_INT.encode(b,p.owner);ByteBufCodecs.VAR_LONG.encode(b,p.cast);
            ByteBufCodecs.VAR_LONG.encode(b,p.sourceTick);ByteBufCodecs.VAR_LONG.encode(b,p.publicationTick);
            ByteBufCodecs.VAR_INT.encode(b,p.projectile);ByteBufCodecs.VAR_INT.encode(b,p.target);
            b.writeDouble(p.point.x);b.writeDouble(p.point.y);b.writeDouble(p.point.z);
            b.writeDouble(p.direction.x);b.writeDouble(p.direction.y);b.writeDouble(p.direction.z);
        }
    };
    public static void send(ServerPlayer owner,long cast,boolean start){
        long tick=owner.level().getGameTime();
        NetworkHandler.sendToTrackingEntityAndSelf(new SongOfFlameFxPacket(start?START:STOP,owner.getId(),cast,tick,tick,-1,-1,owner.position(),owner.getLookAngle()),owner);
    }
    public static void primary(ServerPlayer owner,long cast){
        long tick=owner.level().getGameTime();NetworkHandler.sendToTrackingEntityAndSelf(
            new SongOfFlameFxPacket(PRIMARY,owner.getId(),cast,tick,tick,-1,-1,owner.getEyePosition(),owner.getLookAngle()),owner);
    }
    public static void carrier(GuardianSkillProjectileEntity projectile,int phase,Vec3 point,Vec3 direction){
        if(!projectile.songSecondaryCarrier()||!(projectile.getOwner() instanceof ServerPlayer owner))return;
        long tick=projectile.level().getGameTime();NetworkHandler.sendToTrackingEntityAndSelf(new SongOfFlameFxPacket(
            phase,owner.getId(),projectile.castIdentity(),tick,tick,projectile.getId(),projectile.songTargetId(),point,direction),owner);
    }
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(SongOfFlameFxPacket p,IPayloadContext context){com.atlanticpho.destiny2mod.client.render.NativeSongOfFlamePresentation.receive(p);}
}
