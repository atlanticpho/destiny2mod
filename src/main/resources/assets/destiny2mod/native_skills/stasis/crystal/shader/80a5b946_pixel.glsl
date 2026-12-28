#version 430
uniform vec4 C_cb0[123];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler3D C_t16_s3;
uniform sampler3D C_t17_s3;
uniform sampler3D C_t18_s3;
uniform sampler3D C_t19_s2;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v8).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r3.xy=nativeValue6.xy;
vec4 nativeValue7=fma((v0).xxxy,(v4).xxxy,(v4).zzzw);r3.zw=nativeValue7.zw;
vec4 nativeValue8=texture(C_t0_s1,((r3).zwzz).xy).zwxy;r3.zw=nativeValue8.zw;
vec4 nativeValue9=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r3.zw=nativeValue9.zw;
vec4 nativeValue10=fma((r3).zwzz,(C_cb0[100]).xxxx,(r3).xyxx);r3.xy=nativeValue10.xy;
vec4 nativeValue11=texture(C_t1_s1,((r3).xyxx).xy).yzwx;r2.w=nativeValue11.w;
vec4 nativeValue12=sourceSat(fma((r2).wwww,(v6).xxxx,(v6).yyyy));r2.w=nativeValue12.w;
vec4 nativeValue13=fma((r3).zwzz,(C_cb0[100]).xxxx,(v0).xyxx);r3.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t2_s1,((r3).xyxx).xy).xyzw;r3.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(fma((r3).xxxx,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),uintBitsToFloat(uvec4(0xbd8a3d71u,0xbd8a3d71u,0xbd8a3d71u,0xbd8a3d71u))));r3.x=nativeValue15.x;
vec4 nativeValue16=((r2).wwww)*((r3).xxxx);r2.w=nativeValue16.w;
vec4 nativeValue17=sourceSat(((r2).wwww)*((v7).wwww));r2.w=nativeValue17.w;
vec4 nativeValue18=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue19.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue20=((r0).xyxx)*((C_cb12[12]).xyxx);r3.xy=nativeValue20.xy;
vec4 nativeValue21=intBitsToFloat(sourceFtoi((r3).xyxx));r3.xy=nativeValue21.xy;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue22.zw;
vec4 nativeValue23=sourceLoad_t10(floatBitsToUint((r3).xyzw)).xyzw;r3.x=nativeValue23.x;
vec4 nativeValue24=fma((r3).xxxx,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.x=nativeValue24.x;
vec4 nativeValue25=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).xxxx);r3.x=nativeValue25.x;
vec4 nativeValue26=((r3).xxxx)+(-((v0).wwww));r3.x=nativeValue26.x;
vec4 nativeValue27=sourceSat(((r3).xxxx)*(uintBitsToFloat(uvec4(0x3f2aaaabu,0x3f2aaaabu,0x3f2aaaabu,0x3f2aaaabu))));r3.x=nativeValue27.x;
vec4 nativeValue28=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.x=nativeValue28.x;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0x00000000u,0xb486db1bu,0xb486db1bu,0xb486db1bu)))+((C_cb0[97]).xxyz);r3.yzw=nativeValue29.yzw;
vec4 nativeValue30=((r3).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800002u,0x3f800002u,0x3f800002u)));r3.yzw=nativeValue30.yzw;
vec4 nativeValue31=sourceMax((r3).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r3).yyzw)*((v1).wwww);r3.yzw=nativeValue32.yzw;
vec4 nativeValue33=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceMax((r4).yyyy,(r4).xxxx);r4.x=nativeValue37.x;
vec4 nativeValue38=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue38.x;
vec4 nativeValue39=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue39.x;
vec4 nativeValue40=log2((r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=floor((r4).xxxx);r4.x=nativeValue41.x;
vec4 nativeValue42=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue42.z;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.w=nativeValue43.w;
vec4 nativeValue44=exp2((r4).zzzz);r5.x=nativeValue44.x;
vec4 nativeValue45=((r5).xxxx)*((C_cb3[6]).xxyz);r5.yzw=nativeValue45.yzw;
vec4 nativeValue46=((C_cb3[0]).xyzx)/((r5).yzwy);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=floor((r6).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma(-((r6).xyzx),(r5).yzwy,(r2).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).xyzx)/((r5).xxxx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue52.xy;
vec4 nativeValue53=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue54.z;
vec4 nativeValue55=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue55.xy;
vec4 nativeValue56=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue56.w;
vec4 nativeValue57=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=(C_cb8[4]).zwzz;r4.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue60.z;
vec4 nativeValue61=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue65.w;
vec4 nativeValue66=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.w=nativeValue67.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue68=textureLod(C_t16_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=textureLod(C_t17_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=textureLod(C_t18_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue76.xyzw;
}
vec4 nativeValue77=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue77.w;
vec4 nativeValue78=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue78.x;
vec4 nativeValue79=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue79.y;
vec4 nativeValue80=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue80.z;
vec4 nativeValue81=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue81.xyz;
vec4 nativeValue82=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue82.w;
vec4 nativeValue83=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue83.w;
vec4 nativeValue84=log2((r1).wwww);r1.w=nativeValue84.w;
vec4 nativeValue85=((r1).wwww)*((C_cb0[118]).xxxx);r1.w=nativeValue85.w;
vec4 nativeValue86=exp2((r1).wwww);r1.w=nativeValue86.w;
vec4 nativeValue87=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue87.x;
vec4 nativeValue88=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue88.x;
vec4 nativeValue89=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue89.w;
vec4 nativeValue90=sourceSat(vec4(dot(((C_cb0[116]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue90.x;
vec4 nativeValue91=((r1).wwww)*((C_cb0[115]).xxyz);r1.yzw=nativeValue91.yzw;
vec4 nativeValue92=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue92.yzw;
vec4 nativeValue93=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r1).xyzx)*((r3).yzwy);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue96.w;
vec4 nativeValue97=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue98.w;
vec4 nativeValue99=sqrt((r1).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue100.x;
vec4 nativeValue101=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue101.x;
vec4 nativeValue102=sqrt((r2).xxxx);r0.z=nativeValue102.z;
vec4 nativeValue103=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue103.z;
vec4 nativeValue104=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=sourceSat(fma((r1).wwww,(C_cb0[122]).xxxx,(C_cb0[122]).yyyy));r0.z=nativeValue107.z;
vec4 nativeValue108=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue116.xyz;
vec4 nativeValue117=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue117.x;
vec4 nativeValue118=((r0).wwww)*((r1).xxxx);r0.w=nativeValue118.w;
vec4 nativeValue119=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue119.xyz;
vec4 nativeValue120=(r0).wwww;o0.w=nativeValue120.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD8).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
