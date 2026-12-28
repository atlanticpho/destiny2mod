package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.GuardianActionAuthority;
import com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.mojang.brigadier.arguments.LongArgumentType;
import java.util.*;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetTimePacket;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/** Opt-in actual vanilla time-packet correction around an otherwise unchanged
 * paid Light/Proximity action. No gameplay clock or release gate is rewritten. */
@EventBusSubscriber(modid="destiny2mod")
public final class HunterDefaultClockFixture {
    private static final class Watch {
        final long nonce,hash,previous;long cast=-1,start=-1;boolean restored;
        Watch(long nonce,long hash,long previous){this.nonce=nonce;this.hash=hash;this.previous=previous;}
    }
    private static final Map<UUID,Watch> WATCHES=new HashMap<>();
    private static boolean enabled(){return Boolean.getBoolean("destiny2mod.hunterDefaultClockProbe")
        &&(Boolean.getBoolean("destiny2mod.hunterSolarKnifeFullHarness")||Boolean.getBoolean("destiny2mod.proximityKnifeFullHarness"));}
    @SubscribeEvent public static void commands(RegisterCommandsEvent event){if(!enabled())return;
        event.getDispatcher().register(Commands.literal("d2hunterdefaultclock").then(Commands.literal("arm")
            .then(Commands.argument("nonce",LongArgumentType.longArg(1)).executes(c->{arm(c.getSource().getPlayerOrException(),LongArgumentType.getLong(c,"nonce"));return 1;}))));
    }
    private static void arm(ServerPlayer player,long nonce){
        var selected=NativeMeleeAnimations.selected(player);
        if(selected==null||selected.inventoryHash()!=4016776973L&&selected.inventoryHash()!=4016776974L
                ||!player.isAlive()||player.isRemoved()||player.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())!=0)
            throw new IllegalStateException("Clock fixture requires the prepared unpaid actual Light/Proximity owner");
        var previous=GuardianActionAuthority.tracking(player,GuardianActionAuthority.Channel.HUNTER_THROW);
        WATCHES.put(player.getUUID(),new Watch(nonce,selected.inventoryHash(),previous==null?0:previous.instance()));
        long now=player.serverLevel().getGameTime();player.connection.send(new ClientboundSetTimePacket(now+9,player.serverLevel().getDayTime(),true));
        player.sendSystemMessage(Component.literal("[HunterDefaultClock] ARMED "+nonce+" "+selected.inventoryHash()+" "+now));
    }
    @SubscribeEvent public static void tick(ServerTickEvent.Post event){if(!enabled())return;
        for(var player:event.getServer().getPlayerList().getPlayers()){
            var watch=WATCHES.get(player.getUUID());if(watch==null||watch.restored)continue;
            var action=GuardianActionAuthority.tracking(player,GuardianActionAuthority.Channel.HUNTER_THROW);
            if(watch.cast<0&&action!=null&&action.instance()!=watch.previous){
                var selected=NativeMeleeAnimations.selected(player);
                if(selected==null||selected.inventoryHash()!=watch.hash||player.getData(ModAttachmentTypes.MELEE_COOLDOWN.get())<=0)
                    throw new IllegalStateException("Clock correction was not joined to its real paid own action");
                watch.cast=action.instance();watch.start=action.start();
            }
            long now=player.serverLevel().getGameTime();
            if(watch.cast>0&&now>=watch.start+3){
                // Force two real vanilla setters after this actual paid START.
                // A normal time update may have corrected the pre-paid skew
                // already (run3 proved exactly that); its marker alone is not
                // evidence of a backward setter. Keep this pair consecutive,
                // without changing authority simulation or the release tick.
                player.connection.send(new ClientboundSetTimePacket(now+9,player.serverLevel().getDayTime(),true));
                player.connection.send(new ClientboundSetTimePacket(now,player.serverLevel().getDayTime(),true));watch.restored=true;
                player.sendSystemMessage(Component.literal("[HunterDefaultClock] RESTORED "+watch.nonce+" "+watch.cast+" "+watch.start+" "+now));
            }
        }
    }
    private HunterDefaultClockFixture(){}
}
