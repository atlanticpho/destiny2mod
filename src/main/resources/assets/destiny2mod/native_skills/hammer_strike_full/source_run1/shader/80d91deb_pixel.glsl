#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t2_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=(-(abs((r0).yyyy)))+(abs((r0).xxxx));r0.z=nativeValue1.z;
vec4 nativeValue2=(abs((r0).yyyy))+(abs((r0).xxxx));r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).zzzz)/((r0).wwww);r0.z=nativeValue3.z;
vec4 nativeValue4=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue4.z;
vec4 nativeValue5=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xyxx))*0xffffffffu);r1.xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(lessThan((r0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.zw=nativeValue6.zw;
vec4 nativeValue7=vec4(dot((abs((r0).xyxx)).xy,(abs((r0).xyxx)).xy));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).xyxx)))+(floatBitsToUint((r1).zwzz)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xyxx))));r1.xy=nativeValue9.xy;
vec4 nativeValue10=fma((r0).zzzz,(r1).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.z=nativeValue10.z;
vec4 nativeValue11=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=fract((r0).zzzz);r0.x=nativeValue13.x;
vec4 nativeValue14=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue14.xy;
vec4 nativeValue15=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue16.zw;
vec4 nativeValue17=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue17.xy;
vec4 nativeValue18=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue18.zw;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue19.xy;
vec4 nativeValue20=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue20.z;
vec4 nativeValue21=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue21.z;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue22.z;
vec4 nativeValue23=texture(C_t2_s2,((v0).xyxx).xy).yzwx;r0.w=nativeValue23.w;
vec4 nativeValue24=log2((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue25.w;
vec4 nativeValue26=exp2((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x40000000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue27.xy;
vec4 nativeValue28=sourceSat(fma((r0).wwww,(v5).zzzz,uintBitsToFloat(uvec4(0xbb5844d0u,0xbb5844d0u,0xbb5844d0u,0xbb5844d0u))));r0.w=nativeValue28.w;
vec4 nativeValue29=fma((r1).yyyy,(v5).yyyy,(v0).wwww);r1.y=nativeValue29.y;
vec4 nativeValue30=((r1).xxxx)*((v5).yyyy);r1.x=nativeValue30.x;
vec4 nativeValue31=((r0).zzzz)+(-((r1).yyyy));r0.z=nativeValue31.z;
vec4 nativeValue32=sourceSat(((r0).zzzz)/((r1).xxxx));r0.z=nativeValue32.z;
vec4 nativeValue33=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue33.z;
vec4 nativeValue34=((r0).zzzz)+((v4).wwww);r0.y=nativeValue34.y;
vec4 nativeValue35=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceMax((v5).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue36.x;
vec4 nativeValue37=log2((r0).xxxx);r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue38.x;
vec4 nativeValue39=exp2((r0).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=(-((r0).xxxx))+((r1).xyzx);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=(-((r0).xxzx))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r0.xz=nativeValue41.xz;
vec4 nativeValue42=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue42.x;
vec4 nativeValue43=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r0).wwww)*((r1).xyzx);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=sourceSat(((r0).wwww)*((v0).zzzz));r0.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue49.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue50=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue53.y;
vec4 nativeValue54=sqrt((r0).yyyy);r2.z=nativeValue54.z;
vec4 nativeValue55=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r0.y=nativeValue55.y;
vec4 nativeValue56=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue57.w;
vec4 nativeValue58=fma((r0).yyyy,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue58.y;
vec4 nativeValue59=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue59.x;
vec4 nativeValue60=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue61.x;
vec4 nativeValue62=(v5).wwww;r2.yz=nativeValue62.yz;
vec4 nativeValue63=((r1).xxyz)*((r2).xxyz);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=(v5).wwww;r1.x=nativeValue64.x;
vec4 nativeValue65=(C_cb13[1]).wwww;r1.yz=nativeValue65.yz;
vec4 nativeValue66=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).yyyy)*((C_cb13[1]).xxxx);r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).zzzw)*((C_cb8[7]).yyyz);r0.zw=nativeValue69.zw;
vec4 nativeValue70=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u)));r1.yz=nativeValue70.yz;
vec4 nativeValue71=((r0).yyyy)*((C_cb8[7]).xxxx);r1.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
