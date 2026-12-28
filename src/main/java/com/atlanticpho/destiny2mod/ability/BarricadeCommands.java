package com.atlanticpho.destiny2mod.ability;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid="destiny2mod")
public final class BarricadeCommands {
    @SubscribeEvent public static void register(RegisterCommandsEvent event) {
        var root=Commands.literal("d2");var ability=Commands.literal("barricade");
        for(String name:new String[]{"towering","rally"})ability.then(Commands.literal(name).executes(ctx->{
            var player=ctx.getSource().getPlayerOrException();
            return ArcClassSelection.select(player,name.equals("rally")?1:0);
        }));
        event.getDispatcher().register(root.then(ability));
    }
}
