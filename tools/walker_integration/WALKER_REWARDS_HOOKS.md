# Walker rewards / encounter handoff to Linnaeus and main integration

Scope: new `WalkerRewards`, `WalkerEncounterConfig`, `WalkerEncounterSupport`, two material loot tables, and `WalkerRewardsTests`. This change does not edit `FallenWalkerEntity`, commands, registration, or existing global reward subscribers. No Gradle process was started by this helper task.

## Entity hooks (Linnaeus)

Keep one `WalkerEncounterSupport` instance per entity. It has no static player/world registry. Configure encounters before `addFreshEntity`, as the main agent's commands already do.

```java
private final WalkerEncounterSupport encounterSupport = new WalkerEncounterSupport();
private boolean deathInProgress;

// In the SERVER tick path, after the phase/health state is current:
encounterSupport.tick(this, switch (getPhase()) {
    case ACTIVE, COLLAPSING, EXPOSED, RECOVERING -> true;
    default -> false;
});

// In each damage path, record only real accepted health/armor loss.
float previousHealth = getHealth();
boolean accepted = super.hurt(source, appliedAmount);
if (accepted) WalkerRewards.recordContribution(this, source, Math.max(0, previousHealth - getHealth()));
// Retain the existing leg/core routing; avoid counting the same health loss in two wrappers.

@Override protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean recentlyHit) {
    super.dropCustomDeathLoot(level, source, recentlyHit);
    WalkerRewards.dropSalvage(this, source);
}

@Override public void die(DamageSource source) {
    if (dead || deathInProgress || WalkerRewards.isDeathSettled(this)) return;
    deathInProgress = true;
    try {
        super.die(source);
        if (!level().isClientSide && dead) {
            WalkerRewards.finishDeath(this, true);
            encounterSupport.close();
            // Keep existing lifecycle.kill(), combat shutdown, carrier clear and sync here.
        }
    } finally {
        deathInProgress = false;
    }
}
// Call encounterSupport.close() on removal/chunk unload as well (remove/onRemovedFromLevel).
```

The death guard MUST precede `super.die`: NeoForge posts `LivingDeathEvent` before the vanilla `dead` check. Guarding only custom drops still allows duplicate shared glimmer/equipment death handlers.

**First-hit lethal case:** `super.hurt` can call `die` and `dropCustomDeathLoot` before returning. `recordContribution` after the call intentionally ignores a now-dead entity. `dropSalvage -> creditedPlayer` FIRST checks the real accepted death `DamageSource.getEntity()` for an eligible `ServerPlayer`, so a first-hit kill still rewards without any previous ledger entry. Invalid creative/spectator/allied/distant player sources are not permitted to borrow an older participant. `BYPASSES_INVULNERABILITY` is checked before all attribution; `/kill`/void cleanup does not award salvage. The test `firstHitLethalAndRepeatedDie` uses actual `hurt`, listens for the real death event, and asserts only one event and one shared glimmer payment across two repeated `die` calls.

Do not run `dropSalvage` again on `DEFEATED`, animation completion, removal, wreck creation, or reload. Do not also return its loot tables from `getLootTable`: that would add a second roll through the default entity loot path. Capture context is required so `LivingDropsEvent` can cancel the collected items. Markers are in NeoForge persistent entity data; they do not require a second custom NBT copy, and rejected/canceled drops are not replayed. They provide normal save/reload idempotence, not crash-atomic inventory/world transactions.

## Existing economy ownership and remaining shared-rule gate

- `AmmoEconomy` alone owns green/purple ammo and player drought counters (`LivingDropsEvent`). It requires an armed direct player killer.
- `WorkshopLoot` alone credits existing kill glimmer (`LivingDeathEvent`). Its boss/Adept path only recognizes Wither/Dragon; this module does not add another boss currency/Adept payment.
- `MonsterDropHandler` and `ArmorLoot` alone roll existing equipment. The former still uses `hasCustomName` as its old elite heuristic; this helper uses explicit rank instead and never sets a custom name to fake an elite.
- Existing shared handlers do not consistently check `doMobLoot`, creative/allied/debug sources or event cancellation. The new material helper cannot retroactively undo their side effects. Main owner should use the new narrow gate where desired:

```java
if (event.isCanceled()) return; // For cancelable death/drop events
if (event.getEntity() instanceof FallenWalkerEntity walker
        && !WalkerRewards.allowsSharedRewards(walker, event.getSource())) return;
```

This gate is supplied but has NOT been installed by this task, because those shared source files are outside its ownership. It must not depend on `isSalvageSettled`: the ammo event is correctly emitted after custom salvage. Keep normal non-Walker behavior unchanged. Death-event payments also cannot be rolled back by a later LivingDropsEvent cancellation; moving all global currency ownership would require a separate coordinated change.

## Configuration / rank / boss bars

`WalkerEncounterSupport.configure(mob, encounterUuid, WalkerEncounterConfig.STANDARD/ELITE/BOSS)` is server-only, before combat. STANDARD=MINOR/no bar, ELITE=MAJOR/bar 64 blocks, BOSS=BOSS/bar 96 blocks. Explicit radius supports 8–128 blocks. Rank, `DeathProfile`, side rocket flag and bar visibility are separate fields; no automatic health multiplier or weapon activation is invented.

Main agent has added commands `elite`, `boss`, `drop_elite`, `drop_boss` that configure before insertion. Main agent also changed `EnemyLightHandler.onEntityJoin` to preserve `config(mob).rank()` during first light assignment. `configuredBossAndEliteRetainRankOnRealJoin` creates a nearby mock player with historical light, inserts each rank, asserts light was actually assigned and rank was retained BEFORE any support tick can repair it.

The helper reconciles live nearby server players, removes departed/disconnected/dimension-changed viewers, updates name/HP, and clears on inactive/dead/removed entities. Viewing alone grants no contribution. Creative players may observe the boss bar but cannot earn helper salvage. No darkened sky, music or fog is enabled. Integration must call close for chunk unload because an unloaded entity does not keep ticking.

`RARE_WRECK` configuration is deliberately rejected before mutation with an explicit missing-asset message. No verified runtime wreck-body/detached-piece geo and renderer exist in the checked resource pack; old art previews are not a runtime asset contract. No fallback points at intact geometry. `sideRocketLauncher` is only a persisted configuration flag for the combat/render owners to consume.

## New loot data

`data/destiny2mod/loot_table/rewards/walker/standard.json`: 2–4 iron, 1–3 copper, 1–3 redstone, 10% one enhancement core.

`.../elite.json`: 6–10 iron, 3–6 copper, 4–8 redstone, 1–2 enhancement cores. ULTRA/BOSS share this material tier for now. No second ammo/glimmer/random gun/armor pool, no Adept/Exotic reward, no extra XP handler. These are provisional Minecraft balance values in editable data.

Materials are one shared physical drop pile, not duplicated per contributor. Non-final contributors are UUID-tracked for 1200 ticks, bounded to 64 entries; environment-finishes need a still-present, alive, noncreative, non-spectator, nonallied player within 96 blocks. Completed multi-wave encounters/chests and per-player reward budgets remain separate future systems, identified by the persisted encounter UUID.

## Validation handoff (no concurrent Gradle)

`WalkerRewardsTests` uses existing `destiny2mod_walker:empty`. Helper tests exercise material ranges, duplicate/canceled capture/reload, mob-loot and cleanup suppression, damage validation and bounded persistence, elite profile/no intact wreck fallback, nearby bar cleanup. Integration regressions add real first-hit lethal/repeated die and first-join rank retention.

After the main agent coordinates exclusive use of Gradle and the entity hooks are merged:

```powershell
pwsh -NoProfile -File E:/destiny2mod-template-1.21.10/tools/walker_integration/gradle-local.ps1 compileJava compileGameTestJava
# Run only after compile succeeds, in the same coordinated sequence:
pwsh -NoProfile -File E:/destiny2mod-template-1.21.10/tools/walker_integration/gradle-local.ps1 -PgameTests runWalkerGameTest
```

Both Java compile and runtime GameTest results remain pending until that coordinated run. Static JSON parsing / cached API inspection are not reported as successful compilation or game execution.
