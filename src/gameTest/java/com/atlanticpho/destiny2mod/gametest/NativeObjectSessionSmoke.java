package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.event.common.GunFireEvent;
import com.atlanticpho.destiny2mod.client.render.NativeObjectChannels;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.google.gson.*;
import java.nio.file.Files;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.LogicalSide;

/** MC session adapter isolation. The explicit counter graph is a probe, not
 * invented Destiny material data or a native interpolation oracle. */
final class NativeObjectSessionSmoke {
    private static final String COUNT="MC_SESSION_PROBE";
    private static final class ProbeStand extends net.minecraft.world.entity.decoration.ArmorStand {
        ProbeStand(net.minecraft.world.level.Level level){super(level,0,81,0);}
        void enter(net.minecraft.world.level.Level level){setLevel(level);}
    }
    private static NativeObjectChannels.Expression input(String key){
        var expression=new NativeObjectChannels.Expression();expression.op="input";expression.kind="object_channel";expression.key=key;return expression;
    }
    private static NativeObjectChannels.Graph graph(){
        var firing=new NativeObjectChannels.Channel();firing.index=0;firing.hash="59E4FF8D";firing.status="engine_leaf";
        var count=new NativeObjectChannels.Channel();count.index=1;count.hash=COUNT;count.status="decoded";
        count.expression=new NativeObjectChannels.Expression();count.expression.op="add";
        count.expression.args=new NativeObjectChannels.Expression[]{input(COUNT),input(firing.hash)};
        var graph=new NativeObjectChannels.Graph();graph.channels=new NativeObjectChannels.Channel[]{firing,count};graph.prepare();return graph;
    }
    private static void require(Map<String,float[]> state,int expected,String label){
        if(state.get(COUNT)[0]!=expected)throw new AssertionError(label+" expected="+expected+" actual="+state.get(COUNT)[0]);
    }
    static void verify(Minecraft mc){
        int saved=mc.player.getInventory().selected;NativeObjectChannels.clear();
        try{
            var graph=graph();var original=mc.player.getMainHandItem().copy();ShotContext.ensureWeaponId(original);
            var copied=original.copy();var other=original.copy();other.set(ModDataComponents.WEAPON_INSTANCE_ID.get(),java.util.UUID.randomUUID().toString());
            NativeObjectChannels.shot(original,mc.level);
            require(NativeObjectChannels.sample(graph,original,mc.level,100,10,0),1,"First queued shot before first render");
            require(NativeObjectChannels.sample(graph,copied,mc.level,100+2d/60,10,0),1,"Inventory sync reset local feedback");
            NativeObjectChannels.shot(copied,mc.level);
            require(NativeObjectChannels.sample(graph,original,mc.level,100+3d/60,10,0),2,"Live shot and retained rendered stack split queues");
            require(NativeObjectChannels.sample(graph,other,mc.level,100+4d/60,10,0),0,"Different weapon inherited local feedback");
            require(NativeObjectChannels.sample(graph,original,new Object(),100+5d/60,10,0),0,"Different world inherited local feedback");
            NativeObjectChannels.HeldShots.fire(new GunFireEvent(mc.player,original,LogicalSide.CLIENT));
            require(NativeObjectChannels.sampleHeld(graph,original,mc.player,200,10,0),1,"Held first shot queue lost");
            require(NativeObjectChannels.sampleHeld(graph,copied,mc.player,200+2d/60,10,0),1,"Inventory sync reset held feedback");
            NativeObjectChannels.HeldShots.fire(new GunFireEvent(mc.player,copied,LogicalSide.CLIENT));
            require(NativeObjectChannels.sampleHeld(graph,original,mc.player,200+3d/60,10,0),2,"Held live shot and retained rendered stack split queues");
            mc.player.getInventory().selected=(saved+1)%9;
            require(NativeObjectChannels.sampleHeld(graph,original,mc.player,200+4d/60,10,0),0,"Changed slot retained held feedback");
            NativeObjectChannels.shot(original,mc.level);
            require(NativeObjectChannels.sample(graph,original,mc.level,300,10,0),1,"New slot first local shot lost");
            mc.player.getInventory().selected=saved;
            require(NativeObjectChannels.sample(graph,original,mc.level,300+1d/60,10,0),0,"Changed slot retained local feedback");
            NativeObjectChannels.clear();NativeObjectChannels.rocketShot(mc.player,original);
            require(NativeObjectChannels.sampleHeld(graph,original,mc.player,400,10,0),1,"Authoritative rocket launch lost held pulse");
            require(NativeObjectChannels.sample(graph,original,mc.level,400,10,0),1,"Authoritative rocket launch lost local pulse");
            NativeObjectChannels.rocketShot(mc.player,copied);
            require(NativeObjectChannels.sampleHeld(graph,original,mc.player,400+1d/60,10,0),2,"Rocket launch after sync reset held state");
            require(NativeObjectChannels.sample(graph,original,mc.level,400+1d/60,10,0),2,"Rocket launch after sync reset local state");
            // A detached entity is sufficient to check same-entity level changes;
            // no entity is spawned and neither world is modified by this probe.
            var moving=new ProbeStand(mc.level);
            NativeObjectChannels.HeldShots.fire(new GunFireEvent(moving,original,LogicalSide.CLIENT));
            require(NativeObjectChannels.sampleHeld(graph,original,moving,500,10,0),1,"Detached held probe lost shot");
            moving.enter(mc.getSingleplayerServer().overworld());
            require(NativeObjectChannels.sampleHeld(graph,original,moving,500+1d/60,10,0),0,"Same entity crossing worlds retained material feedback");
            var result=new JsonObject();result.addProperty("status","passed");result.addProperty("checks",17);
            result.addProperty("source_graph_oracle",false);result.addProperty("actual_mc_itemstack_and_session_consumer",true);
            Files.writeString(mc.gameDirectory.toPath().resolve("object-session-isolation.json"),new GsonBuilder().setPrettyPrinting().create().toJson(result));
            Destiny2Mod.LOGGER.info("[NativeObjectSession] PASS local/held inventory copies, pending first shot, instance/world/slot isolation");
        }catch(java.io.IOException error){throw new IllegalStateException(error);}
        finally{mc.player.getInventory().selected=saved;NativeObjectChannels.clear();}
    }
}
