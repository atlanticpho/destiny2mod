#version 430
uniform vec4 C_cb0[111];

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1){
vec4 r0,r1;
vec4 nativeValue0=sourceSat((C_cb0[110]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue1.y;
vec4 nativeValue2=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue2.x;
vec4 nativeValue3=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue3.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue4=((v3).yyyy)*((C_cb0[5]).xxyz);r0.yzw=nativeValue4.yzw;
vec4 nativeValue5=fma((C_cb0[4]).xxyz,(v3).xxxx,(r0).yyzw);r0.yzw=nativeValue5.yzw;
vec4 nativeValue6=fma((C_cb0[6]).xxyz,(v3).zzzz,(r0).yyzw);r0.yzw=nativeValue6.yzw;
vec4 nativeValue7=((r0).yzwy)+((C_cb0[7]).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=fma((v0).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0x00000000u)));r0.yz=nativeValue8.yz;
vec4 nativeValue9=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue9.y;
vec4 nativeValue10=sqrt((r0).yyyy);r0.y=nativeValue10.y;
vec4 nativeValue11=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=log2((r0).yyyy);r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*((C_cb0[2]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=exp2((r0).yyyy);r0.y=nativeValue15.y;
vec4 nativeValue16=(abs((C_cb0[0]).xxxx))+(abs((C_cb0[1]).xxxx));r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).yyyy)*((r0).zzzz);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).xxxx)*((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x4014fdf4u,0x4014fdf4u,0x4014fdf4u,0x4014fdf4u));r1.w=nativeValue20.w;
vec4 nativeValue21=((r0).yyyy)*((r1).xyzw);o0.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=((r0).yyyy)*((C_cb0[2]).xxxx);o1.z=nativeValue22.z;
vec4 nativeValue23=(r0).yyyy;o1.w=nativeValue23.w;
vec4 nativeValue24=((r0).xxxx)*((C_cb0[0]).xxxx);o1.x=nativeValue24.x;
vec4 nativeValue25=((r0).xxxx)*((C_cb0[1]).xxxx);o1.y=nativeValue25.y;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyz=(Native_TEXCOORD3).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
