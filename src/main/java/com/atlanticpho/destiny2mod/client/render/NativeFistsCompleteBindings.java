package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.client.NativeSkillClientClock;
import com.atlanticpho.destiny2mod.network.GuardianActionIdentity;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** Concrete source catalog -> per-allocation getter/cells/expression -> actual
 * CPU/material/display readers. No global table of neutral channel values. */
final class NativeFistsCompleteBindings implements NativeFistsWholeOwner.Bindings {
    private static final java.util.HexFormat HEX=java.util.HexFormat.of().withUpperCase();
    private static final Map<Integer, Integer> GRAPHS = Map.ofEntries(Map.entry(0x80C310AB, 0x80C3D866),
        Map.entry(0x80C333BE, 0x80C3B953), Map.entry(0x80C333C2, 0x80C3B013), Map.entry(0x80C36ABE, 0x80C3211A),
        Map.entry(0x80C3C9C8, 0x80C3B4A9), Map.entry(0x80C34555, 0x80C3B956), Map.entry(0x80C34F00, 0x80C3B9B1),
        Map.entry(0x80C2EB2D, 0x80C3A50E), Map.entry(0x80C3A128, 0x80A5BA88), Map.entry(0x80C3A390, 0x80A5B63A),
        Map.entry(0x80C333EB,0x80C3D89B),Map.entry(0x80C333F1,0x80C3D8B0),Map.entry(0x80C34559,0x80C3D8A3));
    private final NativeSolarGrenadeFactory.Resources resources;
    private final NativeSolarSourceInputs.OriginalLength originalLength;
    private final Map<NativeFistsWholeOwner.Allocation, Entry> allocations = new LinkedHashMap<>();
    private final Map<NativeFistsVisualChannels.Context, Entry> contexts = new IdentityHashMap<>();
    private final Map<Integer, NativeFistsAllocationLifetime.Definition> timers;
    private final class Entry {
        final NativeFistsWholeOwner paid;
        final NativeFistsWholeOwner.Allocation allocation;
        final NativeFistsVisualInputCells cells;
        final NativeFistsVisualSourcePrograms programs;
        final NativeFistsAllocationLifetime lifetime;
        final NativeFistsSurfaceLocalChannels local;
        NativeFistsVisualChannels.Context creator;
        NativeFistsVisualChannels.Context context;
        boolean tagQueried;
        final List<ActualModelSocket> actualModelSockets = new ArrayList<>();
        long entityFrameIndex = Long.MIN_VALUE;
        NativeFistsBodyMaterialInputs.Frame entityFrame;
        final net.minecraft.world.level.Level actorLevel;
        long actualFrame = Long.MIN_VALUE;
        double previousOrdinal = Double.NaN;
        float frameDelta;
        boolean providerLinked=true;
        long work3Queries,work3Misses;
        String lastWork3Target="none";
        Entry(NativeFistsWholeOwner owner, NativeFistsWholeOwner.Allocation actual, String name) {
            paid = owner;
            allocation = actual;
            actorLevel = actual.controlledActor().level();
            cells = new NativeFistsVisualInputCells(name, key(actual.wrapper()), NativeFistsVisualSourceCatalog.getterLayouts());
            local = actual.wrapper() == 0x80D8DB84 ? new NativeFistsSurfaceLocalChannels(name) : null;
            lifetime = timers.containsKey(actual.wrapper()) ? new NativeFistsAllocationLifetime(timers.get(actual.wrapper()),
                actual.actualBirthOrdinal()) : null;
            programs = new NativeFistsVisualSourcePrograms(resources.math(), ignored -> {
                updateDelta();
                return frameDelta;
            });
        }
        float[] entityValue(NativeFistsVisualChannels.Context context, String key) {
            var target = allocation.controlledActor();
            if (target.isRemoved() || target.level() != actorLevel)return null;
            // The accepted launch/landing authority is ahead of the client's
            // interpolated contact flag. Use it only for that same slam action.
            if(key.equals("6A68789F")&&target==paid.paid.owner){
                var airborne=paid.slamAirborne.actualAirborne(com.atlanticpho.destiny2mod.client.GuardianActionClient.actionInstance(target));
                if(airborne!=null){float value=airborne?1:0;return new float[]{value,value,value,value};}
            }
            if (entityFrameIndex != context.actualFrame()) {
                entityFrame = paid.bodyInputs.sample(paid.paid.space(), partial(), paid.paid.owner.getUUID(), target, originalLength);
                entityFrameIndex = context.actualFrame();
            }
            if (entityFrame != null) {
                var value = entityFrame.providers().get(key);
                if (value != null)return value.clone();
            }
            var mc = Minecraft.getInstance();
            if (mc.level != actorLevel || mc.player == null)return null;
            if (key.equals("8A4DE2D7")) {
                float value = target.getUUID().equals(mc.player.getUUID()) ? 1f : 0f;
                return new float[]{value, value, value, value};
            }
            return key.equals("E729F6E8") ? NativeFistsFactionRelationship.sample(target, mc.player).vector() : null;
        }
        void updateDelta() {
            long nowFrame = GuardianPoseSockets.frame();
            if (actualFrame == nowFrame)return;
            double now = ordinal();
            frameDelta = Double.isNaN(previousOrdinal) ? 0f :(float)Math.max(0,(now - previousOrdinal) / 20.0);
            previousOrdinal = now;
            actualFrame = nowFrame;
        }
    }

    NativeFistsCompleteBindings(NativeSolarGrenadeFactory.Resources actualResources) throws IOException {
        resources = Objects.requireNonNull(actualResources);
        originalLength =(x, y, z) -> NativeFistsWholeParticleInputs.sourceLength(resources.math(), x, y,
            z);
        // The resource-generation installer has already installed source catalogs and Work3.
        timers=NativeFistsVisualSourceCatalog.lifetimeDefinitions();
    }

    void actualWorldFrame(float partial) {
        NativeFistsPlayerParentChannels.actualWorldFrame(partial, resources.math(), originalLength);
    }

    @Override
    public NativeFistsVisualChannels.Context context(NativeFistsWholeOwner paid, NativeFistsWholeOwner.Allocation actual,
        NativeFistsVisualChannels.Context creatorNamespace, Map<String, float[]> appendedCreation) {
        if (allocations.containsKey(actual))throw new IllegalStateException("One actual source context per allocation");
        actualWorldFrame(partial());
        String name = "actual_Fists:" + paid.paid.owner.getUUID() + ":" + paid.paid.identity().cast() + "/allocation:"
            + actual.id() + "/wrapper:" + key(actual.wrapper());
        Entry entry = new Entry(paid, actual, name);
        entry.creator=creatorNamespace;
        NativeFistsVisualChannels.Context actualNamespace;
        // Work29 changes the controlled target. Its actual player namespace is
        // that target's own30362 context; a mob cannot inherit the caster's.
        if (actual.actualContactTarget() || actual.actualParent() == null) {
            actualNamespace = actual.controlledActor() instanceof AbstractClientPlayer player ? NativeFistsPlayerParentChannels.actualPlayerContext(player)
                : null;
        } else actualNamespace = creatorNamespace;
        int graph = NativeFistsSurfaceSources.ownsWrapper(actual.wrapper()) ? NativeFistsSurfaceSources.graph(actual.wrapper())
            : GRAPHS.getOrDefault(actual.wrapper(), 0);
        if (graph == 0 && !hasEmptySourceGraph(actual.wrapper()) && !NativeFistsSurfaceSources.ownsWrapper(actual.wrapper()))
            throw new IllegalArgumentException("Unclosed actual Fists wrapper graph");
        // A12C has no source graph component. This is a verified empty graph
        // domain, not an alternate caster graph or arbitrary channel defaults.
        var source = graph == 0 ? EMPTY_GRAPH : NativeFistsVisualSourceCatalog.preparedGraph(graph);
        entry.context = new NativeFistsVisualChannels.Context(name, graph, source, actualNamespace,
            appendedCreation,(context, key) -> {
            // Model-linked source components have their own MC phase/state
            // publisher. Their state and screen envelope never borrow the
            // root's energy or state simply because the controlled actor matches.
            var modelValue=paid.mcModelInput(actual,key,partial());
            if(modelValue!=null)return modelValue;
            if (entry.local != null) {
                var stored = entry.local.value(key);
                if (stored != null)return stored;
            }
            if (actual.independentFrame() != null) {
                if (key.equals("A7A7FE43")) {
                    float[] position = actual.independentFrame().positionAndScale().clone();
                    position[3] = 1f;
                    return position;
                }
                if (key.equals("98553192"))return NativeSolarSpawnTransform.rotate(actual.independentFrame().quaternion(),
                    new float[] {
                    1, 0, 0, 0
                });
                if (key.equals("D3583E54")) {
                    float value = NativeFistsBodyMaterialInputs.originalActorUniqueId(Math.toIntExact(actual.id()));
                    return new float[] {
                        value, value, value, value
                    };
                }
            }
            if (key.equals("5033FF29") &&(paid.actualPaidEnded() || paid.actualHardStopped()))return new float[4];
            // A removed contact actor does not erase its still-live FX allocation.
            // Serialized cells and allocation clocks keep their own lifetime;
            // only entity quantities require a live entity in the original level.
            var cell = entry.cells.read(context.actualGraphResource(), key);
            if (cell != null)return cell;
            var entity = entry.entityValue(context, key);
            return entity != null ? entity : remaining(entry, context, key);
        }, entry.programs);
        allocations.put(actual, entry);
        contexts.put(entry.context, entry);
        refreshRelatedDomains(paid,entry);
        return entry.context;
    }

    private static boolean hasEmptySourceGraph(int wrapper){
        return wrapper==0x80C3A12C||wrapper==0x80C333C6;
    }

    /** MC counterpart of the source related-actor namespace: live allocations
     * for this paid episode and the same controlled actor, in actual creation
     * order. The ordinary player quantity provider precedes added FX; contact
     * targets therefore never inherit the caster's unrelated quantities. */
    private void refreshRelatedDomains(NativeFistsWholeOwner owner){refreshRelatedDomains(owner,null);}
    private void refreshRelatedDomains(NativeFistsWholeOwner owner,Entry added){
        var owned=allocations.values().stream().filter(e->e.paid==owner&&(added==null||
            e.allocation.controlledActor()==added.allocation.controlledActor())).toList();
        for(var entry:owned){
            if(added!=null&&entry!=added){
                if(entry.providerLinked)entry.context.appendRelatedProvider(added.context);
                continue;
            }
            var related=new ArrayList<NativeFistsVisualChannels.Context>();
            if(entry.providerLinked){
                if(entry.allocation.controlledActor() instanceof AbstractClientPlayer player)
                    related.add(NativeFistsPlayerParentChannels.actualPlayerContext(player));
                for(var candidate:owned)if(candidate!=entry&&candidate.providerLinked
                        &&candidate.allocation.controlledActor()==entry.allocation.controlledActor())
                    related.add(candidate.context);
            }
            var creator=contexts.get(entry.creator);
            var parents=entry.providerLinked&&creator!=null&&creator.providerLinked
                ?List.of(creator.context):List.<NativeFistsVisualChannels.Context>of();
            entry.context.replaceOriginalImportDomains(List.of(
                new NativeFistsVisualChannels.OriginalImportDomain("811C9DC5",related,
                    entry.context.originalImportedEngineKeys("811C9DC5"),
                    "MC same-controlled-actor paid FX relation; exact source namespaces and creation order; native business hierarchy uncaptured"),
                new NativeFistsVisualChannels.OriginalImportDomain("5F6317D5",parents,
                    entry.context.originalImportedEngineKeys("5F6317D5"),
                    "actual MC creator allocation; source Work16/29 creation namespace 5F6317D5")));
        }
    }

    private void synchronizeAllocationLinks(NativeFistsWholeOwner owner){
        boolean changed=false;
        for(var entry:allocations.values())if(entry.paid==owner&&entry.providerLinked
                &&owner.mcAllocationRetired(entry.allocation)){entry.providerLinked=false;changed=true;}
        if(changed)refreshRelatedDomains(owner);
    }

    private float[] remaining(Entry entry, NativeFistsVisualChannels.Context context, String key) {
        if (key.equals("C1723B76") && context.actualGraphResource() == 0x80C3D866)return entry.paid.slamAirborne.vector(partial());
        if (key.equals("414428AF")) {
            if (entry.lifetime == null)return null;
            return entry.lifetime.remaining(context, ordinal());
        }
        if (key.equals("8B399753") && context.actualGraphResource() == 0x80C3D866)return entry.paid.abilityState.vector();
        // The root A59E getter is an explicit MOD episode-state counterpart.
        // Model A59E getters were handled by their own component above.
        if (key.equals("1161C1AC") && context.actualGraphResource() == 0x80C3D866)
            return entry.paid.abilityState.vector();
        // Unsupported MC optional publishers (including D1/706) remain at
        // their exact source initial storage after this actual MOD domain
        // misses. This selects no extra MC feature; it is not native absence.
        return null;
    }

    @Override
    public void actualFactsChanged(NativeFistsWholeOwner owner) {
        // A real terminal fact may arrive before this frame's owner advance.
        // Clear each actual published cache even when it is the preceding
        // frame; do not beginFrame, advance a Work, RNG or lifetime here.
        for (var entry : allocations.values())if (entry.paid == owner)entry.context.invalidateOriginalPublication(entry.context.actualFrame());
    }

    @Override
    public void prepareCameraChannels(NativeFistsWholeOwner owner) {
        actualWorldFrame(partial());
        synchronizeAllocationLinks(owner);
        long frame = GuardianPoseSockets.frame();
        // Linked insertion order is the real creator-parent order. No source
        // Work, RNG, lifetime clock or phase is advanced by a camera read.
        owner.rootContext.beginFrame(frame);
        for (var entry : allocations.values())if (entry.paid == owner) {
            entry.updateDelta();
            entry.context.beginFrame(frame);
        }
    }

    @Override
    public NativeSolarSequenceOwner.Callbacks originalInputWrite2(NativeFistsWholeOwner.Phase phase,
        NativeThermiteSourceTimeline.Work work, NativeSolarWorkClock.State clock) {
        var entry = Objects.requireNonNull(allocations.get(phase.allocation));
        if (entry.local == null)throw new IllegalArgumentException("No actual source Work2 local channel in this allocation");
        return entry.local.callbacks(phase.sequence(), work, entry.context);
    }

    @Override
    public NativeSolarDynamicParticles.OriginalTags originalTopRootTags(NativeFistsWholeOwner.Phase actual) {
        return Objects.requireNonNull(actual.conditionStorage,
            "Actual source sequence top-root storage required");
    }


    @Override
    public NativeSolarSequenceOwner.Callbacks originalInputWrite3(NativeFistsWholeOwner.Phase phase,
        NativeThermiteSourceTimeline.Work work, NativeSolarWorkClock.State clock) {
        var source = Objects.requireNonNull(allocations.get(phase.allocation));
        return NativeFistsVisualOriginalWork3.callbacks(phase.sequence(), work, originalName -> {
            synchronizeAllocationLinks(phase.owner());
            source.work3Queries++;
            for(var candidate:allocations.values())if(candidate.paid==phase.owner()&&candidate.providerLinked
                    &&candidate.allocation.controlledActor()==phase.actualControlledSourceActor()
                    &&candidate.cells.hasOriginalName(originalName)){
                source.lastWork3Target=candidate.context.actualAllocationContext()+":"+originalName;
                return new NativeFistsVisualOriginalWork3.Target(candidate.context,candidate.cells);
            }
            source.work3Misses++;source.lastWork3Target="actual_MC_named_setter_domain_miss:"+originalName;
            return null;
        },
            () -> {
            var distinct = Collections.newSetFromMap(new IdentityHashMap<NativeFistsVisualChannels.Context,
                Boolean>());
            for (var entry : allocations.values())if (entry.paid == phase.owner() && distinct.add(entry.context))entry.context.invalidateOriginalPublication(GuardianPoseSockets.frame());
        });
    }

    @Override
    public NativeSolarRoutes.Socket namedSocket(NativeFistsWholeOwner.Phase phase, int name, int selector) {
        if (selector != 0)throw new IllegalArgumentException("No original Fists route kind3 in all38 sequences: "
            + selector);
        var entry = Objects.requireNonNull(allocations.get(phase.allocation),
            "Actual source socket allocation required");
        var socket = new ActualModelSocket(phase, name);
        entry.actualModelSockets.add(socket);
        return socket;
    }

    /** Closed actual MC model domain: all30 allocated Fists wrappers have no
     *819C/81DD component. Only the selected actual player body has the explicit
     *CBF bridge. Work5 adds materials,14 HUD,18/19 equipment requests and61 item
     *suppression; none registers a different819C model on this actual actor.
     *Unknown other-mod models stay unresolved instead of being called a miss. */
    private static boolean actualMcModelDomainKnown(net.minecraft.world.entity.LivingEntity actor) {
        if (actor instanceof AbstractClientPlayer)return true;
        var type = net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(actor.getType());
        if (type.getNamespace().equals("minecraft"))return true;
        if (actor instanceof com.atlanticpho.destiny2mod.enemy.fallen.FallenInfantryEntity infantry) {
            var species = com.atlanticpho.destiny2mod.enemy.fallen.FallenRegistry.SPECIES.get(infantry.species());
            var variant = infantry.variant();
            return species != null && actor.getType() == species.get() && variant != null && variant.species().equals(infantry.species())
                && com.atlanticpho.destiny2mod.enemy.fallen.FallenVariant.ALL.get(variant.id()) == variant;
        }
        return actor.getClass() == com.atlanticpho.destiny2mod.enemy.walker.FallenWalkerEntity.class && actor.getType() == com.atlanticpho.destiny2mod.enemy.EnemyEntities.FALLEN_WALKER.get();
    }

    private static GuardianPoseSockets.Socket actualBodyRole(int originalPose) {
        // Exact ABDE FNV1 bone names. MC has no separate clavicle bones;
        // source b_l_clav/b_r_clav use each actually posed shoulder pivot,
        // including the real arm projection in first person.
        return switch (originalPose) {
            case 9 -> GuardianPoseSockets.Socket.LEFT_FOOT;
            case 10 -> GuardianPoseSockets.Socket.RIGHT_FOOT;
            case 11 -> GuardianPoseSockets.Socket.CHEST;
            case 12 -> GuardianPoseSockets.Socket.LEFT_SHOULDER;
            case 14 -> GuardianPoseSockets.Socket.RIGHT_SHOULDER;
            case 18 -> GuardianPoseSockets.Socket.HEAD;
            case 21 -> GuardianPoseSockets.Socket.LEFT_HAND;
            case 22 -> GuardianPoseSockets.Socket.RIGHT_HAND;
            default -> throw new IllegalStateException("Actual source bone-role reader unresolved: " + originalPose);
        };
    }

    private final class ActualModelSocket implements NativeSolarRoutes.Socket {
        final NativeFistsWholeOwner.Phase phase;
        final int name;
        final net.minecraft.world.entity.LivingEntity actor;
        final AbstractClientPlayer player;
        final List<NativeSolarSockets.Row> rows;
        final boolean originalModelPresent;
        int samples, lastFound;
        long lastSampleFrame = - 1;
        boolean lastZeroPoseWritten;
        ActualModelSocket(NativeFistsWholeOwner.Phase actual, int originalName) {
            phase = actual;
            name = originalName;
            actor = actual.actualControlledSourceActor();
            if (!GRAPHS.containsKey(actual.allocation.wrapper()) && !hasEmptySourceGraph(actual.allocation.wrapper()) && !NativeFistsSurfaceSources.ownsWrapper(actual.allocation.wrapper()))
                throw new IllegalStateException("Unclosed actual source wrapper model domain " + key(actual.allocation.wrapper()));
            if (!actualMcModelDomainKnown(actor))throw new IllegalStateException("Actual other-mod model socket domain unresolved: "
                + actor.getUUID() + "/" + key(name));
            // An independent FX entity has its own source frame and no819C;
            // its related controlled player is never borrowed as its model.
            player = actual.allocation.independentFrame() == null && actor instanceof AbstractClientPlayer p ? p
                : null;
            originalModelPresent = player != null;
            rows = originalModelPresent ? NativeSolarSocketSources.require(0x80C3ACBF).rows().stream().filter(row -> row.name28() == name).toList()
                : List.of();
            for (var row : rows) {
                if (row.condition20() != 0)throw new IllegalStateException("Actual source model condition reader unresolved: "
                    + key(name));
                actualBodyRole(row.poseSelector24());
            }
        }
        public boolean componentPresent() {
            var level = Minecraft.getInstance().level;
            return level != null && actor.level() == level && !actor.isRemoved() && level.getEntity(actor.getId()) == actor;
        }
        // Original current9FD380/1642150 miss writes a real entity descriptor
        // and a pose despite found0. A descriptor is not a successful match.
        public boolean descriptorPresent() {
            return true;
        }
        private GuardianPoseSockets.View actualView() {
            return player == Minecraft.getInstance().getCameraEntity() && Minecraft.getInstance().options.getCameraType().isFirstPerson()
                ? GuardianPoseSockets.View.FIRST_PERSON : GuardianPoseSockets.View.THIRD_PERSON;
        }
        private boolean actualDraw(GuardianPoseSockets.View view, NativeSolarSockets.Row row) {
            var role = actualBodyRole(row.poseSelector24());
            return GuardianPoseSockets.current(player, view, role).isPresent() && NativeSolarMcSockets.matchesCurrentDraw(player,
                view, role);
        }
        public boolean availableForMcRefresh() {
            if (!componentPresent())return false;
            if (rows.isEmpty())return true;
            // Proven original/MC-domain miss, not a missing posed draw.
            var view = actualView();
            return rows.stream().allMatch(row -> actualDraw(view, row));
        }
        public NativeSolarRoutes.SocketSample sample(int capacity, int mode) {
            if (capacity<0)throw new IllegalArgumentException("Negative original socket capacity");
            if (!componentPresent())return new NativeSolarRoutes.SocketSample(List.of(), null);
            if (rows.isEmpty()) {
                // current1642150 -> actual entity pose current1642300, found0.
                // NativeSolarRoutes clears bit0 for every unfilled row: this
                // never manufactures a positive socket or forces a birth.
                var zero = phase.actualSelectedActorFrame();
                samples++;
                lastSampleFrame = GuardianPoseSockets.frame();
                lastFound = 0;
                lastZeroPoseWritten = true;
                return new NativeSolarRoutes.SocketSample(List.of(), zero);
            }
            var view = actualView();
            if (!rows.stream().allMatch(row -> actualDraw(view, row)))return new NativeSolarRoutes.SocketSample(List.of(),
                null);
            var found = new ArrayList<NativeSolarWork33.Pose>();
            for (var row : rows) {
                if (found.size() >= capacity)break;
                var actual = NativeSolarMcSockets.phaseHandPoseSnapshot(player, view, actualBodyRole(row.poseSelector24()),
                    phase.space()).orElseThrow();
                if (actual.cacheFrame() != GuardianPoseSockets.frame())throw new IllegalStateException("Source socket must read the actual current posed draw");
                found.add(NativeSolarSocketMath.compose(actual.pose(), row.local()));
            }
            samples++;
            lastSampleFrame = GuardianPoseSockets.frame();
            lastFound = found.size();
            lastZeroPoseWritten = false;
            return new NativeSolarRoutes.SocketSample(found, null);
        }
        Map<String, Object> snapshot() {
            var out = new LinkedHashMap<String, Object>();
            out.put("source_sequence", key(phase.sequence()));
            out.put("actual_allocation", phase.allocation.id());
            out.put("source_wrapper", key(phase.allocation.wrapper()));
            out.put("actual_source_actor_uuid", actor.getUUID().toString());
            out.put("source_name", key(name));
            out.put("actual_registered_type", net.minecraft.core.registries.BuiltInRegistries.ENTITY_TYPE.getKey(actor.getType()).toString());
            out.put("actual_domain_model_components", originalModelPresent ? List.of("80C3ACBF") : List.of());
            out.put("source_matching_rows", rows.stream().map(row -> Map.of("offset", row.sourceOffset(),
                "condition", row.condition20(), "pose", row.poseSelector24())).toList());
            out.put("original_found_zero_branch", rows.isEmpty());
            out.put("actual_samples", samples);
            out.put("last_sample_frame", lastSampleFrame);
            out.put("last_found_count", lastFound);
            out.put("last_zero_count_entity_pose_written", lastZeroPoseWritten);
            out.put("missing_current_draw_is_native_query_miss", false);
            out.put("MC_model_domain_adapter", true);
            out.put("native_live_all_model_registration_captured", false);
            return Map.copyOf(out);
        }
    }

    @Override
    public NativeFistsActionTagPredicates.ActualTags actualTags(NativeFistsWholeOwner.Phase phase) {
        var actual = NativeFistsActorTagStorage.resolve(phase.actualControlledSourceActor());
        var entry = allocations.get(phase.allocation);
        if(entry!=null)entry.tagQueried=true;
        return actual;
    }

    @Override
    public void frame(NativeFistsWholeOwner owner) {
        actualWorldFrame(partial());
        synchronizeAllocationLinks(owner);
        double now = ordinal();
        if (owner.actualPaidEnded() || owner.actualHardStopped()) {
            for (var entry : allocations.values())if (entry.paid == owner)entry.context.invalidateOriginalPublication(GuardianPoseSockets.frame());
        }
        for (var entry : List.copyOf(allocations.values()))if (entry.paid == owner) {
            entry.updateDelta();
            if (entry.lifetime != null) {
                entry.lifetime.frame(entry.context, now);
                if (entry.lifetime.expired())owner.expireActualAllocation(entry.allocation,
                    "original_B11F_timer_reached_zero");
            }
        }
    }

    @Override
    public void retire(NativeFistsWholeOwner owner) {
        for(var entry:allocations.values())if(entry.paid==owner)entry.providerLinked=false;
        refreshRelatedDomains(owner);
        for (var entry : List.copyOf(allocations.values()))if (entry.paid == owner) {
            entry.programs.retireActualContext(entry.context);
            contexts.remove(entry.context);
            allocations.remove(entry.allocation);
        }
        // Ordinary player30362 history belongs to the real player/world,
        // not to a paid episode, and remains live across casts.
    }

    @Override
    public Map<String, Object> snapshot(NativeFistsWholeOwner owner) {
        var out = new ArrayList<Map<String, Object>>();
        for (var entry : allocations.values())if (entry.paid == owner)out.add(Map.of("allocation", entry.allocation.id(),
                    "source_cells", entry.cells.snapshot(), "actual_actor_tag_query", entry.tagQueried,
            "actual_model_socket_queries", entry.actualModelSockets.stream().map(ActualModelSocket::snapshot).toList(),
            "lifetime", entry.lifetime == null ? Map.of("actual_B11F_component_present", false) : entry.lifetime.snapshot(),
            "context", entry.context.snapshot(),"MC_provider_linked",entry.providerLinked,
            "controlled_actor",Map.of("id",entry.allocation.controlledActor().getId(),
                "removed",entry.allocation.controlledActor().isRemoved(),"same_level",entry.allocation.controlledActor().level()==entry.actorLevel),
            "actual_named_Work3",Map.of("queries",entry.work3Queries,"misses",entry.work3Misses,"last_target",entry.lastWork3Target)));
        return Map.of("actual_allocations", out, "unknown_native_namespace_is_zero", false,
            "MC_related_actor_namespace_adapter",true,"unsupported_MC_optional_publishers","exact authored unbound storage; no extra MOD feature",
            "MC_root_1161C1AC","actual admitted root paid-episode state; model states are independent",
            "native_business_hierarchy_recreated",false);
    }

    private static final NativeFistsVisualChannels.Graph EMPTY_GRAPH=new NativeFistsVisualChannels.Graph(emptyGraph());
    private static JsonObject emptyGraph() {
        var graph = new JsonObject();
        graph.addProperty("component", "00000000");
        graph.add("channels", new JsonObject());
        var tables = new JsonObject();
        tables.add("parent", new JsonArray());
        graph.add("namespace_tables", tables);
        var range = new JsonArray();
        range.add(- 1);
        range.add(- 1);
        graph.add("optional_import_range", range);
        return graph;
    }

    private static double ordinal() {
        return NativeSkillClientClock.eventOrdinal(partial());
    }

    private static float partial() {
        return Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(false);
    }

    private static String key(int value) {
        return HEX.toHexDigits(value);
    }
}
