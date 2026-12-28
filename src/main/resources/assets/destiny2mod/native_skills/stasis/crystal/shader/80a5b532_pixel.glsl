#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t3_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s3;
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
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*(uintBitsToFloat(uvec4(0x41219dbfu,0x41219dbfu,0x41219dbfu,0x41219dbfu)));r0.y=nativeValue8.y;
vec4 nativeValue9=sourceSat(fma((r0).xxxx,(v3).xxxx,(v3).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)+((C_cb0[100]).xxxx);r0.x=nativeValue10.x;
vec4 nativeValue11=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)+((C_cb0[100]).xxxx);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((v0).xxyx)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x3f800000u,0x00000000u)));r0.yz=nativeValue14.yz;
vec4 nativeValue15=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue15.y;
vec4 nativeValue16=sourceSat((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=sourceSat(((r0).xxxx)*((v4).wwww));r0.y=nativeValue18.y;
vec4 nativeValue19=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue19.z;
vec4 nativeValue20=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue21.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue22=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3db923a0u,0x3db923a0u,0x3db923a0u,0x3db923a0u)),uintBitsToFloat(uvec4(0x3f159b3du,0x3f159b3du,0x3f159b3du,0x3f159b3du)));r0.z=nativeValue22.z;
vec4 nativeValue23=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3cb78034u,0x3cb78034u,0x3cb78034u,0x3cb78034u)),(v0).wwww);r0.x=nativeValue23.x;
vec4 nativeValue24=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3d8a3d71u,0x3d8a3d71u,0x3d8a3d71u,0x3d8a3d71u)));r0.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue25.zw;
vec4 nativeValue26=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue26.xy;
vec4 nativeValue27=((r2).xxxy)*((C_cb12[12]).xxxy);r2.zw=nativeValue27.zw;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r2).zwzz));r1.xy=nativeValue28.xy;
vec4 nativeValue29=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue29.w;
vec4 nativeValue30=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).xxxx))+((r0).wwww);r0.x=nativeValue32.x;
vec4 nativeValue33=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue33.x;
vec4 nativeValue34=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue34.x;
vec4 nativeValue35=((r0).xxxx)+((v3).wwww);r1.y=nativeValue35.y;
vec4 nativeValue36=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue37.x;
vec4 nativeValue38=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.yz=nativeValue38.yz;
vec4 nativeValue39=texture(C_t3_s1,((r0).yzyy).xy).zxyw;r0.yz=nativeValue39.yz;
vec4 nativeValue40=fma((r0).yyzy,(v3).zzzz,(v0).xxyx);r0.yz=nativeValue40.yz;
vec4 nativeValue41=fma((v3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0x00000000u)),(r0).yyzy);r0.yz=nativeValue41.yz;
vec4 nativeValue42=((r0).yyzy)*(uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x3e800000u,0x00000000u)));r0.yz=nativeValue42.yz;
vec4 nativeValue43=texture(C_t1_s1,((r0).yzyy).xy).xyzw;r1.x=nativeValue43.x;
vec4 nativeValue44=texture(C_t2_s3,((r1).xyxx).xy).wxyz;r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).yyzw)+(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)));r0.yzw=nativeValue45.yzw;
vec4 nativeValue46=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r0.yzw=nativeValue46.yzw;
vec4 nativeValue47=sourceMax((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=(v1).wwww;r1.x=nativeValue48.x;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.z=nativeValue49.z;
vec4 nativeValue50=((r0).yyzw)*((r1).xxxz);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=(C_cb13[1]).wwww;r1.x=nativeValue51.x;
vec4 nativeValue52=(v1).wwww;r1.z=nativeValue52.z;
vec4 nativeValue53=((r0).yyzw)*((r1).xxxz);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r0).yyzw)*((C_cb13[1]).xxxw);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzy)*((C_cb8[7]).xxyx);r0.yz=nativeValue55.yz;
vec4 nativeValue56=((r0).wwww)*((C_cb13[1]).xxxx);r0.w=nativeValue56.w;
vec4 nativeValue57=((r0).wwww)*((C_cb8[7]).zzzz);r1.z=nativeValue57.z;
vec4 nativeValue58=((r0).yzyy)*(uintBitsToFloat(uvec4(0x3e072b02u,0x3e79b77cu,0x00000000u,0x00000000u)));r1.xy=nativeValue58.xy;
vec4 nativeValue59=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue62.y;
vec4 nativeValue63=sqrt((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=sourceSat(fma((r0).yyyy,(C_cb0[116]).xxxx,(C_cb0[116]).yyyy));r0.y=nativeValue64.y;
vec4 nativeValue65=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue67.yzw;
vec4 nativeValue68=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue68.yzw;
vec4 nativeValue69=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue69.xyz;
vec4 nativeValue70=(r0).xxxx;o0.w=nativeValue70.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
