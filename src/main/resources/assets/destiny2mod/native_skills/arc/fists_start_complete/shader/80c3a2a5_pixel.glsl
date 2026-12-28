#version 430
uniform vec4 C_cb0[111];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t0_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1;
vec4 nativeValue0=((v5).zzzz)*((C_cb0[110]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=floor((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((C_cb0[107]).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)),(v0).xxxy);r0.zw=nativeValue4.zw;
vec4 nativeValue5=fma((r0).zwzz,(C_cb0[106]).xyxx,(r0).xyxx);r0.xy=nativeValue5.xy;
vec4 nativeValue6=texture(C_t1_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue6.x;
vec4 nativeValue7=sourceSat(fma((r0).xxxx,(v6).yyyy,(v6).xxxx));r0.x=nativeValue7.x;
vec4 nativeValue8=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue8.yz;
vec4 nativeValue9=texture(C_t2_s2,((r0).yzyy).xy).xyzw;r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r1).xxyx,uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x3e4ccccdu,0x00000000u)),(r0).yyzy);r0.yz=nativeValue10.yz;
vec4 nativeValue11=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbdcccccdu,0xbdcccccdu,0x00000000u)));r0.yz=nativeValue11.yz;
vec4 nativeValue12=texture(C_t0_s2,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue14.yzw;
vec4 nativeValue15=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue15.yzw;
vec4 nativeValue16=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x42d32b44u,0x439489fcu,0x43fa0000u)));r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue24.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue25=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue25.x;
vec4 nativeValue26=sqrt((r1).xxxx);r1.x=nativeValue26.x;
vec4 nativeValue27=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue27.x;
vec4 nativeValue28=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue28.x;
vec4 nativeValue29=sqrt((r1).xxxx);r1.z=nativeValue29.z;
vec4 nativeValue30=((v7).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue30.xy;
vec4 nativeValue31=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue31.z;
vec4 nativeValue32=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue32.x;
vec4 nativeValue33=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue33.x;
vec4 nativeValue34=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue34.x;
vec4 nativeValue35=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue37.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xy=(Native_TEXCOORD6).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
