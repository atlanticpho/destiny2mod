package com.atlanticpho.destiny2mod.client.bedrock.functional;

import com.atlanticpho.destiny2mod.api.TimelessAPI;
import com.atlanticpho.destiny2mod.api.item.IAttachment;
import com.atlanticpho.destiny2mod.api.item.attachment.AttachmentType;
import com.atlanticpho.destiny2mod.api.modifier.JsonProperty;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockGunModel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockModel;
import com.atlanticpho.destiny2mod.client.bedrock.IFunctionalRenderer;
import com.atlanticpho.destiny2mod.client.bedrock.SlotModel;
import com.atlanticpho.destiny2mod.client.resource.GunDisplayInstance;
import com.atlanticpho.destiny2mod.client.resource.pojo.display.gun.MuzzleFlash;
import com.atlanticpho.destiny2mod.resource.modifier.custom.SilenceModifier;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import it.unimi.dsi.fastutil.Pair;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.joml.Matrix3f;
import org.joml.Matrix3fc;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

/**
 * 与 TACZ com.tacz.guns.client.model.functional.MuzzleFlashRender 一致。
 * 裁剪：OculusCompat.isRenderShadow()（Oculus 兼容层未移植，恒 false）。
 * 1.21.1 适配：last()/normal()/pose()、RenderType.entityCutout/energySwirl、SlotModel.renderToBuffer 5 参。
 */
public class MuzzleFlashRender implements IFunctionalRenderer {
    private static final SlotModel MUZZLE_FLASH_MODEL = new SlotModel(true);
    private static final long TIME_RANGE = 50L;
    public static boolean isSelf = false;
    private static long shootTimeStamp = -1L;
    private static boolean muzzleFlashStartMark = false;
    private static float muzzleFlashRandomRotate = 0.0f;

    private final BedrockGunModel bedrockGunModel;

    public MuzzleFlashRender(BedrockGunModel bedrockGunModel) {
        this.bedrockGunModel = bedrockGunModel;
    }

    public static void onShoot() {
        com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.onShoot();
        shootTimeStamp = System.currentTimeMillis();
        muzzleFlashStartMark = true;
        muzzleFlashRandomRotate = (float) (Math.random() * 360.0);
    }

    private static void renderMuzzleFlash(GunDisplayInstance display, PoseStack poseStack, BedrockModel bedrockModel, long time) {
        MuzzleFlash muzzleFlash = display.getMuzzleFlash();
        if (muzzleFlash == null) {
            return;
        }
        // 每帧记录枪口位姿：开火后的 50ms 内骨骼动画与玩家视角都在变化，
        // 若只在开火瞬间记录一次，火光会停在旧位置脱离枪口（表现为乱飞）。
        var normal=new Matrix3f(poseStack.last().normal());
        var pose=new Matrix4f(poseStack.last().pose());
        float rotation=muzzleFlashRandomRotate;
        bedrockModel.delegateRender((transformType1,light,overlay)->doRender(light,overlay,muzzleFlash,time,normal,pose,rotation));
    }

    private static void doRender(int light,int overlay,MuzzleFlash muzzleFlash,long time,Matrix3f muzzleFlashNormal,Matrix4f muzzleFlashPose,float muzzleFlashRandomRotate) {
            if(muzzleFlash.getTexture().getPath().contains("sunshot_muzzle")) {
                var buffers=com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers();
                // 叠加发光。sunshot_muzzle.png 的黑底本来就是 alpha≈0，因此光影下（叠加失效、黑底不贡献）
                // 也不会出现黑板；不要再加「换程序/裁剪/跳过」之类的兜底（已试过，观感更差）。
                var type=RenderType.eyes(muzzleFlash.getTexture());
                var pose=new PoseStack();
                pose.last().pose().mul(muzzleFlashPose);pose.last().normal().mul(muzzleFlashNormal);
                float size=muzzleFlash.getScale()*(.8f+.2f*(float)Math.sin(time*.1))*Math.max(0,1-time/65f);
                for(int plane=0;plane<2;plane++){
                    pose.pushPose();pose.mulPose(Axis.YP.rotationDegrees(plane*80));pose.scale(size,size,size);
                    pose.mulPose(Axis.ZP.rotationDegrees(muzzleFlashRandomRotate));pose.translate(0,-1,0);
                    MUZZLE_FLASH_MODEL.renderToBuffer(pose,buffers.getBuffer(type),0xf000f0,overlay,0xffffffff);pose.popPose();
                }
                buffers.endBatch(type);return;
            }
            float scale = 0.5f * muzzleFlash.getScale();
            float scaleTime = 25.0f;
            scale = time < scaleTime ? scale * ((float) time / scaleTime) : scale;
            MultiBufferSource.BufferSource multiBufferSource = com.atlanticpho.destiny2mod.client.render.GunHandRenderContext.buffers();
            PoseStack poseStack2 = new PoseStack();
            poseStack2.last().normal().mul(muzzleFlashNormal);
            poseStack2.last().pose().mul(muzzleFlashPose);
            poseStack2.pushPose();
            poseStack2.scale(scale, scale, scale);
            poseStack2.mulPose(Axis.ZP.rotationDegrees(muzzleFlashRandomRotate));
            poseStack2.translate(0.0f, -1.0f, 0.0f);
            RenderType renderTypeBg = RenderType.entityCutout(muzzleFlash.getTexture());
            MUZZLE_FLASH_MODEL.renderToBuffer(poseStack2, multiBufferSource.getBuffer(renderTypeBg), light, overlay, 0xFFFFFFFF);
            poseStack2.popPose();
            poseStack2.pushPose();
            poseStack2.scale(scale / 2.0f, scale / 2.0f, scale / 2.0f);
            poseStack2.mulPose(Axis.ZP.rotationDegrees(muzzleFlashRandomRotate));
            // 与层1 对齐：本层在半缩放坐标系，translate 需 ×2 抵消（原 -0.9 实际偏移半格 → 视觉上第二团火光错位到另一根枪管）
            poseStack2.translate(0.0, -2.0, 0.0);
            // 亮层：叠加混合（贴图黑底 alpha≈0，光影下同样不会变黑板）
            RenderType renderTypeLight = RenderType.energySwirl(muzzleFlash.getTexture(), 1.0f, 1.0f);
            MUZZLE_FLASH_MODEL.renderToBuffer(poseStack2, multiBufferSource.getBuffer(renderTypeLight), light, overlay, 0xFFFFFFFF);
            poseStack2.popPose();
    }

    @Override
    public void render(PoseStack poseStack, VertexConsumer vertexBuffer, ItemDisplayContext transformType, int light, int overlay) {
        if (!isSelf) {
            return;
        }

        long time = System.currentTimeMillis() - shootTimeStamp;
        com.atlanticpho.destiny2mod.client.render.NativeMuzzleFlash.enqueue(this.bedrockGunModel.getCurrentGunItem(),poseStack,this.bedrockGunModel);
        if (time > 50L) {
            return;
        }
        ItemStack currentGunItem = this.bedrockGunModel.getCurrentGunItem();
        TimelessAPI.getGunDisplay(currentGunItem).ifPresent(display -> {
            ItemStack muzzleAttachment = this.bedrockGunModel.getCurrentAttachmentItem().get(AttachmentType.MUZZLE);
            IAttachment iAttachment = IAttachment.getIAttachmentOrNull(muzzleAttachment);
            if (iAttachment != null) {
                ResourceLocation attachmentId = iAttachment.getAttachmentId(muzzleAttachment);
                TimelessAPI.getCommonAttachmentIndex(attachmentId).ifPresent(index -> {
                    Map<String, JsonProperty<?>> modifier = index.getData().getModifier();
                    if (modifier.containsKey(SilenceModifier.ID) && modifier.get(SilenceModifier.ID).getValue() instanceof Pair && (Boolean) ((Pair<?, ?>) modifier.get(SilenceModifier.ID).getValue()).right()) {
                        return;
                    }
                    MuzzleFlashRender.renderMuzzleFlash(display, poseStack, this.bedrockGunModel, time);
                });
            } else {
                MuzzleFlashRender.renderMuzzleFlash(display, poseStack, this.bedrockGunModel, time);
            }
        });
    }
}
