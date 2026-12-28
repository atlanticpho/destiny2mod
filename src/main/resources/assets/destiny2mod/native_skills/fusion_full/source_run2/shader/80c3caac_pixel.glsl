#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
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
vec4 nativeValue15=texture(C_t2_s3,((r0).xyxx).xy).xyzw;r0.x=nativeValue15.x;
vec4 nativeValue16=texture(C_t1_s3,((v0).xyxx).xy).yxzw;r0.y=nativeValue16.y;
vec4 nativeValue17=log2((r0).yyyy);r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue18.y;
vec4 nativeValue19=exp2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue20.x;
vec4 nativeValue21=sourceSat(fma((r0).xxxx,(v1).wwww,(C_cb0[12]).zzzz));r0.y=nativeValue21.y;
vec4 nativeValue22=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).xxxx,(C_cb0[12]).yyyy,(v0).wwww);r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue26.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue27=sourceMax(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(C_cb0[12]).xxxx);r0.z=nativeValue27.z;
vec4 nativeValue28=log2((r0).zzzz);r0.z=nativeValue28.z;
vec4 nativeValue29=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue29.z;
vec4 nativeValue30=exp2((r0).zzzz);r0.z=nativeValue30.z;
vec4 nativeValue31=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue31.w;
vec4 nativeValue32=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue32.w;
vec4 nativeValue33=texture(C_t0_s3,((v0).xyxx).xy).xyzw;r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=(-((r0).zzzz))+((r1).xyzx);r1.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r1).xyzx)/((r0).wwww);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.x=nativeValue37.x;
vec4 nativeValue38=(C_cb0[12]).wwww;r2.yz=nativeValue38.yz;
vec4 nativeValue39=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=(C_cb0[12]).wwww;r2.x=nativeValue40.x;
vec4 nativeValue41=(C_cb13[1]).wwww;r2.yz=nativeValue41.yz;
vec4 nativeValue42=((r1).xyzx)*((r2).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r1).xyzx)*((C_cb13[1]).wxxw);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r1).xxxx)*((C_cb13[1]).xxxx);r0.z=nativeValue44.z;
vec4 nativeValue45=((r1).yzyy)*((C_cb8[7]).yzyy);r1.xy=nativeValue45.xy;
vec4 nativeValue46=((r0).zzzz)*((C_cb8[7]).xxxx);r2.x=nativeValue46.x;
vec4 nativeValue47=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue47.z;
vec4 nativeValue48=sqrt((r0).zzzz);r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue49.w;
vec4 nativeValue50=sourceSat(fma((r0).zzzz,(C_cb0[112]).xxxx,(C_cb0[112]).yyyy));r0.z=nativeValue50.z;
vec4 nativeValue51=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue51.w;
vec4 nativeValue52=sqrt((r0).wwww);r3.z=nativeValue52.z;
vec4 nativeValue53=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue53.xy;
vec4 nativeValue54=textureLod(C_t21_s2,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue54.w;
vec4 nativeValue55=textureLod(C_t20_s2,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r0).wwww,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r1).xxyx)*((r4).wwww);r2.yz=nativeValue58.yz;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x3e93cf70u,0x3d9633ceu,0x00000000u));r1.yz=nativeValue59.yz;
vec4 nativeValue60=(r4).wwww;r1.x=nativeValue60.x;
vec4 nativeValue61=fma((r2).xyzx,(r1).xyzx,(r4).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=texture(C_t11_s1,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=texture(C_t13_s1,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=((r3).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue64.xy;
vec4 nativeValue65=intBitsToFloat(sourceFtoi((r3).xyxx));r3.xy=nativeValue65.xy;
vec4 nativeValue66=((r2).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r0).zzzz,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r2).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue71.zw;
vec4 nativeValue72=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r0.z=nativeValue72.z;
vec4 nativeValue73=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue73.z;
vec4 nativeValue74=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue74.z;
vec4 nativeValue75=(-((r0).xxxx))+((r0).zzzz);r0.x=nativeValue75.x;
vec4 nativeValue76=(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)))*((C_cb0[12]).yyyy);r0.z=nativeValue76.z;
vec4 nativeValue77=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue77.x;
vec4 nativeValue78=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue78.x;
vec4 nativeValue79=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue79.x;
vec4 nativeValue80=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue80.x;
vec4 nativeValue81=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue81.xyz;
vec4 nativeValue82=(r0).xxxx;o0.w=nativeValue82.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
