package com.atlanticpho.destiny2mod.api.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/** 与 TACZ com.tacz.guns.api.util.LuaNbtAccessor 逐字一致（1.21.1 适配：getTag → DataComponents.CUSTOM_DATA）。 */
public final class LuaNbtAccessor {
    private final CompoundTag nbt;
    private final ItemStack stack;
    private final String[] path;
    public LuaNbtAccessor(CompoundTag nbt){this.nbt=nbt;stack=null;path=null;}
    private LuaNbtAccessor(ItemStack stack,String[] path){this.stack=stack;this.path=path;nbt=null;}
    public static LuaNbtAccessor from(ItemStack stack) {
        return new LuaNbtAccessor(stack,new String[0]);
    }

    private CompoundTag child(CompoundTag tag){
        for(var key:path)tag=tag.getCompound(key);
        return tag;
    }
    private CompoundTag read(){
        return stack==null?nbt:child(stack.getOrDefault(DataComponents.CUSTOM_DATA,CustomData.EMPTY).getUnsafe());
    }
    public CompoundTag nbt(){return stack==null?nbt:read().copy();}
    private void write(java.util.function.Consumer<CompoundTag> change){
        if(stack==null)change.accept(nbt);
        else CustomData.update(DataComponents.CUSTOM_DATA,stack,root->change.accept(child(root)));
    }
    public static LuaNbtAccessor from(CompoundTag nbt) {
        return new LuaNbtAccessor(nbt);
    }

    public boolean contains(String key) {
        return read().contains(key);
    }

    public boolean contains(String key, int type) {
        return read().contains(key, type);
    }

    public LuaNbtAccessor newCompoundTag() {
        return new LuaNbtAccessor(new CompoundTag());
    }

    public int getInt(String key) {
        return read().getInt(key);
    }

    public double getDouble(String key) {
        return read().getDouble(key);
    }

    public float getFloat(String key) {
        return read().getFloat(key);
    }

    public long getLong(String key) {
        return read().getLong(key);
    }

    public String getString(String key) {
        return read().getString(key);
    }

    public boolean getBoolean(String key) {
        return read().getBoolean(key);
    }

    public LuaNbtAccessor getCompound(String key) {
        if (!read().contains(key, 10)) {
            return null;
        }
        if(stack==null)return LuaNbtAccessor.from(nbt.getCompound(key));
        var nested=java.util.Arrays.copyOf(path,path.length+1);nested[path.length]=key;
        return new LuaNbtAccessor(stack,nested);
    }

    public void putInt(String key, int value) {
        write(tag->tag.putInt(key,value));
    }

    public void putDouble(String key, double value) {
        write(tag->tag.putDouble(key,value));
    }

    public void putFloat(String key, float value) {
        write(tag->tag.putFloat(key,value));
    }

    public void putLong(String key, long value) {
        write(tag->tag.putLong(key,value));
    }

    public void putString(String key, String value) {
        write(tag->tag.putString(key,value));
    }

    public void putBoolean(String key, boolean value) {
        write(tag->tag.putBoolean(key,value));
    }

    public void putCompound(String key, LuaNbtAccessor value) {
        if (value != null) {
            var nested=value.read().copy();
            write(tag->tag.put(key,nested));
        }
    }
}
