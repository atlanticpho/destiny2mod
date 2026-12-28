#version 430
uniform vec4 C_cb0[110];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t4_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t3_s4;
uniform sampler3D C_t21_s3;
uniform sampler2D C_t20_s3;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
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
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue1.x;
vec4 nativeValue2=sourceSat(fma((r0).xxxx,(v3).xxxx,(v3).yyyy));r0.x=nativeValue2.x;
vec4 nativeValue3=texture(C_t1_s1,((v0).xyxx).xy).yxzw;r0.y=nativeValue3.y;
vec4 nativeValue4=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=sourceSat(fma((r0).xxxx,(v4).yyyy,uintBitsToFloat(uvec4(0xbea4dd2fu,0xbea4dd2fu,0xbea4dd2fu,0xbea4dd2fu))));r0.y=nativeValue5.y;
vec4 nativeValue6=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e645a1du,0x3e645a1du,0x3e645a1du,0x3e645a1du)),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue7.z;
vec4 nativeValue8=sourceSat(((r0).yyyy)*((v0).zzzz));r1.w=nativeValue8.w;
vec4 nativeValue9=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue9.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue10=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.y=nativeValue10.y;
vec4 nativeValue11=inversesqrt((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((v1).xxyz);r0.yzw=nativeValue12.yzw;
vec4 nativeValue13=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r2.x=nativeValue13.x;
vec4 nativeValue14=inversesqrt((r2).xxxx);r2.x=nativeValue14.x;
vec4 nativeValue15=((r2).xxxx)*((v2).xyzx);r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=vec4(dot(((r2).xyzx).xyz,((r0).yzwy).xyz));r0.y=nativeValue16.y;
vec4 nativeValue17=sourceMin(abs((r0).yyyy),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue17.y;
vec4 nativeValue18=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue18.y;
vec4 nativeValue19=log2((r0).yyyy);r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((C_cb0[106]).xxxx);r0.y=nativeValue20.y;
vec4 nativeValue21=exp2((r0).yyyy);r0.y=nativeValue21.y;
vec4 nativeValue22=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((C_cb0[107]).xxxx,(r0).zzzz,(r0).yyyy);r0.y=nativeValue23.y;
vec4 nativeValue24=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0xbff5a861u,0xbff5a861u,0xbff5a861u,0xbff5a861u)),uintBitsToFloat(uvec4(0x3ff5a861u,0x3ff5a861u,0x3ff5a861u,0x3ff5a861u))));r0.y=nativeValue25.y;
vec4 nativeValue26=fma((r0).yyyy,uintBitsToFloat(uvec4(0xbee23077u,0xbdb744f6u,0xbf2755acu,0x00000000u)),(C_cb0[103]).xyzw);r2.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue27.yz;
vec4 nativeValue28=texture(C_t4_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue28.yz;
vec4 nativeValue29=fma((r0).yyzy,uintBitsToFloat(uvec4(0x00000000u,0x3e19999au,0x3e19999au,0x00000000u)),(v0).xxyx);r0.yz=nativeValue29.yz;
vec4 nativeValue30=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbd3851ecu,0xbe03126fu,0x00000000u)));r0.yz=nativeValue30.yz;
vec4 nativeValue31=texture(C_t2_s1,((r0).yzyy).xy).zxyw;r0.y=nativeValue31.y;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue32.zw;
vec4 nativeValue33=((v5).xyxx)*((C_cb12[12]).zwzz);r4.xy=nativeValue33.xy;
vec4 nativeValue34=((r4).xyxx)*((C_cb12[12]).xyxx);r5.xy=nativeValue34.xy;
vec4 nativeValue35=intBitsToFloat(sourceFtoi((r5).xyxx));r3.xy=nativeValue35.xy;
vec4 nativeValue36=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzwx;r0.w=nativeValue36.w;
vec4 nativeValue37=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue39.w;
vec4 nativeValue40=sourceSat(((r0).wwww)/((r0).xxxx));r0.x=nativeValue40.x;
vec4 nativeValue41=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)+((v3).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=texture(C_t3_s4,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=sourceMax((v4).xxxx,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r3.x=nativeValue45.x;
vec4 nativeValue46=log2((r3).xxxx);r3.x=nativeValue46.x;
vec4 nativeValue47=((r3).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r3.x=nativeValue47.x;
vec4 nativeValue48=exp2((r3).xxxx);r3.x=nativeValue48.x;
vec4 nativeValue49=((r0).yyzw)+(-((r3).xxxx));r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue50.x;
vec4 nativeValue51=sourceMax((r3).xxxx,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r3.x=nativeValue51.x;
vec4 nativeValue52=((r0).yyzw)/((r3).xxxx);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yzwy)*(uintBitsToFloat(uvec4(0x434421cbu,0x431e7375u,0x447a0000u,0x00000000u)));r1.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r1).xyzw)*((r2).xyzw);r1.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r1).xxyz)*((C_cb13[1]).wwww);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).xxxx)*((r1).wwww);r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue60.x;
vec4 nativeValue61=sqrt((r1).xxxx);r1.x=nativeValue61.x;
vec4 nativeValue62=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue62.y;
vec4 nativeValue63=sourceSat(fma((r1).xxxx,(C_cb0[109]).xxxx,(C_cb0[109]).yyyy));r1.x=nativeValue63.x;
vec4 nativeValue64=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue64.y;
vec4 nativeValue65=sqrt((r1).yyyy);r4.z=nativeValue65.z;
vec4 nativeValue66=textureLod(C_t21_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue66.y;
vec4 nativeValue67=textureLod(C_t20_s3,((r4).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=texture(C_t11_s2,((r4).xyxx).xy).xyzw;r2.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=texture(C_t13_s2,((r4).xyxx).xy).xyzw;r3.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue77.yzw;
vec4 nativeValue78=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue78.xyz;
vec4 nativeValue79=(r0).xxxx;o0.w=nativeValue79.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xy=(Native_TEXCOORD4).xy;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
