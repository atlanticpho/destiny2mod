package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.ArmorStat;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.combat.SkillElementCombat;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

/** Direct server-adapter status tests with real world-clock burn damage.
 * These do not claim native action, particle, or client visual acceptance. */
@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class SkillElementChannelOwnershipTests {
    @GameTest(template="empty",timeoutTicks=50)
    public static void clearingSuperPreservesGrenadeBurnUntilFullOwnerClear(GameTestHelper h){
        var owner=player(h,280);var target=target(h,owner.position().add(0,0,3));
        long started=h.getLevel().getGameTime();float initial=target.getHealth();
        try{
            SkillElementCombat.scorch(owner,target,40,ArmorStat.GRENADE);
            SkillElementCombat.scorch(owner,target,10,ArmorStat.SUPER);
            SkillElementCombat.volatileMark(owner,target,80,ArmorStat.SUPER);
            check(SkillElementCombat.scorched(target)&&SkillElementCombat.volatileMarked(target),"both channels are admitted before retirement");
            SkillElementCombat.clear(owner,ArmorStat.SUPER);
            check(SkillElementCombat.scorched(target)&&!SkillElementCombat.volatileMarked(target),"SUPER retirement keeps GRENADE scorch and removes only SUPER volatile");
            h.runAfterDelay(11,()->{
                try{
                    check(h.getLevel().getGameTime()>=started+11,"burn check advances the real world clock");
                    check(target.getHealth()<initial,"remaining GRENADE scorch causes real server damage after SUPER retirement");
                    check(SkillElementCombat.scorched(target)&&!SkillElementCombat.volatileMarked(target),"grenade contribution remains before full owner clear");
                    SkillElementCombat.clear(owner);
                    check(!SkillElementCombat.scorched(target)&&!SkillElementCombat.volatileMarked(target)&&SkillElementCombat.debuffCount(target)==0,"full owner clear removes both status queries");
                    float clearedHealth=target.getHealth();long clearedAt=h.getLevel().getGameTime();
                    h.runAfterDelay(11,()->{
                        try{
                            check(h.getLevel().getGameTime()>=clearedAt+11,"post-clear check also advances the real world clock");
                            close(target.getHealth(),clearedHealth,"full clear stops the next scheduled burn damage");
                            check(!SkillElementCombat.scorched(target)&&!SkillElementCombat.volatileMarked(target)&&SkillElementCombat.debuffCount(target)==0,"cleared status cannot reappear on later server ticks");
                        }finally{cleanup(owner,target);}h.succeed();
                    });
                }catch(RuntimeException|Error failure){cleanup(owner,target);throw failure;}
            });
        }catch(RuntimeException|Error failure){cleanup(owner,target);throw failure;}
    }

    @GameTest(template="empty",timeoutTicks=35)
    public static void clearingOneOwnerPreservesAnotherOwnersActualBurn(GameTestHelper h){
        var first=player(h,284);var second=player(h,284);second.setPos(first.position().add(3,0,0));
        var target=target(h,first.position().add(0,0,3));float initial=target.getHealth();long started=h.getLevel().getGameTime();
        try{
            SkillElementCombat.scorch(first,target,40,ArmorStat.GRENADE);
            SkillElementCombat.volatileMark(first,target,80,ArmorStat.SUPER);
            SkillElementCombat.scorch(second,target,20,ArmorStat.SUPER);
            SkillElementCombat.clear(first);
            check(SkillElementCombat.scorched(target)&&!SkillElementCombat.volatileMarked(target),"retiring owner A leaves owner B scorch while removing A volatile");
            h.runAfterDelay(11,()->{
                try{
                    check(h.getLevel().getGameTime()>=started+11&&target.getHealth()<initial,"owner B still produces an actual world-clock burn after owner A is cleared");
                    SkillElementCombat.clear(second);
                    check(SkillElementCombat.debuffCount(target)==0,"retiring the last owner clears the aggregate status");
                }finally{cleanup(first,target);SkillElementCombat.clear(second);second.discard();}h.succeed();
            });
        }catch(RuntimeException|Error failure){cleanup(first,target);SkillElementCombat.clear(second);second.discard();throw failure;}
    }

    private static ServerPlayer player(GameTestHelper h,int height){
        var id=UUID.randomUUID();
        var owner=new FakePlayer(h.getLevel(),new GameProfile(id,"Channel"+id.toString().substring(0,8))){@Override public boolean hasDisconnected(){return false;}};
        owner.setGameMode(GameType.SURVIVAL);owner.setNoGravity(true);
        owner.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,height,1))));
        owner.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        owner.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.WARLOCK);
        owner.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(GuardianClass.WARLOCK,GuardianElement.SOLAR));
        h.getLevel().addNewPlayer(owner);return owner;
    }
    private static LivingEntity target(GameTestHelper h,Vec3 point){
        var target=EntityType.IRON_GOLEM.create(h.getLevel());target.setNoAi(true);target.setNoGravity(true);target.setPos(point);
        target.getAttribute(Attributes.MAX_HEALTH).setBaseValue(100);target.setHealth(100);h.getLevel().addFreshEntity(target);return target;
    }
    private static void cleanup(ServerPlayer owner,LivingEntity target){SkillElementCombat.clear(owner);owner.discard();target.discard();}
    private static void close(float actual,float expected,String reason){check(Math.abs(actual-expected)<.0001f,reason+" actual="+actual+" expected="+expected);}
    private static void check(boolean value,String reason){if(!value)throw new GameTestAssertException(reason);}
    private SkillElementChannelOwnershipTests(){}
}
