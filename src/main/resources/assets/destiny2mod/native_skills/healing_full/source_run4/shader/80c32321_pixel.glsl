#version 430
uniform vec4 C_cb0[115];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r1.x=nativeValue4.x;
vec4 nativeValue5=sqrt((r0).wwww);r0.w=nativeValue5.w;
vec4 nativeValue6=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu,0x3eba2e7fu)),uintBitsToFloat(uvec4(0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu,0xbdba2e7fu))));r0.w=nativeValue6.w;
vec4 nativeValue7=((r1).xxxx)*((v2).xyzx);r1.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40050e5eu,0x4023aed1u,0x00000000u,0x00000000u)));r0.xy=nativeValue10.xy;
vec4 nativeValue11=sourceMin((r0).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xy=nativeValue11.xy;
vec4 nativeValue12=((r0).wwww)*((r1).yyyy);r0.x=nativeValue12.x;
vec4 nativeValue13=fma((v0).xxyx,(C_cb0[12]).xxyx,(C_cb0[12]).zzwz);r0.yz=nativeValue13.yz;
vec4 nativeValue14=texture(C_t0_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue14.yz;
vec4 nativeValue15=((r0).yyzy)+(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)));r0.yz=nativeValue15.yz;
vec4 nativeValue16=fma((r0).yyzy,(C_cb0[101]).xxxx,(v0).xxyx);r0.yz=nativeValue16.yz;
vec4 nativeValue17=fma((r0).yzyy,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r2.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t3_s1,((r2).xyxx).xy).yzwx;r0.w=nativeValue18.w;
vec4 nativeValue19=sourceSat(fma((r0).wwww,(v3).xxxx,(v3).yyyy));r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).zzzz)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).yyzy,(C_cb0[11]).xxyx,(C_cb0[11]).zzwz);r0.yz=nativeValue21.yz;
vec4 nativeValue22=texture(C_t2_s1,((r0).yzyy).xy).yzwx;r1.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0xc0800000u,0xc0800000u,0xc0800000u,0xc0800000u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))));r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).yyyy)*((r0).wwww);r0.y=nativeValue24.y;
vec4 nativeValue25=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue25.x;
vec4 nativeValue26=texture(C_t1_s1,((r1).xwxx).xy).yxzw;r0.y=nativeValue26.y;
vec4 nativeValue27=sourceSat(fma((r0).yyyy,uintBitsToFloat(uvec4(0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u,0x3f7d70a4u)),uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au))));r0.y=nativeValue27.y;
vec4 nativeValue28=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue28.zw;
vec4 nativeValue29=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue29.xy;
vec4 nativeValue30=((r3).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue30.zw;
vec4 nativeValue31=intBitsToFloat(sourceFtoi((r0).zwzz));r2.xy=nativeValue31.xy;
vec4 nativeValue32=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r0.z=nativeValue32.z;
vec4 nativeValue33=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue34.z;
vec4 nativeValue35=((r0).zzzz)+(-((v0).wwww));r0.z=nativeValue35.z;
vec4 nativeValue36=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))));r1.z=nativeValue36.z;
vec4 nativeValue37=texture(C_t1_s1,((r1).zwzz).xy).yzxw;r0.z=nativeValue37.z;
vec4 nativeValue38=fma((r0).yyyy,(C_cb0[107]).xxxx,(r0).zzzz);r0.y=nativeValue38.y;
vec4 nativeValue39=sourceSat(((r0).xxxx)*((r0).yyyy));r0.x=nativeValue39.x;
vec4 nativeValue40=sourceSat(((r0).xxxx)*((v4).yyyy));r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue41.y;
vec4 nativeValue42=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue42.x;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue43.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue44=(-((C_cb0[97]).xxyz))+((C_cb0[98]).xxyz);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((v3).wwww,(r0).yyzw,(C_cb0[97]).xxyz);r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).yyzw)*((v4).zzzz);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).yyzw)*((C_cb8[7]).xxyz);r0.yzw=nativeValue52.yzw;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue53.x;
vec4 nativeValue54=sqrt((r1).xxxx);r1.x=nativeValue54.x;
vec4 nativeValue55=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue55.y;
vec4 nativeValue56=sourceSat(fma((r1).xxxx,(C_cb0[114]).xxxx,(C_cb0[114]).yyyy));r1.x=nativeValue56.x;
vec4 nativeValue57=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue57.y;
vec4 nativeValue58=sqrt((r1).yyyy);r3.z=nativeValue58.z;
vec4 nativeValue59=textureLod(C_t21_s3,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue59.y;
vec4 nativeValue60=textureLod(C_t20_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r1).yyyy,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r0).yyzw,(r2).wwww,(r2).xxyz);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r2).xyzw)+(-((r3).xyzw));r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r1).xxxx,(r2).xyzw,(r3).xyzw);r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).yyzw);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue71.xyz;
vec4 nativeValue72=(r0).xxxx;o0.w=nativeValue72.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
