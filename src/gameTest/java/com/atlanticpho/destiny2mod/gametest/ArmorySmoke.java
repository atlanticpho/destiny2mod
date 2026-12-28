package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.menu.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

@EventBusSubscriber(modid="destiny2mod",value=Dist.CLIENT)
public final class ArmorySmoke {
    private static int ticks,phase,at;private static boolean started;private static volatile boolean ready;private static volatile String failure;
    private static ArmorOverviewScreen character;
    private static void check(boolean value,String message){if(!value)throw new IllegalStateException(message);}
    private static ItemStack gun(String name){var s=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());s.set(DataComponents.CUSTOM_NAME,Component.literal(name));s.set(ModDataComponents.LIGHT_LEVEL.get(),217);s.set(ModDataComponents.GUN_AMMO.get(),1);s.set(ModDataComponents.TIER.get(),5);s.set(ModDataComponents.RARITY.get(),com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY);
        var perks=com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.roll(net.minecraft.resources.ResourceLocation.parse("destiny2_gunpack:mountaintop"),com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY);
        s.set(ModDataComponents.WEAPON_PERK_DATA.get(),perks.withMasterwork(5,72,1234));return s;}
    private static void set(ServerPlayer p,CompoundTag data,String key,ItemStack stack){data.put(key,stack.save(p.registryAccess()));}
    private static ItemStack get(ServerPlayer p,String key){return ArmoryService.read(p,p.getData(ModAttachmentTypes.ARMORY.get()),key);}
    private static void action(ServerPlayer p,String op,String source){ArmoryService.sync(p,"");ArmoryService.action(p,new ArmoryPacket.Action(p.getData(ModAttachmentTypes.ARMORY_VIEW.get()).getString("Token"),op,source));}
    private static ItemStack selectableGun(){
        var s=new ItemStack(ModRegistry.MINDBENDERS_GUN.get());var id=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(s).getGunId(s);
        var d=WeaponPerkRegistry.roll(id,com.atlanticpho.destiny2mod.component.Rarity.LEGENDARY);var owned=WeaponPerkRegistry.traitCandidates(id,1).stream().limit(3).toList();check(owned.size()>1,"fixture owns alternate traits");
        s.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(d.archetype(),d.barrel(),d.magazine(),owned,0,d.trait2(),0,d.originTrait(),0,0,0,0,d.masterworkStat(),d.mods()));return s;
    }
    private static void verifyArmorAndPerks(ServerPlayer p){
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        var head=ArmorItems.create("brave_titan",ArmorSlot.HEAD,1,217,new java.util.Random(7));
        var old=new ItemStack(Items.IRON_HELMET);p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,old.copy());p.getInventory().setItem(10,head.copy());
        action(p,"armor:0","i10");check(ItemStack.matches(ArmorEquipment.get(p,ArmorSlot.HEAD),head)&&ItemStack.matches(p.getInventory().getItem(10),old),"armor exchange works with full inventory");
        var gloves=ArmorItems.create("brave_titan",ArmorSlot.GAUNTLET,1,217,new java.util.Random(9));p.getInventory().setItem(11,gloves.copy());
        action(p,"armor:3","i11");check(ItemStack.matches(ArmorEquipment.get(p,ArmorSlot.GAUNTLET),gloves),"curio glove slot exchange");
        var before=ArmorEquipment.get(p,ArmorSlot.HEAD).copy();p.getInventory().setItem(12,ArmorItems.create(ArmorSlot.HEAD,1,GuardianClass.HUNTER,ArmorArchetype.values()[0],217,new java.util.Random(8)));
        action(p,"armor:0","i12");check(ItemStack.matches(before,ArmorEquipment.get(p,ArmorSlot.HEAD)),"wrong class rejected");
        p.getInventory().setItem(10,new ItemStack(Items.DIAMOND_HELMET));ArmoryService.sync(p,"");var request=new ArmoryPacket.Action(p.getData(ModAttachmentTypes.ARMORY_VIEW.get()).getString("Token"),"armor:0","i10");p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,new ItemStack(Items.GOLDEN_HELMET));ArmoryService.action(p,request);check(p.getInventory().getItem(10).is(Items.DIAMOND_HELMET),"stale worn destination rejected");
        var cursed=new ItemStack(Items.IRON_HELMET);cursed.enchant(p.registryAccess().lookupOrThrow(net.minecraft.core.registries.Registries.ENCHANTMENT).getOrThrow(net.minecraft.world.item.enchantment.Enchantments.BINDING_CURSE),1);p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.HEAD,cursed);action(p,"armor:0","i10");check(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.HEAD).is(Items.IRON_HELMET),"binding curse retained");
        var data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();set(p,data,"v88",new ItemStack(Items.DIAMOND_BOOTS));p.setData(ModAttachmentTypes.ARMORY.get(),data);p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,new ItemStack(Items.IRON_BOOTS));action(p,"armor:5","v88");check(p.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(Items.DIAMOND_BOOTS)&&get(p,"v88").is(Items.IRON_BOOTS),"vault boots swap");
        p.getInventory().setItem(9,selectableGun());action(p,"perk:1:0:1","i9");check(p.getInventory().getItem(9).get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1Selected()==1,"non-held owned perk switches");
        action(p,"perk:1:0:2","i9");action(p,"perk:1:1:99","i9");check(p.getInventory().getItem(9).get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1Selected()==1,"stale/unowned perk selection rejected");
        data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();set(p,data,"v87",selectableGun());p.setData(ModAttachmentTypes.ARMORY.get(),data);action(p,"perk:1:0:1","v87");check(get(p,"v87").get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1Selected()==1,"vault owned perk persists");
        Destiny2Mod.LOGGER.info("[ArmorySmoke] PASS armor inventory/curio/vault swaps, class/curse/stale rejection, non-held and stored owned perks");
    }
    private static void verify(ServerPlayer p){
        p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.getInventory().clearContent();
        p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);p.setData(ModAttachmentTypes.GUN_SHELL_START_TICK.get(),-1L);p.setData(ModAttachmentTypes.GUN_LAST_SHOOT_TIME.get(),-100L);
        com.atlanticpho.destiny2mod.api.entity.IGunOperator.fromLivingEntity(p).initialData();
        var data=new CompoundTag();for(int i=0;i<9;i++)set(p,data,"r"+i,gun("reserve-"+i));for(int i=0;i<90;i++)set(p,data,"v"+i,gun("vault-"+i));p.setData(ModAttachmentTypes.ARMORY.get(),data);
        for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.COBBLESTONE,64));
        var old=gun("equipped");p.getInventory().setItem(0,old.copy());var candidate=get(p,"r0").copy();
        ArmoryService.sync(p,"");var request=new ArmoryPacket.Action(p.getData(ModAttachmentTypes.ARMORY_VIEW.get()).getString("Token"),"equip","r0");ArmoryService.action(p,request);
        check(ItemStack.matches(p.getInventory().getItem(0),candidate)&&ItemStack.matches(get(p,"r0"),old),"full capacity atomic exchange preserves components");
        ArmoryService.action(p,request);check(ItemStack.matches(p.getInventory().getItem(0),candidate),"replayed request rejected");
        action(p,"inventory","v0");check(!get(p,"v0").isEmpty(),"full normal inventory preserves source");
        var before=get(p,"v0").copy();action(p,"equip","v0");check(ItemStack.matches(p.getInventory().getItem(0),before)&&ItemStack.matches(get(p,"v0"),candidate),"full vault exchange");
        p.getInventory().setItem(9,gun("stale"));ArmoryService.sync(p,"");var stale=new ArmoryPacket.Action(p.getData(ModAttachmentTypes.ARMORY_VIEW.get()).getString("Token"),"equip","i9");p.getInventory().setItem(9,gun("changed"));ArmoryService.action(p,stale);check(ItemStack.matches(p.getInventory().getItem(0),before),"stale inventory source rejected");
        p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),p.level().getGameTime()+100);action(p,"equip","r0");check(ItemStack.matches(p.getInventory().getItem(0),before),"reload blocks exchange");p.setData(ModAttachmentTypes.GUN_RELOAD_UNTIL.get(),0L);
        action(p,"lock","r0");check(ArmoryService.locked(get(p,"r0")),"lock persists on actual instance");action(p,"equip","r0");check(ArmoryService.locked(p.getInventory().getItem(0)),"lock moves with item");
        var shot=com.atlanticpho.destiny2mod.combat.ShotContext.capture(p,p.getInventory().getItem(0));
        action(p,"equip","r0");var delayed=shot.findWeapon(p);check(!delayed.isEmpty(),"delayed shot locates original stored weapon");delayed.set(ModDataComponents.GUN_AMMO.get(),0);shot.persistWeapon(p,delayed);check(get(p,"r0").getOrDefault(ModDataComponents.GUN_AMMO.get(),-1)==0,"delayed progress writes back to stored instance");
        p.getInventory().setItem(10,get(p,"r0").copy());check(shot.findWeapon(p).isEmpty(),"ambiguous duplicated identity receives no progress");p.getInventory().setItem(10,new ItemStack(Items.COBBLESTONE,64));
        var drop=new net.minecraft.world.entity.item.ItemEntity(p.level(),p.getX(),p.getY(),p.getZ(),gun("full-drop"));drop.setNoPickUpDelay();drop.playerTouch(p);check(!drop.isRemoved()&&!drop.getItem().isEmpty(),"both full retains ground loot");
        data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();data.remove("v89");p.setData(ModAttachmentTypes.ARMORY.get(),data);
        drop.setTarget(java.util.UUID.randomUUID());drop.playerTouch(p);check(get(p,"v89").isEmpty(),"foreign owned drop blocked");drop.setTarget(p.getUUID());drop.setPickUpDelay(30);drop.playerTouch(p);check(get(p,"v89").isEmpty(),"pickup delay retained");drop.setNoPickUpDelay();drop.playerTouch(p);check(drop.isRemoved()&&get(p,"v89").getHoverName().getString().equals("full-drop"),"overflow pickup enters vault even with full MC inventory");
        data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();data.remove("r8");p.setData(ModAttachmentTypes.ARMORY.get(),data);check(ArmoryService.collect(p,gun("priority"))&&get(p,"r8").getHoverName().getString().equals("priority"),"reserve preferred over vault");
        data=p.getData(ModAttachmentTypes.ARMORY.get()).copy();data.remove("v88");data.remove("r7");p.setData(ModAttachmentTypes.ARMORY.get(),data);
        var imported=p.getInventory().getItem(9).copy();action(p,"vault","i9");check(p.getInventory().getItem(9).isEmpty()&&ItemStack.matches(get(p,"v88"),imported),"manual inventory deposit preserves instance");
        action(p,"reserve","v88");check(get(p,"v88").isEmpty()&&ItemStack.matches(get(p,"r7"),imported),"vault to reserve transfer");
        action(p,"inventory","r7");check(get(p,"r7").isEmpty()&&ItemStack.matches(p.getInventory().getItem(9),imported),"reserve to normal inventory transfer");
        p.containerMenu=net.minecraft.world.inventory.ChestMenu.threeRows(1,p.getInventory());var held=p.getInventory().getItem(0).copy();action(p,"equip","r0");check(ItemStack.matches(p.getInventory().getItem(0),held),"other container rejects armory mutation");p.containerMenu=p.inventoryMenu;
        Destiny2Mod.LOGGER.info("[ArmorySmoke] PASS full reserve/vault/inventory exchange, complete components, replay/stale rejection, reload, lock, owned/delayed/full/overflow pickup");
        verifyArmorAndPerks(p);
        // Reproducible layout fixture for screenshots; not production defaults.
        p.getInventory().clearContent();p.getInventory().setItem(0,gun("山巅"));p.getInventory().setItem(1,new ItemStack(ModRegistry.SUNSHOT_GUN.get()));
        for(var item:net.minecraft.core.registries.BuiltInRegistries.ITEM){var s=new ItemStack(item);if(ArmoryService.group(s)==2){p.getInventory().setItem(2,s);break;}}
        data=new CompoundTag();for(int i=0;i<9;i++)set(p,data,"r"+i,gun("山巅 · "+(i+1)));for(int i=0;i<35;i++)set(p,data,"v"+i,i%2==0?gun("山巅 · "+i):new ItemStack(ModRegistry.SUNSHOT_GUN.get()));p.setData(ModAttachmentTypes.ARMORY.get(),data);
        p.getInventory().setItem(9,selectableGun());p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.setData(ModAttachmentTypes.GLIMMER.get(),12847);p.setData(ModAttachmentTypes.BRIGHT_DUST.get(),340);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN);
        for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())com.atlanticpho.destiny2mod.armor.ArmorEquipment.set(p,slot,com.atlanticpho.destiny2mod.armor.ArmorItems.create("brave_titan",slot,1,217,new java.util.Random(4)));
        p.setItemSlot(net.minecraft.world.entity.EquipmentSlot.FEET,new ItemStack(Items.IRON_BOOTS));
        ArmorEquipment.set(p,ArmorSlot.CHEST,ItemStack.EMPTY);ArmorEquipment.set(p,ArmorSlot.LEGS,ItemStack.EMPTY);
        p.getInventory().setItem(10,ArmorItems.create("brave_titan",ArmorSlot.HEAD,2,220,new java.util.Random(1)));
        p.inventoryMenu.broadcastFullState();ArmorEvents.sync(p);ArmoryService.sync(p,"");
    }
    private static void click(Minecraft mc,int x,int y,int button){float s=Math.min(mc.screen.width/640f,mc.screen.height/360f);mc.screen.mouseClicked((mc.screen.width-640*s)/2+x*s,(mc.screen.height-360*s)/2+y*s,button);}
    private static int hoverX,hoverY;
    private static void hover(Minecraft mc,int x,int y){hoverX=x;hoverY=y;}
    @SubscribeEvent public static void hoverFrame(net.neoforged.neoforge.client.event.ScreenEvent.Render.Post event){
        if(!Boolean.getBoolean("destiny2mod.armorySmoke")||event.getScreen()!=character||(phase!=9&&phase!=10&&phase!=11&&phase!=12))return;
        // Render using deterministic GUI coordinates even when the smoke window is unfocused.
        float scale=Math.min(character.width/640f,character.height/360f);
        int x=Math.round((character.width-640*scale)/2+hoverX*scale),y=Math.round((character.height-360*scale)/2+hoverY*scale);
        character.render(event.getGuiGraphics(),x,y,0);event.getGuiGraphics().flush();
    }
    private static void shot(Minecraft mc,String name){Screenshot.grab(mc.gameDirectory,"armory-"+name+".png",mc.getMainRenderTarget(),m->{});}
    private static void next(){phase++;at=ticks;}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        boolean reload=Boolean.getBoolean("destiny2mod.armoryPersistenceSmoke");if(!reload&&!Boolean.getBoolean("destiny2mod.armorySmoke"))return;
        var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++ticks>1600)failure="timeout phase "+phase;
        if(failure!=null){Destiny2Mod.LOGGER.error("[ArmorySmoke] FAIL {}",failure);mc.stop();return;}
        if(mc.player==null||mc.getSingleplayerServer()==null)return;
        mc.getToasts().clear();
        try{
            if(!started){started=true;mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);mc.setScreen(null);var id=mc.player.getUUID();
                mc.getSingleplayerServer().execute(()->{try{var p=mc.getSingleplayerServer().getPlayerList().getPlayer(id);
                    if(reload){check(!get(p,"r0").isEmpty()&&!get(p,"v34").isEmpty(),"storage survives process restart");check(get(p,"r0").getOrDefault(ModDataComponents.LIGHT_LEVEL.get(),0)==217,"components survive restart");Destiny2Mod.LOGGER.info("[ArmorySmoke] PASS separate-process persistent reserve/vault and item components");}else verify(p);ready=true;
                }catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[ArmorySmoke] server",e);}});at=ticks;return;
            }
            if(!ready)return;if(reload){mc.stop();return;}int age=ticks-at;
            if(phase==0&&age>30){character=new ArmorOverviewScreen();mc.setScreen(character);next();}
            else if(phase==1&&age>25){shot(mc,"character");click(mc,225,150,0);check(mc.screen==character,"removed skill strip still clickable");hover(mc,185,150);phase=9;at=ticks;}
            else if(phase==9&&age>15){shot(mc,"weapon-hover");click(mc,185,150,0);phase=2;at=ticks;}
            else if(phase==2&&age>15){shot(mc,"nine-grid");hover(mc,52,164);phase=10;at=ticks;}
            else if(phase==10&&age>15){shot(mc,"comparison-hover");click(mc,52,164,1);phase=3;at=ticks;}
            else if(phase==3&&age>15){check(mc.screen instanceof GunRefitScreen,"stored weapon right-click detail");shot(mc,"stored-detail");mc.screen.onClose();check(mc.screen==character,"detail returns to expanded grid");click(mc,52,164,0);next();}
            else if(phase==4&&age>20){check(mc.player.getInventory().getItem(0).getHoverName().getString().equals("山巅 · 1"),"actual UI click equips stored instance");mc.screen.keyPressed(org.lwjgl.glfw.GLFW.GLFW_KEY_S,0,0);next();}
            else if(phase==5&&age>20){check(mc.screen instanceof ArmoryScreen,"vault entry");shot(mc,"vault");mc.screen.mouseScrolled(200,180,0,-1);next();}
            else if(phase==6&&age>15){shot(mc,"vault-page2");mc.options.guiScale().set(3);mc.resizeDisplay();next();}
            else if(phase==7&&age>15){shot(mc,"vault-compact");mc.screen.onClose();next();}
            else if(phase==8&&age>15){shot(mc,"character-compact");hover(mc,185,150);phase=11;at=ticks;}
            else if(phase==11&&age>15){shot(mc,"weapon-hover-compact");hover(mc,52,242);phase=12;at=ticks;}
            else if(phase==12&&age>15){shot(mc,"weapon-hover-bottom");click(mc,472,100,0);phase=13;at=ticks;}
            else if(phase==13&&age>15){check(mc.screen==character,"armor left click stays in character");shot(mc,"armor-nine-grid");click(mc,510,164,0);phase=14;at=ticks;}
            else if(phase==14&&age>20){check(ArmorEquipment.get(mc.player,ArmorSlot.HEAD).get(ModDataComponents.ARMOR_DATA.get()).tier()==2,"armor grid click equips");click(mc,472,100,1);check(mc.screen instanceof ArmorWorkshopScreen,"armor right click details");mc.setScreen(new GuardianRecordsScreen(character.session(),2));phase=15;at=ticks;}
            else if(phase==15&&age>20){shot(mc,"progress-font");mc.setScreen(new GunRefitScreen(mc.player.getInventory().getItem(9),character,9));phase=16;at=ticks;}
            else if(phase==16&&age>20){check(mc.screen.children().stream().noneMatch(w->w instanceof net.minecraft.client.gui.components.Button b&&b.getMessage().getString().contains("候选池")),"pool button removed");click(mc,182,188,0);phase=17;at=ticks;}
            else if(phase==17&&age>20){check(mc.player.getInventory().getItem(9).get(ModDataComponents.WEAPON_PERK_DATA.get()).trait1Selected()==1,"actual detail UI selects non-held perk");shot(mc,"perk-selected");mc.screen.onClose();Destiny2Mod.LOGGER.info("[ArmorySmoke] PASS character/header/skills, nine-grid click equip, stored detail return, vault pagination and GUI 2/3");mc.stop();}
        }catch(Throwable e){failure=e.toString();Destiny2Mod.LOGGER.error("[ArmorySmoke] client",e);}
    }
}

