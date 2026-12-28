#version 430
uniform vec4 C_cb0[110];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s2;
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s2;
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
vec4 nativeValue8=sourceSat(fma((r0).xxxx,uintBitsToFloat(uvec4(0xc126aaabu,0x413c3c40u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x4126aaabu,0xbf28a8b1u,0x00000000u,0x00000000u))));r0.xy=nativeValue8.xy;
vec4 nativeValue9=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue9.x;
vec4 nativeValue10=((v0).yyyy)+((v3).zzzz);r0.y=nativeValue10.y;
vec4 nativeValue11=sourceSat(fma((v3).yyyy,abs((r0).yyyy),(v3).xxxx));r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue12.x;
vec4 nativeValue13=fma((v0).xxyx,(C_cb0[10]).xxyx,(C_cb0[10]).zzwz);r0.yz=nativeValue13.yz;
vec4 nativeValue14=texture(C_t1_s2,((r0).yzyy).xy).zyxw;r0.z=nativeValue14.z;
vec4 nativeValue15=sourceSat((r0).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue16.zw;
vec4 nativeValue17=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue17.xy;
vec4 nativeValue18=((r2).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue18.xy;
vec4 nativeValue19=intBitsToFloat(sourceFtoi((r3).xyxx));r1.xy=nativeValue19.xy;
vec4 nativeValue20=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzwx;r0.w=nativeValue20.w;
vec4 nativeValue21=fma((r0).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.w=nativeValue21.w;
vec4 nativeValue22=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue22.w;
vec4 nativeValue23=((r0).wwww)+(-((v0).wwww));r0.w=nativeValue23.w;
vec4 nativeValue24=((r0).wwww)*(uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)));r0.y=nativeValue24.y;
vec4 nativeValue25=sourceSat((r0).yyyy);r0.y=nativeValue25.y;
vec4 nativeValue26=texture(C_t0_s1,((r0).yzyy).xy).yxzw;r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)+((C_cb0[97]).xxxx);r0.y=nativeValue27.y;
vec4 nativeValue28=fma((v0).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r1.xy=nativeValue28.xy;
vec4 nativeValue29=texture(C_t2_s2,((r1).xyxx).xy).yzxw;r0.z=nativeValue29.z;
vec4 nativeValue30=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u))));r0.z=nativeValue30.z;
vec4 nativeValue31=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x40afd2fcu,0x40afd2fcu,0x40afd2fcu,0x40afd2fcu)),uintBitsToFloat(uvec4(0xbf93b13au,0xbf93b13au,0xbf93b13au,0xbf93b13au))));r1.x=nativeValue31.x;
vec4 nativeValue32=sourceSat((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue33.w;
vec4 nativeValue34=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).zzzz)*((r1).xxxx);r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue36.y;
vec4 nativeValue37=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue37.x;
vec4 nativeValue38=sourceSat(((r0).xxxx)*((v4).zzzz));r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue39.y;
vec4 nativeValue40=sourceSat(((r0).xxxx)*((v0).zzzz));r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).wwww)*((r0).xxxx);r0.x=nativeValue41.x;
vec4 nativeValue42=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.y=nativeValue42.y;
if(floatBitsToUint((r0).yyyy).x!=0u)discard;
vec4 nativeValue43=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.y=nativeValue43.y;
vec4 nativeValue44=sqrt((r0).yyyy);r0.y=nativeValue44.y;
vec4 nativeValue45=((r0).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(fma((r0).yyyy,(C_cb0[109]).xxxx,(C_cb0[109]).yyyy));r0.y=nativeValue46.y;
vec4 nativeValue47=sourceMin((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue47.z;
vec4 nativeValue48=sqrt((r0).zzzz);r2.z=nativeValue48.z;
vec4 nativeValue49=textureLod(C_t21_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue49.z;
vec4 nativeValue50=textureLod(C_t20_s4,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r1).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r0).zzzz,(r1).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r1.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((C_cb13[1]).xxxx)*((C_cb13[1]).wwww);r0.z=nativeValue53.z;
vec4 nativeValue54=((r0).zzzz)*((C_cb8[7]).xyzx);r3.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r1).wwww)*((r3).xyzx);r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40fc76c8u,0x41693540u,0x426f1375u,0x00000000u)),(r1).xyzx);r1.xyz=nativeValue56.xyz;
vec4 nativeValue57=texture(C_t11_s3,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=texture(C_t13_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r0).yyyy,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r2).xxyz)*((C_cb8[5]).xxyz);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r2).wwww,(C_cb8[6]).xxyz,(r0).yyzw);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((r0).yyzw,(C_cb13[1]).xxxx,(r1).xxyz);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue64.xyz;
vec4 nativeValue65=(r0).xxxx;o0.w=nativeValue65.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
