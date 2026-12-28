package com.atlanticpho.destiny2mod.client.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.JukeboxSong;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import java.util.*;
import java.util.function.Supplier;
import static com.atlanticpho.destiny2mod.client.gui.BackpackFunctions.*;

/** UI-only mappings for the remaining native upgrades. Inventory and processing stay in the owner mod. */
final class BackpackUpgradeExtras {
    private BackpackUpgradeExtras(){}
    static String kind(Object value){return switch(value.getClass().getSimpleName()){
        case "FilterUpgradeContainer"->"io_filter";
        case "ContentsFilteredUpgradeContainer"->"restock";
        case "DepositUpgradeContainer"->"deposit";
        case "RefillUpgradeContainer"->"sb_refill";
        case "ToolSwapperUpgradeContainer"->"toolswapper";
        case "InceptionUpgradeContainer"->"inception";
        case "StonecutterUpgradeContainer","SawmillUpgradeContainer","BlockTransformationUpgradeContainer"->"converter";
        case "AnvilUpgradeContainer"->"anvil";
        case "SmithingUpgradeContainer"->"smithing";
        case "BatteryUpgradeContainer"->"battery";
        case "AlchemyUpgradeContainer"->"alchemy";
        case "JukeboxUpgradeContainer"->"jukebox";
        case "JukeboxUpgrade"->"traveler_jukebox";
        case "LanternUpgrade"->"lantern";
        default->"other";
    };}
    private static Control control(int x,int y,int w,Supplier<String> text,Runnable action){return new Control(x,y,w,text,action);}
    private static Control toggle(Object v,String get,String action,String title,int x,int y,int w){return control(x,y,w,()->title+((Boolean)invoke(v,get)?"：开":"：关"),()->invoke(v,action));}
    private static Control flag(Object v,String get,String set,String title,int x,int y,int w){return control(x,y,w,()->title+((Boolean)invoke(v,get)?"：开":"：关"),()->invoke(v,set,!(Boolean)invoke(v,get)));}
    private static void cycle(Object v,String get,String set){var e=(Enum<?>)invoke(v,get);invoke(v,set,e.getDeclaringClass().getEnumConstants()[(e.ordinal()+1)%e.getDeclaringClass().getEnumConstants().length]);}
    private static boolean advanced(Object v){return net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(((ItemStack)invoke(v,"getUpgradeStack")).getItem()).getPath().startsWith("advanced_");}
    static void appendControls(Panel p,AbstractContainerMenu menu,List<Control> out){
        var v=p.value();
        switch(p.kind()){
            case "io_filter"->out.add(control(0,19,160,()->"方向："+label(invoke(v,"getDirection")),()->cycle(v,"getDirection","setDirection")));
            case "inception"->out.add(control(0,19,160,()->"取用顺序："+label(invoke(v,"getInventoryOrder")),()->cycle(v,"getInventoryOrder","setInventoryOrder")));
            case "toolswapper"->{
                out.add(flag(v,"shouldSwapWeapon","setSwapWeapon","自动切换武器",0,19,160));
                out.add(control(0,38,160,()->"工具："+label(invoke(v,"getToolSwapMode")),()->cycle(v,"getToolSwapMode","setToolSwapMode")));
            }
            case "anvil","smithing","converter"->{
                out.add(flag(v,"shouldShiftClickIntoStorage","setShiftClickIntoStorage","产物移入背包",0,19,160));
                if(p.kind().equals("converter"))out.add(flag(v,"shouldRefillInput","setRefillInput","自动补料",0,38,160));
            }
            case "jukebox"->{
                out.add(control(0,19,78,()->"播放",()->invoke(v,"play")));
                out.add(control(82,19,78,()->"停止",()->invoke(v,"stop")));
                if(advanced(v)){
                    out.add(control(0,38,78,()->"上一首",()->invoke(v,"previous")));
                    out.add(control(82,38,78,()->"下一首",()->invoke(v,"next")));
                    out.add(toggle(v,"isShuffleEnabled","toggleShuffle","随机",0,57,78));
                    out.add(control(82,57,78,()->"循环："+label(invoke(v,"getRepeatMode")),()->invoke(v,"toggleRepeat")));
                }
            }
            case "traveler_jukebox"->{
                out.add(new Control(0,19,78,()->"播放",()->travelerMusic(p,menu,true),()->travelerOwner(menu)&&(Integer)invoke(invoke(menu,"getWrapper"),"getScreenID")==2&&(Boolean)invoke(v,"canPlayRecord")));
                out.add(new Control(82,19,78,()->"停止",()->travelerMusic(p,menu,false),()->travelerOwner(menu)&&(Boolean)invoke(v,"isPlayingRecord")));
            }
            case "alchemy"->{
                if(advanced(v)){
                    out.add(control(0,19,160,()->"效果缺失："+((Boolean)invoke(v,"shouldMatchAll")?"任意一种":"全部"),()->invoke(v,"toggleMatchAll")));
                    out.add(toggle(v,"shouldMatchDuration","toggleMatchDuration","匹配时长",0,38,78));
                    out.add(toggle(v,"shouldMatchAmplifier","toggleMatchAmplifier","匹配强度",82,38,78));
                    if((Boolean)invoke(v,"hasEntityMatchOption"))out.add(control(0,57,160,()->"目标："+label(invoke(v,"getEntityMatch")),()->invoke(v,"toggleEntityMatch")));
                }
                int top=alchemyRowsY(p);
                for(int n=0;n<p.slots().size();n++){
                    int i=n,y=top+alchemyRowOffset(p,n);
                    out.add(new Control(32,y,128,()->label(invoke(v,"getCondition",i)),()->invoke(v,"toggleCondition",i),()->!(Boolean)invoke(v,"hasNoFilter",i)));
                    if(hurt(v,i)){
                        out.add(new Control(32,y+19,92,()->"− 生命 < "+Math.round(((Number)invoke(v,"getValue",i)).floatValue()*100)+"%",()->changeAlchemy(v,i,-.05f),()->hurt(v,i)));
                        out.add(new Control(128,y+19,32,()->"+",()->changeAlchemy(v,i,.05f),()->hurt(v,i)));
                    }
                }
            }
            case "sb_refill"->{
                if((Boolean)invoke(v,"allowsTargetSlotSelection"))for(int n=0;n<p.slots().size();n++){
                    int i=n;out.add(control(32,19+n*19,128,()->"目标："+((Component)invoke(invoke(v,"getTargetSlot",i),"getDescription")).getString(),()->invoke(v,"setTargetSlot",i,invoke(invoke(v,"getTargetSlot",i),"next"))));
                }
            }
            case "captured_mob"->out.add(new Control(0,19,160,()->"释放生物",()->releaseMob((UUID)invoke(v,"id")),()->menu.getCarried().isEmpty()));
        }
    }
    static int alchemyRowsY(Panel p){return !advanced(p.value())?19:(Boolean)invoke(p.value(),"hasEntityMatchOption")?76:57;}
    static int alchemyRowOffset(Panel p,int row){int y=0;for(int i=0;i<row;i++)y+=hurt(p.value(),i)?39:19;return y;}
    private static boolean hurt(Object v,int i){return !(Boolean)invoke(v,"hasNoFilter",i)&&invoke(v,"getCondition",i).toString().equals("HURT");}
    private static void changeAlchemy(Object v,int i,float delta){if(hurt(v,i))invoke(v,"setValue",i,Math.clamp(((Number)invoke(v,"getValue",i)).floatValue()+delta,0,1));}
    static List<Caption> captions(Panel p){var v=p.value();return switch(p.kind()){
        case "battery"->List.of(new Caption(0,19,160,()->invoke(v,"getEnergyStored")+" / "+invoke(v,"getMaxEnergyStored")+" FE"));
        case "anvil"->List.of(new Caption(0,61,160,()->"经验消耗："+invoke(v,"getCost")));
        case "jukebox"->List.of(new Caption(0,advanced(v)?76:38,160,()->jukeboxStatus(v)));
        case "traveler_jukebox"->List.of(new Caption(0,38,160,()->(Boolean)invoke(v,"isPlayingRecord")?"正在播放": "已停止"));
        case "passive"->List.of();
        case "captured_mob"->List.of(new Caption(0,0,160,()->"生命 "+invoke(v,"currentHealth")+" / "+invoke(v,"maxHealth")));
        default->List.of();
    };}
    private static String jukeboxStatus(Object v){var slot=(Optional<?>)invoke(v,"getDiscSlotActive");if(slot.isEmpty())return "已停止";return "播放中 · 剩余 "+Math.max(0,(((Number)invoke(v,"getDiscFinishTime")).longValue()-Minecraft.getInstance().level.getGameTime())/20)+" 秒";}
    static List<?> recipes(Panel p){return (List<?>)invoke(invoke(p.value(),"getRecipeContainer"),"getRecipeList");}
    static ItemStack recipeStack(Object recipe){return ((RecipeHolder<?>)recipe).value().getResultItem(Minecraft.getInstance().level.registryAccess());}
    static void selectRecipe(Panel p,int index){invoke(invoke(p.value(),"getRecipeContainer"),"selectRecipe",index);}
    static int selectedRecipe(Panel p){return (Integer)invoke(invoke(p.value(),"getRecipeContainer"),"getSelectedRecipe");}
    private static boolean travelerOwner(AbstractContainerMenu menu){return (Boolean)invoke(invoke(menu,"getWrapper"),"isOwner",Minecraft.getInstance().player);}
    private static java.lang.ref.WeakReference<net.minecraft.client.resources.sounds.AbstractTickableSoundInstance> travelerRecord=new java.lang.ref.WeakReference<>(null);
    private static void travelerMusic(Panel p,AbstractContainerMenu menu,boolean play){
        var mc=Minecraft.getInstance();if(!travelerOwner(menu))return;
        var wrapped=invoke(menu,"getWrapper");boolean worn=(Integer)invoke(wrapped,"getScreenID")==2;
        if(play&&(!worn||!(Boolean)invoke(p.value(),"canPlayRecord")))return;
        travelerAction(0,p.id(),play,3);
        if(!worn)return;
        var disk=(ItemStack)invoke(field(p.value(),"diskHandler"),"getStackInSlot",0);
        // The native screen starts the owner's moving sound locally; the packet handles the other players.
        var previous=travelerRecord.get();
        if(previous!=null)mc.getSoundManager().stop(previous);
        travelerRecord.clear();
        if(play)JukeboxSong.fromStack(mc.level.registryAccess(),disk).ifPresent(song->{
                var sound=(net.minecraft.client.resources.sounds.AbstractTickableSoundInstance)BackpackClientAccess.construct(BackpackClientAccess.type("com.tiviacz.travelersbackpack.inventory.upgrades.jukebox.JukeboxWidget$MovingSound"),mc.player,song.value().soundEvent().value());mc.getSoundManager().play(sound);travelerRecord=new java.lang.ref.WeakReference<>(sound);mc.gui.setNowPlaying(song.value().description());
        });
        if((Boolean)field(BackpackClientAccess.type("com.tiviacz.travelersbackpack.TravelersBackpack"),"vinurlLoaded")){
            var type=BackpackClientAccess.type("com.tiviacz.travelersbackpack.compat.vinurl.ServerboundVinURL"+(play?"Start":"Stop")+"Packet");
            PacketDistributor.sendToServer((CustomPacketPayload)(play?BackpackClientAccess.construct(type,disk):BackpackClientAccess.construct(type,disk,true)));
        }
    }
    static List<?> capturedMobs(AbstractContainerMenu menu){
        return (List<?>)invoke(BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedbackpacks.upgrades.mobcatcher.MobCatcherStorage"),"getCapturedMobs",invoke(menu,"getStorageWrapper"));
    }
    static void releaseMob(UUID id){PacketDistributor.sendToServer((CustomPacketPayload)BackpackClientAccess.construct(BackpackClientAccess.type("net.p3pp3rf1y.sophisticatedbackpacks.network.MobCatcherReleasePayload"),id));}
    private static String label(Object value){return switch(value.toString()){
        case "BOTH"->"输入 / 输出";case "INPUT"->"输入";case "OUTPUT"->"输出";
        case "MAIN_FIRST"->"外层优先";case "INCEPTED_FIRST"->"内层优先";
        case "ANY"->"所有物品";case "ONLY_TOOLS"->"仅工具";case "NO_SWAP"->"不切换";
        case "NO"->"关闭";case "ONE"->"单曲";case "ALL"->"全部";
        case "NEVER"->"禁用";case "ALWAYS"->"始终";case "UNDER_WATER"->"水下";case "ON_FIRE"->"着火";
        case "FALLING"->"下落";case "MINING"->"挖掘";case "SPRINTING"->"冲刺";case "HURT"->"低生命";case "NEGATIVE_EFFECT"->"负面效果";
        case "ENTITIES"->"生物";case "PLAYERS"->"玩家";case "PLAYERS_AND_ENTITIES"->"玩家和生物";
        default->value.toString();
    };}
}
