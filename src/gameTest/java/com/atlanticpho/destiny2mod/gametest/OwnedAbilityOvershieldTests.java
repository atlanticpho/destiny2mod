package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.SourcePerkBridge;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Actual damage-event consumption; no client or native shield-VFX claim. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class OwnedAbilityOvershieldTests {
    @GameTest(template="empty",timeoutTicks=40) public static void damageConsumesOwnedRemainingAndClearPreservesLaterWeaponGrant(GameTestHelper h){
        var owner=player(h);
        try {
            var bridge=new SourcePerkBridge();bridge.overshield(owner,10,160);
            float weaponBefore=SourcePerkBridge.overshieldAmount(owner);
            SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.MELEE,20,160);
            float granted=SourcePerkBridge.overshieldAmount(owner);check(granted>weaponBefore,"separate melee grant exists");
            float healthBefore=owner.getHealth();
            owner.hurt(owner.damageSources().generic(),2);
            float damaged=SourcePerkBridge.overshieldAmount(owner);
            check(damaged<granted&&damaged>weaponBefore,"real LivingDamageEvent consumes part of owned shield first: granted="+granted+" damaged="+damaged+" weapon="+weaponBefore);
            close(damaged,granted-.6f,"actual two-point PvE hit consumes .6 overshield under the existing 70% resistance policy");
            close(owner.getHealth(),healthBefore,"overshield absorbs this accepted hit before health");
            bridge.overshield(owner,15,160);float withLaterWeapon=SourcePerkBridge.overshieldAmount(owner);
            check(withLaterWeapon>damaged,"later weapon grant is independently retained");
            SourcePerkBridge.clearAbilityOvershield(owner,ArmorStat.MELEE);
            close(SourcePerkBridge.overshieldAmount(owner),15*owner.getMaxHealth()/200,"clear removes only owned remaining; later weapon amount survives");
            SourcePerkBridge.clearAbilityOvershield(owner,ArmorStat.MELEE);
            close(SourcePerkBridge.overshieldAmount(owner),15*owner.getMaxHealth()/200,"repeated clear cannot subtract weapon shield");
        }finally{SourcePerkBridge.clear(owner);owner.discard();}h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=40) public static void aggregateCapAndElementIdentityAreEnforcedWithoutClearingWeapon(GameTestHelper h){
        var owner=player(h);
        try {
            new SourcePerkBridge().overshield(owner,10,160);
            SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.MELEE,30,160);
            SourcePerkBridge.addAbilityOvershield(owner,ArmorStat.MELEE,30,160);
            close(SourcePerkBridge.overshieldAmount(owner),45*owner.getMaxHealth()/200,"cumulative owned+weapon never exceeds current aggregate cap");
            owner.getAttribute(Attributes.MAX_HEALTH).setBaseValue(10);owner.setHealth(owner.getMaxHealth());
            float reduced=SourcePerkBridge.overshieldAmount(owner);
            close(reduced,45*owner.getMaxHealth()/200,"health decrease truncates real stored shield to its new cap");
            owner.hurt(owner.damageSources().generic(),2);
            float afterDamage=SourcePerkBridge.overshieldAmount(owner);
            check(afterDamage<reduced,"real damage reduces the truncated cap instead of exposing latent excess: cap="+reduced+" damaged="+afterDamage);
            close(afterDamage,reduced-.6f,"actual damage consumes truncated stored shield without exposing latent capacity");
            owner.getAttribute(Attributes.MAX_HEALTH).setBaseValue(20);owner.setHealth(owner.getMaxHealth());
            close(SourcePerkBridge.overshieldAmount(owner),afterDamage,"raising max health cannot resurrect discarded excess shield");
            owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.SOLAR));
            close(SourcePerkBridge.overshieldAmount(owner),10*owner.getMaxHealth()/200,"element switch immediately invalidates owned bucket only");
            owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.VOID));
            close(SourcePerkBridge.overshieldAmount(owner),10*owner.getMaxHealth()/200,"switching back cannot revive discarded owned shield");
        }finally{SourcePerkBridge.clear(owner);owner.discard();}h.succeed();
    }
    private static ServerPlayer player(GameTestHelper h){
        var id=UUID.randomUUID();var profile=new GameProfile(id,"Own"+id.toString().substring(0,8));
        // NeoForge FakePlayer.isInvulnerableTo() always returns true. Use its
        // no-network transport only; actual ServerPlayer.hurt must own damage.
        var transport=new FakePlayer(h.getLevel(),profile);
        var p=new ServerPlayer(h.getLevel().getServer(),h.getLevel(),profile,net.minecraft.server.level.ClientInformation.createDefault()){@Override public boolean hasDisconnected(){return false;}};
        p.connection=transport.connection;
        p.setGameMode(GameType.SURVIVAL);p.setNoGravity(true);p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,180,2))));
        try{var immunity=ServerPlayer.class.getDeclaredField("spawnInvulnerableTime");immunity.setAccessible(true);immunity.setInt(p,0);}
        catch(ReflectiveOperationException failure){throw new IllegalStateException("Cannot remove fixture spawn immunity",failure);}
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.HUNTER);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.HUNTER,GuardianElement.VOID));
        p.setData(ModAttachmentTypes.PLAYER_SHIELD.get(),0f);p.setData(ModAttachmentTypes.SHIELD_RECHARGE_DELAY.get(),100);
        h.getLevel().addNewPlayer(p);return p;
    }
    private static void close(float actual,float expected,String reason){check(Math.abs(actual-expected)<.0001f,reason+" actual="+actual+" expected="+expected);}
    private static void check(boolean value,String reason){if(!value)throw new GameTestAssertException(reason);}
    private OwnedAbilityOvershieldTests(){}
}
