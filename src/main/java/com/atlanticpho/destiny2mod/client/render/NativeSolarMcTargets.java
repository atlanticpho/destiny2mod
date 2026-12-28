package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorSelection;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;

/** Explicit MC target/recipient adapter. MC classifications, team and player ordering
 * replace native scene records. These values are not claimed to be original entity
 * type ids, player-pool indices or tag semantics. All identity uses the shared registry. */
final class NativeSolarMcTargets {
    private final NativeSolarActorScene scene;
    private final NativeSolarMcChildScene children;
    private final NativeSolarMcSpatialScene collision;
    private final NativeSolarTargetActorInputs inputs;
    private final NativeSolarWork29Scene.Recipients recipients=new NativeSolarWork29Scene.Recipients();
    private final Map<Integer,Entity> entities=new LinkedHashMap<>();
    private final Map<Integer,NativeSolarActorSelection.Context> contexts=new LinkedHashMap<>();
    private final Consumer<NativeSolarWork29Presentation.Request> localFeedback;

    NativeSolarMcTargets(NativeSolarActorScene actualScene,NativeSolarMcChildScene actualChildren,
            NativeSolarMcSpatialScene actualCollision,Consumer<NativeSolarWork29Presentation.Request> feedback) {
        scene=Objects.requireNonNull(actualScene);children=Objects.requireNonNull(actualChildren);
        collision=Objects.requireNonNull(actualCollision);localFeedback=Objects.requireNonNull(feedback);
        inputs=new NativeSolarTargetActorInputs(scene,children.authority(),this::mcTeamRelation);
        recipients.publishOriginalPlayerPool(java.util.List.of());
        scene.children().onOriginalOwnerRetired(node->{
            if(node.ownsOriginalEntity())retireTarget(node.originalEntity2C());
        });
    }
    NativeSolarTargetActorInputs inputs(){return inputs;}
    NativeSolarWork29Scene.Recipients recipients(){return recipients;}
    NativeSolarActorSelection.Context context(int entity){return Objects.requireNonNull(contexts.get(entity),"MC target context not published");}

    /** The whole owner first publishes the external frame and shared MC collider. */
    void publishMcCollider(int entity,Entity carrier,int collisionLayers) {
        if(scene.originalMcColliderForEntity(entity)!=carrier)throw new IllegalArgumentException("MC collision identity differs");
        if(entities.putIfAbsent(entity,carrier)!=null)throw new IllegalArgumentException("MC target already published");
        int owner=scene.originalEntityMainOwner4C(entity);
        children.authority().storeOriginalQuery(owner,new NativeSolarCreationAuthority.Record(owner,1));
        children.authority().storeOriginalEntityBit32a3680(entity,true);
        bindContext(entity);
        inputs.bindOriginalActor(entity,()->new NativeSolarTargetActorInputs.Actor(mcType(carrier),context(entity),
                scene.actors().require(entity).allocation(),carrier instanceof Player?entity:-1,
                carrier.isSpectator(),-1,null,null));
        bindNamed(entity);
        if(scene.children().findOriginal(entity)==null)inputs.bindMcRequiredTagAdmission(entity,
                ()->carrier instanceof LivingEntity&&carrier.isAlive()&&!carrier.isRemoved()&&!carrier.isSpectator());
        collision.bindOriginalCollider(new NativeSolarMcSpatialScene.Collider(entity,collisionLayers,
                ()->carrier.isRemoved()||!carrier.isAlive(),()->mcType(carrier),carrier::isSpectator,
                ()->carrier==Minecraft.getInstance().player));
        // MC publishes no feedback receiver on nonlocal actors; remote players render
        // their own server-authorized snapshot on their own client.
        if(carrier==Minecraft.getInstance().player)recipients.publishOriginal6f2bb0(entity,
                new NativeSolarWork29Scene.Recipients.Receiver(entity,scene::originalCameraPoint,localFeedback));
        else recipients.publishOriginal6f2bb0(entity,null);
        if(carrier instanceof Player)playersChanged=true;
    }
    /** Virtual owned actors have their authored tags and graph; they are not MC colliders. */
    void publishOwned(NativeSolarChildActors.Node node) {
        int entity=node.originalEntity2C();
        if(contexts.containsKey(entity))return;
        bindContext(entity);
        inputs.bindOriginalActor(entity,()->new NativeSolarTargetActorInputs.Actor(0,context(entity),
                scene.actors().require(entity).allocation(),-1,false,-1,null,null));
        bindNamed(entity);recipients.publishOriginal6f2bb0(entity,null);
    }
    private void bindContext(int entity) {
        var identity=scene.actors().require(entity);
        // The adapter's allocation/token is stable for this MC source entity. It is
        // not a truncation of an MC Entity id or a fabricated original player token.
        var context=new NativeSolarActorSelection.Context(entity,(int)identity.allocation(),identity.allocation(),entity);
        contexts.put(entity,context);inputs.bindOriginalOwnerContext(context,entity);
    }
    private void bindNamed(int entity) {
        for(int key:new int[]{0x520E036D,0x52CD99D5})inputs.bindOriginalNamedLookup(entity,key,()->{
            var owner=scene.children().findOriginal(entity);
            if(owner==null)return null;
            var graph=owner.graphOwner().graph();
            return graph.source().channels().stream().anyMatch(c->c.key()==key)?graph.currentByKey(key):null;
        });
    }
    void retireMcCollider(int entity) {
        collision.retireOriginalCollider(entity);if(entities.remove(entity) instanceof Player)playersChanged=true;
        retireTarget(entity);
    }
    private void retireTarget(int entity){
        inputs.retire(entity,contexts.remove(entity));recipients.retire(entity);
    }
    private boolean playersChanged;
    void publishPlayerRows() {
        if(!playersChanged)return;
        playersChanged=false;
        var rows=new ArrayList<Map.Entry<Integer,Entity>>();
        for(var row:entities.entrySet())if(row.getValue()instanceof Player&&!row.getValue().isRemoved())rows.add(row);
        rows.sort(Comparator.comparing(row->row.getValue().getUUID()));
        var published=new ArrayList<NativeSolarWork29Scene.Recipients.Player>();int index=0;
        for(var row:rows)published.add(new NativeSolarWork29Scene.Recipients.Player(index++,
                scene.originalEntityMainOwner4C(row.getKey()),-1));
        recipients.publishOriginalPlayerPool(published);
    }
    private int mcTeamRelation(int first,int second) {
        Entity a=entities.get(first),b=entities.get(second);
        return first==second||a!=null&&b!=null&&a.isAlliedTo(b)?1:0;
    }
    /** MC policy buckets used consistently by source mask filtering and queue costs.
     * 2=player,3=living target,8=projectile,0=other/virtual; no original type-name claim. */
    static int mcType(Entity entity) {
        return entity instanceof Player?2:entity instanceof LivingEntity?3:entity instanceof Projectile?8:0;
    }
}
