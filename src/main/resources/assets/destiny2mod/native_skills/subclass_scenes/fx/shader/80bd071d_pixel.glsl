#version 430
uniform vec4 C_cb0[117];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t0_s1,((r0).xyxx).xy).xyzw;r0.xy=nativeValue1.xy;
vec4 nativeValue2=fma((r0).xyxx,(v8).wwww,(v0).xyxx);r0.xy=nativeValue2.xy;
vec4 nativeValue3=fma((v8).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=((v9).yyyy)*((C_cb0[116]).xxxx);r0.z=nativeValue4.z;
vec4 nativeValue5=floor((r0).zzzz);r0.z=nativeValue5.z;
vec4 nativeValue6=((r0).zzzz)*((C_cb0[113]).xxxy);r0.zw=nativeValue6.zw;
vec4 nativeValue7=fma((r0).xyxx,(C_cb0[112]).xyxx,(r0).zwzz);r0.xy=nativeValue7.xy;
vec4 nativeValue8=texture(C_t2_s1,((r0).xyxx).xy).xyzw;r0.x=nativeValue8.x;
vec4 nativeValue9=log2((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.x=nativeValue10.x;
vec4 nativeValue11=exp2((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=sourceSat(((r0).xxxx)*((v11).xxxx));r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.z=nativeValue15.z;
if(floatBitsToUint((r0).zzzz).x!=0u)discard;
vec4 nativeValue16=fma((v0).xxxy,(v5).xxxy,(v5).zzzw);r0.zw=nativeValue16.zw;
vec4 nativeValue17=texture(C_t0_s1,((r0).zwzz).xy).zwxy;r0.zw=nativeValue17.zw;
vec4 nativeValue18=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r0.zw=nativeValue18.zw;
vec4 nativeValue19=fma((r0).zzzw,(v9).wwww,(v0).xxxy);r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r0).zzzw,(v4).xxxy,(v4).zzzw);r0.zw=nativeValue20.zw;
vec4 nativeValue21=texture(C_t1_s1,((r0).zwzz).xy).xyzw;r1.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceSat(fma((r1).xyzx,(v7).zzzz,(v7).wwww));r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=(v11).yyyy;r2.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r2.z=nativeValue27.z;
vec4 nativeValue28=((r1).xyzx)*((r2).xxzx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=(C_cb13[1]).wwww;r2.x=nativeValue29.x;
vec4 nativeValue30=(v11).yyyy;r2.z=nativeValue30.z;
vec4 nativeValue31=((r1).xyzx)*((r2).xxzx);r1.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r1).xyzx)*((C_cb13[1]).xxwx);r1.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r1).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue33.z;
vec4 nativeValue34=((r1).xyxx)*((C_cb8[7]).xyxx);r1.xy=nativeValue34.xy;
vec4 nativeValue35=((r0).zzzz)*((C_cb8[7]).zzzz);r2.z=nativeValue35.z;
vec4 nativeValue36=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue36.z;
vec4 nativeValue37=sqrt((r0).zzzz);r0.z=nativeValue37.z;
vec4 nativeValue38=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=sourceSat(fma((r0).zzzz,(C_cb0[110]).xxxx,(C_cb0[110]).yyyy));r0.z=nativeValue39.z;
vec4 nativeValue40=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue40.w;
vec4 nativeValue41=sqrt((r0).wwww);r3.z=nativeValue41.z;
vec4 nativeValue42=((v12).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue42.xy;
vec4 nativeValue43=textureLod(C_t21_s3,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue43.w;
vec4 nativeValue44=textureLod(C_t20_s3,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((r0).wwww,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r1).xyxx)*((r4).wwww);r2.xy=nativeValue47.xy;
vec4 nativeValue48=uintBitsToFloat(uvec4(0x3e072b02u,0x3e79b77cu,0x00000000u,0x00000000u));r1.xy=nativeValue48.xy;
vec4 nativeValue49=(r4).wwww;r1.z=nativeValue49.z;
vec4 nativeValue50=fma((r2).xyzx,(r1).xyzx,(r4).xyzx);r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r2.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r3).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue53.xy;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r3).xyxx));r3.xy=nativeValue54.xy;
vec4 nativeValue55=((r2).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).zzzz,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((r2).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue60.zw;
vec4 nativeValue61=sourceLoad_t10(floatBitsToUint((r3).xyzw)).yzxw;r0.z=nativeValue61.z;
vec4 nativeValue62=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue62.z;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue63.z;
vec4 nativeValue64=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbdb851ecu,0xbdb851ecu,0xbdb851ecu,0xbdb851ecu)),(v0).wwww);r0.w=nativeValue64.w;
vec4 nativeValue65=fma((r0).xxxx,uintBitsToFloat(uvec4(0xbea5e354u,0xbea5e354u,0xbea5e354u,0xbea5e354u)),uintBitsToFloat(uvec4(0x3ef4bc6au,0x3ef4bc6au,0x3ef4bc6au,0x3ef4bc6au)));r0.x=nativeValue65.x;
vec4 nativeValue66=((r0).wwww)+(uintBitsToFloat(uvec4(0x3db851ecu,0x3db851ecu,0x3db851ecu,0x3db851ecu)));r0.w=nativeValue66.w;
vec4 nativeValue67=(-((r0).wwww))+((r0).zzzz);r0.z=nativeValue67.z;
vec4 nativeValue68=sourceSat(((r0).zzzz)/((r0).xxxx));r0.x=nativeValue68.x;
vec4 nativeValue69=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue69.x;
vec4 nativeValue70=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue70.x;
vec4 nativeValue71=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue71.x;
vec4 nativeValue72=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue72.xyz;
vec4 nativeValue73=(r0).xxxx;o0.w=nativeValue73.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD11;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(Native_TEXCOORD8).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v11.xy=(Native_TEXCOORD11).xy;v12.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
