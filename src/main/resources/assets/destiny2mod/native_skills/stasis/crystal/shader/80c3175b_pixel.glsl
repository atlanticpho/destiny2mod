#version 430
uniform vec4 C_cb0[110];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t4_s2;
uniform sampler2D C_t0_s2;
uniform sampler2D C_t2_s2;
uniform sampler2D C_t3_s2;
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
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t4_s2,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0x00000000u,0x00000000u)));r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r0.xy=nativeValue4.xy;
vec4 nativeValue5=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue5.x;
vec4 nativeValue6=texture(C_t2_s2,((v0).xyxx).xy).yzxw;r0.z=nativeValue6.z;
vec4 nativeValue7=log2((r0).zzzz);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue8.z;
vec4 nativeValue9=exp2((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=texture(C_t3_s2,((v0).xyxx).xy).yzwx;r0.w=nativeValue10.w;
vec4 nativeValue11=log2((r0).wwww);r0.w=nativeValue11.w;
vec4 nativeValue12=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue12.w;
vec4 nativeValue13=exp2((r0).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=((r0).wwww)*((r0).zzzz);r0.z=nativeValue14.z;
vec4 nativeValue15=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbe353f7du,0xbe353f7du,0xbe353f7du,0xbe353f7du)),(v0).wwww);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)+(uintBitsToFloat(uvec4(0x3e353f7du,0x3e353f7du,0x3e353f7du,0x3e353f7du)));r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue17.zw;
vec4 nativeValue18=((v4).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue18.xy;
vec4 nativeValue19=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue19.xy;
vec4 nativeValue20=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue20.xy;
vec4 nativeValue21=sourceLoad_t10(floatBitsToUint((r1).xyzw)).xyzw;r1.x=nativeValue21.x;
vec4 nativeValue22=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue22.x;
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue23.x;
vec4 nativeValue24=(-((r0).wwww))+((r1).xxxx);r0.w=nativeValue24.w;
vec4 nativeValue25=fma((r0).zzzz,uintBitsToFloat(uvec4(0xbed58107u,0xbed58107u,0xbed58107u,0xbed58107u)),uintBitsToFloat(uvec4(0x3f1851ecu,0x3f1851ecu,0x3f1851ecu,0x3f1851ecu)));r1.x=nativeValue25.x;
vec4 nativeValue26=sourceSat(((r0).zzzz)*((v3).zzzz));r0.z=nativeValue26.z;
vec4 nativeValue27=sourceSat(((r0).wwww)/((r1).xxxx));r0.w=nativeValue27.w;
vec4 nativeValue28=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)+((v3).xxxx);r0.y=nativeValue29.y;
vec4 nativeValue30=texture(C_t1_s3,((r0).xyxx).xy).xyzw;r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceMax((v3).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.x=nativeValue31.x;
vec4 nativeValue32=log2((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue33.x;
vec4 nativeValue34=exp2((r0).xxxx);r0.x=nativeValue34.x;
vec4 nativeValue35=(-((r0).xxxx))+((r1).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=(-((r0).xxxw))+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x3f800000u)));r0.xw=nativeValue36.xw;
vec4 nativeValue37=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.x=nativeValue37.x;
vec4 nativeValue38=((r1).xyzx)/((r0).xxxx);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r0).zzzz)*((r1).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=sourceSat(((r0).zzzz)*((v0).zzzz));r4.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r0.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue44.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue45=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue45.x;
vec4 nativeValue46=sqrt((r0).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue48.x;
vec4 nativeValue49=sqrt((r0).xxxx);r2.z=nativeValue49.z;
vec4 nativeValue50=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.x=nativeValue50.x;
vec4 nativeValue51=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xwyz;r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue52.y;
vec4 nativeValue53=fma((r0).xxxx,(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue53.x;
vec4 nativeValue54=(v3).wwww;r2.x=nativeValue54.x;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue55.z;
vec4 nativeValue56=((r1).xyzx)*((r2).xxzx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=uintBitsToFloat(uvec4(0x3e072b02u,0x3e79b77cu,0x00000000u,0x00000000u));r2.xy=nativeValue57.xy;
vec4 nativeValue58=(v3).wwww;r2.z=nativeValue58.z;
vec4 nativeValue59=((r1).xyzx)*((r2).xyzx);r4.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue60.y;
vec4 nativeValue61=inversesqrt((r0).yyyy);r0.y=nativeValue61.y;
vec4 nativeValue62=((r0).yyyy)*((v1).xyzx);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.y=nativeValue63.y;
vec4 nativeValue64=inversesqrt((r0).yyyy);r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*((v2).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue66.y;
vec4 nativeValue67=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue67.y;
vec4 nativeValue68=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue68.y;
vec4 nativeValue69=fma(-((r0).yyyy),(r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue69.y;
vec4 nativeValue70=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u,0xbf9c0cc8u)),uintBitsToFloat(uvec4(0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u,0x3f9c0cc8u)));r0.y=nativeValue70.y;
vec4 nativeValue71=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue71.y;
vec4 nativeValue72=(-((r0).yyyy))+((C_cb0[109]).xyzw);r1.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r1).xyzw)*((r4).xyzw);r1.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r0).xxxx)*((r1).wwww);r0.x=nativeValue74.x;
vec4 nativeValue75=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r0).wwww)*((r0).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue79.xyz;
vec4 nativeValue80=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue80.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
