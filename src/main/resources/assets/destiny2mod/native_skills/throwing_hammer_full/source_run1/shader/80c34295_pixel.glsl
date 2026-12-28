#version 430
uniform vec4 C_cb0[1];
uniform vec4 C_cb13[2];
uniform sampler2D C_t0_s1;

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}
uint sourceFtou(float a){if(isnan(a)||a<=0.0)return 0u;if(a>=4294967296.0)return 0xffffffffu;return uint(a);}
uvec4 sourceFtou(vec4 a){return uvec4(sourceFtou(a.x),sourceFtou(a.y),sourceFtou(a.z),sourceFtou(a.w));}
uint sourceUdiv(uint a,uint b){return b==0u?0xffffffffu:a/b;}
uint sourceUrem(uint a,uint b){return b==0u?0xffffffffu:a%b;}
uvec4 sourceUdiv(uvec4 a,uvec4 b){return uvec4(sourceUdiv(a.x,b.x),sourceUdiv(a.y,b.y),sourceUdiv(a.z,b.z),sourceUdiv(a.w,b.w));}
uvec4 sourceUrem(uvec4 a,uvec4 b){return uvec4(sourceUrem(a.x,b.x),sourceUrem(a.y,b.y),sourceUrem(a.z,b.z),sourceUrem(a.w,b.w));}
uint sourceBfi(uint width,uint offset,uint insertValue,uint original){width&=31u;offset&=31u;uint mask=width==0u?0u:((1u<<width)-1u)<<offset;return (original&~mask)|((insertValue<<offset)&mask);}
uvec4 sourceBfi(uvec4 w,uvec4 o,uvec4 i,uvec4 b){return uvec4(sourceBfi(w.x,o.x,i.x,b.x),sourceBfi(w.y,o.y,i.y,b.y),sourceBfi(w.z,o.z,i.z,b.z),sourceBfi(w.w,o.w,i.w,b.w));}

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=((v3).xxxx)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.x=nativeValue0.x;
vec4 nativeAngle1=(r0).xxxx;
vec4 nativeValue1=sin(nativeAngle1);r1.x=nativeValue1.x;
vec4 nativeValue2=cos(nativeAngle1);r2.x=nativeValue2.x;
vec4 nativeAngle3=-((r0).xxxx);
vec4 nativeValue3=sin(nativeAngle3);r0.x=nativeValue3.x;

vec4 nativeValue5=(r1).xxxx;r0.z=nativeValue5.z;
vec4 nativeValue6=(r2).xxxx;r0.y=nativeValue6.y;
vec4 nativeValue7=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(dot(((r0).yzyy).xy,((r1).xyxx).xy));r0.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot(((r0).xyxx).xy,((r1).xyxx).xy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue12.x;
vec4 nativeValue13=log2((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue14.x;
vec4 nativeValue15=exp2((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t0_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue24.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue25.x;
vec4 nativeValue26=(C_cb13[1]).wwww;r1.yz=nativeValue26.yz;
vec4 nativeValue27=((r1).xxyz)*((v3).zzzz);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=(C_cb13[1]).xxxx;r1.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x3e4e5e16u,0x3d1ea531u,0x00000000u));r1.yz=nativeValue30.yz;
vec4 nativeValue31=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=vec4(dot(((r0).yzwy).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)*((r1).xxxx);r1.y=nativeValue33.y;
vec4 nativeValue34=((r1).xxxx)*((C_cb0[0]).yyyy);r1.x=nativeValue34.x;
vec4 nativeValue35=fma((r1).yyyy,(C_cb0[0]).xxxx,(r1).xxxx);r1.x=nativeValue35.x;
vec4 nativeValue36=((r1).xxxx)+((C_cb0[0]).zzzz);r1.x=nativeValue36.x;
vec4 nativeValue37=((r0).yzwy)*((r1).xxxx);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb0[0]).wwww))*0xffffffffu);r1.w=nativeValue38.w;
vec4 nativeValue39=mix((r0).yyzw,(r1).xxyz,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).xxxx)*((r0).yyzw);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));o0.w=nativeValue41.w;
vec4 nativeValue42=((r0).yzwy)*((C_cb13[1]).xxxx);o0.xyz=nativeValue42.xyz;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyz=(Native_TEXCOORD3).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
