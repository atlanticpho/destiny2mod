package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.mojang.authlib.GameProfile;
import io.netty.buffer.Unpooled;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;
import net.neoforged.neoforge.network.handling.ServerPayloadContext;

@GameTestHolder("destiny2mod_native_melee") @PrefixGameTestTemplate(false)
public final class FourElementFoundationTests {
    @GameTest(template="empty",batch="guardian_hud_protocol")
    public static void previewBranchesRejectStaleClicksAndCannotSpendAbilities(GameTestHelper h){
        for(var kind:GuardianClass.values()){
            var p=player(h,kind,GuardianElement.ARC);
            try{
                var selectContext=new ServerPayloadContext(p.connection,SkillSelectionPacket.TYPE.id());
                var branchContext=new ServerPayloadContext(p.connection,GuardianLoadoutRequest.TYPE.id());
                for(var branch:List.of(GuardianElement.STRAND,GuardianElement.PRISMATIC)){
                    var previous=GuardianLoadouts.current(p);
                    GuardianLoadoutRequest.handle(new GuardianLoadoutRequest(GuardianLoadoutRequest.ELEMENT,0,branch.ordinal()),branchContext);
                    var shown=GuardianLoadouts.current(p);
                    check(shown.guardianClass()==kind&&shown.element()==branch,"Server element switch "+kind+"/"+branch);
                    var before=p.getPersistentData().copy();
                    check(GuardianBranchPreview.options(kind,branch,2).size()>1,"Need two legal movement selections");
                    SkillSelectionPacket.handle(new SkillSelectionPacket(shown,2,1),selectContext);
                    var saved=p.getPersistentData().copy();
                    check(!saved.equals(before),"Valid displayed choice must reach the server store");
                    SkillSelectionPacket.handle(new SkillSelectionPacket(previous,2,0),selectContext);
                    var other=kind==GuardianClass.TITAN?GuardianClass.HUNTER:GuardianClass.TITAN;
                    SkillSelectionPacket.handle(new SkillSelectionPacket(other,branch,2,0),selectContext);
                    check(saved.equals(p.getPersistentData()),"Stale branch or class wrote into the active loadout");
                    p.setData(ModAttachmentTypes.SUPER_CHARGE.get(),FistsRules.CHARGE);
                    for(var slot:AbilitySlot.values())GuardianAbilities.request(p,slot.ordinal());
                    check(p.getData(ModAttachmentTypes.SUPER_CHARGE.get())==FistsRules.CHARGE
                            &&p.getData(ModAttachmentTypes.SUPER_ACTIVE.get())==0&&p.getData(ModAttachmentTypes.ABILITY_CAST.get())==0
                            &&p.getData(ModAttachmentTypes.ARC_BUSY.get())==0&&p.getData(ModAttachmentTypes.ABILITY_COOLDOWN.get())==0
                            &&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==0&&p.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())==0,
                            "Display-only choice activated or consumed an ability "+kind+"/"+branch);
                }
            }finally{cleanup(p);}
        }
        h.succeed();
    }
    @GameTest(template="empty") public static void allBranchesExposeOnlyTheirMovementAndAcceptRealAirJump(GameTestHelper h){
        for(var kind:GuardianClass.values())for(var element:GuardianElement.values()){
            var p=player(h,kind,element);try{
                var choices=GuardianMobility.options(kind,element);
                long expected=GuardianSkillDefinitions.entries().stream().filter(e->e.guardianClass()==kind&&e.element()==element&&e.category().equals("movement")).count();
                if(element.previewOnly()){
                    check(choices.isEmpty()&&!GuardianBranchPreview.options(kind,element,2).isEmpty(),"preview movement options "+kind+"/"+element);
                    p.setOnGround(false);GuardianMovementEvents.requestJump(p);
                    check(p.getData(ModAttachmentTypes.AIR_JUMPS.get())==0,"preview jump must not consume an air use");
                    continue;
                }
                check(choices.size()==expected&&expected>=3,"catalog movement completeness "+kind+"/"+element);
                for(var option:choices)check(GuardianSkillDefinitions.find(kind,element,"movement",option.inventoryHash()).isPresent(),"no cross-branch movement identity");
                p.setOnGround(true);GuardianSkillSelection.select(p,2,0);
                p.setOnGround(false);p.setDeltaMovement(.04,.2,.03);GuardianMovementEvents.requestJump(p);
                check(p.getData(ModAttachmentTypes.AIR_JUMPS.get())==1,"real accepted jump consumes one air use "+kind+"/"+element);
                var channel=kind==GuardianClass.HUNTER?GuardianActionAuthority.Channel.HUNTER_JUMP:kind==GuardianClass.TITAN?GuardianActionAuthority.Channel.LIFT:GuardianActionAuthority.Channel.GLIDE;
                check(GuardianActionAuthority.tracking(p,channel)!=null,"real jump publishes the proper shared movement channel");
            }finally{cleanup(p);}
        }h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=30) public static void liftCanCancelAndSuppressionCannotSpendAirUse(GameTestHelper h){
        var p=player(h,GuardianClass.TITAN,GuardianElement.STASIS);var enemy=player(h,GuardianClass.HUNTER,GuardianElement.VOID);p.setOnGround(false);p.setDeltaMovement(0,.2,0);
        GuardianMovementEvents.requestJump(p);check(GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.LIFT)!=null,"positive control non-Arc lift");
        h.runAfterDelay(5,()->{try{
            p.setOnGround(false);GuardianMovementEvents.requestJump(p);check(GuardianActionAuthority.tracking(p,GuardianActionAuthority.Channel.LIFT)==null,"second accepted press cancels lift");
            p.setData(ModAttachmentTypes.AIR_JUMPS.get(),0);p.setData(ModAttachmentTypes.LAST_AIR_JUMP.get(),p.level().getGameTime()-5);
            SourcePerkBridge.suppress(enemy,p,ArmorStat.SUPER);check(SourcePerkBridge.suppressed(p),"positive control enemy suppression");GuardianMovementEvents.requestJump(p);
            check(p.getData(ModAttachmentTypes.AIR_JUMPS.get())==0,"suppression refuses movement without spending air use");h.succeed();
        }finally{cleanup(p);cleanup(enemy);}});
    }
    @GameTest(template="empty") public static void channelCleanupKeepsOtherSkillFreezeAndSlow(GameTestHelper h){
        var p=player(h,GuardianClass.WARLOCK,GuardianElement.STASIS);var target=EntityType.IRON_GOLEM.create(h.getLevel());
        target.setPos(p.position().add(0,0,2));target.setNoAi(true);h.getLevel().addFreshEntity(target);
        try{
            SkillElementCombat.freeze(p,target,80,ArmorStat.MELEE);SkillElementCombat.freeze(p,target,40,ArmorStat.SUPER);
            SkillElementCombat.slow(p,target,80,ArmorStat.GRENADE);SkillElementCombat.slow(p,target,40,ArmorStat.SUPER);
            SkillElementCombat.clear(p,ArmorStat.SUPER);
            check(StasisCrystalCombat.frozen(target)&&target.hasEffect(StasisStatusEffects.SLOW),"super clear preserves melee freeze and grenade slow from the same actor");
            SkillElementCombat.clear(p);check(!StasisCrystalCombat.frozen(target)&&!target.hasEffect(StasisStatusEffects.SLOW),"full lifecycle clear retires all this actor's sources");h.succeed();
        }finally{cleanup(p);target.discard();}
    }
    @GameTest(template="empty") public static void effectTransportPreservesIdentityAndRejectsUnboundedBeam(GameTestHelper h){
        var packet=new GuardianElementEffectPacket(1,4016776973L,GuardianElement.SOLAR,"field_start",new Vec3(1,2,3),Vec3.ZERO,3,120,77,100);
        var buffer=Unpooled.buffer();try{GuardianElementEffectPacket.STREAM_CODEC.encode(buffer,packet);
            check(packet.equals(GuardianElementEffectPacket.STREAM_CODEC.decode(buffer)),"effect codec exact identity/time round trip");
            boolean rejected=false;try{new GuardianElementEffectPacket(1,1,GuardianElement.ARC,"beam",Vec3.ZERO,new Vec3(129,0,0),1,1,1,1);}catch(IllegalArgumentException e){rejected=true;}
            check(rejected,"beam bounds rejected before presentation");h.succeed();
        }finally{buffer.release();}
    }
    private static ServerPlayer player(GameTestHelper h,GuardianClass kind,GuardianElement element){
        var id=UUID.randomUUID();
        // FakePlayer forbids all PvP by default; this fixture explicitly models
        // a hostile player so the real server suppression prerequisite is used.
        var p=new FakePlayer(h.getLevel(),new GameProfile(id,"Base"+id.toString().substring(0,8))){
            @Override public boolean hasDisconnected(){return false;}
            @Override public boolean canHarmPlayer(net.minecraft.world.entity.player.Player other){return !isAlliedTo(other);}
        };
        p.setGameMode(GameType.SURVIVAL);p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,70,1))));
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),kind);p.setData(ModAttachmentTypes.GUARDIAN_LOADOUT.get(),GuardianLoadout.empty(kind,element));
        h.getLevel().addNewPlayer(p);return p;
    }
    private static void cleanup(ServerPlayer p){GuardianAbilities.cancel(p);SkillElementCombat.clear(p);p.discard();}
    private static void check(boolean pass,String message){if(!pass)throw new GameTestAssertException(message);}
}
