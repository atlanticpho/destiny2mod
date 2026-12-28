#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s3;
uniform sampler2D C_t0_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=texture(C_t1_s3,((v0).xyxx).xy).xyzw;r0.x=nativeValue0.x;
vec4 nativeValue1=log2((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue2.x;
vec4 nativeValue3=exp2((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=sourceSat(fma((r0).xxxx,(v5).wwww,(v5).zzzz));r0.y=nativeValue4.y;
vec4 nativeValue5=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0x00000000u,0xbf000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x00000000u,0x3f000000u,0x00000000u)));r0.xz=nativeValue5.xz;
vec4 nativeValue6=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue6.w;
vec4 nativeValue7=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue7.y;
vec4 nativeValue8=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue8.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue9=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue9.xy;
vec4 nativeValue10=(-(abs((r1).yyyy)))+(abs((r1).xxxx));r0.w=nativeValue10.w;
vec4 nativeValue11=(abs((r1).yyyy))+(abs((r1).xxxx));r1.z=nativeValue11.z;
vec4 nativeValue12=((r0).wwww)/((r1).zzzz);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxy))*0xffffffffu);r1.zw=nativeValue14.zw;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r1).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.xy=nativeValue15.xy;
vec4 nativeValue16=vec4(dot((abs((r1).xyxx)).xy,(abs((r1).xyxx)).xy));r1.y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zzzw)))+(floatBitsToUint((r2).xxxy)));r1.zw=nativeValue17.zw;
vec4 nativeValue18=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).zzzw))));r1.zw=nativeValue18.zw;
vec4 nativeValue19=fma((r0).wwww,(r1).wwww,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)*((r1).zzzz);r0.w=nativeValue20.w;
vec4 nativeValue21=((r0).wwww)*(uintBitsToFloat(uvec4(0x3e000000u,0x3e000000u,0x3e000000u,0x3e000000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=fract((r0).wwww);r1.x=nativeValue22.x;
vec4 nativeValue23=fma((r1).xyxx,(v3).xyxx,(v3).zwzz);r1.xy=nativeValue23.xy;
vec4 nativeValue24=texture(C_t0_s3,((r1).xyxx).xy).xyzw;r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=sourceMax((v5).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue25.w;
vec4 nativeValue26=log2((r0).wwww);r0.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue27.w;
vec4 nativeValue28=exp2((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=(-((r0).wwww))+((r1).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue30.w;
vec4 nativeValue31=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue31.w;
vec4 nativeValue32=((r1).xyzx)/((r0).wwww);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue34.x;
vec4 nativeValue35=(v1).wwww;r2.yz=nativeValue35.yz;
vec4 nativeValue36=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=(v1).wwww;r2.x=nativeValue37.x;
vec4 nativeValue38=(C_cb13[1]).wwww;r2.yz=nativeValue38.yz;
vec4 nativeValue39=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r1).xyzx)*((C_cb13[1]).wxxw);r1.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).xxxx)*((C_cb13[1]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=((r1).yzyy)*((C_cb8[7]).yzyy);r1.xy=nativeValue42.xy;
vec4 nativeValue43=((r0).wwww)*((C_cb8[7]).xxxx);r2.x=nativeValue43.x;
vec4 nativeValue44=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue44.w;
vec4 nativeValue45=sqrt((r0).wwww);r0.w=nativeValue45.w;
vec4 nativeValue46=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.z=nativeValue46.z;
vec4 nativeValue47=sourceSat(fma((r0).wwww,(C_cb0[112]).xxxx,(C_cb0[112]).yyyy));r0.w=nativeValue47.w;
vec4 nativeValue48=sourceMin((r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue48.z;
vec4 nativeValue49=sqrt((r1).zzzz);r3.z=nativeValue49.z;
vec4 nativeValue50=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue50.xy;
vec4 nativeValue51=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue51.z;
vec4 nativeValue52=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r1).zzzz,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r1).xxyx)*((r4).wwww);r2.yz=nativeValue55.yz;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u));r1.yz=nativeValue56.yz;
vec4 nativeValue57=(r4).wwww;r1.x=nativeValue57.x;
vec4 nativeValue58=fma((r2).xyzx,(r1).xyzx,(r4).xyzx);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r3).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue61.xy;
vec4 nativeValue62=intBitsToFloat(sourceFtoi((r3).xyxx));r3.xy=nativeValue62.xy;
vec4 nativeValue63=((r2).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r0).wwww,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r2).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue68.zw;
vec4 nativeValue69=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzwx;r0.w=nativeValue69.w;
vec4 nativeValue70=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue70.w;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue71.w;
vec4 nativeValue72=fma((r0).zzzz,(v5).yyyy,(v0).wwww);r0.z=nativeValue72.z;
vec4 nativeValue73=((r0).xxxx)*((v5).yyyy);r0.x=nativeValue73.x;
vec4 nativeValue74=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue74.z;
vec4 nativeValue75=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue75.x;
vec4 nativeValue76=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue76.x;
vec4 nativeValue77=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue79.xyz;
vec4 nativeValue80=(r0).xxxx;o0.w=nativeValue80.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD6).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
