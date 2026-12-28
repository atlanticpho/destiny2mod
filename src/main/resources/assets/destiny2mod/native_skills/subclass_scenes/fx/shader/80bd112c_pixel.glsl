#version 430
uniform vec4 C_cb0[114];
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.x=nativeValue0.x;
vec4 nativeValue1=inversesqrt((r0).xxxx);r0.x=nativeValue1.x;
vec4 nativeValue2=((r0).xxxx)*((v1).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue3.w;
vec4 nativeValue4=inversesqrt((r0).wwww);r0.w=nativeValue4.w;
vec4 nativeValue5=((r0).wwww)*((v2).xyzx);r1.xyz=nativeValue5.xyz;
vec4 nativeValue6=vec4(dot(((r1).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)*((r0).xxxx);r0.x=nativeValue7.x;
vec4 nativeValue8=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceMin((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((r0).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.zw=nativeValue13.zw;
vec4 nativeValue14=((v5).xyxx)*((C_cb12[12]).zwzz);r2.xy=nativeValue14.xy;
vec4 nativeValue15=((r2).xxxy)*((C_cb12[12]).xxxy);r0.zw=nativeValue15.zw;
vec4 nativeValue16=intBitsToFloat(sourceFtoi((r0).zwzz));r1.xy=nativeValue16.xy;
vec4 nativeValue17=sourceLoad_t10(floatBitsToUint((r1).xyzw)).yzxw;r0.z=nativeValue17.z;
vec4 nativeValue18=fma((r0).zzzz,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r0.z=nativeValue18.z;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue19.z;
vec4 nativeValue20=((r0).zzzz)+(-((v0).wwww));r0.w=nativeValue20.w;
vec4 nativeValue21=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0x3f555550u,0x3f555550u,0x3f555550u,0x3f555550u))));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r0).yyyy);r0.y=nativeValue22.y;
vec4 nativeValue23=sourceSat(((r0).yyyy)*((v4).wwww));r0.y=nativeValue23.y;
vec4 nativeValue24=((r0).yyyy)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.w=nativeValue24.w;
vec4 nativeValue25=sourceSat(((r0).yyyy)*((v0).zzzz));r0.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue26.w;
if(floatBitsToUint((r0).wwww).x!=0u)discard;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue27.w;
vec4 nativeValue28=((r0).xxxx)+((r0).xxxx);r1.x=nativeValue28.x;
vec4 nativeValue29=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue29.x;
vec4 nativeValue30=vec4(dot(((C_cb0[98]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r1.y=nativeValue30.y;
vec4 nativeValue31=(-((r1).yyyy))+((C_cb0[98]).xyzx);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((C_cb0[99]).xxxx,(r3).xxyz,(r1).yyyy);r1.yzw=nativeValue32.yzw;
vec4 nativeValue33=vec4(dot(((C_cb0[10]).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r2.w=nativeValue33.w;
vec4 nativeValue34=(-((r2).wwww))+((C_cb0[10]).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((C_cb0[101]).xxxx,(r3).xyzx,(r2).wwww);r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=(-((r1).yzwy))+((r3).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((r1).xxxx,(r4).xyzx,(r1).yzwy);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r1).yzwy)+(-((r3).xyzx));r1.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r4).xyzx)));r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=uintBitsToFloat(uvec4(greaterThanEqual((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.w=nativeValue40.w;
vec4 nativeValue41=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=((r0).xxxx)+((r0).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=fma((r0).xxxx,(r1).xyzx,(r3).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=mix((r4).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r1).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r1).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceMax((r1).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).xyzx)*((C_cb0[11]).wwww);r1.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r1).xyzx)*((C_cb13[1]).wwww);r1.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.x=nativeValue53.x;
vec4 nativeValue54=sqrt((r0).xxxx);r0.x=nativeValue54.x;
vec4 nativeValue55=((r0).xxxx)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r0.w=nativeValue55.w;
vec4 nativeValue56=sourceSat(fma((r0).xxxx,(C_cb0[113]).xxxx,(C_cb0[113]).yyyy));r0.x=nativeValue56.x;
vec4 nativeValue57=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue57.w;
vec4 nativeValue58=sqrt((r0).wwww);r2.z=nativeValue58.z;
vec4 nativeValue59=textureLod(C_t21_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzwx;r0.w=nativeValue59.w;
vec4 nativeValue60=textureLod(C_t20_s2,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=((r3).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r3.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r0).wwww,(r3).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((r1).xyzx,(r3).wwww,(r3).xyzx);r1.xyz=nativeValue63.xyz;
vec4 nativeValue64=texture(C_t11_s1,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=texture(C_t13_s1,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(-((r2).xyzw))+((r3).xyzw);r3.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=fma((r0).xxxx,(r3).xyzw,(r2).xyzw);r2.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r2).xyzx)*((C_cb8[5]).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r2).wwww,(C_cb8[6]).xyzx,(r2).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r2).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=((v0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue71.x;
vec4 nativeValue72=(-((r0).xxxx))+((r0).zzzz);r0.x=nativeValue72.x;
vec4 nativeValue73=sourceSat(((r0).xxxx)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u))));r0.x=nativeValue73.x;
vec4 nativeValue74=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue74.x;
vec4 nativeValue75=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue75.x;
vec4 nativeValue76=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue76.x;
vec4 nativeValue77=((r0).xxxx)*((r1).xyzx);o0.xyz=nativeValue77.xyz;
vec4 nativeValue78=(r0).xxxx;o0.w=nativeValue78.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
