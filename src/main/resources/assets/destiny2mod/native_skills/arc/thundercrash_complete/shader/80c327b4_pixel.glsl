#version 430
uniform vec4 C_cb0[11];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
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
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t3_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbccccccdu,0xbccccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=fma((v0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f000000u)));r0.zw=nativeValue6.zw;
vec4 nativeValue7=texture(C_t2_s2,((r0).zwzz).xy).yzxw;r0.z=nativeValue7.z;
vec4 nativeValue8=log2((r0).zzzz);r0.z=nativeValue8.z;
vec4 nativeValue9=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue9.z;
vec4 nativeValue10=exp2((r0).zzzz);r0.z=nativeValue10.z;
vec4 nativeValue11=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f2fdf3cu,0x3f2fdf3cu,0x3f2fdf3cu,0x3f2fdf3cu)),uintBitsToFloat(uvec4(0x3df7ced9u,0x3df7ced9u,0x3df7ced9u,0x3df7ced9u)));r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).zzzz)*((v5).zyzz);r1.xy=nativeValue12.xy;
vec4 nativeValue13=((r0).wwww)*((v5).yyyy);r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r1).yyyy,uintBitsToFloat(uvec4(0x3e28f5c3u,0x3e28f5c3u,0x3e28f5c3u,0x3e28f5c3u)),(v0).wwww);r0.w=nativeValue14.w;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue15.zw;
vec4 nativeValue16=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue16.xy;
vec4 nativeValue17=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue17.yz;
vec4 nativeValue18=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue18.xy;
vec4 nativeValue19=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue19.y;
vec4 nativeValue20=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue20.y;
vec4 nativeValue21=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue21.y;
vec4 nativeValue22=(-((r0).wwww))+((r1).yyyy);r0.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(((r0).wwww)/((r0).zzzz));r0.z=nativeValue23.z;
vec4 nativeValue24=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)+((v4).zzzz);r0.y=nativeValue25.y;
vec4 nativeValue26=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=texture(C_t1_s3,((r0).xyxx).xy).xywz;r0.xyw=nativeValue27.xyw;
vec4 nativeValue28=sourceMax((v5).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r1.y=nativeValue28.y;
vec4 nativeValue29=log2((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=((r1).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.y=nativeValue30.y;
vec4 nativeValue31=exp2((r1).yyyy);r1.y=nativeValue31.y;
vec4 nativeValue32=((r0).xyxw)+(-((r1).yyyy));r0.xyw=nativeValue32.xyw;
vec4 nativeValue33=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue33.y;
vec4 nativeValue34=sourceMax((r1).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.y=nativeValue34.y;
vec4 nativeValue35=((r0).xyxw)/((r1).yyyy);r0.xyw=nativeValue35.xyw;
vec4 nativeValue36=sourceMax((r0).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyw=nativeValue36.xyw;
vec4 nativeValue37=((v3).wwww)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.y=nativeValue37.y;
vec4 nativeValue38=sourceSat(((r1).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(((r1).yyyy)*((r1).xxxx));r1.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxyw)*((r1).xxxx);r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).xyxw)*((v3).xyxz);r0.xyw=nativeValue41.xyw;
vec4 nativeValue42=((r0).xyxw)*((v5).wwww);r0.xyw=nativeValue42.xyw;
vec4 nativeValue43=((r0).xyxw)*((C_cb13[1]).wwww);r0.xyw=nativeValue43.xyw;
vec4 nativeValue44=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue44.xyw;
vec4 nativeValue45=((r0).xyxw)*((C_cb8[7]).xyxz);r0.xyw=nativeValue45.xyw;
vec4 nativeValue46=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue47.yzw;
vec4 nativeValue48=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue49.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue50=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue50.y;
vec4 nativeValue51=sqrt((r1).yyyy);r1.y=nativeValue51.y;
vec4 nativeValue52=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue53.y;
vec4 nativeValue54=sqrt((r1).yyyy);r3.z=nativeValue54.z;
vec4 nativeValue55=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue55.y;
vec4 nativeValue56=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue56.z;
vec4 nativeValue57=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue57.z;
vec4 nativeValue58=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue58.y;
vec4 nativeValue59=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue59.x;
vec4 nativeValue60=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue60.z;
vec4 nativeValue61=((r0).zzzz)*((r0).xywx);o0.xyz=nativeValue61.xyz;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue62.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
