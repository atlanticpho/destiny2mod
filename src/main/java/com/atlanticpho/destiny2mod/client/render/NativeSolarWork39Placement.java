package com.atlanticpho.destiny2mod.client.render;

import java.util.ArrayList;
import java.util.List;

/** Original1EE5D0 normal element path for the owned category0 resource AD20. */
final class NativeSolarWork39Placement {
    private static final float HALF = 0.5f;
    private static final float EPSILON = Float.intBitsToFloat(0x38d1b717);
    private static final float RANGE_EPSILON = Float.intBitsToFloat(0x3c23d70a);
    private static final float DEGREES = Float.intBitsToFloat(0x3c8efa35);
    private static final float THIRD = Float.intBitsToFloat(0x3eaaaaab);
    private static final float TENTH = Float.intBitsToFloat(0x3dcccccd);
    private static final float TAU = Float.intBitsToFloat(0x40c90fdb);

    /** Original SSE estimate and float CRT imports. No double Math substitutes. */
    interface SourceMath {
        float reciprocalSqrtEstimate(float value);
        float tangent(float value);
        float arcCosine(float value);
        float power(float value, float exponent);
        float arcTangent2(float y, float x);
    }

    record View(float[] worldPosition, float[] cameraPosition, float[] camera10To40,
                float[] camera50To80, float[] scene40600, float camera128,
                float sourceAspect, float sourceRotationScale, float sourceVisibility,
                float originalDepthScale, float remainingRatio, float opacity,
                boolean sourceFlag, boolean scene3E8FC) {
        View {
            worldPosition = copy(worldPosition, 4);
            cameraPosition = copy(cameraPosition, 4);
            camera10To40 = copy(camera10To40, 16);
            camera50To80 = copy(camera50To80, 16);
            scene40600 = copy(scene40600, 3);
        }
    }

    record PlacedElement(NativeSolarWork39.Element source, NativeSolarWork39.Draw draw) {}

    private NativeSolarWork39Placement() {}

    /** Shared1EE78C/1EE7D0/1EEB97 gates, also used by the original occlusion draw branch. */
    static boolean ownedRangeAndForwardAdmitted(View view,float[] main,SourceMath math) {
        float[] delta=new float[4];
        for(int i=0;i<4;i++)delta[i]=view.cameraPosition[i]-view.worldPosition[i];
        float squared=squaredLength(delta),reciprocal=reciprocalLength(squared,math);
        float distance=reciprocal==Float.POSITIVE_INFINITY?0.0f:reciprocal*squared;
        if(!(rangeWeight(distance,main[16],main[17],main[18],main[19])>0.0f))return false;
        float[] direction=new float[4];
        for(int i=0;i<4;i++)direction[i]=reciprocal==Float.POSITIVE_INFINITY?0.0f:reciprocal*delta[i];
        return multiplySourceView(direction,view.camera10To40)[2]>EPSILON;
    }

    /**
     * Called only after the source type24 admission/visibility gates and for its
     * normal material pass. main holds six evaluated AD1C rows; elementRows are
     * the three seven-row source buffers in AD20 order. No absent provider is
     * assigned a value here. In particular the scene occlusion factor comes
     * from the actual per-view source consumer, not a constant visible default.
     */
    static List<PlacedElement> normalElements(View view, float[] main,
                                            float[][] elementRows, SourceMath math) {
        return normalElements(view,main,elementRows,math,NativeSolarWork39.elements());
    }
    static List<PlacedElement> normalElements(View view,float[] main,float[][] elementRows,SourceMath math,
                                            NativeSolarWork39.Element[] sources) {
        if (view == null || math == null || main == null || main.length != 24
                || elementRows == null || sources == null || elementRows.length != sources.length)
            throw new IllegalArgumentException("Complete original type24 inputs required");
        for (float[] row : elementRows) {
            if (row == null || row.length != 28)
                throw new IllegalArgumentException("Original seven-row element buffer required");
        }
        List<PlacedElement> result = new ArrayList<>();
        float[] delta = new float[4];
        for (int i = 0; i < 4; i++) delta[i] = view.cameraPosition[i] - view.worldPosition[i];
        float squaredDistance = squaredLength(delta);
        float reciprocal = reciprocalLength(squaredDistance, math);
        float[] direction = new float[4];
        for (int i = 0; i < 4; i++)
            direction[i] = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : reciprocal * delta[i];
        float distance = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : reciprocal * squaredDistance;
        float rangeWeight = rangeWeight(distance, main[16], main[17], main[18], main[19]);
        if (!(rangeWeight > 0.0f)) return result;
        float[] projected = multiplySourceView(direction, view.camera10To40);
        float forward = projected[2];
        // 1EEB97 precedes angle evaluation and screen divide in the source.
        if (!(forward > EPSILON)) return result;
        float cosine = -1.0f;
        if (forward - cosine >= 0.0f) cosine = forward;
        if (cosine - 1.0f >= 0.0f) cosine = 1.0f;
        float angle = math.arcCosine(cosine);
        float size = main[3];
        if (main[12] > 0.0f) {
            float t = branchClamp(distance / main[12]);
            size = interpolate(size * main[15], size, t);
        }
        size *= view.originalDepthScale;
        float screenX = projected[0] / forward;
        float screenY = projected[1] / forward;
        float visibility = cosine * cosine;
        visibility *= view.sourceVisibility;
        if (!(visibility > 0.0f)) return result;
        visibility *= rangeWeight;
        float tangent = math.tangent(view.camera128 * HALF);
        float scale = tangent / view.sourceAspect;
        if(sources.length!=elementRows.length)throw new IllegalArgumentException("Actual selected flare element rows required");
        for (int index = 0; index < elementRows.length; index++) {
            float[] p = elementRows[index];
            if (!(p[5] > angle)) continue;
            float positionX = ((p[2] - 1.0f) * size + 1.0f) * screenX;
            float positionY = ((p[3] - 1.0f) * size + 1.0f) * screenY;
            float rotation = p[9] * view.sourceRotationScale;
            rotation *= TENTH;
            rotation += 0.0f;
            rotation += (screenX + 2.0f) * p[24];
            rotation += (screenY + 2.0f) * p[25];
            if (p[18] > 0.0f && p[19] > 0.0f) {
                float axisX = screenX * p[2];
                float axisY = screenY * p[3];
                rotation += math.arcTangent2(axisX * p[18], axisY * p[19]) / TAU;
            }
            float displacement = length(positionX - screenX, positionY - screenY, math);
            float sizeT = branchClamp(math.power(displacement, p[6]));
            float widthWeight = interpolate(p[12], p[14], sizeT);
            float heightWeight = interpolate(p[13], p[15], sizeT);
            float intensityT = branchClamp(math.power(displacement, p[7]));
            float intensity = interpolate(p[16], p[17], intensityT);
            float centerDistance = length(positionX, positionY, math);
            float centerSize = interpolate(p[22], 1.0f,
                    branchClamp(math.power(centerDistance, p[23])));
            float width = p[0] * size;
            float height = p[1] * size;
            width *= widthWeight;
            height *= heightWeight;
            width *= centerSize;
            height *= centerSize;
            width *= scale;
            height *= scale;
            float centerIntensity = interpolate(p[20], 1.0f,
                    branchClamp(math.power(centerDistance, p[21])));
            intensity *= angularWeight(p[4], p[5], angle);
            float opacity = main[23] > 0.0f ? view.opacity : 1.0f;
            centerIntensity *= intensity;
            centerIntensity *= opacity;
            float colour = centerIntensity * visibility;
            float mean = (colour * THIRD + colour * THIRD) + colour * THIRD;
            if (!view.scene3E8FC && mean > 0.0f) {
                result.add(new PlacedElement(sources[index], new NativeSolarWork39.Draw(
                        width, height, new float[]{positionX, positionY},
                        new float[]{p[26] * size, p[27] * size},
                        new float[]{colour, colour, colour, 0.0f}, rotation, 0.0f, p[8],
                        view.remainingRatio, view.opacity, view.scene40600,
                        view.camera50To80, view.sourceFlag)));
            }
        }
        return result;
    }

    /** 1FF4D0, including the original degree-to-radian multiply and branches. */
    static float angularWeight(float sourceWidthDegrees, float sourceLimitDegrees, float angle) {
        float width = sourceWidthDegrees * DEGREES;
        float limit = sourceLimitDegrees * DEGREES;
        if (!(angle > limit - width)) return 1.0f;
        float value = (limit - angle) / width;
        if (!(value - 0.0f >= 0.0f)) value = 0.0f;
        return value - 1.0f >= 0.0f ? 1.0f : value;
    }

    /** 1FEE80 range consumer: near rise multiplied by far fall. */
    static float rangeWeight(float distance, float nearStart, float nearEnd,
                             float farStart, float farEnd) {
        float farSpan = farEnd - farStart;
        if (RANGE_EPSILON - farSpan >= 0.0f) farSpan = RANGE_EPSILON;
        float far = branchClamp(1.0f - (distance - farStart) / farSpan);
        float nearSpan = nearEnd - nearStart;
        float denominator = RANGE_EPSILON;
        if (!(RANGE_EPSILON - nearSpan >= 0.0f)) denominator = nearSpan;
        float near = branchClamp((distance - nearStart) / denominator);
        return near * far;
    }

    /**
     * 1FE530 for actual AD20 category0/flag8=true. Camera680..6F0 is a source
     * matrix pair. The divisor mask uses original CRT-initialized globals:
     * 302F980=(-1,-1,-1,-1), 302F920=(0.0001,0.0001,0.0001,0.0001).
     */
    static float ownedDepthScale(float[] worldPosition, float[] camera680To6B0,
                                 float[] camera6C0To6F0, float[] main) {
        float[] position=worldPosition;
        float[] first=camera680To6B0;
        float[] second=camera6C0To6F0;
        if (main == null || main.length != 24)
            throw new IllegalArgumentException("Original six-row main buffer required");
        float near = main[8], far = main[9];
        if (!(far >= 0.0f) || !(near >= 0.0f) || !(far >= near)) return 1.0f;
        near += Float.intBitsToFloat(0x3a83126f);
        far += Float.intBitsToFloat(0x3a83126f);
        float[] inFirst = multiplySourceView(new float[]{position[0],position[1],position[2],1}, first);
        return depthScale(inFirst,second,near,far,sourceProjectedZ(inFirst[0], inFirst[1], inFirst[2], second, true));
    }
    private static float depthScale(float[] inFirst,float[] second,float near,float far,float currentZ){
        float distance=-inFirst[2];
        if (distance > far) {
            // Upper branch1FE699 adds (x+y)+(z+w), preserving that source grouping.
            return currentZ / sourceProjectedZ(inFirst[0], inFirst[1], -far, second, true);
        }
        if (distance > near) return 1.0f;
        // Lower branch1FE706 adds (z+w)+(x+y).
        return currentZ / sourceProjectedZ(inFirst[0], inFirst[1], -near, second, false);
    }

    /** 1FF2D0's query scale uses the fixed source camera-space z=-40 in its numerator. */
    static float ownedQueryDepthScale(float[] worldPosition, float[] camera680To6B0,
                                      float[] camera6C0To6F0, float[] main) {
        float[] position=worldPosition;
        float[] first=camera680To6B0;
        float[] second=camera6C0To6F0;
        if (main == null || main.length != 24)
            throw new IllegalArgumentException("Original six-row main buffer required");
        if (!(main[9] >= 0.0f) || !(main[8] >= 0.0f) || !(main[9] >= main[8])) return 1.0f;
        float[] inFirst = multiplySourceView(new float[]{position[0],position[1],position[2],1}, first);
        float fixedZ = sourceProjectedZ(inFirst[0], inFirst[1], -40.0f, second, true);
        float originalZ = sourceProjectedZ(inFirst[0], inFirst[1], inFirst[2], second, true);
        float scale=depthScale(inFirst,second,main[8]+Float.intBitsToFloat(0x3a83126f),main[9]+Float.intBitsToFloat(0x3a83126f),originalZ);
        return scale * (fixedZ / originalZ);
    }

    private static float sourceProjectedZ(float x, float y, float z, float[] matrix, boolean xyFirst) {
        float xyZ = x * matrix[2] + y * matrix[6];
        float zwZ = z * matrix[10] + matrix[14];
        float xyW = x * matrix[3] + y * matrix[7];
        float zwW = z * matrix[11] + matrix[15];
        float projectedZ = xyFirst ? xyZ + zwZ : zwZ + xyZ;
        float w = xyFirst ? xyW + zwW : zwW + xyW;
        float negativeW = 0.0f - w;
        float positiveW = negativeW * -1.0f;
        float magnitude = negativeW > positiveW ? negativeW : positiveW; // SSE maxps
        return magnitude <= EPSILON ? 0.0f : projectedZ / w;
    }

    /** Original1EF483 auxiliary pass; null means the actual source branch emits no draw. */
    static NativeSolarWork39.AuxiliaryDraw auxiliaryElement(View view, float[] main,
                                    SourceMath math, boolean sceneResource49E8cPresent) {
        if (view == null || math == null || main == null || main.length != 24)
            throw new IllegalArgumentException("Complete original auxiliary inputs required");
        if (!sceneResource49E8cPresent) return null;
        float[] delta = new float[4];
        for (int i = 0; i < 4; i++) delta[i] = view.cameraPosition[i] - view.worldPosition[i];
        float squared = squaredLength(delta);
        float reciprocal = reciprocalLength(squared, math);
        float distance = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : reciprocal * squared;
        float range = rangeWeight(distance, main[16], main[17], main[18], main[19]);
        if (!(range > 0.0f)) return null;
        float[] direction = new float[4];
        for (int i = 0; i < 4; i++)
            direction[i] = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : reciprocal * delta[i];
        float[] projected = multiplySourceView(direction, view.camera10To40);
        float forward = projected[2];
        if (!(forward > EPSILON)) return null;
        float cosine = forward - (-1.0f) >= 0.0f ? forward : -1.0f;
        if (cosine - 1.0f >= 0.0f) cosine = 1.0f;
        float angle = math.arcCosine(cosine);
        if (!(main[21] > angle)) return null;
        float size = main[3];
        if (main[12] > 0.0f)
            size = interpolate(size * main[15], size, branchClamp(distance / main[12]));
        size *= view.originalDepthScale;
        float visibility = cosine * cosine;
        visibility *= view.sourceVisibility;
        if (!(visibility > 0.0f)) return null;
        visibility *= range;
        float intensity = angularWeight(main[22], main[21], angle) * visibility;
        float limitedSize = size - 1.0f >= 0.0f ? 1.0f : size;
        intensity *= limitedSize;
        float[] colour = {main[0] * intensity, main[1] * intensity, main[2] * intensity, 0};
        float mean = (colour[1] * THIRD + colour[0] * THIRD) + colour[2] * THIRD;
        if (!(mean > 0.0f)) return null;
        float radius = main[20] * size;
        radius *= math.tangent(view.camera128 * HALF) / view.sourceAspect;
        return new NativeSolarWork39.AuxiliaryDraw(radius,
                new float[]{projected[0] / forward, projected[1] / forward}, colour, view.camera50To80);
    }

    private static float[] multiplySourceView(float[] input, float[] matrix) {
        float[] result = new float[4];
        for (int i = 0; i < 4; i++) {
            float zw = input[3] * matrix[12+i] + input[2] * matrix[8+i];
            float yx = input[1] * matrix[4+i] + input[0] * matrix[i];
            result[i] = zw + yx;
        }
        return result;
    }

    private static float squaredLength(float[] xyz) {
        float yx = xyz[1] * xyz[1] + xyz[0] * xyz[0];
        return yx + xyz[2] * xyz[2];
    }

    private static float reciprocalLength(float squared, SourceMath math) {
        float seed = math.reciprocalSqrtEstimate(squared);
        float product = seed * seed;
        product *= HALF * squared;
        float refined = HALF - product;
        refined *= seed;
        refined += seed;
        return Float.isNaN(refined) ? seed : refined;
    }

    private static float length(float x, float y, SourceMath math) {
        float squared = y*y+x*x;
        float reciprocal = reciprocalLength(squared, math);
        return reciprocal == Float.POSITIVE_INFINITY ? 0.0f : squared * reciprocal;
    }

    private static float interpolate(float a, float b, float t) { return (b - a) * t + a; }

    private static float branchClamp(float value) {
        if (!(value - 0.0f >= 0.0f)) value = 0.0f;
        if (!(value - 1.0f < 0.0f)) value = 1.0f;
        return value;
    }

    private static float[] copy(float[] value, int size) {
        if (value == null || value.length != size)
            throw new IllegalArgumentException("Original view vector shape required");
        return value.clone();
    }
}
