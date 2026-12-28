package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity;
import io.netty.buffer.ByteBuf;
import java.util.UUID;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Authoritative placed Arc effects from accepted hits and individual projectile phase edges. */
public record ArcGrenadeContactPacket(int owner,UUID ownerUuid,long paid,long inventory,Vec3 point,Kind kind,UUID subject,Vec3 direction,int targetId,int fieldAge,float distanceToBounds,float viewDot) implements CustomPacketPayload {
    public enum Kind { CONTACT, RECIPIENT, CHILD_TERMINAL, SPIKE_ENTER, SPIKE_EXIT, TRACKED_FIELD;
        boolean targeted(){return this==RECIPIENT||this==SPIKE_ENTER||this==SPIKE_EXIT;}
    }
    public static final Type<ArcGrenadeContactPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:arc_grenade_contact"));
    public static final StreamCodec<ByteBuf,ArcGrenadeContactPacket> STREAM_CODEC=new StreamCodec<>(){
        public ArcGrenadeContactPacket decode(ByteBuf buf){
            int owner=buf.readInt();
            var ownerUuid=new UUID(buf.readLong(),buf.readLong());
            long paid=buf.readLong(),inventory=buf.readLong();
            var point=new Vec3(buf.readDouble(),buf.readDouble(),buf.readDouble());
            var kind=Kind.values()[buf.readUnsignedByte()];
            var subject=kind==Kind.CONTACT?null:new UUID(buf.readLong(),buf.readLong());
            var direction=!kind.targeted()?new Vec3(buf.readFloat(),buf.readFloat(),buf.readFloat()):Vec3.ZERO;
            int target=kind.targeted()||kind==Kind.TRACKED_FIELD?buf.readInt():-1;
            int age=kind.targeted()?buf.readInt():-1;
            return new ArcGrenadeContactPacket(owner,ownerUuid,paid,inventory,point,kind,subject,direction,target,age,kind.targeted()?buf.readFloat():0,kind.targeted()?buf.readFloat():0);
        }
        public void encode(ByteBuf buf,ArcGrenadeContactPacket fact){
            buf.writeInt(fact.owner).writeLong(fact.ownerUuid.getMostSignificantBits()).writeLong(fact.ownerUuid.getLeastSignificantBits());
            buf.writeLong(fact.paid).writeLong(fact.inventory).writeDouble(fact.point.x).writeDouble(fact.point.y).writeDouble(fact.point.z);
            buf.writeByte(fact.kind.ordinal());
            if(fact.kind!=Kind.CONTACT)buf.writeLong(fact.subject.getMostSignificantBits()).writeLong(fact.subject.getLeastSignificantBits());
            if(!fact.kind.targeted())buf.writeFloat((float)fact.direction.x).writeFloat((float)fact.direction.y).writeFloat((float)fact.direction.z);
            if(fact.kind.targeted()||fact.kind==Kind.TRACKED_FIELD)buf.writeInt(fact.targetId);
            if(fact.kind.targeted())buf.writeInt(fact.fieldAge).writeFloat(fact.distanceToBounds).writeFloat(fact.viewDot);
        }
    };
    public static void send(ServerPlayer owner,PulseGrenadeEntity entity,Vec3 position){
        send(owner,entity.inventoryHash(),entity.paidCast(),position,entity.emissionDirection());
    }
    public static void send(ServerPlayer owner,long inventory,long paid,Vec3 position,Vec3 direction){
        if(paid<=0)return;
        nearby(owner,new ArcGrenadeContactPacket(owner.getId(),owner.getUUID(),paid,inventory,position,Kind.CONTACT,null,direction.normalize(),-1,-1,0,0));
    }
    public static void trackedField(ServerPlayer owner,PulseGrenadeEntity field){
        nearby(owner,new ArcGrenadeContactPacket(owner.getId(),owner.getUUID(),field.paidCast(),field.inventoryHash(),
            field.position(),Kind.TRACKED_FIELD,field.getUUID(),field.emissionDirection().normalize(),field.getId(),-1,0,0));
    }
    public static void childEnded(ServerPlayer owner,long inventory,long paid,UUID projectile,Vec3 point,Vec3 direction){
        nearby(owner,new ArcGrenadeContactPacket(owner.getId(),owner.getUUID(),paid,inventory,point,Kind.CHILD_TERMINAL,projectile,direction.normalize(),-1,-1,0,0));
    }
    private static void nearby(ServerPlayer owner,ArcGrenadeContactPacket fact){
        for(var viewer:owner.server.getPlayerList().getPlayers()){
            if(viewer.level()==owner.level()&&(viewer==owner||viewer.distanceToSqr(fact.point)<96*96)&&viewer.connection.hasChannel(TYPE))
                NetworkHandler.sendToClientPlayer(fact,viewer);
        }
    }
    public static void spikeExposure(net.minecraft.server.level.ServerLevel level,ServerPlayer owner,long inventory,long field,
            net.minecraft.world.entity.LivingEntity subject,boolean entered,java.util.Set<UUID> viewers){
        var packet=new ArcGrenadeContactPacket(owner.getId(),owner.getUUID(),field,inventory,subject.position(),
                entered?Kind.SPIKE_ENTER:Kind.SPIKE_EXIT,subject.getUUID(),Vec3.ZERO,subject.getId(),-1,0,0);
        for(var viewer:level.players()){
            if(!viewer.connection.hasChannel(TYPE))continue;
            if(entered){
                if(viewer!=owner&&viewer.distanceToSqr(subject.position())>=96*96)continue;
                viewers.add(viewer.getUUID());
            }else if(!viewers.contains(viewer.getUUID()))continue;
            NetworkHandler.sendToClientPlayer(packet,viewer);
        }
    }
    public static void selectedRecipient(ServerPlayer owner,long inventory,long paid,net.minecraft.world.entity.LivingEntity target,Vec3 origin,int fieldAge){
        if(paid<=0)return;
        var toOrigin=origin.subtract(target.getEyePosition());
        var forward=target.getLookAngle();
        float dot=(float)(toOrigin.lengthSqr()==0?forward.dot(forward):forward.dot(toOrigin.normalize()));
        float distance=(float)Math.sqrt(target.getBoundingBox().distanceToSqr(origin));
        var hit=new ArcGrenadeContactPacket(owner.getId(),owner.getUUID(),paid,inventory,origin,Kind.RECIPIENT,target.getUUID(),Vec3.ZERO,
                target.getId(),fieldAge,distance,dot);
        if(inventory==ArcPulseImpactPacket.INVENTORY_HASH&&fieldAge>=0)
            com.atlanticpho.destiny2mod.ability.NativeArcPulseEvents.recipient(hit);
        else nearby(owner,hit);
    }
    public Type<ArcGrenadeContactPacket> type(){return TYPE;}
    public static void handle(ArcGrenadeContactPacket fact,IPayloadContext ctx){
        com.atlanticpho.destiny2mod.client.render.NativeArcGrenadePhases.contact(fact);
    }
}
