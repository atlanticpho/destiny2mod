package com.atlanticpho.destiny2mod.ability;

/** Current245114 source Object-VM programs for every owned Fists 31DE child.
 * These evaluate the original program only; caller supplies actual time/seed.
 * Queue recipient, row selection, clocks and settings are independent contracts.
 * No native curve/queue execution or visual acceptance is implied by this class.
 */
public final class NativeFistsFeedbackCurves {
    private NativeFistsFeedbackCurves() {}
    public record Vec4(float x,float y,float z,float w) {
        public float lane(int i) {return switch(i){case 0->x;case 1->y;case 2->z;case 3->w;default->throw new IllegalArgumentException("Feedback vector lane");};}
    }
    /** Raw program result; apply only the separately recovered actual consumer policy. */
    public static Vec4 sampleProgram(int resource,int offset,float time,float seed,SourceMath math) {
        Vec4 input0=splat(time),input1=splat(seed);
        return switch (resource) {
            case 0x80c36a69 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36aa2 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36aa4 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36dec -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36df7 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a3e2 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a424 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a64a -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a8d9 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36a68 -> switch (offset) {
                case 0x10 -> multiply(V0, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0));
                case 0x48 -> multiply(V2, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0));
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36aa1 -> switch (offset) {
                case 0x10 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(saturate(fraction(swizzle(input0, 0, 0, 0, 0)))), 0, 0, 0, 0), V3, V3, V4, V5, V6)), 0, 0, 0, 0), V7, V8, V9, V10, V3, V6);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36aa3 -> switch (offset) {
                case 0x10 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(saturate(multiplyThenAddTop(cosinePolynomial(add(swizzle(input0, 0, 0, 0, 0), V11), math), V11, V11))), 0, 0, 0, 0), V3, V3, V4, V5, V12)), 0, 0, 0, 0), V13, V14, V15, V16, V3, V12);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36deb -> switch (offset) {
                case 0x18 -> V3;
                case 0x48 -> V17;
                case 0x80 -> V17;
                case 0xb8 -> V3;
                case 0xe8 -> V17;
                case 0x120 -> V17;
                case 0x158 -> V3;
                case 0x188 -> V17;
                case 0x1c0 -> V17;
                case 0x200 -> V18;
                case 0x230 -> multiply(V0, splat(clamp(wander(add(swizzle(swizzle(input0, 0, 0, 0, 0), 0, 0, 0, 0), multiplyThenAddTop(input1, V19, V20)), math))));
                case 0x268 -> V17;
                case 0x2a0 -> V21;
                case 0x2d0 -> multiply(V0, splat(clamp(wander(add(swizzle(swizzle(input0, 0, 0, 0, 0), 0, 0, 0, 0), multiplyThenAddTop(input1, V19, V20)), math))));
                case 0x308 -> V17;
                case 0x340 -> V0;
                case 0x370 -> multiply(V0, splat(clamp(jitter(multiplyThenAddTop(swizzle(swizzle(input0, 0, 0, 0, 0), 0, 0, 0, 0), V22, multiplyThenAddTop(input1, V19, V20)), math))));
                case 0x3a8 -> V17;
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c36df6 -> switch (offset) {
                case 0x10 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V23, V24, V25, V26, V27)), 0, 0, 0, 0);
                case 0x48 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V28)), 0, 0, 0, 0);
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a3dd -> switch (offset) {
                case 0x18 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V29, V30, V31, V32, V33)), 0, 0, 0, 0), V34, V3, V35, V36, V37, V38);
                case 0x68 -> gradient4(swizzle(saturate(spline8Fallback(swizzle(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V39, V40, V41), 0, 0, 0, 0),swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0),V3,V3,V42,V43,V44,V45,V46,V47,V48,V49)), 0, 0, 0, 0), V50, V3, V3, V3, V51, V38);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a3de -> switch (offset) {
                case 0x18 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x48 -> V17;
                case 0x80 -> V17;
                case 0xb8 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V52)), 0, 0, 0, 0);
                case 0xe8 -> V17;
                case 0x120 -> V17;
                case 0x158 -> V3;
                case 0x188 -> V17;
                case 0x1c0 -> V17;
                case 0x200 -> V3;
                case 0x230 -> V17;
                case 0x268 -> V17;
                case 0x2a0 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V53, V54, V55, V56, V57)), 0, 0, 0, 0);
                case 0x2d0 -> V17;
                case 0x308 -> V17;
                case 0x340 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V58, V59, V60, V61, V57)), 0, 0, 0, 0);
                case 0x370 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V62, V63, V64)), 0, 0, 0, 0);
                case 0x3a8 -> V17;
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a3df -> switch (offset) {
                case 0x18 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V29, V30, V31, V32, V33)), 0, 0, 0, 0), V34, V3, V65, V36, V37, V38);
                case 0x68 -> gradient4(swizzle(saturate(spline8Fallback(swizzle(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V39, V40, V41), 0, 0, 0, 0),swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0),V3,V3,V42,V43,V44,V45,V46,V47,V48,V49)), 0, 0, 0, 0), V66, V3, V67, V3, V51, V38);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a3e0 -> switch (offset) {
                case 0x10 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V68, V69, V70, V71, V72)), 0, 0, 0, 0);
                case 0x48 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V73, V74, V75, V76, V77)), 0, 0, 0, 0);
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a3e1 -> switch (offset) {
                case 0x18 -> multiply(V78, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V79)), 0, 0, 0, 0));
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a421 -> switch (offset) {
                case 0x18 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V80)), 0, 0, 0, 0);
                case 0x48 -> multiply(V81, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V82, V83, V84)), 0, 0, 0, 0));
                case 0x80 -> V17;
                case 0xb8 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V80)), 0, 0, 0, 0);
                case 0xe8 -> multiply(V85, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V82, V83, V84)), 0, 0, 0, 0));
                case 0x120 -> V17;
                case 0x158 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V80)), 0, 0, 0, 0);
                case 0x188 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V82, V83, V84)), 0, 0, 0, 0);
                case 0x1c0 -> V17;
                case 0x200 -> swizzle(saturate(multiplyThenAddTop(cosinePolynomial(swizzle(input0, 0, 0, 0, 0), math), V11, V11)), 0, 0, 0, 0);
                case 0x230 -> multiply(V86, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V87, V88, V89)), 0, 0, 0, 0));
                case 0x268 -> multiply(V90, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V91)), 0, 0, 0, 0));
                case 0x2a0 -> swizzle(saturate(multiplyThenAddTop(cosinePolynomial(swizzle(input0, 0, 0, 0, 0), math), V11, V11)), 0, 0, 0, 0);
                case 0x2d0 -> multiply(V86, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V87, V88, V89)), 0, 0, 0, 0));
                case 0x308 -> multiply(V92, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V93, V94, V3, V95, V96)), 0, 0, 0, 0));
                case 0x340 -> swizzle(saturate(multiplyThenAddTop(cosinePolynomial(swizzle(input0, 0, 0, 0, 0), math), V11, V11)), 0, 0, 0, 0);
                case 0x370 -> multiply(V97, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V87, V88, V89)), 0, 0, 0, 0));
                case 0x3a8 -> multiply(V98, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V91)), 0, 0, 0, 0));
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a422 -> switch (offset) {
                case 0x10 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V99, V100, V101, V102, V103)), 0, 0, 0, 0);
                case 0x48 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V104, V105, V106, V107, V108)), 0, 0, 0, 0);
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a423 -> switch (offset) {
                case 0x18 -> multiply(V109, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V110)), 0, 0, 0, 0));
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a4e1 -> switch (offset) {
                case 0x10 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V111, V112, V113, V114, V115)), 0, 0, 0, 0);
                case 0x48 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V116, V117, V118, V119, V120)), 0, 0, 0, 0);
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a665 -> switch (offset) {
                case 0x18 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V121, V122, V123, V124, V125)), 0, 0, 0, 0), V95, V3, V126, V3, V37, V38);
                case 0x68 -> lerp(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V127, V128, V129, V130, V131)), 0, 0, 0, 0), V95, V132);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a666 -> switch (offset) {
                case 0x18 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V133, V134, V135, V136, V137)), 0, 0, 0, 0), V34, V3, V138, V36, V37, V38);
                case 0x68 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V127, V128, V129, V130, V131)), 0, 0, 0, 0), V139, V3, V3, V3, V140, V12);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a6d0 -> switch (offset) {
                case 0x10 -> multiply(V18, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V141)), 0, 0, 0, 0));
                case 0x48 -> multiply(V0, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V142)), 0, 0, 0, 0));
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a722 -> switch (offset) {
                case 0x18 -> multiply(V143, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V144)), 0, 0, 0, 0));
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a818 -> switch (offset) {
                case 0x18 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V80)), 0, 0, 0, 0);
                case 0x48 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V145, V146, V147, V148, V149)), 0, 0, 0, 0);
                case 0x80 -> V17;
                case 0xb8 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V80)), 0, 0, 0, 0);
                case 0xe8 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V145, V146, V147, V148, V149)), 0, 0, 0, 0);
                case 0x120 -> V17;
                case 0x158 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V80)), 0, 0, 0, 0);
                case 0x188 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V145, V146, V147, V148, V149)), 0, 0, 0, 0);
                case 0x1c0 -> V17;
                case 0x200 -> swizzle(saturate(multiplyThenAddTop(cosinePolynomial(swizzle(input0, 0, 0, 0, 0), math), V11, V11)), 0, 0, 0, 0);
                case 0x230 -> multiply(V150, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V87, V88, V89)), 0, 0, 0, 0));
                case 0x268 -> multiply(V98, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V91)), 0, 0, 0, 0));
                case 0x2a0 -> swizzle(saturate(multiplyThenAddTop(cosinePolynomial(swizzle(input0, 0, 0, 0, 0), math), V11, V11)), 0, 0, 0, 0);
                case 0x2d0 -> multiply(V150, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V87, V88, V89)), 0, 0, 0, 0));
                case 0x308 -> multiply(V97, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V93, V94, V3, V95, V96)), 0, 0, 0, 0));
                case 0x340 -> swizzle(saturate(multiplyThenAddTop(cosinePolynomial(swizzle(input0, 0, 0, 0, 0), math), V11, V11)), 0, 0, 0, 0);
                case 0x370 -> multiply(V151, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V3, V3, V87, V88, V89)), 0, 0, 0, 0));
                case 0x3a8 -> multiply(V150, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V91)), 0, 0, 0, 0));
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a819 -> switch (offset) {
                case 0x10 -> swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V152, V153, V154, V155, V156)), 0, 0, 0, 0);
                case 0x48 -> multiply(V157, swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V158, V159, V160, V95, V108)), 0, 0, 0, 0));
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a81a -> switch (offset) {
                case 0x18 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V161, V162, V163, V164, V165)), 0, 0, 0, 0), V34, V3, V65, V36, V37, V38);
                case 0x68 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V127, V128, V129, V130, V131)), 0, 0, 0, 0), V139, V3, V3, V3, V140, V12);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a81b -> switch (offset) {
                case 0x18 -> gradient4(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V161, V162, V163, V164, V165)), 0, 0, 0, 0), V95, V3, V126, V3, V37, V38);
                case 0x68 -> lerp(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V127, V128, V129, V130, V131)), 0, 0, 0, 0), V95, V132);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c39458 -> switch (offset) {
                case 0x18 -> lerp(swizzle(saturate(spline4(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V166, V167, V168, V169, V170)), 0, 0, 0, 0), V78, V3);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c39459 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c39f87 -> switch (offset) {
                case 0x10 -> multiply(V37, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V171)), 0, 0, 0, 0));
                case 0x48 -> multiply(V37, swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V172)), 0, 0, 0, 0));
                case 0x80 -> saturate(input0);
                case 0xb8 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c39f88 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c39fd4 -> switch (offset) {
                case 0x18 -> V3;
                case 0x48 -> V17;
                case 0x80 -> V17;
                case 0xb8 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0xe8 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V173)), 0, 0, 0, 0);
                case 0x120 -> V17;
                case 0x158 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x188 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V173)), 0, 0, 0, 0);
                case 0x1c0 -> V17;
                case 0x200 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x230 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x268 -> V17;
                case 0x2a0 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x2d0 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x308 -> V17;
                case 0x340 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x370 -> swizzle(saturate(cubic(swizzle(saturate(swizzle(input0, 0, 0, 0, 0)), 0, 0, 0, 0), V1)), 0, 0, 0, 0);
                case 0x3a8 -> V17;
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            case 0x80c3a018 -> switch (offset) {
                case 0x28 -> saturate(input0);
                case 0x58 -> saturate(input0);
                default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
            };
            default -> throw new IllegalArgumentException("Unowned original Fists feedback program");
        };
    }
    private static Vec4 v(int x, int y, int z, int w) {
        return new Vec4(Float.intBitsToFloat(x), Float.intBitsToFloat(y),
                Float.intBitsToFloat(z), Float.intBitsToFloat(w));
    }
    private static Vec4 splat(float x) { return new Vec4(x, x, x, x); }
    private static Vec4 swizzle(Vec4 a, int x, int y, int z, int w) {
        return new Vec4(a.lane(x), a.lane(y), a.lane(z), a.lane(w));
    }
    private static Vec4 multiply(Vec4 a, Vec4 b) {
        return new Vec4(a.x*b.x, a.y*b.y, a.z*b.z, a.w*b.w);
    }
    private static float clamp(float x) {
        // MAXPS x,0 then MINPS x,1 choose the second operand on unordered/equal.
        x = x > 0.0F ? x : 0.0F;
        return x < 1.0F ? x : 1.0F;
    }
    private static Vec4 saturate(Vec4 a) {
        return new Vec4(clamp(a.x), clamp(a.y), clamp(a.z), clamp(a.w));
    }
    private static float polynomial(float x, float a, float b, float c, float d) {
        // 443D93..443DDB: preserve two products/sums; do not use Math.fma.
        float square = x*x;
        float high = (a*x+b)*square;
        float low = c*x+d;
        return high+low;
    }
    private static Vec4 cubic(Vec4 x, Vec4 c) {
        return new Vec4(polynomial(x.x,c.x,c.y,c.z,c.w), polynomial(x.y,c.x,c.y,c.z,c.w),
                polynomial(x.z,c.x,c.y,c.z,c.w), polynomial(x.w,c.x,c.y,c.z,c.w));
    }
    private static Vec4 lerp(Vec4 x, Vec4 a, Vec4 b) {
        return new Vec4((b.x-a.x)*x.x+a.x, (b.y-a.y)*x.y+a.y,
                (b.z-a.z)*x.z+a.z, (b.w-a.w)*x.w+a.w);
    }
    private static Vec4 spline4(Vec4 x, Vec4 a, Vec4 b, Vec4 c, Vec4 d, Vec4 thresholds) {
        // 44618E..4461F3: interval masks and XOR reduction, including degenerate intervals.
        int bits = 0;
        for (int i=0; i<4; i++) {
            boolean current = thresholds.lane(i) <= x.lane(i);
            boolean next = i < 3 && thresholds.lane(i+1) <= x.lane(i+1);
            if (current != next) {
                bits ^= Float.floatToRawIntBits(polynomial(x.lane(i),a.lane(i),b.lane(i),c.lane(i),d.lane(i)));
            }
        }
        return splat(Float.intBitsToFloat(bits));
    }
    private static Vec4 gradient4(Vec4 x, Vec4 base, Vec4 r0, Vec4 r1, Vec4 r2, Vec4 r3, Vec4 t) {
        // Original 39670 copies immutable 21A0550 into 302F920; snapshot zero is not used.
        float epsilon=Float.intBitsToFloat(0x38D1B717);
        float delta0=x.x-t.x, width0=t.y-t.x;
        float w0=clamp(Math.abs(width0)>epsilon ? delta0/width0 : (0.0F<=delta0 ? 1.0F : 0.0F));
        float delta1=x.y-t.y, width1=t.z-t.y;
        float w1=clamp(Math.abs(width1)>epsilon ? delta1/width1 : (0.0F<=delta1 ? 1.0F : 0.0F));
        float delta2=x.z-t.z, width2=t.w-t.z;
        float w2=clamp(Math.abs(width2)>epsilon ? delta2/width2 : (0.0F<=delta2 ? 1.0F : 0.0F));
        float delta3=x.w-t.w, width3=1.0F-t.w;
        float w3=clamp(Math.abs(width3)>epsilon ? delta3/width3 : (0.0F<=delta3 ? 1.0F : 0.0F));
        // SHUFPS 4E then 93. Keep the original operand order in each lane.
        float d0=(r0.y*w1+r0.w*w3)+(r0.z*w2+r0.x*w0);
        float d1=(r1.z*w2+r1.x*w0)+(r1.w*w3+r1.y*w1);
        float d2=(r2.w*w3+r2.y*w1)+(r2.x*w0+r2.z*w2);
        float d3=(r3.x*w0+r3.z*w2)+(r3.y*w1+r3.w*w3);
        // Native masks each dot into its output lane, adding the base and all four lanes in order.
        return new Vec4(((d0+base.x)+0.0F)+0.0F+0.0F,
                ((0.0F+base.y)+d1)+0.0F+0.0F,
                ((0.0F+base.z)+0.0F)+d2+0.0F,
                ((0.0F+base.w)+0.0F)+0.0F+d3);
    }

    private static Vec4 multiplyThenAddTop(Vec4 a, Vec4 b, Vec4 top) {
        // 4441B1: load second, multiply third, then ADDPS top, product. No FMA.
        return new Vec4(top.x+b.x*a.x, top.y+b.y*a.y, top.z+b.z*a.z, top.w+b.w*a.w);
    }
    public interface SourceMath { float roundIntegerToFloat(float value); }

    private static float cosinePolynomial(float x, SourceMath math) {
        // 444582: original float polynomial, not CRT cosine. CVTPS2DQ uses
        // the actual original MXCSR mode via the explicit SSE math bridge.
        if (math == null) throw new IllegalArgumentException("Original CVTPS2DQ math bridge required");
        float shifted = 0.25f+x;
        int absolute = Float.floatToRawIntBits(shifted)&0x7fffffff;
        float rounded = absolute < 0x4b000000 ? math.roundIntegerToFloat(shifted) : shifted;
        float reduced = shifted-rounded;
        float magnitude = -reduced > reduced ? -reduced : reduced;
        float wave = (magnitude * -16.0f + 8.0f)*reduced;
        magnitude = -wave > wave ? -wave : wave;
        return (magnitude*Float.intBitsToFloat(0x3e666666)+Float.intBitsToFloat(0x3f466666))*wave;
    }
    private static Vec4 cosinePolynomial(Vec4 x, SourceMath math) {
        return new Vec4(cosinePolynomial(x.x,math),cosinePolynomial(x.y,math),
                cosinePolynomial(x.z,math),cosinePolynomial(x.w,math));
    }
    private static Vec4 add(Vec4 a,Vec4 b) {return new Vec4(a.x+b.x,a.y+b.y,a.z+b.z,a.w+b.w);}
    /** Current56F1C4: CVTTPS2DQ floor correction, then original subtraction. */
    private static Vec4 fraction(Vec4 a) {return new Vec4(fraction(a.x),fraction(a.y),fraction(a.z),fraction(a.w));}
    private static float fraction(float x) {
        float floor=x;
        if((Float.floatToRawIntBits(x)&0x7fffffff)<0x4b000000) {
            float truncated=(float)(int)x;
            floor=truncated-(x<truncated?1.0f:0.0f);
        }
        return x-floor;
    }
    private static float originalReduce(float x,SourceMath math) {
        if(math==null)throw new IllegalArgumentException("Actual original CVTPS2DQ provider required");
        return x-((Float.floatToRawIntBits(x)&0x7fffffff)<0x4b000000?math.roundIntegerToFloat(x):x);
    }
    private static float originalWave(float x) {float y=(0.0f-x>x?0.0f-x:x)*-16.0f;y+=8.0f;return y*x;}
    // These three programs broadcast only the first SHUFPS sum to all four lanes.
    private static float jitter(Vec4 a,SourceMath math) {
        float p0=jitterWave(a.x,0x409570a4,0x3f051eb8,math);
        float p1=jitterWave(a.x,0x403f5c29,0x3ebd70a4,math);
        float p2=jitterWave(a.x,0x3f8a3d71,0x3e23d70a,math);
        float p3=jitterWave(a.x,0x3faccccd,0x3f4a3d71,math);
        float x=((p1+p3)+(p2+p0))+0.5f;
        return (-2.0f*x+3.0f)*(x*x);
    }
    private static float jitterWave(float v,int frequency,int offset,SourceMath math) {
        float x=originalReduce(v*Float.intBitsToFloat(frequency)+Float.intBitsToFloat(offset),math);
        float shape=(0.0f-x>x?0.0f-x:x)*-16.0f;
        return (shape+8.0f)*(0.25f*x);
    }
    private static float wander(Vec4 a,SourceMath math) {
        float p0=wanderWave(a.x,0x40828f5c,0x3fea3d71,0x3f6b851f,0x3df5c28f,0x3ca3d70a,math);
        float p1=wanderWave(a.x,0x3f828f5c,0x4045c28f,0x3ea8f5c3,0x3ebd70a4,0x3ca3d70a,math);
        float p2=wanderWave(a.x,0x3f0f044b,0x3ec7ae14,0x3e851eb8,0x3e23d70a,0x3e8f5c29,math);
        float p3=wanderWave(a.x,0x3e9ed77f,0x3f5eb852,0x3f0a3d71,0x3f4a3d71,0x3e8f5c29,math);
        return ((p1+p3)+(p2+p0))+0.5f;
    }
    private static float wanderWave(float v,int fa,int fb,int oa,int ob,int weight,SourceMath math) {
        float x=originalWave(originalReduce(Float.intBitsToFloat(fa)*v+Float.intBitsToFloat(oa),math));
        float y=originalWave(originalReduce(Float.intBitsToFloat(fb)*v+Float.intBitsToFloat(ob),math));
        return y*Float.intBitsToFloat(weight)*x;
    }
    /** Current570FA5 -> E03750: preserve fallback lanes and both interval masks. */
    private static Vec4 spline8Fallback(Vec4 fallback,Vec4 x,Vec4 a0,Vec4 b0,Vec4 c0,Vec4 d0,
            Vec4 a1,Vec4 b1,Vec4 c1,Vec4 d1,Vec4 t0,Vec4 t1) {
        if(t1.x<=x.x)return splat(polynomialXor(x,a1,b1,c1,d1,t1));
        if(t0.x<=x.x)return splat(polynomialXor(x,a0,b0,c0,d0,t0));
        return fallback;
    }
    private static float polynomialXor(Vec4 x,Vec4 a,Vec4 b,Vec4 c,Vec4 d,Vec4 t) {
        int result=0;
        boolean lane=true;
        for(int i=0;i<4;i++){
            boolean next=i<3&&t.lane(i+1)<=x.lane(i+1);
            if(lane!=next)
                result^=Float.floatToRawIntBits(polynomial(x.lane(i),a.lane(i),b.lane(i),c.lane(i),d.lane(i)));
            lane=next;
        }
        return Float.intBitsToFloat(result);
    }

    private static final Vec4 V0 = v(0x3F000000,0x3F000000,0x3F000000,0x3F000000);
    private static final Vec4 V1 = v(0x40000000,0xC0400000,0x00000000,0x3F800000);
    private static final Vec4 V2 = v(0x3F266666,0x3F266666,0x3F266666,0x3F266666);
    private static final Vec4 V3 = v(0x00000000,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V4 = v(0x3F800000,0x3F800000,0x00000000,0x00000000);
    private static final Vec4 V5 = v(0x00000000,0x00000000,0x3F800000,0x3F800000);
    private static final Vec4 V6 = v(0x00000000,0x3E978FEF,0x3F800000,0x3F800000);
    private static final Vec4 V7 = v(0x3C86C871,0x3C9CAC08,0x3BD98394,0x3F800000);
    private static final Vec4 V8 = v(0x3E3092CD,0x3F3DC0CA,0x00000000,0x00000000);
    private static final Vec4 V9 = v(0x3E2DD65A,0x3F4FA509,0x00000000,0x00000000);
    private static final Vec4 V10 = v(0xBBD98394,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V11 = v(0x3F000000,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V12 = v(0x00000000,0x3F000000,0x3F800000,0x3F800000);
    private static final Vec4 V13 = v(0x3F76F5A9,0x3F6E1BC1,0x3C3E4042,0x3F800000);
    private static final Vec4 V14 = v(0xBF3AEA31,0x3F3BD44A,0x00000000,0x00000000);
    private static final Vec4 V15 = v(0xBF36D917,0x3F36F512,0x00000000,0x00000000);
    private static final Vec4 V16 = v(0xBC2A5C5F,0x3C4B89D7,0x00000000,0x00000000);
    private static final Vec4 V17 = v(0x3F800000,0x3F800000,0x3F800000,0x3F800000);
    private static final Vec4 V18 = v(0x3E99999A,0x3E99999A,0x3E99999A,0x3E99999A);
    private static final Vec4 V19 = v(0x457A1000,0x457A1000,0x457A1000,0x457A1000);
    private static final Vec4 V20 = v(0xC4FA2000,0xC4FA2000,0xC4FA2000,0xC4FA2000);
    private static final Vec4 V21 = v(0x3E4CCCCD,0x3E4CCCCD,0x3E4CCCCD,0x3E4CCCCD);
    private static final Vec4 V22 = v(0x3EAAAF14,0x3EAAAF14,0x3EAAAF14,0x3EAAAF14);
    private static final Vec4 V23 = v(0xBFF6A8C1,0x419885F2,0x00000000,0x00000000);
    private static final Vec4 V24 = v(0x3F1EFE2E,0xC235C8A8,0x00000000,0x00000000);
    private static final Vec4 V25 = v(0x00000000,0x4206C866,0x00000000,0x00000000);
    private static final Vec4 V26 = v(0x3F800000,0xC0E6E28D,0x3DCCCCCD,0x3DCCCCCD);
    private static final Vec4 V27 = v(0x00000000,0x3F3C9635,0x3F800000,0x3F800000);
    private static final Vec4 V28 = v(0xBF74C8DE,0x3DE99179,0xBE12491B,0x3F800000);
    private static final Vec4 V29 = v(0x00000000,0xBFAF9CF1,0x00000000,0x00000000);
    private static final Vec4 V30 = v(0x00000000,0x40A6489B,0x00000000,0x00000000);
    private static final Vec4 V31 = v(0x00000000,0xC0C8DB83,0x00000000,0x00000000);
    private static final Vec4 V32 = v(0x3F800000,0x401CF445,0x00000000,0x00000000);
    private static final Vec4 V33 = v(0x00000000,0x3E99999A,0x3F800000,0x3F800000);
    private static final Vec4 V34 = v(0x3F800000,0x3F800000,0x3F800000,0x00000000);
    private static final Vec4 V35 = v(0xBF800000,0x00000000,0x00000000,0x3C9361DD);
    private static final Vec4 V36 = v(0xBF800000,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V37 = v(0x3E800000,0x3E800000,0x3E800000,0x3E800000);
    private static final Vec4 V38 = v(0x00000000,0x3E800000,0x3F000000,0x3F400000);
    private static final Vec4 V39 = v(0xC1200000,0x41200000,0xC11FFFFF,0x412001A3);
    private static final Vec4 V40 = v(0x3F800000,0x3F000000,0x3FC00000,0xB7FBA882);
    private static final Vec4 V41 = v(0x00000000,0x3CCCCCCD,0x3D4CCCCD,0x3D99999A);
    private static final Vec4 V42 = v(0xC11FFE5E,0x412001A0,0xC974898D,0x00000000);
    private static final Vec4 V43 = v(0x3FFFFE5D,0xBF000347,0x4812B8EF,0x00000000);
    private static final Vec4 V44 = v(0x40983758,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V45 = v(0xC0F06EB1,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V46 = v(0x407C8A5D,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V47 = v(0xBF306EB1,0x3F000000,0x3F000000,0x3F000000);
    private static final Vec4 V48 = v(0x3DCCCC47,0x3E000000,0x3E199956,0x3E19999A);
    private static final Vec4 V49 = v(0x3F000000,0x3F800000,0x3F800000,0x3F800000);
    private static final Vec4 V50 = v(0x3F800000,0x00000000,0x00000000,0x3F800000);
    private static final Vec4 V51 = v(0xBF800000,0x00000000,0x00000000,0x3F800000);
    private static final Vec4 V52 = v(0x4000A3D7,0xC0417E4A,0x3C88893B,0x3F7F2592);
    private static final Vec4 V53 = v(0x00000000,0xBE23A2E0,0x00000000,0x00000000);
    private static final Vec4 V54 = v(0x00000000,0x3FE4A2EC,0x00000000,0x00000000);
    private static final Vec4 V55 = v(0x00000000,0xC04C8002,0x00000000,0x00000000);
    private static final Vec4 V56 = v(0x3F800000,0x3FC8D174,0x00000000,0x00000000);
    private static final Vec4 V57 = v(0x00000000,0x3E4CCCCD,0x3F800000,0x3F800000);
    private static final Vec4 V58 = v(0x00000000,0xBDF14FCE,0x00000000,0x00000000);
    private static final Vec4 V59 = v(0x00000000,0x3FD92E27,0x00000000,0x00000000);
    private static final Vec4 V60 = v(0x40A00000,0xC048F517,0x00000000,0x00000000);
    private static final Vec4 V61 = v(0x00000000,0x3FC7D103,0x00000000,0x00000000);
    private static final Vec4 V62 = v(0x00000000,0xBFB7BB6B,0x00000000,0x00000000);
    private static final Vec4 V63 = v(0x3F800000,0x3FB7BB6B,0x00000000,0x00000000);
    private static final Vec4 V64 = v(0x00000000,0x3E9B4E77,0x3F800000,0x3F800000);
    private static final Vec4 V65 = v(0xBF3FF5A5,0x00000000,0x00000000,0xB925ACCD);
    private static final Vec4 V66 = v(0x3F800000,0x3E800000,0x00000000,0x3F800000);
    private static final Vec4 V67 = v(0x3925ACCD,0x00000000,0x00000000,0xB925ACCD);
    private static final Vec4 V68 = v(0xC1701402,0x3F85BD06,0x00000000,0x00000000);
    private static final Vec4 V69 = v(0x40D06054,0xBFDA5604,0x00000000,0x00000000);
    private static final Vec4 V70 = v(0xBF690CA2,0x3E26FEF8,0x00000000,0x00000000);
    private static final Vec4 V71 = v(0x3F6740D5,0x3F65D8A5,0x3ECCCCCD,0x3ECCCCCD);
    private static final Vec4 V72 = v(0x00000000,0x3E81B4DD,0x3F800000,0x3F800000);
    private static final Vec4 V73 = v(0xC17473E8,0x3FDFCC8E,0x00000000,0x00000000);
    private static final Vec4 V74 = v(0x40ABE03B,0xC040746D,0x00000000,0x00000000);
    private static final Vec4 V75 = v(0xBF6DB6E5,0x3EDF0585,0x00000000,0x00000000);
    private static final Vec4 V76 = v(0x3F7258C5,0x3F5F82A1,0x3D4CCCCD,0x3D4CCCCD);
    private static final Vec4 V77 = v(0x00000000,0x3E19999A,0x3F800000,0x3F800000);
    private static final Vec4 V78 = v(0x3D4CCCCD,0x3D4CCCCD,0x3D4CCCCD,0x3D4CCCCD);
    private static final Vec4 V79 = v(0x00000000,0x00000000,0xBE4CCCCD,0x3E4CCCCD);
    private static final Vec4 V80 = v(0x00000000,0x00000000,0xBF800000,0x3F800000);
    private static final Vec4 V81 = v(0x3FE00000,0x3FE00000,0x3FE00000,0x3FE00000);
    private static final Vec4 V82 = v(0x00000000,0xC0200000,0x00000000,0x00000000);
    private static final Vec4 V83 = v(0x3F800000,0x40100000,0x00000000,0x00000000);
    private static final Vec4 V84 = v(0x00000000,0x3F000000,0x3F666666,0x3F800000);
    private static final Vec4 V85 = v(0x40000000,0x40000000,0x40000000,0x40000000);
    private static final Vec4 V86 = v(0x40A00000,0x40A00000,0x40A00000,0x40A00000);
    private static final Vec4 V87 = v(0x00000000,0xC059999A,0xBEC00000,0x00000000);
    private static final Vec4 V88 = v(0x3F800000,0x3FC147AE,0x3E99999A,0x00000000);
    private static final Vec4 V89 = v(0x00000000,0x3E19999A,0x3ECCCCCD,0x3F4CCCCD);
    private static final Vec4 V90 = v(0x41300000,0x41300000,0x41300000,0x41300000);
    private static final Vec4 V91 = v(0x00000000,0x00000000,0x00000000,0x3F800000);
    private static final Vec4 V92 = v(0x41100000,0x41100000,0x41100000,0x41100000);
    private static final Vec4 V93 = v(0x400BD3BF,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V94 = v(0xC0725DEE,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V95 = v(0x3F800000,0x00000000,0x00000000,0x00000000);
    private static final Vec4 V96 = v(0x00000000,0x3F266666,0x3F800000,0x3F800000);
    private static final Vec4 V97 = v(0x40E00000,0x40E00000,0x40E00000,0x40E00000);
    private static final Vec4 V98 = v(0x41000000,0x41000000,0x41000000,0x41000000);
    private static final Vec4 V99 = v(0x00000000,0xC0B8071C,0x00000000,0x00000000);
    private static final Vec4 V100 = v(0x00000000,0x417DF036,0x00000000,0x00000000);
    private static final Vec4 V101 = v(0x00000000,0xC167F114,0x00000000,0x00000000);
    private static final Vec4 V102 = v(0x3F800000,0x408C08D5,0x00000000,0x00000000);
    private static final Vec4 V103 = v(0x00000000,0x3EB33333,0x3F800000,0x3F800000);
    private static final Vec4 V104 = v(0x00000000,0x40ED0970,0x00000000,0x00000000);
    private static final Vec4 V105 = v(0x00000000,0x40555561,0x00000000,0x00000000);
    private static final Vec4 V106 = v(0x00000000,0xC0F00000,0x00000000,0x00000000);
    private static final Vec4 V107 = v(0x3F800000,0x4001999A,0x00000000,0x00000000);
    private static final Vec4 V108 = v(0x00000000,0x3E19999A,0x3EE66666,0x3F800000);
    private static final Vec4 V109 = v(0x3D8F5C29,0x3D8F5C29,0x3D8F5C29,0x3D8F5C29);
    private static final Vec4 V110 = v(0x00000000,0x00000000,0xBDEEEF1C,0x3DEEEF1C);
    private static final Vec4 V111 = v(0xC25C4858,0x375A1A93,0x00000000,0x00000000);
    private static final Vec4 V112 = v(0x41658A1A,0xB827C5AC,0x00000000,0x00000000);
    private static final Vec4 V113 = v(0xBFB1274E,0xBE2AA045,0x00000000,0x00000000);
    private static final Vec4 V114 = v(0x3F333333,0x3F2AA9C5,0x3F000000,0x3F000000);
    private static final Vec4 V115 = v(0x00000000,0x3DCCAE64,0x3F800000,0x3F800000);
    private static final Vec4 V116 = v(0x41011600,0xBEA22878,0x00000000,0x00000000);
    private static final Vec4 V117 = v(0x412C58D0,0x3F5A3B36,0x00000000,0x00000000);
    private static final Vec4 V118 = v(0xC05AAF47,0xBF9590A8,0x00000000,0x00000000);
    private static final Vec4 V119 = v(0x3F4CCCCD,0x3F2EC722,0x3D4CCCCD,0x3D4CCCCD);
    private static final Vec4 V120 = v(0x00000000,0x3DCDE093,0x3F800000,0x3F800000);
    private static final Vec4 V121 = v(0x00000000,0x423417DA,0xBFC5F173,0x00000000);
    private static final Vec4 V122 = v(0x00000000,0xC2620A64,0x40A4086C,0x00000000);
    private static final Vec4 V123 = v(0x00000000,0x41A476CC,0xC0BD0534,0x00000000);
    private static final Vec4 V124 = v(0x3F800000,0xBFA86730,0x4014F241,0x00000000);
    private static final Vec4 V125 = v(0x00000000,0x3E8DA74C,0x3F0369CB,0x3F800000);
    private static final Vec4 V126 = v(0x00000000,0x00000000,0x00000000,0x3C9361DD);
    private static final Vec4 V127 = v(0x42AEFFFE,0x00000000,0x4026AAAC,0x00000000);
    private static final Vec4 V128 = v(0xC1D1FFFE,0x00000000,0xC0E95558,0x00000000);
    private static final Vec4 V129 = v(0x00000000,0xBF000000,0x40AE0000,0x00000000);
    private static final Vec4 V130 = v(0x3F800000,0x3F400000,0xBF400000,0x00000000);
    private static final Vec4 V131 = v(0x00000000,0x3E4CCCCD,0x3F19999A,0x3F800000);
    private static final Vec4 V132 = v(0x3EFEC3DB,0x00000000,0x00000000,0x3F800000);
    private static final Vec4 V133 = v(0x00000000,0x415D25C0,0xBFC5F173,0x00000000);
    private static final Vec4 V134 = v(0x00000000,0xC18964C0,0x40A4086C,0x00000000);
    private static final Vec4 V135 = v(0x00000000,0x409AD8EA,0xC0BD0534,0x00000000);
    private static final Vec4 V136 = v(0x3F800000,0x3F1BCD14,0x4014F241,0x00000000);
    private static final Vec4 V137 = v(0x00000000,0x3E4CCCCD,0x3F0369CB,0x3F800000);
    private static final Vec4 V138 = v(0xBF3FF5A5,0x00000000,0xBD9BC904,0xBD693187);
    private static final Vec4 V139 = v(0x3F800000,0x3E800000,0x00000000,0x00000000);
    private static final Vec4 V140 = v(0x3F39999A,0x3E8CCCCD,0x00000000,0x00000000);
    private static final Vec4 V141 = v(0x3DCCCCCD,0x3DCCCCCD,0xBF000000,0x3F666666);
    private static final Vec4 V142 = v(0x00000000,0x3DCCCCCD,0xBE4CCCCD,0x3F666666);
    private static final Vec4 V143 = v(0x3D75C28F,0x3D75C28F,0x3D75C28F,0x3D75C28F);
    private static final Vec4 V144 = v(0x00000000,0x00000000,0xBDE81B22,0x3DE81B22);
    private static final Vec4 V145 = v(0x00000000,0x00000000,0x40D1BD96,0x00000000);
    private static final Vec4 V146 = v(0x00000000,0x00000000,0xC1545CC1,0x00000000);
    private static final Vec4 V147 = v(0xBF800000,0x00000000,0x40DC3A43,0x00000000);
    private static final Vec4 V148 = v(0x3F800000,0x3F666666,0xBE27CAEA,0x00000000);
    private static final Vec4 V149 = v(0x00000000,0x3DCCCCCD,0x3EB33333,0x3F800000);
    private static final Vec4 V150 = v(0x40800000,0x40800000,0x40800000,0x40800000);
    private static final Vec4 V151 = v(0x40400000,0x40400000,0x40400000,0x40400000);
    private static final Vec4 V152 = v(0x00000000,0xC0187653,0x00000000,0x00000000);
    private static final Vec4 V153 = v(0x00000000,0x40E41FE0,0x00000000,0x00000000);
    private static final Vec4 V154 = v(0x00000000,0xC0E3C4D8,0x00000000,0x00000000);
    private static final Vec4 V155 = v(0x3F800000,0x4017C048,0x00000000,0x00000000);
    private static final Vec4 V156 = v(0x00000000,0x3E800000,0x3F800000,0x3F800000);
    private static final Vec4 V157 = v(0x3F4CCCCD,0x3F4CCCCD,0x3F4CCCCD,0x3F4CCCCD);
    private static final Vec4 V158 = v(0x00000000,0x429425EC,0x00000000,0x00000000);
    private static final Vec4 V159 = v(0x00000000,0xC2855555,0x00000000,0x00000000);
    private static final Vec4 V160 = v(0x00000000,0x41700000,0x00000000,0x00000000);
    private static final Vec4 V161 = v(0x00000000,0x416DB778,0xBF8F9C84,0x00000000);
    private static final Vec4 V162 = v(0x00000000,0xC05444FE,0x403B4053,0x00000000);
    private static final Vec4 V163 = v(0x00000000,0xC075C5C5,0xC02B3A9B,0x00000000);
    private static final Vec4 V164 = v(0x3F800000,0x3FAE4A9D,0x3F5F223A,0x00000000);
    private static final Vec4 V165 = v(0x00000000,0x3DB851EC,0x3EAAAA9F,0x3F800000);
    private static final Vec4 V166 = v(0xBE505A2D,0xBEAE1BB0,0x3E38B503,0x00000000);
    private static final Vec4 V167 = v(0xBEF040C0,0xBEB5D3FE,0xBFC96684,0x00000000);
    private static final Vec4 V168 = v(0xBE8C4630,0xBE9FCFA2,0x3F1FFDF8,0xBFFD737E);
    private static final Vec4 V169 = v(0x3F800000,0x3F80A87E,0x3F44A505,0x3FFD737E);
    private static final Vec4 V170 = v(0x00000000,0x3EAD82DC,0x3F416C1E,0x3F7E93E2);
    private static final Vec4 V171 = v(0xBE386E3B,0x3F4E084A,0xBFA1E1E3,0x3F4BF25E);
    private static final Vec4 V172 = v(0x3E86F88C,0xBDA1EF74,0xBF49B270,0x3F400000);
    private static final Vec4 V173 = v(0x3FFC71C5,0xC03E38E3,0x00000000,0x3F800000);
}
