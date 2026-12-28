#version 430
uniform vec4 C_cb0[115];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(C_cb0[11]).xyxx,(C_cb0[11]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=fma((v0).xxxy,(C_cb0[12]).xxxy,(C_cb0[12]).zzzw);r0.zw=nativeValue1.zw;
vec4 nativeValue2=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue2.zw;
vec4 nativeValue3=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue3.zw;
vec4 nativeValue4=fma((r0).zwzz,(C_cb0[99]).xxxx,(r0).xyxx);r0.xy=nativeValue4.xy;
vec4 nativeValue5=fma((r0).zzzw,(C_cb0[99]).xxxx,(v0).xxxy);r0.zw=nativeValue5.zw;
vec4 nativeValue6=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue6.x;
vec4 nativeValue7=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u))));r0.x=nativeValue7.x;
vec4 nativeValue8=texture(C_t2_s1,((r0).zwzz).xy).yxzw;r0.y=nativeValue8.y;
vec4 nativeValue9=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue9.zw;
vec4 nativeValue10=vec4(dot(((r0).zwzz).xy,((r0).zwzz).xy));r0.z=nativeValue10.z;
vec4 nativeValue11=sqrt((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=fma((r0).zzzz,uintBitsToFloat(uvec4(0xc051267cu,0xc051267cu,0xc051267cu,0xc051267cu)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((C_cb0[97]).xyzx,(r0).zzzz,uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(((r0).xxxx)*((v1).wwww));r0.y=nativeValue22.y;
vec4 nativeValue23=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue25.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue26=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue26.z;
vec4 nativeValue27=sqrt((r0).zzzz);r0.z=nativeValue27.z;
vec4 nativeValue28=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue28.w;
vec4 nativeValue29=sourceSat(fma((r0).zzzz,(C_cb0[114]).xxxx,(C_cb0[114]).yyyy));r0.z=nativeValue29.z;
vec4 nativeValue30=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue30.w;
vec4 nativeValue31=sqrt((r0).wwww);r2.z=nativeValue31.z;
vec4 nativeValue32=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue32.xy;
vec4 nativeValue33=textureLod(C_t21_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue33.w;
vec4 nativeValue34=textureLod(C_t20_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma((r0).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r1).xyzx)*((r3).wwww);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r1).xyzx,uintBitsToFloat(uvec4(0x43fa0000u,0x43fa0000u,0x43fa0000u,0x00000000u)),(r3).xyzx);r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=texture(C_t11_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=texture(C_t13_s2,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r2).xyxx)*((C_cb12[12]).xyxx);r2.xy=nativeValue41.xy;
vec4 nativeValue42=intBitsToFloat(sourceFtoi((r2).xyxx));r2.xy=nativeValue42.xy;
vec4 nativeValue43=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r3).xyzx)*((C_cb8[5]).xyzx);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r3).wwww,(C_cb8[6]).xyzx,(r3).xyzx);r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r3).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue48.zw;
vec4 nativeValue49=sourceLoad_t10(floatBitsToUint((r2).xyzw)).yzxw;r0.z=nativeValue49.z;
vec4 nativeValue50=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue50.z;
vec4 nativeValue51=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue51.z;
vec4 nativeValue52=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdb43958u,0xbdb43958u,0xbdb43958u,0xbdb43958u)),(v0).wwww);r0.w=nativeValue52.w;
vec4 nativeValue53=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbd0b4398u,0xbd0b4398u,0xbd0b4398u,0xbd0b4398u)),uintBitsToFloat(uvec4(0x3ebae148u,0x3ebae148u,0x3ebae148u,0x3ebae148u)));r0.x=nativeValue53.x;
vec4 nativeValue54=((r0).wwww)+(uintBitsToFloat(uvec4(0x3db43958u,0x3db43958u,0x3db43958u,0x3db43958u)));r0.w=nativeValue54.w;
vec4 nativeValue55=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue55.z;
vec4 nativeValue56=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue56.x;
vec4 nativeValue57=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue57.x;
vec4 nativeValue58=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue58.x;
vec4 nativeValue59=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue59.x;
vec4 nativeValue60=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue60.xyz;
vec4 nativeValue61=(r0).xxxx;o0.w=nativeValue61.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD3).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
