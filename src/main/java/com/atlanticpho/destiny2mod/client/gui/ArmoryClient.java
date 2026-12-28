package com.atlanticpho.destiny2mod.client.gui;

import com.atlanticpho.destiny2mod.menu.*;
import com.atlanticpho.destiny2mod.network.NetworkHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import java.util.*;

public final class ArmoryClient {
    private static CompoundTag data=new CompoundTag();
    record Entry(String key,ItemStack stack,int group,boolean gear,String name,String searchName,int light) {}
    private record SourceGroup(String source,int group) {}
    private static final Map<String,Entry> entries=new LinkedHashMap<>();
    private static Map<SourceGroup,List<String>> sourceKeys=Map.of();
    private static net.minecraft.client.multiplayer.ClientLevel decodedLevel;
    private static net.minecraft.locale.Language language;
    private static boolean decodePending,metadataPending;
    private static long revision;
    private static NativeCharacterOptions.Exchange exchange;
    private static String notice="";private static long noticeUntil;
    public static void clear(){data=new CompoundTag();entries.clear();sourceKeys=Map.of();decodedLevel=null;language=null;decodePending=false;metadataPending=false;notice="";exchange=null;revision++;}
    public static void receive(CompoundTag tag){
        data=tag.copy();decodePending=true;prepare();
        var result=tag.getCompound("ActionResult");
        if(exchange!=null&&!exchange.accept(result,System.nanoTime()*1e-6))exchange=null;
        if(!tag.getString("Notice").isEmpty()){notice=tag.getString("Notice");noticeUntil=System.currentTimeMillis()+5000;}
        if(Minecraft.getInstance().screen instanceof ArmoryScreen screen)screen.refreshView();
    }
    /** Called at a successful resource publication, never from an item render. */
    public static void resourcesChanged(){metadataPending=true;exchange=null;prepare();}
    static void closePresentation(){exchange=null;}
    static NativeSubclassTransitions.Instance exchange(String key){
        if(exchange==null)return null;
        if(!exchange.advance(System.nanoTime()*1e-6)){exchange=null;return null;}
        return exchange.forSlot(key);
    }
    /** Reception, screen init and client tick are the only decoding/metadata refresh points. */
    static void prepare(){
        var level=Minecraft.getInstance().level;if(level==null)return;
        var currentLanguage=net.minecraft.locale.Language.getInstance();
        boolean decode=decodePending||decodedLevel!=level;
        if(!decode&&!metadataPending&&language==currentLanguage)return;
        var next=new LinkedHashMap<String,Entry>();
        for(String key:decode?data.getAllKeys():entries.keySet()){
            if(!slotKey(key))continue;
            var previous=entries.get(key);
            var stack=decode?ItemStack.parseOptional(level.registryAccess(),data.getCompound(key)):previous==null?ItemStack.EMPTY:previous.stack();
            if(stack.isEmpty())continue;
            String name=stack.getHoverName().getString();
            next.put(key,new Entry(key,stack,ArmoryService.group(stack),ArmoryService.gear(stack),name,name.toLowerCase(Locale.ROOT),
                stack.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.LIGHT_LEVEL.get(),0)));
        }
        var grouped=new HashMap<SourceGroup,List<String>>();
        for(var entry:next.values()){
            String source=entry.key().substring(0,1);
            grouped.computeIfAbsent(new SourceGroup(source,-1),k->new ArrayList<>()).add(entry.key());
            if(entry.group()>=0)grouped.computeIfAbsent(new SourceGroup(source,entry.group()),k->new ArrayList<>()).add(entry.key());
        }
        grouped.replaceAll((key,keys)->keys.stream().sorted(Comparator.comparingInt(String::length).thenComparing(Comparator.naturalOrder())).toList());
        entries.clear();entries.putAll(next);sourceKeys=Map.copyOf(grouped);decodedLevel=level;language=currentLanguage;decodePending=false;metadataPending=false;revision++;
    }
    /** Actual vanilla slot delivery updates presentation only; the server capability snapshot stays untouched. */
    public static void containerSlotChanged(int containerId,int slot){
        var player=Minecraft.getInstance().player;if(player==null||!GuardianMenuSession.showing())return;
        if(containerId==-2){inventorySlotChanged(slot);return;}
        var menu=containerId==0?player.inventoryMenu:player.containerMenu;
        if(menu.containerId!=containerId||slot<0||slot>=menu.slots.size())return;
        var changed=menu.getSlot(slot);if(changed.container==player.getInventory())inventorySlotChanged(changed.getContainerSlot());
    }
    public static void containerContentsChanged(int containerId){
        var player=Minecraft.getInstance().player;if(player==null||!GuardianMenuSession.showing()
            ||containerId!=0&&containerId!=player.containerMenu.containerId)return;
        boolean changed=false;for(int slot=0;slot<36;slot++)changed|=replaceLive("i"+slot,player.getInventory().getItem(slot));
        if(changed)regroupLive("i",36);
        equipmentChanged(player.getId());
    }
    public static void equipmentChanged(int entityId){
        var player=Minecraft.getInstance().player;if(player==null||player.getId()!=entityId||!GuardianMenuSession.showing())return;
        boolean changed=false;for(int slot=0;slot<6;slot++)changed|=replaceLive("a"+slot,ArmoryService.armor(player,slot));
        if(changed)regroupLive("a",6);
    }
    private static void inventorySlotChanged(int slot){
        var player=Minecraft.getInstance().player;
        if(slot>=0&&slot<36){if(replaceLive("i"+slot,player.getInventory().getItem(slot)))regroupLive("i",36);}
        else if(slot>=36&&slot<40)equipmentChanged(player.getId());
    }
    private static boolean replaceLive(String key,ItemStack stack){
        var old=entries.get(key);if(old==null?stack.isEmpty():ItemStack.matches(old.stack(),stack))return false;
        if(stack.isEmpty())entries.remove(key);
        else{var copy=stack.copy();String name=copy.getHoverName().getString();entries.put(key,new Entry(key,copy,ArmoryService.group(copy),ArmoryService.gear(copy),name,name.toLowerCase(Locale.ROOT),
                copy.getOrDefault(com.atlanticpho.destiny2mod.component.ModDataComponents.LIGHT_LEVEL.get(),0)));
            if(old!=null&&old.group()==entries.get(key).group()){revision++;return false;}
        }
        return true;
    }
    private static void regroupLive(String source,int count){
        var grouped=new HashMap<>(sourceKeys);grouped.keySet().removeIf(key->key.source().equals(source));
        for(int slot=0;slot<count;slot++){var entry=entries.get(source+slot);if(entry==null)continue;
            grouped.computeIfAbsent(new SourceGroup(source,-1),key->new ArrayList<>()).add(entry.key());
            if(entry.group()>=0)grouped.computeIfAbsent(new SourceGroup(source,entry.group()),key->new ArrayList<>()).add(entry.key());
        }
        grouped.replaceAll((key,keys)->key.source().equals(source)?List.copyOf(keys):keys);sourceKeys=Map.copyOf(grouped);revision++;
    }
    private static boolean slotKey(String key){
        if(key.length()<2||"irva".indexOf(key.charAt(0))<0)return false;
        for(int i=1;i<key.length();i++)if(key.charAt(i)<'0'||key.charAt(i)>'9')return false;
        return true;
    }
    static long revision(){return revision;}
    static Entry entry(String key){return entries.get(key);}
    public static ItemStack stack(String key){var entry=entries.get(key);return entry==null||Minecraft.getInstance().level!=decodedLevel?ItemStack.EMPTY:entry.stack().copy();}
    public static String notice(){return System.currentTimeMillis()<noticeUntil?notice:"";}
    public static int capacity(boolean vault){return data.getInt(vault?"VaultCapacity":"ReserveCapacity");}
    public static boolean ready(){return !data.getString("Token").isEmpty();}
    public static void action(String operation,String source){
        if(!ready())return;
        String token=data.getString("Token");var entry=entries.get(source);String target=null;
        if(entry!=null&&operation.equals("equip")&&entry.group()>=0)target="i"+entry.group();
        else if(entry!=null&&operation.startsWith("armor:"))target="a"+operation.substring(6);
        if(target!=null&&!target.equals(source)&&GuardianMenuSession.showing())
            exchange=new NativeCharacterOptions.Exchange(token,source,target,entries.containsKey(target),System.nanoTime()*1e-6);
        NetworkHandler.sendToServer(new ArmoryPacket.Action(token,operation,source));data.putString("Token","");
    }
    public static boolean shader(String weaponId,String shader,String source){
        if(!ready())return false;
        NetworkHandler.sendToServer(new com.atlanticpho.destiny2mod.network.SkinRequestPacket(weaponId,shader,source,data.getString("Token")));
        data.putString("Token","");return true;
    }
    public static List<String> keys(String source,int group){
        return sourceKeys.getOrDefault(new SourceGroup(source,group<0?-1:group),List.of());
    }
    private ArmoryClient(){}
}
