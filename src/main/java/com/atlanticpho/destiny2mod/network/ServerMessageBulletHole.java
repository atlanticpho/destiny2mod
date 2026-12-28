package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.render.BulletHoleRenderer;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端 -> 客户端：弹孔 decal。
 * 同曳光：子弹实体在客户端可能同 tick 消亡，客户端侧 onHitBlock 不可靠，
 * 由服务端命中方块时广播命中点与面法线，客户端本地记录弹孔。
 */
public record ServerMessageBulletHole(Vec3 pos, Vec3 normal) implements CustomPacketPayload {
    public static final Type<ServerMessageBulletHole> TYPE =
        new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, "bullet_hole"));

    public static final StreamCodec<ByteBuf, ServerMessageBulletHole> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public ServerMessageBulletHole decode(ByteBuf buf) {
            Vec3 pos = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            Vec3 normal = new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
            return new ServerMessageBulletHole(pos, normal);
        }

        @Override
        public void encode(ByteBuf buf, ServerMessageBulletHole p) {
            buf.writeDouble(p.pos().x);
            buf.writeDouble(p.pos().y);
            buf.writeDouble(p.pos().z);
            buf.writeDouble(p.normal().x);
            buf.writeDouble(p.normal().y);
            buf.writeDouble(p.normal().z);
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(ServerMessageBulletHole packet, IPayloadContext context) {
        BulletHoleRenderer.addBulletHole(packet.pos(), packet.normal());
    }
}
