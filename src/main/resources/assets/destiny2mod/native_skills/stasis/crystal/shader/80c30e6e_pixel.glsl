#version 430
uniform vec4 C_cb0[136];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[15];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s5;
uniform sampler3D C_t16_s2;
uniform sampler3D C_t17_s2;
uniform sampler3D C_t18_s2;
uniform sampler3D C_t19_s1;
uniform sampler3D C_t21_s4;
uniform sampler2D C_t20_s4;
uniform sampler2D C_t11_s3;
uniform sampler2D C_t13_s3;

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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v5).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((v2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=((v4).xxxx)*((C_cb0[125]).xxxx);r2.w=nativeValue9.w;
vec4 nativeValue10=floor((r2).wwww);r2.w=nativeValue10.w;
vec4 nativeValue11=((r2).wwww)*((C_cb0[122]).xyxx);r4.xy=nativeValue11.xy;
vec4 nativeValue12=fma((v0).xyxx,(C_cb0[121]).xyxx,(r4).xyxx);r4.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t0_s5,((r4).xyxx).xy).xyzw;r4.xyz=nativeValue13.xyz;
vec4 nativeValue14=((v3).zzzz)*((C_cb0[130]).xxxx);r2.w=nativeValue14.w;
vec4 nativeValue15=floor((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)*((C_cb0[127]).xyxx);r5.xy=nativeValue16.xy;
vec4 nativeValue17=fma((v0).xyxx,(C_cb0[126]).xyxx,(r5).xyxx);r5.xy=nativeValue17.xy;
vec4 nativeValue18=texture(C_t0_s5,((r5).xyxx).xy).xyzw;r2.w=nativeValue18.w;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[131]).xxxx);r3.w=nativeValue19.w;
vec4 nativeValue20=log2((r2).wwww);r2.w=nativeValue20.w;
vec4 nativeValue21=((r2).wwww)*((r3).wwww);r2.w=nativeValue21.w;
vec4 nativeValue22=exp2((r2).wwww);r2.w=nativeValue22.w;
vec4 nativeValue23=sourceSat(((r2).wwww)*((C_cb0[135]).xxxx));r2.w=nativeValue23.w;
vec4 nativeValue24=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue25.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue26=((r4).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=(v4).zzzz;r5.x=nativeValue29.x;
vec4 nativeValue30=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r5.z=nativeValue30.z;
vec4 nativeValue31=((r4).xyzx)*((r5).xxzx);r4.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x3e072b02u,0x3e79b77cu,0x00000000u,0x00000000u));r5.xy=nativeValue32.xy;
vec4 nativeValue33=(v4).zzzz;r5.z=nativeValue33.z;
vec4 nativeValue34=((r4).xyzx)*((r5).xyzx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue35.xyz;
vec4 nativeValue36=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceMax((r5).yyyy,(r5).xxxx);r3.w=nativeValue39.w;
vec4 nativeValue40=sourceMax((r5).zzzz,(r3).wwww);r3.w=nativeValue40.w;
vec4 nativeValue41=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue41.w;
vec4 nativeValue42=log2((r3).wwww);r3.w=nativeValue42.w;
vec4 nativeValue43=floor((r3).wwww);r3.w=nativeValue43.w;
vec4 nativeValue44=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue45.w;
vec4 nativeValue46=exp2((r5).zzzz);r4.w=nativeValue46.w;
vec4 nativeValue47=((r4).wwww)*((C_cb3[6]).xyzx);r6.xyz=nativeValue47.xyz;
vec4 nativeValue48=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=floor((r7).xyzx);r7.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue54.xy;
vec4 nativeValue55=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue56.z;
vec4 nativeValue57=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue57.xy;
vec4 nativeValue58=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue58.w;
vec4 nativeValue59=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=(C_cb8[4]).zwzz;r5.xy=nativeValue61.xy;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue62.z;
vec4 nativeValue63=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue69.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue70=textureLod(C_t16_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=textureLod(C_t17_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=textureLod(C_t18_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue72.xyzw;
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
vec4 nativeValue83=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue84.w;
vec4 nativeValue85=inversesqrt((r3).wwww);r3.w=nativeValue85.w;
vec4 nativeValue86=((r3).wwww)*((r6).xyzx);r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r3.w=nativeValue87.w;
vec4 nativeValue88=inversesqrt((r3).wwww);r3.w=nativeValue88.w;
vec4 nativeValue89=((r3).wwww)*((r7).xyzx);r10.xyz=nativeValue89.xyz;
vec4 nativeValue90=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r3.w=nativeValue90.w;
vec4 nativeValue91=inversesqrt((r3).wwww);r3.w=nativeValue91.w;
vec4 nativeValue92=((r3).wwww)*((r8).xyzx);r11.xyz=nativeValue92.xyz;
vec4 nativeValue93=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f170a3du,0x3f170a3du,0x3f170a3du,0x00000000u)));r10.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3de147aeu,0x3de147aeu,0x3de147aeu,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r3.w=nativeValue96.w;
vec4 nativeValue97=inversesqrt((r3).wwww);r3.w=nativeValue97.w;
vec4 nativeValue98=((r3).wwww)*((r9).xyzx);r9.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r9.w=nativeValue99.w;
vec4 nativeValue100=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r10.x=nativeValue100.x;
vec4 nativeValue101=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r10.y=nativeValue101.y;
vec4 nativeValue102=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r10.z=nativeValue102.z;
vec4 nativeValue103=sourceMax((r10).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue103.xyz;
vec4 nativeValue104=sourceSat(vec4(dot(((r9).xyzx).xyz,(-((r3).xyzx)).xyz)));r3.w=nativeValue104.w;
vec4 nativeValue105=((r1).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r9.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r6.x=nativeValue106.x;
vec4 nativeValue107=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r6.y=nativeValue107.y;
vec4 nativeValue108=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r6.z=nativeValue108.z;
vec4 nativeValue109=sourceMax((r6).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r6).xyzx)*((C_cb13[4]).xxxx);r6.xyz=nativeValue110.xyz;
vec4 nativeValue111=log2((r3).wwww);r1.w=nativeValue111.w;
vec4 nativeValue112=((r1).wwww)*((C_cb13[4]).yyyy);r1.w=nativeValue112.w;
vec4 nativeValue113=exp2((r1).wwww);r1.w=nativeValue113.w;
vec4 nativeValue114=fma((r1).wwww,(r10).xyzx,(r6).xyzx);r6.xyz=nativeValue114.xyz;
vec4 nativeValue115=fma((r6).xyzx,(C_cb0[97]).xxxx,(r5).xyzx);r5.xyz=nativeValue115.xyz;
vec4 nativeValue116=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue116.w;
vec4 nativeValue117=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue117.w;
vec4 nativeValue118=log2((r1).wwww);r1.w=nativeValue118.w;
vec4 nativeValue119=((r1).wwww)*((C_cb0[116]).xxxx);r1.w=nativeValue119.w;
vec4 nativeValue120=exp2((r1).wwww);r1.w=nativeValue120.w;
vec4 nativeValue121=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue121.x;
vec4 nativeValue122=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue122.x;
vec4 nativeValue123=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue123.w;
vec4 nativeValue124=sourceSat(vec4(dot(((C_cb0[114]).xyzx).xyz,((r1).xyzx).xyz)));r2.x=nativeValue124.x;
vec4 nativeValue125=sourceMin(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(C_cb0[97]).xxxx);r2.y=nativeValue125.y;
vec4 nativeValue126=sourceSat(((r2).yyyy)+((r2).xxxx));r2.x=nativeValue126.x;
vec4 nativeValue127=sourceSat(vec4(dot(((C_cb0[114]).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue127.x;
vec4 nativeValue128=sourceSat(vec4(dot(((C_cb0[114]).xyzx).xyz,(-((r3).xyzx)).xyz)));r1.y=nativeValue128.y;
vec4 nativeValue129=log2((r1).yyyy);r1.y=nativeValue129.y;
vec4 nativeValue130=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue130.y;
vec4 nativeValue131=exp2((r1).yyyy);r1.y=nativeValue131.y;
vec4 nativeValue132=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue132.x;
vec4 nativeValue133=((r1).xxxx)*((C_cb0[97]).xxxx);r1.x=nativeValue133.x;
vec4 nativeValue134=((r1).wwww)*((C_cb0[113]).xxyz);r1.yzw=nativeValue134.yzw;
vec4 nativeValue135=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue135.yzw;
vec4 nativeValue136=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.yzw=nativeValue136.yzw;
vec4 nativeValue137=((r2).xxxx)*((r1).yzwy);r2.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r1).yzwy,(r1).xxxx,(r2).xyzx);r1.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r1).xyzx)+((r5).xyzx);r1.xyz=nativeValue139.xyz;
vec4 nativeValue140=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue140.xyz;
vec4 nativeValue141=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue141.w;
vec4 nativeValue142=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue142.xyz;
vec4 nativeValue143=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue143.w;
vec4 nativeValue144=sqrt((r1).wwww);r1.w=nativeValue144.w;
vec4 nativeValue145=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue145.x;
vec4 nativeValue146=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue146.x;
vec4 nativeValue147=sqrt((r2).xxxx);r0.z=nativeValue147.z;
vec4 nativeValue148=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue148.z;
vec4 nativeValue149=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue150.xyzw;
vec4 nativeValue151=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue151.xyzw;
vec4 nativeValue152=sourceSat(fma((r1).wwww,(C_cb0[120]).xxxx,(C_cb0[120]).yyyy));r0.z=nativeValue152.z;
vec4 nativeValue153=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue153.xyzw;
vec4 nativeValue154=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue154.xyzw;
vec4 nativeValue155=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue155.xyzw;
vec4 nativeValue156=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue156.xyzw;
vec4 nativeValue157=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue157.xyz;
vec4 nativeValue158=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue158.xyz;
vec4 nativeValue159=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue159.xyz;
vec4 nativeValue160=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue160.xyz;
vec4 nativeValue161=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue161.xyz;
vec4 nativeValue162=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue162.xyz;
vec4 nativeValue163=(r0).wwww;o0.w=nativeValue163.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
