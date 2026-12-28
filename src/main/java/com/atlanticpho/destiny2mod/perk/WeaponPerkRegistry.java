package com.atlanticpho.destiny2mod.perk;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.component.Perk;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.component.WeaponPerkData;
import com.atlanticpho.destiny2mod.component.WeaponPerkSlot;
import com.atlanticpho.destiny2mod.component.WeaponPerks;
import com.atlanticpho.destiny2mod.light.LightConfig;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;

/**
 * 武器 perk 注册表：
 * - weapon_perks.json：perk 定义（id/name/slot/type/params）
 * - weapon_perk_pools/&lt;gun_id&gt;.json：每把枪的 perk 池（perk1/perk2/perk3 候选列表）
 * 掉落时从池内随机；命令/创造模式取池内第一顺位。
 */
public final class WeaponPerkRegistry {
    private static final Map<String, WeaponPerk> PERKS = new java.util.concurrent.ConcurrentHashMap<>();
    private static final Gson POOL_GSON = new Gson();
    private record PoolFile(PerkPool pool,List<WeaponPerk> metadata) {}
    private record Exemplar(Rarity rarity, WeaponPerkData data) {}
    private record Catalog(Map<ResourceLocation, PerkPool> pools, Map<String, WeaponPerk> sourceDefinitions,
                           Map<ResourceLocation,PoolFile> builtins, Map<ResourceLocation,Exemplar> creative) {
        Catalog(Map<ResourceLocation, PerkPool> pools, Map<String, WeaponPerk> sourceDefinitions) {
            this(pools, sourceDefinitions, Map.of(), Map.of());
        }
        Catalog {
            // Several inventory definitions reference the same icon. Resolve only
            // exact source paths, never localized names or similar-looking perks.
            var images=new HashMap<String,WeaponPerk>();
            for(var perk:sourceDefinitions.values()){
                if(perk.icon()!=null&&perk.source_icon_url()!=null&&!perk.source_icon_url().isBlank())
                    images.put(perk.source_icon_url(),perk);
            }
            if(!images.isEmpty()){
                sourceDefinitions.replaceAll((id,perk)->{
                    var image=images.get(perk.source_icon_url());
                    return perk.icon()==null&&image!=null?perk.withIcon(image):perk;
                });
            }
            sourceDefinitions=Map.copyOf(sourceDefinitions);
        }
    }
    private static volatile Catalog serverCatalog = new Catalog(Map.of(), Map.of());
    private static volatile Catalog clientCatalog = serverCatalog;
    private static final String POOL_PATH = "weapon_perk_pools";

    private WeaponPerkRegistry() {
    }

    /** 加载 perk 定义（两端都可调用）。 */
    public static void init() {
        try (InputStream is = Destiny2Mod.class.getResourceAsStream("/data/destiny2mod/weapon_perks.json")) {
            if (is == null) {
                Destiny2Mod.LOGGER.warn("weapon_perks.json 未找到");
                return;
            }
            PerkList list = POOL_GSON.fromJson(new java.io.InputStreamReader(is, StandardCharsets.UTF_8), PerkList.class);
            if (list != null && list.perks != null) {
                for (WeaponPerk d : list.perks) {
                    PERKS.put(d.id(), d);
                }
            }
            Destiny2Mod.LOGGER.info("已加载 {} 个武器 Perk 定义", PERKS.size());
        } catch (Exception e) {
            Destiny2Mod.LOGGER.error("加载 weapon_perks.json 失败", e);
        }
    }

    /** 服务端只发布当前数据包选中的词条池。客户端展示由 prepareClientPools 准备。 */
    public static void loadPools(ResourceManager manager) {
        preparePools(manager).run();
    }

    /** Preparation has no live-table side effect; the selected server resource owner commits it. */
    public static Runnable preparePools(ResourceManager manager) {
        var prepared=readPools(manager,false);
        return () -> {
            publish(prepared, true);
            Destiny2Mod.LOGGER.info("已加载 {} 个武器 Perk 池", prepared.pools.size());
        };
    }

    /** Local creative exemplars and display/stat readers have their own resource catalog. */
    public static Runnable prepareClientPools(ResourceManager manager) {
        var next=readPools(manager,true);
        return () -> publish(next, false);
    }

    private static Catalog readPools(ResourceManager manager,boolean client){
        var pools=new HashMap<ResourceLocation,PerkPool>();
        var definitions=new HashMap<String,WeaponPerk>();
        var shared=new HashMap<WeaponPerk,WeaponPerk>();
        Map<ResourceLocation,PoolFile> bundled=client?new HashMap<>():Map.of();
        Map<ResourceLocation,Rarity> rarities=client?new HashMap<>():Map.of();
        if(client){
            var previous=clientCatalog.builtins;
            for(var holder:com.atlanticpho.destiny2mod.api.item.gun.GunItemManager.getAllGunItems()){
                if(!(holder.value() instanceof com.atlanticpho.destiny2mod.item.GunItem gun))continue;
                var id=gun.registeredGunId();
                if(rarities.putIfAbsent(id,gun.getFixedRarity())!=null)continue;
                var file=previous.get(id);
                if(file==null){
                    try(var in=WeaponPerkRegistry.class.getResourceAsStream("/data/"+id.getNamespace()
                            +"/weapon_perk_pools/"+id.getPath()+".json")){
                        if(in==null)continue;
                        var rows=new java.util.ArrayList<WeaponPerk>();
                        var pool=parsePoolRows(in,row->rows.add(shared.computeIfAbsent(row,k->k)));
                        file=new PoolFile(pool,List.copyOf(rows));
                    }catch(Exception error){
                        Destiny2Mod.LOGGER.error("[PerkPool] failed to read {}",id,error);
                        continue;
                    }
                }
                bundled.put(id,file);
                pools.put(id,file.pool);
                for(var row:file.metadata)definitions.merge(row.id(),row,WeaponPerkRegistry::mergeMetadata);
            }
        }
        // Pack pools replace their item entry but can contribute metadata to other items.
        if(manager!=null){
            var converter=new FileToIdConverter(POOL_PATH,".json");
            var rows=new java.util.ArrayList<WeaponPerk>();
            for(var entry:converter.listMatchingResources(manager).entrySet()){
                var id=converter.fileToId(entry.getKey());
                rows.clear();
                try(var stream=entry.getValue().open()){
                    var pool=parsePoolRows(stream,row->rows.add(shared.computeIfAbsent(row,k->k)));
                    pools.put(id,pool);
                    for(var row:rows)definitions.merge(row.id(),row,WeaponPerkRegistry::mergeMetadata);
                }catch(Exception error){
                    Destiny2Mod.LOGGER.error("[PerkPool] failed to read {}",id,error);
                }
            }
        }
        if(!client){
            return new Catalog(Map.copyOf(pools),definitions);
        }
        var creative=HashMap.<ResourceLocation,Exemplar>newHashMap(rarities.size());
        for(var entry:rarities.entrySet()){
            var id=entry.getKey();
            var pool=pools.get(id);
            if(pool!=null){
                var rarity=entry.getValue();
                creative.put(id,new Exemplar(rarity,exemplar(pool,rarity)));
            }
        }
        return new Catalog(Map.copyOf(pools),definitions,bundled,creative);
    }

    private static WeaponPerk mergeMetadata(WeaponPerk earlier,WeaponPerk incoming) {
        // Keep the winning pool's metadata. An incomplete binding must not
        // erase a packaged image of the same identity and original source.
        if(incoming.icon()==null&&earlier.icon()!=null&&incoming.source_icon_url()!=null
                &&incoming.source_icon_url().equals(earlier.source_icon_url()))return incoming.withIcon(earlier);
        return incoming;
    }

    private static final TypeToken<List<String>> STRINGS=new TypeToken<>(){};
    private static final TypeToken<Map<String,String>> PLUGS=new TypeToken<>(){};
    private static final TypeToken<Map<String,Integer>> INTS=new TypeToken<>(){};
    private static final TypeToken<Map<String,Double>> WEIGHTS=new TypeToken<>(){};

    private static PerkPool parsePoolRows(InputStream input,java.util.function.Consumer<WeaponPerk> receive){
        var reader=new JsonReader(new java.io.InputStreamReader(input, StandardCharsets.UTF_8));
        reader.setLenient(true);
        List<String> archetypes=null,barrels=null,magazines=null,trait1=null,trait2=null,origin=null;
        List<String> fixedTraits=null,stats=null,extra=null;
        Map<String,Integer> masterwork=null,candidates=null;
        Map<String,String> plugs=null;
        Map<String,Double> weights=null;
        String fixed=null;
        try{
            reader.beginObject();
            while(reader.hasNext()){
                switch(reader.nextName()){
                    case "archetypes" -> archetypes=POOL_GSON.fromJson(reader,STRINGS);
                    case "barrels" -> barrels=POOL_GSON.fromJson(reader,STRINGS);
                    case "magazines" -> magazines=POOL_GSON.fromJson(reader,STRINGS);
                    case "trait1" -> trait1=POOL_GSON.fromJson(reader,STRINGS);
                    case "trait2" -> trait2=POOL_GSON.fromJson(reader,STRINGS);
                    case "origin" -> origin=POOL_GSON.fromJson(reader,STRINGS);
                    case "masterwork_overrides","masterworkOverrides" -> masterwork=POOL_GSON.fromJson(reader,INTS);
                    case "weights" -> weights=POOL_GSON.fromJson(reader,WEIGHTS);
                    case "trait_candidates" -> candidates=POOL_GSON.fromJson(reader,INTS);
                    case "fixed_archetype" -> fixed=POOL_GSON.fromJson(reader,String.class);
                    case "fixed_traits" -> fixedTraits=POOL_GSON.fromJson(reader,STRINGS);
                    case "masterwork_stats" -> stats=POOL_GSON.fromJson(reader,STRINGS);
                    case "initial_plugs" -> plugs=POOL_GSON.fromJson(reader,PLUGS);
                    case "source_extra_perks" -> extra=POOL_GSON.fromJson(reader,STRINGS);
                    case "source_perks" -> {
                        reader.beginArray();
                        while(reader.hasNext()){
                            receive.accept(POOL_GSON.fromJson(reader,WeaponPerk.class));
                        }
                        reader.endArray();
                    }
                    default -> reader.skipValue();
                }
            }
            reader.endObject();
        }catch(java.io.IOException error){throw new java.io.UncheckedIOException(error);}
        return new PerkPool(archetypes,barrels,magazines,trait1,trait2,origin,masterwork,weights,
                candidates,fixed,fixedTraits,stats,plugs,extra);
    }

    /** 掉落 roll（GDD §8.1 稀有度门控）：白/绿=框架+1固定特性；蓝=+弹膛/弹匣/单候选Trait1；紫=全量（双列多候选+Origin）；金=全固定（另行处理）。 */
    @Nullable
    public static WeaponPerkData roll(ResourceLocation gunId, Rarity rarity) {
        return roll(gunId, rarity, new WeaponRollContext(1, null, List.of(), LightConfig.random()));
    }

    /** All randomness is supplied by the loot caller; origins never consume RNG. */
    @Nullable
    public static WeaponPerkData roll(ResourceLocation gunId, Rarity rarity, WeaponRollContext context) {
        return rollPool(pools().get(gunId),rarity,context);
    }

    private static WeaponPerkData rollPool(PerkPool pool,Rarity rarity,WeaponRollContext context) {
        if (pool == null) return null;
        boolean legendary = rarity == Rarity.LEGENDARY;
        boolean exotic = rarity == Rarity.EXOTIC;
        boolean attachments = legendary || rarity == Rarity.RARE;
        int count = legendary ? Math.clamp(pool.traitCandidates().getOrDefault("tier" + context.tier(), context.candidates()), 1, 3) : 1;
        List<ResourceLocation> origins = legendary
            ? (context.origins().isEmpty() ? pool.origin().stream().map(WeaponPerkRegistry::toId).filter(java.util.Objects::nonNull).distinct().limit(2).toList()
                                         : context.origins()) : List.of();
        var stats = pool.masterworkStats().isEmpty()
            ? List.of(WeaponPerkData.MasterworkStat.STABILITY, WeaponPerkData.MasterworkStat.HANDLING,
                WeaponPerkData.MasterworkStat.RELOAD, WeaponPerkData.MasterworkStat.RANGE)
            : pool.masterworkStats().stream().map(WeaponPerkData.MasterworkStat::byName).distinct().toList();
        return new WeaponPerkData(pool.fixedArchetype() != null ? toId(pool.fixedArchetype()) : exotic ? null : firstOf(pool.archetypes()),
            exotic ? fixedPart(pool,"barrel",pool.barrels()) : attachments ? sampleOne(pool.barrels(),context.random(),pool.weights(),null) : null,
            exotic ? fixedPart(pool,"magazine",pool.magazines()) : attachments ? sampleOne(pool.magazines(),context.random(),pool.weights(),null) : null,
            exotic ? pool.fixedTraits().stream().map(WeaponPerkRegistry::toId).filter(java.util.Objects::nonNull).limit(1).toList() : attachments ? sample(pool.trait1(), count, context.random(), pool.weights())
                : pool.trait1().stream().map(WeaponPerkRegistry::toId).filter(java.util.Objects::nonNull).limit(1).toList(), 0,
            legendary ? sample(pool.trait2(), count, context.random(), pool.weights()) : exotic ? pool.fixedTraits().stream().map(WeaponPerkRegistry::toId).filter(java.util.Objects::nonNull).skip(1).limit(1).toList() : List.of(), 0,
            origins, 0, 0, 0, 0, stats.get(context.random().nextInt(stats.size())), List.of());
    }

    private static ResourceLocation fixedPart(PerkPool pool,String key,List<String> choices) {
        String initial=pool.initialPlugs().get(key);
        return initial!=null&&choices.contains(initial)?toId(initial):null;
    }

    private static ResourceLocation sampleOne(List<String> ids, java.util.Random random, Map<String,Double> weights, ResourceLocation excluded) {
        var available=candidates(ids,weights,excluded);
        return available.isEmpty()?null:available.get(pick(available,random,weights));
    }

    private static List<ResourceLocation> sample(List<String> ids,int count,java.util.Random random,Map<String,Double> weights) {
        var available=candidates(ids,weights,null);
        if(available.isEmpty())return List.of();
        if(count==1)return List.of(available.get(pick(available,random,weights)));
        var result=new java.util.ArrayList<ResourceLocation>(Math.min(count,available.size()));
        while(result.size()<count&&!available.isEmpty())result.add(available.remove(pick(available,random,weights)));
        return result;
    }

    private static java.util.ArrayList<ResourceLocation> candidates(List<String> ids,Map<String,Double> weights,ResourceLocation excluded) {
        var available=new java.util.ArrayList<ResourceLocation>(ids.size());
        for(int i=0;i<ids.size();i++){
            var id=toId(ids.get(i));
            if(id==null||id.equals(excluded)||available.contains(id))continue;
            double weight=weightOf(weights,id);
            if(Double.isFinite(weight)&&weight>0&&weight<=1_000_000)available.add(id);
        }
        return available;
    }

    private static double weightOf(Map<String,Double> weights,ResourceLocation id){
        Double value=weights.isEmpty()?null:weights.get(id.toString());
        return value==null?1.0:value;
    }

    private static int pick(List<ResourceLocation> available,java.util.Random random,Map<String,Double> weights) {
        // Keep DoubleStream.sum compensation and the original order of RNG calls.
        double total=0,compensation=0;
        for(int i=0;i<available.size();i++){
            double adjusted=weightOf(weights,available.get(i))-compensation;
            double sum=total+adjusted;
            compensation=(sum-total)-adjusted;
            total=sum;
        }
        double pick=random.nextDouble()*(total-compensation);
        int index=0;
        while(index<available.size()-1&&(pick-=weightOf(weights,available.get(index)))>=0)index++;
        return index;
    }

    /** Reshaping changes only the requested column; returns null when no change is possible. */
    public static WeaponPerkData reshape(ResourceLocation gunId, WeaponPerkData data, int tier, int column, java.util.Random random) {
        var pool = pools().get(gunId);
        if (pool == null || data == null || column < 0 || column > 3) return null;
        var barrel = data.barrel(); var magazine = data.magazine();
        var t1 = data.trait1(); var t2 = data.trait2();
        int n = Math.clamp(pool.traitCandidates().getOrDefault("tier" + Math.clamp(tier, 1, 5), tier == 5 ? 3 : tier >= 3 ? 2 : 1), 1, 3);
        if (column < 2) {
            var old = column == 0 ? barrel : magazine;
            var sampled = sampleOne(column == 0 ? pool.barrels() : pool.magazines(),random,pool.weights(),old);
            if (sampled==null) return null;
            if (column == 0) barrel = sampled; else magazine = sampled;
        } else if (column == 2) t1 = sample(pool.trait1(), n, random, pool.weights());
        else t2 = sample(pool.trait2(), n, random, pool.weights());
        if ((column == 2 && t1.isEmpty()) || (column == 3 && t2.isEmpty())) return null;
        var next = new WeaponPerkData(data.archetype(), barrel, magazine, t1, column == 2 ? 0 : data.trait1Selected(),
            t2, column == 3 ? 0 : data.trait2Selected(), data.originTrait(), data.originSelected(),
            data.masterworkTier(), data.masterworkProgress(), data.masterworkKills(), data.masterworkStat(), data.mods());
        return next.equals(data) ? null : next;
    }

    /** Stable creative exemplar; ordinary loot must supply its actual Tier and source. */
    @Nullable
    public static WeaponPerkData firstSlots(ResourceLocation gunId, Rarity rarity) {
        var owner=catalog();
        var prepared=owner.creative().get(gunId);
        if(prepared!=null&&prepared.rarity()==rarity)return prepared.data();
        return exemplar(owner.pools().get(gunId),rarity);
    }

    private static WeaponPerkData exemplar(PerkPool pool,Rarity rarity) {
        if(pool==null)return null;
        var result=rollPool(pool, rarity, new WeaponRollContext(5,
            ResourceLocation.parse("destiny2mod:creative"), List.of(), new java.util.Random(0)));
        if(pool.initialPlugs().isEmpty())return result;
        String barrel=pool.initialPlugs().get("barrel"),magazine=pool.initialPlugs().get("magazine");
        return new WeaponPerkData(result.archetype(),barrel!=null&&pool.barrels().contains(barrel)?toId(barrel):result.barrel(),
            magazine!=null&&pool.magazines().contains(magazine)?toId(magazine):result.magazine(),result.trait1(),result.trait1Selected(),
            result.trait2(),result.trait2Selected(),result.originTrait(),result.originSelected(),result.masterworkTier(),
            result.masterworkProgress(),result.masterworkKills(),result.masterworkStat(),result.mods());
    }

    /**
     * 测试命令用：构造带指定 Trait 的 perk 数据（其余槽取池内第一顺位）。
     * trait1/trait2 为 null 时回退到池内第一顺位；指定时作为该列唯一候选并选中。
     */
    public static WeaponPerkData withTraits(ResourceLocation gunId,
                                            @Nullable ResourceLocation trait1,
                                            @Nullable ResourceLocation trait2) {
        PerkPool pool = pools().get(gunId);
        if (pool == null) {
            return new WeaponPerkData(null, null, null,
                trait1 == null ? List.of() : List.of(trait1), 0,
                trait2 == null ? List.of() : List.of(trait2), 0,
                List.of(), 0, 0, 0, 0, WeaponPerkData.MasterworkStat.RANGE, List.of());
        }
        return new WeaponPerkData(
            firstOf(pool.archetypes()), firstOf(pool.barrels()), firstOf(pool.magazines()),
            trait1 == null ? firstCandidates(pool.trait1()) : List.of(trait1), 0,
            trait2 == null ? firstCandidates(pool.trait2()) : List.of(trait2), 0,
            firstCandidates(pool.origin()), 0,
            0, 0, 0, WeaponPerkData.MasterworkStat.RANGE, List.of());
    }

    /** 指定枪该列可 roll 的 Trait 候选（命令列表/校验用；column 1=trait1，2=trait2）。 */
    public static List<ResourceLocation> traitCandidates(ResourceLocation gunId, int column) {
        PerkPool pool = pools().get(gunId);
        if (pool == null) {
            return List.of();
        }
        return firstCandidates(column == 2 ? pool.trait2() : pool.trait1());
    }

    /**
     * 该枪击杀指定生物的加权值（W5.1）：池内 {@code masterwork_overrides} 优先，
     * 未命中回退全局 {@link MasterworkConfig#globalWeight}。
     */
    public static int masterworkWeight(ResourceLocation gunId, ResourceLocation entityId) {
        PerkPool pool = pools().get(gunId);
        if (pool != null && entityId != null) {
            Integer override = pool.masterworkOverrides().get(entityId.toString());
            if (override == null) {
                override = pool.masterworkOverrides().get(entityId.getPath());
            }
            if (override != null) {
                return Math.max(0, override);
            }
        }
        return MasterworkConfig.globalWeight(entityId);
    }

    /**
     * 解析命令输入的 perk id：支持全限定 {@code destiny2mod:rampage}、简写 {@code rampage}；
     * {@code -}/{@code none}/{@code null}/空 表示不指定（返回 null）。
     * 简写优先匹配已加载 perk 池内的 path，其次匹配 perk 定义表，兜底补 destiny2mod 命名空间。
     */
    @Nullable
    public static ResourceLocation resolvePerkId(String input) {
        if (input == null) {
            return null;
        }
        String s = input.trim().toLowerCase(java.util.Locale.ROOT);
        if (s.isEmpty() || s.equals("-") || s.equals("none") || s.equals("null")) {
            return null;
        }
        if (s.indexOf(':') >= 0) {
            try {
                return ResourceLocation.parse(s);
            } catch (Exception e) {
                return null;
            }
        }
        for (PerkPool pool : pools().values()) {
            ResourceLocation hit = matchPath(pool.trait1(), s);
            if (hit != null) return hit;
            hit = matchPath(pool.trait2(), s);
            if (hit != null) return hit;
            hit = matchPath(pool.archetypes(), s);
            if (hit != null) return hit;
            hit = matchPath(pool.origin(), s);
            if (hit != null) return hit;
        }
        if (getPerk(s) != null) {
            return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, s);
        }
        return ResourceLocation.fromNamespaceAndPath(Destiny2Mod.MODID, s);
    }

    @Nullable
    private static ResourceLocation matchPath(List<String> ids, String path) {
        if (ids == null) {
            return null;
        }
        for (String id : ids) {
            ResourceLocation rl = toId(id);
            if (rl != null && rl.getPath().equals(path)) {
                return rl;
            }
        }
        return null;
    }

    private static List<ResourceLocation> firstCandidates(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return List.of();
        }
        return ids.stream().map(WeaponPerkRegistry::toId).filter(java.util.Objects::nonNull).toList();
    }

    @Nullable
    private static ResourceLocation toId(String s) {
        try {
            return ResourceLocation.parse(s);
        } catch (Exception e) {
            return null;
        }
    }

    @Nullable
    private static ResourceLocation pickOne(List<String> ids) {
        return ids == null || ids.isEmpty() ? null : toId(ids.get(LightConfig.random().nextInt(ids.size())));
    }

    @Nullable
    private static ResourceLocation firstOf(List<String> ids) {
        return ids == null || ids.isEmpty() ? null : toId(ids.get(0));
    }

    public static boolean hasPerk3(Rarity rarity) {
        return rarity == Rarity.RARE || rarity == Rarity.LEGENDARY || rarity == Rarity.EXOTIC;
    }

    @Nullable
    private static Perk rollOne(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        String id = ids.get(LightConfig.random().nextInt(ids.size()));
        return toPerk(id);
    }

    @Nullable
    private static Perk firstOne(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        return toPerk(ids.get(0));
    }

    @Nullable
    private static Perk toPerk(String id) {
        WeaponPerk def = getPerk(id);
        double value = 0;
        if (def != null && def.params() != null && !def.params().isEmpty()) {
            value = def.params().values().iterator().next();
        }
        return new Perk(id, value);
    }

    @Nullable
    public static WeaponPerk getPerk(String id) {
        if (id == null) return null;
        var implemented = PERKS.get(id);
        return implemented != null ? implemented : sourceDefinitions().get(id);
    }

    private static Catalog catalog() {
        return net.neoforged.fml.util.thread.EffectiveSide.get().isServer() ? serverCatalog : clientCatalog;
    }

    private static Map<ResourceLocation, PerkPool> pools() {
        return catalog().pools();
    }

    private static Map<String, WeaponPerk> sourceDefinitions() {
        return catalog().sourceDefinitions();
    }

    private static synchronized void publish(Catalog next, boolean server) {
        if (server) serverCatalog = next;
        else clientCatalog = next;
    }

    /** 按 type 返回首个匹配的 perk（GUI 计时器显示名称用；无则 null）。 */
    @Nullable
    public static WeaponPerk getPerkByType(String type) {
        for (WeaponPerk p : PERKS.values()) {
            if (p.type() != null && p.type().equals(type)) return p;
        }
        for (WeaponPerk p : sourceDefinitions().values()) {
            if (!PERKS.containsKey(p.id()) && p.type() != null && p.type().equals(type)) return p;
        }
        return null;
    }

    /** tooltip 显示名。 */
    public static String displayName(Perk p) {
        WeaponPerk d = getPerk(p.id());
        return d != null ? d.name() : p.id();
    }

    /** 按槽位取指定武器已 roll 的 perk 定义。 */
    @Nullable
    public static WeaponPerk getRolledPerk(WeaponPerks perks, WeaponPerkSlot slot) {
        if (perks == null) {
            return null;
        }
        Perk perk = switch (slot) {
            case PERK1 -> perks.perk1();
            case PERK2 -> perks.perk2();
            case PERK3 -> perks.perk3();
        };
        if (perk == null) {
            return null;
        }
        return getPerk(perk.id());
    }

    public static Map<ResourceLocation, PerkPool> getPools() {
        return pools();
    }

    public static List<ResourceLocation> extraSourcePlugs(ResourceLocation gunId) {
        var pool=pools().get(gunId);
        return pool==null?List.of():firstCandidates(pool.sourceExtraPerks());
    }

    /** weapon_perk_pools/&lt;gun_id&gt;.json 反序列化结构（GDD §3.2）。 */
    public record PerkPool(List<String> archetypes, List<String> barrels, List<String> magazines,
                           List<String> trait1, List<String> trait2, List<String> origin,
                           @com.google.gson.annotations.SerializedName(value = "masterwork_overrides", alternate = {"masterworkOverrides"})
                           Map<String, Integer> masterworkOverrides,
                           Map<String, Double> weights,
                           @com.google.gson.annotations.SerializedName("trait_candidates") Map<String, Integer> traitCandidates,
                           @com.google.gson.annotations.SerializedName("fixed_archetype") String fixedArchetype,
                           @com.google.gson.annotations.SerializedName("fixed_traits") List<String> fixedTraits,
                           @com.google.gson.annotations.SerializedName("masterwork_stats") List<String> masterworkStats,
                           @com.google.gson.annotations.SerializedName("initial_plugs") Map<String,String> initialPlugs,
                           @com.google.gson.annotations.SerializedName("source_extra_perks") List<String> sourceExtraPerks) {
        public PerkPool(List<String> archetypes,List<String> barrels,List<String> magazines,List<String> trait1,
                        List<String> trait2,List<String> origin,Map<String,Integer> overrides,Map<String,Double> weights,
                        Map<String,Integer> candidates,String fixedArchetype,List<String> fixedTraits,
                        List<String> masterworkStats,Map<String,String> initialPlugs) {
            this(archetypes,barrels,magazines,trait1,trait2,origin,overrides,weights,candidates,fixedArchetype,fixedTraits,masterworkStats,initialPlugs,List.of());
        }
        public PerkPool(List<String> archetypes,List<String> barrels,List<String> magazines,List<String> trait1,
                        List<String> trait2,List<String> origin,Map<String,Integer> overrides,Map<String,Double> weights,
                        Map<String,Integer> candidates,String fixedArchetype,List<String> fixedTraits) {
            this(archetypes,barrels,magazines,trait1,trait2,origin,overrides,weights,candidates,fixedArchetype,fixedTraits,List.of(),Map.of());
        }
        public PerkPool {
            sourceExtraPerks = sourceExtraPerks == null ? List.of() : sourceExtraPerks;
            initialPlugs = initialPlugs == null ? Map.of() : initialPlugs;
            masterworkStats = masterworkStats == null ? List.of() : masterworkStats;
            fixedTraits = fixedTraits == null ? List.of() : fixedTraits;
            weights = weights == null ? Map.of() : weights;
            traitCandidates = traitCandidates == null ? Map.of() : traitCandidates;
            archetypes = archetypes == null ? List.of() : archetypes;
            barrels = barrels == null ? List.of() : barrels;
            magazines = magazines == null ? List.of() : magazines;
            trait1 = trait1 == null ? List.of() : trait1;
            trait2 = trait2 == null ? List.of() : trait2;
            origin = origin == null ? List.of() : origin;
            masterworkOverrides = masterworkOverrides == null ? Map.of() : masterworkOverrides;
        }
    }

    private static class PerkList {
        WeaponPerk[] perks;
    }
}
