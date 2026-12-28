#version 430
uniform vec4 C_cb0[133];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[1];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s5;
uniform sampler2D C_t2_s5;
uniform sampler2D C_t3_s5;
uniform sampler2D C_t1_s6;
uniform sampler3D C_t16_s2;
uniform sampler3D C_t17_s2;
uniform sampler3D C_t18_s2;
uniform sampler3D C_t19_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v8).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=((v0).xyxx)*(uintBitsToFloat(uvec4(0x40a00000u,0x3f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t0_s5,((r3).xyxx).xy).xyzw;r3.x=nativeValue7.x;
vec4 nativeValue8=fma((v0).xxxy,(v3).xxxy,(v3).zzzw);r3.zw=nativeValue8.zw;
vec4 nativeValue9=texture(C_t2_s5,((r3).zwzz).xy).yzwx;r2.w=nativeValue9.w;
vec4 nativeValue10=log2((r2).wwww);r2.w=nativeValue10.w;
vec4 nativeValue11=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue11.w;
vec4 nativeValue12=exp2((r2).wwww);r2.w=nativeValue12.w;
vec4 nativeValue13=texture(C_t3_s5,((v0).xyxx).xy).yzxw;r3.z=nativeValue13.z;
vec4 nativeValue14=((r2).wwww)*((r3).zzzz);r2.w=nativeValue14.w;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[132]).xxxx);r3.z=nativeValue15.z;
vec4 nativeValue16=log2((r2).wwww);r2.w=nativeValue16.w;
vec4 nativeValue17=((r2).wwww)*((r3).zzzz);r2.w=nativeValue17.w;
vec4 nativeValue18=exp2((r2).wwww);r2.w=nativeValue18.w;
vec4 nativeValue19=((r2).wwww)*((v7).yyyy);r2.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(((v4).wwww)+((v4).wwww));r3.z=nativeValue20.z;
vec4 nativeValue21=sourceSat(((r2).wwww)*((r3).zzzz));r2.w=nativeValue21.w;
vec4 nativeValue22=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.z=nativeValue22.z;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.z=nativeValue23.z;
if(floatBitsToUint((r3).zzzz).x!=0u)discard;
vec4 nativeValue24=((v7).xxxx)*(uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r3.z=nativeValue24.z;
vec4 nativeValue25=((r0).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue25.xy;
vec4 nativeValue26=intBitsToFloat(sourceFtoi((r4).xyxx));r4.xy=nativeValue26.xy;
vec4 nativeValue27=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue27.zw;
vec4 nativeValue28=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzwx;r3.w=nativeValue28.w;
vec4 nativeValue29=fma((r3).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.w=nativeValue29.w;
vec4 nativeValue30=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue30.w;
vec4 nativeValue31=((r3).wwww)+(-((v0).wwww));r3.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(((r3).wwww)/((r3).zzzz));r3.z=nativeValue32.z;
vec4 nativeValue33=(-((r3).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue33.z;
vec4 nativeValue34=((r3).zzzz)+((v6).yyyy);r3.y=nativeValue34.y;
vec4 nativeValue35=texture(C_t1_s6,((r3).xyxx).xy).xywz;r3.xyw=nativeValue35.xyw;
vec4 nativeValue36=sourceMax((v6).wwww,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r4.x=nativeValue36.x;
vec4 nativeValue37=log2((r4).xxxx);r4.x=nativeValue37.x;
vec4 nativeValue38=((r4).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r4.x=nativeValue38.x;
vec4 nativeValue39=exp2((r4).xxxx);r4.x=nativeValue39.x;
vec4 nativeValue40=(-((r4).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue40.y;
vec4 nativeValue41=sourceMax((r4).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.y=nativeValue41.y;
vec4 nativeValue42=((r3).xyxw)+(-((r4).xxxx));r3.xyw=nativeValue42.xyw;
vec4 nativeValue43=((r3).xyxw)/((r4).yyyy);r3.xyw=nativeValue43.xyw;
vec4 nativeValue44=sourceMax((r3).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyw=nativeValue44.xyw;
vec4 nativeValue45=((r3).xyxw)*((v4).xyxz);r3.xyw=nativeValue45.xyw;
vec4 nativeValue46=((r3).xyxw)*((v7).zzzz);r3.xyw=nativeValue46.xyw;
vec4 nativeValue47=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=sourceMax((r4).yyyy,(r4).xxxx);r4.x=nativeValue51.x;
vec4 nativeValue52=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue52.x;
vec4 nativeValue53=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue53.x;
vec4 nativeValue54=log2((r4).xxxx);r4.x=nativeValue54.x;
vec4 nativeValue55=floor((r4).xxxx);r4.x=nativeValue55.x;
vec4 nativeValue56=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue56.z;
vec4 nativeValue57=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.w=nativeValue57.w;
vec4 nativeValue58=exp2((r4).zzzz);r5.x=nativeValue58.x;
vec4 nativeValue59=((r5).xxxx)*((C_cb3[6]).xxyz);r5.yzw=nativeValue59.yzw;
vec4 nativeValue60=((C_cb3[0]).xyzx)/((r5).yzwy);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=floor((r6).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma(-((r6).xyzx),(r5).yzwy,(r2).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).xyzx)/((r5).xxxx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue66.xy;
vec4 nativeValue67=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue68.z;
vec4 nativeValue69=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue69.xy;
vec4 nativeValue70=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue70.w;
vec4 nativeValue71=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=(C_cb8[4]).zwzz;r4.xy=nativeValue73.xy;
vec4 nativeValue74=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue74.z;
vec4 nativeValue75=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue79.w;
vec4 nativeValue80=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.w=nativeValue81.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue82=textureLod(C_t16_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=textureLod(C_t17_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=textureLod(C_t18_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue90.xyzw;
}
vec4 nativeValue91=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue91.w;
vec4 nativeValue92=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue92.x;
vec4 nativeValue93=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue93.y;
vec4 nativeValue94=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue94.z;
vec4 nativeValue95=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue95.xyz;
vec4 nativeValue96=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue96.w;
vec4 nativeValue97=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue97.w;
vec4 nativeValue98=log2((r1).wwww);r1.w=nativeValue98.w;
vec4 nativeValue99=((r1).wwww)*((C_cb0[117]).xxxx);r1.w=nativeValue99.w;
vec4 nativeValue100=exp2((r1).wwww);r1.w=nativeValue100.w;
vec4 nativeValue101=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue101.x;
vec4 nativeValue102=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue102.x;
vec4 nativeValue103=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue103.w;
vec4 nativeValue104=sourceSat(vec4(dot(((C_cb0[115]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue104.x;
vec4 nativeValue105=((r1).wwww)*((C_cb0[114]).xxyz);r1.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue106.yzw;
vec4 nativeValue107=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r1).xyzx)*((r3).xywx);r1.xyz=nativeValue109.xyz;
vec4 nativeValue110=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue110.w;
vec4 nativeValue111=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue111.xyz;
vec4 nativeValue112=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue112.w;
vec4 nativeValue113=sqrt((r1).wwww);r1.w=nativeValue113.w;
vec4 nativeValue114=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue114.x;
vec4 nativeValue115=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue115.x;
vec4 nativeValue116=sqrt((r2).xxxx);r0.z=nativeValue116.z;
vec4 nativeValue117=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue117.z;
vec4 nativeValue118=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=sourceSat(fma((r1).wwww,(C_cb0[121]).xxxx,(C_cb0[121]).yyyy));r0.z=nativeValue121.z;
vec4 nativeValue122=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue124.xyzw;
vec4 nativeValue125=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue127.xyz;
vec4 nativeValue128=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue128.xyz;
vec4 nativeValue129=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue130.xyz;
vec4 nativeValue131=(-((r3).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue131.x;
vec4 nativeValue132=((r0).wwww)*((r1).xxxx);r0.w=nativeValue132.w;
vec4 nativeValue133=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue133.xyz;
vec4 nativeValue134=(r0).wwww;o0.w=nativeValue134.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyz=(Native_TEXCOORD7).xyz;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
