package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.client.gui.*;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.client.*;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.*;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import java.util.*;
import java.util.function.Supplier;

/** Native equipped ability packet, real armor modifier and server cooldown in the isolated world. */
@EventBusSubscriber(modid=Destiny2Mod.MODID,value=Dist.CLIENT)
public final class TravelerAbilitySmoke {
    private static int tick,start,phase,cooldown;
    private static boolean prepared;
    private static volatile boolean ready;
    private static volatile Throwable failure;
    private static GuardianMenuSession session;
    private static Runnable staleAction;
    private static final ResourceLocation ARMOR=ResourceLocation.parse("travelersbackpack:diamond_backpack_armor");
    private static void check(boolean ok,String message){if(!ok)throw new IllegalStateException(message);}
    private static Object call(Object o,String name,Object...args)throws Exception{for(var type=o.getClass();type!=null;type=type.getSuperclass())for(var m:type.getDeclaredMethods())if(m.getName().equals(name)&&m.getParameterCount()==args.length){m.setAccessible(true);return m.invoke(o,args);}throw new NoSuchMethodException(name);}
    private static Object field(Object o,String name)throws Exception{var f=o.getClass().getDeclaredField(name);f.setAccessible(true);return f.get(o);}
    private static ItemStack item(String id){return new ItemStack(BuiltInRegistries.ITEM.get(ResourceLocation.parse("travelersbackpack:"+id)));}
    private interface Work{void run(ServerPlayer p)throws Exception;}
    private static void server(Minecraft mc,Work work){ready=false;var id=mc.player.getUUID();mc.getSingleplayerServer().execute(()->{try{work.run(mc.getSingleplayerServer().getPlayerList().getPlayer(id));ready=true;}catch(Throwable e){failure=e;}});}
    private static void next(int n){phase=n;start=tick;}
    private static Object wrapper(AbstractContainerMenu m)throws Exception{return call(m,"getWrapper");}
    private static Object config(String group,String key)throws Exception{var c=Class.forName("com.tiviacz.travelersbackpack.config.TravelersBackpackConfig").getField("SERVER").get(null);var g=c.getClass().getField(group).get(c);return g.getClass().getField(key).get(g);}
    @SuppressWarnings("unchecked") private static DataComponentType<Boolean> enabledType(){return (DataComponentType<Boolean>)BuiltInRegistries.DATA_COMPONENT_TYPE.get(ResourceLocation.parse("travelersbackpack:ability_enabled"));}
    @SuppressWarnings("unchecked") private static List<Item> allowed()throws Exception{return (List<Item>)Class.forName("com.tiviacz.travelersbackpack.common.BackpackAbilities").getField("ALLOWED_ABILITIES").get(null);}
    private static void equip(ServerPlayer p,ItemStack bag){top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(p).orElseThrow().getStacksHandler("back").orElseThrow().getStacks().setStackInSlot(0,bag);}
    private static void setup(ServerPlayer p)throws Exception{
        call(config("backpackSettings","allowOpeningFromSlot"),"set",true);call(config("backpackSettings","allowOnlyEquippedBackpack"),"set",false);call(config("backpackAbilities","enableBackpackAbilities"),"set",true);
        equip(p,ItemStack.EMPTY);p.setInvulnerable(true);p.setGameMode(net.minecraft.world.level.GameType.SURVIVAL);p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);p.getInventory().clearContent();
        p.getInventory().setItem(9,item("standard"));p.getFoodData().setFoodLevel(20);p.inventoryMenu.broadcastChanges();
    }
    private static void open(){var mc=Minecraft.getInstance();GuardianBackpacks.open(GuardianBackpacks.entries(mc.player).getFirst(),session);}
    private static Button button(){return (Button)Minecraft.getInstance().screen.children().stream().filter(c->c instanceof Button b&&b.visible&&b.getMessage().getString().startsWith("特殊能力：")).findFirst().orElseThrow();}
    private static void press(){var mc=Minecraft.getInstance();var b=button();mc.screen.mouseClicked(b.getX()+b.getWidth()/2.,b.getY()+9,0);mc.screen.mouseReleased(b.getX()+b.getWidth()/2.,b.getY()+9,0);}
    private static Object functions()throws Exception{return field(Minecraft.getInstance().screen,"functions");}
    private static Object ability()throws Exception{for(var p:(List<?>)field(functions(),"panels"))if(call(p,"kind").equals("ability"))return p;return null;}
    private static String status()throws Exception{var captions=(List<?>)call(functions(),"captions",ability());return ((Supplier<?>)call(captions.getFirst(),"text")).get().toString();}
    private static void statusMatches()throws Exception{int ticks=(Integer)call(wrapper(Minecraft.getInstance().player.containerMenu),"getCooldown");String expected=ticks>0?"冷却 "+ticks/1200+":"+String.format(Locale.ROOT,"%02d",ticks/20%60):"已关闭";check(status().equals(expected),"caption uses native cooldown exactly: "+status()+" / "+expected);}
    private static void shot(String name){var mc=Minecraft.getInstance();mc.getToasts().clear();Screenshot.grab(mc.gameDirectory,"traveler-ability-"+name+".png",mc.getMainRenderTarget(),m->{});}
    @SubscribeEvent public static void tick(ClientTickEvent.Post event){
        if(!Boolean.getBoolean("destiny2mod.travelerAbilitySmoke"))return;var mc=Minecraft.getInstance();mc.noRender=false;mc.options.pauseOnLostFocus=false;
        if(++tick>3500)failure=new IllegalStateException("timeout "+phase);
        if(failure!=null){Destiny2Mod.LOGGER.error("[TravelerAbilitySmoke] FAIL phase {}",phase,failure);mc.stop();return;}
        if(mc.player==null||mc.level==null||mc.getSingleplayerServer()==null)return;
        try{
            if(!prepared){prepared=true;mc.setScreen(null);mc.options.guiScale().set(2);mc.resizeDisplay();mc.options.framerateLimit().set(60);server(mc,TravelerAbilitySmoke::setup);next(0);return;}
            if(!ready||tick-start<25)return;
            switch(phase){
                case 0->{session=new ArmorOverviewScreen().session();session.open(1);next(1);}
                case 1->{open();next(2);}
                case 2->{check(mc.screen instanceof GuardianBackpackScreen,"unified screen");check(ability()==null,"ordinary backpack has no ability controls");mc.screen.onClose();server(mc,p->{var bag=item("diamond");bag.set(enabledType(),false);p.getInventory().setItem(9,bag);p.inventoryMenu.broadcastChanges();});next(3);}
                case 3->{open();next(4);}
                case 4->{check(ability()==null,"inventory-carried diamond cannot toggle worn ability");mc.screen.onClose();server(mc,p->{equip(p,p.getInventory().removeItemNoUpdate(9));p.inventoryMenu.broadcastChanges();});next(5);}
                case 5->{open();next(6);}
                case 6->{check(ability()!=null&&button().active,"worn ability available inline");check(button().getMessage().getString().endsWith("关"),"opening preserves explicit off");server(mc,p->check(p.getAttribute(Attributes.ARMOR).getModifier(ARMOR)==null,"off has no armor modifier"));press();next(7);}
                case 7->{check(button().getMessage().getString().endsWith("开")&&status().equals("已启用"),"server enabled state reflected");server(mc,p->{check((Boolean)call(wrapper(p.containerMenu),"isAbilityEnabled"),"packet enabled native component");check(p.getAttribute(Attributes.ARMOR).getModifier(ARMOR)!=null,"actual native armor ability applied");});shot("enabled");mc.screen.onClose();next(8);}
                case 8->{open();next(9);}
                case 9->{check(button().getMessage().getString().endsWith("开"),"reopen persists on");press();next(10);}
                case 10->{server(mc,p->{check(!(Boolean)call(wrapper(p.containerMenu),"isAbilityEnabled"),"packet disabled native component");check(p.getAttribute(Attributes.ARMOR).getModifier(ARMOR)==null,"native removal clears armor modifier");});var controls=(List<?>)call(functions(),"controls",ability());staleAction=(Runnable)call(controls.getFirst(),"action");call(config("backpackAbilities","enableBackpackAbilities"),"set",false);next(11);}
                case 11->{check(!button().active&&status().equals("服务器已禁用此能力"),"global server config disables control");press();staleAction.run();shot("disabled");next(12);}
                case 12->{server(mc,p->check(!(Boolean)call(wrapper(p.containerMenu),"isAbilityEnabled"),"global disabled normal and stale clicks ignored"));call(config("backpackAbilities","enableBackpackAbilities"),"set",true);check(allowed().remove(item("diamond").getItem()),"fixture removes configured allowed ability");next(13);}
                case 13->{check(!button().active&&status().equals("服务器已禁用此能力"),"per-backpack server allow list respected");staleAction.run();next(14);}
                case 14->{server(mc,p->check(!(Boolean)call(wrapper(p.containerMenu),"isAbilityEnabled"),"per-item disabled stale click ignored"));allowed().add(item("diamond").getItem());next(15);}
                case 15->{check(button().active,"config restore re-enables same control");press();next(16);}
                case 16->{server(mc,p->check(p.getAttribute(Attributes.ARMOR).getModifier(ARMOR)!=null,"restored config allows native armor again"));press();next(17);}
                case 17->{mc.screen.onClose();server(mc,p->{var bag=item("chicken");bag.set(enabledType(),false);equip(p,bag);});mc.options.guiScale().set(3);mc.resizeDisplay();next(18);}
                case 18->{open();next(19);}
                case 19->{server(mc,p->{check(p.getAttribute(Attributes.ARMOR).getModifier(ARMOR)==null,"diamond modifier removed after swap");call(wrapper(p.containerMenu),"setCooldown",440);});next(20);}
                case 20->{statusMatches();cooldown=(Integer)call(wrapper(mc.player.containerMenu),"getCooldown");check(cooldown>0,"fixture server cooldown synchronized");next(21);}
                case 21->{if(tick-start<130)return;statusMatches();check((Integer)call(wrapper(mc.player.containerMenu),"getCooldown")<cooldown,"native cooldown ticks while screen open and ability off");shot("cooldown");server(mc,p->call(wrapper(p.containerMenu),"setCooldown",0));next(22);}
                case 22->{statusMatches();check(status().equals("已关闭"),"zero cooldown does not pretend ability enabled");press();next(23);}
                case 23->{check((Boolean)call(wrapper(mc.player.containerMenu),"isAbilityEnabled"),"chicken native toggle enabled");check((Integer)call(wrapper(mc.player.containerMenu),"getCooldown")>0&&status().startsWith("冷却 "),"native first-switch starts configured chicken cooldown");next(24);}
                case 24->{shot("chicken-enabled");press();next(25);}
                case 25->{server(mc,p->check(!(Boolean)call(wrapper(p.containerMenu),"isAbilityEnabled"),"chicken off persisted"));mc.screen.onClose();next(26);}
                case 26->{open();next(27);}
                case 27->{statusMatches();check(!button().getMessage().getString().endsWith("开"),"reopen preserves off with native cooldown");Destiny2Mod.LOGGER.info("[TravelerAbilitySmoke] PASS ordinary and carried restrictions; equipped native ability packet, real diamond armor modifier on/off and reopen persistence; global and per-item config disabling including stale actions; chicken native synced cooldown ticks while open/off and first-toggle configured cooldown; GUI 2/3");mc.screen.onClose();mc.stop();}
            }
        }catch(Throwable e){failure=e;}
    }
}
