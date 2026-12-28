package com.atlanticpho.destiny2mod.client.bedrock.functional;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IGun;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockAmmoModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.IFunctionalRenderer;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.index.ClientGunIndex;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.ShellEjection;
import com.atlanticpho.destiny2mod.resource.pojo.data.gun.GunData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.concurrent.ConcurrentLinkedDeque;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3f;

/**
 * 与 TACZ com.tacz.guns.client.model.functional.ShellRender 一致。
 * 裁剪：OculusCompat.isRenderShadow()（Oculus 兼容层未移植，恒 false）。
 * 1.21.1 适配：last()/normal()/pose()、RenderType.entityCutout。
 */
public class ShellRender implements IFunctionalRenderer {
    private final ConcurrentLinkedDeque<Data> SHELL_QUEUE = new ConcurrentLinkedDeque<>();
    public static boolean isSelf = false;
    private final BedrockGunModel bedrockGunModel;

    public ShellRender(BedrockGunModel bedrockGunModel) {
        this.bedrockGunModel = bedrockGunModel;
    }

    public void addShell(ShellEjection ejection) {
        checkShellQueue((long)(ejection.getLivingTime() * 1000f));
        Vector3f randomVelocity = ejection.getRandomVelocity();
        double xRandom = Math.random() * randomVelocity.x();
        double yRandom = Math.random() * randomVelocity.y();
        double zRandom = Math.random() * randomVelocity.z();
        Vector3f vector3f = new Vector3f((float) xRandom, (float) yRandom, (float) zRandom);
        this.SHELL_QUEUE.offerLast(new Data(System.currentTimeMillis(), vector3f));
    }

    private void renderShell(GunDisplayInstance display, GunData gunData, PoseStack poseStack, BedrockGunModel gunModel) {
        ShellEjection shellEjection = display.getShellEjection();
        if (shellEjection == null) {
            this.SHELL_QUEUE.clear();
            return;
        }
        checkShellQueue((long)(shellEjection.getLivingTime() * 1000f));
        if (SHELL_QUEUE.isEmpty()) return;
        TimelessAPI.getClientAmmoIndex(gunData.getAmmoId()).ifPresent(ammoIndex -> {
            BedrockAmmoModel model = ammoIndex.getShellModel();
            if (model == null) {
                return;
            }
            ResourceLocation location = ammoIndex.getShellTextureLocation();
            if (location == null) {
                return;
            }
            Vector3f initialVelocity = shellEjection.getInitialVelocity();
            Vector3f acceleration = shellEjection.getAcceleration();
            Vector3f angularVelocity = shellEjection.getAngularVelocity();
            for (Data data : this.SHELL_QUEUE) {
                if (data.normal != null || data.pose != null) continue;
                data.normal = new Matrix3f(poseStack.last().normal());
                data.pose = new Matrix4f(poseStack.last().pose());
            }
            gunModel.delegateRender((transformType1, light, overlay) -> this.SHELL_QUEUE.forEach(data -> this.renderSingleShell(transformType1, light, overlay, data, initialVelocity, acceleration, angularVelocity, model, location)));
        });
    }

    private void renderSingleShell(ItemDisplayContext transformType, int light, int overlay, Data data, Vector3f initialVelocity, Vector3f acceleration, Vector3f angularVelocity, BedrockAmmoModel model, ResourceLocation location) {
        if (data.normal == null && data.pose == null) {
            return;
        }
        PoseStack poseStack2 = new PoseStack();
        poseStack2.last().normal().mul(data.normal);
        poseStack2.last().pose().mul(data.pose);
        long remindTime = System.currentTimeMillis() - data.timeStamp;
        double time = (double) remindTime / 1000.0;
        Vector3f randomOffset = data.randomOffset;
        double x = (initialVelocity.x() + randomOffset.x()) * time + 0.5 * acceleration.x() * time * time;
        double y = (initialVelocity.y() + randomOffset.y()) * time + 0.5 * acceleration.y() * time * time;
        double z = (initialVelocity.z() + randomOffset.z()) * time + 0.5 * acceleration.z() * time * time;
        poseStack2.translate(-x, -y, z);
        double xw = time * angularVelocity.x();
        double yw = time * angularVelocity.y();
        double zw = time * angularVelocity.z();
        poseStack2.mulPose(Axis.XN.rotationDegrees((float) xw));
        poseStack2.mulPose(Axis.YN.rotationDegrees((float) yw));
        poseStack2.mulPose(Axis.ZP.rotationDegrees((float) zw));
        poseStack2.translate(0.0, -1.5, 0.0);
        model.render(poseStack2, transformType, RenderType.entityCutout(location), light, overlay);
    }

    private void checkShellQueue(long lifeTime) {
        long now = System.currentTimeMillis();
        Data oldest;
        while ((oldest = SHELL_QUEUE.peekFirst()) != null && now - oldest.timeStamp > lifeTime)
            SHELL_QUEUE.removeFirstOccurrence(oldest);
    }

    @Override
    public void render(PoseStack poseStack, VertexConsumer vertexBuffer, ItemDisplayContext transformType, int light, int overlay) {
        if (!isSelf) {
            return;
        }
        ItemStack currentGunItem = this.bedrockGunModel.getCurrentGunItem();
        IGun iGun = IGun.getIGunOrNull(currentGunItem);
        if (iGun == null) {
            return;
        }
        GunData gunData = TimelessAPI.getClientGunIndex(iGun.getGunId(currentGunItem)).map(ClientGunIndex::getGunData).orElse(null);
        if (gunData == null) {
            return;
        }
        TimelessAPI.getGunDisplay(currentGunItem).ifPresent(display -> this.renderShell(display, gunData, poseStack, this.bedrockGunModel));
    }

    /** 与 TACZ ShellRender$Data 逐字一致。 */
    public static class Data {
        public final long timeStamp;
        public final Vector3f randomOffset;
        public Matrix3f normal = null;
        public Matrix4f pose = null;

        public Data(long timeStamp, Vector3f randomOffset) {
            this.timeStamp = timeStamp;
            this.randomOffset = randomOffset;
        }
    }
}
