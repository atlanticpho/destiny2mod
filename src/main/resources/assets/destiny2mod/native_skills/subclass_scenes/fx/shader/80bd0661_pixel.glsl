#version 430
uniform vec4 C_cb0[119];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t3_s2;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3;
vec4 nativeValue0=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((r0).xyxx).xy,((r0).xyxx).xy));r0.z=nativeValue1.z;
vec4 nativeValue2=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*((C_cb0[97]).xxxx);r0.z=nativeValue3.z;
vec4 nativeValue4=fma((r0).xyxx,(r0).zzzz,(v0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((v0).xxxy,(C_cb0[11]).xxxy,(C_cb0[11]).zzzw);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue6.zw;
vec4 nativeValue7=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue7.zw;
vec4 nativeValue8=fma((r0).zwzz,(C_cb0[100]).xxxx,(r0).xyxx);r0.xy=nativeValue8.xy;
vec4 nativeValue9=fma((r0).zzzw,(C_cb0[100]).xxxx,(v0).xxxy);r0.zw=nativeValue9.zw;
vec4 nativeValue10=texture(C_t2_s1,((r0).zwzz).xy).yzxw;r0.z=nativeValue10.z;
vec4 nativeValue11=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbe0a3d71u,0xbe0a3d71u,0xbe0a3d71u,0xbe0a3d71u))));r0.z=nativeValue11.z;
vec4 nativeValue12=fma((r0).xyxx,(C_cb0[10]).xyxx,(C_cb0[10]).zwzz);r0.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue13.x;
vec4 nativeValue14=sourceSat((r0).xxxx);r0.x=nativeValue14.x;
vec4 nativeValue15=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue15.x;
vec4 nativeValue16=(-((v2).xxyz))+((C_cb12[14]).xxyz);r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3d4ccccdu,0x3dcccccdu,0x3d4ccccdu)),(C_cb0[13]).xxyz);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=texture(C_t3_s2,((r0).yzwy).xyz).yxzw;r0.y=nativeValue18.y;
vec4 nativeValue19=sourceSat(fma((r0).yyyy,(C_cb0[15]).xxxx,(C_cb0[15]).yyyy));r0.y=nativeValue19.y;
vec4 nativeValue20=fma((r0).yyyy,(C_cb0[16]).zzzz,-((C_cb0[105]).xxxx));r0.y=nativeValue20.y;
vec4 nativeValue21=fma((C_cb0[110]).xxxx,(r0).yyyy,(C_cb0[105]).xxxx);r0.y=nativeValue21.y;
vec4 nativeValue22=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue22.x;
vec4 nativeValue23=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue24.z;
vec4 nativeValue25=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue26.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue27=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdc28f5cu,0xbdc28f5cu,0xbdc28f5cu,0xbdc28f5cu)),uintBitsToFloat(uvec4(0x3e072b02u,0x3e072b02u,0x3e072b02u,0x3e072b02u)));r0.z=nativeValue27.z;
vec4 nativeValue28=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3cac0831u,0x3cac0831u,0x3cac0831u,0x3cac0831u)),(v0).wwww);r0.x=nativeValue28.x;
vec4 nativeValue29=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue30.zw;
vec4 nativeValue31=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue31.xy;
vec4 nativeValue32=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue32.xy;
vec4 nativeValue33=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue33.xy;
vec4 nativeValue34=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue34.w;
vec4 nativeValue35=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue35.w;
vec4 nativeValue36=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue36.w;
vec4 nativeValue37=(-((r0).xxxx))+((r0).wwww);r0.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(((r0).xxxx)/((r0).zzzz));r0.x=nativeValue38.x;
vec4 nativeValue39=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue41.x;
vec4 nativeValue42=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue42.y;
vec4 nativeValue43=sqrt((r0).yyyy);r0.y=nativeValue43.y;
vec4 nativeValue44=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue44.z;
vec4 nativeValue45=sourceSat(fma((r0).yyyy,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r0.y=nativeValue45.y;
vec4 nativeValue46=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue46.z;
vec4 nativeValue47=sqrt((r0).zzzz);r2.z=nativeValue47.z;
vec4 nativeValue48=textureLod(C_t21_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue48.z;
vec4 nativeValue49=textureLod(C_t20_s4,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=((r1).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r1.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((r0).zzzz,(r1).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)*((C_cb8[7]).xyzx);r3.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r1).wwww)*((r3).xyzx);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3ea75e85u,0x3e5146e5u,0x3f323d71u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=texture(C_t11_s3,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=texture(C_t13_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue63.xyz;
vec4 nativeValue64=(r0).xxxx;o0.w=nativeValue64.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
