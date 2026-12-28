#version 430
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t0_s1;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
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
vec4 nativeValue15=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceMax((v5).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue16.w;
vec4 nativeValue17=log2((r0).wwww);r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue18.w;
vec4 nativeValue19=exp2((r0).wwww);r0.w=nativeValue19.w;
vec4 nativeValue20=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue23.xyz;
vec4 nativeValue24=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t0_s1,((v0).xyxx).xy).yzwx;r0.w=nativeValue25.w;
vec4 nativeValue26=log2((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue27.w;
vec4 nativeValue28=exp2((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(((r0).wwww)*((v6).xxxx));r1.x=nativeValue29.x;
vec4 nativeValue30=((r0).xxyz)*((r1).xxxx);r1.yzw=nativeValue30.yzw;
vec4 nativeValue31=sourceSat(((r1).xxxx)*((v0).zzzz));r1.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue32.yzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue34.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue35=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.y=nativeValue35.y;
vec4 nativeValue36=fma((r0).wwww,uintBitsToFloat(uvec4(0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu,0xbf4ccccdu)),(v0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r0.w=nativeValue37.w;
vec4 nativeValue38=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue38.zw;
vec4 nativeValue39=((v7).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue39.xy;
vec4 nativeValue40=((r3).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue40.zw;
vec4 nativeValue41=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue41.xy;
vec4 nativeValue42=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r1.z=nativeValue42.z;
vec4 nativeValue43=fma((r1).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.z=nativeValue43.z;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue44.z;
vec4 nativeValue45=(-((r0).wwww))+((r1).zzzz);r0.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(((r0).wwww)/((r1).yyyy));r0.w=nativeValue46.w;
vec4 nativeValue47=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue47.w;
vec4 nativeValue48=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue48.w;
vec4 nativeValue49=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue49.y;
vec4 nativeValue50=sqrt((r1).yyyy);r1.y=nativeValue50.y;
vec4 nativeValue51=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue52.y;
vec4 nativeValue53=sqrt((r1).yyyy);r3.z=nativeValue53.z;
vec4 nativeValue54=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue54.y;
vec4 nativeValue55=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue55.z;
vec4 nativeValue56=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue56.z;
vec4 nativeValue57=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue58.x;
vec4 nativeValue59=((r0).wwww)*((r1).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=(v6).yyyy;r1.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue61.z;
vec4 nativeValue62=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue62.xyz;
vec4 nativeValue63=(C_cb13[1]).wwww;r1.x=nativeValue63.x;
vec4 nativeValue64=(v6).yyyy;r1.z=nativeValue64.z;
vec4 nativeValue65=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r0).xyxx)*((C_cb8[7]).xyxx);r0.xy=nativeValue67.xy;
vec4 nativeValue68=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue68.z;
vec4 nativeValue69=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue69.z;
vec4 nativeValue70=((r0).xyxx)*(uintBitsToFloat(uvec4(0x3e072b02u,0x3e79b77cu,0x00000000u,0x00000000u)));r1.xy=nativeValue70.xy;
vec4 nativeValue71=((r0).wwww)*((r1).xyzx);o0.xyz=nativeValue71.xyz;
vec4 nativeValue72=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue72.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xy=(Native_TEXCOORD6).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
