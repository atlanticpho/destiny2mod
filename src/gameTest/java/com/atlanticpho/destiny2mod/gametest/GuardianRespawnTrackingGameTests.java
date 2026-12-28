package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.authlib.GameProfile;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.gametest.*;

/** Models the actual PlayerList order: StartTracking, UUID registration, RespawnEvent.
 * The separate two-client fixture performs the complete vanilla death/respawn network path. */
@GameTestHolder("destiny2mod_guardian_action_sync")
@PrefixGameTestTemplate(false)
public final class GuardianRespawnTrackingGameTests {
    @GameTest(template="empty")
    public static void preRegistrationTrackingCannotRetireRespawnCandidate(GameTestHelper h){
        for(int x=-2;x<=6;x++)for(int z=-2;z<=6;z++)h.setBlock(new BlockPos(x,21,z),Blocks.STONE);
        var old=player(h,UUID.randomUUID());var fresh=player(h,old.getUUID());fresh.setId(old.getId());
        var viewer=player(h,UUID.randomUUID());var registry=playersByUuid(old);
        var prior=registry.put(old.getUUID(),old);
        try{
            GuardianAbilities.request(old,0);var oldPacket=GuardianAbilities.trackingAction(old);
            check(oldPacket!=null,"positive control: registered old owner has a genuine cast packet");
            check(old!=fresh&&old.equals(fresh),"fixture preserves real respawn's equal entity ID and distinct objects");
            check(old.server.getPlayerList().getPlayer(old.getUUID())==old,"PlayerList still registers the old object during early tracking");
            NeoForge.EVENT_BUS.post(new PlayerEvent.StartTracking(viewer,fresh));
            check(oldPacket.equals(GuardianAbilities.trackingAction(old)),"early tracking candidate does not steal or cancel the old cast");
            check(GuardianAbilities.trackingAction(fresh)==null,"candidate cannot replay another object's pending cast");
            registry.put(fresh.getUUID(),fresh);
            NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerRespawnEvent(fresh,false));
            check(old.getData(ModAttachmentTypes.ABILITY_CAST.get())==0,"normal registration/respawn retires and clears the old owner");
            fresh.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),100);
            ArcAbilities.tick(new PlayerTickEvent.Post(fresh));
            check(fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())<100,"positive control: registered respawn candidate still ticks its cooldown");
            fresh.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
            GuardianAbilities.request(fresh,AbilitySlot.GRENADE.ordinal());
            check(fresh.getData(ModAttachmentTypes.ARC_BUSY.get())==ArcAbilityRules.THROW_TICKS,"positive control: actual production fresh grenade request is accepted");
            int spent=fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get());
            NeoForge.EVENT_BUS.post(new PlayerEvent.StartTracking(viewer,old));
            GuardianAbilities.cancel(old);GuardianAbilities.tick(new PlayerTickEvent.Post(old));
            check(fresh.getData(ModAttachmentTypes.ARC_BUSY.get())==ArcAbilityRules.THROW_TICKS&&fresh.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())==spent,
                "late old-object tracking/cancel/tick cannot alter the fresh release or energy");
            int before=grenades(fresh);
            for(int i=0;i<ArcAbilityRules.RELEASE_TICK;i++)ArcAbilities.tick(new PlayerTickEvent.Post(fresh));
            check(grenades(fresh)==before+1,"positive control: fresh respawn owner reaches a real server grenade release");
            GuardianAbilities.cancel(fresh);
            check(grenades(fresh)==before&&fresh.getData(ModAttachmentTypes.ARC_BUSY.get())==0,"current owner cancellation still clears its own entity and action");
        }finally{
            GuardianAbilities.cancel(old);GuardianAbilities.cancel(fresh);
            if(prior==null)registry.remove(old.getUUID());else registry.put(old.getUUID(),prior);
        }
        h.succeed();
    }
    @SuppressWarnings("unchecked") private static Map<UUID,ServerPlayer> playersByUuid(ServerPlayer p){
        try{var field=net.minecraft.server.players.PlayerList.class.getDeclaredField("playersByUUID");field.setAccessible(true);return (Map<UUID,ServerPlayer>)field.get(p.server.getPlayerList());}
        catch(ReflectiveOperationException error){throw new AssertionError(error);}
    }
    private static ServerPlayer player(GameTestHelper h,UUID id){
        var p=new FakePlayer(h.getLevel(),new GameProfile(id,"RespawnTracking"));
        p.setPos(Vec3.atBottomCenterOf(h.absolutePos(new BlockPos(2,22,1))));p.setYRot(0);p.setXRot(0);p.setOnGround(true);
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);return p;
    }
    private static int grenades(ServerPlayer p){return p.serverLevel().getEntitiesOfClass(PulseGrenadeEntity.class,p.getBoundingBox().inflate(16)).size();}
    private static void check(boolean condition,String message){if(!condition)throw new GameTestAssertException(message);}
    private GuardianRespawnTrackingGameTests(){}
}
