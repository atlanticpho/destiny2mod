#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s2;
uniform sampler2D C_t1_s2;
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
vec4 nativeValue0=((v3).wwww)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.x=nativeValue0.x;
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
vec4 nativeValue12=((r0).yyyx)+((v3).yyyz);r0.zw=nativeValue12.zw;
vec4 nativeValue13=roundEven((r0).zwzz);r1.xy=nativeValue13.xy;
vec4 nativeValue14=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue14.zw;
vec4 nativeValue15=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue15.xy;
vec4 nativeValue16=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue16.zw;
vec4 nativeValue17=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue18.zw;
vec4 nativeValue19=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue19.xy;
vec4 nativeValue20=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=sourceMax((v4).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.w=nativeValue21.w;
vec4 nativeValue22=log2((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue23.w;
vec4 nativeValue24=exp2((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=(-((r0).wwww))+((r0).xyzx);r0.xyz=nativeValue25.xyz;
vec4 nativeValue26=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue26.w;
vec4 nativeValue27=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).xyzx)/((r0).wwww);r0.xyz=nativeValue28.xyz;
vec4 nativeValue29=sourceMax((r0).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyz=nativeValue29.xyz;
vec4 nativeValue30=((v4).yyyy)*((C_cb0[116]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=floor((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)*((C_cb0[113]).xyxx);r1.xy=nativeValue32.xy;
vec4 nativeValue33=fma((v0).xyxx,(C_cb0[112]).xyxx,(r1).xyxx);r1.xy=nativeValue33.xy;
vec4 nativeValue34=texture(C_t1_s2,((r1).xyxx).xy).yzwx;r0.w=nativeValue34.w;
vec4 nativeValue35=log2((r0).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue36.w;
vec4 nativeValue37=exp2((r0).wwww);r0.w=nativeValue37.w;
vec4 nativeValue38=sourceSat(((r0).wwww)*((v5).xxxx));r1.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e99999au,0xbf4ccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f4ccccdu,0x00000000u)));r1.yz=nativeValue39.yz;
vec4 nativeValue40=((r0).xyzx)*((r1).xxxx);r2.xyz=nativeValue40.xyz;
vec4 nativeValue41=sourceSat(((r1).xxxx)*((v0).zzzz));r0.w=nativeValue41.w;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue44.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue45=((r1).yyyy)*((v4).wwww);r1.x=nativeValue45.x;
vec4 nativeValue46=fma((r1).zzzz,(v4).wwww,(v0).wwww);r1.y=nativeValue46.y;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue47.zw;
vec4 nativeValue48=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue48.xy;
vec4 nativeValue49=((r3).xxxy)*((C_cb12[12]).xxxy);r1.zw=nativeValue49.zw;
vec4 nativeValue50=intBitsToFloat(sourceFtoi((r1).zwzz));r2.xy=nativeValue50.xy;
vec4 nativeValue51=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r1.z=nativeValue51.z;
vec4 nativeValue52=fma((r1).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.z=nativeValue52.z;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).zzzz);r1.z=nativeValue53.z;
vec4 nativeValue54=(-((r1).yyyy))+((r1).zzzz);r1.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(((r1).yyyy)/((r1).xxxx));r1.x=nativeValue55.x;
vec4 nativeValue56=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.y=nativeValue58.y;
vec4 nativeValue59=sqrt((r1).yyyy);r1.y=nativeValue59.y;
vec4 nativeValue60=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue60.y;
vec4 nativeValue61=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue61.y;
vec4 nativeValue62=sqrt((r1).yyyy);r3.z=nativeValue62.z;
vec4 nativeValue63=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue63.y;
vec4 nativeValue64=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xywz;r1.z=nativeValue64.z;
vec4 nativeValue65=((r1).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.z=nativeValue65.z;
vec4 nativeValue66=fma((r1).yyyy,(r1).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue66.y;
vec4 nativeValue67=((r0).wwww)*((r1).yyyy);r0.w=nativeValue67.w;
vec4 nativeValue68=((r1).xxxx)*((r0).wwww);r0.w=nativeValue68.w;
vec4 nativeValue69=(v5).yyyy;r1.x=nativeValue69.x;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue70.z;
vec4 nativeValue71=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue71.xyz;
vec4 nativeValue72=(C_cb13[1]).wwww;r1.x=nativeValue72.x;
vec4 nativeValue73=(v5).yyyy;r1.z=nativeValue73.z;
vec4 nativeValue74=((r0).xyzx)*((r1).xxzx);r0.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r0).xyzx)*((C_cb13[1]).xxwx);r0.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r0).xyxx)*((C_cb8[7]).xyxx);r0.xy=nativeValue76.xy;
vec4 nativeValue77=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue77.z;
vec4 nativeValue78=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue78.z;
vec4 nativeValue79=((r0).xyxx)*(uintBitsToFloat(uvec4(0x3ebe50e7u,0x3f0431adu,0x00000000u,0x00000000u)));r1.xy=nativeValue79.xy;
vec4 nativeValue80=((r0).wwww)*((r1).xyzx);o0.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue81.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xy=(Native_TEXCOORD5).xy;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
