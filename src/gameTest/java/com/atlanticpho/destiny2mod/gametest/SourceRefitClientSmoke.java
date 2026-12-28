package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.entity.IGunOperator;
import com.atlanticpho.destiny2mod.client.gui.ArmoryClient;
import com.atlanticpho.destiny2mod.client.gui.GunRefitScreen;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.ArmoryService;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.GsonBuilder;
import java.nio.file.Files;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

/** Real UI mouse input -> actual armory network transaction. Only the disposable fixture is installed directly. */
@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class SourceRefitClientSmoke {
    private static final ResourceLocation GUN=ResourceLocation.parse("destiny2_gunpack:weapon_4230965989");
    private static final Map<String,Object> receipt=new LinkedHashMap<>();
    private static int phase,age,startup;
    private static boolean prepared,finished;
    private static volatile boolean ready,snapshotReady,verified;
    private static volatile String failure,weaponId,heldId;
    private static ItemStack original,heldOriginal;
    private SourceRefitClientSmoke(){}
    private static void check(boolean value,String why){if(!value)throw new AssertionError("Refit client: "+why);}
    private static void next(int stage){phase=stage;age=0;}
    private static void server(Minecraft mc,java.util.function.Consumer<ServerPlayer> task){
        var uuid=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{
            try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(uuid);check(p!=null,"real integrated-server player exists");task.accept(p);}
            catch(Throwable error){failure=error.toString();Destiny2Mod.LOGGER.error("[SourceRefitClientSmoke] SERVER_FAIL",error);}
        });
    }
    private static ItemStack gun(){
        for(var item:BuiltInRegistries.ITEM)if(item instanceof GunItem gun){
            var stack=new ItemStack(item);if(GUN.equals(gun.getGunId(stack))){gun.initializeStoredComponents(stack);return stack;}
        }
        throw new AssertionError("Real Commemoration item is not registered");
    }
    private static void permanentEquals(ItemStack expected,ItemStack actual,String why){
        var a=expected.copy();var b=actual.copy();a.remove(ModDataComponents.PERK_ACTIVE.get());b.remove(ModDataComponents.PERK_ACTIVE.get());
        if(!ItemStack.matches(a,b)){
            var types=new java.util.HashSet<net.minecraft.core.component.DataComponentType<?>>();a.getComponents().forEach(c->types.add(c.type()));b.getComponents().forEach(c->types.add(c.type()));
            for(var type:types)if(!java.util.Objects.equals(a.get(type),b.get(type)))Destiny2Mod.LOGGER.error("[SourceRefitClientSmoke] COMPONENT_DIFF {} expected={} actual={}",BuiltInRegistries.DATA_COMPONENT_TYPE.getKey(type),a.get(type),b.get(type));
            throw new AssertionError(why);
        }
    }
    private static void prepare(Minecraft mc){
        prepared=true;mc.options.guiScale().set(3);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.setScreen(null);ArmoryClient.clear();
        mc.player.getInventory().selected=0;mc.getConnection().send(new ServerboundSetCarriedItemPacket(0));
        server(mc,p->{
            p.setGameMode(GameType.CREATIVE);p.setInvulnerable(true);p.getAbilities().flying=true;p.onUpdateAbilities();
            p.getInventory().clearContent();p.getInventory().selected=0;p.setData(ModAttachmentTypes.ARMORY.get(),new CompoundTag());
            IGunOperator.fromLivingEntity(p).initialData();p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);p.setData(ModAttachmentTypes.GUN_SHELL_START_TICK.get(),-1L);p.setData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get(),-100L);
            var held=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());((GunItem)held.getItem()).initializeStoredComponents(held);
            held.set(ModDataComponents.GUN_AMMO.get(),1);held.set(ModDataComponents.GUN_RESERVE.get(),29);held.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:refit_held_fixture");heldId=ShotContext.weaponId(held);
            var stack=gun();var old=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());var pool=WeaponPerkRegistry.traitCandidates(GUN,1);
            check(pool.size()==21,"fixture uses all 21 real original-pool candidates");
            stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(old.archetype(),old.barrel(),old.magazine(),pool,0,
                old.trait2(),old.trait2Selected(),old.originTrait(),old.originSelected(),6,217,903,old.masterworkStat(),old.mods()));
            stack.set(ModDataComponents.GUN_AMMO.get(),17);stack.set(ModDataComponents.GUN_RESERVE.get(),37);stack.set(ModDataComponents.TIER.get(),5);
            stack.set(ModDataComponents.GUN_SKIN.get(),"destiny2_shared:2357830697");stack.set(ModDataComponents.WEAPON_SOURCE.get(),"destiny2mod:refit_nonheld_fixture");
            stack.set(ModDataComponents.LIGHT_LEVEL.get(),247);stack.set(ModDataComponents.CATALYST_KILLS.get(),493);stack.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,Component.literal("纪念 · 已获候选分页测试"));
            weaponId=ShotContext.weaponId(stack);p.getInventory().setItem(0,held);p.getInventory().setItem(9,stack);p.inventoryMenu.broadcastFullState();ready=true;
        });next(1);
    }
    private static GunRefitScreen screen(Minecraft mc){check(mc.screen instanceof GunRefitScreen,"actual weapon detail screen is open");return (GunRefitScreen)mc.screen;}
    private static double px(Minecraft mc,int x){var s=screen(mc);float scale=Math.min(s.width/640f,s.height/360f);return Math.round((s.width-640*scale)/2)+Math.round(x*scale);}
    private static double py(Minecraft mc,int y){var s=screen(mc);float scale=Math.min(s.width/640f,s.height/360f);return Math.round((s.height-360*scale)/2)+Math.round(y*scale);}
    private static void click(Minecraft mc,int x,int y){
        var s=screen(mc);double xx=px(mc,x),yy=py(mc,y);
        check(s.children().stream().anyMatch(c->c instanceof AbstractWidget w&&w.active&&w.visible&&w.isMouseOver(xx,yy)),"enabled actual widget at "+x+","+y);
        check(s.mouseClicked(xx,yy,0),"real mouse press accepted");s.mouseReleased(xx,yy,0);
    }
    private static void page(Minecraft mc,int number){
        var stack=mc.player.getInventory().getItem(9);var ids=stack.get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1();
        for(int i=number*3;i<Math.min(number*3+3,ids.size());i++){
            var def=WeaponPerkRegistry.getPerk(ids.get(i).getPath());check(def!=null,"original candidate metadata exists");String name=def.name();
            check(screen(mc).children().stream().anyMatch(c->c instanceof AbstractWidget w&&w.getX()>=px(mc,168)&&w.getX()<px(mc,204)
                &&w.getMessage().getString().replace("● ","").equals(name)),"page "+(number+1)+" exposes original candidate "+i);
        }
        for(var child:screen(mc).children())if(child instanceof AbstractWidget w)check(w.getX()>=0&&w.getY()>=0&&w.getRight()<=screen(mc).width&&w.getBottom()<=screen(mc).height,"all widgets fit GUI3 viewport");
    }
    private static void capture(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,name,mc.getMainRenderTarget(),message->{});receipt.put(name,"screenshots/"+name);}
    private static void write(Minecraft mc,String status){
        receipt.put("status",status);receipt.put("weapon_id",GUN.toString());receipt.put("instance",weaponId);receipt.put("phase",phase);
        try{Files.writeString(mc.gameDirectory.toPath().resolve("refit-client-acceptance.json"),new GsonBuilder().setPrettyPrinting().create().toJson(receipt));}
        catch(Exception error){throw new IllegalStateException(error);}
    }
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.refitClientSmoke")||finished)return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        try{
            if(failure!=null)throw new AssertionError(failure);
            if(mc.screen instanceof net.minecraft.client.gui.screens.AccessibilityOnboardingScreen){mc.screen.onClose();return;}
            if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null){check(++startup<2400,"world startup timeout");return;}
            if(!prepared){prepare(mc);return;}check(++age<600,"phase "+phase+" timeout; notice="+ArmoryClient.notice());mc.getToasts().clear();
            switch(phase){
                case 1->{if(ready&&age>90&&weaponId.equals(ShotContext.weaponId(mc.player.getInventory().getItem(9)))){
                    server(mc,p->{
                        check(heldId.equals(ShotContext.weaponId(p.getMainHandItem())),"stable real main hand remains unrelated");
                        var stack=p.getInventory().getItem(9);original=stack.copy();heldOriginal=p.getMainHandItem().copy();
                        ArmoryService.sync(p,"");var snapshot=ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY_VIEW.get()),"i9");
                        var state=stack.getOrDefault(ModDataComponents.PERK_ACTIVE.get(),new CompoundTag()).copy();state.putLong("refit_smoke_clock",p.level().getGameTime());stack.set(ModDataComponents.PERK_ACTIVE.get(),state);
                        check(!ItemStack.matches(snapshot,stack),"PERK_ACTIVE changed after the actual server snapshot");permanentEquals(snapshot,stack,"only transient component changed before UI request");
                        p.inventoryMenu.broadcastChanges();snapshotReady=true;
                    });next(2);
                }}
                case 2->{if(snapshotReady&&ArmoryClient.ready()&&age>15){
                    check(heldId.equals(ShotContext.weaponId(mc.player.getMainHandItem())),"client holds stable unrelated instance");
                    mc.setScreen(new GunRefitScreen(mc.player.getInventory().getItem(9),null,()->mc.player.getInventory().getItem(9)));next(3);
                }}
                case 3->{if(age>12){page(mc,0);capture(mc,"refit-owned-page1-gui3.png");
                    for(int n=1;n<7;n++){click(mc,197,251);page(mc,n);}for(int n=0;n<6;n++)click(mc,175,251);page(mc,0);
                    click(mc,197,251);page(mc,1);next(4);
                }}
                case 4->{if(age>12){capture(mc,"refit-owned-page2-gui3.png");click(mc,182,158);next(5);}}
                case 5->{if(age>12&&ArmoryClient.ready()&&mc.player.getInventory().getItem(9).get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1Selected()==3){
                    server(mc,p->{
                        var actual=p.getInventory().getItem(9);var expected=original.copy();expected.set(ModDataComponents.WEAPON_PERK_DATA.get(),original.get(ModDataComponents.WEAPON_PERK_DATA.get()).withSelection(1,3));
                        check(weaponId.equals(ShotContext.weaponId(actual)),"same non-held weapon UUID persists");permanentEquals(expected,actual,"every permanent weapon component survives real network transaction");
                        permanentEquals(heldOriginal,p.getMainHandItem(),"unrelated main-hand components remain unchanged");
                        check(actual.get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1().equals(WeaponPerkRegistry.traitCandidates(GUN,1)),"all 21 instance candidates remain original and unchanged");verified=true;
                    });next(6);
                }}
                case 6->{if(verified&&age>12){page(mc,1);capture(mc,"refit-owned-applied-gui3.png");
                    receipt.put("candidate_count",21);receipt.put("all_seven_pages_checked",true);receipt.put("selected_absolute_index",3);receipt.put("supplier_resolved_actual_source","i9");
                    receipt.put("telemetry_changed_after_server_snapshot",true);receipt.put("real_ui_mouse_and_network",true);receipt.put("all_permanent_components_preserved",true);receipt.put("unrelated_main_hand_preserved",true);
                    write(mc,"PASS");Destiny2Mod.LOGGER.info("[SourceRefitClientSmoke] PASS {}",receipt);finished=true;mc.stop();
                }}
                default->throw new AssertionError("Unexpected refit phase "+phase);
            }
        }catch(Throwable error){
            receipt.put("failure",error.toString());write(mc,"FAIL");Destiny2Mod.LOGGER.error("[SourceRefitClientSmoke] FAIL",error);finished=true;mc.stop();
        }
    }
}
