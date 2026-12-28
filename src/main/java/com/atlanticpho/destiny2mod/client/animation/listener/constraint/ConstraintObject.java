package com.atlanticpho.destiny2mod.client.animation.listener.constraint;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.AnimationListenerSupplier;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.client.bedrock.BedrockPart;
import com.atlanticpho.destiny2mod.client.bedrock.pojo.BonesItem;
import javax.annotation.Nullable;
import org.joml.Vector3f;

/** 与 TACZ com.tacz.guns.client.model.listener.constraint.ConstraintObject 逐字一致。 */
public class ConstraintObject implements AnimationListenerSupplier {
    public Vector3f translationConstraint = new Vector3f(0.0f, 0.0f, 0.0f);
    public Vector3f rotationConstraint = new Vector3f(0.0f, 0.0f, 0.0f);
    public BedrockPart node;
    public BonesItem bonesItem;

    @Override
    @Nullable
    public AnimationListener supplyListeners(String nodeName, ObjectAnimationChannel.ChannelType type) {
        if (!nodeName.equals("constraint")) {
            return null;
        }
        if (type.equals(ObjectAnimationChannel.ChannelType.ROTATION)) {
            return new ConstraintRotateListener(this);
        }
        if (type.equals(ObjectAnimationChannel.ChannelType.TRANSLATION)) {
            return new ConstraintTranslateListener(this);
        }
        return null;
    }
}
