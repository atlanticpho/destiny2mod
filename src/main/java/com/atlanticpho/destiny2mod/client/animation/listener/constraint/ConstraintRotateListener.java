package com.atlanticpho.destiny2mod.client.animation.listener.constraint;

import com.atlanticpho.destiny2mod.client.animation.AnimationListener;
import com.atlanticpho.destiny2mod.client.animation.ObjectAnimationChannel;
import com.atlanticpho.destiny2mod.util.math.MathUtil;

/** 与 TACZ com.tacz.guns.client.model.listener.constraint.ConstraintRotateListener 逐字一致。 */
public class ConstraintRotateListener implements AnimationListener {
    private final ConstraintObject constraint;

    public ConstraintRotateListener(ConstraintObject constraint) {
        this.constraint = constraint;
    }

    @Override
    public void update(float[] values, boolean blend) {
        if (values.length == 4) {
            values = MathUtil.toEulerAngles(values);
        }
        if (blend) {
            this.constraint.rotationConstraint.set((float) Math.max(this.constraint.rotationConstraint.x(), MathUtil.toDegreePositive(values[0])), (float) Math.max(this.constraint.rotationConstraint.y(), MathUtil.toDegreePositive(values[1])), (float) Math.max(this.constraint.rotationConstraint.z(), MathUtil.toDegreePositive(values[2])));
        } else {
            this.constraint.rotationConstraint.set((float) MathUtil.toDegreePositive(values[0]), (float) MathUtil.toDegreePositive(values[1]), (float) MathUtil.toDegreePositive(values[2]));
        }
    }

    @Override
    public float[] initialValue() {
        return MathUtil.toQuaternion(this.constraint.node.xRot, this.constraint.node.yRot, this.constraint.node.zRot);
    }

    @Override
    public ObjectAnimationChannel.ChannelType getType() {
        return ObjectAnimationChannel.ChannelType.ROTATION;
    }
}
