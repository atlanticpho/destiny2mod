from pathlib import Path
r=Path('src/main/java/com/atlanticpho/destiny2mod')
p=r/'client/SuperClient.java';s=p.read_text().replace('public static int selection(){','public static int selection(LivingEntity e){var s=states.get(e.getId());return s==null?0:s.selection;}\n    public static int selection(){');p.write_text(s)
p=r/'client/render/armor/ArmorPlayerLayer.java';s=p.read_text();s=s.replace('var model=getParentModel();','var model=getParentModel();\n        renderStaff(pose,buffers,player,model);')
s=s.replace('    public static void renderParts(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,','''    private static void renderStaff(PoseStack pose,MultiBufferSource buffers,AbstractClientPlayer player,PlayerModel<AbstractClientPlayer> model){
        if(!com.atlanticpho.destiny2mod.client.SuperClient.active(player)||com.atlanticpho.destiny2mod.client.SuperClient.selection(player)!=2)return;
        var art=ArmorArtAssets.get("arc_staff/model");if(art==null)return;
        pose.pushPose();if(!ArmorAnimatorBridge.localCast(player))ArmorAnimatorBridge.bend(pose,player,"body",.375f);
        model.rightArm.translateAndRotate(pose);ArmorAnimatorBridge.bend(pose,player,"right_arm",.25f);
        var buffer=buffers.getBuffer(RenderType.entityCutoutNoCull(art.texture()));
        for(var batch:art.batches()){float[] v=batch.vertices();for(int i=0;i<v.length;i+=8)buffer.addVertex(pose.last(),v[i],v[i+1],v[i+2]).setColor(-1).setUv(v[i+3],v[i+4]).setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(),v[i+5],v[i+6],v[i+7]);}
        pose.popPose();
    }
    public static void renderParts(PoseStack pose,MultiBufferSource buffers,int light,AbstractClientPlayer player,''',1);p.write_text(s)
