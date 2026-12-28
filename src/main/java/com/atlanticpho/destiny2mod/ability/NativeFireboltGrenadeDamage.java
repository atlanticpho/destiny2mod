package com.atlanticpho.destiny2mod.ability;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import java.util.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

/** Firebolt's own terminal9 delivery, distinct from Fusion's Work29 event.
 * C2FCAC/29A3+70 and C2FCAB/terminal14 share the C2FCFB base plus a
 * 29D8 row selecting C2FD1F. Its C2FD01 terminal9 resolves C2FCFF.
 * MC supplies the real swept contact and health amount; source3F70 floats
 * are not converted directly to MC health. This does not recover the native
 * target factory's bound inputs or the entire3F70 status runtime. */
public final class NativeFireboltGrenadeDamage {
    public static final long INVENTORY_HASH=2202441959L;
    public record Source(int controller,int component,int payloadSchema){}
    private static final Source PARENT=new Source(0x80C2FCAB,0x80C2FCA9,0x80803FC7);
    private static final Source BOLT=new Source(0x80C2FD01,0x80C2FCFF,0x80803FB6);
    // Explicit MC terminal-delivery guard. Native BDE460 also checks the
    // per-target358 mask before dispatching kind9; its entire snapshot is
    // not manufactured here. Weak entity keys retire with the real child.
    private static final Map<GuardianSkillProjectileEntity,Set<UUID>> DELIVERED=new WeakHashMap<>();
    public static Source source(boolean derived){return derived?BOLT:PARENT;}
    public static boolean hit(ServerPlayer owner,LivingEntity target,GuardianSkillProjectileEntity bolt,float mcDamage){
        if(bolt.inventoryHash()!=INVENTORY_HASH||bolt.payload()==null
                ||!bolt.payload().kind().equals("grenade_child")||!bolt.isDerivedProjectile())
            throw new IllegalArgumentException("Firebolt terminal9 requires its real derived bolt");
        if(!Float.isFinite(mcDamage)||mcDamage<0)throw new IllegalArgumentException("Invalid MC Firebolt health amount");
        if(owner!=bolt.getOwner()||owner.level()!=bolt.level()||target.level()!=bolt.level()
                ||bolt.isRemoved()||!target.isAlive()||!MeleeCombat.enemy(owner,target))return false;

        synchronized(DELIVERED){
            if(!DELIVERED.computeIfAbsent(bolt,k->new HashSet<>()).add(target.getUUID()))return false;
        }
        // The original child uses a contact terminal, with no Work29 sphere
        // or range curve to borrow from another grenade. The caller applies
        // the existing accepted MC status payload once if health accepts it.
        return NativeSolarGrenadeDamage.hit(owner,target,INVENTORY_HASH,bolt.castIdentity(),mcDamage,bolt);
    }
    private NativeFireboltGrenadeDamage(){}
}
