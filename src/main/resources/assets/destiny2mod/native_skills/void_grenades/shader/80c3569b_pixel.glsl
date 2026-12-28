#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2;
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
vec4 nativeValue15=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceMax((v5).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue16.w;
vec4 nativeValue17=log2((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue18.w;
vec4 nativeValue19=exp2((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).xyzx)*((C_cb0[11]).xyzx);r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r0).xyzx)*((v5).zzzz);r0.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r0).wwww);r0.w=nativeValue30.w;
vec4 nativeValue31=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue32.w;
vec4 nativeValue33=sqrt((r0).wwww);r1.z=nativeValue33.z;
vec4 nativeValue34=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue34.xy;
vec4 nativeValue35=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue35.w;
vec4 nativeValue36=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue36.z;
vec4 nativeValue37=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue37.xy;
vec4 nativeValue38=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue38.xy;
vec4 nativeValue39=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue39.x;
vec4 nativeValue40=fma((r0).wwww,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue40.w;
vec4 nativeValue41=texture(C_t1_s2,((v0).xyxx).xy).xyzw;r1.x=nativeValue41.x;
vec4 nativeValue42=log2((r1).xxxx);r1.x=nativeValue42.x;
vec4 nativeValue43=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue43.x;
vec4 nativeValue44=exp2((r1).xxxx);r1.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(((r1).xxxx)*((v5).yyyy));r1.y=nativeValue45.y;
vec4 nativeValue46=fma((r1).xxxx,uintBitsToFloat(uvec4(0xbdccccccu,0x00000000u,0xbe19999au,0x00000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x3e19999au,0x00000000u)));r1.xz=nativeValue46.xz;
vec4 nativeValue47=sourceSat(((r1).yyyy)*((v0).zzzz));r1.y=nativeValue47.y;
vec4 nativeValue48=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.w=nativeValue48.w;
vec4 nativeValue49=((r1).wwww)*((r1).yyyy);r1.y=nativeValue49.y;
vec4 nativeValue50=((r0).wwww)*((r1).yyyy);r0.w=nativeValue50.w;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue51.zw;
vec4 nativeValue52=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yxzw;r1.y=nativeValue52.y;
vec4 nativeValue53=fma((r1).yyyy,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.y=nativeValue53.y;
vec4 nativeValue54=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).yyyy);r1.y=nativeValue54.y;
vec4 nativeValue55=fma((r1).zzzz,uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)),(v0).wwww);r1.z=nativeValue55.z;
vec4 nativeValue56=((r1).xxxx)*(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).zzzz))+((r1).yyyy);r1.y=nativeValue57.y;
vec4 nativeValue58=sourceSat(((r1).yyyy)/((r1).xxxx));r1.x=nativeValue58.x;
vec4 nativeValue59=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue59.x;
vec4 nativeValue60=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue60.x;
vec4 nativeValue61=((r0).wwww)*((r1).xxxx);r0.w=nativeValue61.w;
vec4 nativeValue62=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue62.xyz;
vec4 nativeValue63=sourceSat((C_cb0[97]).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r0).wwww);o0.w=nativeValue64.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
