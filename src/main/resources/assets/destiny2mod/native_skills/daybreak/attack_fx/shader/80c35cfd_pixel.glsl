#version 430
uniform vec4 C_cb0[114];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=((v4).wwww)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.x=nativeValue0.x;
vec4 nativeAngle1=(r0).xxxx;
vec4 nativeValue1=sin(nativeAngle1);r1.x=nativeValue1.x;
vec4 nativeValue2=cos(nativeAngle1);r2.x=nativeValue2.x;
vec4 nativeAngle3=-((r0).xxxx);
vec4 nativeValue3=sin(nativeAngle3);r0.x=nativeValue3.x;

vec4 nativeValue5=(r1).xxxx;r0.z=nativeValue5.z;
vec4 nativeValue6=(r2).xxxx;r0.y=nativeValue6.y;
vec4 nativeValue7=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue7.xy;
vec4 nativeValue8=vec4(dot(((r0).yzyy).xy,((r1).xyxx).xy));r0.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot(((r0).xyxx).xy,((r1).xyxx).xy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue11.x;
vec4 nativeValue12=texture(C_t4_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbd4ccccdu,0xbd4ccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue14.xy;
vec4 nativeValue15=fma((r0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue15.xy;
vec4 nativeValue16=texture(C_t0_s1,((r0).xyxx).xy).yzxw;r0.z=nativeValue16.z;
vec4 nativeValue17=((v5).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue17.xy;
vec4 nativeValue18=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue18.xy;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue19.xy;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue20.zw;
vec4 nativeValue21=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue22.w;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue23.w;
vec4 nativeValue24=texture(C_t2_s1,((v0).xyxx).xy).xyzw;r1.x=nativeValue24.x;
vec4 nativeValue25=log2((r1).xxxx);r1.x=nativeValue25.x;
vec4 nativeValue26=((r1).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.x=nativeValue26.x;
vec4 nativeValue27=exp2((r1).xxxx);r1.x=nativeValue27.x;
vec4 nativeValue28=texture(C_t3_s1,((v0).xyxx).xy).yxzw;r1.y=nativeValue28.y;
vec4 nativeValue29=log2((r1).yyyy);r1.y=nativeValue29.y;
vec4 nativeValue30=((r1).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.y=nativeValue30.y;
vec4 nativeValue31=exp2((r1).yyyy);r1.y=nativeValue31.y;
vec4 nativeValue32=((r1).yyyy)*((r1).xxxx);r1.x=nativeValue32.x;
vec4 nativeValue33=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3efd2f1au,0x3efd2f1au,0x3efd2f1au,0x3efd2f1au)),(v0).wwww);r1.y=nativeValue33.y;
vec4 nativeValue34=sourceSat(((r1).xxxx)*((v1).wwww));r1.x=nativeValue34.x;
vec4 nativeValue35=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3db7e910u,0x3db7e910u,0x3db7e910u,0x3db7e910u)));r1.y=nativeValue35.y;
vec4 nativeValue36=sourceSat(((r0).wwww)+(-((r1).yyyy)));r0.w=nativeValue36.w;
vec4 nativeValue37=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3fa8346eu,0x00000000u,0x00000000u)));r0.xy=nativeValue37.xy;
vec4 nativeValue38=texture(C_t1_s2,((r0).zyzz).xy).wxyz;r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r1).xxxx)*((r0).yyzw);r1.yzw=nativeValue42.yzw;
vec4 nativeValue43=sourceSat(((r1).xxxx)*((v0).zzzz));r2.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan((r1).yzwy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue45.x;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue46.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue47.x;
vec4 nativeValue48=(C_cb0[11]).xxxx;r1.yz=nativeValue48.yz;
vec4 nativeValue49=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=(C_cb0[11]).xxxx;r1.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(0x00000000u,0x3e4e5e24u,0x3d1ea572u,0x00000000u));r1.yz=nativeValue51.yz;
vec4 nativeValue52=((r0).yzwy)*((r1).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue53.y;
vec4 nativeValue54=inversesqrt((r0).yyyy);r0.y=nativeValue54.y;
vec4 nativeValue55=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.x=nativeValue56.x;
vec4 nativeValue57=inversesqrt((r1).xxxx);r1.x=nativeValue57.x;
vec4 nativeValue58=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=vec4(dot(((r1).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue59.y;
vec4 nativeValue60=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue60.y;
vec4 nativeValue61=(-((r0).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue61.xy;
vec4 nativeValue62=log2((r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=((r0).yyyy)*((C_cb0[112]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=exp2((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue65.z;
vec4 nativeValue66=fma((C_cb0[113]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue66.y;
vec4 nativeValue67=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xc04b668cu,0xc04b668cu,0xc04b668cu,0xc04b668cu)),uintBitsToFloat(uvec4(0x3fc46751u,0x3fc46751u,0x3fc46751u,0x3fc46751u))));r0.y=nativeValue68.y;
vec4 nativeValue69=(-((r0).yyyy))+((C_cb0[109]).xyzw);r1.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r0).xxxx)*((r1).wwww);r0.x=nativeValue71.x;
vec4 nativeValue72=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue74.yzw;
vec4 nativeValue75=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue76.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
