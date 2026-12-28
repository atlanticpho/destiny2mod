#version 430
uniform vec4 C_cb0[5];
uniform sampler2D C_t5_s2;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t6_s3;

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}

void d2SourcePixel(vec4 v0,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v0).yxyy,(C_cb0[4]).wzww,-((C_cb0[1]).yxyy));r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*((C_cb0[1]).zzzz);r0.xy=nativeValue1.xy;
vec4 nativeValue2=sourceMax(abs((r0).yyyy),abs((r0).xxxx));r0.z=nativeValue2.z;
vec4 nativeValue3=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue3.z;
vec4 nativeValue4=sourceMin(abs((r0).yyyy),abs((r0).xxxx));r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).zzzz)*((r0).wwww);r0.z=nativeValue5.z;
vec4 nativeValue6=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue6.w;
vec4 nativeValue7=fma((r0).wwww,uintBitsToFloat(uvec4(0x3caaae5fu,0x3caaae5fu,0x3caaae5fu,0x3caaae5fu)),uintBitsToFloat(uvec4(0xbdae5a36u,0xbdae5a36u,0xbdae5a36u,0xbdae5a36u)));r1.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0x3e3876e2u,0x3e3876e2u,0x3e3876e2u,0x3e3876e2u)));r1.x=nativeValue8.x;
vec4 nativeValue9=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0xbea91d04u,0xbea91d04u,0xbea91d04u,0xbea91d04u)));r1.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0x3f7ff738u,0x3f7ff738u,0x3f7ff738u,0x3f7ff738u)));r0.w=nativeValue10.w;
vec4 nativeValue11=((r0).wwww)*((r0).zzzz);r1.x=nativeValue11.x;
vec4 nativeValue12=fma((r1).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3fc90fdbu,0x3fc90fdbu,0x3fc90fdbu,0x3fc90fdbu)));r1.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan(abs((r0).yyyy),abs((r0).xxxx)))*0xffffffffu);r1.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue14.x;
vec4 nativeValue15=fma((r0).zzzz,(r0).wwww,(r1).xxxx);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(uvec4(lessThan((r0).yyyy,-((r0).yyyy)))*0xffffffffu);r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0xc0490fdbu,0xc0490fdbu,0xc0490fdbu,0xc0490fdbu)))));r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)+((r0).zzzz);r0.z=nativeValue18.z;
vec4 nativeValue19=sourceMin((r0).yyyy,(r0).xxxx);r0.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r0).wwww,-((r0).wwww)))*0xffffffffu);r0.w=nativeValue20.w;
vec4 nativeValue21=sourceMax((r0).yyyy,(r0).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.x=nativeValue22.x;
vec4 nativeValue23=sqrt((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxx,-((r1).xxxx)))*0xffffffffu);r0.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.y=nativeValue26.y;
vec4 nativeValue27=mix((r0).zzzz,-((r0).zzzz),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue27.y;
vec4 nativeValue28=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.z=nativeValue29.z;
vec4 nativeValue30=(C_cb0[2]).xxxx;r1.yw=nativeValue30.yw;
vec4 nativeValue31=texture(C_t5_s2,((r1).zwzz).xy).xyzw;r2.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue32.y;
vec4 nativeValue33=fma((C_cb0[1]).wwww,(r0).yyyy,(r0).xxxx);r1.x=nativeValue33.x;
vec4 nativeValue34=texture(C_t4_s1,((r1).xyxx).xy).xyzw;r0.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((v0).xyxx)*((C_cb0[4]).zwzz);r1.xy=nativeValue35.xy;
vec4 nativeValue36=texture(C_t6_s3,((r1).xyxx).xy).xyzw;r1.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue37.xyzw;
vec4 nativeValue38=((r2).xyzw)*((r0).xyzw);o0.xyzw=nativeValue38.xyzw;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 o0;d2SourcePixel(gl_FragCoord,o0);Native_SV_TARGET0=o0;}
