package com.atlanticpho.destiny2mod.registry;

import com.atlanticpho.destiny2mod.Destiny2Mod;
import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.gun.GunItemManager;
import com.atlanticpho.destiny2mod.block.InfusionTableBlock;
import com.atlanticpho.destiny2mod.component.Rarity;
import com.atlanticpho.destiny2mod.difficulty.DifficultyConfig;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import com.atlanticpho.destiny2mod.entity.DestinyBullet;
import com.atlanticpho.destiny2mod.infusion.InfusionConfig;
import com.atlanticpho.destiny2mod.item.AttachmentItem;
import com.atlanticpho.destiny2mod.item.GunItem;
import com.atlanticpho.destiny2mod.light.LightConfig;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.menu.InfusionMenu;
import com.atlanticpho.destiny2mod.registry.ModSounds;
import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Centralised deferred registers for the mod.
 *
 * Note: chunk generators are intentionally NOT registered here. In NeoForge there is no
 * standard {@code DeferredRegister} for {@code ChunkGenerator} — they are configured via
 * worldgen datapacks / custom registries and will be introduced together with the
 * world-generation phase of the mod.
 */
public final class ModRegistry {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, Destiny2Mod.MODID);
    public static final java.util.List<Supplier<Item>> NPC_EGGS =
        com.atlanticpho.destiny2mod.sanctuary.SanctuaryNpcRegistry.IDS.stream()
            .<Supplier<Item>>map(id->ITEMS.register("npc_"+id+"_spawn_egg",
                ()->new com.atlanticpho.destiny2mod.sanctuary.SanctuarySpawnEgg(id))).toList();
    public static final Supplier<Item> LEGENDARY_LOOT_ENGRAM=ITEMS.register("legendary_loot_engram",
        com.atlanticpho.destiny2mod.loot.LegendaryEngramItem::new);
    public static final Supplier<Item> EFFIGY_ORB=ITEMS.register("effigy_orb",()->new com.atlanticpho.destiny2mod.item.SourceEffigyOrbItem(new Item.Properties()));
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(Registries.BLOCK, Destiny2Mod.MODID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, Destiny2Mod.MODID);
    public static final DeferredRegister<MenuType<?>> MENU_TYPES = DeferredRegister.create(Registries.MENU, Destiny2Mod.MODID);
    public static final DeferredRegister<StructureType<?>> STRUCTURE_TYPES = DeferredRegister.create(Registries.STRUCTURE_TYPE, Destiny2Mod.MODID);
    public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, Destiny2Mod.MODID);

    // 正式 Techsec 五槽护甲（光等、六维与养成通过 DataComponent 保存）。
    public static final java.util.Map<com.atlanticpho.destiny2mod.armor.ArmorSlot, Supplier<Item>> TECHSEC_ARMOR = registerTechsec();
    private static java.util.Map<com.atlanticpho.destiny2mod.armor.ArmorSlot, Supplier<Item>> registerTechsec() {
        var items=new java.util.EnumMap<com.atlanticpho.destiny2mod.armor.ArmorSlot,Supplier<Item>>(com.atlanticpho.destiny2mod.armor.ArmorSlot.class);
        for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())items.put(slot,ITEMS.register("armor_techsec_"+slot.suffix,
            ()->slot.vanilla!=null?new com.atlanticpho.destiny2mod.armor.D2PlateItem(slot,com.atlanticpho.destiny2mod.armor.ArmorItems.defaults(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN))
                :new com.atlanticpho.destiny2mod.armor.D2CurioItem(slot,com.atlanticpho.destiny2mod.armor.ArmorItems.defaults(com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN))));
        return java.util.Collections.unmodifiableMap(items);
    }

    public static final java.util.Map<String,Supplier<Item>> GUARDIAN_ARMOR=registerGuardianArmor();
    private static java.util.Map<String,Supplier<Item>> registerGuardianArmor(){
        var map=new java.util.LinkedHashMap<String,Supplier<Item>>();
        for(var def:com.atlanticpho.destiny2mod.armor.ArmorCatalog.ALL)for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())if(com.atlanticpho.destiny2mod.armor.ArmorCatalog.hasSlot(def.id(),slot))
            map.put(def.id()+"/"+slot.suffix,ITEMS.register("armor_"+def.id()+"_"+slot.suffix,()->slot.vanilla!=null?new com.atlanticpho.destiny2mod.armor.D2PlateItem(slot,com.atlanticpho.destiny2mod.armor.ArmorItems.defaults(def.id())):new com.atlanticpho.destiny2mod.armor.D2CurioItem(slot,com.atlanticpho.destiny2mod.armor.ArmorItems.defaults(def.id()))));
        return java.util.Collections.unmodifiableMap(map);
    }

    // 每把枪独立物品（GDD：一把枪 = 一个物品 = 一个 gunId = 一份 gunData；稀有度固定不 roll）
    public static final DeferredHolder<Item, Item> SWEET_BUSINESS_GUN = ITEMS.register("sweetbusiness_gun",
        () -> new GunItem(
            ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "weapon_1345867570"),
            Rarity.EXOTIC, new Item.Properties()));
    public static final DeferredHolder<Item, Item> SUNSHOT_GUN = ITEMS.register("sunshot_gun",
        () -> new GunItem(ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "weapon_2907129557"), Rarity.EXOTIC, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)));
    public static final DeferredHolder<Item, Item> MOUNTAINTOP_GUN = ITEMS.register("mountaintop_gun",
        () -> new GunItem(ResourceLocation.parse("destiny2_gunpack:mountaintop"), Rarity.LEGENDARY, new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.RARE)));
    public static final java.util.Map<String,net.minecraft.core.Holder<Item>> GENERATED_GUNS = GeneratedWeapons.register();
    public static final java.util.Map<String,net.minecraft.core.Holder<Item>> COLLECTION_ITEMS = com.atlanticpho.destiny2mod.collection.CollectionItems.register();
    // mindbenders 当前缺 gunData/index（仅模型+动画），预留物品绑定其 gunId；数据补齐后可用。
    public static final DeferredHolder<Item, Item> MINDBENDERS_GUN = ITEMS.register("mindbenders_gun",
        () -> new GunItem(
            ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "mindbendersambition"),
            Rarity.LEGENDARY, new Item.Properties()));
    public static final Supplier<Item> ATTACHMENT = ITEMS.register("attachment",
        () -> new AttachmentItem(new Item.Properties()));

    public static final java.util.Map<String, Supplier<Item>> WORKSHOP_ITEMS = registerWorkshopItems();
    private static java.util.Map<String, Supplier<Item>> registerWorkshopItems() {
        var items = new java.util.LinkedHashMap<String, Supplier<Item>>();
        for (String name : java.util.List.of("enhancement_core", "enhancement_prism", "ascendant_alloy", "sweetbusiness_catalyst", "ruinous_effigy_catalyst"))
            items.put(name, ITEMS.register(name, () -> new Item(new Item.Properties())));
        return java.util.Collections.unmodifiableMap(items);
    }

    // 创造模式标签（枪械在 BuildCreativeModeTabContentsEvent 填充）。
    public static final Supplier<CreativeModeTab> MOD_TAB = TABS.register("destiny2mod",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("item_group.destiny2mod"))
            .icon(() -> new ItemStack(ModRegistry.SWEET_BUSINESS_GUN.get()))
            .displayItems((parameters, output) -> {
            })
            .build());

    // Phase 6: 弹药物品（白/绿/紫，对应 PRIMARY/SPECIAL/HEAVY；AmmoItem 绑定枪包弹药 id 供 geo 渲染）。
    public static final Supplier<Item> WHITE_AMMO = ITEMS.register("white_ammo",
        () -> new com.atlanticpho.destiny2mod.item.AmmoItem(
            ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "primary_ammo"), new Item.Properties()));
    public static final Supplier<Item> GREEN_AMMO = ITEMS.register("green_ammo",
        () -> new com.atlanticpho.destiny2mod.item.AmmoItem(
            ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "special_ammo"), new Item.Properties()));
    public static final Supplier<Item> HEAVY_AMMO = ITEMS.register("heavy_ammo",
        () -> new com.atlanticpho.destiny2mod.item.AmmoItem(
            ResourceLocation.fromNamespaceAndPath("destiny2_gunpack", "heavy_ammo"), new Item.Properties()));

    // Phase 4: 灌注台方块 + 方块物品 + 灌注菜单。
    public static final DeferredHolder<Block, InfusionTableBlock> INFUSION_TABLE =
        BLOCKS.register("infusion_table", InfusionTableBlock::new);
    public static final Supplier<Item> INFUSION_TABLE_ITEM = ITEMS.register("infusion_table",
        () -> new BlockItem(INFUSION_TABLE.get(), new Item.Properties()));
    public static final DeferredHolder<MenuType<?>, MenuType<InfusionMenu>> INFUSION_MENU =
        MENU_TYPES.register("infusion",
            () -> new MenuType<>((id, inv) -> new InfusionMenu(id, inv), FeatureFlags.VANILLA_SET));

    // Phase 6: 实体子弹（PROJECTILE 类枪械）。
    public static final DeferredHolder<EntityType<?>, EntityType<DestinyBullet>> DESTINY_BULLET =
        ENTITY_TYPES.register("destiny_bullet",
            () -> EntityType.Builder.<DestinyBullet>of(DestinyBullet::new, MobCategory.MISC)
                .sized(0.15f, 0.15f)
                .clientTrackingRange(8)
                .updateInterval(1)
                .build("destiny_bullet"));
    public static final DeferredHolder<EntityType<?>, EntityType<com.atlanticpho.destiny2mod.entity.MountaintopGrenade>> MOUNTAINTOP_GRENADE =
        ENTITY_TYPES.register("mountaintop_grenade",()->EntityType.Builder.<com.atlanticpho.destiny2mod.entity.MountaintopGrenade>of(
            com.atlanticpho.destiny2mod.entity.MountaintopGrenade::new,MobCategory.MISC).sized(.6f,.6f)
            .clientTrackingRange(12).updateInterval(1).noSave().build("mountaintop_grenade"));

    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.entity.StasisCrystalEntity>> STASIS_CRYSTAL =
        ENTITY_TYPES.register("stasis_crystal",()->EntityType.Builder.<com.atlanticpho.destiny2mod.entity.StasisCrystalEntity>of(
            com.atlanticpho.destiny2mod.entity.StasisCrystalEntity::new,MobCategory.MISC).sized(.7f,1.8f)
            .clientTrackingRange(10).updateInterval(1).noSave().build("stasis_crystal"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.perk.MiniScreeb>> MINI_SCREEB =
        ENTITY_TYPES.register("mini_screeb",()->EntityType.Builder.<com.atlanticpho.destiny2mod.perk.MiniScreeb>of(
            com.atlanticpho.destiny2mod.perk.MiniScreeb::new,MobCategory.MISC).sized(.4f,.36f)
            .clientTrackingRange(6).updateInterval(2).noSave().noSummon().build("mini_screeb"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.entity.DivinityCageEntity>> DIVINITY_CAGE =
        ENTITY_TYPES.register("divinity_cage",()->EntityType.Builder.<com.atlanticpho.destiny2mod.entity.DivinityCageEntity>of(
            com.atlanticpho.destiny2mod.entity.DivinityCageEntity::new,MobCategory.MISC).sized(1.4f,1.4f)
            .clientTrackingRange(64).updateInterval(1).noSave().noSummon().build("divinity_cage"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.armor.OrbOfPower>> ORB_OF_POWER =
        ENTITY_TYPES.register("orb_of_power",()->EntityType.Builder.<com.atlanticpho.destiny2mod.armor.OrbOfPower>of(com.atlanticpho.destiny2mod.armor.OrbOfPower::new,MobCategory.MISC).sized(.22f,.22f).clientTrackingRange(8).updateInterval(2).build("orb_of_power"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.armor.OrbOfPower>> VOID_BREACH =
        ENTITY_TYPES.register("void_breach",()->EntityType.Builder.<com.atlanticpho.destiny2mod.armor.OrbOfPower>of(com.atlanticpho.destiny2mod.armor.OrbOfPower::new,MobCategory.MISC).sized(.22f,.22f).clientTrackingRange(8).updateInterval(2).build("void_breach"));
    private ModRegistry() {}
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity>> PULSE_GRENADE =
        ENTITY_TYPES.register("pulse_grenade",()->EntityType.Builder.<com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity>of(
            com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity::new,MobCategory.MISC).sized(.22f,.22f).clientTrackingRange(10).updateInterval(1).noSave().build("pulse_grenade"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.ability.BarricadeEntity>> BARRICADE =
        ENTITY_TYPES.register("barricade",()->EntityType.Builder.<com.atlanticpho.destiny2mod.ability.BarricadeEntity>of(
            com.atlanticpho.destiny2mod.ability.BarricadeEntity::new,MobCategory.MISC).sized(3,2).clientTrackingRange(10).updateInterval(1).noSave().build("barricade"));
    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity>> GUARDIAN_SKILL_PROJECTILE =
        ENTITY_TYPES.register("guardian_skill_projectile",()->EntityType.Builder.<com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity>of(
            com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity::new,MobCategory.MISC).sized(.2f,.2f).clientTrackingRange(10).updateInterval(1).noSave().build("guardian_skill_projectile"));

    public static final DeferredHolder<EntityType<?>,EntityType<com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity>> HAMMER_OF_SOL_FRAGMENT =
        ENTITY_TYPES.register("hammer_of_sol_fragment",()->EntityType.Builder.<com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity>of(
            com.atlanticpho.destiny2mod.entity.NativeHammerOfSolFragmentEntity::new,MobCategory.MISC).sized(.1f,.1f).clientTrackingRange(10).updateInterval(1).noSave().noSummon().build("hammer_of_sol_fragment"));

    public static void register(IEventBus bus) {
        com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchRegistry.register(bus);
        com.atlanticpho.destiny2mod.range.RangeBlocks.register(bus);
        ITEMS.register(bus);
        BLOCKS.register(bus);
        ENTITY_TYPES.register(bus);
        MENU_TYPES.register(bus);
        STRUCTURE_TYPES.register(bus);
        TABS.register(bus);
        // Bind each builder gun ID to its real registered item; unknown IDs never fall back.
        GunItemManager.registerGunItem("sweetbusiness", SWEET_BUSINESS_GUN);
        GunItemManager.registerGunItem("mindbendersambition", MINDBENDERS_GUN);
        GunItemManager.registerGunItem("sunshot", SUNSHOT_GUN);
        GunItemManager.registerGunItem("mountaintop", MOUNTAINTOP_GUN);
        GENERATED_GUNS.forEach(GunItemManager::registerGunItem);
        // TACZ 音效系统：注册 SoundEvent（ModSounds.GUN 等）。
        ModSounds.SOUNDS.register(bus);
        // Phase 2: 注册玩家光等上限 Attachment 类型，并加载光等配置。
        com.atlanticpho.destiny2mod.ghost.GhostDetectors.register();
        ModAttachmentTypes.ATTACHMENT_TYPES.register(bus);
        LightConfig.load();
        com.atlanticpho.destiny2mod.workshop.WorkshopRules.load();
        // 武器掉落分层（Tier）配置：击杀条件 → T1-T5 范围。
        com.atlanticpho.destiny2mod.equipment.TierDropConfig.load();
        // W5.1：大师杰作加权击杀表（生物权重 + 阶内门槛）。
        com.atlanticpho.destiny2mod.perk.MasterworkConfig.load();
        // Phase 5: 注册敌人光等/等级 Attachment 类型，并加载动态难度配置。
        EnemyAttachmentTypes.ATTACHMENT_TYPES.register(bus);
        DifficultyConfig.load();
        // Phase 4: 加载灌注配置。
        InfusionConfig.load();
    }

    /** 创造模式填充：注册的枪物品（一把枪 = 一个物品），满弹药 + 固定稀有度 + perk 池第一顺位。 */
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if(event.getTabKey().equals(net.minecraft.world.item.CreativeModeTabs.SPAWN_EGGS))
            NPC_EGGS.forEach(item->event.accept(item.get()));
        if (event.getTab() != ModRegistry.MOD_TAB.get()) {
            return;
        }
        for(var slot:com.atlanticpho.destiny2mod.armor.ArmorSlot.values())event.accept(com.atlanticpho.destiny2mod.armor.ArmorItems.create(
            slot,1,com.atlanticpho.destiny2mod.armor.GuardianClass.TITAN,com.atlanticpho.destiny2mod.armor.ArmorArchetype.GUNNER,10,new java.util.Random(slot.ordinal())));
        GUARDIAN_ARMOR.values().forEach(item->event.accept(item.get()));
        NPC_EGGS.forEach(item->event.accept(item.get()));
        WORKSHOP_ITEMS.values().forEach(item -> event.accept(item.get()));
        event.accept(com.atlanticpho.destiny2mod.creativebench.CreativeWeaponBenchRegistry.ITEM.get());
        for(var holder:COLLECTION_ITEMS.values())event.accept(holder.value());
        addCreativeGun(event,MINDBENDERS_GUN.get());
        addCreativeGun(event,MOUNTAINTOP_GUN.get());
        for(var holder:GENERATED_GUNS.values())addCreativeGun(event,holder.value());
    }

    private static void addCreativeGun(BuildCreativeModeTabContentsEvent event, Item item) {
        ItemStack stack = new ItemStack(item);
        com.atlanticpho.destiny2mod.api.item.IGun iGun = com.atlanticpho.destiny2mod.api.item.IGun.getIGunOrNull(stack);
        if (iGun == null) {
            return;
        }
        Rarity rarity = item instanceof GunItem gi ? gi.getFixedRarity() : Rarity.LEGENDARY;
        stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.RARITY.get(), rarity);
        // 物品名称着色（MC 1.21 DataComponents.RARITY 驱动）
        stack.set(net.minecraft.core.component.DataComponents.RARITY,
            item instanceof GunItem gi2 ? gi2.toMcRarity() : net.minecraft.world.item.Rarity.COMMON);
        // GUN_AMMO 组件缺失时 getCurrentAmmoCount 会回退为满弹，无需在此预填（gunData 未加载时 magazineSize 为 0）
        stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_PERK_DATA.get(),
            com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.firstSlots(iGun.getGunId(stack), rarity));
        stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.TIER.get(), 5);
        stack.set(com.atlanticpho.destiny2mod.component.ModDataComponents.WEAPON_SOURCE.get(), "destiny2mod:creative");
        event.accept(stack);
    }
}
