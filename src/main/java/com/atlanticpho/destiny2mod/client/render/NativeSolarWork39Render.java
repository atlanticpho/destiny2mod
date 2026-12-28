package com.atlanticpho.destiny2mod.client.render;

import java.nio.ByteBuffer;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**1FEA80 query preparation and1F0CB0/1EE5D0 owned passes. Unregistered whole-skill consumer. */
final class NativeSolarWork39Render {
    record Collected(int originalType24PoolIndex, NativeSolarWork39Frame.Data frame) {
        Collected {
            if(originalType24PoolIndex<0||originalType24PoolIndex>=NativeSolarOcclusionQueries.EFFECTS)
                throw new IllegalArgumentException("Original E792E0 pool index required");
            Objects.requireNonNull(frame);
        }
    }
    record View(float[] cameraPosition, float[] camera10To40, float[] camera50To80,
                float[] camera680To6B0,float[] camera6C0To6F0,float[] scene40600,
                float camera128,float originalAspect,float originalRotationScale,
                float originalVisibilityThreshold,boolean scene40656,boolean scene3E8FC,
                boolean sceneResource49E8cPresent,int originalCameraFlags120,
                int viewportWidth666,int viewportHeight668,
                Map<String,float[]> originalProviders) {
        View {
            cameraPosition=copy(cameraPosition,4);camera10To40=copy(camera10To40,16);
            camera50To80=copy(camera50To80,16);camera680To6B0=copy(camera680To6B0,16);
            camera6C0To6F0=copy(camera6C0To6F0,16);scene40600=copy(scene40600,3);
            Objects.requireNonNull(originalProviders);
        }
    }
    /** Source3CFFE/3D000/3D002/3D004 gate only the visibility/request loop, not ring polling. */
    record QueryStage(int actualSceneRingCount,int originalQueryWidth,int originalQueryHeight,
                      int sourceCount3Cffe,int sourceCount3D000,int sourceCount3D002,int sourceCount3D004) {
        boolean visitsCollected() { return sourceCount3Cffe>0&&sourceCount3D000>0&&sourceCount3D002>0&&sourceCount3D004>0; }
    }
    private final NativeSolarWork39Parameters parameters;
    private final NativeSolarOcclusionQueries queries;
    private final NativeSolarWork39Visibility visibility;
    private final NativeSolarOriginalMath math;
    private final NativeSolarWork39Pass pass;
    private final NativeSolarWork39.Element[] elements;
    private final int resourceFlags;

    NativeSolarWork39Render(NativeSolarWork39Parameters actualParameters,NativeSolarOcclusionQueries actualQueries,
                           NativeSolarWork39Visibility actualVisibility,NativeSolarOriginalMath actualMath,
                           NativeSolarWork39Pass actualPass) {
        this(actualParameters,actualQueries,actualVisibility,actualMath,actualPass,NativeSolarWork39.elements());
    }
    NativeSolarWork39Render(NativeSolarWork39Parameters actualParameters,NativeSolarOcclusionQueries actualQueries,
                           NativeSolarWork39Visibility actualVisibility,NativeSolarOriginalMath actualMath,
                           NativeSolarWork39Pass actualPass,NativeSolarWork39.Element[] actualElements) {
        this(actualParameters,actualQueries,actualVisibility,actualMath,actualPass,actualElements,15);
    }
    NativeSolarWork39Render(NativeSolarWork39Parameters actualParameters,NativeSolarOcclusionQueries actualQueries,
                           NativeSolarWork39Visibility actualVisibility,NativeSolarOriginalMath actualMath,
                           NativeSolarWork39Pass actualPass,NativeSolarWork39.Element[] actualElements,int resourceFlags) {
        this.resourceFlags=resourceFlags;
        parameters=Objects.requireNonNull(actualParameters);queries=Objects.requireNonNull(actualQueries);
        visibility=Objects.requireNonNull(actualVisibility);math=Objects.requireNonNull(actualMath);
        pass=Objects.requireNonNull(actualPass);
        elements=actualElements.clone();
    }

    /** Call in actual collected48-byte record order; source1FEA80 does not sort this list. */
    void originalQueries1Fea80(QueryStage stage,View view,List<Collected> originalRecords) {
        queries.beginFrame(stage.actualSceneRingCount(),stage.originalQueryWidth(),stage.originalQueryHeight());
        if(!stage.visitsCollected())return;
        for(var item:originalRecords) {
            int index=item.originalType24PoolIndex();var frame=item.frame();
            visibility.update(index,queries.visibilityReceipt(index),view.originalVisibilityThreshold(),
                    view.scene40656(),(resourceFlags&4)!=0,(resourceFlags&8)!=0,math);
            //18EF7F0 constructs Frame through0A4890; its first scalar is scene3D1BC.
            //Use the same actual scene Frame provider, not an elapsed-time/zero substitute.
            float[] main=parameters.main(frame,view.originalProviders(),math);
            var coverage=NativeSolarWork39Query.ownedCoverage(frame.worldPoint(),view.cameraPosition(),
                    view.camera10To40(),view.camera50To80(),view.camera680To6B0(),view.camera6C0To6F0(),
                    view.camera128(),main,view.viewportWidth666(),view.viewportHeight668(),math);
            queries.request(index,coverage.unsignedSamples());
        }
    }

    /**3AA4820=0 is normal/auxiliary;1 is query; other source values emit no owned draw. */
    void originalDraw1Ee5d0(Collected item,View view,int originalPass3Aa4820,int originalContextFlags80,
                            NativeSolarWork39Pass.Inputs inputs) {
        var frame=item.frame();
        //Owned render category=0; scene3D164's category1/2 exclusion cannot match this record.
        if((originalPass3Aa4820!=0&&originalPass3Aa4820!=1)||frame.visibility54()!=0)return;
        // 245048:1EE79A..1EE7C1; current245114:2D47AA..2D47D1
        // in2D45E0: camera+120 masked byFFFFFFFD selects resource+9/+A.
        if(!cameraAdmitted(view.originalCameraFlags120(),resourceFlags))return;
        float[] main=parameters.main(frame,view.originalProviders(),math);
        var point=frame.worldPoint();
        float depth=NativeSolarWork39Placement.ownedDepthScale(point,
                view.camera680To6B0(),view.camera6C0To6F0(),main);
        var placement=new NativeSolarWork39Placement.View(point,view.cameraPosition(),
                view.camera10To40(),view.camera50To80(),view.scene40600(),view.camera128(),
                view.originalAspect(),view.originalRotationScale(),visibility.current(item.originalType24PoolIndex()),
                depth,frame.progress48(),frame.opacity4C(),(originalContextFlags80&8)!=0,view.scene3E8FC());
        if(!NativeSolarWork39Placement.ownedRangeAndForwardAdmitted(placement,main,math))return;
        if(originalPass3Aa4820==1) {
            float radius=NativeSolarWork39Query.ownedDrawRadius(point,view.cameraPosition(),
                    view.camera10To40(),view.camera128(),main,math,depth);
            pass.query(item.originalType24PoolIndex(),radius,point,view.scene3E8FC(),frame,inputs);
            return;
        }
        if((originalContextFlags80&4)!=0) {
            var auxiliary=NativeSolarWork39Placement.auxiliaryElement(placement,main,math,view.sceneResource49E8cPresent());
            if(auxiliary!=null)pass.auxiliary(auxiliary,frame,inputs);
        } else {
            var elementRows=parameters.elements(frame,view.originalProviders(),math);
            for(var element:NativeSolarWork39Placement.normalElements(placement,main,elementRows,math,elements))
                pass.element(item.originalType24PoolIndex(),element,frame,inputs);
        }
    }
    static boolean cameraAdmitted(int cameraFlags,int sourceFlags){return (sourceFlags&((cameraFlags&0xFFFFFFFD)==0?1:2))!=0;}
    private static float[] copy(float[] values,int size) {
        if(values.length!=size)throw new IllegalArgumentException("Original view field shape differs");
        return values.clone();
    }
}
