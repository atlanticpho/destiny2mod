package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Accepted action survives the inventory replacement on the consuming hit. */
public record ServerEffigyAction(int entity,long start,Move move,float energy) implements CustomPacketPayload {
    public enum Move { LIGHT_LEFT, LIGHT_RIGHT, AIR_LIGHT, GROUND_SLAM, AIR_SLAM, SLAM_IMPACT }
    public static final Type<ServerEffigyAction> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"effigy_action"));
    public static final StreamCodec<ByteBuf,ServerEffigyAction> CODEC=new StreamCodec<>(){
        public ServerEffigyAction decode(ByteBuf b){
            int entity=b.readInt();long start=b.readLong();
            Move move=switch(b.readUnsignedByte()){
                case 0 -> Move.LIGHT_LEFT;
                case 1 -> Move.LIGHT_RIGHT;
                case 2 -> Move.AIR_LIGHT;
                case 3 -> Move.GROUND_SLAM;
                case 4 -> Move.AIR_SLAM;
                case 5 -> Move.SLAM_IMPACT;
                default -> throw new io.netty.handler.codec.DecoderException("Unknown Effigy action");
            };
            return new ServerEffigyAction(entity,start,move,b.readFloat());
        }
        public void encode(ByteBuf b,ServerEffigyAction a){
            b.writeInt(a.entity).writeLong(a.start).writeByte(a.move.ordinal()).writeFloat(a.energy);
        }
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void publish(ServerPlayer player,Move move){
        NetworkHandler.sendToPlayersNear(player.serverLevel(),player.position(),
                new ServerEffigyAction(player.getId(),player.level().getGameTime(),move,
                        com.atlanticpho.destiny2mod.combat.SourceEffigyOrbCombat.energyFraction(player.getMainHandItem())));
    }
    public static void handle(ServerEffigyAction packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.animation.SourceEffigyMotion.receive(packet);
    }
}
