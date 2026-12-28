package com.atlanticpho.destiny2mod.network;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.*;
/** The five skill slots embedded in an authoritative branch snapshot. */
public record SkillLoadoutPacket(int guardianClass,int superType,int classAbility,int jump,int melee,int grenade) {
 public static final StreamCodec<ByteBuf,SkillLoadoutPacket> STREAM_CODEC=StreamCodec.composite(ByteBufCodecs.VAR_INT,SkillLoadoutPacket::guardianClass,ByteBufCodecs.VAR_INT,SkillLoadoutPacket::superType,ByteBufCodecs.VAR_INT,SkillLoadoutPacket::classAbility,ByteBufCodecs.VAR_INT,SkillLoadoutPacket::jump,ByteBufCodecs.VAR_INT,SkillLoadoutPacket::melee,ByteBufCodecs.VAR_INT,SkillLoadoutPacket::grenade,SkillLoadoutPacket::new);
}
