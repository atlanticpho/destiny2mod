#version 430
uniform vec4 C_cb0[134];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[6];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s1;
uniform sampler2D C_t10_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v10).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((v2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=fma((v0).xyxx,(v5).xyxx,(v5).zwzz);r4.xy=nativeValue9.xy;
vec4 nativeValue10=texture(C_t0_s1,((r4).xyxx).xy).xyzw;r4.xy=nativeValue10.xy;
vec4 nativeValue11=((r4).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue11.xy;
vec4 nativeValue12=fma((r4).xyxx,(v9).xxxx,(v0).xyxx);r4.xy=nativeValue12.xy;
vec4 nativeValue13=fma((r4).xxxy,(C_cb0[10]).xxxy,(C_cb0[10]).zzzw);r4.zw=nativeValue13.zw;
vec4 nativeValue14=texture(C_t1_s1,((r4).zwzz).xy).yzwx;r2.w=nativeValue14.w;
vec4 nativeValue15=sourceSat(fma((r2).wwww,(v7).xxxx,(v7).yyyy));r2.w=nativeValue15.w;
vec4 nativeValue16=fma((r4).xyxx,(C_cb0[9]).xyxx,(C_cb0[9]).zwzz);r4.xy=nativeValue16.xy;
vec4 nativeValue17=texture(C_t2_s1,((r4).xyxx).xy).yzwx;r3.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(fma((r3).wwww,(v6).zzzz,(v6).wwww));r3.w=nativeValue18.w;
vec4 nativeValue19=((r2).wwww)*((r3).wwww);r2.w=nativeValue19.w;
vec4 nativeValue20=sourceSat(((r2).wwww)*((v1).wwww));r2.w=nativeValue20.w;
vec4 nativeValue21=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue21.w;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue22.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue23=texture(C_t10_s2,((r0).xyxx).xy).xywz;r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).xyxx)+(-((v0).wwww));r4.xy=nativeValue24.xy;
vec4 nativeValue25=sourceSat(((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f2aaaabu,0x3f2aaaabu,0x00000000u,0x00000000u))));r4.xy=nativeValue25.xy;
vec4 nativeValue26=(-((r4).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue26.xy;
vec4 nativeValue27=((r4).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.w=nativeValue27.w;
vec4 nativeValue28=fma((C_cb2[5]).xxxx,(r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue28.w;
vec4 nativeValue29=(-((r4).yyyy))+((r4).xxxx);r4.x=nativeValue29.x;
vec4 nativeValue30=fma((r3).wwww,(r4).xxxx,(r4).yyyy);r3.w=nativeValue30.w;
vec4 nativeValue31=((r2).xxyz)+(-((C_cb3[0]).xxyz));r4.xzw=nativeValue31.xzw;
vec4 nativeValue32=(abs((r4).xxzw))/((C_cb3[6]).xxyz);r4.xzw=nativeValue32.xzw;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r4).xxzw)/((r5).xxyz);r4.xzw=nativeValue34.xzw;
vec4 nativeValue35=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue35.x;
vec4 nativeValue36=sourceMax((r4).wwww,(r4).xxxx);r4.x=nativeValue36.x;
vec4 nativeValue37=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue37.x;
vec4 nativeValue38=log2((r4).xxxx);r4.x=nativeValue38.x;
vec4 nativeValue39=floor((r4).xxxx);r4.x=nativeValue39.x;
vec4 nativeValue40=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue40.z;
vec4 nativeValue41=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.x=nativeValue41.x;
vec4 nativeValue42=exp2((r5).zzzz);r4.z=nativeValue42.z;
vec4 nativeValue43=((r4).zzzz)*((C_cb3[6]).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=floor((r7).xyzx);r7.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r2).xyzx)/((r4).zzzz);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue50.xy;
vec4 nativeValue51=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue52.z;
vec4 nativeValue53=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue54.w;
vec4 nativeValue55=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=(C_cb8[4]).zwzz;r5.xy=nativeValue57.xy;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue58.z;
vec4 nativeValue59=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).xxxx),uvec4(0u)));r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=textureLod(C_t16_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=textureLod(C_t17_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=textureLod(C_t18_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue63.w;
vec4 nativeValue64=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue64.w;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.x=nativeValue65.x;
if(floatBitsToUint((r4).xxxx).x!=0u){
vec4 nativeValue66=textureLod(C_t16_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=textureLod(C_t17_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=textureLod(C_t18_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue74.xyzw;
}
vec4 nativeValue75=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue75.w;
vec4 nativeValue76=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue76.x;
vec4 nativeValue77=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue77.y;
vec4 nativeValue78=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue78.z;
vec4 nativeValue79=sourceMax((r5).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xzw=nativeValue79.xzw;
vec4 nativeValue80=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r5.x=nativeValue80.x;
vec4 nativeValue81=inversesqrt((r5).xxxx);r5.x=nativeValue81.x;
vec4 nativeValue82=((r5).xxxx)*((r6).xyzx);r5.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r5.w=nativeValue83.w;
vec4 nativeValue84=inversesqrt((r5).wwww);r5.w=nativeValue84.w;
vec4 nativeValue85=((r5).wwww)*((r7).xyzx);r9.xyz=nativeValue85.xyz;
vec4 nativeValue86=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r5.w=nativeValue86.w;
vec4 nativeValue87=inversesqrt((r5).wwww);r5.w=nativeValue87.w;
vec4 nativeValue88=((r5).wwww)*((r8).xyzx);r10.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f170a3du,0x3f170a3du,0x3f170a3du,0x00000000u)));r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r5).xyzx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)),(r9).xyzx);r5.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3de147aeu,0x3de147aeu,0x3de147aeu,0x00000000u)),(r5).xyzx);r5.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r5.w=nativeValue92.w;
vec4 nativeValue93=inversesqrt((r5).wwww);r5.w=nativeValue93.w;
vec4 nativeValue94=((r5).wwww)*((r5).xyzx);r5.xyz=nativeValue94.xyz;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r5.w=nativeValue95.w;
vec4 nativeValue96=vec4(dot(((r6).xyzw).xyzw,((r5).xyzw).xyzw));r9.x=nativeValue96.x;
vec4 nativeValue97=vec4(dot(((r7).xyzw).xyzw,((r5).xyzw).xyzw));r9.y=nativeValue97.y;
vec4 nativeValue98=vec4(dot(((r8).xyzw).xyzw,((r5).xyzw).xyzw));r9.z=nativeValue98.z;
vec4 nativeValue99=sourceMax((r9).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=sourceSat(vec4(dot(((r5).xyzx).xyz,(-((r3).xyzx)).xyz)));r5.x=nativeValue100.x;
vec4 nativeValue101=((r1).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r10.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=vec4(dot(((r6).xyzw).xyzw,((r10).xyzw).xyzw));r6.x=nativeValue102.x;
vec4 nativeValue103=vec4(dot(((r7).xyzw).xyzw,((r10).xyzw).xyzw));r6.y=nativeValue103.y;
vec4 nativeValue104=vec4(dot(((r8).xyzw).xyzw,((r10).xyzw).xyzw));r6.z=nativeValue104.z;
vec4 nativeValue105=sourceMax((r6).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.yzw=nativeValue105.yzw;
vec4 nativeValue106=((r5).yyzw)*((C_cb13[4]).xxxx);r5.yzw=nativeValue106.yzw;
vec4 nativeValue107=log2((r5).xxxx);r1.w=nativeValue107.w;
vec4 nativeValue108=((r1).wwww)*((C_cb13[4]).yyyy);r1.w=nativeValue108.w;
vec4 nativeValue109=exp2((r1).wwww);r1.w=nativeValue109.w;
vec4 nativeValue110=fma((r1).wwww,(r9).xyzx,(r5).yzwy);r5.xyz=nativeValue110.xyz;
vec4 nativeValue111=fma((r5).xxyz,(C_cb0[97]).xxxx,(r4).xxzw);r4.xzw=nativeValue111.xzw;
vec4 nativeValue112=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue112.w;
vec4 nativeValue113=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue113.w;
vec4 nativeValue114=log2((r1).wwww);r1.w=nativeValue114.w;
vec4 nativeValue115=((r1).wwww)*((C_cb0[129]).xxxx);r1.w=nativeValue115.w;
vec4 nativeValue116=exp2((r1).wwww);r1.w=nativeValue116.w;
vec4 nativeValue117=textureLod(C_t19_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue117.x;
vec4 nativeValue118=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue118.x;
vec4 nativeValue119=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue119.w;
vec4 nativeValue120=sourceSat(vec4(dot(((C_cb0[127]).xyzx).xyz,((r1).xyzx).xyz)));r2.x=nativeValue120.x;
vec4 nativeValue121=sourceMin(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(C_cb0[97]).xxxx);r2.y=nativeValue121.y;
vec4 nativeValue122=sourceSat(((r2).yyyy)+((r2).xxxx));r2.x=nativeValue122.x;
vec4 nativeValue123=sourceSat(vec4(dot(((C_cb0[127]).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue123.x;
vec4 nativeValue124=sourceSat(vec4(dot(((C_cb0[127]).xyzx).xyz,(-((r3).xyzx)).xyz)));r1.y=nativeValue124.y;
vec4 nativeValue125=log2((r1).yyyy);r1.y=nativeValue125.y;
vec4 nativeValue126=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue126.y;
vec4 nativeValue127=exp2((r1).yyyy);r1.y=nativeValue127.y;
vec4 nativeValue128=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue128.x;
vec4 nativeValue129=((r1).xxxx)*((C_cb0[97]).xxxx);r1.x=nativeValue129.x;
vec4 nativeValue130=((r1).wwww)*((C_cb0[126]).xxyz);r1.yzw=nativeValue130.yzw;
vec4 nativeValue131=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue131.yzw;
vec4 nativeValue132=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.yzw=nativeValue132.yzw;
vec4 nativeValue133=((r2).xxxx)*((r1).yzwy);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r1).yzwy,(r1).xxxx,(r2).xyzx);r1.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r1).xyzx)+((r4).xzwx);r1.xyz=nativeValue135.xyz;
vec4 nativeValue136=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue136.w;
vec4 nativeValue137=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue138.w;
vec4 nativeValue139=sqrt((r1).wwww);r1.w=nativeValue139.w;
vec4 nativeValue140=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue140.x;
vec4 nativeValue141=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue141.x;
vec4 nativeValue142=sqrt((r2).xxxx);r0.z=nativeValue142.z;
vec4 nativeValue143=textureLod(C_t21_s6,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue143.z;
vec4 nativeValue144=textureLod(C_t20_s6,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=sourceSat(fma((r1).wwww,(C_cb0[133]).xxxx,(C_cb0[133]).yyyy));r0.z=nativeValue147.z;
vec4 nativeValue148=texture(C_t11_s5,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=texture(C_t13_s5,((r0).xyxx).xy).xyzw;r6.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=((r5).xyzw)+(-((r6).xyzw));r5.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=fma((r0).zzzz,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=((r5).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r5).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue153.xyz;
vec4 nativeValue154=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue154.xyz;
vec4 nativeValue155=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue155.xyz;
vec4 nativeValue156=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue156.xyz;
vec4 nativeValue157=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue157.x;
vec4 nativeValue158=((r0).wwww)*((r1).xxxx);r1.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=(-((r4).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue159.x;
vec4 nativeValue160=((r0).wwww)*((r2).xxxx);r2.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=((r0).xyzx)*((r1).wwww);o0.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r0).xyzx)*((r2).xyzx);o1.xyz=nativeValue162.xyz;
vec4 nativeValue163=(r1).wwww;o0.w=nativeValue163.w;
vec4 nativeValue164=(r2).wwww;o1.w=nativeValue164.w;
vec4 nativeValue165=(r1).xyzw;o2.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=(r2).xyzw;o3.xyzw=nativeValue166.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD10;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD5;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
in vec4 Native_TEXCOORD9;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD10).w;v2.xyz=(Native_TEXCOORD2).xyz;v5.xyzw=(Native_TEXCOORD5).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v9.xyzw=(Native_TEXCOORD9).xyzw;v10.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
