#version 430
uniform vec4 C_cb0[98];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*(uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)));r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xxxy,(r0).zzzz,(v0).xxxy);r0.zw=nativeValue4.zw;
vec4 nativeValue5=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=(-(abs((r0).wwww)))+(abs((r0).zzzz));r1.x=nativeValue6.x;
vec4 nativeValue7=(abs((r0).wwww))+(abs((r0).zzzz));r1.y=nativeValue7.y;
vec4 nativeValue8=((r1).xxxx)/((r1).yyyy);r1.x=nativeValue8.x;
vec4 nativeValue9=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue9.x;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zzwz))*0xffffffffu);r1.yz=nativeValue10.yz;
vec4 nativeValue11=uintBitsToFloat(uvec4(lessThan((r0).zwzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue11.xy;
vec4 nativeValue12=vec4(dot((abs((r0).zwzz)).xy,(abs((r0).zwzz)).xy));r3.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).yyyz)))+(floatBitsToUint((r2).xxxy)));r0.zw=nativeValue13.zw;
vec4 nativeValue14=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzw))));r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma((r1).xxxx,(r0).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.z=nativeValue17.z;
vec4 nativeValue18=fract((r0).zzzz);r3.x=nativeValue18.x;
vec4 nativeValue19=fma((r3).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue19.zw;
vec4 nativeValue20=texture(C_t0_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue20.z;
vec4 nativeValue21=log2((r0).zzzz);r0.z=nativeValue21.z;
vec4 nativeValue22=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue22.z;
vec4 nativeValue23=exp2((r0).zzzz);r0.z=nativeValue23.z;
vec4 nativeValue24=((r0).zzzz)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.z=nativeValue24.z;
vec4 nativeValue25=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.z=nativeValue25.z;
vec4 nativeValue26=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue26.z;
vec4 nativeValue27=((r0).zzzz)*((v4).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r1).xyzx)*((v1).wwww);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot((uintBitsToFloat(uvec4(0xbf800000u,0xb3bbbd2eu,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.z=nativeValue31.z;
vec4 nativeValue32=vec4(dot((uintBitsToFloat(uvec4(0x33bbbd2eu,0xbf800000u,0x00000000u,0x00000000u))).xy,((r0).xyxx).xy));r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue35.x;
vec4 nativeValue36=log2((r0).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue37.x;
vec4 nativeValue38=exp2((r0).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=texture(C_t2_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue39.y;
vec4 nativeValue40=log2((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue41.y;
vec4 nativeValue42=exp2((r0).yyyy);r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=sourceSat(((r0).xxxx)*((v5).wwww));r0.y=nativeValue44.y;
vec4 nativeValue45=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e99999au,0x00000000u,0xbf4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f4ccccdu,0x00000000u)));r0.xz=nativeValue45.xz;
vec4 nativeValue46=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue46.y;
vec4 nativeValue47=vec4(dot(((C_cb8[7]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.w=nativeValue47.w;
vec4 nativeValue48=((r0).wwww)*((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=fma((r0).zzzz,(v5).zzzz,(v0).wwww);r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).xxxx)*((v5).zzzz);r0.x=nativeValue50.x;
vec4 nativeValue51=((v6).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue51.xy;
vec4 nativeValue52=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue52.xy;
vec4 nativeValue53=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue54.zw;
vec4 nativeValue55=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue55.w;
vec4 nativeValue56=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue57.w;
vec4 nativeValue58=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue58.z;
vec4 nativeValue59=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue59.x;
vec4 nativeValue60=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue60.x;
vec4 nativeValue61=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=sourceSat((C_cb0[97]).xxxx);r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((r0).xxxx);o0.w=nativeValue65.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD6).w;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
