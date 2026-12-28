package com.atlanticpho.destiny2mod.client.render.armor;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.compat.playeranimator.ArmorAnimatorBridge;
import com.atlanticpho.destiny2mod.client.VoidCloakClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

/** Consume the final posed player ModelParts; never run a second setupAnim. */
public final class ArmorPlayerLayer extends RenderLayer<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> {
    public ArmorPlayerLayer(RenderLayerParent<AbstractClientPlayer,PlayerModel<AbstractClientPlayer>> parent) {
        super(parent);ArmorAnimatorBridge.disableAutomaticBodyBend(this);
    }
    public static ArmorArtAssets.Art art(LivingEntity entity,ItemStack stack) {
        return com.atlanticpho.destiny2mod.client.skin.ArmorDyes.selected(stack,baseArt(entity,stack));
    }
    static ArmorArtAssets.Art baseArt(LivingEntity entity,ItemStack stack) {
        if(!(entity instanceof AbstractClientPlayer) || !(stack.getItem() instanceof D2ArmorPiece piece))return null;
        var data=stack.get(ModDataComponents.ARMOR_DATA.get());
        if(data==null)return null;
        String style=stack.getOrDefault(ModDataComponents.ARMOR_APPEARANCE.get(),data.setId());
        if(style.equals("techsec"))style=ArmorCatalog.techsecStyle(data.guardianClass());
        String variant=stack.getOrDefault(ModDataComponents.ARMOR_FEMALE.get(),false)?"female":"male";
        String part=switch(piece.armorSlot()){case HEAD->"helmet";case CHEST->"chest";case GAUNTLET->"gauntlets";case LEGS->"legs";case CLASS_ITEM->"class_item";};
        return ArmorArtAssets.get(style+"/"+variant+"/"+part);
    }
    public static ItemStack visibleStack(LivingEntity player,ArmorSlot slot) {
        if(slot.curio!=null && !CuriosApi.getCuriosInventory(player).flatMap(h->h.getStacksHandler(slot.curio))
            .map(h->!h.getRenders().isEmpty()&&h.getRenders().get(0)).orElse(false))return ItemStack.EMPTY;
        return ArmorEquipment.get(player,slot);
    }
    @Override public void render(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
        float swing,float amount,float partial,float age,float yaw,float pitch) {
        if(player.isSpectator()||player.isInvisible()&&!VoidCloakClient.visibleToViewer(player))return;
        ArmorAnimatorBridge.prepare(player,partial);
        ArmorAnimatorBridge.disableAutomaticBodyBend(this);
        var model=getParentModel();
        com.atlanticpho.destiny2mod.client.render.NativeSkillMeshRenderer.thirdPerson(pose,buffers,light,player,model,partial);
        renderParts(pose,buffers,light,player,model,bone->true,partial,true);
    }
    static void renderLegs(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
            PlayerModel<AbstractClientPlayer> model) {
        renderParts(pose,buffers,light,player,model,bone->bone.endsWith("_leg"),0,false);
    }
    private static void renderParts(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,
        PlayerModel<AbstractClientPlayer> model,java.util.function.Predicate<String> included,float partial,boolean actualThirdPerson) {
        boolean cloak=VoidCloakClient.visibleToViewer(player);
        ArmorClothRenderer.Frame clothFrame=null;
        boolean checkedCloth=false;
        ArmorArtAssets.Art chest=null,glove=null;
        for(var slot:actualThirdPerson?ArmorSlot.values():ArmorArtAssets.legSlots) {
            var art=art(player,visibleStack(player,slot));if(art==null)continue;
            if(slot==ArmorSlot.CHEST)chest=art;
            if(slot==ArmorSlot.GAUNTLET)glove=art;
            for(var batch:art.batches()) {
                if(!included.test(batch.bone()))continue;
                if(actualThirdPerson&&!checkedCloth&&(!batch.cloth().isEmpty()||batch.segment().equals("cowl"))){
                    clothFrame=ArmorClothRenderer.prepare(pose,player,model,partial);
                    checkedCloth=true;
                }
                if(clothFrame!=null&&!batch.cloth().isEmpty()&&!batch.segment().equals("cowl"))clothFrame.collisions(pose,model);
                pose.pushPose();try{
                String bone=batch.bone();
                if(!ArmorAnimatorBridge.localCast(player)&&(bone.equals("head")||bone.endsWith("_arm")))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                ModelPart part=switch(bone){case "head"->model.head;case "body"->model.body;case "right_arm"->model.rightArm;case "left_arm"->model.leftArm;case "right_leg"->model.rightLeg;case "left_leg"->model.leftLeg;default->throw new IllegalStateException(bone);};
                part.translateAndRotate(pose);
                if(bone.equals("body")&&batch.segment().equals("upper"))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                if(!bone.equals("body")&&batch.segment().equals("lower"))ArmorAnimatorBridge.bend(pose,player,bone,bone.endsWith("_arm")?.25f:.375f);
                // Hinged cloth remains attached at the waist, with modest stride clearance.
                if(batch.cloth().equals("cape"))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                if(batch.segment().equals("cloth")&&batch.cloth().isEmpty()) {
                    float stride=Math.max(Math.abs(model.leftLeg.xRot),Math.abs(model.rightLeg.xRot));
                    pose.translate(0,.75,0);pose.mulPose(com.mojang.math.Axis.XP.rotation(-Math.min(stride*.35f,.45f)));pose.translate(0,-.75,0);
                }
                var transform=pose.last();float[] v=ArmorClothRenderer.deform(clothFrame,slot,art,batch,pose);

                var buffer=buffers.getBuffer(cloak?RenderType.entityTranslucent(art.texture()):RenderType.entityCutoutNoCull(art.texture()));
                if(actualThirdPerson)buffer=com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.armor(buffer,player);
                try(var mesh=batch.mesh().surface(transform,v)){
                    mesh.emit(buffer,cloak?VoidCloakClient.SKIN:-1,OverlayTexture.NO_OVERLAY,light);
                    if(!cloak&&art.emissiveTexture()!=null){
                        var glow=buffers.getBuffer(ArmorEmissionRenderType.get(art.emissiveTexture()));
                        mesh.emit(glow,-1,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT);
                    }
                }
                }finally{pose.popPose();}
            }
        }
        if(!actualThirdPerson)return;
        var fit=FittedArm.select(chest,glove);
        if(fit==null)return;
        for(int side=0;side<2;side++){
            boolean left=side==1;
            String bone=left?"left_arm":"right_arm";
            if(!included.test(bone))continue;
            pose.pushPose();
            try {
                if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
                (left?model.leftArm:model.rightArm).translateAndRotate(pose);
                if(fit.lower())ArmorAnimatorBridge.bend(pose,player,bone,.25f);
                var buffer=buffers.getBuffer(cloak?RenderType.entityTranslucent(player.getSkin().texture()):RenderType.entityCutoutNoCull(player.getSkin().texture()));
                if(actualThirdPerson)buffer=com.atlanticpho.destiny2mod.client.render.NativeSolarMcMeshCapture.armor(buffer,player);
                fit.draw(player,left,pose,buffer,light);
            }finally{pose.popPose();}
        }
    }
}
