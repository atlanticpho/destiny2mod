#version 430
uniform vec4 C_cb0[15];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[8];
uniform sampler2D C_t4_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=sourceSat(((v4).zzzz)+(-((C_cb0[5]).zzzz)));r0.y=nativeValue0.y;
vec4 nativeValue1=fma((v1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xyxx,(C_cb0[6]).xyxx,(C_cb0[6]).zwzz);r0.xy=nativeValue2.xy;
vec4 nativeValue3=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(((r0).xxxx)*((C_cb0[7]).xxxx));r0.x=nativeValue4.x;
vec4 nativeValue5=fma((C_cb0[9]).xyzw,(r0).xxxx,(C_cb0[8]).xyzw);r0.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=((C_cb0[3]).yyyy)*((C_cb0[4]).xyzw);r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=((r0).xyzw)*((r1).xyzw);r0.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=(-((v4).xyzx))+((C_cb12[7]).xyzx);r1.xyz=nativeValue8.xyz;
vec4 nativeValue9=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue9.w;
vec4 nativeValue10=inversesqrt((r1).wwww);r1.w=nativeValue10.w;
vec4 nativeValue11=((r1).wwww)*((r1).xyzx);r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r1.x=nativeValue12.x;
vec4 nativeValue13=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue13.x;
vec4 nativeValue14=sourceSat(fma((r1).xxxx,(C_cb0[0]).xxxx,(C_cb0[0]).yyyy));r1.y=nativeValue14.y;
vec4 nativeValue15=sourceSat(fma((r1).xxxx,(C_cb0[10]).xxxx,(C_cb0[10]).yyyy));r1.x=nativeValue15.x;
vec4 nativeValue16=fma((r1).xxxx,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy);r1.x=nativeValue16.x;
vec4 nativeValue17=fma((C_cb0[2]).xyzw,(r1).yyyy,(C_cb0[1]).xyzw);r2.xyzw=nativeValue17.xyzw;
vec4 nativeValue18=fma((r0).xyzw,uintBitsToFloat(uvec4(0x4093088cu,0x4093088cu,0x4093088cu,0x4093088cu)),(r2).xyzw);r0.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r1).xxxx)*((r0).xyzw);r0.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=((r0).xyzx)*((C_cb0[12]).xxxx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceSat(((r0).wwww)*((C_cb0[14]).xxxx));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue25.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyzw=(Native_TEXCOORD1).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
