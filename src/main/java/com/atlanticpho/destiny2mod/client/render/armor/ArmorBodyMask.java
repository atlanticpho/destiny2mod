package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.armor.ArmorSlot;
import net.minecraft.client.model.*;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import java.util.*;

/** Suppress only equipped player skin parts; custom armor uses independent vertex batches. */
public final class ArmorBodyMask {
    private static final Map<ModelPart,Boolean> masks=new WeakHashMap<>();
    private static final Map<ModelPart,Integer> armMasks=new WeakHashMap<>();
    public static void arms(PlayerModel<?> model,int coverage) {
        armMasks.put(model.leftArm,coverage);armMasks.put(model.rightArm,coverage);
        armMasks.put(model.leftSleeve,coverage);armMasks.put(model.rightSleeve,coverage);
    }
    public static int armCoverage(ModelPart part){return armMasks.getOrDefault(part,0);}
    public static void track(HumanoidModel<?> humanoid,LivingEntity entity) {
        if(!(humanoid instanceof PlayerModel<?> model))return;
        var chest=base(entity,ArmorSlot.CHEST);var glove=base(entity,ArmorSlot.GAUNTLET);
        boolean head=base(entity,ArmorSlot.HEAD)!=null,legs=base(entity,ArmorSlot.LEGS)!=null;
        int coverage=(chest==null?0:chest.armCoverage())|(glove==null?0:glove.armCoverage());
        arms(model,FittedArm.select(chest,glove)==null?coverage:3);
        masks.put(model.head,head);masks.put(model.hat,head);
        masks.put(model.body,chest!=null);masks.put(model.jacket,chest!=null);
        masks.put(model.rightLeg,legs);masks.put(model.leftLeg,legs);
        masks.put(model.rightPants,legs);masks.put(model.leftPants,legs);
    }
    private static ArmorArtAssets.Art base(LivingEntity entity,ArmorSlot slot){
        return ArmorPlayerLayer.baseArt(entity,ArmorPlayerLayer.visibleStack(entity,slot));
    }
    public static boolean hidden(Object part) { return armMasks.getOrDefault(part,0)==3||masks.getOrDefault(part,false); }
}
