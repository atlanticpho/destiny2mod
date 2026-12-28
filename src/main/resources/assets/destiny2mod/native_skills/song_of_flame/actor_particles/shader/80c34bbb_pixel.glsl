#version 430
uniform vec4 C_cb0[7];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[14];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=fma((v4).yxyy,(C_cb12[12]).wzww,uintBitsToFloat(uvec4(0xbf800000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).yzyy).xy,((r0).yzyy).xy));r0.y=nativeValue1.y;
vec4 nativeValue2=sourceSat(fma(abs((r0).xxxx),uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))));r0.x=nativeValue2.x;
vec4 nativeValue3=sqrt((r0).yyyy);r0.y=nativeValue3.y;
vec4 nativeValue4=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40a00000u,0x40a00000u,0x40a00000u,0x40a00000u)));r0.y=nativeValue4.y;
vec4 nativeValue5=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=texture(C_t0_s2,((v0).xyxx).xy).yxwz;r0.yz=nativeValue7.yz;
vec4 nativeValue8=log2((r0).yyzy);r0.yz=nativeValue8.yz;
vec4 nativeValue9=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x400ccccdu,0x400ccccdu,0x00000000u)));r0.yz=nativeValue9.yz;
vec4 nativeValue10=exp2((r0).yyzy);r0.yz=nativeValue10.yz;
vec4 nativeValue11=fma((r0).zzzz,(r0).xxxx,-((r0).zzzz));r0.x=nativeValue11.x;
vec4 nativeValue12=fma((C_cb12[13]).yyyy,(r0).xxxx,(r0).zzzz);r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.y=nativeValue13.y;
vec4 nativeValue14=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.y=nativeValue14.y;
vec4 nativeValue15=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat(((r0).xxxx)*((v3).yyyy));r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((r0).yyyy);r0.z=nativeValue17.z;
vec4 nativeValue18=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue18.x;
vec4 nativeValue19=((r0).yyyy)*((C_cb0[6]).xyzx);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r1).xyzx)*((v3).zzzz);r1.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue24.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue25=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue25.y;
vec4 nativeValue26=sqrt((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue27.y;
vec4 nativeValue28=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue28.y;
vec4 nativeValue29=sqrt((r0).yyyy);r2.z=nativeValue29.z;
vec4 nativeValue30=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue30.xy;
vec4 nativeValue31=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue31.y;
vec4 nativeValue32=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r0.z=nativeValue32.z;
vec4 nativeValue33=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue33.z;
vec4 nativeValue34=fma((r0).yyyy,(r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue34.y;
vec4 nativeValue35=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue37.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
