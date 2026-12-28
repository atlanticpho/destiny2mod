#version 430
uniform vec4 C_cb0[113];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t3_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((C_cb0[10]).wwww)*((C_cb0[112]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=floor((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((C_cb0[109]).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=(v8).xxxx;r1.w=nativeValue3.w;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.xz=nativeValue4.xz;
vec4 nativeValue5=((r1).zzzw)+((v0).yyyx);r0.zw=nativeValue5.zw;
vec4 nativeValue6=roundEven((r0).zzzw);r1.zw=nativeValue6.zw;
vec4 nativeValue7=((r0).zzzw)+(-((r1).zzzw));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma(abs((r0).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc1800000u,0xc1800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x41000000u,0x41000000u)));r1.zw=nativeValue8.zw;
vec4 nativeValue9=((r0).zzzw)*((r1).zzzw);r0.zw=nativeValue9.zw;
vec4 nativeValue10=fma(abs((r0).zzzw),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e666666u,0x3e666666u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f466666u,0x3f466666u)));r1.zw=nativeValue10.zw;
vec4 nativeValue11=((r0).zzzw)*((r1).zzzw);r0.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r0).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3c23d70au)),(v0).xxxy);r0.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r0).zwzz,(C_cb0[108]).xyxx,(r0).xyxx);r0.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r0).zzzw,(v4).xxxy,(v4).zzzw);r0.zw=nativeValue14.zw;
vec4 nativeValue15=texture(C_t3_s2,((r0).zwzz).xy).yzxw;r0.z=nativeValue15.z;
vec4 nativeValue16=log2((r0).zzzz);r0.z=nativeValue16.z;
vec4 nativeValue17=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue17.z;
vec4 nativeValue18=exp2((r0).zzzz);r0.z=nativeValue18.z;
vec4 nativeValue19=texture(C_t2_s2,((r0).xyxx).xy).xyzw;r0.x=nativeValue19.x;
vec4 nativeValue20=log2((r0).xxxx);r0.x=nativeValue20.x;
vec4 nativeValue21=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue21.x;
vec4 nativeValue22=exp2((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue23.x;
vec4 nativeValue24=sourceSat(fma((r0).xxxx,(v9).yyyy,(v9).xxxx));r0.x=nativeValue24.x;
vec4 nativeValue25=(v7).yyyy;r1.y=nativeValue25.y;
vec4 nativeValue26=((r1).xxyx)+((v0).yyxy);r0.yz=nativeValue26.yz;
vec4 nativeValue27=roundEven((r0).yzyy);r1.xy=nativeValue27.xy;
vec4 nativeValue28=((r0).yyzy)+(-((r1).xxyx));r0.yz=nativeValue28.yz;
vec4 nativeValue29=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue29.xy;
vec4 nativeValue30=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue30.yz;
vec4 nativeValue31=fma(abs((r0).yzyy),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r1.xy=nativeValue31.xy;
vec4 nativeValue32=((r0).yyzy)*((r1).xxyx);r0.yz=nativeValue32.yz;
vec4 nativeValue33=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3e800000u,0x00000000u)),(v0).xxyx);r0.yz=nativeValue33.yz;
vec4 nativeValue34=fma((r0).yyzy,(v3).xxyx,(v3).zzwz);r0.yz=nativeValue34.yz;
vec4 nativeValue35=texture(C_t0_s2,((r0).yzyy).xy).zxyw;r0.y=nativeValue35.y;
vec4 nativeValue36=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue36.zw;
vec4 nativeValue37=((v10).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue37.xy;
vec4 nativeValue38=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue38.xy;
vec4 nativeValue39=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue39.xy;
vec4 nativeValue40=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue40.w;
vec4 nativeValue41=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue41.w;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue43.w;
vec4 nativeValue44=sourceSat(((r0).wwww)+((r0).wwww));r0.w=nativeValue44.w;
vec4 nativeValue45=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue45.z;
vec4 nativeValue46=texture(C_t1_s3,((r0).yzyy).xy).xyzw;r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue47.y;
vec4 nativeValue48=sourceMax((v8).zzzz,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r0.z=nativeValue48.z;
vec4 nativeValue49=log2((r0).zzzz);r0.z=nativeValue49.z;
vec4 nativeValue50=((r0).zzzz)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.z=nativeValue50.z;
vec4 nativeValue51=exp2((r0).zzzz);r0.z=nativeValue51.z;
vec4 nativeValue52=(-((r0).zzzz))+((r1).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=log2((v8).wwww);r0.w=nativeValue53.w;
vec4 nativeValue54=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue54.w;
vec4 nativeValue55=exp2((r0).wwww);r0.w=nativeValue55.w;
vec4 nativeValue56=(-((r0).zzzz))+((r0).wwww);r0.z=nativeValue56.z;
vec4 nativeValue57=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.z=nativeValue57.z;
vec4 nativeValue58=((r1).xyzx)/((r0).zzzz);r1.xyz=nativeValue58.xyz;
vec4 nativeValue59=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r0).xxxx)*((r1).xyzx);r3.xyz=nativeValue60.xyz;
vec4 nativeValue61=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue61.x;
vec4 nativeValue62=((r1).xyzx)*((v9).zzzz);r1.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan((r3).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r3.xyz=nativeValue66.xyz;
vec4 nativeValue67=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue67.z;
vec4 nativeValue68=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue68.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue69=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue69.z;
vec4 nativeValue70=sqrt((r0).zzzz);r0.z=nativeValue70.z;
vec4 nativeValue71=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue71.z;
vec4 nativeValue72=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue72.z;
vec4 nativeValue73=sqrt((r0).zzzz);r2.z=nativeValue73.z;
vec4 nativeValue74=textureLod(C_t21_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue74.z;
vec4 nativeValue75=textureLod(C_t20_s1,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r0.w=nativeValue75.w;
vec4 nativeValue76=((r0).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.w=nativeValue76.w;
vec4 nativeValue77=fma((r0).zzzz,(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue77.z;
vec4 nativeValue78=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue79.x;
vec4 nativeValue80=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue81.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyz=(Native_TEXCOORD9).xyz;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
