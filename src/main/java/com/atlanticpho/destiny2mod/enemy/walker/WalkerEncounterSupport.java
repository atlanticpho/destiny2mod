package com.atlanticpho.destiny2mod.enemy.walker;

import java.util.List;
import java.util.Objects;
import java.util.UUID;
import com.atlanticpho.destiny2mod.difficulty.EnemyAttachmentTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.Mob;

/** One instance per Walker. No automatic event subscriber, entity registration or client code.
 * Hooks: configure before combat; tick on the server; close on accepted death, removal and
 * chunk unload. Nearby players need not contribute damage to see the bar.
 * Config/encounter ID use NeoForge persistent entity data and therefore survive normal NBT saves.
 */
public final class WalkerEncounterSupport implements AutoCloseable {
    private static final String DATA = "D2WalkerEncounter";
    private ServerBossEvent bossEvent;

    public static WalkerEncounterConfig config(Mob walker) {
        if(walker instanceof FallenWalkerEntity unit&&unit.encounterProfile!=null)return unit.encounterProfile;
        CompoundTag root=walker.getPersistentData();
        if(!root.contains(DATA,Tag.TAG_COMPOUND))return WalkerEncounterConfig.STANDARD;
        var profile=WalkerEncounterConfig.load(root.getCompound(DATA).getCompound("Config"));
        if(walker instanceof FallenWalkerEntity unit)unit.encounterProfile=profile;
        return profile;
    }

    /** Standalone Walkers use their unit UUID; multi-unit events can supply a shared encounter UUID. */
    public static UUID encounterId(Mob walker) {
        CompoundTag data = walker.getPersistentData().getCompound(DATA);
        return data.hasUUID("EncounterId") ? data.getUUID("EncounterId") : walker.getUUID();
    }

    public static void configure(Mob walker, UUID encounterId, WalkerEncounterConfig config) {
        Objects.requireNonNull(encounterId, "encounterId");
        Objects.requireNonNull(config, "config").requireSupportedDeathProfile();
        if (!(walker.level() instanceof ServerLevel)) return;
        // Prevent changing reward tier/encounter identity after combat or replaying settled units.
        if (!walker.isAlive() || walker.isRemoved() || WalkerRewards.isDeathSettled(walker)
                || WalkerRewards.hasContributions(walker) || walker.getHealth() < walker.getMaxHealth())
            throw new IllegalStateException("Configure Walker encounter before combat; settled rewards cannot be reset");
        CompoundTag data = new CompoundTag();
        data.putUUID("EncounterId", encounterId);
        data.put("Config", config.save());
        walker.getPersistentData().put(DATA, data);
        if(walker instanceof FallenWalkerEntity unit)unit.encounterProfile=config;
        EnemyAttachmentTypes.setRank(walker, config.rank());
    }

    /** combatActive must be false while transported, falling, landing, dying or a wreck.
     * No StartTracking hook is required: this helper discovers nearby server players itself.
     */
    public void tick(Mob walker, boolean combatActive) {
        if (!(walker.level() instanceof ServerLevel server)) return;
        WalkerEncounterConfig config = config(walker);
        // EntityJoinLevelEvent may have assigned MINOR after initial configuration; restore the
        // explicit encounter rank without touching the existing light-level assignment.
        if (walker.getPersistentData().contains(DATA, Tag.TAG_COMPOUND)
                && EnemyAttachmentTypes.getRank(walker) != config.rank())
            EnemyAttachmentTypes.setRank(walker, config.rank());
        if (!combatActive || !walker.isAlive() || walker.isRemoved()
                || WalkerRewards.isDeathSettled(walker) || !config.bossBar()) {
            close();
            return;
        }
        if (bossEvent == null) {
            bossEvent = new ServerBossEvent(walker.getDisplayName(), BossEvent.BossBarColor.YELLOW,
                    BossEvent.BossBarOverlay.PROGRESS);
            bossEvent.setDarkenScreen(false);
            bossEvent.setPlayBossMusic(false);
            bossEvent.setCreateWorldFog(false);
        }
        bossEvent.setName(walker.getDisplayName());
        bossEvent.setProgress(healthProgress(walker.getHealth(), walker.getMaxHealth()));
        bossEvent.setVisible(true);
        List<ServerPlayer> leaving=null;
        for(var player:bossEvent.getPlayers()){
            if(canView(walker,player,config.bossBarRadius())&&server.getServer().getPlayerList().getPlayer(player.getUUID())==player)continue;
            if(leaving==null)leaving=new java.util.ArrayList<>();
            leaving.add(player);
        }
        if(leaving!=null)leaving.forEach(bossEvent::removePlayer);
        for (ServerPlayer player : server.players()) {
            if (canView(walker, player, config.bossBarRadius())) bossEvent.addPlayer(player);
        }
    }

    public static boolean canView(Mob walker, ServerPlayer player, double radius) {
        return Double.isFinite(radius) && radius > 0 && player.level() == walker.level()
                && player.isAlive() && !player.isRemoved() && !player.hasDisconnected() && !player.isSpectator()
                && player.distanceToSqr(walker) <= radius * radius;
    }

    public static float healthProgress(float health, float maxHealth) {
        if (!Float.isFinite(health) || !Float.isFinite(maxHealth) || maxHealth <= 0) return 0;
        return Math.max(0, Math.min(1, health / maxHealth));
    }

    public int viewerCount() { return bossEvent == null ? 0 : bossEvent.getPlayers().size(); }

    @Override public void close() {
        if (bossEvent != null) {
            bossEvent.removeAllPlayers();
            bossEvent.setVisible(false);
            bossEvent = null;
        }
    }
}
