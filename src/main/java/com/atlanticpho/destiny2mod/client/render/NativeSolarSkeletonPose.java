package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**81DD original range poses,87890 publication and88070 query. Source-only. */
final class NativeSolarSkeletonPose implements NativeSolarSockets.PoseProvider {
    record Range(int first,List<NativeSolarWork33.Pose> poses) {
        Range { poses=List.copyOf(poses); }
    }
    /** Actual234230/879B0 descriptor: three unsigned shorts and flags. */
    record RangeDescription(int index,int first,int count,int flags) {}
    record Attachment(NativeSolarSockets.PoseProvider poses,List<RangeDescription> ranges) {
        Attachment { Objects.requireNonNull(poses);ranges=List.copyOf(ranges); }
    }
    record Definition(int component,List<Range> initialRanges,List<RangeDescription> descriptors879B0,int initialFlagsF0,int initialReferencesF1,
                      int initialA4,int initialA8,int originalFirstRangeCount,int originalFormat8C) {
        Definition { initialRanges=List.copyOf(initialRanges);descriptors879B0=List.copyOf(descriptors879B0); }
    }
    interface Scene {
        NativeSolarWork33.Pose originalAdjustedEntityPose79C230(int entity);
        NativeSolarWork33.Pose originalEntityPose45EDB0(int entity);
        /**8B0A0 mode3 resolves this live original global frame, not an identity. */
        NativeSolarWork33.Pose originalFrame32ACA80();
        /**1648D30/DF760 use actual definition48 and source type, priority2. */
        void registerOriginalPoseUpdate(NativeSolarSkeletonPose owner,boolean enable);
    }
    private static NativeSolarWork33.Pose identity() {
        return new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1);
    }
    private final Definition definition;
    private final int entity2C;
    private final Scene scene;
    private final List<List<NativeSolarWork33.Pose>> ranges=new ArrayList<>();
    private NativeSolarWork33.Pose worldB0,viewD0;
    private NativeSolarSockets.PoseProvider attachment78;
    private int flagsF0,referencesF1,firstA0,offsetA4,validA8;
    NativeSolarSkeletonPose(Definition original,int actualEntity,Scene actualScene) {
        definition=Objects.requireNonNull(original);entity2C=actualEntity;scene=Objects.requireNonNull(actualScene);
        for(Range range:original.initialRanges())ranges.add(new ArrayList<>(range.poses()));
        flagsF0=original.initialFlagsF0()|4;referencesF1=original.initialReferencesF1();
        firstA0=-1;offsetA4=original.initialA4();validA8=original.initialA8();
        //8AA70 writes both32-byte frames explicitly after3449A0 binding.
        worldB0=identity();viewD0=identity();
    }
    /**87890 runs at the actual original callback event; caller ORs scope61 bit1. */
    boolean publishOriginalRootPose() {
        boolean update=(flagsF0&4)!=0 || (byte)referencesF1>0;
        worldB0=Objects.requireNonNull(scene.originalAdjustedEntityPose79C230(entity2C));
        flagsF0=(flagsF0&~12)|(update?8:0);
        return update;
    }
    void invalidateOriginal8A880() {
        flagsF0|=4;
        if((flagsF0&8)==0){scene.registerOriginalPoseUpdate(this,true);flagsF0|=8;}
    }
    void originalReference8AB30(boolean retain) {
        referencesF1=(referencesF1+(retain?1:-1))&255;
        if(retain && (flagsF0&8)==0){scene.registerOriginalPoseUpdate(this,true);flagsF0|=8;}
    }
    /** Source animation/range publication supplies the actual pose and row. */
    void storeOriginalRangePose(int range,int row,NativeSolarWork33.Pose pose) {
        ranges.get(range).set(row,Objects.requireNonNull(pose));
    }
    /** Preserve actual81DD attachment writes as a tuple; no source-ID inference. */
    void storeOriginalAttachment(NativeSolarSockets.PoseProvider provider,int sourceA0,int sourceA4,int sourceA8,
                                 int sourceFlagsF0,NativeSolarWork33.Pose sourceViewD0) {
        attachment78=provider;firstA0=sourceA0;offsetA4=sourceA4;validA8=sourceA8;
        flagsF0=sourceFlagsF0&255;viewD0=Objects.requireNonNull(sourceViewD0);
    }
    /**1649060 validates the actual external range table before retaining the interface. */
    boolean attachOriginal1649060(Attachment external,int selectedPose,boolean compensateBase) {
        validA8=-1;
        if(external!=null) {
            flagsF0=(flagsF0&~2)|(compensateBase?2:0);
            attachment78=external.poses();
            for(int i=0;i<external.ranges().size();i++) {
                var range=external.ranges().get(i);
                if(range.first()>selectedPose || range.first()-1+range.count()<selectedPose)continue;
                validA8=i;firstA0=range.first();offsetA4=selectedPose-range.first();
                var local=originalRanges879B0();
                for(int j=0;j<local.size();j++) {
                    if(compensateBase) {
                        if(local.get(j).count()<1)return clearOriginalAttachment();
                    } else {
                        if(i+j>=external.ranges().size())throw new IllegalStateException("Original attachment descriptor output was not initialized");
                        if(local.get(j).count()!=external.ranges().get(i+j).count())return clearOriginalAttachment();
                    }
                }
                return true;
            }
        }
        return clearOriginalAttachment();
    }
    private boolean clearOriginalAttachment() {
        flagsF0&=~2;attachment78=null;firstA0=offsetA4=validA8=-1;return false;
    }
    /**879B0 interleaves stored30 ranges and40 descriptor rows; preserve both. */
    List<RangeDescription> originalRanges879B0() {
        return definition.descriptors879B0();
    }
    @Override public boolean admitsOriginal(NativeSolarSockets.PoseRequirement requirement) {
        return requirement.count()>=0 && requirement.count()<=definition.originalFirstRangeCount()
                && ((requirement.flags()&1)==0 || requirement.format()==definition.originalFormat8C());
    }
    @Override public NativeSolarWork33.Pose readOriginalPose(int selector,int mode,boolean alternateF427A0) {
        if(alternateF427A0)throw new IllegalStateException("F427A0 requires its separate89EF0 source consumer");
        if((mode&1)==0)return world(selector,mode);
        if(attachment78!=null && validA8!=-1) {
            if((flagsF0&2)==0)return attachment78.readOriginalPose(selector+offsetA4+firstA0,mode,false);
            NativeSolarWork33.Pose base=local(0);
            NativeSolarWork33.Pose external=attachment78.readOriginalPose(offsetA4+firstA0,mode,false);
            return NativeSolarSocketMath.correctedSelected(base,external,local(selector));
        }
        return (flagsF0&1)!=0?world(selector,mode):identity();
    }
    private NativeSolarWork33.Pose world(int selector,int mode) {
        NativeSolarWork33.Pose root;
        if((mode&1)!=0)root=(mode&2)!=0?scene.originalFrame32ACA80():viewD0;
        else root=(mode&8)!=0?scene.originalEntityPose45EDB0(entity2C):worldB0;
        return NativeSolarSocketMath.compose(Objects.requireNonNull(root),local(selector));
    }
    /**8A900/87AF0 leave output untouched on range miss; do not invent a pose. */
    private NativeSolarWork33.Pose local(int selector) {
        for(int i=0;i<definition.initialRanges().size();i++) {
            int offset=selector-definition.initialRanges().get(i).first();
            if(offset>=0 && offset<ranges.get(i).size())return ranges.get(i).get(offset);
        }
        throw new IllegalStateException("Original skeleton selector did not initialize a pose");
    }
}
