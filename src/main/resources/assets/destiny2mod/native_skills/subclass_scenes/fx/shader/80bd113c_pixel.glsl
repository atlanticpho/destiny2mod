#version 430
uniform vec4 C_cb0[102];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb2[1];
uniform vec4 C_cb8[8];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2;
vec4 nativeValue0=sourceSat(((v3).xxxx)+((v3).xxxx));r0.x=nativeValue0.x;
vec4 nativeValue1=vec4(dot(((C_cb0[98]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.y=nativeValue1.y;
vec4 nativeValue2=(-((r0).yyyy))+((C_cb0[98]).xyzx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=fma((C_cb0[99]).xxxx,(r1).xxyz,(r0).yyyy);r0.yzw=nativeValue3.yzw;
vec4 nativeValue4=vec4(dot(((C_cb0[100]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.x=nativeValue4.x;
vec4 nativeValue5=(-((r1).xxxx))+((C_cb0[100]).xxyz);r1.yzw=nativeValue5.yzw;
vec4 nativeValue6=fma((C_cb0[101]).xxxx,(r1).yzwy,(r1).xxxx);r1.xyz=nativeValue6.xyz;
vec4 nativeValue7=(-((r0).yzwy))+((r1).xyzx);r2.xyz=nativeValue7.xyz;
vec4 nativeValue8=fma((r0).xxxx,(r2).xyzx,(r0).yzwy);r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=((r0).yzwy)+(-((r1).xyzx));r0.xyz=nativeValue9.xyz;
vec4 nativeValue10=uintBitsToFloat(uvec4(lessThan((v3).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue10.w;
vec4 nativeValue11=uintBitsToFloat((floatBitsToUint((r2).xyzx))&(floatBitsToUint((r0).wwww)));r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=((v3).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue12.w;
vec4 nativeValue13=sourceSat(((r0).wwww)+((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue14.xyz;
vec4 nativeValue15=uintBitsToFloat(uvec4(greaterThanEqual((v3).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue15.w;
vec4 nativeValue16=mix((r2).xyzx,(r0).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r0.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r0).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r0.xyz=nativeValue18.xyz;
vec4 nativeValue19=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue19.xy;
vec4 nativeValue20=vec4(dot(((r1).xyxx).xy,((r1).xyxx).xy));r0.w=nativeValue20.w;
vec4 nativeValue21=sqrt((r0).wwww);r0.w=nativeValue21.w;
vec4 nativeValue22=fma((r0).wwww,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue22.w;
vec4 nativeValue23=sourceMax((r0).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=((r0).wwww)*((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=((v4).xyxx)*((C_cb12[12]).zwzz);r1.xy=nativeValue25.xy;
vec4 nativeValue26=sourceSat(fma(abs((r1).yyyy),uintBitsToFloat(uvec4(0xbfd55558u,0xbfd55558u,0xbfd55558u,0xbfd55558u)),uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u))));r1.w=nativeValue26.w;
vec4 nativeValue27=((r0).wwww)*((r1).wwww);r0.w=nativeValue27.w;
vec4 nativeValue28=sourceSat(((r0).wwww)*((v3).zzzz));r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)*((r0).xyzx);r2.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r0).xyzx)*((v3).wwww);r0.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).xyzx)*((C_cb8[7]).xyzx);r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=sourceSat(((r0).wwww)*((v0).zzzz));r0.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(uvec4(lessThan((r2).xyzx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x00000000u))))*0xffffffffu);r2.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r1.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r1).wwww)));r1.w=nativeValue37.w;
if(floatBitsToUint((r1).wwww).x!=0u)discard;
vec4 nativeValue38=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue38.w;
vec4 nativeValue39=sqrt((r1).wwww);r1.w=nativeValue39.w;
vec4 nativeValue40=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.w=nativeValue40.w;
vec4 nativeValue41=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue41.w;
vec4 nativeValue42=sqrt((r1).wwww);r1.z=nativeValue42.z;
vec4 nativeValue43=textureLod(C_t21_s1,((r1).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r1.z=nativeValue43.z;
vec4 nativeValue44=textureLod(C_t20_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.w=nativeValue44.w;
vec4 nativeValue45=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue45.xy;
vec4 nativeValue46=intBitsToFloat(sourceFtoi((r1).xyxx));r2.xy=nativeValue46.xy;
vec4 nativeValue47=((r1).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue47.x;
vec4 nativeValue48=fma((r1).zzzz,(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue48.x;
vec4 nativeValue49=((r0).wwww)*((r1).xxxx);r0.w=nativeValue49.w;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue50.zw;
vec4 nativeValue51=sourceLoad_t10(floatBitsToUint((r2).xyzw)).xyzw;r1.x=nativeValue51.x;
vec4 nativeValue52=fma((r1).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r1.x=nativeValue52.x;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).xxxx);r1.x=nativeValue53.x;
vec4 nativeValue54=((r1).xxxx)+(-((v0).wwww));r1.x=nativeValue54.x;
vec4 nativeValue55=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r1.x=nativeValue55.x;
vec4 nativeValue56=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue56.x;
vec4 nativeValue57=(-((r1).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue57.x;
vec4 nativeValue58=((r0).wwww)*((r1).xxxx);r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue59.xyz;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.w=nativeValue60.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
