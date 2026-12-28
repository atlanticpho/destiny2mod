package com.atlanticpho.destiny2mod.client.gui;
import com.atlanticpho.destiny2mod.client.render.HingedMesh;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.render.armor.*;
import com.atlanticpho.destiny2mod.client.render.NativeSubclassEffects;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import org.joml.*;
import org.lwjgl.opengl.*;
import java.util.*;

/** The display's native pose drives skin and armor through the same matrices.
 * Mesh splitting is resource preparation; no live player animation, synthetic
 * hand IK, world render callback or combat camera participates in this draw. */
final class NativeSubclassBody {
    private record Part(ModelPart source,String bone,boolean upper,HingedMesh skin) {}
    private record Model(PlayerModel<AbstractClientPlayer> skin,List<Part> parts) {}
    record Models(Model regular,Model slim) {}
    private static Models models;
    private record Size(int width,int height) {}
    // The character texture is composited into the fitted 640x360 canvas.
    // Using the whole monitor as the film gate crops the Ghost on wide screens.
    static int canvasWidth(int guiWidth,int guiHeight,int pixels){
        return java.lang.Math.max(1,java.lang.Math.round(java.lang.Math.min(guiWidth,guiHeight*(640f/360))*pixels/guiWidth));
    }
    private static final Map<Size,TextureTarget> targets=new HashMap<>();
    private static final Map<Size,TextureTarget> focusTargets=new HashMap<>();
    private static final Map<NativeSubclassScene.Viewport,TextureTarget> targetBindings=new HashMap<>();
    static Models prepare(){return new Models(prepare(false),prepare(true));}
    static void apply(Models prepared){models=prepared;}

    private static Pose pose(Part part,Motion motion,Pose torso,boolean slim){
        var base=part.source;
        var matrix=new Matrix4f().translation(base.x/16,base.y/16,base.z/16);
        var joint=new Quaternionf();
        float centre=0;
        if(motion!=null){
            var move=motion.position(part.bone);
            if(move!=null)matrix.translate(move[0]/16,move[1]/16,move[2]/16);
            var fit=motion.registration;
            if(fit!=null&&part.bone.endsWith("Arm")){
                boolean left=part.bone.equals("leftArm");
                // The calibration is relative to the rotated chest, not the
                // pelvis or camera. Rotate about the actual arm centreline.
                var offset=fit.offset(motion.tick,left?3:6).rotate(torso.joint);
                torso.matrix.transformDirection(offset);
                matrix.translate(offset.x,offset.y+(2-base.y)/16,offset.z);
                centre=(left?1:-1)*(slim?.5f:1f)/16;
            }
            matrix.rotate(motion.rotation(part.bone+".rotation"));
            joint=motion.rotation(part.bone+".joint_rotation");
        }
        return new Pose(matrix,joint,new Quaternionf().slerp(joint,.5f),centre);
    }
    private static Size targetSize(NativeSubclassScene.Viewport viewport){
        var mc=Minecraft.getInstance();var window=mc.getWindow();
        var theme=new InspectTheme(window.getGuiScaledWidth(),window.getGuiScaledHeight());
        var main=mc.getMainRenderTarget();
        return new Size(java.lang.Math.max(1,(int)(viewport.width()*360*viewport.density()*theme.scale*main.width/window.getGuiScaledWidth())),
                java.lang.Math.max(1,(int)(viewport.height()*360*viewport.density()*theme.scale*main.height/window.getGuiScaledHeight())));
    }
    static void prepareTargets(Collection<NativeSubclassScene.Viewport> viewports,NativeSubclassScene.Viewport character){
        var needed=new HashSet<Size>();for(var viewport:viewports)needed.add(targetSize(viewport));
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int texture=GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        float[] clear=new float[4];GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE,clear);
        try{
            for(var it=targets.entrySet().iterator();it.hasNext();){var entry=it.next();if(!needed.contains(entry.getKey())){entry.getValue().destroyBuffers();it.remove();}}
            for(var size:needed)if(!targets.containsKey(size)){
                var target=new TextureTarget(size.width,size.height,true,Minecraft.ON_OSX);
                target.setFilterMode(GL11.GL_LINEAR);target.setClearColor(0,0,0,0);targets.put(size,target);
            }
            var focusSizes=new HashSet<Size>();
            for(var region:viewports)if(region!=inspectionRegion&&region!=character)focusSizes.add(targetSize(region));
            for(var it=focusTargets.entrySet().iterator();it.hasNext();){
                var entry=it.next();if(!focusSizes.contains(entry.getKey())){entry.getValue().destroyBuffers();it.remove();}
            }
            for(var size:focusSizes)if(!focusTargets.containsKey(size)){
                var scratch=new TextureTarget(size.width,size.height,false,Minecraft.ON_OSX);
                scratch.setFilterMode(GL11.GL_LINEAR);
                focusTargets.put(size,scratch);
            }
            targetBindings.clear();for(var region:viewports)targetBindings.put(region,targets.get(targetSize(region)));
            var effectViewports=new ArrayList<NativeSubclassEffects.Viewport>();
            for(var target:targets.values()){
            if(target==targetBindings.get(inspectionRegion)){
                boolean shared=false;
                for(var entry:targetBindings.entrySet())if(!entry.getKey().equals(inspectionRegion)&&entry.getValue()==target){shared=true;break;}
                if(!shared)continue;
            }
            GL11.glBindTexture(GL11.GL_TEXTURE_2D,target.getDepthTextureId());
                int format=GL11.glGetTexLevelParameteri(GL11.GL_TEXTURE_2D,0,GL11.GL_TEXTURE_INTERNAL_FORMAT);
                effectViewports.add(new NativeSubclassEffects.Viewport(target.width,target.height,format,character!=null&&target==targetBindings.get(character)));
            }
            NativeSubclassEffects.prepareViewports(effectViewports);
        }finally{
            com.mojang.blaze3d.platform.GlStateManager._bindTexture(texture);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
            RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);RenderSystem.clearColor(clear[0],clear[1],clear[2],clear[3]);
        }
    }
    private static Model prepare(boolean slim){
        var model=new PlayerModel<AbstractClientPlayer>(LayerDefinition.create(PlayerModel.createMesh(CubeDeformation.NONE,slim),64,64).bakeRoot(),slim);
        var parts=new ArrayList<Part>();
        part(parts,model.head,"head",Float.NaN,false);part(parts,model.hat,"head",Float.NaN,false);
        part(parts,model.body,"torso",.375f,true);part(parts,model.jacket,"torso",.375f,true);
        part(parts,model.leftArm,"leftArm",.25f,false);part(parts,model.leftSleeve,"leftArm",.25f,false);
        part(parts,model.rightArm,"rightArm",.25f,false);part(parts,model.rightSleeve,"rightArm",.25f,false);
        part(parts,model.leftLeg,"leftLeg",.375f,false);part(parts,model.leftPants,"leftLeg",.375f,false);
        part(parts,model.rightLeg,"rightLeg",.375f,false);part(parts,model.rightPants,"rightLeg",.375f,false);
        return new Model(model,List.copyOf(parts));
    }
    private static void part(List<Part> parts,ModelPart source,String bone,float pivot,boolean upper){
        parts.add(new Part(source,bone,upper,HingedMesh.bake(source,pivot,true)));
    }
    private record Pose(Matrix4f matrix,Quaternionf joint,Quaternionf seam,float centre) {
        // Reference lengths describe where the FX author placed the wrist.
        // They never scale a skin vertex, sleeve or armor batch. Apply the
        // difference of the two forward kinematic chains to attachments only.
        void handDelta(NativeSubclassScene.Registration fit, Matrix4f actor, Vector3f out){
            out.set(0,(1-fit.lower())*6/16f,0);
            joint.transform(out);
            out.y+=(1-fit.upper())*4/16f;
            matrix.transformDirection(out);
            actor.transformDirection(out);
        }
        void segment(PoseStack pose,float pivot,boolean hinged){
            if(hinged){
                pose.translate(0,pivot,0);
                pose.mulPose(joint);
                pose.translate(-centre,-pivot,0);
            }else{
                if(centre!=0)pose.translate(-centre,0,0);
            }
        }
    }
    /** A page supplies sampled native clips. Only rotations are slerped; the
     * source local translations retain their linear transition semantics. */
    record Motion(GuardianMotionClips.Clip clip,float tick,GuardianMotionClips.Clip previous,float previousTick,float weight,NativeSubclassScene.Registration registration) {
        Motion(GuardianMotionClips.Clip clip,float tick,GuardianMotionClips.Clip previous,float previousTick,float weight){
            this(clip,tick,previous,previousTick,weight,null);
        }
        float[] position(String bone){
            var value=clip.sample(bone+".position",tick);
            if(previous==null||weight>=1)return value;
            var old=previous.sample(bone+".position",previousTick);var result=new float[3];
            for(int i=0;i<3;i++){float a=old==null?0:old[i],b=value==null?0:value[i];result[i]=a+(b-a)*weight;}
            return result;
        }
        Quaternionf rotation(String channel){
            var value=NativeSubclassBody.rotation(clip.sample(channel,tick));
            return previous==null||weight>=1?value:NativeSubclassBody.rotation(previous.sample(channel,previousTick)).slerp(value,weight);
        }
    }
    static void draw(GuiGraphics graphics,NativeSubclassScene.Definition definition,float time,Matrix4f view,NativeSubclassEffects.Display effects,double seconds,Matrix4f parentTransform,float parentAlpha){
        var target=render(graphics,definition.viewport(),definition.sourceFromModel(time),definition.camera(),
                new Motion(definition.body(),time,null,0,1,definition.registration()),view,effects,seconds);
        if(target!=null)composite(graphics,target,definition.viewport(),parentTransform,parentAlpha,definition);
    }
    static void draw(GuiGraphics graphics,NativeSubclassScene.Viewport region,Matrix4f sourceFromModel,NativeSubclassScene.Camera camera,Motion motion,Matrix4f view,NativeSubclassEffects.Display effects,double seconds,Matrix4f parentTransform,float parentAlpha){
        var target=render(graphics,region,sourceFromModel,camera,motion,view,effects,seconds);
        if(target!=null)composite(graphics,target,region,parentTransform,parentAlpha);
    }
    /** Render one view into prepared GPU storage, then composite it immediately.
     * Simultaneously visible widgets retain their own camera and particle state. */
    static TextureTarget render(GuiGraphics graphics,NativeSubclassScene.Viewport region,Matrix4f sourceFromModel,NativeSubclassScene.Camera camera,Motion motion,Matrix4f view,NativeSubclassEffects.Display effects,double seconds){
        return render(graphics,region,sourceFromModel,camera,motion,view,effects,seconds,null,null);
    }
    static TextureTarget render(GuiGraphics graphics,NativeSubclassScene.Viewport region,Matrix4f sourceFromModel,NativeSubclassScene.Camera camera,Motion motion,Matrix4f view,NativeSubclassEffects.Display effects,double seconds,GuardianGhostPreview ghost,com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Toast toast){
        return render(graphics,region,sourceFromModel,camera,motion,view,effects,seconds,ghost,toast,null,body(motion,null,null),0,0);
    }
    static NativeSubclassScene.Viewport inspectionRegion;
    static Matrix4f overviewCrop(NativeSubclassScene.Viewport region){
        return new Matrix4f().translation((640f/360-2*region.x()-region.width())/region.width(),
                (2*region.y()+region.height()-1)/region.height(),0);
    }
    static TextureTarget inspect(GuiGraphics g,NativeCharacterScene.Prepared scene,Motion motion,ArmorSlot slot,net.minecraft.world.item.ItemStack preview,
                                 EquipmentInspection.Optics optics,float azimuth,float elevation){
        return render(g,inspectionRegion,scene.sourceFromModel(),optics.camera(),motion,null,
                null,0,null,null,slot,body(motion,slot,preview),azimuth,elevation);
    }
    private static void wearablePose(PoseStack pose,Map<String,Pose> poses,String name,String segment){
        String bone=switch(name){
            case "head"->"head";case "left_arm"->"leftArm";case "right_arm"->"rightArm";
            case "left_leg"->"leftLeg";case "right_leg"->"rightLeg";default->"torso";
        };
        var state=poses.get(bone);
        pose.mulPose(state.matrix);
        boolean hinged=bone.equals("torso")?!segment.equals("lower"):segment.equals("lower");
        state.segment(pose,bone.endsWith("Arm")?.25f:.375f,hinged);
    }
    private static Matrix4f inspectionView(ArmorArtAssets.Art art,Map<String,Pose> poses,Matrix4f actor,
                                            NativeSubclassScene.Camera lens,float azimuth,float elevation){
        var layout=GuiRenderResources.inspection();
        var stack=new PoseStack();
        stack.mulPose(actor);
        var anchor=new Vector3f();
        var center=new Vector3f();
        float radius=0;
        for(var part:art.bounds().sections()){
            stack.pushPose();
            wearablePose(stack,poses,part.bone(),part.segment());
            var matrix=stack.last().pose();
            float r=matrix.transformDirection(center.set(part.radius(),0,0)).length();
            matrix.transformPosition(center.set(part.x(),part.y(),part.z()));
            stack.popPose();
            float span=anchor.distance(center);
            if(radius==0||span+radius<=r){anchor.set(center);radius=r;}
            else if(span+r>radius){
                float next=(radius+span+r)*.5f;
                anchor.lerp(center,(next-radius)/span);
                radius=next;
            }
        }
        // The authored film gate overscans the MC canvas. Fit the visible
        // area, using the same page-space projection for framing and drag.
        float targetX=(layout.x0()+layout.x1())*.5f;
        float targetY=(layout.y0()+layout.y1())*.5f;
        float half=java.lang.Math.min(layout.x1()-targetX,layout.y1()-targetY);
        float halfAngle=(float)java.lang.Math.atan2(lens.filmWidth()*half/640,lens.focalLength());
        float dist=java.lang.Math.max(lens.near()+radius,radius/(float)java.lang.Math.sin(halfAngle));
        float eyeUnits=dist*lens.filmWidth()/(640*lens.focalLength());
        float centerX=(inspectionRegion.x()+inspectionRegion.width()*.5f)*360;
        float centerY=(inspectionRegion.y()+inspectionRegion.height()*.5f)*360;
        // MC adapter: armor is rigged in character space. D88F8578 is
        // the object preview camera. Use the character rig's forward/up
        // basis for the actor and retain the selected page's lens.
        var basis=layout.overviewOptics().camera().view().setTranslation(0,0,0);
        return new Matrix4f().translation((targetX-centerX)*eyeUnits,(centerY-targetY)*eyeUnits,-dist)
                .rotateX(elevation).mul(basis).rotateZ(azimuth)
                .translate(-anchor.x,-anchor.y,-anchor.z);
    }
    static TextureTarget inspect(GuiGraphics g,NativeCharacterScene.Prepared scene,Motion motion,ArmorSlot slot,net.minecraft.world.item.ItemStack preview){
        return render(g,scene.viewport(),scene.sourceFromModel(),scene.camera(),motion,scene.camera().view(),null,0,null,null,slot,body(motion,slot,preview),0,0);
    }
    record Body(Model model,Map<String,Pose> poses,EnumMap<ArmorSlot,ArmorArtAssets.Art> arts,FittedArm bare,int coverage){}
    static Body body(Motion motion,ArmorSlot previewSlot,net.minecraft.world.item.ItemStack preview){
        var player=Minecraft.getInstance().player;if(player==null)return null;
        var model=player.getSkin().model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM?models.slim:models.regular;
        var poses=new HashMap<String,Pose>();
        for(var part:model.parts)if(!poses.containsKey(part.bone))poses.put(part.bone,pose(part,motion,poses.get("torso"),model==models.slim));
        var arts=new EnumMap<ArmorSlot,ArmorArtAssets.Art>(ArmorSlot.class);int coverage=0;
        for(var slot:ArmorSlot.values()){
            var art=ArmorPlayerLayer.art(player,slot==previewSlot?preview:ArmorEquipment.get(player,slot));if(art==null)continue;
            arts.put(slot,art);if(slot==ArmorSlot.GAUNTLET||slot==ArmorSlot.CHEST)coverage|=art.armCoverage();
        }
        if(previewSlot!=null&&!arts.containsKey(previewSlot))return null;
        var bare=FittedArm.select(arts.get(ArmorSlot.CHEST),arts.get(ArmorSlot.GAUNTLET));
        return new Body(model,poses,arts,bare,bare==null?coverage:3);
    }
    static TextureTarget render(GuiGraphics graphics,NativeSubclassScene.Viewport region,Matrix4f sourceFromModel,
            NativeSubclassScene.Camera camera,Motion motion,Matrix4f view,NativeSubclassEffects.Display effects,double seconds,
            GuardianGhostPreview ghost,com.atlanticpho.destiny2mod.client.mobility.EmoteClient.Toast toast,
            ArmorSlot previewSlot,Body body,float azimuth,float elevation){
        if(body==null)return null;
        var mc=Minecraft.getInstance();var player=mc.player;
        var target=targetBindings.get(region);
        if(target==null)throw new IllegalStateException("Menu viewport was not prepared on resource apply/resize");
        var model=body.model;var poses=body.poses;var arts=body.arts;var bare=body.bare;int coverage=body.coverage;
        var positionScratch=new Vector3f();var normalScratch=new Vector3f();
        if(effects!=null&&motion!=null&&motion.registration!=null){
            poses.get("leftArm").handDelta(motion.registration,sourceFromModel,positionScratch);
            poses.get("rightArm").handDelta(motion.registration,sourceFromModel,normalScratch);
            effects.handOffsets(positionScratch,normalScratch);
        }
        if(region==inspectionRegion&&previewSlot!=null)view=inspectionView(arts.get(previewSlot),poses,sourceFromModel,camera,azimuth,elevation);
        graphics.flush();var oldProjection=new Matrix4f(RenderSystem.getProjectionMatrix());
        var oldColour=RenderSystem.getShaderColor();
        float red=oldColour[0], green=oldColour[1], blue=oldColour[2], alpha=oldColour[3];
        boolean oldDepth=org.lwjgl.opengl.GL11.glIsEnabled(org.lwjgl.opengl.GL11.GL_DEPTH_TEST);
        boolean oldDepthMask=org.lwjgl.opengl.GL11.glGetBoolean(org.lwjgl.opengl.GL11.GL_DEPTH_WRITEMASK);
        var sorting=RenderSystem.getVertexSorting();var modelView=RenderSystem.getModelViewStack();
        int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING),draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
        int[] viewport=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,viewport);
        float[] clear=new float[4];GL11.glGetFloatv(GL11.GL_COLOR_CLEAR_VALUE,clear);
        boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE),scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
        int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int srcAlpha=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstAlpha=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int texture=RenderSystem.getShaderTexture(0);var shader=RenderSystem.getShader();
        int targetWidth=target.width,targetHeight=target.height;
        boolean inventory=ghost!=null||previewSlot!=null||region==inspectionRegion;
        modelView.pushMatrix();
        try{
        modelView.identity();RenderSystem.applyModelViewMatrix();
        // MC viewport adapter. The inventory camera crops a shared page.
        // Each subclass has a standalone cinematic target. Using the whole
        // window there zooms both the skeleton and its hand FX on wide screens.
        int reference=inventory
                ?java.lang.Math.round(region.density()*canvasWidth(graphics.guiWidth(),graphics.guiHeight(),mc.getMainRenderTarget().width))
                :targetWidth;
        var projection=region.projection(camera,targetWidth,targetHeight,reference);
        // MC projection adapter. The full figure's authored lateral offset is
        // already in the view. Crop the page without translating it twice.
        if(region==inspectionRegion&&previewSlot==null)
            projection=overviewCrop(region).mul(projection);
        RenderSystem.setProjectionMatrix(projection,VertexSorting.DISTANCE_TO_ORIGIN);
        GL11.glDisable(GL11.GL_SCISSOR_TEST);RenderSystem.depthMask(true);target.clear(Minecraft.ON_OSX);target.bindWrite(true);
        RenderSystem.enableDepthTest();RenderSystem.depthMask(true);RenderSystem.setShaderColor(1,1,1,1);
        var pose=new PoseStack();pose.mulPose(view);pose.mulPose(sourceFromModel);
        var buffers=mc.renderBuffers().bufferSource();
            if(inventory)GuiRenderResources.perspectiveLights();
            var skin=buffers.getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture()));
            for(var part:model.parts){
                if(part.bone.equals("head")&&arts.containsKey(ArmorSlot.HEAD)||part.bone.equals("torso")&&arts.containsKey(ArmorSlot.CHEST)
                        ||part.bone.endsWith("Leg")&&arts.containsKey(ArmorSlot.LEGS))continue;
                var state=poses.get(part.bone);pose.pushPose();pose.mulPose(state.matrix);
                part.skin.draw(pose.last(),skin,-1,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT,
                    part.bone.endsWith("Arm")?coverage:0,state.centre,part.upper,state.joint,state.seam,null);
                pose.popPose();
            }
            if(bare!=null)for(int side=0;side<2;side++){
                boolean left=side==1;
                var state=poses.get(left?"leftArm":"rightArm");
                pose.pushPose();pose.mulPose(state.matrix);
                state.segment(pose,.25f,bare.lower());
                bare.draw(player,left,pose,skin,LightTexture.FULL_BRIGHT);
                pose.popPose();
            }
            // Finish every depth-writing surface before the additive pass.
            // Two adjacent pieces can overlap at the same depth (e.g. a visor
            // and the helmet shell). Per-batch interleaving erased emission.
            for(int pass=0;pass<2;pass++){
                for(var art:arts.values()){
                    if(pass==1&&art.emissiveTexture()==null)continue;
                    var surface=pass==0?RenderType.entityCutoutNoCull(art.texture()):ArmorEmissionRenderType.get(art.emissiveTexture());
                    var out=buffers.getBuffer(surface);
                    for(var batch:art.batches()){
                        pose.pushPose();
                        wearablePose(pose,poses,batch.bone(),batch.segment());
                        batch.mesh().draw(pose.last(),out,-1,OverlayTexture.NO_OVERLAY,LightTexture.FULL_BRIGHT);
                        pose.popPose();
                    }
                }
                buffers.endBatch();
            }
            if(toast!=null){
                var arm=poses.get("rightArm");
                com.atlanticpho.destiny2mod.client.mobility.ToastProps.preview(pose,buffers,arm.matrix,arm.joint,toast);
            }
            // The cinematic Ghost shares this source camera, projection and
            // depth target. Its native pose already contains actor placement;
            // the MC body-unit bridge must not be applied to it.
            if(ghost!=null){
                // Character inventory only. Mirror the MC right-hand layer at
                // the existing elbow segment, using the equipped primary slot.
                var primary=player.getInventory().getItem(0);
                if(!primary.isEmpty()&&com.atlanticpho.destiny2mod.menu.ArmoryService.group(primary)==0){
                    var arm=poses.get("rightArm");
                    pose.pushPose();
                    try(var material=com.atlanticpho.destiny2mod.client.render.NativeLensRenderer.beginMaterialPreview()){
                        pose.mulPose(arm.matrix);
                        arm.segment(pose,.25f,true);
                        pose.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-90));
                        pose.mulPose(com.mojang.math.Axis.YP.rotationDegrees(180));
                        pose.translate(1/16f,0,-10/16f);
                        mc.getItemRenderer().renderStatic(player,primary,net.minecraft.world.item.ItemDisplayContext.THIRD_PERSON_RIGHT_HAND,
                                false,pose,buffers,player.level(),LightTexture.FULL_BRIGHT,
                                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,player.getId());
                        buffers.endBatch();
                    }finally{pose.popPose();}
                }
                ghost.drawIntoScene(view,seconds);buffers.endBatch();
            }
            if(effects!=null)effects.draw(view,projection,targetWidth,targetHeight,seconds);
        }finally{
            if(inventory)com.mojang.blaze3d.platform.Lighting.setupFor3DItems();
            modelView.popMatrix();RenderSystem.applyModelViewMatrix();RenderSystem.setProjectionMatrix(oldProjection,sorting);
            GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
            RenderSystem.viewport(viewport[0],viewport[1],viewport[2],viewport[3]);RenderSystem.clearColor(clear[0],clear[1],clear[2],clear[3]);
            if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);
            RenderSystem.depthMask(oldDepthMask);
            if(oldDepth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();
            if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            RenderSystem.blendFuncSeparate(src,dst,srcAlpha,dstAlpha);
            RenderSystem.setShaderTexture(0,texture);RenderSystem.setShader(()->shader);
            RenderSystem.setShaderColor(red,green,blue,alpha);
        }
        return target;
    }
    static void composite(GuiGraphics graphics,TextureTarget target,NativeSubclassScene.Viewport region,Matrix4f parentTransform,float parentAlpha){
        composite(graphics,target,region,parentTransform,parentAlpha,null);
    }
    private static void composite(GuiGraphics graphics,TextureTarget target,NativeSubclassScene.Viewport region,
                                  Matrix4f parentTransform,float parentAlpha,NativeSubclassScene.Definition scene){
        int previousDepth=RenderSystem.getShaderTexture(1);
        graphics.flush();
        var oldColour=RenderSystem.getShaderColor();
        float red=oldColour[0], green=oldColour[1], blue=oldColour[2], alpha=oldColour[3];
        boolean oldDepth=GL11.glIsEnabled(GL11.GL_DEPTH_TEST),oldDepthMask=GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK);
        boolean blend=GL11.glIsEnabled(GL11.GL_BLEND),cull=GL11.glIsEnabled(GL11.GL_CULL_FACE);
        int src=GL11.glGetInteger(GL14.GL_BLEND_SRC_RGB),dst=GL11.glGetInteger(GL14.GL_BLEND_DST_RGB);
        int srcAlpha=GL11.glGetInteger(GL14.GL_BLEND_SRC_ALPHA),dstAlpha=GL11.glGetInteger(GL14.GL_BLEND_DST_ALPHA);
        int texture=RenderSystem.getShaderTexture(0);var shader=RenderSystem.getShader();
        // 1134FA0 command21 -> 9F1A10 -> 9ED7F0: draw the completed scene
        // texture through the widget transform. MC's UI is the host compositor;
        // premultiplied output retains additive emission outside the skin alpha.
        float x=region.x()*360,y=region.y()*360,w=region.width()*360,h=region.height()*360;
        try{
            RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableCull();RenderSystem.enableBlend();
            RenderSystem.blendFuncSeparate(GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA,GL11.GL_ONE,GL11.GL_ONE_MINUS_SRC_ALPHA);
            RenderSystem.setShaderColor(parentAlpha,parentAlpha,parentAlpha,parentAlpha);
            if(scene==null)RenderSystem.setShader(GameRenderer::getPositionTexShader);
            int color=target.getColorTextureId();
            if(scene!=null){
                var scratch=focusTargets.get(new Size(target.width,target.height));
                int read=GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
                int draw=GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
                boolean scissor=GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
                int[] vp=new int[4];GL11.glGetIntegerv(GL11.GL_VIEWPORT,vp);
                try{
                    GL11.glDisable(GL11.GL_SCISSOR_TEST);
                    RenderSystem.disableBlend();RenderSystem.setShaderColor(1,1,1,1);
                    scratch.bindWrite(true);
                    NativeGuiBackdrop.focus(scene,target,true);
                    RenderSystem.setShaderTexture(0,color);
                    var pass=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
                    pass.addVertex(-1,-1,0).setUv(0,0);pass.addVertex(1,-1,0).setUv(1,0);
                    pass.addVertex(1,1,0).setUv(1,1);pass.addVertex(-1,1,0).setUv(0,1);
                    BufferUploader.drawWithShader(pass.buildOrThrow());
                }finally{
                    GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER,read);
                    GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER,draw);
                    RenderSystem.viewport(vp[0],vp[1],vp[2],vp[3]);
                    if(scissor)GL11.glEnable(GL11.GL_SCISSOR_TEST);
                }
                RenderSystem.enableBlend();RenderSystem.setShaderColor(parentAlpha,parentAlpha,parentAlpha,parentAlpha);
                NativeGuiBackdrop.focus(scene,target,false);
                color=scratch.getColorTextureId();
            }
            RenderSystem.setShaderTexture(0,color);
            var matrix=new Matrix4f(graphics.pose().last().pose()).mul(parentTransform);var quad=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX);
            quad.addVertex(matrix,x,y+h,0).setUv(0,0);quad.addVertex(matrix,x+w,y+h,0).setUv(1,0);
            quad.addVertex(matrix,x+w,y,0).setUv(1,1);quad.addVertex(matrix,x,y,0).setUv(0,1);
            BufferUploader.drawWithShader(quad.buildOrThrow());
        }finally{
            RenderSystem.depthMask(oldDepthMask);if(oldDepth)RenderSystem.enableDepthTest();else RenderSystem.disableDepthTest();
            if(cull)RenderSystem.enableCull();else RenderSystem.disableCull();if(blend)RenderSystem.enableBlend();else RenderSystem.disableBlend();
            RenderSystem.blendFuncSeparate(src,dst,srcAlpha,dstAlpha);RenderSystem.setShaderTexture(0,texture);RenderSystem.setShader(()->shader);
            if(scene!=null)RenderSystem.setShaderTexture(1,previousDepth);
            RenderSystem.setShaderColor(red,green,blue,alpha);
        }
    }
    private static Quaternionf rotation(float[] angles){float r=(float)(java.lang.Math.PI/180);return angles==null?new Quaternionf():new Quaternionf().rotationZYX(angles[2]*r,angles[1]*r,angles[0]*r);}
    private NativeSubclassBody(){}
}
