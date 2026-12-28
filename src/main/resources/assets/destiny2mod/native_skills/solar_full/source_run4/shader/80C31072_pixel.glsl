#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v3).xxxx)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.x=nativeValue0.x;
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
vec4 nativeValue12=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue12.x;
vec4 nativeValue13=log2((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue14.x;
vec4 nativeValue15=exp2((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t2_s2,((v0).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3ec9ba5eu,0x3ec9ba5eu,0x3ec9ba5eu,0x3ec9ba5eu)),uintBitsToFloat(uvec4(0x3ebdf3b6u,0x3ebdf3b6u,0x3ebdf3b6u,0x3ebdf3b6u)));r0.y=nativeValue21.y;
vec4 nativeValue22=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3ddf3b63u,0x3ddf3b63u,0x3ddf3b63u,0x3ddf3b63u)),(v0).wwww);r0.z=nativeValue22.z;
vec4 nativeValue23=log2((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3dfbe76du,0x3dfbe76du,0x3dfbe76du,0x3dfbe76du)));r0.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue25.zw;
vec4 nativeValue26=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue26.xy;
vec4 nativeValue27=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue27.xy;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue28.xy;
vec4 nativeValue29=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue32.z;
vec4 nativeValue33=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue33.y;
vec4 nativeValue34=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue34.y;
vec4 nativeValue35=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue35.yz;
vec4 nativeValue36=texture(C_t0_s2,((r0).yzyy).xy).xyzw;r1.x=nativeValue36.x;
vec4 nativeValue37=texture(C_t1_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[118]).xxxx);r1.y=nativeValue42.y;
vec4 nativeValue43=((r0).xxxx)*((r1).yyyy);r0.x=nativeValue43.x;
vec4 nativeValue44=exp2((r0).xxxx);r0.x=nativeValue44.x;
vec4 nativeValue45=sourceSat(((r0).xxxx)*((v3).yyyy));r0.x=nativeValue45.x;
vec4 nativeValue46=((r0).xxxx)*((r0).yyzw);r1.yzw=nativeValue46.yzw;
vec4 nativeValue47=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r1).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.yzw=nativeValue48.yzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue49.y;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r1).yyyy)));r1.y=nativeValue50.y;
if(floatBitsToUint((r1).yyyy).x!=0u)discard;
vec4 nativeValue51=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue51.y;
vec4 nativeValue52=sqrt((r1).yyyy);r1.y=nativeValue52.y;
vec4 nativeValue53=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=sqrt((r1).yyyy);r2.z=nativeValue55.z;
vec4 nativeValue56=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue56.y;
vec4 nativeValue57=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue57.z;
vec4 nativeValue58=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue58.z;
vec4 nativeValue59=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue59.y;
vec4 nativeValue60=((r0).xxxx)*((r1).yyyy);r0.x=nativeValue60.x;
vec4 nativeValue61=((r1).xxxx)*((r0).xxxx);r0.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.x=nativeValue62.x;
vec4 nativeValue63=(C_cb0[14]).yyyy;r1.yz=nativeValue63.yz;
vec4 nativeValue64=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=(C_cb0[14]).yyyy;r1.x=nativeValue65.x;
vec4 nativeValue66=(C_cb13[1]).wwww;r1.yz=nativeValue66.yz;
vec4 nativeValue67=((r0).yyzw)*((r1).xxyz);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=((r0).yyzw)*((C_cb13[1]).wwxx);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).yyyy)*((C_cb13[1]).xxxx);r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).zzzw)*((C_cb8[7]).yyyz);r0.zw=nativeValue70.zw;
vec4 nativeValue71=((r0).zzwz)*(uintBitsToFloat(uvec4(0x00000000u,0x3e4e64b2u,0x3d1c7bccu,0x00000000u)));r1.yz=nativeValue71.yz;
vec4 nativeValue72=((r0).yyyy)*((C_cb8[7]).xxxx);r1.x=nativeValue72.x;
vec4 nativeValue73=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue74.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
