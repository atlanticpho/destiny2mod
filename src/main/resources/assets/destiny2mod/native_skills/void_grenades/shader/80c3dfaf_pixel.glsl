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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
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
vec4 nativeValue19=((r2).wwww)*((v6).wwww);r2.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(((v4).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))));r3.z=nativeValue20.z;
vec4 nativeValue21=log2((r3).zzzz);r3.z=nativeValue21.z;
vec4 nativeValue22=((r3).zzzz)*(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r3.z=nativeValue22.z;
vec4 nativeValue23=exp2((r3).zzzz);r3.z=nativeValue23.z;
vec4 nativeValue24=sourceSat(((r2).wwww)*((r3).zzzz));r2.w=nativeValue24.w;
vec4 nativeValue25=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan((r3).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.z=nativeValue26.z;
if(floatBitsToUint((r3).zzzz).x!=0u)discard;
vec4 nativeValue27=((v6).zzzz)*(uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x3e99999au)));r3.z=nativeValue27.z;
vec4 nativeValue28=((r0).xyxx)*((C_cb12[12]).xyxx);r4.xy=nativeValue28.xy;
vec4 nativeValue29=intBitsToFloat(sourceFtoi((r4).xyxx));r4.xy=nativeValue29.xy;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue30.zw;
vec4 nativeValue31=sourceLoad_t10(floatBitsToUint((r4).xyzw)).yzwx;r3.w=nativeValue31.w;
vec4 nativeValue32=fma((r3).wwww,(C_cb2[0]).yyyy,(C_cb2[0]).xxxx);r3.w=nativeValue32.w;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue33.w;
vec4 nativeValue34=((r3).wwww)+(-((v0).wwww));r3.w=nativeValue34.w;
vec4 nativeValue35=sourceSat(((r3).wwww)/((r3).zzzz));r3.z=nativeValue35.z;
vec4 nativeValue36=(-((r3).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue36.z;
vec4 nativeValue37=((r3).zzzz)+((v5).wwww);r3.y=nativeValue37.y;
vec4 nativeValue38=texture(C_t1_s6,((r3).xyxx).xy).xywz;r3.xyw=nativeValue38.xyw;
vec4 nativeValue39=sourceMax((v6).yyyy,uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r4.x=nativeValue39.x;
vec4 nativeValue40=log2((r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=((r4).xxxx)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r4.x=nativeValue41.x;
vec4 nativeValue42=exp2((r4).xxxx);r4.x=nativeValue42.x;
vec4 nativeValue43=(-((r4).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.y=nativeValue43.y;
vec4 nativeValue44=sourceMax((r4).yyyy,uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r4.y=nativeValue44.y;
vec4 nativeValue45=((r3).xyxw)+(-((r4).xxxx));r3.xyw=nativeValue45.xyw;
vec4 nativeValue46=((r3).xyxw)/((r4).yyyy);r3.xyw=nativeValue46.xyw;
vec4 nativeValue47=sourceMax((r3).xyxw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyw=nativeValue47.xyw;
vec4 nativeValue48=((r3).xyxw)*((v4).xyxz);r3.xyw=nativeValue48.xyw;
vec4 nativeValue49=((r3).xyxw)*((v1).wwww);r3.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue51.xyz;
vec4 nativeValue52=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=sourceMax((r4).yyyy,(r4).xxxx);r4.x=nativeValue54.x;
vec4 nativeValue55=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue55.x;
vec4 nativeValue56=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue56.x;
vec4 nativeValue57=log2((r4).xxxx);r4.x=nativeValue57.x;
vec4 nativeValue58=floor((r4).xxxx);r4.x=nativeValue58.x;
vec4 nativeValue59=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue59.z;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.w=nativeValue60.w;
vec4 nativeValue61=exp2((r4).zzzz);r5.x=nativeValue61.x;
vec4 nativeValue62=((r5).xxxx)*((C_cb3[6]).xxyz);r5.yzw=nativeValue62.yzw;
vec4 nativeValue63=((C_cb3[0]).xyzx)/((r5).yzwy);r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=floor((r6).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma(-((r6).xyzx),(r5).yzwy,(r2).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r2).xyzx)/((r5).xxxx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue69.xy;
vec4 nativeValue70=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue71.z;
vec4 nativeValue72=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue72.xy;
vec4 nativeValue73=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue73.w;
vec4 nativeValue74=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=(C_cb8[4]).zwzz;r4.xy=nativeValue76.xy;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue77.z;
vec4 nativeValue78=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue82.w;
vec4 nativeValue83=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue83.w;
vec4 nativeValue84=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.w=nativeValue84.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue85=textureLod(C_t16_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=textureLod(C_t17_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=textureLod(C_t18_s2,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue93.xyzw;
}
vec4 nativeValue94=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue94.w;
vec4 nativeValue95=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue95.x;
vec4 nativeValue96=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue96.y;
vec4 nativeValue97=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue97.z;
vec4 nativeValue98=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue98.xyz;
vec4 nativeValue99=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue100.w;
vec4 nativeValue101=log2((r1).wwww);r1.w=nativeValue101.w;
vec4 nativeValue102=((r1).wwww)*((C_cb0[117]).xxxx);r1.w=nativeValue102.w;
vec4 nativeValue103=exp2((r1).wwww);r1.w=nativeValue103.w;
vec4 nativeValue104=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue104.x;
vec4 nativeValue105=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue105.x;
vec4 nativeValue106=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue106.w;
vec4 nativeValue107=sourceSat(vec4(dot(((C_cb0[115]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue107.x;
vec4 nativeValue108=((r1).wwww)*((C_cb0[114]).xxyz);r1.yzw=nativeValue108.yzw;
vec4 nativeValue109=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue109.yzw;
vec4 nativeValue110=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xyzx);r1.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r1).xyzx)*((r3).xywx);r1.xyz=nativeValue112.xyz;
vec4 nativeValue113=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue113.w;
vec4 nativeValue114=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue114.xyz;
vec4 nativeValue115=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue115.w;
vec4 nativeValue116=sqrt((r1).wwww);r1.w=nativeValue116.w;
vec4 nativeValue117=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue117.x;
vec4 nativeValue118=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue118.x;
vec4 nativeValue119=sqrt((r2).xxxx);r0.z=nativeValue119.z;
vec4 nativeValue120=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue120.z;
vec4 nativeValue121=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=sourceSat(fma((r1).wwww,(C_cb0[121]).xxxx,(C_cb0[121]).yyyy));r0.z=nativeValue124.z;
vec4 nativeValue125=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue125.xyzw;
vec4 nativeValue126=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue131.xyz;
vec4 nativeValue132=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue133.xyz;
vec4 nativeValue134=(-((r3).zzzz))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue134.x;
vec4 nativeValue135=((r0).wwww)*((r1).xxxx);r0.w=nativeValue135.w;
vec4 nativeValue136=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue136.xyz;
vec4 nativeValue137=(r0).wwww;o0.w=nativeValue137.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD7).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
