package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import java.util.List;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Bounded presentation events emitted by server gameplay, with MC-adapter provenance.
 * The beam vector is an endpoint. Phantom Surge carries the clipped sweep in blocks per tick. */
public record GuardianElementEffectPacket(int ownerId,long inventoryHash,GuardianElement element,String phase,
    Vec3 position,Vec3 direction,float radius,int durationTicks,long eventId,long serverTick,boolean trackingReplay) implements CustomPacketPayload {
    public GuardianElementEffectPacket(int ownerId,long inventoryHash,GuardianElement element,String phase,
            Vec3 position,Vec3 direction,float radius,int durationTicks,long eventId,long serverTick){
        this(ownerId,inventoryHash,element,phase,position,direction,radius,durationTicks,eventId,serverTick,false);
    }
    public GuardianElementEffectPacket forTracking(){
        return new GuardianElementEffectPacket(ownerId,inventoryHash,element,phase,position,direction,radius,durationTicks,eventId,serverTick,true);
    }
    public static final List<String> PHASES=List.of("impact","field_start","field_stop","super_start","super_stop","beam","impact_stop","impact_child","impact_guided","field_charged","void_contact","field_trap","field_actor","void_shield_modified","impact_winter","wrath_prepare","wrath_hit","splinter_contact","splinter_stick","splinter_attached","splinter_attached_winter","splinter_crystal","splinter_crystal_winter");
    public static final Type<GuardianElementEffectPacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_element_effect"));
    public GuardianElementEffectPacket {
        if(ownerId<0||inventoryHash<=0||inventoryHash>0xffffffffL||element==null||!PHASES.contains(phase)
            ||!point(position)||!point(direction)||!Float.isFinite(radius)||radius<0||radius>16
            ||durationTicks<0||durationTicks>1200||eventId<=0||serverTick<0
            ||("beam".equals(phase)?position.distanceToSqr(direction)>128*128:direction.lengthSqr()>16*16))
            throw new IllegalArgumentException("Invalid elemental presentation event");
    }
    private static boolean point(Vec3 p){return p!=null&&Double.isFinite(p.x)&&Double.isFinite(p.y)&&Double.isFinite(p.z)
        &&Math.abs(p.x)<=30_000_000&&Math.abs(p.y)<=30_000_000&&Math.abs(p.z)<=30_000_000;}
    public static final StreamCodec<ByteBuf,GuardianElementEffectPacket> STREAM_CODEC=new StreamCodec<>() {
        public GuardianElementEffectPacket decode(ByteBuf b){
            try {
                int owner=ByteBufCodecs.VAR_INT.decode(b);long hash=ByteBufCodecs.VAR_LONG.decode(b);
                int element=ByteBufCodecs.VAR_INT.decode(b),phase=ByteBufCodecs.VAR_INT.decode(b);
                var elements=GuardianElement.values();
                if(element<0||element>=elements.length||phase<0||phase>=PHASES.size())throw new DecoderException("Unknown elemental effect");
                return new GuardianElementEffectPacket(owner,hash,elements[element],PHASES.get(phase),read(b),read(b),
                    b.readFloat(),ByteBufCodecs.VAR_INT.decode(b),ByteBufCodecs.VAR_LONG.decode(b),ByteBufCodecs.VAR_LONG.decode(b),b.readBoolean());
            }catch(IllegalArgumentException|IndexOutOfBoundsException e){throw new DecoderException("Invalid elemental effect",e);}
        }
        public void encode(ByteBuf b,GuardianElementEffectPacket p){
            ByteBufCodecs.VAR_INT.encode(b,p.ownerId);ByteBufCodecs.VAR_LONG.encode(b,p.inventoryHash);
            ByteBufCodecs.VAR_INT.encode(b,p.element.ordinal());ByteBufCodecs.VAR_INT.encode(b,PHASES.indexOf(p.phase));
            write(b,p.position);write(b,p.direction);b.writeFloat(p.radius);ByteBufCodecs.VAR_INT.encode(b,p.durationTicks);
            ByteBufCodecs.VAR_LONG.encode(b,p.eventId);ByteBufCodecs.VAR_LONG.encode(b,p.serverTick);b.writeBoolean(p.trackingReplay);
        }
    };
    private static Vec3 read(ByteBuf b){return new Vec3(b.readDouble(),b.readDouble(),b.readDouble());}
    private static void write(ByteBuf b,Vec3 p){b.writeDouble(p.x);b.writeDouble(p.y);b.writeDouble(p.z);}
    public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void handle(GuardianElementEffectPacket p,IPayloadContext c){com.atlanticpho.destiny2mod.client.effects.GuardianElementEffects.receive(p.ownerId,p.inventoryHash,p.element,p.phase,p.position,p.direction,p.radius,p.durationTicks,p.eventId,p.serverTick,p.trackingReplay);}
}
