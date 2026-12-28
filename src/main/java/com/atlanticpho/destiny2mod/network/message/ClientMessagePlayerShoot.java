package com.atlanticpho.destiny2mod.network.message;

import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One weapon-bound shot; offset is relative to the server shooter, never a client world position. */
public record ClientMessagePlayerShoot(long timestamp, net.minecraft.world.phys.Vec3 muzzleViewOffset,
        boolean thirdPerson,ResourceLocation gunId,int selectedSlot,String weaponInstance) implements CustomPacketPayload {
    public static final Type<ClientMessagePlayerShoot> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("destiny2mod", "client_player_shoot"));
    public static final StreamCodec<FriendlyByteBuf, ClientMessagePlayerShoot> STREAM_CODEC = StreamCodec.ofMember(ClientMessagePlayerShoot::encode, ClientMessagePlayerShoot::decode);

    public static void encode(ClientMessagePlayerShoot message, FriendlyByteBuf buf) {
        buf.writeLong(message.timestamp);
        buf.writeBoolean(message.thirdPerson);buf.writeResourceLocation(message.gunId);
        buf.writeByte(message.selectedSlot);buf.writeUtf(message.weaponInstance,64);
        buf.writeBoolean(message.muzzleViewOffset!=null);
        if(message.muzzleViewOffset!=null){buf.writeDouble(message.muzzleViewOffset.x);buf.writeDouble(message.muzzleViewOffset.y);buf.writeDouble(message.muzzleViewOffset.z);}
    }

    public static ClientMessagePlayerShoot decode(FriendlyByteBuf buf) {
        long time=buf.readLong();
        boolean third=buf.readBoolean();var gun=buf.readResourceLocation();int slot=buf.readUnsignedByte();String instance=buf.readUtf(64);
        return new ClientMessagePlayerShoot(time,buf.readBoolean()?new net.minecraft.world.phys.Vec3(buf.readDouble(),buf.readDouble(),buf.readDouble()):null,third,gun,slot,instance);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static boolean matchesWeapon(ServerPlayer player,ResourceLocation gunId,int selectedSlot,String weaponInstance) {
        var stack=player.getMainHandItem();var gun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        return selectedSlot>=0&&selectedSlot<9&&player.getInventory().selected==selectedSlot&&gun!=null
            &&gunId.equals(gun.getGunId(stack))
            &&weaponInstance.equals(com.atlanticpho.destiny2mod.combat.ShotContext.weaponId(stack));
    }
    /** Must run on the server thread, after preceding vanilla movement packets. */
    public void apply(ServerPlayer entity) {apply(entity,System.nanoTime());}
    private void apply(ServerPlayer entity,long receivedAt) {
        long processing=System.nanoTime();
        if(!matchesWeapon(entity,gunId,selectedSlot,weaponInstance)){
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug("Shot {} refused: equipment changed",timestamp);
            reply(entity,false);return;
        }
        var operator=IGunOperator.fromLivingEntity(entity);var data=operator.getDataHolder();
        data.shotMuzzleViewOffset=com.atlanticpho.destiny2mod.combat.ProjectileMuzzle.valid(muzzleViewOffset,thirdPerson)?muzzleViewOffset:null;
        data.shotMuzzleThirdPerson=thirdPerson;
        try{
            var result=operator.shootReceived(entity::getXRot,entity::getYRot,receivedAt);

            if(result!=com.atlanticpho.destiny2mod.api.entity.ShootResult.SUCCESS)
                com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.debug("Shot {} refused for {}: {}",timestamp,gunId,result);
            reply(entity,result==com.atlanticpho.destiny2mod.api.entity.ShootResult.SUCCESS);
        }
        finally{data.shotMuzzleViewOffset=null;data.shotMuzzleThirdPerson=false;}
    }
    private void reply(ServerPlayer player,boolean accepted){
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new ShotReceipt(timestamp,accepted),player);
    }
    public static void handle(ClientMessagePlayerShoot message, IPayloadContext context) {
        // Never decode an authoritative time from a client packet.
        long receivedAt=System.nanoTime();
        context.enqueueWork(() -> {
            if(context.flow().isServerbound()&&context.player() instanceof ServerPlayer entity)message.apply(entity,receivedAt);
        });
    }
}
