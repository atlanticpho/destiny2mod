package com.atlanticpho.destiny2mod.ghost;

import com.atlanticpho.destiny2mod.armor.ArmorArchetype;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import java.util.*;

/** Inventory plugs and SandboxPerk text from the same Bungie 245114 manifest.
 * The first attachment value is a transaction revision, followed by four socket hashes. */
@EventBusSubscriber(modid="destiny2mod")
public final class GhostMods {
    public static final int CAPACITY=10;
    public enum Kind { XP, CACHE, RESOURCE, COMBO, GLIMMER, FOCUS, HARVEST, CORE, PUBLIC }
    public record Plug(int key,String name,String info,int cost,Kind kind,int amount,ArmorArchetype focus){
        public int slot(){return switch(kind){case XP->1;case CACHE,RESOURCE,COMBO->2;case CORE->4;default->3;};}
    }
    private static final Map<Integer,Plug> DEFS=new LinkedHashMap<>();
    private static final ArmorArchetype[] TYPES=ArmorArchetype.values();
    private static void add(long hash,String title,String info,int cost,Kind kind,int amount,ArmorArchetype focus){
        DEFS.put((int)hash,new Plug((int)hash,title,info,cost,kind,amount,focus));
    }
    static {
        add(1820053069L,"闪烁之光","获得的经验值增加2%。",1,Kind.XP,2,null);
        add(1820053068L,"微弱之光","获得的经验值增加3%。",2,Kind.XP,3,null);
        add(1820053071L,"希望之光","获得的经验值增加5%。",3,Kind.XP,5,null);
        add(1820053070L,"燃烧之光","获得的经验值增加8%。",4,Kind.XP,8,null);
        add(1820053065L,"指引之光","获得的经验值增加10%。",5,Kind.XP,10,null);
        add(1820053064L,"盲目之光","获得的经验值增加12%。",6,Kind.XP,12,null);
        add(275904581L,"贫瘠微光加速器","微光获取量提高5%。",1,Kind.GLIMMER,5,null);
        add(275904580L,"标准微光加速器","微光获取量提高10%。",2,Kind.GLIMMER,10,null);
        add(275904583L,"适量微光加速器","微光获取量提高20%。",3,Kind.GLIMMER,20,null);
        add(275904582L,"巨大微光加速器","微光获取量提高35%。",4,Kind.GLIMMER,35,null);
        add(275904577L,"超载微光加速器","微光获取量提高50%。",5,Kind.GLIMMER,50,null);
        add(275904576L,"终极微光加速器","微光获取量提高65%。",6,Kind.GLIMMER,65,null);
        add(2868519241L,"楷模典范护甲商","获取的随机属性护甲更有可能掉落楷模典范框架：超能为主要属性，近战为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.PARAGON);
        add(2094823172L,"壁垒护甲商","获取的随机属性护甲更有可能掉落堡垒框架：生命值为主要属性，职业为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.BULWARK);
        add(3017854987L,"掷雷手护甲商","获取的随机属性护甲更有可能掉落掷雷手框架：手雷为主要属性，超能为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.GRENADIER);
        add(2479815754L,"搏击手护甲商","获取的随机属性护甲更有可能掉落搏击手框架：近战为主要属性，生命值为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.BRAWLER);
        add(2261115701L,"枪手护甲商","获取的随机属性护甲更有可能掉落枪手框架：武器为主要属性，手雷为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.GUNNER);
        add(3340021875L,"专家护甲商","获取的随机属性护甲更有可能掉落专家框架：职业为主要属性，武器为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.SPECIALIST);
        add(2570630406L,"突围者护甲商","获取的随机属性护甲更有可能掉落突围者框架：生命值为主要属性，手雷为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.SIEGEBREAKER);
        add(3457794063L,"突击手护甲商","获取的随机属性护甲更有可能掉落突击手框架：近战为主要属性，武器为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.SKIRMISHER);
        add(2135480054L,"爆破专家护甲商","获取的随机属性护甲更有可能掉落爆破专家框架：手雷为主要属性，职业为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.DEMOLITIONIST);
        add(23016037L,"装甲兵护甲商","获取的随机属性护甲更有可能掉落装甲兵框架：超能为主要属性，生命值为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.COLOSSUS);
        add(3259193064L,"掠夺者护甲商","获取的随机属性护甲更有可能掉落掠夺者框架：职业为主要属性，近战为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.REAVER);
        add(954094982L,"高能者护甲商","获取的随机属性护甲更有可能掉落高能者框架：武器为主要属性，超能为次要属性。",2,Kind.FOCUS,0,ArmorArchetype.POWERHOUSE);
        add(1718784636L,"战利品搜寻者","探测20米范围内的缓存箱。",1,Kind.CACHE,20,null);
        add(1718784637L,"战利品追寻者","探测30米范围内的缓存箱。",2,Kind.CACHE,30,null);
        add(1718784638L,"缓存宝箱寻找者","探测40米范围内的缓存箱。",3,Kind.CACHE,40,null);
        add(1718784639L,"宝藏猎人","探测50米范围内的缓存箱。",4,Kind.CACHE,50,null);
        add(1718784632L,"专家追踪者","探测75米范围内的缓存箱。",5,Kind.CACHE,75,null);
        add(782611302L,"不稳定资源探测器","探测20米范围内的资源。",1,Kind.RESOURCE,20,null);
        add(782611303L,"临时资源探测器","探测30米范围内的资源。",2,Kind.RESOURCE,30,null);
        add(782611300L,"稳定资源探测器","探测40米范围内的资源。",3,Kind.RESOURCE,40,null);
        add(782611301L,"强化资源探测器","探测50米范围内的资源。",4,Kind.RESOURCE,50,null);
        add(782611298L,"完美资源探测器","探测75米范围内的资源。",5,Kind.RESOURCE,75,null);
        add(3520505384L,"综合探测器","探测40米范围内的缓存箱或资源。",1,Kind.COMBO,40,null);
        add(3520505385L,"混合探测器","探测50米范围内的缓存箱或资源。",2,Kind.COMBO,50,null);
        add(1515139595L,"丰盛收割","在收割时有几率获得额外微光。",3,Kind.HARVEST,0,null);
        add(3142708267L,"核心收割","完成仪式活动时获得额外的强化核心。",1,Kind.CORE,0,null);
        add(3055419104L,"公共抵御者","在所有目的地的公共事件中获得更好的战利品。",5,Kind.PUBLIC,0,null);
    }
    public static List<Plug> options(int slot){return DEFS.values().stream().filter(d->d.slot()==slot).toList();}
    public static Plug get(int key){return DEFS.get(key);}
    public static java.util.List<Long> sockets(net.minecraft.world.entity.player.Player player){
        var shell=com.atlanticpho.destiny2mod.collection.CollectionCatalogue.ENTRIES.get(
                com.atlanticpho.destiny2mod.collection.CollectionCatalogue.selected(player,"ghost"));
        return shell==null?List.of():shell.modSockets();
    }
    public static List<Integer> state(ServerPlayer p){return p.getData(ModAttachmentTypes.GHOST_MODS.get());}
    public static int spent(List<Integer> keys){
        int total=0;
        for(int i=1;i<keys.size();i++){
            int key=keys.get(i);if(key==0)continue;
            var mod=get(key);if(mod==null||mod.slot()!=i)return Integer.MAX_VALUE;
            total+=mod.cost;
        }
        return total;
    }
    public static String apply(ServerPlayer p,int revision,int slot,int key){
        if(slot==0)return "";
        var current=state(p);
        if(!p.isAlive()||p.isSpectator()||p.containerMenu!=p.inventoryMenu||current.getFirst()!=revision
                ||revision<0||revision==Integer.MAX_VALUE)return "配置已改变，请重新选择";
        if(slot<1||slot>4||slot>sockets(p).size()||key!=0&&(get(key)==null||get(key).slot()!=slot))return "无效的机灵模组";
        if(current.get(slot)==key)return "已选择此配置";
        var next=new ArrayList<>(current);next.set(slot,key);
        if(spent(next)>CAPACITY)return "机灵能量不足";
        next.set(0,revision+1);
        p.setData(ModAttachmentTypes.GHOST_MODS.get(),List.copyOf(next));
        if(slot==2)GhostDetectors.refresh(p,true);
        return key==0?"已拆除":"已应用";
    }
    public static ArmorArchetype roll(ServerPlayer p,Random random){
        var plug=p==null||sockets(p).size()<3?null:get(state(p).get(3));
        if(plug==null||plug.focus==null)return TYPES[random.nextInt(TYPES.length)];
        if(random.nextBoolean())return plug.focus;
        int pick=random.nextInt(TYPES.length-1);
        return TYPES[pick>=plug.focus.ordinal()?pick+1:pick];
    }
    // Carry fractions across small pickups, without modifying admin grants, balances or refunds.
    private static int boosted(ServerPlayer p,int amount,Kind kind,int socket,String remainder){
        if(sockets(p).size()<socket)return amount;
        var plug=get(state(p).get(socket));
        if(plug==null||plug.kind!=kind||amount<=0)return amount;
        long bonus=(long)amount*plug.amount+Math.clamp(p.getPersistentData().getInt(remainder),0,99);
        p.getPersistentData().putInt(remainder,(int)(bonus%100));
        return (int)Math.min(Integer.MAX_VALUE,amount+bonus/100);
    }
    public static int glimmer(ServerPlayer p,int amount){return boosted(p,amount,Kind.GLIMMER,3,"destiny2mod.ghostGlimmerFraction");}
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void xp(net.neoforged.neoforge.event.entity.player.PlayerXpEvent.XpChange e){
        if(!e.isCanceled()&&e.getEntity() instanceof ServerPlayer p&&e.getAmount()>0)
            e.setAmount(boosted(p,e.getAmount(),Kind.XP,1,"destiny2mod.ghostXpFraction"));
    }
    // Only the summoned ghost searches. Query already loaded containers and item entities,
    // never load or scan block volumes to service a detector.
    private static boolean installed(ServerPlayer p,int slot,Kind kind){
        var keys=state(p);
        if(keys.size()<=slot||keys.get(slot)==0||sockets(p).size()<slot)return false;
        var plug=get(keys.get(slot));
        return plug!=null&&plug.kind()==kind;
    }
    // MC economy: only actual generated loot, never placement, creative or cancelled breaks.
    @SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
    public static void harvest(net.neoforged.neoforge.event.level.BlockDropsEvent event){
        if(event.isCanceled()||!(event.getBreaker() instanceof ServerPlayer p)||p.isCreative()||p.isSpectator()
            ||event.getDrops().isEmpty()||!installed(p,3,Kind.HARVEST))return;
        var block=event.getState();
        boolean ripe=block.getBlock() instanceof net.minecraft.world.level.block.CropBlock crop&&crop.isMaxAge(block);
        if(!ripe&&(!block.is(net.neoforged.neoforge.common.Tags.Blocks.ORES)
                ||!GhostDetectors.consumeNatural(event.getLevel(),event.getPos())))return;
        if(!ripe&&event.getDrops().stream().noneMatch(d->d.getItem().is(net.neoforged.neoforge.common.Tags.Items.RAW_MATERIALS)
                ||d.getItem().is(net.neoforged.neoforge.common.Tags.Items.GEMS)))return;
        var level=event.getLevel();
        var center=event.getPos().getCenter();
        var server=level.getServer();
        server.tell(new net.minecraft.server.TickTask(server.getTickCount(),()->{
            if(!event.isCanceled()&&!event.getDrops().isEmpty()&&p.getRandom().nextInt(4)==0)
                com.atlanticpho.destiny2mod.loot.LootDrops.glimmer(level,center,10,p.getUUID());
        }));
    }
    /** Called once after the activity receipt is committed. Patrol is not a ritual. */
    public static void completed(ServerPlayer p,String id){
        if((id.equals("shaxx_assessment")||id.equals("iron_patrol")||id.equals("field_recovery"))
                &&installed(p,4,Kind.CORE)){
            var stack=new net.minecraft.world.item.ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.WORKSHOP_ITEMS.get("enhancement_core").get());
            if(!p.getInventory().add(stack))p.drop(stack,false);
        }
    }
    /** Effect only. Unbound until real public events exist. 100 is a provisional MC amount. */
    public static void applyPublicDefender(ServerPlayer p){
        if(installed(p,3,Kind.PUBLIC))
            com.atlanticpho.destiny2mod.loot.LootDrops.glimmer(p.serverLevel(),p.position(),100,p.getUUID());
    }
    private GhostMods(){}
}
