#version 430
uniform vec4 C_cb0[102];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s2;
uniform sampler2D C_t10_load;uniform int C_t10_mipCount;uniform vec4 C_t10_outOfBounds;
vec4 sourceLoad_t10(uvec4 address){if(address.w>=uint(C_t10_mipCount))return C_t10_outOfBounds;ivec2 extent=textureSize(C_t10_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t10_outOfBounds;return texelFetch(C_t10_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue0=((v4).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=((r0).xyxx)*((C_cb12[12]).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.zw=nativeValue3.zw;
vec4 nativeValue4=sourceLoad_t10(floatBitsToUint((r0).xyzw)).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=fma((r0).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=fma((v0).xxyx,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue7.yz;
vec4 nativeValue8=texture(C_t2_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue8.yz;
vec4 nativeValue9=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)),(v0).xxyx);r0.yz=nativeValue9.yz;
vec4 nativeValue10=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbdcccccdu,0xbdcccccdu,0x00000000u)));r0.yz=nativeValue10.yz;
vec4 nativeValue11=fma((r0).yyzy,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue11.yz;
vec4 nativeValue12=texture(C_t0_s1,((r0).yzyy).xy).yzxw;r1.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r1).wwww,uintBitsToFloat(uvec4(0x3ede353fu,0x3ede353fu,0x3ede353fu,0x3ede353fu)),(v0).wwww);r0.y=nativeValue13.y;
vec4 nativeValue14=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=((r1).wwww)*(uintBitsToFloat(uvec4(0x3dc49ba6u,0x3dc49ba6u,0x3dc49ba6u,0x3dc49ba6u)));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue16.x;
vec4 nativeValue17=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f9f9db2u,0x00000000u,0x00000000u)));r1.xy=nativeValue17.xy;
vec4 nativeValue18=sourceSat(((r1).wwww)*((v3).zzzz));r0.x=nativeValue18.x;
vec4 nativeValue19=texture(C_t1_s2,((r1).zyzz).xy).wxyz;r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=sourceMax((v3).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.y=nativeValue20.y;
vec4 nativeValue21=log2((r1).yyyy);r1.y=nativeValue21.y;
vec4 nativeValue22=((r1).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.y=nativeValue22.y;
vec4 nativeValue23=exp2((r1).yyyy);r1.y=nativeValue23.y;
vec4 nativeValue24=((r0).yyzw)+(-((r1).yyyy));r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=(-((r1).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue25.xy;
vec4 nativeValue26=sourceMax((r1).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyzw)/((r1).yyyy);r0.yzw=nativeValue27.yzw;
vec4 nativeValue28=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue28.yzw;
vec4 nativeValue29=((r0).xxxx)*((r0).yyzw);r1.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r0).yzwy)*(uintBitsToFloat(uvec4(0x437a0000u,0x437a0000u,0x437a0000u,0x00000000u)));r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceSat(((r0).xxxx)*((v0).zzzz));r2.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r1).yzwy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue34.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue35=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue35.x;
vec4 nativeValue36=inversesqrt((r0).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue38.w;
vec4 nativeValue39=inversesqrt((r0).wwww);r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*((v2).xxyz);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=vec4(dot(((r1).yzwy).xyz,((r0).xyzx).xyz));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceMin(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=fma(-((r0).xxxx),(r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0a94474u,0xc0a94474u,0xc0a94474u,0xc0a94474u)),uintBitsToFloat(uvec4(0x409e1883u,0x409e1883u,0x409e1883u,0x409e1883u))));r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf063fbcu,0xbe3038a0u,0xbf7c6983u,0x00000000u)),(C_cb0[101]).xyzw);r0.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r0).xyzw)*((r2).xyzw);r0.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r1).xxxx)*((r0).wwww);r0.w=nativeValue48.w;
vec4 nativeValue49=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue53.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
