package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.NativeRoamingSupers;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Separate skill identity prevents an Arc selection index from identifying a different element's super. */
public record GuardianRoamingSuperStatePacket(int entityId,long inventoryHash,long castId,int remaining,int maximum,
    boolean blocking,boolean charging,int ammo,String behaviour,boolean consumesWeapons,long serverTick,long chargeStart,NativeRoamingSupers.VoidAction action,long actionStart) implements CustomPacketPayload {
    public static final Type<GuardianRoamingSuperStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_roaming_super"));
    public GuardianRoamingSuperStatePacket {
        if(entityId<0||inventoryHash<0||inventoryHash>0xffffffffL||castId<0||remaining<0||remaining>1200||maximum<0||maximum>1200
            ||remaining>maximum||ammo<0||ammo>128||behaviour==null||behaviour.length()>40||!behaviourName(behaviour)||serverTick<0||action==null||actionStart>serverTick||(action==NativeRoamingSupers.VoidAction.NONE?actionStart!=-1:actionStart<0)
            ||(charging?chargeStart<0||chargeStart>serverTick:chargeStart!=-1))
            throw new IllegalArgumentException("Invalid roaming super state");
    }
    private static boolean behaviourName(String value){
        for(int i=0;i<value.length();i++){
            char c=value.charAt(i);
            if(c!='_'&&(c<'a'||c>'z'))return false;
        }
        return true;
    }
    private static final StreamCodec<ByteBuf,String> BEHAVIOUR=ByteBufCodecs.stringUtf8(40);
    public static final StreamCodec<ByteBuf,GuardianRoamingSuperStatePacket> STREAM_CODEC=new StreamCodec<>() {
        public GuardianRoamingSuperStatePacket decode(ByteBuf b){try{return new GuardianRoamingSuperStatePacket(ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),
            ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_INT.decode(b),b.readBoolean(),b.readBoolean(),ByteBufCodecs.VAR_INT.decode(b),BEHAVIOUR.decode(b),b.readBoolean(),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b)-1,NativeRoamingSupers.VoidAction.values()[b.readUnsignedByte()],ByteBufCodecs.VAR_LONG.decode(b)-1);}
            catch(IllegalArgumentException|IndexOutOfBoundsException e){throw new DecoderException("Invalid roaming super state",e);}}
        public void encode(ByteBuf b,GuardianRoamingSuperStatePacket p){ByteBufCodecs.VAR_INT.encode(b,p.entityId);ByteBufCodecs.VAR_LONG.encode(b,p.inventoryHash);ByteBufCodecs.VAR_LONG.encode(b,p.castId);
            ByteBufCodecs.VAR_INT.encode(b,p.remaining);ByteBufCodecs.VAR_INT.encode(b,p.maximum);b.writeBoolean(p.blocking);b.writeBoolean(p.charging);ByteBufCodecs.VAR_INT.encode(b,p.ammo);
            BEHAVIOUR.encode(b,p.behaviour);b.writeBoolean(p.consumesWeapons);ByteBufCodecs.VAR_LONG.encode(b,p.serverTick);ByteBufCodecs.VAR_LONG.encode(b,p.chargeStart+1);b.writeByte(p.action.ordinal());ByteBufCodecs.VAR_LONG.encode(b,p.actionStart+1);}
    };
    public static GuardianRoamingSuperStatePacket snapshot(ServerPlayer p){
        var s=NativeRoamingSupers.trackingState(p);
        return s==null?new GuardianRoamingSuperStatePacket(p.getId(),0,0,0,0,false,false,0,"",false,p.level().getGameTime(),-1,NativeRoamingSupers.VoidAction.NONE,-1)
            :new GuardianRoamingSuperStatePacket(p.getId(),s.inventoryHash(),s.castIdentity(),s.remainingTicks(),s.maximumTicks(),s.blocking(),s.charging(),s.ammo(),s.behaviour(),NativeRoamingSupers.consumesWeapons(p),p.level().getGameTime(),s.chargeStart(),s.action(),s.actionStart());
    }
    public static void send(ServerPlayer p){NetworkHandler.sendToTrackingEntityAndSelf(snapshot(p),p);}
    /** Terminal presentation only. No remaining budget or weapon lock. */
    public static void quakeEnd(ServerPlayer player,long cast){
        long now=player.level().getGameTime();
        NetworkHandler.sendToTrackingEntityAndSelf(new GuardianRoamingSuperStatePacket(player.getId(),0,cast,
            0,0,false,false,0,"",false,now,-1,NativeRoamingSupers.VoidAction.QUAKE_END,now),player);
    }
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianRoamingSuperStatePacket p,IPayloadContext c){c.enqueueWork(()->com.atlanticpho.destiny2mod.client.NativeRoamingSuperClient.receive(p));}
}
