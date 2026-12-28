#version 430
uniform vec4 C_cb0[111];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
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
vec4 r0,r1,r2,r3;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=sourceSat(vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz)));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=fma((r0).xxxx,uintBitsToFloat(uvec4(0xc0dba11fu,0xc0dba11fu,0xc0dba11fu,0xc0dba11fu)),uintBitsToFloat(uvec4(0x40dba11fu,0x40dba11fu,0x40dba11fu,0x40dba11fu)));r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40045e3eu,0x40045e3eu,0x40045e3eu,0x40045e3eu)));r0.x=nativeValue9.x;
vec4 nativeValue10=sourceMin((r0).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r0.xy=nativeValue10.xy;
vec4 nativeValue11=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue11.x;
vec4 nativeValue12=fma((v0).xxyx,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue12.yz;
vec4 nativeValue13=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue13.y;
vec4 nativeValue14=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r0.zw=nativeValue14.zw;
vec4 nativeValue15=texture(C_t1_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue15.z;
vec4 nativeValue16=(-((r0).zzzz))+((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=fma(abs((r0).yyyy),uintBitsToFloat(uvec4(0x400166cfu,0x400166cfu,0x400166cfu,0x400166cfu)),uintBitsToFloat(uvec4(0x3f7a64c3u,0x3f7a64c3u,0x3f7a64c3u,0x3f7a64c3u)));r0.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x40017dbfu,0x40017dbfu,0x40017dbfu,0x40017dbfu)),uintBitsToFloat(uvec4(0xbfc25d64u,0xbfc25d64u,0xbfc25d64u,0xbfc25d64u))));r0.x=nativeValue19.x;
vec4 nativeValue20=sourceSat(((r0).xxxx)*((v4).zzzz));r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue21.z;
vec4 nativeValue22=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue23.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue24=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3ee00d1bu,0x3ee00d1bu,0x3ee00d1bu,0x3ee00d1bu)));r0.z=nativeValue24.z;
vec4 nativeValue25=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3d37e910u,0x3d37e910u,0x3d37e910u,0x3d37e910u)),(v0).wwww);r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3d378034u,0x3d378034u,0x3d378034u,0x3d378034u)));r0.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue27.zw;
vec4 nativeValue28=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue28.xy;
vec4 nativeValue29=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue29.xy;
vec4 nativeValue30=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue30.xy;
vec4 nativeValue31=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue31.w;
vec4 nativeValue32=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue32.w;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).xxxx))+((r0).wwww);r0.x=nativeValue34.x;
vec4 nativeValue35=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue35.x;
vec4 nativeValue36=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).xxxx)+((C_cb0[14]).yyyy);r1.y=nativeValue38.y;
vec4 nativeValue39=fma((r0).yyyy,(r0).zzzz,-((C_cb0[107]).xxxx));r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue41.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue42=fma((v0).xxyx,(C_cb0[9]).xxyx,(C_cb0[9]).zzwz);r0.xz=nativeValue42.xz;
vec4 nativeValue43=texture(C_t2_s1,((r0).xzxx).xy).xyzw;r1.x=nativeValue43.x;
vec4 nativeValue44=texture(C_t3_s4,((r1).xyxx).xy).xwyz;r0.xzw=nativeValue44.xzw;
vec4 nativeValue45=((r0).xxzw)+(uintBitsToFloat(uvec4(0xbea66b3fu,0x00000000u,0xbea66b3fu,0xbea66b3fu)));r0.xzw=nativeValue45.xzw;
vec4 nativeValue46=((r0).xxzw)*(uintBitsToFloat(uvec4(0x3fbda3d9u,0x00000000u,0x3fbda3d9u,0x3fbda3d9u)));r0.xzw=nativeValue46.xzw;
vec4 nativeValue47=sourceMax((r0).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xzw=nativeValue47.xzw;
vec4 nativeValue48=((r0).xxzw)*((C_cb0[15]).yyyy);r0.xzw=nativeValue48.xzw;
vec4 nativeValue49=((r0).xxzw)*((C_cb13[1]).wwww);r0.xzw=nativeValue49.xzw;
vec4 nativeValue50=((r0).xxzw)*((C_cb13[1]).xxxx);r0.xzw=nativeValue50.xzw;
vec4 nativeValue51=((r0).xxzw)*((C_cb8[7]).xxyz);r0.xzw=nativeValue51.xzw;
vec4 nativeValue52=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r1).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.y=nativeValue54.y;
vec4 nativeValue55=sourceSat(fma((r1).xxxx,(C_cb0[110]).xxxx,(C_cb0[110]).yyyy));r1.x=nativeValue55.x;
vec4 nativeValue56=sourceMin((r1).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r1).yyyy);r2.z=nativeValue57.z;
vec4 nativeValue58=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r1.y=nativeValue58.y;
vec4 nativeValue59=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r1).yyyy,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=((r0).xxzw)*((r3).wwww);r0.xzw=nativeValue62.xzw;
vec4 nativeValue63=fma((r0).xxzw,uintBitsToFloat(uvec4(0x3e8240b8u,0x00000000u,0x3e57e62eu,0x3f385ceeu)),(r3).xxyz);r0.xzw=nativeValue63.xzw;
vec4 nativeValue64=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r1).xxxx,(r3).xyzw,(r2).xyzw);r1.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r1).xyzx)*((C_cb8[5]).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r1).wwww,(C_cb8[6]).xyzx,(r1).xyzx);r1.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r1).xxyz,(C_cb13[1]).xxxx,(r0).xxzw);r0.xzw=nativeValue70.xzw;
vec4 nativeValue71=((r0).yyyy)*((r0).xzwx);o0.xyz=nativeValue71.xyz;
vec4 nativeValue72=(r0).yyyy;o0.w=nativeValue72.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
