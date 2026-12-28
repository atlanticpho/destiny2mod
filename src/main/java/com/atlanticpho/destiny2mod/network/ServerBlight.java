package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.item.IGun;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Authoritative impact, keyed by the target UUID for refreshes. */
public record ServerBlight(ResourceLocation gun,Vec3 point,int target,java.util.UUID identity,long end) implements CustomPacketPayload {
    public static final Type<ServerBlight> TYPE=new Type<>(ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID,"source_blight"));
    public static final StreamCodec<ByteBuf,ServerBlight> CODEC=new StreamCodec<>(){
        public ServerBlight decode(ByteBuf b){
            return new ServerBlight(ResourceLocation.STREAM_CODEC.decode(b),new Vec3(b.readDouble(),b.readDouble(),b.readDouble()),
                b.readInt(),new java.util.UUID(b.readLong(),b.readLong()),b.readLong());
        }
        public void encode(ByteBuf b,ServerBlight p){
            ResourceLocation.STREAM_CODEC.encode(b,p.gun);
            b.writeDouble(p.point.x).writeDouble(p.point.y).writeDouble(p.point.z).writeInt(p.target);
            b.writeLong(p.identity.getMostSignificantBits()).writeLong(p.identity.getLeastSignificantBits()).writeLong(p.end);
        }
    };
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    /** Visibility belongs to each live field. Re-entering observers receive the
     * original identity and deadline. A zero deadline explicitly ends a view. */
    public static final class Audience {
        private final java.util.Set<ServerPlayer> viewers = new java.util.HashSet<>();
        private final ServerBlight event,endEvent;
        public Audience(ServerPlayer owner,ItemStack stack,Vec3 point,net.minecraft.world.entity.LivingEntity target,long end){
            var gun=java.util.Objects.requireNonNull(IGun.getIGunOrNull(stack));
            event=new ServerBlight(gun.getGunId(stack),point,target==null?-1:target.getId(),
                    target==null?java.util.UUID.randomUUID():target.getUUID(),end);
            endEvent=new ServerBlight(event.gun,event.point,event.target,event.identity,0);
            update(owner.serverLevel(),point);
        }
        private void stop(ServerPlayer viewer){
            NetworkHandler.sendToClientPlayer(endEvent,viewer);
        }
        public void update(net.minecraft.server.level.ServerLevel level,Vec3 center){
            viewers.removeIf(p->p.hasDisconnected()||p.isRemoved()||p.level()!=level);
            for(var p:level.players()){
                if(p.distanceToSqr(center)<64*64){
                    if(viewers.add(p))NetworkHandler.sendToClientPlayer(event,p);
                }else if(viewers.remove(p))stop(p);
            }
        }
        public void close(net.minecraft.server.level.ServerLevel level){
            for(var p:viewers)if(!p.hasDisconnected()&&!p.isRemoved()&&p.level()==level)stop(p);
            viewers.clear();
        }
    }
    public static void handle(ServerBlight packet,IPayloadContext context){
        com.atlanticpho.destiny2mod.client.render.NativePerkParticles.receive(packet);
    }
}
