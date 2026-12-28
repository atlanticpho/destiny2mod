package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import java.util.ArrayList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** Server-owned configuration transactions. Switching never replenishes an ability budget. */
public final class GuardianLoadouts {
    private static final String SAVED="d2_guardian_branch_loadouts";
    public record Result(boolean accepted,String notice){}
    private static String key(GuardianClass kind,GuardianElement element){return kind.getSerializedName()+"/"+element.getSerializedName();}
    static void save(CompoundTag data,GuardianLoadout value){
        var saved=data.getCompound(SAVED);
        saved.put(key(value.guardianClass(),value.element()),GuardianLoadout.CODEC.encodeStart(NbtOps.INSTANCE,value).getOrThrow());
        data.put(SAVED,saved);
    }
    static GuardianLoadout saved(CompoundTag data,GuardianClass kind,GuardianElement element){
        var saved=data.getCompound(SAVED);String key=key(kind,element);
        if(!saved.contains(key,Tag.TAG_COMPOUND))return GuardianLoadout.empty(kind,element);
        var value=GuardianLoadout.CODEC.parse(NbtOps.INSTANCE,saved.getCompound(key)).getOrThrow();
        if(value.guardianClass()!=kind||value.element()!=element)throw new IllegalStateException("Saved branch identity mismatch: "+key);
        return GuardianSkillDefinitions.valid(value)?value:GuardianLoadout.empty(kind,element);
    }
    private static void storeCurrent(ServerPlayer p,GuardianLoadout value){
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),value);SolarPassives.changed(p,value);save(p.getPersistentData(),value);
    }
    static void copySelections(ServerPlayer previous,ServerPlayer replacement){
        var data=previous.getPersistentData();
        if(data.contains(SAVED,Tag.TAG_COMPOUND))replacement.getPersistentData().put(SAVED,data.getCompound(SAVED).copy());
    }
    public static boolean canSynchronize(ServerPlayer p){return GuardianPlayerInstances.canPublish(p);}
    public static boolean isArc(Player p){return p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()).element()==GuardianElement.ARC;}
    public static GuardianLoadout current(ServerPlayer p){
        var value=p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());var kind=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        if(value.guardianClass()!=kind){
            save(p.getPersistentData(),value);
            value=saved(p.getPersistentData(),kind,value.element());p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),value);SolarPassives.changed(p,value);
        }else if(!GuardianSkillDefinitions.valid(value)){
            value=GuardianLoadout.empty(kind,value.element());p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),value);SolarPassives.changed(p,value);
        }return value;
    }
    private static boolean editable(ServerPlayer p){return GuardianPlayerInstances.claim(p)&&p.isAlive()&&!p.isSpectator()
        &&p.getData(ModAttachmentTypes.CLASS_CHOSEN.get())&&p.containerMenu==p.inventoryMenu;}
    private static boolean busy(ServerPlayer p){return p.getData(ModAttachmentTypes.ABILITY_CAST.get())>0
        ||p.getData(ModAttachmentTypes.ARC_BUSY.get())>0||p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())>0;}
    private static Result reject(String notice){return new Result(false,notice);}
    public static Result selectElement(ServerPlayer p,GuardianElement element){
        if(element==null||!editable(p))return reject("当前无法切换分支");
        com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.initialize(p);
        var before=current(p);
        if(before.element()==element)return new Result(true,"分支未改变");
        var next=saved(p.getPersistentData(),p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),element);
        save(p.getPersistentData(),before);
        GuardianAbilities.cancel(p);
        com.atlanticpho.destiny2mod.armor.GuardianSlideEvents.cancelForAbility(p);
        p.setData(ModAttachmentTypes.AMPLIFIED.get(),0);p.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);
        p.setData(ModAttachmentTypes.ROCKET_LIFT_TICKS.get(),0);
        storeCurrent(p,next);
        com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.grantBranchDefaults(p,p.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get()));
        GuardianAbilities.sync(p);
        if(element.previewOnly())return new Result(true,"已装备"+element.label()+"配装，可配置 HUD 技能");
        boolean hunter=p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get())==com.atlanticpho.destiny2mod.armor.GuardianClass.HUNTER;
        String abilities="；在人物页右键分支图标配置技能";
        if(hunter)abilities+="；V 闪身";
        return new Result(true,element.label()+"分支已选择"+abilities);
    }
    public static Result selectAspect(ServerPlayer p,int slot,long hash){
        if(!editable(p)||busy(p))return reject("动作结束后再配置星相");
        if(slot<0||slot>=GuardianLoadout.ASPECT_SLOTS||hash<0||hash>GuardianLoadout.MAX_INVENTORY_HASH)return reject("无效星相槽或资源标识");
        var before=current(p);
        if(hash!=0&&GuardianSkillDefinitions.find(before.guardianClass(),before.element(),"aspect",hash).isEmpty())return reject("星相不属于当前职业和分支");
        if(hash!=0&&!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.learned(p,before.guardianClass(),before.element(),"aspect",hash))return reject("请先向艾寇拉学习该星相");
        var aspects=new ArrayList<>(before.aspects());
        if(hash!=0&&aspects.get(1-slot)==hash)return reject("不能重复装备同一星相");
        aspects.set(slot,hash);var next=new GuardianLoadout(before.guardianClass(),before.element(),aspects,before.fragments());
        if(!GuardianSkillDefinitions.valid(next))return reject("碎片容量不足；请先卸下碎片");
        storeCurrent(p,next);VoidPassives.changed(p,next);
        return new Result(true,hash==0?"星相已卸载":GuardianSkillDefinitions.runtimeAvailable(next,"aspect",hash)?"星相已配置":"星相已保存；效果尚未接入");
    }
    public static Result selectFragment(ServerPlayer p,long hash,boolean equip){
        return selectFragment(p,hash,equip,-1);
    }
    public static Result selectFragment(ServerPlayer p,long hash,boolean equip,int slot){
        if(!editable(p)||busy(p))return reject("动作结束后再配置碎片");
        if(hash<=0||hash>GuardianLoadout.MAX_INVENTORY_HASH)return reject("无效碎片资源标识");
        var before=current(p);var fragments=new ArrayList<>(before.fragments());
        if(GuardianSkillDefinitions.find(before.guardianClass(),before.element(),"fragment",hash).isEmpty())return reject("碎片不属于当前职业和分支");
        if(!equip){fragments.remove(hash);var reduced=new GuardianLoadout(before.guardianClass(),before.element(),before.aspects(),fragments);
            storeCurrent(p,reduced);VoidPassives.changed(p,reduced);return new Result(true,"碎片已卸载");}
        if(!com.atlanticpho.destiny2mod.sanctuary.learning.IkoraLearning.learned(p,before.guardianClass(),before.element(),"fragment",hash))return reject("请先向艾寇拉学习该碎片");
        if(slot>=GuardianSkillDefinitions.capacity(before))return reject("碎片容量不足");
        if(fragments.contains(hash))return new Result(true,"碎片已配置");
        if(slot>=0&&slot<fragments.size())fragments.set(slot,hash);
        else{
            if(fragments.size()>=GuardianLoadout.MAX_FRAGMENTS)return reject("碎片槽位已满");
            fragments.add(hash);
        }
        var next=new GuardianLoadout(before.guardianClass(),before.element(),before.aspects(),fragments);
        if(!GuardianSkillDefinitions.valid(next))return reject("碎片容量不足");
        storeCurrent(p,next);VoidPassives.changed(p,next);
        return new Result(true,GuardianSkillDefinitions.runtimeAvailable(next,"fragment",hash)?"碎片已配置":"碎片已保存；效果尚未接入");
    }
    private GuardianLoadouts(){}
}
