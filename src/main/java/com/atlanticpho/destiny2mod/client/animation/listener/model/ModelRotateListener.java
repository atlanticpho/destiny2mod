package com.atlanticpho.destiny2mod.client.animation.listener.model;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.bedrock.ModelRendererWrapper;
import com.atlanticpho.destiny2mod.util.math.MathUtil;
import org.joml.Quaternionf;

/** 与 TACZ com.tacz.guns.client.model.listener.model.ModelRotateListener 逐字一致。 */
public class ModelRotateListener implements AnimationListener {
    private final ModelRendererWrapper rendererWrapper;

    public ModelRotateListener(ModelRendererWrapper rendererWrapper) {
        this.rendererWrapper = rendererWrapper;
    }

    @Override
    public void update(float[] values, boolean blend) {
        if (values.length == 4) {
            values = MathUtil.toEulerAngles(values);
        }
        float x = values[0], y = values[1], z = values[2];
        if (blend) {
            float[] angles = MathUtil.toEulerAngles(this.rendererWrapper.getAdditionalQuaternion());
            x += angles[0];
            y += angles[1];
            z += angles[2];
        }
        MathUtil.toQuaternion(x, y, z, this.rendererWrapper.getAdditionalQuaternion());
    }

    @Override
    public float[] initialValue() {
        return MathUtil.toQuaternion(this.rendererWrapper.getRotateAngleX(), this.rendererWrapper.getRotateAngleY(), this.rendererWrapper.getRotateAngleZ());
    }

    @Override
    public ObjectAnimationChannel.ChannelType getType() {
        return ObjectAnimationChannel.ChannelType.ROTATION;
    }
}
