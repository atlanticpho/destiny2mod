#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[6];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s6;
uniform sampler2D C_t0_s6;
uniform sampler2D C_t1_s6;
uniform sampler2D C_t10_s1;
uniform sampler3D C_t16_s3;
uniform sampler3D C_t17_s3;
uniform sampler3D C_t18_s3;
uniform sampler3D C_t19_s2;
uniform sampler3D C_t21_s5;
uniform sampler2D C_t20_s5;
uniform sampler2D C_t11_s4;
uniform sampler2D C_t13_s4;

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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=texture(C_t2_s6,((v0).xyxx).xy).xyzw;r3.xy=nativeValue6.xy;
vec4 nativeValue7=fma((r3).xyxx,(v4).xxxx,(v0).xyxx);r3.xy=nativeValue7.xy;
vec4 nativeValue8=fma((v4).xxxx,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r3).xyxx);r3.xy=nativeValue8.xy;
vec4 nativeValue9=texture(C_t0_s6,((r3).xyxx).xy).xyzw;r3.xyz=nativeValue9.xyz;
vec4 nativeValue10=((v4).zzzz)*((C_cb0[123]).xxxx);r2.w=nativeValue10.w;
vec4 nativeValue11=floor((r2).wwww);r2.w=nativeValue11.w;
vec4 nativeValue12=((r2).wwww)*((C_cb0[120]).xyxx);r4.xy=nativeValue12.xy;
vec4 nativeValue13=fma((v0).xyxx,(C_cb0[119]).xyxx,(r4).xyxx);r4.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t1_s6,((r4).xyxx).xy).yzwx;r2.w=nativeValue14.w;
vec4 nativeValue15=log2((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue16.w;
vec4 nativeValue17=exp2((r2).wwww);r2.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(((r2).wwww)*((v1).wwww));r2.w=nativeValue18.w;
vec4 nativeValue19=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue20.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue21=texture(C_t10_s1,((r0).xyxx).xy).xywz;r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=sourceSat(((r4).xyxx)+(-((v0).wwww)));r4.xy=nativeValue22.xy;
vec4 nativeValue23=(-((r4).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue23.xy;
vec4 nativeValue24=((r4).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.w=nativeValue24.w;
vec4 nativeValue25=fma((C_cb2[5]).xxxx,(r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue25.w;
vec4 nativeValue26=(-((r4).yyyy))+((r4).xxxx);r4.x=nativeValue26.x;
vec4 nativeValue27=fma((r3).wwww,(r4).xxxx,(r4).yyyy);r3.w=nativeValue27.w;
vec4 nativeValue28=((r3).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r3.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r3.xyz=nativeValue29.xyz;
vec4 nativeValue30=sourceMax((r3).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xyz=nativeValue30.xyz;
vec4 nativeValue31=log2((r3).xyzx);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f2aaaabu,0x3f2aaaabu,0x3f2aaaabu,0x00000000u)));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=exp2((r3).xyzx);r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r3).xyzx)*((v3).xyzx);r3.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r2).xxyz)+(-((C_cb3[0]).xxyz));r4.xzw=nativeValue35.xzw;
vec4 nativeValue36=(abs((r4).xxzw))/((C_cb3[6]).xxyz);r4.xzw=nativeValue36.xzw;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r4).xxzw)/((r5).xxyz);r4.xzw=nativeValue38.xzw;
vec4 nativeValue39=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue39.x;
vec4 nativeValue40=sourceMax((r4).wwww,(r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue41.x;
vec4 nativeValue42=log2((r4).xxxx);r4.x=nativeValue42.x;
vec4 nativeValue43=floor((r4).xxxx);r4.x=nativeValue43.x;
vec4 nativeValue44=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.x=nativeValue45.x;
vec4 nativeValue46=exp2((r5).zzzz);r4.z=nativeValue46.z;
vec4 nativeValue47=((r4).zzzz)*((C_cb3[6]).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=floor((r7).xyzx);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).xyzx)/((r4).zzzz);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue54.xy;
vec4 nativeValue55=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue56.z;
vec4 nativeValue57=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue57.xy;
vec4 nativeValue58=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue58.w;
vec4 nativeValue59=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=(C_cb8[4]).zwzz;r5.xy=nativeValue61.xy;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue62.z;
vec4 nativeValue63=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u)));r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.x=nativeValue69.x;
if(floatBitsToUint((r4).xxxx).x!=0u){
vec4 nativeValue70=textureLod(C_t16_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=textureLod(C_t17_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=textureLod(C_t18_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue78.xyzw;
}
vec4 nativeValue79=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue79.w;
vec4 nativeValue80=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue80.x;
vec4 nativeValue81=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue81.y;
vec4 nativeValue82=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue82.z;
vec4 nativeValue83=sourceMax((r5).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xzw=nativeValue83.xzw;
vec4 nativeValue84=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue84.w;
vec4 nativeValue85=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue85.w;
vec4 nativeValue86=log2((r1).wwww);r1.w=nativeValue86.w;
vec4 nativeValue87=((r1).wwww)*((C_cb0[114]).xxxx);r1.w=nativeValue87.w;
vec4 nativeValue88=exp2((r1).wwww);r1.w=nativeValue88.w;
vec4 nativeValue89=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue89.x;
vec4 nativeValue90=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue90.x;
vec4 nativeValue91=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue91.w;
vec4 nativeValue92=sourceSat(vec4(dot(((C_cb0[112]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue92.x;
vec4 nativeValue93=((r1).wwww)*((C_cb0[111]).xxyz);r1.yzw=nativeValue93.yzw;
vec4 nativeValue94=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue94.yzw;
vec4 nativeValue95=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).xzwx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=((r1).xyzx)*((r3).xyzx);r1.xyz=nativeValue97.xyz;
vec4 nativeValue98=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue98.w;
vec4 nativeValue99=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue100.w;
vec4 nativeValue101=sqrt((r1).wwww);r1.w=nativeValue101.w;
vec4 nativeValue102=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue102.x;
vec4 nativeValue103=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue103.x;
vec4 nativeValue104=sqrt((r2).xxxx);r0.z=nativeValue104.z;
vec4 nativeValue105=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue105.z;
vec4 nativeValue106=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue108.xyzw;
vec4 nativeValue109=sourceSat(fma((r1).wwww,(C_cb0[118]).xxxx,(C_cb0[118]).yyyy));r0.z=nativeValue109.z;
vec4 nativeValue110=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r6.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=((r5).xyzw)+(-((r6).xyzw));r5.xyzw=nativeValue112.xyzw;
vec4 nativeValue113=fma((r0).zzzz,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue113.xyzw;
vec4 nativeValue114=((r5).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r5).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue115.xyz;
vec4 nativeValue116=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue116.xyz;
vec4 nativeValue117=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue118.xyz;
vec4 nativeValue119=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue119.x;
vec4 nativeValue120=((r0).wwww)*((r1).xxxx);r1.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=(-((r4).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue121.x;
vec4 nativeValue122=((r0).wwww)*((r2).xxxx);r2.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=((r0).xyzx)*((r1).wwww);o0.xyz=nativeValue123.xyz;
vec4 nativeValue124=((r0).xyzx)*((r2).xyzx);o1.xyz=nativeValue124.xyz;
vec4 nativeValue125=(r1).wwww;o0.w=nativeValue125.w;
vec4 nativeValue126=(r2).wwww;o1.w=nativeValue126.w;
vec4 nativeValue127=(r1).xyzw;o2.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=(r2).xyzw;o3.xyzw=nativeValue128.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD5).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
