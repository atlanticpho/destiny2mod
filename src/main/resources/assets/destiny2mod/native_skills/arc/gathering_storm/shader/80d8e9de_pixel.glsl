#version 430
uniform vec4 C_cb0[112];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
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
vec4 r0,r1;
vec4 nativeValue0=((C_cb0[2]).wwww)*((C_cb0[107]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=floor((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((C_cb0[104]).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v0).xyxx,(C_cb0[103]).xyxx,(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue4.x;
vec4 nativeValue5=log2((r0).xxxx);r0.x=nativeValue5.x;
vec4 nativeValue6=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=exp2((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceSat(fma((r0).xxxx,(C_cb0[111]).xxxx,(v3).wwww));r0.x=nativeValue8.x;
vec4 nativeValue9=texture(C_t0_s2,((v0).xyxx).xy).zxyw;r0.y=nativeValue9.y;
vec4 nativeValue10=(v3).zzzz;r0.z=nativeValue10.z;
vec4 nativeValue11=texture(C_t1_s3,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue11.yzw;
vec4 nativeValue12=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue13.yzw;
vec4 nativeValue14=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue14.yzw;
vec4 nativeValue15=((r0).xxxx)*((r0).yzwy);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue16.x;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r1).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue19.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue20=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue20.x;
vec4 nativeValue21=sqrt((r1).xxxx);r1.x=nativeValue21.x;
vec4 nativeValue22=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue22.x;
vec4 nativeValue23=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue23.x;
vec4 nativeValue24=sqrt((r1).xxxx);r1.z=nativeValue24.z;
vec4 nativeValue25=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue25.xy;
vec4 nativeValue26=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue26.z;
vec4 nativeValue27=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r1.x=nativeValue27.x;
vec4 nativeValue28=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue28.x;
vec4 nativeValue29=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue30.x;
vec4 nativeValue31=(v1).wwww;r1.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue32.z;
vec4 nativeValue33=((r0).yyzw)*((r1).xxxz);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=(C_cb13[1]).wwww;r1.x=nativeValue34.x;
vec4 nativeValue35=(v1).wwww;r1.z=nativeValue35.z;
vec4 nativeValue36=((r0).yyzw)*((r1).xxxz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=((r0).yyzw)*((C_cb13[1]).xxxw);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzy)*((C_cb8[7]).xxyx);r0.yz=nativeValue38.yz;
vec4 nativeValue39=((r0).wwww)*((C_cb13[1]).xxxx);r0.w=nativeValue39.w;
vec4 nativeValue40=((r0).wwww)*((C_cb8[7]).zzzz);r1.z=nativeValue40.z;
vec4 nativeValue41=((r0).yzyy)*(uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x00000000u,0x00000000u)));r1.xy=nativeValue41.xy;
vec4 nativeValue42=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue43.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD4).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
