package com.atlanticpho.destiny2mod.network;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.codec.*;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** One owner-only snapshot binds every saved branch to its skills; it never restores cast budgets. */
public record GuardianLoadoutStatePacket(GuardianElement equipped,List<Branch> branches,String notice) implements CustomPacketPayload {
    public record Branch(GuardianLoadout configuration,SkillLoadoutPacket skills) {
        public Branch {
            if(configuration.guardianClass().ordinal()!=skills.guardianClass())throw new IllegalArgumentException("Branch skill class mismatch");
        }
    }
    public GuardianLoadoutStatePacket {
        branches=List.copyOf(branches);
        if(branches.size()!=GuardianElement.values().length)throw new IllegalArgumentException("Expected all Guardian branches");
        var kind=branches.get(0).configuration().guardianClass();
        for(int i=0;i<branches.size();i++){
            var value=branches.get(i).configuration();
            if(value.guardianClass()!=kind||value.element().ordinal()!=i)throw new IllegalArgumentException("Invalid saved branch order or class");
        }
    }
    public Branch active(){return branches.get(equipped.ordinal());}
    public GuardianLoadout loadout(){return active().configuration();}
    public static final Type<GuardianLoadoutStatePacket> TYPE=new Type<>(ResourceLocation.parse("destiny2mod:guardian_loadout_state"));
    public static final StreamCodec<ByteBuf,GuardianLoadoutStatePacket> STREAM_CODEC=new StreamCodec<>() {
        @Override public GuardianLoadoutStatePacket decode(ByteBuf buffer){
            var elements=GuardianElement.values();
            var classes=GuardianClass.values();
            int element=ByteBufCodecs.VAR_INT.decode(buffer);
            if(element<0||element>=elements.length)throw new IllegalArgumentException("Invalid equipped branch");
            var branches=new ArrayList<Branch>(elements.length);
            for(var ignored:elements)branches.add(new Branch(readLoadout(buffer,classes,elements),SkillLoadoutPacket.STREAM_CODEC.decode(buffer)));
            return new GuardianLoadoutStatePacket(elements[element],branches,ByteBufCodecs.STRING_UTF8.decode(buffer));
        }
        @Override public void encode(ByteBuf buffer,GuardianLoadoutStatePacket value){
            ByteBufCodecs.VAR_INT.encode(buffer,value.equipped.ordinal());
            for(var branch:value.branches){writeLoadout(buffer,branch.configuration);SkillLoadoutPacket.STREAM_CODEC.encode(buffer,branch.skills);}
            ByteBufCodecs.STRING_UTF8.encode(buffer,value.notice);
        }
    };
    private static GuardianLoadout readLoadout(ByteBuf buffer,GuardianClass[] classes,GuardianElement[] elements){
            int kind=ByteBufCodecs.VAR_INT.decode(buffer),element=ByteBufCodecs.VAR_INT.decode(buffer);
            if(kind<0||kind>=classes.length||element<0||element>=elements.length)
                throw new IllegalArgumentException("Invalid Guardian configuration identity");
            var aspects=List.of(ByteBufCodecs.VAR_LONG.decode(buffer),ByteBufCodecs.VAR_LONG.decode(buffer));
            int count=ByteBufCodecs.VAR_INT.decode(buffer);
            if(count<0||count>GuardianLoadout.MAX_FRAGMENTS)throw new IllegalArgumentException("Invalid fragment count");
            var fragments=new ArrayList<Long>(count);for(int i=0;i<count;i++)fragments.add(ByteBufCodecs.VAR_LONG.decode(buffer));
            return new GuardianLoadout(classes[kind],elements[element],aspects,fragments);
    }
    private static void writeLoadout(ByteBuf buffer,GuardianLoadout loadout){
            ByteBufCodecs.VAR_INT.encode(buffer,loadout.guardianClass().ordinal());ByteBufCodecs.VAR_INT.encode(buffer,loadout.element().ordinal());
            for(long hash:loadout.aspects())ByteBufCodecs.VAR_LONG.encode(buffer,hash);
            ByteBufCodecs.VAR_INT.encode(buffer,loadout.fragments().size());for(long hash:loadout.fragments())ByteBufCodecs.VAR_LONG.encode(buffer,hash);
    }
    @Override public Type<? extends CustomPacketPayload> type(){return TYPE;}
    public static void send(ServerPlayer player,String notice){if(GuardianLoadouts.canSynchronize(player))NetworkHandler.sendToClientPlayer(GuardianSkillSelection.snapshot(player,notice),player);}
    public static void handle(GuardianLoadoutStatePacket packet,IPayloadContext context){
        context.enqueueWork(()->com.atlanticpho.destiny2mod.client.GuardianSkillClient.receive(packet));
    }
}
