#version 430
uniform vec4 C_cb0[115];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s2;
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
vec4 r0,r1;
vec4 nativeValue0=texture(C_t2_s2,((v0).xyxx).xy).xyzw;r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((r0).xyxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x00000000u,0x00000000u)),(v0).xyxx);r0.xy=nativeValue1.xy;
vec4 nativeValue2=((r0).xyxx)+(uintBitsToFloat(uvec4(0xbe000000u,0xbe000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue2.xy;
vec4 nativeValue3=((r0).yyyx)+((v3).yyyz);r0.zw=nativeValue3.zw;
vec4 nativeValue4=roundEven((r0).zwzz);r1.xy=nativeValue4.xy;
vec4 nativeValue5=((r0).zzzw)+(-((r1).xxxy));r0.zw=nativeValue5.zw;
vec4 nativeValue6=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue6.xy;
vec4 nativeValue7=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma(abs((r0).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue8.xy;
vec4 nativeValue9=((r0).zzzw)*((r1).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=fma((r0).zwzz,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t0_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue11.x;
vec4 nativeValue12=log2((r0).xxxx);r0.x=nativeValue12.x;
vec4 nativeValue13=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue13.x;
vec4 nativeValue14=exp2((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceMax((v4).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.y=nativeValue15.y;
vec4 nativeValue16=log2((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue17.y;
vec4 nativeValue18=exp2((r0).yyyy);r0.y=nativeValue18.y;
vec4 nativeValue19=(-((r0).yyyy))+((r0).xxxx);r0.x=nativeValue19.x;
vec4 nativeValue20=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue20.y;
vec4 nativeValue21=sourceMax((r0).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue22.x;
vec4 nativeValue23=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue23.x;
vec4 nativeValue24=((v4).xxxx)*((C_cb0[114]).xxxx);r0.y=nativeValue24.y;
vec4 nativeValue25=floor((r0).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)*((C_cb0[111]).xxyx);r0.yz=nativeValue26.yz;
vec4 nativeValue27=fma((v0).xxyx,(C_cb0[110]).xxyx,(r0).yyzy);r0.yz=nativeValue27.yz;
vec4 nativeValue28=texture(C_t1_s2,((r0).yzyy).xy).yxzw;r0.y=nativeValue28.y;
vec4 nativeValue29=log2((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=((r0).yyyy)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.y=nativeValue30.y;
vec4 nativeValue31=exp2((r0).yyyy);r0.y=nativeValue31.y;
vec4 nativeValue32=sourceSat(fma((r0).yyyy,(v5).xxxx,(v4).wwww));r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)*((r0).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue34.y;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.z=nativeValue35.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue36=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue36.z;
vec4 nativeValue37=sqrt((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue38.z;
vec4 nativeValue39=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue39.z;
vec4 nativeValue40=sqrt((r0).zzzz);r1.z=nativeValue40.z;
vec4 nativeValue41=((v6).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue41.xy;
vec4 nativeValue42=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue42.z;
vec4 nativeValue43=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue43.w;
vec4 nativeValue44=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue44.xy;
vec4 nativeValue45=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue45.xy;
vec4 nativeValue46=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue46.w;
vec4 nativeValue47=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue48.y;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue49.zw;
vec4 nativeValue50=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue50.z;
vec4 nativeValue51=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue51.z;
vec4 nativeValue52=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue53.z;
vec4 nativeValue54=((v4).zzzz)+((v4).zzzz);r0.w=nativeValue54.w;
vec4 nativeValue55=sourceSat(((r0).zzzz)/((r0).wwww));r0.z=nativeValue55.z;
vec4 nativeValue56=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue56.z;
vec4 nativeValue57=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue57.z;
vec4 nativeValue58=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue58.y;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.y=nativeValue59.y;
vec4 nativeValue60=(v5).yyyy;r1.xw=nativeValue60.xw;
vec4 nativeValue61=((r0).xxxx)*((r1).xxyx);r0.xz=nativeValue61.xz;
vec4 nativeValue62=(C_cb13[1]).wwww;r1.z=nativeValue62.z;
vec4 nativeValue63=((r1).zzwz)*((r0).xxzx);r0.xz=nativeValue63.xz;
vec4 nativeValue64=((r0).xxzx)*((C_cb13[1]).xxwx);r0.xz=nativeValue64.xz;
vec4 nativeValue65=((r0).xxxx)*((C_cb8[7]).xxxy);r0.xw=nativeValue65.xw;
vec4 nativeValue66=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue66.z;
vec4 nativeValue67=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue67.z;
vec4 nativeValue68=((r0).xwxx)*(uintBitsToFloat(uvec4(0x3dbbcba3u,0x3e9cde1au,0x00000000u,0x00000000u)));r1.xy=nativeValue68.xy;
vec4 nativeValue69=((r0).yyyy)*((r1).xyzx);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xy=(Native_TEXCOORD5).xy;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
