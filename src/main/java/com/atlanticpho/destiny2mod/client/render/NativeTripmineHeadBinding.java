package com.atlanticpho.destiny2mod.client.render;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;

/** C3109E's three verified leaves. MC maps the actual final TP head role to
 * source socket CD887E07/pose18; the native character bone/FP factory is not
 * inferred. No missing head is replaced by an eye, chest, root or old frame. */
final class NativeTripmineHeadBinding {
    static final int SEQUENCE=0x80C3109E;
    private static final NativeSolarSockets.Row HEAD=NativeSolarSocketSources.require(0x80C3ACBF).rows().stream()
            .filter(row->row.sourceOffset()==2560&&row.name28()==0xCD887E07&&row.poseSelector24()==18&&row.condition20()==0)
            .findFirst().orElseThrow();

    /** Keep the original source bytes/rows; only the explicit MC runtime view
     * admits the already proved Guardian static branch and three leaf Works. */
    static JsonObject runtimeTimeline(JsonObject original){
        var rows=original.getAsJsonArray("groups");
        var root=new JsonArray();root.add(0x10000);rows.get(0).getAsJsonObject().add("children",root);
        // Its complete kind3/mask remains in the immutable source parameter.
        // This runtime branch is admitted only for the validated real Guardian packet.
        rows.get(1).getAsJsonObject().remove("start_predicate");
        var selected=new JsonArray();selected.add(0x70000);rows.get(5).getAsJsonObject().add("children",selected);
        return original;
    }
    static List<NativeSolarWork33.Pose> poses(NativeTripmineGrenadePresentation.Phase phase,int selector){
        if(phase.sequence!=SEQUENCE||phase.scope!=6||phase.recipient==null||selector!=0)throw new IllegalArgumentException("Unselected Tripmine HEAD route");
        var mc=Minecraft.getInstance();if(mc.level==null||mc.level!=phase.cast.owner.level())return List.of();
        var p=phase.recipient.packet();var e=mc.level.getEntity(p.targetId());
        if(!(e instanceof AbstractClientPlayer target)||!target.getUUID().equals(p.targetUuid())||target.isRemoved()||!target.isAlive())return List.of();
        var actual=NativeSolarMcSockets.currentThirdPersonHeadPose(target,phase.cast.space);
        if(actual.isEmpty())return List.of();
        var result=NativeSolarSocketMath.compose(actual.orElseThrow(),HEAD.local());
        // Presence marker for the existing target-unload retirement check.
        // This is never used as a replacement location on a later frame.
        phase.lastRecipientPose=result;

        return List.of(result);
    }
    private NativeTripmineHeadBinding(){}
}
