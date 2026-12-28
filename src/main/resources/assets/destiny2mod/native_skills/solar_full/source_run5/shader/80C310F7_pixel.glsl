#version 430
uniform vec4 C_cb0[143];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[6];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t1_s1;
uniform sampler3D C_t16_s4;
uniform sampler3D C_t17_s4;
uniform sampler3D C_t18_s4;
uniform sampler3D C_t19_s3;
uniform sampler3D C_t21_s6;
uniform sampler2D C_t20_s6;
uniform sampler2D C_t11_s5;
uniform sampler2D C_t13_s5;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v14).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((v0).xyxx,(v4).xyxx,(v4).zwzz);r3.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t0_s1,((r3).xyxx).xy).xyzw;r3.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r3).xyxx,(v11).xxxx,(v0).xyxx);r3.xy=nativeValue8.xy;
vec4 nativeValue9=fma((v11).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r3).xyxx);r3.xy=nativeValue9.xy;
vec4 nativeValue10=((v11).zzzz)*((C_cb0[129]).xxxx);r2.w=nativeValue10.w;
vec4 nativeValue11=floor((r2).wwww);r2.w=nativeValue11.w;
vec4 nativeValue12=((r2).wwww)*((C_cb0[126]).xxxy);r3.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r3).xyxx,(C_cb0[125]).xyxx,(r3).zwzz);r3.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t2_s1,((r3).xyxx).xy).yzwx;r2.w=nativeValue14.w;
vec4 nativeValue15=log2((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue16.w;
vec4 nativeValue17=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[142]).xxxx);r3.x=nativeValue17.x;
vec4 nativeValue18=((r2).wwww)*((r3).xxxx);r2.w=nativeValue18.w;
vec4 nativeValue19=exp2((r2).wwww);r2.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(fma((r2).wwww,(v13).wwww,(v13).zzzz));r2.w=nativeValue20.w;
vec4 nativeValue21=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r3).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.x=nativeValue22.x;
if(floatBitsToUint((r3).xxxx).x!=0u)discard;
vec4 nativeValue23=((v13).yyyy)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r3.x=nativeValue23.x;
vec4 nativeValue24=texture(C_t10_s2,((r0).xyxx).xy).zxyw;r3.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r3).yyzy)+(-((v0).wwww));r3.yz=nativeValue25.yz;
vec4 nativeValue26=sourceSat(((r3).yzyy)/((r3).xxxx));r3.xy=nativeValue26.xy;
vec4 nativeValue27=(-((r3).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue27.xy;
vec4 nativeValue28=((r3).wwww)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.z=nativeValue28.z;
vec4 nativeValue29=fma((C_cb2[5]).xxxx,(r3).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.z=nativeValue29.z;
vec4 nativeValue30=(-((r3).yyyy))+((r3).xxxx);r3.x=nativeValue30.x;
vec4 nativeValue31=fma((r3).zzzz,(r3).xxxx,(r3).yyyy);r3.x=nativeValue31.x;
vec4 nativeValue32=fma((v0).xxxy,(v6).xxxy,(v6).zzzw);r3.zw=nativeValue32.zw;
vec4 nativeValue33=texture(C_t0_s1,((r3).zwzz).xy).zwxy;r3.zw=nativeValue33.zw;
vec4 nativeValue34=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xbf000000u,0xbf000000u)));r3.zw=nativeValue34.zw;
vec4 nativeValue35=fma((r3).zzzw,(v12).yyyy,(v0).xxxy);r3.zw=nativeValue35.zw;
vec4 nativeValue36=fma((r3).zzzw,(v5).xxxy,(v5).zzzw);r3.zw=nativeValue36.zw;
vec4 nativeValue37=texture(C_t1_s1,((r3).zwzz).xy).xyzw;r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceSat(fma((r4).xyzx,(v9).zzzz,(v9).wwww));r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r4).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r4).xyzx)*((v7).xyzx);r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r4).xyzx)*((v1).wwww);r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceMax((r5).yyyy,(r5).xxxx);r3.z=nativeValue48.z;
vec4 nativeValue49=sourceMax((r5).zzzz,(r3).zzzz);r3.z=nativeValue49.z;
vec4 nativeValue50=sourceMax((r3).zzzz,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.z=nativeValue50.z;
vec4 nativeValue51=log2((r3).zzzz);r3.z=nativeValue51.z;
vec4 nativeValue52=floor((r3).zzzz);r3.z=nativeValue52.z;
vec4 nativeValue53=((r3).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.z=nativeValue54.z;
vec4 nativeValue55=exp2((r5).zzzz);r3.w=nativeValue55.w;
vec4 nativeValue56=((r3).wwww)*((C_cb3[6]).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=floor((r7).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)/((r3).wwww);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue63.xy;
vec4 nativeValue64=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue65.z;
vec4 nativeValue66=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue66.xy;
vec4 nativeValue67=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue67.w;
vec4 nativeValue68=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=(C_cb8[4]).zwzz;r5.xy=nativeValue70.xy;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue71.z;
vec4 nativeValue72=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=textureLod(C_t16_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=textureLod(C_t17_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=textureLod(C_t18_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue76.w;
vec4 nativeValue77=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.z=nativeValue78.z;
if(floatBitsToUint((r3).zzzz).x!=0u){
vec4 nativeValue79=textureLod(C_t16_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=textureLod(C_t17_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=textureLod(C_t18_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue87.xyzw;
}
vec4 nativeValue88=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue88.w;
vec4 nativeValue89=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue89.x;
vec4 nativeValue90=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue90.y;
vec4 nativeValue91=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue91.z;
vec4 nativeValue92=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue93.w;
vec4 nativeValue94=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue94.w;
vec4 nativeValue95=log2((r1).wwww);r1.w=nativeValue95.w;
vec4 nativeValue96=((r1).wwww)*((C_cb0[119]).xxxx);r1.w=nativeValue96.w;
vec4 nativeValue97=exp2((r1).wwww);r1.w=nativeValue97.w;
vec4 nativeValue98=textureLod(C_t19_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue98.x;
vec4 nativeValue99=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue99.x;
vec4 nativeValue100=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue100.w;
vec4 nativeValue101=sourceSat(vec4(dot(((C_cb0[117]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue101.x;
vec4 nativeValue102=((r1).wwww)*((C_cb0[116]).xxyz);r1.yzw=nativeValue102.yzw;
vec4 nativeValue103=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue103.yzw;
vec4 nativeValue104=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue104.xyz;
vec4 nativeValue105=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r5).xyzx);r1.xyz=nativeValue105.xyz;
vec4 nativeValue106=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue107.w;
vec4 nativeValue108=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue108.xyz;
vec4 nativeValue109=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue109.w;
vec4 nativeValue110=sqrt((r1).wwww);r1.w=nativeValue110.w;
vec4 nativeValue111=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue111.x;
vec4 nativeValue112=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue112.x;
vec4 nativeValue113=sqrt((r2).xxxx);r0.z=nativeValue113.z;
vec4 nativeValue114=textureLod(C_t21_s6,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue114.z;
vec4 nativeValue115=textureLod(C_t20_s6,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=sourceSat(fma((r1).wwww,(C_cb0[123]).xxxx,(C_cb0[123]).yyyy));r0.z=nativeValue118.z;
vec4 nativeValue119=texture(C_t11_s5,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue119.xyzw;
vec4 nativeValue120=texture(C_t13_s5,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=((r4).xyzw)+(-((r5).xyzw));r4.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=fma((r0).zzzz,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r4).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r4).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue124.xyz;
vec4 nativeValue125=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue127.xyz;
vec4 nativeValue128=(-((r3).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue128.x;
vec4 nativeValue129=((r0).wwww)*((r1).xxxx);r1.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=(-((r3).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue130.x;
vec4 nativeValue131=((r0).wwww)*((r2).xxxx);r2.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r0).xyzx)*((r1).wwww);o0.xyz=nativeValue132.xyz;
vec4 nativeValue133=((r0).xyzx)*((r2).xyzx);o1.xyz=nativeValue133.xyz;
vec4 nativeValue134=(r1).wwww;o0.w=nativeValue134.w;
vec4 nativeValue135=(r2).wwww;o1.w=nativeValue135.w;
vec4 nativeValue136=(r1).xyzw;o2.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=(r2).xyzw;o3.xyzw=nativeValue137.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD14;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD9;
in vec4 Native_TEXCOORD11;
in vec4 Native_TEXCOORD12;
in vec4 Native_TEXCOORD13;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD14).w;v2.xyz=(Native_TEXCOORD2).xyz;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v11.xyzw=(Native_TEXCOORD11).xyzw;v12.xyzw=(Native_TEXCOORD12).xyzw;v13.xyzw=(Native_TEXCOORD13).xyzw;v14.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
