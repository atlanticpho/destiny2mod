package com.atlanticpho.destiny2mod.client.render;

import java.util.Map;
import net.minecraft.world.entity.Entity;

/** Current164C000 relation outputs: allied1, known non-allied0, unknown2.
 * MC actual self/scoreboard relationships provide this semantic quantity;
 * native protected faction IDs and their matrix are not fabricated. */
final class NativeFistsFactionRelationship {
    record Sample(float value){float[] vector(){return new float[]{value,value,value,value};}}
    static Sample sample(Entity actualSelectedActor,Entity actualLocalPlayer){
        if(actualSelectedActor==null||actualLocalPlayer==null||actualSelectedActor.isRemoved()||actualLocalPlayer.isRemoved()||actualSelectedActor.level()!=actualLocalPlayer.level())throw new IllegalArgumentException("Actual selected actor and local player in one world required");
        boolean self=actualSelectedActor.getUUID().equals(actualLocalPlayer.getUUID());
        var selectedTeam=actualSelectedActor.getTeam();var localTeam=actualLocalPlayer.getTeam();
        boolean known=self||(selectedTeam!=null&&localTeam!=null);
        boolean allied=self||(known&&actualSelectedActor.isAlliedTo(actualLocalPlayer));
        float value=!known?2f:allied?1f:0f;
        return new Sample(value);
    }
    private NativeFistsFactionRelationship(){}
}
