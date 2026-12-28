package com.atlanticpho.destiny2mod.world.cabal;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import java.util.Locale;
import net.minecraft.commands.*;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Rotation;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import static net.minecraft.commands.Commands.*;

/** Deliberately opt-in until the terrain and combat layouts are approved. */
@EventBusSubscriber(modid="destiny2mod")
public final class CabalCommand {
    @SubscribeEvent public static void register(RegisterCommandsEvent e){
        var root=literal("d2cabal").requires(s->s.hasPermission(2));
        for(var r:Rotation.values()){
            var front=literal(r.rotate(net.minecraft.core.Direction.SOUTH).getName());
            for(var piece:CabalModules.Piece.values()){
                front.then(literal(piece.name().toLowerCase(Locale.ROOT))
                    .then(argument("center",BlockPosArgument.blockPos()).executes(c->run(c.getSource(),
                        ()->CabalModules.single(c.getSource().getLevel(),BlockPosArgument.getBlockPos(c,"center"),r,piece)))));
            }
            var outpost=argument("center",BlockPosArgument.blockPos());
            var west=argument("supply",IntegerArgumentType.integer(33,53)).executes(c->run(c.getSource(),
                ()->CabalModules.outpost(c.getSource().getLevel(),BlockPosArgument.getBlockPos(c,"center"),r,
                        IntegerArgumentType.getInteger(c,"gate"),IntegerArgumentType.getInteger(c,"tower"),
                        IntegerArgumentType.getInteger(c,"supply"))));
            outpost.then(argument("gate",IntegerArgumentType.integer(27,56))
                .then(argument("tower",IntegerArgumentType.integer(37,66)).then(west)));
            front.then(literal("outpost").then(outpost));
            front.then(literal("depot").then(argument("center",BlockPosArgument.blockPos())
                .then(argument("tunnel",IntegerArgumentType.integer(30,59)).executes(c->run(c.getSource(),
                    ()->CabalModules.depot(c.getSource().getLevel(),BlockPosArgument.getBlockPos(c,"center"),r,
                        IntegerArgumentType.getInteger(c,"tunnel")))))));
            root.then(front);
        }
        e.getDispatcher().register(root);
    }
    private static int run(CommandSourceStack s,java.util.function.Supplier<CabalModules.Placement> task){
        try{
            var result=task.get();
            s.sendSuccess(()->Component.literal("卡巴尔模块 "+result.decks().size()+" · 门组 "+result.doors().size()
                    +" · "+result.blocks()+" 方块"),true);
            return result.decks().size();
        } catch(IllegalArgumentException ex){
            s.sendFailure(Component.literal(ex.getMessage()));
            return 0;
        }
    }
}