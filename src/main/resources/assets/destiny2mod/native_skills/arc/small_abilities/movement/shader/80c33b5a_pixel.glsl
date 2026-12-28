#version 430
uniform vec4 C_cb0[10];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t4_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbe19999au,0xbe19999au,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(v4).xyxx,(v4).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=log2((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue7.x;
vec4 nativeValue8=exp2((r0).xxxx);r0.x=nativeValue8.x;
vec4 nativeValue9=fma((v0).xxyx,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue9.yz;
vec4 nativeValue10=texture(C_t4_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=fma((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x403bafb8u,0x3ed4a234u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3d8a0903u,0x3d378034u,0x00000000u)));r0.yz=nativeValue12.yz;
vec4 nativeValue13=sourceSat(((r0).xxxx)*((v10).yyyy));r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).yyyy)*((v10).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=fma((r0).zzzz,(v10).xxxx,(v0).wwww);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue16.zw;
vec4 nativeValue17=((v11).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue17.xy;
vec4 nativeValue18=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue18.xy;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue19.xy;
vec4 nativeValue20=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue24.y;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)+((v9).yyyy);r1.y=nativeValue26.y;
vec4 nativeValue27=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue27.y;
vec4 nativeValue28=fma((v0).xxxy,(C_cb0[9]).xxxy,(C_cb0[9]).zzzw);r0.zw=nativeValue28.zw;
vec4 nativeValue29=texture(C_t0_s2,((r0).zwzz).xy).xyzw;r1.x=nativeValue29.x;
vec4 nativeValue30=texture(C_t1_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r0).xxxx)*((r1).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue37.z;
vec4 nativeValue38=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue38.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue39=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue39.z;
vec4 nativeValue40=sqrt((r0).zzzz);r0.z=nativeValue40.z;
vec4 nativeValue41=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue41.z;
vec4 nativeValue42=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue42.z;
vec4 nativeValue43=sqrt((r0).zzzz);r2.z=nativeValue43.z;
vec4 nativeValue44=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue44.z;
vec4 nativeValue45=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=(v10).zzzz;r2.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue51.z;
vec4 nativeValue52=((r1).xxyz)*((r2).xxxz);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=(C_cb13[1]).wwww;r1.x=nativeValue53.x;
vec4 nativeValue54=(v10).zzzz;r1.z=nativeValue54.z;
vec4 nativeValue55=((r0).yyzw)*((r1).xxxz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).yyzw)*((C_cb13[1]).xxxw);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).yyzy)*((C_cb8[7]).xxyx);r0.yz=nativeValue57.yz;
vec4 nativeValue58=((r0).wwww)*((C_cb13[1]).xxxx);r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((C_cb8[7]).zzzz);r1.z=nativeValue59.z;
vec4 nativeValue60=((r0).yzyy)*(uintBitsToFloat(uvec4(0x3dedf8b1u,0x3f087ffeu,0x00000000u,0x00000000u)));r1.xy=nativeValue60.xy;
vec4 nativeValue61=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue62.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD10;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyz=(Native_TEXCOORD10).xyz;v11.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
