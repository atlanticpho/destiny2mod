package com.atlanticpho.destiny2mod.client.render;

/**636F30 shared by original Work16 kind0 and Work29 typed3F31/3F32 actor creation. */
final class NativeSolarRelatedActorFactory {
    private NativeSolarRelatedActorFactory() {}
    static int create(NativeSolarWork16.Scene scene,NativeSolarWork16.Prepared context,int actualParent) {
        context.relationActor20(actualParent);
        var relation=scene.relationParent(actualParent);
        if(!relation.active()&&scene.rejectsInactive79bd20(context)&&!context.allowInactive54())return -1;
        if((relation.flags4()&4)!=0)return -1;
        scene.prepareRelationParent642260(actualParent);
        if(relation.childCount()>=96)return -1;
        int created=scene.createRelatedActor(actualParent,context);
        if(created==-1)return -1;
        scene.writeRelationChildEntry(relation.childEntry(),created);
        scene.linkRelationD9ee0(actualParent,created);
        scene.linkRelation1456ea0(actualParent,created);
        if((scene.originalEntityFlags4(actualParent)&3)==0) {
            scene.activate79a900(created);scene.activate798f70(created);
        }
        int flags=context.definitionFlags94();
        scene.writeRelatedFlags(created,(flags&0x1000)!=0,(flags&0x2000)!=0);
        if(scene.parent644930(actualParent))scene.publishRelatedComponents(created);
        scene.publishRelatedParentInterface(actualParent);
        return created;
    }
}
