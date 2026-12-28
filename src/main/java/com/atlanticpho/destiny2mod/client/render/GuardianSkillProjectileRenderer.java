package com.atlanticpho.destiny2mod.client.render;

import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/** Source geometry follows a server-owned MC projectile. Neither its lifetime,
 * velocity nor this explicit model orientation claims native effect dispatch. */
public final class GuardianSkillProjectileRenderer extends EntityRenderer<GuardianSkillProjectileEntity> {
    private static final ResourceLocation EMPTY=ResourceLocation.fromNamespaceAndPath("destiny2mod","textures/effects/geometry_white.png");
    public GuardianSkillProjectileRenderer(EntityRendererProvider.Context context){super(context);shadowRadius=0;}
    @Override public ResourceLocation getTextureLocation(GuardianSkillProjectileEntity entity) {
        return NativeSkillMeshAssets.worldMesh(entity.inventoryHash(),entity.isDerivedProjectile()||entity.stormSickle()).map(NativeSkillMeshAssets.WorldMesh::texture).orElse(EMPTY);
    }
    @Override public void render(GuardianSkillProjectileEntity entity,float yaw,float partialTick,PoseStack pose,MultiBufferSource buffers,int light) {
        if(entity.isInvisible()||entity.isRemoved()||NativeArcGrenadePhases.ownsAirborneMesh(entity))return;
        if(entity.inventoryHash()==3199702642L&&NativeSwarmGrenadePresentation.enabled())return; // Complete source renderer owns main and drone models.
        if(entity.inventoryHash()==852252789L&&NativeThrowingHammerPresentation.enabled())return;
        if(entity.inventoryHash()==4016776973L&&NativeProximityKnifePresentation.enabled())return;
        if((entity.inventoryHash()==4016776974L||entity.inventoryHash()==4016776975L||entity.inventoryHash()==4016776972L)&&NativeHunterSolarKnifePresentation.enabled())return;
        if(entity.inventoryHash()==2202441959L&&entity.isDerivedProjectile())return; // Own native trail renders these MC bolts; they are not grenade bodies.
        // Explicit MC camera clearance: a newly network-spawned world prop can
        // still be only .25 blocks from its owner's eye. Let server motion move
        // it clear before drawing into that owner's first-person near plane.
        // Other players and third-person cameras keep normal world visibility.
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(mc.options.getCameraType().isFirstPerson()&&mc.getCameraEntity()==entity.getOwner()
            &&mc.gameRenderer.getMainCamera().getPosition().distanceToSqr(entity.getPosition(partialTick))<.75*.75)return;
        if(entity.inventoryHash()==com.atlanticpho.destiny2mod.ability.StasisPassives.LANCE){
            StasisLanceView.projectile(pose,buffers,light,entity.getDeltaMovement());
            return;
        }
        if(entity.inventoryHash()==1399218L&&entity.isDerivedProjectile()){
            StasisWorldActors.splinter(pose,buffers,light,entity.getDeltaMovement());
            return;
        }
        if(entity.inventoryHash()==1341767667L){
            StasisWorldActors.blade(pose,buffers,light,entity.getDeltaMovement(),entity.tickCount+partialTick);
            return;
        }
        if(!entity.isDerivedProjectile()&&StasisBlockMesh.flight(entity.inventoryHash(),pose,buffers,light))return;
        var source=NativeSkillMeshAssets.worldMesh(entity.inventoryHash(),entity.isDerivedProjectile()||entity.stormSickle());
        if(source.isEmpty()){NativeVoidMesh.render(entity,partialTick,pose);return;}
        var mesh=source.get();
        if(mesh.flightOnly()&&entity.isResting()&&!NativeArcGrenadePhases.attachedMesh(entity))return;
        var velocity=mesh.flightOnly()&&entity.isResting()?net.minecraft.world.phys.Vec3.ZERO:entity.getDeltaMovement();
        // MC adapter: source-to-MC remains [y,-z,-x]. The two knife definitions
        // use the actual long blade axis (-Y after conversion, extent .433m),
        // while the shield keeps its original XZ disc plane. These explicit
        // model-frame assignments are not a decoded native flight controller.
        // No cast wrist/grip matrix is applied in this world-space pass.
        var direction=velocity.lengthSqr()>1e-8?velocity.normalize():entity.getLookAngle();
        if(direction.lengthSqr()<1e-8)return;
        var modelForward=source.get().modelForward();
        pose.pushPose();
        try {
            pose.mulPose(new Quaternionf().rotationTo(modelForward,
                new Vector3f((float)direction.x,(float)direction.y,(float)direction.z)));
            var origin=source.get().modelOrigin();pose.translate(-origin.x,-origin.y,-origin.z);
            if(mesh.flightOnly()){

                NativeSkillMeshRenderer.flightBody(pose,buffers,light,mesh,NativeVoidMesh.usesDepth(entity.inventoryHash()));

            }else NativeSkillMeshRenderer.world(pose,buffers,light,mesh);
        }finally{pose.popPose();}
        if(mesh.flightOnly())NativeVoidMesh.render(entity,partialTick,pose);
    }
}
