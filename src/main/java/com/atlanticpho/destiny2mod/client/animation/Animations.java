package com.atlanticpho.destiny2mod.client.animation;

import com.atlanticpho.destiny2mod.client.animation.gltf.AccessorModel;
import com.atlanticpho.destiny2mod.client.animation.gltf.AnimationModel;
import com.atlanticpho.destiny2mod.client.animation.gltf.AnimationStructure;
import com.atlanticpho.destiny2mod.client.animation.gltf.NodeModel;
import com.atlanticpho.destiny2mod.client.animation.gltf.accessor.AccessorData;
import com.atlanticpho.destiny2mod.client.animation.gltf.accessor.AccessorFloatData;
import com.atlanticpho.destiny2mod.client.animation.interpolator.InterpolatorUtil;
import com.atlanticpho.destiny2mod.util.math.MathUtil;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nonnull;

/** glTF controller preparation. */
public class Animations {
    public static AnimationController createControllerFromGltf(@Nonnull AnimationStructure structure, @Nonnull AnimationListenerSupplier supplier) {
        ArrayList<ObjectAnimation> prototypes = new ArrayList<>();
        List<AnimationModel> animationModels = structure.getAnimationModels();
        for (AnimationModel animationModel : animationModels) {
            ObjectAnimation animation = new ObjectAnimation(animationModel.getName());
            List<AnimationModel.Channel> channelModels = animationModel.getChannels();
            for (AnimationModel.Channel channelModel : channelModels) {
                ObjectAnimationChannel channel = new ObjectAnimationChannel(ObjectAnimationChannel.ChannelType.valueOf(channelModel.path().toUpperCase(Locale.ENGLISH)));
                AnimationModel.Sampler sampler = channelModel.sampler();
                AnimationModel.Interpolation interpolation = sampler.interpolation();
                NodeModel nodeModel = channelModel.nodeModel();
                channel.interpolator = channel.type.equals(ObjectAnimationChannel.ChannelType.ROTATION) && interpolation.equals(AnimationModel.Interpolation.LINEAR) ? InterpolatorUtil.fromInterpolation(InterpolatorUtil.InterpolatorType.SLERP) : InterpolatorUtil.fromInterpolation(interpolation==AnimationModel.Interpolation.CUBICSPLINE ? InterpolatorUtil.InterpolatorType.SPLINE : InterpolatorUtil.InterpolatorType.valueOf(interpolation.name()));
                channel.node = nodeModel.getName();
                AnimationListener animationListener = supplier.supplyListeners(channel.node, channel.type);
                if (animationListener == null) {
                    continue;
                }
                float[] inverseValue = animationListener.initialValue();
                if (channel.type == ObjectAnimationChannel.ChannelType.ROTATION) {
                    if (inverseValue.length == 3) {
                        inverseValue = MathUtil.toQuaternion(inverseValue[0], inverseValue[1], inverseValue[2]);
                    }
                    inverseValue = MathUtil.inverseQuaternion(inverseValue);
                } else if (channel.type == ObjectAnimationChannel.ChannelType.TRANSLATION) {
                    inverseValue[0] = -inverseValue[0];
                    inverseValue[1] = -inverseValue[1];
                    inverseValue[2] = -inverseValue[2];
                }
                AccessorModel input = sampler.input();
                AccessorData inputData = input.getAccessorData();
                if (!(inputData instanceof AccessorFloatData)) {
                    throw new IllegalArgumentException("Input data is not an AccessorFloatData, but " + inputData.getClass());
                }
                AccessorFloatData inputFloatData = (AccessorFloatData) inputData;
                AccessorModel output = sampler.output();
                AccessorData outputData = output.getAccessorData();
                if (!(outputData instanceof AccessorFloatData)) {
                    throw new IllegalArgumentException("Output data is not an AccessorFloatData, but " + outputData.getClass());
                }
                AccessorFloatData outputFloatData = (AccessorFloatData) outputData;
                int numKeyElements = inputFloatData.getNumElements();
                int numValuesElements = outputFloatData.getNumComponentsPerElement() * (interpolation == AnimationModel.Interpolation.CUBICSPLINE ? 3 : 1);
                float[] keyframeTimeS = new float[numKeyElements];
                float[][] values = new float[numKeyElements][numValuesElements];
                for (int i = 0; i < numKeyElements; ++i) {
                    keyframeTimeS[i] = inputFloatData.get(i);
                    for (int j = 0; j < numValuesElements; ++j) {
                        values[i][j] = outputFloatData.get(i * numValuesElements + j);
                    }
                    if (channel.interpolator instanceof com.atlanticpho.destiny2mod.client.animation.interpolator.Spline) {
                        // glTF keys are incoming tangent, value and outgoing tangent.
                        // Only the value receives the origin translation.
                        var row = values[i];
                        if (channel.type == ObjectAnimationChannel.ChannelType.ROTATION) {
                            for (int j=0; j<12; j+=4) {
                                // Match MathUtil.mulQuaternion's FMA ordering for each glTF spline tuple.
                                float x=-row[j],y=-row[j+1],z=row[j+2],w=row[j+3];
                                var q=inverseValue;
                                row[j]=Math.fma(q[3],x,Math.fma(q[0],w,Math.fma(q[1],z,-q[2]*y)));
                                row[j+1]=Math.fma(q[3],y,Math.fma(-q[0],z,Math.fma(q[1],w,q[2]*x)));
                                row[j+2]=Math.fma(q[3],z,Math.fma(q[0],y,Math.fma(-q[1],x,q[2]*w)));
                                row[j+3]=Math.fma(q[3],w,Math.fma(-q[0],x,Math.fma(-q[1],y,-q[2]*z)));
                            }
                        } else if (channel.type == ObjectAnimationChannel.ChannelType.TRANSLATION) {
                            for(int j=0;j<9;j+=3)row[j]=-row[j];
                            row[3]+=inverseValue[0];row[4]-=inverseValue[1];row[5]+=inverseValue[2];
                        }
                        continue;
                    }
                    if (channel.type == ObjectAnimationChannel.ChannelType.ROTATION) {
                        values[i] = MathUtil.toEulerAngles(values[i]);
                        values[i] = MathUtil.toQuaternion(-values[i][0], -values[i][1], values[i][2]);
                        values[i] = MathUtil.mulQuaternion(inverseValue, values[i]);
                        continue;
                    }
                    if (channel.type != ObjectAnimationChannel.ChannelType.TRANSLATION) {
                        continue;
                    }
                    values[i][0] = -values[i][0] + inverseValue[0];
                    values[i][1] = -(-values[i][1] + inverseValue[1]);
                    values[i][2] = values[i][2] + inverseValue[2];
                }
                channel.content.keyframeTimeS = keyframeTimeS;
                channel.content.values = values;
                channel.interpolator.compile(channel.content);
                animation.addChannel(channel);
            }
            prototypes.add(animation);
        }
        return new AnimationController(prototypes, supplier);
    }
}
