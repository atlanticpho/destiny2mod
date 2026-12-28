#version 430
uniform vec4 C_cb0[148];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0,out vec4 o1,out vec4 o2){
vec4 r0;
vec4 nativeValue0=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=((v9).zzzz)*((C_cb0[113]).xxxx);r0.z=nativeValue5.z;
vec4 nativeValue6=floor((r0).zzzz);r0.z=nativeValue6.z;
vec4 nativeValue7=((r0).zzzz)*((C_cb0[110]).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).xyxx,(C_cb0[109]).xyxx,(r0).zwzz);r0.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue9.x;
vec4 nativeValue10=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue10.yz;
vec4 nativeValue11=texture(C_t2_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=sourceSat(fma((r0).xxxx,(C_cb0[147]).xxxx,uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu,0xbd4ccccdu))));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).xxxx)+(-((C_cb0[107]).xxxx));r0.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue17.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue18=((v6).xyzx)*(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x00000000u)));o0.xyz=nativeValue18.xyz;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue19.w;
vec4 nativeValue20=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue20.x;
vec4 nativeValue21=inversesqrt((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=sourceSat(fma((r0).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u))));o1.xyz=nativeValue23.xyz;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f800000u));o2.xyzw=nativeValue25.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;vec4 o1;vec4 o2;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0,o1,o2);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;}
