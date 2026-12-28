package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.ability.NativeSolarActorState;
import java.util.Objects;

/**644ED0/79C230 entity pose provider used by actual C3A559:9AA9. Unregistered. */
final class NativeSolarEntityPose implements NativeSolarSockets.PoseProvider {
    record Adjustment(float[] rotation20,float[] translation50,float[] rotation60,int flags98) {
        Adjustment {
            rotation20=copy(rotation20);translation50=copy(translation50);rotation60=copy(rotation60);
        }
        @Override public float[] rotation20(){return rotation20.clone();}
        @Override public float[] translation50(){return translation50.clone();}
        @Override public float[] rotation60(){return rotation60.clone();}
    }
    interface Scene {
        NativeSolarWork33.Pose originalC0D0(int actualEntity);
        /**799AE0(entity,false), reached only when original entity4 bit21 is set. */
        Adjustment originalAdjustment(int actualEntity);
    }
    private final NativeSolarActorState.Registry actors;
    private final int entity;
    private final Scene scene;
    NativeSolarEntityPose(NativeSolarActorState.Registry actors,int actualEntity,Scene actualScene) {
        this.actors=Objects.requireNonNull(actors);entity=actualEntity;scene=Objects.requireNonNull(actualScene);
    }
    @Override public boolean admitsOriginal(NativeSolarSockets.PoseRequirement requirement) {
        return Integer.compareUnsigned(requirement.count(),1)<=0
                && ((requirement.flags()&1)==0 || requirement.format()==-1);
    }
    @Override public NativeSolarWork33.Pose readOriginalPose(int selector,int mode,boolean alternateF427A0) {
        //Both native978E queries ignore selector/mode. Alternate644F40 explicitly
        //writes identity; main644ED0 dispatches79C230 through the live actor.
        if(alternateF427A0)return new NativeSolarWork33.Pose(0,0,0,1, 0,0,0,1);
        if((actors.require(entity).flags4()&1)!=0)
            throw new IllegalStateException("644ED0 reached an unpublished original entity");
        return adjusted(actors,entity,scene);
    }
    static NativeSolarWork33.Pose adjusted(NativeSolarActorState.Registry actors,int entity,Scene scene) {
        NativeSolarWork33.Pose original=Objects.requireNonNull(scene.originalC0D0(entity));
        float[] q=original.rotation(),p=original.positionScale();float scale=p[3];p[3]=1.0f;
        if((actors.require(entity).flags4()&(1<<21))!=0) {
            Adjustment adjustment=Objects.requireNonNull(scene.originalAdjustment(entity));
            if((adjustment.flags98()&2)!=0) {
                float[] translated=NativeSolarSpawnTransform.rotate(adjustment.rotation20,adjustment.translation50());
                for(int i=0;i<4;i++)p[i]+=translated[i];
            }
            if((adjustment.flags98()&4)!=0) {
                float[] change=NativeSolarSpawnTransform.composeUnnormalized(adjustment.rotation20,adjustment.rotation60());
                q=NativeSolarSpawnTransform.composeUnnormalized(change,q);
            }
        }
        //79C436 reloads the entity scale after reading the adjustment.
        p[3]=scale;
        return new NativeSolarWork33.Pose(q,p);
    }
    private static float[] copy(float[] a) {
        if(a.length!=4)throw new IllegalArgumentException("Original pose vector must have4 lanes");return a.clone();
    }
}
