#version 430
uniform vec4 C_cb0[135];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[6];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v6).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((v2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.x=nativeValue9.x;
vec4 nativeValue10=roundEven((v3).wwww);r4.y=nativeValue10.y;
vec4 nativeValue11=fma((v0).xxxy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r4.zw=nativeValue11.zw;
vec4 nativeValue12=fma((r4).xyxx,(r4).zwzz,(v0).xyxx);r4.xy=nativeValue12.xy;
vec4 nativeValue13=((v4).yyyy)*((C_cb0[134]).xxxx);r2.w=nativeValue13.w;
vec4 nativeValue14=floor((r2).wwww);r2.w=nativeValue14.w;
vec4 nativeValue15=((r2).wwww)*((C_cb0[131]).xxxy);r4.zw=nativeValue15.zw;
vec4 nativeValue16=fma((r4).xyxx,(C_cb0[130]).xyxx,(r4).zwzz);r4.xy=nativeValue16.xy;
vec4 nativeValue17=texture(C_t2_s1,((r4).xyxx).xy).yzwx;r2.w=nativeValue17.w;
vec4 nativeValue18=log2((r2).wwww);r2.w=nativeValue18.w;
vec4 nativeValue19=((r2).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r2.w=nativeValue19.w;
vec4 nativeValue20=exp2((r2).wwww);r2.w=nativeValue20.w;
vec4 nativeValue21=sourceSat(((r2).wwww)*((v5).zzzz));r2.w=nativeValue21.w;
vec4 nativeValue22=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue22.w;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue23.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue24=texture(C_t10_s2,((r0).xyxx).xy).xywz;r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r4).xyxx)+(-((v0).wwww));r4.xy=nativeValue25.xy;
vec4 nativeValue26=sourceSat(((r4).xyxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u))));r4.xy=nativeValue26.xy;
vec4 nativeValue27=(-((r4).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue27.xy;
vec4 nativeValue28=((r4).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.w=nativeValue28.w;
vec4 nativeValue29=fma((C_cb2[5]).xxxx,(r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue29.w;
vec4 nativeValue30=(-((r4).yyyy))+((r4).xxxx);r4.x=nativeValue30.x;
vec4 nativeValue31=fma((r3).wwww,(r4).xxxx,(r4).yyyy);r3.w=nativeValue31.w;
vec4 nativeValue32=texture(C_t0_s1,((v0).xyxx).xy).xzyw;r4.xz=nativeValue32.xz;
vec4 nativeValue33=((r4).xxzx)+(-((v3).xxyx));r4.xz=nativeValue33.xz;
vec4 nativeValue34=fma((r4).xxzx,(v4).zzzz,(v0).xxyx);r4.xz=nativeValue34.xz;
vec4 nativeValue35=texture(C_t1_s1,((r4).xzxx).xy).xwyz;r4.xzw=nativeValue35.xzw;
vec4 nativeValue36=sourceSat(fma((r4).xxzw,uintBitsToFloat(uvec4(0x3e19999au,0x00000000u,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3f59999au,0x00000000u,0x3f59999au,0x3f59999au))));r4.xzw=nativeValue36.xzw;
vec4 nativeValue37=((r4).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r4.xzw=nativeValue37.xzw;
vec4 nativeValue38=((r4).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r4.xzw=nativeValue38.xzw;
vec4 nativeValue39=sourceMax((r4).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xzw=nativeValue39.xzw;
vec4 nativeValue40=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue43.xyz;
vec4 nativeValue44=sourceMax((r5).yyyy,(r5).xxxx);r5.x=nativeValue44.x;
vec4 nativeValue45=sourceMax((r5).zzzz,(r5).xxxx);r5.x=nativeValue45.x;
vec4 nativeValue46=sourceMax((r5).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r5.x=nativeValue46.x;
vec4 nativeValue47=log2((r5).xxxx);r5.x=nativeValue47.x;
vec4 nativeValue48=floor((r5).xxxx);r5.x=nativeValue48.x;
vec4 nativeValue49=((r5).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue49.z;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r5.w=nativeValue50.w;
vec4 nativeValue51=exp2((r5).zzzz);r6.x=nativeValue51.x;
vec4 nativeValue52=((r6).xxxx)*((C_cb3[6]).xxyz);r6.yzw=nativeValue52.yzw;
vec4 nativeValue53=((C_cb3[0]).xyzx)/((r6).yzwy);r7.xyz=nativeValue53.xyz;
vec4 nativeValue54=floor((r7).xyzx);r7.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma(-((r7).xyzx),(r6).yzwy,(r2).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r2).xyzx)/((r6).xxxx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue59.xy;
vec4 nativeValue60=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue61.z;
vec4 nativeValue62=((r2).xyxx)*((C_cb3[2]).xyxx);r6.xy=nativeValue62.xy;
vec4 nativeValue63=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r6.w=nativeValue63.w;
vec4 nativeValue64=((r6).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=(C_cb8[4]).zwzz;r5.xy=nativeValue66.xy;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue67.z;
vec4 nativeValue68=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=textureLod(C_t16_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=textureLod(C_t17_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=textureLod(C_t18_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue72.w;
vec4 nativeValue73=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue73.w;
vec4 nativeValue74=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r5.w=nativeValue74.w;
if(floatBitsToUint((r5).wwww).x!=0u){
vec4 nativeValue75=textureLod(C_t16_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=textureLod(C_t17_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=textureLod(C_t18_s4,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue83.xyzw;
}
vec4 nativeValue84=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue84.w;
vec4 nativeValue85=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue85.x;
vec4 nativeValue86=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue86.y;
vec4 nativeValue87=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue87.z;
vec4 nativeValue88=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r5.w=nativeValue89.w;
vec4 nativeValue90=inversesqrt((r5).wwww);r5.w=nativeValue90.w;
vec4 nativeValue91=((r5).wwww)*((r6).xyzx);r9.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r5.w=nativeValue92.w;
vec4 nativeValue93=inversesqrt((r5).wwww);r5.w=nativeValue93.w;
vec4 nativeValue94=((r5).wwww)*((r7).xyzx);r10.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r5.w=nativeValue95.w;
vec4 nativeValue96=inversesqrt((r5).wwww);r5.w=nativeValue96.w;
vec4 nativeValue97=((r5).wwww)*((r8).xyzx);r11.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f170a3du,0x3f170a3du,0x3f170a3du,0x00000000u)));r10.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3de147aeu,0x3de147aeu,0x3de147aeu,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.w=nativeValue101.w;
vec4 nativeValue102=inversesqrt((r5).wwww);r5.w=nativeValue102.w;
vec4 nativeValue103=((r5).wwww)*((r9).xyzx);r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r9.w=nativeValue104.w;
vec4 nativeValue105=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r10.x=nativeValue105.x;
vec4 nativeValue106=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r10.y=nativeValue106.y;
vec4 nativeValue107=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r10.z=nativeValue107.z;
vec4 nativeValue108=sourceMax((r10).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue108.xyz;
vec4 nativeValue109=sourceSat(vec4(dot(((r9).xyzx).xyz,(-((r3).xyzx)).xyz)));r5.w=nativeValue109.w;
vec4 nativeValue110=((r1).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r9.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r6.x=nativeValue111.x;
vec4 nativeValue112=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r6.y=nativeValue112.y;
vec4 nativeValue113=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r6.z=nativeValue113.z;
vec4 nativeValue114=sourceMax((r6).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=((r6).xyzx)*((C_cb13[4]).xxxx);r6.xyz=nativeValue115.xyz;
vec4 nativeValue116=log2((r5).wwww);r1.w=nativeValue116.w;
vec4 nativeValue117=((r1).wwww)*((C_cb13[4]).yyyy);r1.w=nativeValue117.w;
vec4 nativeValue118=exp2((r1).wwww);r1.w=nativeValue118.w;
vec4 nativeValue119=fma((r1).wwww,(r10).xyzx,(r6).xyzx);r6.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r6).xyzx,(C_cb0[97]).xxxx,(r5).xyzx);r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue121.w;
vec4 nativeValue122=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue122.w;
vec4 nativeValue123=log2((r1).wwww);r1.w=nativeValue123.w;
vec4 nativeValue124=((r1).wwww)*((C_cb0[124]).xxxx);r1.w=nativeValue124.w;
vec4 nativeValue125=exp2((r1).wwww);r1.w=nativeValue125.w;
vec4 nativeValue126=textureLod(C_t19_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue126.x;
vec4 nativeValue127=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue127.x;
vec4 nativeValue128=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue128.w;
vec4 nativeValue129=sourceSat(vec4(dot(((C_cb0[122]).xyzx).xyz,((r1).xyzx).xyz)));r2.x=nativeValue129.x;
vec4 nativeValue130=sourceMin(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(C_cb0[97]).xxxx);r2.y=nativeValue130.y;
vec4 nativeValue131=sourceSat(((r2).yyyy)+((r2).xxxx));r2.x=nativeValue131.x;
vec4 nativeValue132=sourceSat(vec4(dot(((C_cb0[122]).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue132.x;
vec4 nativeValue133=sourceSat(vec4(dot(((C_cb0[122]).xyzx).xyz,(-((r3).xyzx)).xyz)));r1.y=nativeValue133.y;
vec4 nativeValue134=log2((r1).yyyy);r1.y=nativeValue134.y;
vec4 nativeValue135=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue135.y;
vec4 nativeValue136=exp2((r1).yyyy);r1.y=nativeValue136.y;
vec4 nativeValue137=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue137.x;
vec4 nativeValue138=((r1).xxxx)*((C_cb0[97]).xxxx);r1.x=nativeValue138.x;
vec4 nativeValue139=((r1).wwww)*((C_cb0[121]).xxyz);r1.yzw=nativeValue139.yzw;
vec4 nativeValue140=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue140.yzw;
vec4 nativeValue141=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.yzw=nativeValue141.yzw;
vec4 nativeValue142=((r2).xxxx)*((r1).yzwy);r2.xyz=nativeValue142.xyz;
vec4 nativeValue143=fma((r1).yzwy,(r1).xxxx,(r2).xyzx);r1.xyz=nativeValue143.xyz;
vec4 nativeValue144=((r1).xyzx)+((r5).xyzx);r1.xyz=nativeValue144.xyz;
vec4 nativeValue145=((r1).xyzx)*((r4).xzwx);r1.xyz=nativeValue145.xyz;
vec4 nativeValue146=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue146.w;
vec4 nativeValue147=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue147.xyz;
vec4 nativeValue148=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue148.w;
vec4 nativeValue149=sqrt((r1).wwww);r1.w=nativeValue149.w;
vec4 nativeValue150=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue150.x;
vec4 nativeValue151=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue151.x;
vec4 nativeValue152=sqrt((r2).xxxx);r0.z=nativeValue152.z;
vec4 nativeValue153=textureLod(C_t21_s6,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue153.z;
vec4 nativeValue154=textureLod(C_t20_s6,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=sourceSat(fma((r1).wwww,(C_cb0[128]).xxxx,(C_cb0[128]).yyyy));r0.z=nativeValue157.z;
vec4 nativeValue158=texture(C_t11_s5,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=texture(C_t13_s5,((r0).xyxx).xy).xyzw;r6.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=((r5).xyzw)+(-((r6).xyzw));r5.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=fma((r0).zzzz,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue161.xyzw;
vec4 nativeValue162=((r5).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue162.xyz;
vec4 nativeValue163=fma((r5).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue163.xyz;
vec4 nativeValue164=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue164.xyz;
vec4 nativeValue165=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue165.xyz;
vec4 nativeValue166=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue166.xyz;
vec4 nativeValue167=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue167.x;
vec4 nativeValue168=((r0).wwww)*((r1).xxxx);r1.xyzw=nativeValue168.xyzw;
vec4 nativeValue169=(-((r4).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue169.x;
vec4 nativeValue170=((r0).wwww)*((r2).xxxx);r2.xyzw=nativeValue170.xyzw;
vec4 nativeValue171=((r0).xyzx)*((r1).wwww);o0.xyz=nativeValue171.xyz;
vec4 nativeValue172=((r0).xyzx)*((r2).xyzx);o1.xyz=nativeValue172.xyz;
vec4 nativeValue173=(r1).wwww;o0.w=nativeValue173.w;
vec4 nativeValue174=(r2).wwww;o1.w=nativeValue174.w;
vec4 nativeValue175=(r1).xyzw;o2.xyzw=nativeValue175.xyzw;
vec4 nativeValue176=(r2).xyzw;o3.xyzw=nativeValue176.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xyz=(Native_TEXCOORD5).xyz;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
