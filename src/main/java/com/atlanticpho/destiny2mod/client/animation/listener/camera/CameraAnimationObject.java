package com.atlanticpho.destiny2mod.client.animation.listener.camera;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.AnimationListenerSupplier;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.bedrock.ModelRendererWrapper;
import org.joml.Quaternionf;

/** 与 TACZ com.tacz.guns.client.model.listener.camera.CameraAnimationObject 逐字一致。 */
public class CameraAnimationObject implements AnimationListenerSupplier {
    public Quaternionf rotationQuaternion = new Quaternionf(0.0f, 0.0f, 0.0f, 1.0f);
    public ModelRendererWrapper cameraRenderer;

    @Override
    public AnimationListener supplyListeners(String nodeName, ObjectAnimationChannel.ChannelType type) {
        if (!nodeName.equals("camera")) {
            return null;
        }
        if (type.equals(ObjectAnimationChannel.ChannelType.ROTATION)) {
            return new CameraRotateListener(this);
        }
        return null;
    }
}
