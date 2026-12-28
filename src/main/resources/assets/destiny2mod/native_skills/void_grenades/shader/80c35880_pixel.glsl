#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
uniform sampler2D C_t0_s3;
uniform sampler2D C_t1_s4;
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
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
vec4 nativeValue12=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue12.x;
vec4 nativeValue13=log2((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue14.x;
vec4 nativeValue15=exp2((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t2_s3,((v0).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(((r0).xxxx)*((v3).zzzz));r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue22.z;
vec4 nativeValue23=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue24.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue25=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3ec9ba5eu,0x3ec9ba5eu,0x3ec9ba5eu,0x3ec9ba5eu)),uintBitsToFloat(uvec4(0x3ebdf3b6u,0x3ebdf3b6u,0x3ebdf3b6u,0x3ebdf3b6u)));r0.z=nativeValue25.z;
vec4 nativeValue26=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3ddf3b63u,0x3ddf3b63u,0x3ddf3b63u,0x3ddf3b63u)),(v0).wwww);r0.x=nativeValue26.x;
vec4 nativeValue27=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3dfbe76du,0x3dfbe76du,0x3dfbe76du,0x3dfbe76du)));r0.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue28.zw;
vec4 nativeValue29=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue29.xy;
vec4 nativeValue30=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue30.xy;
vec4 nativeValue31=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue31.xy;
vec4 nativeValue32=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue32.w;
vec4 nativeValue33=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue33.w;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).xxxx))+((r0).wwww);r0.x=nativeValue35.x;
vec4 nativeValue36=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue36.x;
vec4 nativeValue37=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue37.y;
vec4 nativeValue38=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.xz=nativeValue38.xz;
vec4 nativeValue39=texture(C_t0_s3,((r0).xzxx).xy).xyzw;r1.x=nativeValue39.x;
vec4 nativeValue40=texture(C_t1_s4,((r1).xyxx).xy).xwyz;r0.xzw=nativeValue40.xzw;
vec4 nativeValue41=(-((r1).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue41.x;
vec4 nativeValue42=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue42.y;
vec4 nativeValue43=((r0).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r0.xzw=nativeValue43.xzw;
vec4 nativeValue44=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r0.xzw=nativeValue44.xzw;
vec4 nativeValue45=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue45.xzw;
vec4 nativeValue46=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue46.xzw;
vec4 nativeValue47=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue47.xzw;
vec4 nativeValue48=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue48.xzw;
vec4 nativeValue49=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r1).xxxx);r1.x=nativeValue50.x;
vec4 nativeValue51=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue51.y;
vec4 nativeValue52=sourceSat(fma((r1).xxxx,(C_cb0[112]).xxxx,(C_cb0[112]).yyyy));r1.x=nativeValue52.x;
vec4 nativeValue53=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue53.y;
vec4 nativeValue54=sqrt((r1).yyyy);r2.z=nativeValue54.z;
vec4 nativeValue55=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue55.y;
vec4 nativeValue56=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r0).xxzw)*((r3).wwww);r0.xzw=nativeValue59.xzw;
vec4 nativeValue60=fma((r0).xxzw,uintBitsToFloat(uvec4(0x41e65182u,0x00000000u,0x418fbdf4u,0x4275ebbau)),(r3).xxyz);r0.xzw=nativeValue60.xzw;
vec4 nativeValue61=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue67.xzw;
vec4 nativeValue68=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue68.xyz;
vec4 nativeValue69=(r0).yyyy;o0.w=nativeValue69.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyz=(Native_TEXCOORD3).xyz;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
