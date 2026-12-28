package com.atlanticpho.destiny2mod.client.animation.listener.model;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockAnimatedModel;
import com.atlanticpho.destiny2mod.client.bedrock.ModelRendererWrapper;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem;
import javax.annotation.Nullable;

/** 与 TACZ com.tacz.guns.client.model.listener.model.ModelTranslateListener 逐字一致。 */
public class ModelTranslateListener implements AnimationListener {
    private final ModelRendererWrapper rendererWrapper;
    @Nullable
    private final BonesItem bonesItem;

    public ModelTranslateListener(BedrockAnimatedModel model, ModelRendererWrapper rendererWrapper, String nodeName) {
        this.rendererWrapper = rendererWrapper;
        this.bonesItem = model.getShouldRender().contains(rendererWrapper.getModelRenderer()) ? model.getIndexBones().get(nodeName) : null;
    }

    @Override
    public void update(float[] values, boolean blend) {
        if (blend) {
            this.rendererWrapper.addOffsetX(values[0]);
            this.rendererWrapper.addOffsetY(-values[1]);
            this.rendererWrapper.addOffsetZ(values[2]);
        } else {
            this.rendererWrapper.setOffsetX(values[0]);
            this.rendererWrapper.setOffsetY(-values[1]);
            this.rendererWrapper.setOffsetZ(values[2]);
        }
    }

    @Override
    public float[] initialValue() {
        float[] recover = new float[3];
        if (this.bonesItem != null) {
            recover[0] = this.bonesItem.getPivot().get(0) / 16.0f;
            recover[1] = -this.bonesItem.getPivot().get(1) / 16.0f;
            recover[2] = this.bonesItem.getPivot().get(2) / 16.0f;
        } else {
            recover[0] = this.rendererWrapper.getRotationPointX() / 16.0f;
            recover[1] = this.rendererWrapper.getRotationPointY() / 16.0f;
            recover[2] = this.rendererWrapper.getRotationPointZ() / 16.0f;
        }
        return recover;
    }

    @Override
    public ObjectAnimationChannel.ChannelType getType() {
        return ObjectAnimationChannel.ChannelType.TRANSLATION;
    }
}
