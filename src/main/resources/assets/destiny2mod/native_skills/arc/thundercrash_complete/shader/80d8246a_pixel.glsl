#version 430
uniform vec4 C_cb0[121];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler3D C_t21_s2;
uniform sampler2D C_t20_s2;
uniform sampler2D C_t11_s1;
uniform sampler2D C_t13_s1;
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
vec4 nativeValue0=sourceSat((C_cb0[120]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue1.y;
vec4 nativeValue2=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue2.x;
vec4 nativeValue3=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue3.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue4=(C_cb13[1]).xxxx;r1.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.y=nativeValue5.y;
vec4 nativeValue6=((r1).xxyx)*((C_cb13[1]).wwww);r0.yz=nativeValue6.yz;
vec4 nativeValue7=((r0).zzzz)*((C_cb13[1]).xxxx);r0.z=nativeValue7.z;
vec4 nativeValue8=((r0).yyyy)*((C_cb8[7]).xxxy);r0.yw=nativeValue8.yw;
vec4 nativeValue9=((r0).zzzz)*((C_cb8[7]).zzzz);r1.z=nativeValue9.z;
vec4 nativeValue10=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue10.z;
vec4 nativeValue11=sqrt((r0).zzzz);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue12.w;
vec4 nativeValue13=sourceSat(fma((r0).zzzz,(C_cb0[115]).xxxx,(C_cb0[115]).yyyy));r0.z=nativeValue13.z;
vec4 nativeValue14=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue14.w;
vec4 nativeValue15=sqrt((r1).wwww);r2.z=nativeValue15.z;
vec4 nativeValue16=((v3).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue16.xy;
vec4 nativeValue17=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r1.w=nativeValue17.w;
vec4 nativeValue18=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=fma((r1).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r0).ywyy)*((r3).wwww);r1.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3c8bf5d8u,0x3e1d96a7u,0x00000000u,0x00000000u));r4.xy=nativeValue22.xy;
vec4 nativeValue23=(r3).wwww;r4.z=nativeValue23.z;
vec4 nativeValue24=fma((r1).xyzx,(r4).xyzx,(r3).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r4.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=((r2).xxxy)*((C_cb12[12]).xxxy);r0.yw=nativeValue27.yw;
vec4 nativeValue28=intBitsToFloat(sourceFtoi((r0).ywyy));r2.xy=nativeValue28.xy;
vec4 nativeValue29=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r3).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=fma((r3).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue34.zw;
vec4 nativeValue35=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue35.x;
vec4 nativeValue36=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue36.x;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue38.x;
vec4 nativeValue39=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r1.x=nativeValue39.x;
vec4 nativeValue40=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue40.x;
vec4 nativeValue41=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)*((r1).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue43.xyz;
vec4 nativeValue44=(r0).xxxx;o0.w=nativeValue44.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
