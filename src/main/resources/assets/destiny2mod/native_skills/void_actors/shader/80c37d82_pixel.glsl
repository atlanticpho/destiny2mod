#version 430
uniform vec4 C_cb0[18];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t15_s3;
uniform sampler3D C_t21_s1;
uniform sampler2D C_t20_s1;
uniform sampler2D C_t11_s2;
uniform sampler2D C_t13_s2;
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 nativeValue0=((v3).yyyy)+((C_cb0[13]).zzzz);r0.x=nativeValue0.x;
vec4 nativeValue1=sourceSat(fma((C_cb0[13]).yyyy,abs((r0).xxxx),(C_cb0[13]).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=log2((r0).xxxx);r0.x=nativeValue2.x;
vec4 nativeValue3=((r0).xxxx)*((C_cb0[14]).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=exp2((r0).xxxx);r0.x=nativeValue4.x;
vec4 nativeValue5=(-((v4).xxyz))+((C_cb12[14]).xxyz);r0.yzw=nativeValue5.yzw;
vec4 nativeValue6=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue6.x;
vec4 nativeValue7=inversesqrt((r1).xxxx);r1.y=nativeValue7.y;
vec4 nativeValue8=sqrt((r1).xxxx);r1.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(fma((r1).xxxx,(C_cb0[9]).xxxx,(C_cb0[9]).yyyy));r1.x=nativeValue9.x;
vec4 nativeValue10=((r0).yyzw)*((r1).yyyy);r1.yzw=nativeValue10.yzw;
vec4 nativeValue11=vec4(dot(((r0).yzwy).xyz,((C_cb12[6]).xyzx).xyz));r0.y=nativeValue11.y;
vec4 nativeValue12=vec4(dot(((r1).yzwy).xyz,((v0).xyzx).xyz));r0.z=nativeValue12.z;
vec4 nativeValue13=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue13.z;
vec4 nativeValue14=sourceSat(fma((r0).zzzz,(C_cb0[11]).xxxx,(C_cb0[11]).yyyy));r0.z=nativeValue14.z;
vec4 nativeValue15=log2((r0).zzzz);r0.z=nativeValue15.z;
vec4 nativeValue16=((r0).zzzz)*((C_cb0[12]).xxxx);r0.z=nativeValue16.z;
vec4 nativeValue17=exp2((r0).zzzz);r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue18.zw;
vec4 nativeValue19=((v5).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue19.xy;
vec4 nativeValue20=((r3).xxyx)*((C_cb12[12]).xxyx);r1.yz=nativeValue20.yz;
vec4 nativeValue21=intBitsToFloat(sourceFtoi((r1).yzyy));r2.xy=nativeValue21.xy;
vec4 nativeValue22=sourceLoad_t0(floatBitsToUint((r2).xyzw)).yzwx;r0.w=nativeValue22.w;
vec4 nativeValue23=fma((r0).wwww,(C_cb0[1]).yyyy,(C_cb0[1]).xxxx);r0.w=nativeValue23.w;
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=(-(abs((r0).yyyy)))+((r0).wwww);r0.y=nativeValue25.y;
vec4 nativeValue26=sourceSat(fma((r0).yyyy,(C_cb0[10]).xxxx,(C_cb0[10]).yyyy));r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue27.y;
vec4 nativeValue28=((r0).yyyy)*((r1).xxxx);r0.y=nativeValue28.y;
vec4 nativeValue29=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue29.x;
vec4 nativeValue30=fma((r0).xxxx,(C_cb0[15]).wwww,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r0.y=nativeValue30.y;
vec4 nativeValue31=((r0).xxxx)*((C_cb0[15]).xyzw);r1.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.x=nativeValue32.x;
if(floatBitsToUint((r0).xxxx).x!=0u)discard;
vec4 nativeValue33=((r1).xyzx)*((C_cb0[16]).xxxx);r0.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r1).wwww)*((C_cb0[17]).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).xyzx)*((C_cb13[1]).wwww);r0.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r0).xyzx)*((C_cb13[1]).xxxx);r0.xyz=nativeValue36.xyz;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[8]).xxxx);r1.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue38.x;
vec4 nativeValue39=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue39.yzw;
vec4 nativeValue40=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue40.y;
vec4 nativeValue41=sqrt((r1).yyyy);r1.y=nativeValue41.y;
vec4 nativeValue42=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue42.x;
vec4 nativeValue43=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue43.x;
vec4 nativeValue44=sqrt((r1).xxxx);r2.x=nativeValue44.x;
vec4 nativeValue45=((r1).wwww)/((r1).yyyy);r1.x=nativeValue45.x;
vec4 nativeValue46=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue46.y;
vec4 nativeValue47=textureLod(C_t15_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=((r0).xyzx)*((r2).xyzx);r0.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue49.x;
vec4 nativeValue50=sourceSat(fma((r1).yyyy,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy));r1.y=nativeValue50.y;
vec4 nativeValue51=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue51.x;
vec4 nativeValue52=sqrt((r1).xxxx);r3.z=nativeValue52.z;
vec4 nativeValue53=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue53.x;
vec4 nativeValue54=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r1).xxxx,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((r0).xyzx,(r4).wwww,(r4).xyzx);r0.xyz=nativeValue57.xyz;
vec4 nativeValue58=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=(-((r3).xyzw))+((r4).xyzw);r4.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=fma((r1).yyyy,(r4).xyzw,(r3).xyzw);r1.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r2).wwww,(C_cb0[7]).xxxx,-((r2).wwww));r2.x=nativeValue62.x;
vec4 nativeValue63=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue63.w;
vec4 nativeValue64=((C_cb0[6]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue64.x;
vec4 nativeValue65=((r1).wwww)*((r2).xxxx);r1.w=nativeValue65.w;
vec4 nativeValue66=fma(-((r2).xxxx),(r2).wwww,(r2).xxxx);r2.x=nativeValue66.x;
vec4 nativeValue67=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb0[5]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r0).xyzx)+((r1).xyzx);r0.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue70.xyz;
vec4 nativeValue71=(r0).wwww;o0.w=nativeValue71.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
