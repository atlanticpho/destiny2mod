package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.CreativeWeaponBenchScreen;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.creativebench.*;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** Actual block interaction, menu transfer, UI mouse input and network commit.
 * Only the disposable world fixture is installed directly by the test. */
public final class SourceCreativeBenchClientSmoke {
    private static final BlockPos STATION=new BlockPos(0,80,0);
    private static final Map<String,Object> receipt=new LinkedHashMap<>();
    private static int phase,age,startup;
    private static boolean prepared;
    private static volatile boolean ready,verified,returned;
    private static volatile String failure,weaponId,wantedTrait;
    private static volatile int targetRow;
    private static ItemStack original;
    private static net.neoforged.neoforge.client.gui.ConfigurationScreen configRoot;
    private static List<Double> configBefore;
    private SourceCreativeBenchClientSmoke() {}
    private static void check(boolean value,String detail){if(!value)throw new AssertionError("Creative bench client: "+detail);}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var player=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);check(player!=null,"integrated server player exists");task.accept(player);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[CreativeBenchClientSmoke] SERVER_FAIL",error);}
        });
    }
    private static void next(int value){phase=value;age=0;}
    private static CreativeWeaponBenchScreen screen(Minecraft mc){
        check(mc.screen instanceof CreativeWeaponBenchScreen,"real bench screen open");return (CreativeWeaponBenchScreen)mc.screen;
    }
    private static void click(Minecraft mc,int x,int y){
        var screen=screen(mc);double px=screen.getGuiLeft()+x,py=screen.getGuiTop()+y;
        check(screen.children().stream().anyMatch(c->c instanceof AbstractWidget w&&w.active&&w.visible&&w.isMouseOver(px,py)),"enabled real UI button at "+x+","+y);
        screen.mouseClicked(px,py,0);screen.mouseReleased(px,py,0);
    }
    private static void layout(Minecraft mc){
        var screen=screen(mc);int width=mc.getWindow().getGuiScaledWidth(),height=mc.getWindow().getGuiScaledHeight();
        check(screen.getGuiLeft()>=0&&screen.getGuiTop()>=0&&screen.getGuiLeft()+320<=width&&screen.getGuiTop()+236<=height,"236px bench fully fits current GUI viewport");
        for(var child:screen.children())if(child instanceof AbstractWidget w)
            check(w.getX()>=0&&w.getY()>=0&&w.getRight()<=width&&w.getBottom()<=height,"every button is inside viewport");
        receipt.put("gui_scaled_width",width);receipt.put("gui_scaled_height",height);receipt.put("gui_scale",mc.options.guiScale().get());
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),message->{});receipt.put(name,"screenshots/"+name);}
    private static List<AbstractWidget> widgets(GuiEventListener root){
        var result=new ArrayList<AbstractWidget>();if(root instanceof AbstractWidget w)result.add(w);
        if(root instanceof ContainerEventHandler c)for(var child:c.children())result.addAll(widgets(child));return result;
    }
    private static List<Double> configValues(){
        return List.of(com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig.BASIC.get(),com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig.COMMON.get(),
            com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig.RARE.get(),com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig.LEGENDARY.get(),com.atlanticpho.destiny2mod.config.sync.RarityDamageConfig.EXOTIC.get());
    }
    private static void finish(Minecraft mc){
        receipt.put("status","PASS");receipt.put("weapon_uuid",weaponId);receipt.put("tier_before",1);receipt.put("tier_after",5);receipt.put("new_original_pool_active_trait",wantedTrait);
        receipt.put("actual_block_interaction",true);receipt.put("actual_menu_transfers",true);receipt.put("actual_ui_mouse_selection_and_apply",true);
        receipt.put("authoritative_server_verified",verified);receipt.put("same_instance_retrieved",returned);receipt.put("ammo_growth_shader_source_preserved",true);
        receipt.put("screen_title",Component.translatable("container.destiny2mod.creative_weapon_bench").getString());
        try{Files.writeString(mc.gameDirectory.toPath().resolve("creative-bench-client-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));}
        catch(Exception error){throw new IllegalStateException(error);}Destiny2Mod.LOGGER.info("[CreativeBenchClientSmoke] PASS {}",receipt);next(99);mc.stop();
    }
    private static ItemStack find(ServerPlayer player){
        ItemStack result=ItemStack.EMPTY;int count=0;
        for(int i=0;i<player.getInventory().getContainerSize();i++)if(weaponId.equals(ShotContext.weaponId(player.getInventory().getItem(i)))){result=player.getInventory().getItem(i);count++;}
        check(count==1,"exactly one original instance returned to server inventory");return result;
    }
    private static void verify(ItemStack stack,boolean backInInventory){
        check(weaponId.equals(ShotContext.weaponId(stack)),"original weapon UUID preserved");
        var data=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        check(stack.getOrDefault(ModDataComponents.TIER.get(),0)==5&&data.trait1().size()==2&&data.selectedTrait1().toString().equals(wantedTrait),"Tier5, newly added original-pool candidate and activation synchronized");
        check(stack.getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0)==1,"one real apply increments revision once");
        var expected=original.copy();expected.set(ModDataComponents.TIER.get(),5);expected.set(ModDataComponents.WEAPON_PERK_DATA.get(),data);expected.set(ModDataComponents.WORKSHOP_REVISION.get(),1);
        if(!backInInventory)check(!stack.has(ModDataComponents.PERK_ACTIVE.get()),"committed bench stack has no inherited transient perk triggers");
        else{
            // Diagnostic run proved the sole return-time difference is this
            // component, normally rebuilt by SharedPerkEffects.PlayerTick.
            var live=stack.get(ModDataComponents.PERK_ACTIVE.get());
            check(live==null||(live.getInt("rampage")==0&&live.getInt("rapid")==0&&live.getLong("rampage_until")==0
                &&live.getLong("rapid_until")==0&&live.getLong("kill_until")==0&&live.getLong("kill_ready")==0),"fresh inventory runtime state contains no old kill/hit trigger");
        }
        var permanent=stack.copy();expected.remove(ModDataComponents.PERK_ACTIVE.get());permanent.remove(ModDataComponents.PERK_ACTIVE.get());
        if(!ItemStack.matches(expected,permanent)){
            var keys=new java.util.LinkedHashSet<net.minecraft.core.component.DataComponentType<?>>();keys.addAll(expected.getComponents().keySet());keys.addAll(permanent.getComponents().keySet());
            for(var key:keys)if(!java.util.Objects.equals(expected.get(key),permanent.get(key)))
                Destiny2Mod.LOGGER.error("[CreativeBenchClientSmoke] COMPONENT_DIFF component={} expected={} actual={} phase={} thread={}",
                    net.minecraft.core.registries.BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(key),expected.get(key),permanent.get(key),phase,Thread.currentThread().getName());
        }
        check(ItemStack.matches(expected,permanent),"every permanent weapon component preserved by real server transaction and return");
    }
    private static void prepare(Minecraft mc){
        prepared=true;mc.setScreen(null);mc.options.guiScale().set(3);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.options.hideGui=false;
        mc.options.keyAttack.setDown(false);mc.options.keyUse.setDown(false);mc.player.getInventory().selected=8;
        mc.options.tutorialStep=net.minecraft.client.tutorial.TutorialSteps.NONE;mc.getTutorial().setStep(net.minecraft.client.tutorial.TutorialSteps.NONE);
        server(mc,p->{
            var level=p.serverLevel();level.setDayTime(6000);level.setWeatherParameters(6000,0,false,false);
            for(int x=-3;x<=3;x++)for(int z=-2;z<=5;z++){
                level.setBlockAndUpdate(new BlockPos(x,79,z),Blocks.SMOOTH_STONE.defaultBlockState());
                for(int y=80;y<=84;y++)level.setBlockAndUpdate(new BlockPos(x,y,z),Blocks.AIR.defaultBlockState());
            }
            level.setBlockAndUpdate(STATION,CreativeWeaponBenchRegistry.BLOCK.get().defaultBlockState());
            p.setGameMode(GameType.CREATIVE);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GLIMMER.get(),12345);
            p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);p.getInventory().clearContent();p.getInventory().selected=8;
            p.connection.teleport(.5,80,3.5,180,0);p.connection.resetPosition();p.setDeltaMovement(Vec3.ZERO);
            var stack=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());((GunItem)stack.getItem()).initializeStoredComponents(stack);
            var old=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());var choices=CreativeWeaponBenchService.choices(stack,2);
            check(choices.size()>=3&&choices.size()<=4,"fixture has visible original trait pool");
            stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(old.archetype(),old.barrel(),old.magazine(),List.of(choices.getFirst()),0,
                old.trait2().stream().limit(1).toList(),0,old.originTrait(),old.originSelected(),6,217,903,old.masterworkStat(),old.mods()));
            stack.set(ModDataComponents.TIER.get(),1);stack.set(ModDataComponents.GUN_AMMO.get(),1);stack.set(ModDataComponents.GUN_RESERVE.get(),37);
            stack.set(ModDataComponents.GUN_SKIN.get(),"destiny2_shared:2357830697");stack.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:client_bench_fixture");
            stack.set(ModDataComponents.LIGHT_LEVEL.get(),247);stack.set(ModDataComponents.CATALYST_KILLS.get(),493);
            original=stack.copy();weaponId=ShotContext.weaponId(stack);wantedTrait=choices.getLast().toString();targetRow=choices.size()-1;
            p.getInventory().setItem(0,stack);p.inventoryMenu.broadcastChanges();ready=true;
        });next(1);
    }
    public static void tick(Minecraft mc){
        if(failure!=null)throw new AssertionError(failure);mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup");return;}
        if(!prepared){prepare(mc);return;}check(++age<400,"phase "+phase+" timeout");mc.getToasts().clear();
        switch(phase){
            case 1->{if(ready&&age>30&&weaponId.equals(ShotContext.weaponId(mc.player.getInventory().getItem(0)))){
                mc.player.getInventory().selected=8;
                check(mc.gameMode!=null,"client game mode exists");
                mc.gameMode.useItemOn(mc.player,InteractionHand.MAIN_HAND,new BlockHitResult(Vec3.atCenterOf(STATION).add(0,.5,0),Direction.UP,STATION,false));next(2);
            }}
            case 2->{if(mc.screen instanceof CreativeWeaponBenchScreen&&age>10){
                layout(mc);capture(mc,"creative-bench-empty-gui3.png");
                mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,28,0,ClickType.QUICK_MOVE,mc.player);next(3);
            }}
            case 3->{if(mc.player.containerMenu instanceof CreativeWeaponBenchMenu menu&&weaponId.equals(ShotContext.weaponId(menu.weapon()))&&age>20){
                check(screen(mc).children().stream().anyMatch(c->c instanceof AbstractWidget w&&w.active&&w.getMessage().getString().equals("T5")),"server original pool has reached actual screen");
                click(mc,62+4*49+22,38);click(mc,8+2*61+29,61);click(mc,229,82+targetRow*16);click(mc,283,82+targetRow*16);next(4);
            }}
            case 4->{if(age>10){layout(mc);capture(mc,"creative-bench-original-pool-draft-gui3.png");click(mc,246,145);next(5);}}
            case 5->{if(mc.player.containerMenu instanceof CreativeWeaponBenchMenu menu&&menu.weapon().getOrDefault(ModDataComponents.WORKSHOP_REVISION.get(),0)==1&&age>10){
                verify(menu.weapon(),false);layout(mc);capture(mc,"creative-bench-applied-gui3.png");
                server(mc,p->{check(p.containerMenu instanceof CreativeWeaponBenchMenu,"server is still in real bench menu");verify(((CreativeWeaponBenchMenu)p.containerMenu).weapon(),false);
                    check(p.getData(ModAttachmentTypes.GLIMMER.get())==12345,"actual apply costs no glimmer");verified=true;});next(6);
            }}
            case 6->{if(verified&&age>8){mc.gameMode.handleInventoryMouseClick(mc.player.containerMenu.containerId,0,0,ClickType.QUICK_MOVE,mc.player);next(7);}}
            case 7->{if(mc.player.containerMenu instanceof CreativeWeaponBenchMenu menu&&menu.weapon().isEmpty()&&age>15){
                capture(mc,"creative-bench-retrieved-gui3.png");screen(mc).onClose();server(mc,p->{verify(find(p),true);returned=true;});next(8);
            }}
            case 8->{if(returned&&age>15){
                check(!(mc.player.containerMenu instanceof CreativeWeaponBenchMenu),"client closed actual menu after retrieval");
                if(!Boolean.getBoolean("destiny2mod.creativeBenchConfigSmoke")){finish(mc);break;}
                configBefore=configValues();configRoot=new net.neoforged.neoforge.client.gui.ConfigurationScreen(net.neoforged.fml.ModList.get().getModContainerById("destiny2mod").orElseThrow(),null);
                mc.setScreen(configRoot);next(9);
            }}
            case 9->{if(age>10){
                capture(mc,"creative-bench-configuration-entry.png");
                var config=net.neoforged.fml.config.ModConfigs.getConfigSet(net.neoforged.fml.config.ModConfig.Type.SERVER).stream()
                    .filter(c->c.getModId().equals("destiny2mod")&&c.getFileName().equals("destiny2mod-sync.toml")).findFirst().orElseThrow();
                mc.setScreen(new net.neoforged.neoforge.client.gui.ConfigurationScreen.ConfigurationSectionScreen(configRoot,net.neoforged.fml.config.ModConfig.Type.SERVER,config,
                    Component.literal("destiny2mod-sync.toml")));next(10);
            }}
            case 10->{if(age>4){
                String label=Component.translatable("destiny2mod.configuration.rarity_damage").getString();
                var available=widgets(mc.screen);var name=available.stream().filter(w->w.getMessage().getString().contains(label)).findFirst().orElseThrow();
                // NeoForge renders a label and a generic "configure" button in
                // separate cells; the category title is not the button text.
                var button=available.stream().filter(w->w instanceof net.minecraft.client.gui.components.Button&&w.active
                    &&Math.abs(w.getY()-name.getY())<2&&w.getX()>name.getX()).findFirst().orElseThrow();
                if(button.getY()<35)mc.screen.mouseScrolled(mc.screen.width/2.0,mc.screen.height/2.0,0,3);
                else if(button.getBottom()>mc.screen.height-38)mc.screen.mouseScrolled(mc.screen.width/2.0,mc.screen.height/2.0,0,-3);
                else{double x=button.getX()+button.getWidth()/2.0,y=button.getY()+button.getHeight()/2.0;mc.screen.mouseClicked(x,y,0);mc.screen.mouseReleased(x,y,0);next(11);}
            }}
            case 11->{if(age>12){
                var labels=widgets(mc.screen).stream().map(w->w.getMessage().getString()).toList();
                for(String key:List.of("basic","common","rare","legendary","exotic"))
                    check(labels.stream().anyMatch(s->s.contains(Component.translatable("destiny2mod.configuration.rarity_damage."+key).getString())),"standard ConfigurationScreen displays "+key+" multiplier");
                check(configValues().equals(configBefore),"opening configuration and taking screenshots does not edit multipliers");
                capture(mc,"creative-bench-rarity-damage-config.png");receipt.put("rarity_damage_config_visible",true);receipt.put("rarity_damage_config_unchanged",configValues());finish(mc);
            }}
            case 99->{}
            default->throw new AssertionError("Unexpected creative bench phase "+phase);
        }
    }
}
