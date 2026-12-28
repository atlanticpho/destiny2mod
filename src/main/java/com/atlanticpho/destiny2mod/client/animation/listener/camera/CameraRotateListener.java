package com.atlanticpho.destiny2mod.client.animation.listener.camera;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.util.math.MathUtil;
import org.joml.Quaternionf;

/** 与 TACZ com.tacz.guns.client.model.listener.camera.CameraRotateListener 逐字一致。 */
public class CameraRotateListener implements AnimationListener {
    private final CameraAnimationObject camera;

    public CameraRotateListener(CameraAnimationObject camera) {
        this.camera = camera;
    }

    @Override
    public void update(float[] values, boolean blend) {
        if (values.length == 4) {
            values = MathUtil.toEulerAngles(values);
        }
        float xRot = values[0];
        float yRot = values[1];
        float zRot = -values[2];
        if (blend) {
            float[] q = MathUtil.toQuaternion(xRot, yRot, zRot);
            Quaternionf quaternion = MathUtil.toQuaternion(q);
            MathUtil.blendQuaternion(this.camera.rotationQuaternion, quaternion);
        } else {
            MathUtil.toQuaternion(xRot, yRot, zRot, this.camera.rotationQuaternion);
        }
    }

    @Override
    public float[] initialValue() {
        return MathUtil.toQuaternion(this.camera.cameraRenderer.getRotateAngleX(), this.camera.cameraRenderer.getRotateAngleY(), this.camera.cameraRenderer.getRotateAngleZ());
    }

    @Override
    public ObjectAnimationChannel.ChannelType getType() {
        return ObjectAnimationChannel.ChannelType.ROTATION;
    }
}
