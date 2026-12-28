package com.atlanticpho.destiny2mod.client.render;


/** Original type24 occlusion mesh/radius/expected coverage. Source only; no fallback quad. */
final class NativeSolarWork39Query {
    private static final float PI = Float.intBitsToFloat(0x40490fdb);

    interface SourceMath extends NativeSolarWork39Placement.SourceMath,
            NativeSolarWork39Visibility.SourceSquareRoot {
        float sine(float value);
        float cosine(float value);
    }

    private NativeSolarWork39Query() {}

    record Coverage(float radius, int unsignedSamples) {}

    /**
     * Owned category0 branch of1FD690. All four lanes are retained until the
     * original x/y/z length reduction; no assumed camera-position fourth lane.
     * The caller supplies actual source680..6F0 and current evaluated main rows.
     */
    static Coverage ownedCoverage(float[] worldPoint, float[] cameraPosition,
                                  float[] camera10To40, float[] camera50To80,
                                  float[] camera680To6B0, float[] camera6C0To6F0,
                                  float camera128, float[] main, int width, int height,
                                  SourceMath math) {
        require(worldPoint, 4); require(cameraPosition, 4);
        require(camera10To40, 16); require(camera50To80, 16);
        require(camera680To6B0, 16); require(camera6C0To6F0, 16);
        require(main, 24);
        if (math == null) throw new IllegalArgumentException("Original float math required");
        float[] delta = new float[4];
        for (int i = 0; i < 4; i++) delta[i] = cameraPosition[i] - worldPoint[i];
        float squared = (delta[1] * delta[1] + delta[0] * delta[0]) + delta[2] * delta[2];
        float seed = math.reciprocalSqrtEstimate(squared);
        float product = seed * seed;
        product *= 0.5f * squared;
        float reciprocal = 0.5f - product;
        reciprocal *= seed;
        reciprocal += seed;
        if (Float.isNaN(reciprocal)) reciprocal = seed;
        float[] direction = new float[4];
        for (int i = 0; i < 4; i++)
            direction[i] = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : delta[i] * reciprocal;
        float distance = reciprocal == Float.POSITIVE_INFINITY ? 0.0f : squared * reciprocal;
        float[] inView = project(direction, camera10To40, true);
        float[] worldInView = project(worldPoint, camera10To40, false);
        float screenX = inView[0] / inView[2], screenY = inView[1] / inView[2];
        float depthScale = NativeSolarWork39Placement.ownedQueryDepthScale(
                new float[]{worldPoint[0], worldPoint[1], worldPoint[2]},
                camera680To6B0, camera6C0To6F0, main);
        float radius = radius(main, distance, depthScale, math.tangent(camera128 * 0.5f), worldInView[2]);
        float[] center = project(new float[]{screenX, screenY, 1, 0}, camera50To80, true);
        float offset = Math.abs(radius / worldInView[2]);
        float[] corner = project(new float[]{screenX + offset, screenY + offset, 1, 0}, camera50To80, true);
        int samples = expectedUnsignedSamples(center[0], center[1],
                Math.abs(corner[0] - center[0]), Math.abs(corner[1] - center[1]), width, height, math);
        return new Coverage(radius, samples);
    }

    private static float[] project(float[] vector, float[] matrix, boolean xyFirst) {
        float[] result = new float[4];
        for (int lane = 0; lane < 4; lane++) {
            float xy = vector[0] * matrix[lane] + vector[1] * matrix[4 + lane];
            float zw = vector[2] * matrix[8 + lane] + vector[3] * matrix[12 + lane];
            result[lane] = xyFirst ? xy + zw : zw + xy;
        }
        return result;
    }

    /**1EF681 calls1FFB10 with1FE530's depth scale, without1FF2D0's fixed-z query factor. */
    static float ownedDrawRadius(float[] worldPoint,float[] cameraPosition,float[] camera10To40,
            float camera128,float[] main,SourceMath math,float depth){
        require(worldPoint,4); require(cameraPosition,4); require(camera10To40,16);
        float x=cameraPosition[0]-worldPoint[0],y=cameraPosition[1]-worldPoint[1],z=cameraPosition[2]-worldPoint[2];
        float squared=(y*y+x*x)+z*z,seed=math.reciprocalSqrtEstimate(squared);
        float refined=0.5f-(seed*seed)*(0.5f*squared);
        refined=refined*seed+seed;
        float reciprocal=Float.isNaN(refined)?seed:refined;
        float distance=reciprocal==Float.POSITIVE_INFINITY?0.0f:reciprocal*squared;
        return radius(main,distance,depth,math.tangent(camera128*0.5f),project(worldPoint,camera10To40,false)[2]);
    }

    private static void require(float[] source, int size) {
        if (source == null || source.length != size)
            throw new IllegalArgumentException("Complete original source vector/matrix required");
    }

    /** 1FE7B0: 16 source fan triangles, original12-byte vertex stride, indices0..47. */
    static float[] vertices(SourceMath math) {
        if (math == null) throw new IllegalArgumentException("Original float trig inputs required");
        float secant = 1.0f / math.cosine(Float.intBitsToFloat(0x3e490fdb));
        float[][] ring = new float[17][2];
        for (int i = 0; i < 16; i++) {
            float angle = (i + 0.5f) * Float.intBitsToFloat(0x3ec90fdb);
            // Original SHUFPS E1,D2,87,27 leaves the stored ring as sin,cos,0,0.
            ring[i][0] = math.sine(angle);
            ring[i][1] = math.cosine(angle);
        }
        ring[16] = ring[0].clone();
        float[] vertices = new float[48 * 3];
        for (int i = 0; i < 16; i++) {
            int at = i * 9;
            // The center is explicitly written as three integer zeroes in the original.
            vertices[at + 3] = ring[i][0];
            vertices[at + 4] = ring[i][1];
            vertices[at + 5] = secant;
            vertices[at + 6] = ring[i + 1][0];
            vertices[at + 7] = ring[i + 1][1];
            vertices[at + 8] = secant;
        }
        return vertices;
    }

    static short[] indices() {
        short[] values = new short[48];
        for (short i = 0; i < values.length; i++) values[i] = i;
        return values;
    }

    /** 1FFB10 with actual resourceAD20 radius10=.5; source distance/projection are explicit. */
    static float radius(float[] main, float originalDistance, float originalQueryDepthScale,
                        float originalTangent, float projectedWorldZ) {
        if (main == null || main.length != 24)
            throw new IllegalArgumentException("Original evaluated main parameters required");
        float radius = 0.5f;
        if (main[6] > 0.0f) {
            float t = clamp(originalDistance / main[6]);
            radius = (radius - main[7]) * t + main[7];
        }
        radius *= originalQueryDepthScale;
        float near = main[12];
        float epsilon = Float.intBitsToFloat(0x3c23d70a);
        if (!(near - epsilon >= 0.0f)) near = epsilon;
        float lower = Math.abs((originalTangent * near) * projectedWorldZ);
        float upper = Math.abs((originalTangent * main[13]) * projectedWorldZ);
        if (!(radius - lower >= 0.0f)) radius = lower;
        return radius - upper >= 0.0f ? upper : radius;
    }

    /** 1FD5F0, the original circle-segment coverage integral. */
    static float circleSegment(float t, SourceMath math) {
        if (!(-1.0f < t)) return 0.0f;
        if (!(t < 1.0f)) return PI;
        float root = math.squareRoot(1.0f - t * t);
        return root * t + math.arcCosine(-t);
    }

    /**
     * 1FD690 after source50..80 projects the center and positive radius offset.
     * halfWidth/halfHeight are absolute differences in that source space.
     * Width/height are the original view+666/+668 unsigned16 dimensions.
     */
    static int expectedUnsignedSamples(float centerX, float centerY, float halfWidth,
                                      float halfHeight, int width, int height, SourceMath math) {
        if ((width & ~0xffff) != 0 || (height & ~0xffff) != 0 || math == null)
            throw new IllegalArgumentException("Original query viewport required");
        float x = Math.abs(centerX), y = Math.abs(centerY);
        float sx = Math.abs(halfWidth), sy = Math.abs(halfHeight);
        float fraction = 1.0f;
        if (x - sx >= 1.0f || y - sy >= 1.0f) fraction = 0.0f;
        else {
            if (x + sx > 1.0f) fraction = circleSegment((1.0f - x) / sx, math) / PI;
            if (y + sy > 1.0f) fraction *= circleSegment((1.0f - y) / sy, math) / PI;
        }
        float pixelX = width * sx;
        float pixelY = height * sy;
        pixelX *= 0.5f;
        pixelY *= 0.5f;
        float area = pixelX * PI;
        area *= pixelY;
        area *= fraction;
        // Source CVTTSS2SI is signed64 followed by storing its low32 bits.
        if (!Float.isFinite(area) || area >= 0x1.0p63f || area < -0x1.0p63f) return 0;
        return (int) (long) area;
    }

    private static float clamp(float value) {
        if (!(value - 0.0f >= 0.0f)) value = 0.0f;
        if (value - 1.0f >= 0.0f) value = 1.0f;
        return value;
    }
}
