package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarFloatMath;
import com.atlanticpho.destiny2mod.ability.NativeSolarNamedGraph;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Admitted Solar 8485 lifecycle: 142E3C0,1435B90,636F30,1115D30.
 * Source only and unregistered. Scene operations are explicit engine boundaries;
 * a caller must bind actual actors, transforms, queries and component creation. */
final class NativeSolarWork16 {
    static final int INVALID_ACTOR = -1;
    private static final int EMPTY_NAMESPACE = 0x811C9DC5;
    private static final float OFFSET_EPSILON = Float.intBitsToFloat(0x322BCC76);
    private static final float MOTION_EPSILON = Float.intBitsToFloat(0x38D1B717);

    record Frame(float[] quaternion, float[] positionAndScale) {
        Frame {
            if (quaternion.length != 4 || positionAndScale.length != 4)
                throw new IllegalArgumentException("Original float4 frame required");
            quaternion = quaternion.clone(); positionAndScale = positionAndScale.clone();
        }
    }
    record Reference(int directTag, int flags, long hash64) {}
    /** Index selects the sequence owner's bound input table, not a graph channel. */
    record CreationInput(int key, int ownerInputIndex, int originalRowOffset,
                         NativeSolarNamedGraph.Vec4 authoredConstant) {
        CreationInput(int key,int ownerInputIndex,int originalRowOffset) {
            this(key,ownerInputIndex,originalRowOffset,null);
        }
    }
    record Definition(int ownerResource, int workIndex, int originalOffset, int creationKind,
                      Reference resource, int frameSelector, float[] displacement,
                      float[] localQuaternion, float minimumAmplitude, float maximumAmplitude,
                      float minimumScale, float maximumScale,
                      NativeSolarSpawnDistribution.Definition distribution,
                      List<CreationInput> creationInputs,boolean correction65) {
        Definition(int ownerResource,int workIndex,int originalOffset,int creationKind,
                   Reference resource,int frameSelector,float[] displacement,float[] localQuaternion,
                   float minimumAmplitude,float maximumAmplitude,float minimumScale,float maximumScale,
                   NativeSolarSpawnDistribution.Definition distribution,List<CreationInput> creationInputs) {
            // Existing frozen Solar sources prove original source65 == 0.
            this(ownerResource,workIndex,originalOffset,creationKind,resource,frameSelector,
                displacement,localQuaternion,minimumAmplitude,maximumAmplitude,minimumScale,maximumScale,
                distribution,creationInputs,false);
        }
    }
    record Owner(int actor24, int parentActor2c, int selectedActor, int ownershipActor,
                 boolean resourceGate383, boolean queryGround345, boolean propagate3a8,
                 int publication340, int publication341) {}
    record GroundContact(float sourceHeight, float[] sourceNormal) {
        GroundContact { if (sourceNormal.length != 4) throw new IllegalArgumentException(); sourceNormal = sourceNormal.clone(); }
    }
    record GroundQuery(float[] start, float[] end, int queryKind, int requiredMask) {}
    record MotionMessage(float[] linear, float[] angular, float[] limit,
                         int actor30, boolean flag34) {}
    record RelationParent(boolean active, int flags4, int childCount, Object childEntry) {}

    /** Component-specific 8621 payload: fields20/30 and flag12, only when present. */
    interface MotionPayload { void set(float[] vector20, boolean flag12, float[] vector30); }
    interface Prepared {
        void frame(Frame value);
        Frame frame();
        void ownership(int actor);
        void setFlag6c(int mask);
        void relationActor20(int actor);
        int definitionFlags94();
        boolean allowInactive54();
        NativeSolarNamedGraph.CreationContext creation95b99();
        MotionPayload findPayload(int schema8621, int component8646);
    }

    /** Each operation names its actual source boundary; no missing provider default. */
    interface Scene {
        /** CD2DC0, including actual resource resolution and its shared RNG use. */
        Prepared prepare(Reference source, NativeSolarWorkClock.SharedRandom random);
        /** D6A30 weak owner then79B600's actual resource/authority gate. */
        boolean admitsResource(int actor24, Reference source, boolean flag383);
        /** Selected entity C0 quaternion and decoded D0 position/scale. */
        Frame selectedActorFrame(int actor);
        /** CD25F0 ownership is supplied separately from selectedActor and parentActor2c. */
        int originalFrameLimit(Owner owner, int selector);
        /**10F0060 ->459780/E272E0 with the original selector and cap. */
        List<Frame> originalFrames(Owner owner, int selector, int capacity);
        /**10EF890's actual bound sequence input, sampled at creation request time. */
        NativeSolarNamedGraph.Vec4 currentBoundInput(Owner owner, int index);
        /**7FE2D0 ray from position+(0,0,10) to position in original coordinates. */
        GroundContact groundContact(GroundQuery query);
        /**245114 142A89D..142A971: original prepared point+(0,0,epsilon)
         * to point-(0,0,35). Hit replaces XYZ and retains authored scale W;
         * miss retains the current frame. MC must supply actual block/geometry
         * contact; original Havok upper query-filter bits are not guessed. */
        default Frame correction65(Frame actualFrame) {
            throw new IllegalStateException("Actual source65 geometry-contact bridge required");
        }
        /**641D60 consumes the prepared component context and returns actual success. */
        int createActor(Prepared context);
        /** Original27D5134 value; static initializer proof belongs to scope contract. */
        int creatorNamespace27d5134();
        /** DAB10(newActor,source100,parentActor2c,original27D5134). */
        void connectNamespace(int actor, int namespace, int parent, int parentNamespace);
        /**643220 query8AE5 then93F620/2338A0(true), only when that component exists. */
        void enable8ae5IfPresent(int actor);
        /**278370 miss or component+254 == -1 admits the original9449 message. */
        boolean acceptsMotionMessage(int actor);
        /**3BA780/144D550/144D900; allocation failure is a source no-publication branch. */
        void publishMotion9449(int actor, MotionMessage message);
        void publishGround9447(int actor, GroundContact contact);
        /** D69A80 receives owner bytes340 and341; these are not inferred team IDs. */
        void copyPublicationBytes(int actor, int byte340, int byte341);
        /**294BE0 source weak entity identity, including its invalid representation. */
        Object weakEntity(int actor);
        int resolveOriginalWeakEntity(Object actualWeak);
        /**D68B50 enumerates the created entity's actual interface and invokesC3C220 for each owner. */
        void publishOriginalD68b50(int actor,int original340,int original341);

        /**636F30: parent activity/flags and DA640 child count/entry. */
        RelationParent relationParent(int selectedActor);
        int originalEntityFlags4(int actualEntity);
        boolean rejectsInactive79bd20(Prepared context);
        void prepareRelationParent642260(int selectedActor);
        /** D92C0, with prepared.context20 already set to the selected actor. */
        int createRelatedActor(int selectedActor, Prepared context);
        void writeRelationChildEntry(Object entry, int createdActor);
        void linkRelationD9ee0(int parent, int child);
        void linkRelation1456ea0(int parent, int child);
        void activate79a900(int child);
        void activate798f70(int child);
        /** Component allocation root+0, not entity+4: replace bits3/4 from definition94 bits12/13. */
        void writeRelatedFlags(int child, boolean bit3, boolean bit4);
        boolean parent644930(int selectedActor);
        /** DBB40 component enumeration/6D18C0 when parent644930 is true. */
        void publishRelatedComponents(int child);
        /**1454DB0 optional parent interface then6D18C0; missing interface is a no-op. */
        void publishRelatedParentInterface(int selectedActor);
    }

    static final class State {
        Object relatedWeak18;
        Object createdWeak20;
        boolean managed64;
        State(Object originalRelatedWeak18, Object originalCreatedWeak20) {
            relatedWeak18 = originalRelatedWeak18; createdWeak20 = originalCreatedWeak20;
        }
    }

    private final Definition source;
    private final State state;
    private final NativeSolarWorkClock.SharedRandom random;
    private final NativeSolarFloatMath math;
    private final Scene scene;

    NativeSolarWork16(Definition source, State state, NativeSolarWorkClock.SharedRandom random,
                      NativeSolarFloatMath math, Scene scene) {
        this.source = Objects.requireNonNull(source); this.state = Objects.requireNonNull(state);
        this.random = Objects.requireNonNull(random); this.math = Objects.requireNonNull(math);
        this.scene = Objects.requireNonNull(scene);
    }

    /**142FED0 start callback. Original work duration0 and flags18clear prove64false. */
    void start(Owner owner) {
        state.managed64 = false;
        if (owner.selectedActor() == INVALID_ACTOR) return;
        Prepared context = scene.prepare(source.resource(), random);
        if (context == null || !scene.admitsResource(owner.actor24(),source.resource(),owner.resourceGate383())) return;
        context.frame(scene.selectedActorFrame(owner.selectedActor()));
        context.ownership(owner.ownershipActor());
        appendInputs(context,owner);
        if (source.creationKind() == 0) { createRelated(context,owner); return; }
        if (owner.propagate3a8()) context.setFlag6c(0x20);
        int capacity = Math.min(scene.originalFrameLimit(owner,source.frameSelector()),25);
        if (capacity < 0) throw new IllegalArgumentException("Original frame capacity must be a source byte");
        List<Frame> frames = List.copyOf(scene.originalFrames(owner,source.frameSelector(),capacity));
        if (frames.size() > capacity) throw new IllegalArgumentException("Scene exceeded original frame capacity");
        int frameCount=frames.size(), distributionCount=source.distribution()==null ? 1
                : NativeSolarSpawnDistribution.count(source.distribution());
        if(frameCount==0)return;
        distributionCount=Math.min(distributionCount,25/frameCount);
        for (int frameIndex=0;frameIndex<frameCount;frameIndex++) {
            Frame transformed=transform(frames.get(frameIndex));
            if(source.correction65())transformed=Objects.requireNonNull(scene.correction65(transformed));
            GroundContact contact=null;
            if (owner.queryGround345()) {
                float[] position=transformed.positionAndScale();
                contact=scene.groundContact(new GroundQuery(
                        new float[]{position[0],position[1],position[2]+10.0f,0},
                        new float[]{position[0],position[1],position[2],0},0xA8,0x00FFFFFF));
            }
            if (source.distribution()==null) {
                createIndependent(context,owner,scaled(transformed),contact);
            } else {
                var axes=NativeSolarSpawnTransform.axes(transformed.quaternion());
                for (int ordinal=0;ordinal<distributionCount;ordinal++) {
                    float[] direction=NativeSolarSpawnDistribution.direction(source.distribution(),ordinal,
                            axes.forward(),axes.perpendicular(),1.0f,0.0f,random,math);
                    float[] quaternion=NativeSolarSpawnTransform.fromDirection(direction,axes.perpendicular(),math);
                    createIndependent(context,owner,scaled(new Frame(quaternion,transformed.positionAndScale())),contact);
                }
            }
        }
    }

    private void appendInputs(Prepared context,Owner owner) {
        var creation=context.creation95b99();
        if (creation==null) return;
        List<NativeSolarNamedGraph.ExpressionRow> rows=new ArrayList<>();
        for (CreationInput row:source.creationInputs())
            rows.add(new NativeSolarNamedGraph.ExpressionRow(row.key(),
                    () -> row.authoredConstant()!=null ? row.authoredConstant()
                            : scene.currentBoundInput(owner,row.ownerInputIndex())));
        //10E7980 rejects an over-capacity batch before any input is sampled.
        creation.appendAtCreationRequest(rows);
    }

    private Frame transform(Frame original) {
        float[] q=original.quaternion(),p=original.positionAndScale().clone(),v=source.displacement();
        float square=(v[1]*v[1]+v[0]*v[0])+v[2]*v[2];
        if (square>OFFSET_EPSILON) {
            float[] rotated=NativeSolarSpawnTransform.rotate(q,v);
            for (int i=0;i<3;i++) p[i]=rotated[i]+p[i];
        }
        return new Frame(NativeSolarSpawnTransform.compose(q,source.localQuaternion(),math),p);
    }

    private Frame scaled(Frame original) {
        float scale=random.range(source.minimumScale(),source.maximumScale());
        float[] p=original.positionAndScale().clone(); p[3]=scale;
        return new Frame(original.quaternion(),p);
    }

    private void createIndependent(Prepared context,Owner owner,Frame frame,GroundContact contact) {
        context.frame(frame);
        float minimum=source.minimumAmplitude(),maximum=source.maximumAmplitude();
        if (!(maximum>minimum)) { float previous=minimum;minimum=maximum;maximum=previous; }
        float amplitude=random.range(minimum,maximum); //1435D15, even0..0 or7..7.
        float[] linear=NativeSolarSpawnTransform.axes(frame.quaternion()).forward();
        for (int i=0;i<3;i++) linear[i]*=amplitude;
        linear[3]=0.0f;
        //1116060 sourceE0 selector0 copies the actual all-zero E0+10 vector.
        float[] angular=NativeSolarSpawnTransform.rotate(frame.quaternion(),new float[4]);
        MotionPayload motion=context.findPayload(0x80808621,0x80808646);
        if (motion!=null) motion.set(linear.clone(),false,angular.clone());
        int created=scene.createActor(context);
        if (created!=INVALID_ACTOR) {
            if (owner.parentActor2c()!=INVALID_ACTOR)
                scene.connectNamespace(created,EMPTY_NAMESPACE,owner.parentActor2c(),scene.creatorNamespace27d5134());
            scene.enable8ae5IfPresent(created);
            if ((!nearZero(linear)||!nearZero(angular))&&scene.acceptsMotionMessage(created))
                scene.publishMotion9449(created,new MotionMessage(linear.clone(),angular.clone(),
                        new float[]{100,100,100,100},INVALID_ACTOR,false));
            if (contact!=null) scene.publishGround9447(created,contact);
            scene.copyPublicationBytes(created,owner.publication340(),owner.publication341());
        }
        //1115D30 stores a weak result even when this particular creation failed.
        state.createdWeak20=scene.weakEntity(created);
    }

    private void createRelated(Prepared context,Owner owner) {
        int created=NativeSolarRelatedActorFactory.create(scene,context,owner.selectedActor());
        if (created==INVALID_ACTOR) return;
        state.relatedWeak18=scene.weakEntity(created);
    }

    /**1115DD0's64false return and142FF65's source80null branch, for all30. */
    void endOrStop() {}
    void tick(float originalDeltaSeconds) {}

    /** Registered category58 is independent of end10/stop18/destruct28. */
    void categoryOriginal1430040(int actualOwner340,int actualOwner341) {
        int created=scene.resolveOriginalWeakEntity(state.createdWeak20);
        if(created!=INVALID_ACTOR)scene.publishOriginalD68b50(created,actualOwner340&255,actualOwner341&255);
    }

    private static boolean nearZero(float[] vector) {
        for (float value:vector) {
            float nonzero=value==0.0f ? 0.0f : value;
            float negative=0.0f-nonzero,absolute=negative>nonzero ? negative : nonzero;
            if (!(absolute<=MOTION_EPSILON)) return false;
        }
        return true;
    }
}
