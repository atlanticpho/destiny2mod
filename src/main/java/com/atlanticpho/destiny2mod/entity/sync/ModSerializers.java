package com.atlanticpho.destiny2mod.entity.sync;

import com.atlanticpho.destiny2mod.api.entity.ReloadState;
import com.atlanticpho.destiny2mod.entity.sync.core.IDataSerializer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

/** 与 TACZ com.tacz.guns.entity.sync.ModSerializers 逐字一致。 */
public class ModSerializers {
    private static ReloadState.StateType phase(int ordinal) {
        var phases = ReloadState.StateType.values();
        if (ordinal < 0 || ordinal >= phases.length) throw new IllegalArgumentException("Unknown reload phase " + ordinal);
        return phases[ordinal];
    }

    public static final IDataSerializer<ReloadState> RELOAD_STATE = new IDataSerializer<>() {
        @Override
        public void write(FriendlyByteBuf buf, ReloadState value) {
            buf.writeInt(value.getStateType().ordinal());
            buf.writeLong(value.getCountDown());
        }

        @Override
        public ReloadState read(FriendlyByteBuf buf) {
            ReloadState state = new ReloadState();
            state.setStateType(phase(buf.readInt()));
            state.setCountDown(buf.readLong());
            return state;
        }

        @Override
        public Tag write(ReloadState value) {
            CompoundTag tag = new CompoundTag();
            tag.putInt("StateType", value.getStateType().ordinal());
            tag.putLong("CountDown", value.getCountDown());
            return tag;
        }

        @Override
        public ReloadState read(Tag nbt) {
            if (!(nbt instanceof CompoundTag tag) || !tag.contains("StateType", Tag.TAG_INT))
                throw new IllegalArgumentException("Missing reload phase");
            ReloadState state = new ReloadState();
            state.setStateType(phase(tag.getInt("StateType")));
            state.setCountDown(tag.getLong("CountDown"));
            return state;
        }
    };
}
