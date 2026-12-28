package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import java.util.*;

/** Each actual selected item retains its independent3F70 component. MC health,
 * native damage categories and the source feedback runtime remain separate. */
public final class NativeHunterSolarKnifeDamage {
    public record Event(long inventoryHash,long cast,long tick,int controller,int component,boolean mcPrecision){}
    public record Hit(int target,Event event,boolean accepted){}

    public static Event event(long hash,long cast,long tick,boolean mcPrecision){
        if(hash==4016776974L)return new Event(hash,cast,tick,0x80C34624,0x80C377F4,mcPrecision);
        if(hash==4016776975L)return new Event(hash,cast,tick,0x80C345F5,0x80C345F4,mcPrecision);
        if(hash==4016776972L)return new Event(hash,cast,tick,0x80C34E17,0x80C34E15,mcPrecision);
        throw new IllegalArgumentException("No selected Hunter Solar Knife damage component");}
    public static boolean direct(ServerPlayer owner,long hash,long cast,LivingEntity target,float damage,Entity carrier,boolean mcPrecision){
        var event=event(hash,cast,owner.level().getGameTime(),mcPrecision);boolean accepted=SkillElementCombat.hurt(owner,target,ArmorStat.MELEE,GuardianElement.SOLAR,damage,carrier,event);

        return accepted;
    }
    private NativeHunterSolarKnifeDamage(){}
}
