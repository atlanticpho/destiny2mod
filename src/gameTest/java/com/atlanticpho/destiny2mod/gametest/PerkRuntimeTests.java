package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.combat.*;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.mojang.authlib.GameProfile;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_perks")
@PrefixGameTestTemplate(false)
public final class PerkRuntimeTests {
    @GameTest(template="empty")
    public static void serverResourcesCommitOnlyForSelectedRecipeOwner(GameTestHelper h) throws Exception {
        var type = com.atlanticpho.destiny2mod.resource.CommonAssetsManager.class;
        var activeField = type.getDeclaredField("serverInstance");
        var pendingField = type.getDeclaredField("preparedServerAssets");
        var catalogField = WeaponPerkRegistry.class.getDeclaredField("serverCatalog");
        activeField.setAccessible(true);
        pendingField.setAccessible(true);
        catalogField.setAccessible(true);
        var previousAssets = activeField.get(null);
        var previousCatalog = catalogField.get(null);
        var commit = type.getDeclaredMethod("commitServerRecipes", net.minecraft.world.item.crafting.RecipeManager.class);
        commit.setAccessible(true);
        var initialOwner = new net.minecraft.world.item.crafting.RecipeManager(net.minecraft.core.RegistryAccess.EMPTY);
        var failedOwner = new net.minecraft.world.item.crafting.RecipeManager(net.minecraft.core.RegistryAccess.EMPTY);
        var selectedOwner = new net.minecraft.world.item.crafting.RecipeManager(net.minecraft.core.RegistryAccess.EMPTY);
        var unknownOwner = new net.minecraft.world.item.crafting.RecipeManager(net.minecraft.core.RegistryAccess.EMPTY);
        var key = ResourceLocation.parse("audit_fixture:transaction_attachment");
        var initialData = new com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData();
        var selectedData = new com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData();
        var initial = assetsWithAttachment(key, initialData);
        var failed = assetsWithAttachment(key, new com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData());
        var selected = assetsWithAttachment(key, selectedData);
        var file = ResourceLocation.parse("audit_fixture:weapon_perk_pools/transaction.json");
        String template = "{\"source_perks\":[{\"id\":\"source_4000000002\",\"inventory_hash\":4000000002,"
            + "\"type\":\"SOURCE_METADATA\",\"params\":{},\"name\":\"%s\"}]}";
        var commits = new int[3];
        try {
            var initialPerks = WeaponPerkRegistry.preparePools(resources(Map.of(file, List.of(template.formatted("initial")))));
            com.atlanticpho.destiny2mod.resource.CommonAssetsManager.stageServerAssets(initialOwner, initial, () -> {
                initialPerks.run();
                commits[0]++;
            });
            commit.invoke(null, initialOwner);
            check(com.atlanticpho.destiny2mod.resource.CommonAssetsManager.getServerInstance().getAttachmentData(key) == initialData
                    && WeaponPerkRegistry.getPerk("source_4000000002").name().equals("initial"),
                "first selected resource owner commits both raw assets and its prepared perk catalog");

            var failedPerks = WeaponPerkRegistry.preparePools(resources(Map.of(file, List.of(template.formatted("failed")))));
            com.atlanticpho.destiny2mod.resource.CommonAssetsManager.stageServerAssets(failedOwner, failed, () -> {
                failedPerks.run();
                commits[1]++;
            });
            commit.invoke(null, initialOwner);
            check(com.atlanticpho.destiny2mod.resource.CommonAssetsManager.getServerInstance() == initial
                    && WeaponPerkRegistry.getPerk("source_4000000002").name().equals("initial")
                    && commits[0] == 1 && commits[1] == 0,
                "staging another owner and repeating a join/sync cannot publish that unselected candidate");
            try {
                commit.invoke(null, unknownOwner);
                throw new AssertionError("an unprepared recipe owner was committed");
            } catch (java.lang.reflect.InvocationTargetException expected) {
                check(expected.getCause() instanceof IllegalStateException, "unprepared selected owner is reported explicitly");
            }
            check(com.atlanticpho.destiny2mod.resource.CommonAssetsManager.getServerInstance().getAttachmentData(key) == initialData,
                "wrong-owner commit never substitutes another pending candidate");

            var resourceType = net.minecraft.server.packs.resources.ResourceManager.class;
            var broken = (net.minecraft.server.packs.resources.ResourceManager) java.lang.reflect.Proxy.newProxyInstance(
                resourceType.getClassLoader(), new Class<?>[]{resourceType}, (proxy, method, args) -> {
                    throw new IllegalStateException("fixture resource enumeration failed");
                });
            try {
                WeaponPerkRegistry.preparePools(broken);
                throw new AssertionError("failed preparation returned a commit action");
            } catch (IllegalStateException expected) {
                check(expected.getMessage().equals("fixture resource enumeration failed"), "real preparation failure propagates");
            }
            check(WeaponPerkRegistry.getPerk("source_4000000002").name().equals("initial"),
                "failed preparation preserves the previous readable catalog");

            var selectedPerks = WeaponPerkRegistry.preparePools(resources(Map.of(file, List.of(template.formatted("selected")))));
            com.atlanticpho.destiny2mod.resource.CommonAssetsManager.stageServerAssets(selectedOwner, selected, () -> {
                selectedPerks.run();
                commits[2]++;
            });
            commit.invoke(null, selectedOwner);
            commit.invoke(null, selectedOwner);
            check(com.atlanticpho.destiny2mod.resource.CommonAssetsManager.getServerInstance().getAttachmentData(key) == selectedData
                    && WeaponPerkRegistry.getPerk("source_4000000002").name().equals("selected")
                    && commits[1] == 0 && commits[2] == 1,
                "only the newly selected owner replaces both tables, exactly once, leaving a failed/obsolete candidate unapplied");
            h.succeed();
        } finally {
            synchronized (type) {
                var pending = (Map<?, ?>) pendingField.get(null);
                for (var owner : List.of(initialOwner, failedOwner, selectedOwner, unknownOwner)) pending.remove(owner);
                activeField.set(null, previousAssets);
            }
            synchronized (WeaponPerkRegistry.class) {
                catalogField.set(null, previousCatalog);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static com.atlanticpho.destiny2mod.resource.CommonAssetsManager assetsWithAttachment(ResourceLocation key,
            com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData data) throws Exception {
        var assets = new com.atlanticpho.destiny2mod.resource.CommonAssetsManager();
        assets.reloadAndRegister(listener -> {});
        var field = assets.getClass().getDeclaredField("attachmentData");
        field.setAccessible(true);
        var manager = (com.atlanticpho.destiny2mod.resource.manager.JsonDataManager<
            com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData>) field.get(assets);
        manager.getAllData().put(key, data);
        return assets;
    }

    @GameTest(template="empty")
    public static void entitySyncQueuesOneEntryPerDirtyPeriod(GameTestHelper h) {
        var owner = player(h);
        var sync = com.atlanticpho.destiny2mod.entity.sync.core.SyncedEntityData.instance();
        var holder = sync.getDataHolder(owner);
        check(holder != null, "player owns its actual synced-data capability");
        var aiming = com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.IS_AIMING_KEY;
        var progress = com.atlanticpho.destiny2mod.entity.sync.ModSyncedEntityData.AIMING_PROGRESS_KEY;
        try {
            holder.clean();
            sync.getDirtyEntities().removeIf(entity -> entity == owner);
            aiming.setValue(owner, true);
            progress.setValue(owner, .5f);
            progress.setValue(owner, 1f);
            check(sync.getDirtyEntities().stream().filter(entity -> entity == owner).count() == 1,
                "three accepted changes queue the actual entity only once");
            check(holder.gatherDirty().size() == 2 && progress.getValue(owner) == 1f,
                "coalescing preserves both changed fields and the newest actual value");
            holder.clean();
            sync.getDirtyEntities().removeIf(entity -> entity == owner);
            aiming.setValue(owner, false);
            check(sync.getDirtyEntities().stream().filter(entity -> entity == owner).count() == 1,
                "a later dirty period queues the entity again");
            h.succeed();
        } finally {
            holder.clean();
            sync.getDirtyEntities().removeIf(entity -> entity == owner);
        }
    }

    @GameTest(template="empty")
    public static void resourcePackPoolsUseLogicalWeaponIdentity(GameTestHelper h) throws Exception {
        var sourceField = WeaponPerkRegistry.class.getDeclaredField("serverCatalog");
        sourceField.setAccessible(true);
        var previousSources = sourceField.get(null);
        var weapon = ResourceLocation.parse("audit_fixture:weapons/scout");
        var file = ResourceLocation.parse("audit_fixture:weapon_perk_pools/weapons/scout.json");
        try {
            WeaponPerkRegistry.loadPools(resources(Map.of(file, List.of("{\"trait1\":[\"destiny2mod:outlaw\"]}"))));
            var pool = WeaponPerkRegistry.getPools().get(weapon);
            check(pool != null && pool.trait1().equals(List.of("destiny2mod:outlaw")),
                "datapack pool is registered under its logical namespaced weapon ID");
            check(!WeaponPerkRegistry.getPools().containsKey(ResourceLocation.parse("audit_fixture:weapons/scout.json")),
                "file extension cannot create a different weapon pool");
            h.succeed();
        } finally {
            sourceField.set(null, previousSources);
        }
    }

    @GameTest(template="empty")
    public static void clientSourceMetadataCannotReplaceServerRolls(GameTestHelper h) throws Exception {
        var serverField = WeaponPerkRegistry.class.getDeclaredField("serverCatalog");
        var clientField = WeaponPerkRegistry.class.getDeclaredField("clientCatalog");
        serverField.setAccessible(true);
        clientField.setAccessible(true);
        var previousServer = serverField.get(null);
        var previousClient = clientField.get(null);
        var file = ResourceLocation.parse("audit_fixture:weapon_perk_pools/weapon.json");
        String template = "{\"source_perks\":[{\"id\":\"source_4000000001\",\"inventory_hash\":4000000001,"
            + "\"type\":\"SOURCE_METADATA\",\"params\":{},\"name\":\"%s\"}]}";
        try {
            WeaponPerkRegistry.loadPools(resources(Map.of(file, List.of(template.formatted("server")))));
            var serverPools = new HashMap<>(WeaponPerkRegistry.getPools());
            WeaponPerkRegistry.prepareClientPools(resources(Map.of(file, List.of(template.formatted("client"))))).run();
            check(WeaponPerkRegistry.getPools().equals(serverPools), "client reload never changes authoritative roll pools");
            check(WeaponPerkRegistry.getPerk("source_4000000001").name().equals("server"),
                "logical server metadata cannot be overwritten by the client resource pipeline");
            var clientCatalog = clientField.get(null);
            var definitions = clientCatalog.getClass().getDeclaredMethod("sourceDefinitions");
            definitions.setAccessible(true);
            var clientSources = (Map<?, ?>) definitions.invoke(clientCatalog);
            check(((WeaponPerk) clientSources.get("source_4000000001")).name().equals("client"),
                "client display metadata keeps its own actual resource owner");
            WeaponPerkRegistry.init();
            check(WeaponPerkRegistry.getPerk("source_4000000001").name().equals("server"),
                "repeated endpoint initialization preserves already loaded source definitions");
            h.succeed();
        } finally {
            serverField.set(null, previousServer);
            clientField.set(null, previousClient);
        }
    }

    @GameTest(template="empty")
    public static void cyclicAttachmentTagsTerminateAndKeepReachableMatches(GameTestHelper h) throws Exception {
        var a = ResourceLocation.parse("audit_fixture:a");
        var b = ResourceLocation.parse("audit_fixture:b");
        var target = ResourceLocation.parse("audit_fixture:scope");
        var graph = new HashMap<ResourceLocation, Set<String>>() {
            int visits;
            @Override public Set<String> get(Object key) {
                visits++;
                return super.get(key);
            }
        };
        graph.put(a, Set.of("#" + b));
        graph.put(b, Set.of("#" + a));
        check(!com.atlanticpho.destiny2mod.util.AllowAttachmentTagMatcher.expand(Set.of("#" + a), graph)
                .contains(target.toString()) && graph.visits == 2,
            "a two-tag cycle terminates after querying each actual tag once");
        graph.put(b, Set.of("#" + a, target.toString()));
        check(com.atlanticpho.destiny2mod.util.AllowAttachmentTagMatcher.expand(Set.of("#" + a), graph).contains(target.toString()),
            "a cycle cannot hide a reachable exact attachment match");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void attachmentStacksPreserveNamespaceAndNetworkRows(GameTestHelper h) throws Exception {
        var file = ResourceLocation.parse("audit_fixture:tacz_tags/attachments/allow_attachments/weapons/scout.json");
        var weapon = ResourceLocation.parse("audit_fixture:weapons/scout");
        var manager = resources(Map.of(file, List.of("[\"lower\"]", "[\"upper\"]")));
        class Tags extends com.atlanticpho.destiny2mod.resource.manager.AttachmentsTagManager {
            void load() {
                var profiler = net.minecraft.util.profiling.InactiveProfiler.INSTANCE;
                apply(prepare(manager, profiler), manager, profiler);
            }
        }
        var tags = new Tags();
        tags.load();
        check(tags.getAllowAttachmentTags(weapon).equals(Set.of("lower", "upper")),
            "all valid pack layers merge without dropping namespace or retaining the prefix slash");
        var cache = com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache.INSTANCE;
        var previous = cache.snapshot();
        var rows = new LinkedHashMap<ResourceLocation, String>(tags.getNetworkCache());
        rows.put(ResourceLocation.parse("audit_fixture:normal"), "[\"valid\"]");
        var prepared = com.atlanticpho.destiny2mod.resource.network.CommonNetworkCache.prepare(Map.of(
            com.atlanticpho.destiny2mod.resource.network.DataType.ATTACHMENT_TAGS, rows));
        check(prepared.getAllowAttachmentTags(weapon).equals(Set.of("lower", "upper")),
            "a complete network generation resolves the same allow-list identity as the server");
        check(prepared.getAttachmentTags(ResourceLocation.parse("audit_fixture:normal")).equals(Set.of("valid")),
            "all valid network rows belong to the prepared generation");
        check(cache.snapshot() == previous, "preparation does not publish an incomplete generation");
        rows.put(ResourceLocation.parse("audit_fixture:broken"), "null");
        try {
            cache.fromNetwork(Map.of(com.atlanticpho.destiny2mod.resource.network.DataType.ATTACHMENT_TAGS, rows));
            throw new AssertionError("A malformed network generation must fail before publication");
        } catch (com.google.gson.JsonParseException expected) {
            check(cache.snapshot() == previous, "failed parsing leaves the previously published generation untouched");
        }
        h.succeed();
    }

    @GameTest(template="empty")
    public static void indexDeserializationUsesExactResourceOwner(GameTestHelper h) {
        var first = new com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData();
        var second = new com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData();
        var key = ResourceLocation.parse("audit_fixture:attachment");
        var firstOwner = attachmentProvider(key, first);
        var secondOwner = attachmentProvider(key, second);
        String json = "{\"type\":\"scope\",\"data\":\"audit_fixture:attachment\"}";
        var type = com.atlanticpho.destiny2mod.resource.index.CommonAttachmentIndex.class;
        var firstIndex = com.atlanticpho.destiny2mod.resource.CommonAssetsManager.gsonFor(firstOwner).fromJson(json, type);
        var secondIndex = com.atlanticpho.destiny2mod.resource.CommonAssetsManager.gsonFor(secondOwner).fromJson(json, type);
        check(firstIndex.getData() == first && secondIndex.getData() == second,
            "the same resource ID resolves within its explicit reload owner, independently of thread and global endpoint");
        h.succeed();
    }

    private static com.atlanticpho.destiny2mod.resource.ICommonResourceProvider attachmentProvider(
            ResourceLocation key, com.atlanticpho.destiny2mod.resource.pojo.data.attachment.AttachmentData data) {
        var type = com.atlanticpho.destiny2mod.resource.ICommonResourceProvider.class;
        return (com.atlanticpho.destiny2mod.resource.ICommonResourceProvider) java.lang.reflect.Proxy.newProxyInstance(
            type.getClassLoader(), new Class<?>[]{type}, (proxy, method, args) -> {
                if (method.getName().equals("getAttachmentData") && key.equals(args[0])) return data;
                throw new AssertionError("Unexpected resource query: " + method.getName());
            });
    }

    private static net.minecraft.server.packs.resources.ResourceManager resources(Map<ResourceLocation, List<String>> files) {
        var stacks = new LinkedHashMap<ResourceLocation, List<net.minecraft.server.packs.resources.Resource>>();
        files.forEach((id, layers) -> stacks.put(id, layers.stream().map(json ->
            new net.minecraft.server.packs.resources.Resource(null, () -> new java.io.ByteArrayInputStream(
                json.getBytes(java.nio.charset.StandardCharsets.UTF_8)))).toList()));
        return new net.minecraft.server.packs.resources.ResourceManager() {
            @Override public Set<String> getNamespaces() {
                return stacks.keySet().stream().map(ResourceLocation::getNamespace).collect(java.util.stream.Collectors.toSet());
            }
            @Override public Optional<net.minecraft.server.packs.resources.Resource> getResource(ResourceLocation id) {
                var layers = getResourceStack(id);
                return layers.isEmpty() ? Optional.empty() : Optional.of(layers.getLast());
            }
            @Override public List<net.minecraft.server.packs.resources.Resource> getResourceStack(ResourceLocation id) {
                return stacks.getOrDefault(id, List.of());
            }
            @Override public Map<ResourceLocation, net.minecraft.server.packs.resources.Resource> listResources(
                    String path, java.util.function.Predicate<ResourceLocation> filter) {
                var result = new LinkedHashMap<ResourceLocation, net.minecraft.server.packs.resources.Resource>();
                listResourceStacks(path, filter).forEach((id, layers) -> result.put(id, layers.getLast()));
                return result;
            }
            @Override public Map<ResourceLocation, List<net.minecraft.server.packs.resources.Resource>> listResourceStacks(
                    String path, java.util.function.Predicate<ResourceLocation> filter) {
                var result = new LinkedHashMap<ResourceLocation, List<net.minecraft.server.packs.resources.Resource>>();
                stacks.forEach((id, layers) -> {
                    if (id.getPath().startsWith(path + "/") && filter.test(id)) result.put(id, layers);
                });
                return result;
            }
            @Override public java.util.stream.Stream<net.minecraft.server.packs.PackResources> listPacks() {
                return java.util.stream.Stream.empty();
            }
        };
    }

    @GameTest(template="empty",timeoutTicks=100) public static void sharedDemolitionistCooldownAndAmmoConservation(GameTestHelper h) {
        try(var demo=new Definition("SOURCE_METADATA",Map.of(),3523296417L)) {
            var p=player(h);var gun=equip(p,data(demo.key()));int cap=GunDataAccess.magazineSize(gun);
            gun.set(ModDataComponents.GUN_AMMO.get(),0);SharedPerkEffects.grenadeUsed(p);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==cap,"successful grenade use refills");
            gun.set(ModDataComponents.GUN_AMMO.get(),1);SharedPerkEffects.grenadeUsed(p);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==1,"second grenade cannot bypass three-second refill gate");
            var key=com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GRENADE_COOLDOWN.get();p.setData(key,1000);
            kill(h,p,gun,false);check(p.getData(key)<1000,"kill energy refund independent of refill cooldown");
            var finite=new ItemStack(ModRegistry.MOUNTAINTOP_GUN.get());finite.set(ModDataComponents.GUN_RESERVE.get(),2);finite.set(ModDataComponents.GUN_AMMO.get(),0);
            check(SharedPerkEffects.refill(finite,5,5)==2,"refill limited by finite reserve");
            check(com.atlanticpho.destiny2mod.item.AmmoEconomy.count(finite)==0,"refill consumes exact reserve");h.succeed();
        }
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sharedThreatAndStowCleanup(GameTestHelper h) {
        try(var threat=new Definition("SOURCE_METADATA",Map.of(),4071163871L)) {
            var p=player(h);var gun=equip(p,data(threat.key(),"destiny2mod:kill_clip"));
            h.spawn(EntityType.ZOMBIE,new BlockPos(3,2,1));h.spawn(EntityType.ZOMBIE,new BlockPos(4,2,1));
            SharedPerkEffects.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            near((float)SharedPerkEffects.stat(gun,"943549884"),100,"two nearby hostiles give two threat stacks");
            near(SharedPerkEffects.time(gun,"aim"),.81f,"threat handling scalar");
            kill(h,p,gun,false);WeaponPerkEvents.onReloadFinished(p,gun);
            check(SharedPerkEffects.damage(gun,h.getLevel().getGameTime())>1,"kill clip active before stow");
            p.getInventory().selected=1;SharedPerkEffects.tick(new net.neoforged.neoforge.event.tick.PlayerTickEvent.Post(p));
            near(SharedPerkEffects.damage(gun,h.getLevel().getGameTime()),1,"stow clears kill clip");
            near((float)SharedPerkEffects.stat(gun,"943549884"),0,"stowed weapon does not keep threat handling");h.succeed();
        }
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sharedNativeKillAndStow(GameTestHelper h) {
        var p=player(h);var gun=equip(p,data("destiny2mod:rampage","destiny2mod:kill_clip"));
        for(int i=0;i<3;i++)kill(h,p,gun,false);
        near(GunDataAccess.perkDamageMultiplier(gun,p),1.331f,"rampage is nonlinear and deduplicated");
        WeaponPerkEvents.onReloadFinished(p,gun);
        near(GunDataAccess.perkDamageMultiplier(gun,p),1.331f*1.25f,"independent damage traits compose once");
        long now=h.getLevel().getGameTime();var s=SharedPerkEffects.state(gun);
        s.putLong("rampage_until",now-1);gun.set(ModDataComponents.PERK_ACTIVE.get(),s);
        near(SharedPerkEffects.damage(gun,now),1.21f*1.25f,"rampage loses one stack on expiry");
        var second=new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());ShotContext.ensureWeaponId(second);
        near(SharedPerkEffects.damage(second,now),1,"different instance has no inherited effect");h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sharedRapidHitNativeCurve(GameTestHelper h) {
        try(var rapid=new Definition("SOURCE_METADATA",Map.of(),247725512L)) {
            var p=player(h);var gun=equip(p,data(rapid.key()));
            for(int i=0;i<5;i++)SharedPerkEffects.hit(p,shot(p,gun),true);
            near((float)SharedPerkEffects.stat(gun,"4188031367"),60,"rapid reload stat at five stacks");
            near(SharedPerkEffects.reloadScalar(gun),.92f,"rapid independent duration scalar");
            near((float)SharedPerkEffects.stat(gun,"155624089"),25,"rapid stability points");
            SharedPerkEffects.hit(p,shot(p,gun),false);
            check(SharedPerkEffects.state(gun).getInt("rapid")==5,"body hit cannot increase rapid stacks");h.succeed();
        }
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sharedRefillAndOverflow(GameTestHelper h) {
        try(var sub=new Definition("SOURCE_METADATA",Map.of(),1820235745L);var overflow=new Definition("SOURCE_METADATA",Map.of(),3643424744L)) {
            var p=player(h);var gun=equip(p,data(sub.key(),overflow.key()));
            int cap=GunDataAccess.magazineSize(gun);gun.set(ModDataComponents.GUN_AMMO.get(),0);
            kill(h,p,gun,false);
            check(gun.get(ModDataComponents.GUN_AMMO.get())==(int)Math.ceil(cap*.17),"AR subsistence rounds up");
            check(SharedPerkEffects.ammoPickup(p),"special/heavy brick triggers primary overflow");
            check(gun.get(ModDataComponents.GUN_AMMO.get())==2*cap,"overflow doubles normal capacity");
            check(!SharedPerkEffects.ammoPickup(p),"full overflow must not consume another brick");h.succeed();
        }
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sharedAlloySnapshotAndGrenades(GameTestHelper h) {
        try(var alloy=new Definition("SOURCE_METADATA",Map.of(),1431678320L);var snap=new Definition("SOURCE_METADATA",Map.of(),957782887L)) {
            var p=player(h);var gun=equip(p,data(alloy.key(),snap.key()));
            gun.set(ModDataComponents.GUN_AMMO.get(),0);near(SharedPerkEffects.reloadScalar(gun),.8f,"alloy empty");
            gun.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(gun));near(SharedPerkEffects.reloadScalar(gun),1,"alloy above half inert");
            near(SharedPerkEffects.time(gun,"aim"),.5f,"primary snapshot");
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),data("destiny2mod:spike_grenades"));
            near(SharedPerkEffects.grenadeImpact(gun),1.1212f,"spike impact only, special value");
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),data("destiny2mod:sticky_grenades"));
            near(SharedPerkEffects.grenadeImpact(gun),.15f,"sticky direct reduction");h.succeed();
        }
    }
    @GameTest(template="empty",timeoutTicks=100) public static void sharedMultikillRequiresReload(GameTestHelper h) {
        try(var perk=new Definition("SOURCE_METADATA",Map.of(),2458213969L)) {
            var p=player(h);var gun=equip(p,data(perk.key()));for(int i=0;i<3;i++)kill(h,p,gun,false);
            near(SharedPerkEffects.damage(gun,h.getLevel().getGameTime()),1,"kills alone cannot activate multikill");
            WeaponPerkEvents.onReloadFinished(p,gun);near(SharedPerkEffects.damage(gun,h.getLevel().getGameTime()),1.5f,"three kills then completed reload");
            var s=SharedPerkEffects.state(gun);check(!s.contains("multi_ready"),"reload opportunity consumed");h.succeed();
        }
    }
    private static void check(boolean ok, String why) { if (!ok) throw new AssertionError(why); }
    private static void near(float actual, float expected, String why) {
        check(Math.abs(actual - expected) < .001, why + ": " + actual + " != " + expected);
    }
    private static WeaponPerkData data(String... ids) {
        var first = ids.length == 0 ? List.<ResourceLocation>of() : List.of(ResourceLocation.parse(ids[0]));
        var second = ids.length < 2 ? List.<ResourceLocation>of() : List.of(ResourceLocation.parse(ids[1]));
        return new WeaponPerkData(null,null,null,first,0,second,0,List.of(),0,0,0,0,
            WeaponPerkData.MasterworkStat.STABILITY,List.of());
    }
    private static ServerPlayer player(GameTestHelper h) {
        var p = new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"PerkRegression"));
        p.setPos(Vec3.atCenterOf(h.absolutePos(new BlockPos(1,2,1))));
        return p;
    }
    private static ItemStack equip(ServerPlayer p, WeaponPerkData data) {
        var gun = new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get());
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),data);
        ShotContext.ensureWeaponId(gun);
        p.getInventory().setItem(p.getInventory().selected,gun);
        return gun;
    }
    private static ShotContext shot(ServerPlayer p, ItemStack gun) {
        return new ShotContext(p.getUUID(),ShotContext.weaponId(gun),gun.copy(),1,0);
    }
    private static void kill(GameTestHelper h, ServerPlayer p, ItemStack gun, boolean precision) {
        var target = h.spawn(EntityType.COW,new BlockPos(2,2,2));
        check(target.hurt(shot(p,gun).damageSource(p.damageSources().playerAttack(p),precision),1000),"accepted kill");
        check(!target.isAlive(),"cow died");
    }
    // Unique temporary definitions exercise configurable values without changing production balance.
    private static final class Definition implements AutoCloseable {
        final String id = "test_" + UUID.randomUUID().toString().replace("-", "");
        final Map<String,WeaponPerk> registry;
        Definition(String type, Map<String,Double> params) {
            this(type,params,null);
        }
        @SuppressWarnings("unchecked")
        Definition(String type, Map<String,Double> params, Long hash) {
            try {
                var field = WeaponPerkRegistry.class.getDeclaredField("PERKS"); field.setAccessible(true);
                registry = (Map<String,WeaponPerk>)field.get(null);
                registry.put(id,new WeaponPerk(id,id,WeaponPerkSlot.PERK3,type,params,"test",hash));
            } catch (ReflectiveOperationException ex) { throw new AssertionError(ex); }
        }
        String key() { return "destiny2mod:" + id; }
        public void close() { registry.remove(id); }
    }

    @GameTest(template="empty")
    public static void configuredRampageAndOutlaw(GameTestHelper h) {
        try (var rampage = new Definition("DAMAGE",Map.of("damage",.23,"max_stacks",2d,"duration_ticks",37d));
             var outlaw = new Definition("KILL_RELOAD",Map.of("reload_speed",.25,"duration_ticks",43d))) {
            var p = player(h); var gun = equip(p,data(rampage.key(),outlaw.key()));
            int base = GunDataAccess.perkReloadTicks(gun,100,p);
            kill(h,p,gun,false);
            near(GunDataAccess.perkDamageMultiplier(gun,p),1.23f,"configured stack damage");
            check(WeaponPerkEvents.stateFor(p,gun).outlawUntil()==0,"body kill cannot trigger outlaw");
            kill(h,p,gun,true); kill(h,p,gun,true);
            var s=WeaponPerkEvents.stateFor(p,gun); long now=h.getLevel().getGameTime();
            check(s.rampageStacks()==2 && s.rampageUntil()==now+37,"configured cap and timer");
            check(s.outlawUntil()==now+43,"configured outlaw timer");
            near(GunDataAccess.perkDamageMultiplier(gun,p),1.46f,"stack cap applied once");
            check(Math.abs(GunDataAccess.perkReloadTicks(gun,100,p)-Math.round(base*.75f))<=1,"configured reload duration");
            near(TraitEffects.damageBonus(gun.get(ModDataComponents.WEAPON_PERK_DATA.get()),s,now+37),0,"damage expires at boundary");
            h.succeed();
        }
    }

    @GameTest(template="empty")
    public static void configuredKillClip(GameTestHelper h) {
        try(var def=new Definition("DAMAGE_RELOAD",Map.of("damage",.17,"duration_ticks",47d,"reload_window_ticks",19d))) {
            var p=player(h); var gun=equip(p,data(def.key()));
            WeaponPerkEvents.onReloadFinished(p,gun);
            near(GunDataAccess.perkDamageMultiplier(gun,p),1,"reload without kill");
            kill(h,p,gun,false); long now=h.getLevel().getGameTime();
            check(WeaponPerkEvents.stateFor(p,gun).killClipReadyUntil()==now+19,"configured ready window");
            WeaponPerkEvents.onReloadFinished(p,gun);
            var state=WeaponPerkEvents.stateFor(p,gun);
            check(state.killClipUntil()==now+47 && state.killClipReadyUntil()==0,"consume kill and set timer");
            near(GunDataAccess.perkDamageMultiplier(gun,p),1.17f,"configured kill clip bonus");
            WeaponPerkEvents.onReloadFinished(p,gun);
            check(WeaponPerkEvents.stateFor(p,gun).equals(state),"one kill cannot be reused");
            h.succeed();
        }
    }

    @GameTest(template="empty")
    public static void distinctTargetsAndDelayedOwnership(GameTestHelper h) {
        try(var def=new Definition("DAMAGE_MULTI",Map.of("damage",.21,"duration_ticks",53d,"window_ticks",23d,"target_count",2d))) {
            var p=player(h); var gun=equip(p,data(def.key())); var shot=shot(p,gun);
            var a=h.spawn(EntityType.COW,new BlockPos(2,2,2)); var b=h.spawn(EntityType.COW,new BlockPos(3,2,2));
            WeaponPerkEvents.onHit(p,shot,a); WeaponPerkEvents.onHit(p,shot,a);
            near(GunDataAccess.perkDamageMultiplier(gun,p),1,"repeated target counts once");
            long now=h.getLevel().getGameTime();
            check(WeaponPerkEvents.stateFor(p,gun).oneForAllWindowUntil()==now+23,"configured target window");
            WeaponPerkEvents.onHit(p,shot,b);
            check(WeaponPerkEvents.stateFor(p,gun).oneForAllUntil()==now+53,"configured active duration");
            near(GunDataAccess.perkDamageMultiplier(gun,p),1.21f,"configured multi-target bonus");
            var replacement=equip(p,data(def.key()));
            WeaponPerkEvents.onHit(p,shot,a); WeaponPerkEvents.onHit(p,shot,b);
            near(GunDataAccess.perkDamageMultiplier(replacement,p),1,"delayed A impacts cannot buff B");
            near(GunDataAccess.perkDamageMultiplier(gun,p),1,"inactive A cannot read active buff");
            h.succeed();
        }
    }

    @GameTest(template="empty")
    public static void selectedIdentityAndInvalidParameters(GameTestHelper h) {
        try(var def=new Definition("DAMAGE",Map.of("damage",Double.NaN,"duration_ticks",-5d,"max_stacks",1.5))) {
            check(TraitEffects.number(data(def.key()),"DAMAGE","damage",.11)==.11,"NaN falls back");
            check(TraitEffects.count(data(def.key()),"DAMAGE","duration_ticks",80)==80,"negative timer falls back");
            check(TraitEffects.count(data(def.key()),"DAMAGE","max_stacks",3)==3,"fractional count falls back");
            check(TraitEffects.find(data("other:"+def.id),"DAMAGE")==null,"foreign namespace inert");
            var selected=new WeaponPerkData(null,null,null,List.of(ResourceLocation.parse("destiny2mod:tactical_mag"),
                ResourceLocation.parse(def.key())),0,List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.STABILITY,List.of());
            check(TraitEffects.find(selected,"DAMAGE")==null,"unselected candidate inert");
            check(TraitEffects.selected(data(def.key(),def.key())).size()==1,"duplicate slot ID deduplicated");
            h.succeed();
        }
    }

    @GameTest(template="empty")
    public static void exportedSunshotIdentityAndImpact(GameTestHelper h) {
        var source=WeaponPerkRegistry.roll(ResourceLocation.parse("destiny2_gunpack:weapon_2907129557"),Rarity.EXOTIC);
        var p=player(h); var gun=equip(p,source); var shot=shot(p,gun);
        check(SunshotCombat.isSunshot(shot) && SunshotCombat.hasSunBlast(shot),"native hashes bind both traits independent of gun ID");
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),data());
        check(SunshotCombat.isSunshot(shot),"in-flight snapshot retains source trait");
        check(!SunshotCombat.isSunshot(shot(p,gun)),"unequipped trait is inert");
        var target=h.spawn(EntityType.COW,new BlockPos(2,2,2));
        SunshotCombat.impact(p,shot,target,target.getBoundingBox().getCenter(),1,false);
        check(target.hasEffect(net.minecraft.world.effect.MobEffects.GLOWING),"native Sunburn highlights accepted live target");
        near(target.getMaxHealth()-target.getHealth(),1,"Sunburn partitions the existing body damage without double-counting");
        check(target.getEffect(net.minecraft.world.effect.MobEffects.GLOWING).getDuration()==20,"Sunburn highlight lasts one second");
        var legacy=shot(p,equip(p,data("destiny2mod:sunburn","destiny2mod:sun_blast")));
        check(SunshotCombat.isSunshot(legacy)&&SunshotCombat.hasSunBlast(legacy),"legacy trait IDs remain supported");
        var blastOnly=shot(p,equip(p,data("destiny2mod:sun_blast")));
        check(!SunshotCombat.isSunshot(blastOnly)&&SunshotCombat.hasSunBlast(blastOnly),"exotic identities are independent");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void staticDuplicateDoesNotDoubleApply(GameTestHelper h) {
        try(var def=new Definition("FRAME",Map.of("damage",.19,"reload_speed",.2))) {
            var p=player(h);var gun=equip(p,data(def.key(),def.key()));
            near(GunDataAccess.perkDamageMultiplier(gun,p),1.19f,"duplicate fixed trait applies once");
            check(GunDataAccess.perkReloadTicks(gun,100)==80,"duplicate reload trait applies once");
            h.succeed();
        }
    }

    @GameTest(template="empty",timeoutTicks=40)
    public static void configuredTimersExpireInServerTicks(GameTestHelper h) {
        var def=new Definition("DAMAGE_RELOAD",Map.of("damage",.17,"duration_ticks",5d,"reload_window_ticks",3d));
        var p=player(h);var gun=equip(p,data(def.key()));
        kill(h,p,gun,false);
        h.runAfterDelay(4,()->{
            try {
                WeaponPerkEvents.onReloadFinished(p,gun);
                near(GunDataAccess.perkDamageMultiplier(gun,p),1,"expired kill cannot authorize reload");
                kill(h,p,gun,false);
                WeaponPerkEvents.onReloadFinished(p,gun);
                near(GunDataAccess.perkDamageMultiplier(gun,p),1.17f,"new kill authorizes reload");
            } catch(Throwable ex) {def.close();throw ex;}
            h.runAfterDelay(6,()->{
                try {
                    near(GunDataAccess.perkDamageMultiplier(gun,p),1,"configured active timer expires on server");
                    h.succeed();
                } finally {def.close();}
            });
        });
    }

    private static SourceReloadTiming timing() {
        return new com.google.gson.Gson().fromJson("""
            {"schema":1,"base":40,"minimum":0,"maximum":100,"empty":[4,2],"tactical":[3,1],
             "slots":[{"column":"magazines","initial":"100","values":{"100":10,"101":-20}}]}
            """,SourceReloadTiming.class);
    }
    private static WeaponPerkData magazine(String id, String trait) {
        var perks=data(trait);
        return new WeaponPerkData(null,null,ResourceLocation.parse(id),perks.trait1(),0,
            List.of(),0,List.of(),0,0,0,0,WeaponPerkData.MasterworkStat.STABILITY,List.of());
    }

    @GameTest(template="empty")
    public static void sourceReloadSelectionAndPersistence(GameTestHelper h) {
        try(var original=new Definition("SOURCE_METADATA",Map.of(),100L);
            var changed=new Definition("SOURCE_METADATA",Map.of(),101L)) {
            var p=player(h); var gun=equip(p,magazine(original.key(),"destiny2mod:outlaw"));
            var timing=timing();
            near(timing.seconds(gun,false,3),3,"initial contribution is not applied twice");
            near(timing.seconds(gun,true,2),2,"initial tactical duration unchanged");
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),magazine(changed.key(),"destiny2mod:outlaw"));
            near(timing.seconds(gun,false,3),3.6f,"native empty curve follows equipped plug");
            near(timing.seconds(gun,true,2),2.6f,"tactical uses its independent curve");
            var restored=ItemStack.parseOptional(h.getLevel().registryAccess(),(net.minecraft.nbt.CompoundTag)gun.save(h.getLevel().registryAccess()));
            near(timing.seconds(restored,false,3),3.6f,"selection persists through item save");
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),magazine("other:"+changed.id,"destiny2mod:outlaw"));
            near(timing.seconds(gun,false,3),3,"foreign namespace cannot inject a contribution");
            timing.empty=List.of(Double.NaN,2d);
            near(timing.seconds(gun,false,3),3,"invalid curve preserves existing timing");
            h.succeed();
        }
    }

    @GameTest(template="empty")
    public static void sourceReloadFeedsEffectiveClockAndOutlaw(GameTestHelper h) throws Exception {
        try(var changed=new Definition("SOURCE_METADATA",Map.of(),101L)) {
            var p=player(h);var gun=equip(p,magazine(changed.key(),"destiny2mod:outlaw"));
            var gunData=GunDataAccess.gunData(gun).orElseThrow();
            var field=gunData.getClass().getDeclaredField("sourceReloadTiming");field.setAccessible(true);
            Object previous=field.get(gunData);
            try {
                field.set(gunData,timing());
                var iGun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(gun);
                iGun.setCurrentAmmoCount(gun,0);iGun.setBulletInBarrel(gun,false);
                float base=gunData.getReloadData().getFeed().getEmptyTime();
                int nativeTicks=Math.max(1,Math.round(base*1.2f*20));
                check(GunDataAccess.reloadTicks(gun,p)==GunDataAccess.perkReloadTicks(gun,nativeTicks,p),"effective server clock uses selected native input");
                kill(h,p,gun,true);
                near((float)SharedPerkEffects.stat(gun,"4188031367"),70,"outlaw contributes stat points to the native curve");
                int buffedNative=Math.round(gunData.getSourceReloadTiming().seconds(gun,false,base)*20);
                check(GunDataAccess.reloadTicks(gun,p)==GunDataAccess.perkReloadTicks(gun,buffedNative,p),"outlaw stat curve then independent scalar");
                check(GunDataAccess.reloadTicks(gun,p)<nativeTicks,"outlaw accelerates actual reload");
                iGun.setCurrentAmmoCount(gun,1);
                int tacticalTicks=Math.max(1,Math.round(gunData.getSourceReloadTiming().seconds(gun,true,gunData.getReloadData().getFeed().getTacticalTime())*20));
                check(GunDataAccess.reloadTicks(gun,p)==GunDataAccess.perkReloadTicks(gun,tacticalTicks,p),"tactical choice reaches effective clock");
                h.succeed();
            } finally {field.set(gunData,previous);}
        }
    }

    @GameTest(template="empty")
    public static void installedNativeReloadCurve(GameTestHelper h) {
        // Real exported owner/group, not the synthetic curve above.
        WeaponPerkRegistry.roll(ResourceLocation.parse("destiny2_gunpack:weapon_3361694403"),Rarity.UNCOMMON);
        WeaponPerkRegistry.roll(ResourceLocation.parse("destiny2_gunpack:weapon_2907129557"),Rarity.EXOTIC);
        var gunData=com.atlanticpho.destiny2mod.api.TimelessAPI.getCommonGunIndex(
            ResourceLocation.parse("destiny2_gunpack:weapon_3504336176")).orElseThrow().getGunData();
        var timing=gunData.getSourceReloadTiming();check(timing!=null,"installed source curve loaded");
        var p=player(h);var gun=equip(p,magazine("destiny2mod:source_2420895100","destiny2mod:outlaw"));
        float base=gunData.getReloadData().getFeed().getEmptyTime();
        near(timing.seconds(gun,false,base),base,"native initial expanded magazine already included");
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),magazine("destiny2mod:source_3142289711","destiny2mod:outlaw"));
        check(timing.seconds(gun,false,base)<base,"source replacement removes expanded-magazine reload penalty");
        h.succeed();
    }

    @GameTest(template="empty")
    public static void nightWatchReshapeAndOutlaw(GameTestHelper h) {
        var id=ResourceLocation.parse("destiny2_gunpack:weapon_3504336176");
        WeaponPerkRegistry.roll(id,Rarity.LEGENDARY);
        var pool=WeaponPerkRegistry.getPools().get(id);
        check(pool.magazines().size()>1 && pool.trait1().contains("destiny2mod:outlaw"),"native attachment and trait sockets available");
        check(WeaponPerkRegistry.getPerk("outlaw").inventory_hash()==1168162263L,"native Outlaw identity bound");
        var p=player(h);
        var gun=new ItemStack(net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
            ResourceLocation.parse("destiny2mod:weapon_3504336176_gun")));
        check(!gun.isEmpty(),"generated native gun registered");
        ShotContext.ensureWeaponId(gun);p.getInventory().setItem(p.getInventory().selected,gun);
        var original=magazine("destiny2mod:source_2420895100","destiny2mod:outlaw");
        gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),original);
        var iGun=com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(gun);
        iGun.setCurrentAmmoCount(gun,0);iGun.setBulletInBarrel(gun,false);
        int slow=GunDataAccess.reloadTicks(gun,p);boolean faster=false;
        var random=new Random(191);
        for(int i=0;i<64;i++) {
            var reshaped=WeaponPerkRegistry.reshape(id,original,1,1,random);
            check(reshaped!=null,"native magazine can be reshaped");
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),reshaped);
            if(GunDataAccess.reloadTicks(gun,p)<slow){faster=true;break;}
        }
        check(faster,"real native gun reload changes through real reshape pool");
        int before=GunDataAccess.reloadTicks(gun,p);
        kill(h,p,gun,true);
        check(GunDataAccess.reloadTicks(gun,p)<before,"native gun Outlaw accelerates selected magazine reload");
        h.succeed();
    }
}
