package com.atlanticpho.destiny2mod.sanctuary.learning;

import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.light.PlayerWallet;
import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

/**
 * Learning is a server-owned entitlement, separate from the equipped loadout.
 * The immutable shop/choice index derives from the already prepared common skill
 * catalogue during common setup. Interaction and casts perform no resource IO.
 */
@EventBusSubscriber(modid = "destiny2mod")
public final class IkoraLearning {
    public record Result(boolean accepted,String notice,CompoundTag state){
        public Result(boolean accepted,String notice){this(accepted,notice,null);}
    }
    private record Choice(GuardianClass kind, GuardianElement element, int slot, int index) {}
    private record Offer(String id, GuardianSkillDefinitions.Entry definition, int price, String condition,
                         String description, int[] choiceIndices) {}
    private record Catalogue(Map<String, Offer> offers, Map<Choice, String> choices, List<Offer> ordered) {}
    private static final String SAVED = "d2_ikora_learning";
    private static final String OWNED = "owned";
    private static final String DEFAULTS = "branch_defaults";
    private static final List<String> CATEGORIES = List.of("super", "class", "movement", "melee", "grenade", "aspect", "fragment");
    private static volatile Catalogue catalogue = new Catalogue(Map.of(), Map.of(), List.of());

    public static void register(IEventBus modBus) {
        modBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(IkoraLearning::prepare));
    }

    /** Rebuild only when the owner publishes its bundled common definitions. */
    public static void prepare() {
        var choices = new HashMap<Choice, String>();
        for (var kind : GuardianClass.values()) for (var element : GuardianElement.values()) {
            if (element.previewOnly()) continue;
            for (int slot = 0; slot < 5; slot++) {
                List<Long> hashes = selectionHashes(kind, element, slot);
                for (int index = 0; index < hashes.size(); index++) {
                    long hash = hashes.get(index);
                    var entry = GuardianSkillDefinitions.find(kind, element, CATEGORIES.get(slot), hash).orElse(null);
                    if (entry != null) choices.put(new Choice(kind, element, slot, index), id(entry));
                }
            }
        }
        var selectable = Set.copyOf(choices.values());
        var indices = new HashMap<String, List<Integer>>();
        choices.forEach((choice, id) -> indices.computeIfAbsent(id, ignored -> new ArrayList<>()).add(choice.index()));
        var offers = new HashMap<String, Offer>();
        for (var entry : GuardianSkillDefinitions.entries()) {
            if (!CATEGORIES.contains(entry.category())) continue;
            String id = id(entry);
            String condition = "";
            boolean runtime = GuardianSkillDefinitions.runtimeAvailable(
                GuardianLoadout.empty(entry.guardianClass(), entry.element()), entry.category(), entry.inventoryHash());
            if (!runtime) condition = "此学习项目尚未开放";
            else if (entry.element().previewOnly()) condition = "此分支的学习暂未开放";
            else if (!entry.category().equals("aspect") && !entry.category().equals("fragment") && !selectable.contains(id))
                condition = "此学习项目尚未开放";
            offers.put(id, new Offer(id, entry, price(entry.category()), condition,
                entry.descriptionZh().replaceAll("<[^>]*>", ""), indices.getOrDefault(id,List.of()).stream().mapToInt(Integer::intValue).toArray()));
        }
        List<Offer> ordered = offers.values().stream().sorted(
            Comparator.comparingInt((Offer offer) -> offer.definition().element().ordinal())
                .thenComparingInt(offer -> CATEGORIES.indexOf(offer.definition().category()))
                .thenComparing(offer -> offer.definition().nameZh())
                .thenComparingLong(offer -> offer.definition().inventoryHash())).toList();
        catalogue = new Catalogue(Map.copyOf(offers), Map.copyOf(choices), ordered);
    }

    public static String id(GuardianSkillDefinitions.Entry entry) {
        return entry.guardianClass().getSerializedName() + "/" + entry.element().getSerializedName()
            + "/" + entry.category() + "/" + entry.inventoryHash();
    }

    public static int price(String category) {
        return switch (category) {
            case "aspect", "fragment" -> 1500;
            case "super", "class", "movement", "melee", "grenade" -> 3000;
            default -> 0;
        };
    }

    /** Called by the NPC exchange after its interaction/proximity check. Never equips a skill. */
    public static Result learn(ServerPlayer player, String entryId) {
        if (!player.isAlive() || player.isSpectator() || !player.getData(ModAttachmentTypes.CLASS_CHOSEN.get()))
            return new Result(false, "请先选择职业，再向艾寇拉学习");
        initialize(player);
        Offer offer = catalogue.offers().get(entryId);
        if (offer == null || offer.definition().guardianClass() != player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()))
            return new Result(false, "此学习项目不属于当前职业");
        if (isOwned(player, offer.definition())) return new Result(false, "已学习，无需重复支付");
        if (!offer.condition().isEmpty()) return new Result(false, offer.condition());
        int balance = PlayerWallet.glimmer(player);
        if (balance < offer.price()) return new Result(false, "微光不足，需要 " + offer.price() + " 微光");
        grant(player, offer.definition());
        PlayerWallet.setGlimmer(player, balance - offer.price());
        var state=sendState(player);
        return new Result(true, "已学习 " + offer.definition().nameZh() + "；可在技能界面装备",state);
    }

    public static CompoundTag sendState(ServerPlayer player) {
        var state=snapshot(player);
        com.atlanticpho.destiny2mod.network.NetworkHandler.sendToClientPlayer(new IkoraLearningStatePacket(state),player);
        return state;
    }

    public static CompoundTag snapshot(ServerPlayer player) {
        initialize(player);
        var result = new CompoundTag();
        var rows = new ListTag();
        var kind = player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        boolean classChosen = player.getData(ModAttachmentTypes.CLASS_CHOSEN.get());
        for (Offer offer : catalogue.ordered()) {
            var entry = offer.definition();
            if (entry.guardianClass() != kind) continue;
            boolean learned = isOwned(player, entry);
            String condition = !classChosen ? "请先选择职业" : offer.condition();
            var row = new CompoundTag();
            row.putString("id", offer.id());
            row.putString("name", entry.nameZh());
            row.putString("description", offer.description());
            row.putString("category", entry.category());
            row.putString("element", entry.element().getSerializedName());
            row.putString("guardian_class", kind.getSerializedName());
            row.putLong("inventory_hash", entry.inventoryHash());
            row.putInt("selection_slot", CATEGORIES.indexOf(entry.category()));
            row.putIntArray("choice_indices",offer.choiceIndices().clone());
            row.putInt("price", offer.price());
            row.putBoolean("learned", learned);
            row.putBoolean("available", classChosen && condition.isEmpty());
            row.putString("condition", learned ? "已学习" + (condition.isEmpty() ? "" : "；" + condition) : condition);
            rows.add(row);
        }
        result.put("entries", rows);
        result.putInt("glimmer", PlayerWallet.glimmer(player));
        return result;
    }

    /** Player creation/migration runs once; later calls only check two small NBT markers. */
    public static void initialize(ServerPlayer player) {
        if (!player.getData(ModAttachmentTypes.CLASS_CHOSEN.get())) return;
        var data = player.getPersistentData();
        if (!data.contains(SAVED, Tag.TAG_COMPOUND)) {
            var state = new CompoundTag();
            state.putInt("version", 1);
            state.put(OWNED, new CompoundTag());
            state.put(DEFAULTS, new CompoundTag());
            data.put(SAVED, state);
            var active = GuardianLoadouts.current(player);
            for (long hash : active.aspects()) grantHash(player, active.guardianClass(), active.element(), "aspect", hash);
            for (long hash : active.fragments()) grantHash(player, active.guardianClass(), active.element(), "fragment", hash);
            for (int slot = 0; slot < 5; slot++)
                grantChoice(player, active.guardianClass(), active.element(), slot, currentChoice(player, slot));
            preserveSavedChoices(player);
        }
        // Branch switching supplies these starters for free. Publish that ownership before
        // showing all branches in Ikora's shop so an unvisited branch cannot sell a free item.
        var kind = player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        var defaults = data.getCompound(SAVED).getCompound(DEFAULTS);
        String classDefaults = kind.getSerializedName() + "/all";
        if (!defaults.getBoolean(classDefaults)) {
            for (var element : GuardianElement.values()) if (!element.previewOnly())
                grantBranchDefaults(player, GuardianLoadout.empty(kind, element));
            defaults.putBoolean(classDefaults, true);
        }
    }

    /** First option in each real existing menu is the branch's starter, not its entire catalogue. */
    public static void grantBranchDefaults(ServerPlayer player, GuardianLoadout branch) {
        if (!player.getData(ModAttachmentTypes.CLASS_CHOSEN.get()) || branch.element().previewOnly()) return;
        var state = player.getPersistentData().getCompound(SAVED);
        if (!player.getPersistentData().contains(SAVED, Tag.TAG_COMPOUND)) {
            initialize(player);
            return;
        }
        var defaults = state.getCompound(DEFAULTS);
        String key = branch.guardianClass().getSerializedName() + "/" + branch.element().getSerializedName();
        if (defaults.getBoolean(key)) return;
        for (int slot = 0; slot < 5; slot++) grantChoice(player, branch.guardianClass(), branch.element(), slot, 0);
        defaults.putBoolean(key, true);
        state.put(DEFAULTS, defaults);
    }

    public static boolean learned(ServerPlayer player, GuardianClass kind, GuardianElement element, String category, long hash) {
        initialize(player);
        var entry = GuardianSkillDefinitions.find(kind, element, category, hash).orElse(null);
        return entry != null && isOwned(player, entry);
    }

    public static boolean canSelect(ServerPlayer player, int slot, int choice) {
        if (slot == 8) return true; // The existing animation catalogue preview never equips or spends.
        var branch = player.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        if (branch.element().previewOnly()) return true;
        initialize(player);
        String id = catalogue.choices().get(new Choice(branch.guardianClass(), branch.element(), slot, choice));
        Offer offer = id == null ? null : catalogue.offers().get(id);
        return offer != null && isOwned(player, offer.definition());
    }

    public static boolean allowSelection(ServerPlayer player, int slot, int choice) {
        if (canSelect(player, slot, choice)) return true;
        player.displayClientMessage(Component.literal("请先向艾寇拉学习该能力"), true);
        return false;
    }

    /** Hot-path checks only the current menu identity and its saved entitlement. */
    public static boolean canUseSelected(ServerPlayer player, int selectionSlot) {
        return canSelect(player, selectionSlot, currentChoice(player, selectionSlot));
    }

    public static boolean allowAbilityRequest(ServerPlayer player, int requestSlot) {
        if (player.getData(ModAttachmentTypes.SUPER_ACTIVE.get()) > 0 && requestSlot >= 2) return true;
        int slot = switch (requestSlot) { case 0 -> 1; case 1 -> 4; case 2, 7, 8 -> 3; case 3 -> 0; default -> -1; };
        return slot < 0 || canUseSelected(player, slot);
    }

    private static String ownershipKey(GuardianSkillDefinitions.Entry entry) {
        // Fragments with the same element/source identity are shared across classes.
        return (entry.category().equals("fragment") ? "shared" : entry.guardianClass().getSerializedName())
            + "/" + entry.element().getSerializedName() + "/" + entry.category() + "/" + entry.inventoryHash();
    }

    private static boolean isOwned(ServerPlayer player, GuardianSkillDefinitions.Entry entry) {
        return player.getPersistentData().getCompound(SAVED).getCompound(OWNED).getBoolean(ownershipKey(entry));
    }

    private static void grant(ServerPlayer player, GuardianSkillDefinitions.Entry entry) {
        var state = player.getPersistentData().getCompound(SAVED);
        var owned = state.getCompound(OWNED);
        owned.putBoolean(ownershipKey(entry), true);
        state.put(OWNED, owned);
    }

    private static void grantHash(ServerPlayer player, GuardianClass kind, GuardianElement element, String category, long hash) {
        GuardianSkillDefinitions.find(kind, element, category, hash).ifPresent(entry -> grant(player, entry));
    }

    private static void grantChoice(ServerPlayer player, GuardianClass kind, GuardianElement element, int slot, int index) {
        String id = catalogue.choices().get(new Choice(kind, element, slot, index));
        Offer offer = id == null ? null : catalogue.offers().get(id);
        if (offer != null) grant(player, offer.definition());
    }

    private static void preserveSavedChoices(ServerPlayer player) {
        var data = player.getPersistentData();
        for (var kind : GuardianClass.values()) for (var element : GuardianElement.values()) {
            for (int slot = 0; slot < 5; slot++) {
                String prefix = slot == 2 ? "d2_element_mobility_" : "d2_native_" + CATEGORIES.get(slot) + "_";
                String key = prefix + kind.name() + "_" + element.getSerializedName();
                if (data.contains(key, Tag.TAG_INT)) grantChoice(player, kind, element, slot, data.getInt(key));
            }
            if (kind == GuardianClass.HUNTER) {
                String key = "d2_" + kind.name() + "_" + (element == GuardianElement.ARC ? "" : element.getSerializedName() + "_") + "class";
                if (data.contains(key, Tag.TAG_INT)) grantChoice(player, kind, element, 1, data.getInt(key));
            }
        }
        var kind = player.getData(ModAttachmentTypes.GUARDIAN_CLASS.get());
        grantChoice(player, kind, GuardianElement.ARC, 4, player.getData(ModAttachmentTypes.ARC_GRENADE.get()));
        if (kind == GuardianClass.TITAN) {
            grantChoice(player, kind, GuardianElement.ARC, 0, player.getData(ModAttachmentTypes.ARC_SUPER.get()));
            grantChoice(player, kind, GuardianElement.ARC, 3, player.getData(ModAttachmentTypes.ARC_MELEE.get()));
            grantChoice(player, kind, GuardianElement.ARC, 1, player.getData(ModAttachmentTypes.THRUSTER.get()) ? 2 : player.getData(ModAttachmentTypes.RALLY_BARRICADE.get()) ? 1 : 0);
        } else {
            String melee = "d2_" + kind.name() + "_melee", ability = "d2_" + kind.name() + "_class";
            if (data.contains(melee, Tag.TAG_INT)) grantChoice(player, kind, GuardianElement.ARC, 3, data.getInt(melee));
            if (data.contains(ability, Tag.TAG_INT)) grantChoice(player, kind, GuardianElement.ARC, 1, data.getInt(ability));
        }
    }

    private static int currentChoice(ServerPlayer player, int slot) {
        var branch = player.getData(ModAttachmentTypes.GUARDIAN_LOADOUT.get());
        boolean titan = branch.guardianClass() == GuardianClass.TITAN;
        return switch (slot) {
            case 0 -> NativeSuperAnimations.available(player) ? NativeSuperAnimations.choice(player)
                : titan ? player.getData(ModAttachmentTypes.ARC_SUPER.get()) : 0;
            case 1 -> NativeClassAnimations.available(player) ? NativeClassAnimations.choice(player)
                : titan ? (player.getData(ModAttachmentTypes.THRUSTER.get()) ? 2 : player.getData(ModAttachmentTypes.RALLY_BARRICADE.get()) ? 1 : 0)
                : ArcClassAbilities.choice(player, "class");
            case 2 -> GuardianMobility.choice(player);
            case 3 -> NativeMeleeAnimations.available(player) ? NativeMeleeAnimations.choice(player)
                : titan ? player.getData(ModAttachmentTypes.ARC_MELEE.get()) : ArcClassAbilities.choice(player, "melee");
            case 4 -> NativeGrenadeAnimations.available(player) ? NativeGrenadeAnimations.choice(player) : ArcLoadout.grenade(player).ordinal();
            default -> -1;
        };
    }

    /** Existing menu order is the authority; this is not a resource preload list. */
    private static List<Long> selectionHashes(GuardianClass kind, GuardianElement element, int slot) {
        return switch (slot) {
            case 0 -> {
                var hashes = new ArrayList<Long>();
                if (NativeSuperAnimations.available(kind, element)) {
                    if (NativeSuperAnimations.offset(kind, element) > 0) hashes.add(ArcSuperSelection.inventory(kind, 0));
                    for (var option : NativeSuperAnimations.options(kind, element)) hashes.add(option.inventoryHash());
                } else if (element == GuardianElement.ARC) {
                    hashes.add(ArcSuperSelection.inventory(kind, 0));
                    if (kind == GuardianClass.TITAN) hashes.add(ArcSuperSelection.inventory(kind, 1));
                }
                yield List.copyOf(hashes);
            }
            case 1 -> {
                var options = NativeClassAnimations.options(kind, element);
                if (!options.isEmpty()) yield options.stream().map(option -> option.entry() != null ? option.entry().inventoryHash()
                    : named(kind, element, "class", option.title())).toList();
                yield switch (kind) {
                    case TITAN -> named(kind, element, "class", List.of("Towering Barricade", "Rally Barricade", "Thruster"));
                    case HUNTER -> named(kind, element, "class", List.of("Marksman's Dodge", "Gambler's Dodge"));
                    case WARLOCK -> named(kind, element, "class", List.of("Healing Rift", "Empowering Rift"));
                };
            }
            case 2 -> GuardianMobility.options(kind, element).stream().map(GuardianMobility.Option::inventoryHash).toList();
            case 3 -> {
                var options = NativeMeleeAnimations.options(kind, element);
                if (!options.isEmpty()) yield options.stream().map(NativeMeleeAnimations.Entry::inventoryHash).toList();
                if (element != GuardianElement.ARC) yield List.of();
                yield switch (kind) {
                    case TITAN -> named(kind, element, "melee", List.of("Seismic Strike", "Thunderclap", "Ballistic Slam"));
                    case HUNTER -> named(kind, element, "melee", List.of("Combination Blow", "Disorienting Blow"));
                    case WARLOCK -> named(kind, element, "melee", List.of("Ball Lightning", "Chain Lightning"));
                };
            }
            case 4 -> NativeGrenadeAnimations.options(kind, element).stream().map(GuardianSkillDefinitions.Entry::inventoryHash).toList();
            default -> List.of();
        };
    }

    private static long named(GuardianClass kind, GuardianElement element, String category, String title) {
        return GuardianSkillDefinitions.entries().stream().filter(entry -> entry.guardianClass() == kind && entry.element() == element
            && entry.category().equals(category) && (entry.name().equals(title) || entry.nameZh().equals(title)))
            .mapToLong(GuardianSkillDefinitions.Entry::inventoryHash).findFirst().orElse(0);
    }

    private static List<Long> named(GuardianClass kind, GuardianElement element, String category, List<String> titles) {
        return titles.stream().map(title -> named(kind, element, category, title)).toList();
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void login(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) initialize(player);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void cloned(PlayerEvent.Clone event) {
        if (event.getOriginal() instanceof ServerPlayer original && event.getEntity() instanceof ServerPlayer replacement) {
            var before = original.getPersistentData();
            if (before.contains(SAVED, Tag.TAG_COMPOUND)) replacement.getPersistentData().put(SAVED, before.getCompound(SAVED).copy());
        }
    }

    private IkoraLearning() {}
}

