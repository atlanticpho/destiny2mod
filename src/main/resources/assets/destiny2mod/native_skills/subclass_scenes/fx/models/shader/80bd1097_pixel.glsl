#version 430
uniform vec4 C_cb0[31];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform sampler2D C_t1_s4;
uniform sampler2D C_t2_s4;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=(-((v4).xyzx))+((C_cb12[14]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((r0).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=vec4(dot(((r0).xyzx).xyz,((C_cb12[6]).xyzx).xyz));r0.x=nativeValue4.x;
vec4 nativeValue5=vec4(dot(((r1).xyzx).xyz,((v0).xyzx).xyz));r0.y=nativeValue5.y;
vec4 nativeValue6=((r0).yyyy)*((r0).yyyy);r0.y=nativeValue6.y;
vec4 nativeValue7=sourceSat(fma((r0).yyyy,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r0.z=nativeValue7.z;
vec4 nativeValue8=sourceSat(fma((r0).yyyy,(C_cb0[22]).xxxx,(C_cb0[22]).yyyy));r0.y=nativeValue8.y;
vec4 nativeValue9=log2((r0).yyyy);r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).yyyy)*((C_cb0[23]).xxxx);r0.y=nativeValue10.y;
vec4 nativeValue11=exp2((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=sourceMin((r0).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue12.y;
vec4 nativeValue13=fma((C_cb0[25]).xyzx,(r0).yyyy,(C_cb0[24]).xyzx);r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue14.zw;
vec4 nativeValue15=((v6).xyxx)*((C_cb12[12]).zwzz);r3.xy=nativeValue15.xy;
vec4 nativeValue16=((r3).xxxy)*((C_cb12[12]).xxxy);r0.yw=nativeValue16.yw;
vec4 nativeValue17=intBitsToFloat(sourceFtoi((r0).ywyy));r2.xy=nativeValue17.xy;
vec4 nativeValue18=sourceLoad_t0(floatBitsToUint((r2).xyzw)).yxzw;r0.y=nativeValue18.y;
vec4 nativeValue19=fma((r0).yyyy,(C_cb0[9]).yyyy,(C_cb0[9]).xxxx);r0.y=nativeValue19.y;
vec4 nativeValue20=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue20.y;
vec4 nativeValue21=(-(abs((r0).xxxx)))+((r0).yyyy);r0.x=nativeValue21.x;
vec4 nativeValue22=sourceSat(fma((r0).xxxx,(C_cb0[28]).xxxx,(C_cb0[28]).yyyy));r0.x=nativeValue22.x;
vec4 nativeValue23=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue23.x;
vec4 nativeValue24=fma((v3).xxyx,(C_cb0[18]).xxyx,(C_cb0[18]).zzwz);r0.yz=nativeValue24.yz;
vec4 nativeValue25=texture(C_t1_s4,((r0).yzyy).xy).zxyw;r0.yz=nativeValue25.yz;
vec4 nativeValue26=((r0).yyzy)+(-((C_cb0[20]).xxyx));r0.yz=nativeValue26.yz;
vec4 nativeValue27=fma((r0).yyzy,(C_cb0[19]).xxxx,(v3).xxyx);r0.yz=nativeValue27.yz;
vec4 nativeValue28=fma((r0).yyzy,(C_cb0[21]).xxyx,(C_cb0[21]).zzwz);r0.yz=nativeValue28.yz;
vec4 nativeValue29=texture(C_t2_s4,((r0).yzyy).xy).wxyz;r0.yzw=nativeValue29.yzw;
vec4 nativeValue30=sourceSat(fma((r0).yyyy,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r1.w=nativeValue30.w;
vec4 nativeValue31=((r1).xxyz)*((r0).yyzw);r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).yyzw)*((C_cb0[17]).xxyz);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r0).yyzw)*((C_cb0[29]).xxxx);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)*((C_cb13[1]).wwww);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).yyzw)*((C_cb13[1]).xxxx);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=fma((r1).wwww,(r0).xxxx,uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r1.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)*((r1).wwww);r0.x=nativeValue37.x;
vec4 nativeValue38=((r0).xxxx)*((C_cb0[30]).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue39.x;
if(floatBitsToUint((r1).xxxx).x!=0u)discard;
vec4 nativeValue40=(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)))*((C_cb0[16]).xxxx);r1.x=nativeValue40.x;
vec4 nativeValue41=sourceMax((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r1.x=nativeValue41.x;
vec4 nativeValue42=((v4).xxyz)+(-((C_cb12[14]).xxyz));r1.yzw=nativeValue42.yzw;
vec4 nativeValue43=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r1.y=nativeValue43.y;
vec4 nativeValue44=sqrt((r1).yyyy);r1.y=nativeValue44.y;
vec4 nativeValue45=(-((r1).xxxx))+((r1).yyyy);r1.x=nativeValue45.x;
vec4 nativeValue46=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x37a7c5acu,0x37a7c5acu,0x37a7c5acu,0x37a7c5acu))));r1.x=nativeValue46.x;
vec4 nativeValue47=sqrt((r1).xxxx);r2.x=nativeValue47.x;
vec4 nativeValue48=((r1).wwww)/((r1).yyyy);r1.x=nativeValue48.x;
vec4 nativeValue49=fma((r1).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.y=nativeValue49.y;
vec4 nativeValue50=textureLod(C_t15_s3,((r2).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r0).yyzw)*((r2).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r1).yyyy)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r1.x=nativeValue52.x;
vec4 nativeValue53=sourceSat(fma((r1).yyyy,(C_cb0[12]).xxxx,(C_cb0[12]).yyyy));r1.y=nativeValue53.y;
vec4 nativeValue54=sourceMin((r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue54.x;
vec4 nativeValue55=sqrt((r1).xxxx);r3.z=nativeValue55.z;
vec4 nativeValue56=textureLod(C_t21_s1,((r3).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.x=nativeValue56.x;
vec4 nativeValue57=textureLod(C_t20_s1,((r3).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((r1).xxxx,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=fma((r0).yyzw,(r4).wwww,(r4).xxyz);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=texture(C_t11_s2,((r3).xyxx).xy).xyzw;r4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=texture(C_t13_s2,((r3).xyxx).xy).xyzw;r3.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=(-((r3).xyzw))+((r4).xyzw);r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((r1).yyyy,(r4).xyzw,(r3).xyzw);r1.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((r2).wwww,(C_cb0[15]).xxxx,-((r2).wwww));r2.x=nativeValue65.x;
vec4 nativeValue66=fma((r1).wwww,(r2).xxxx,(r1).wwww);r1.w=nativeValue66.w;
vec4 nativeValue67=((C_cb0[14]).xxxx)*((C_cb13[1]).xxxx);r2.x=nativeValue67.x;
vec4 nativeValue68=((r1).wwww)*((r2).xxxx);r1.w=nativeValue68.w;
vec4 nativeValue69=fma(-((r2).xxxx),(r2).wwww,(r2).xxxx);r2.x=nativeValue69.x;
vec4 nativeValue70=((r1).xyzx)*((r2).xxxx);r1.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((C_cb0[13]).xyzx,(r1).wwww,(r1).xyzx);r1.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r0).yyzw)+((r1).xxyz);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).xxxx)*((r0).yzwy);o0.xyz=nativeValue73.xyz;
vec4 nativeValue74=(r0).xxxx;o0.w=nativeValue74.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
