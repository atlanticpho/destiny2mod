#version 430
uniform vec4 C_cb0[128];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[15];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v4).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((v2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=texture(C_t0_s1,((v0).xyxx).xy).yzwx;r2.w=nativeValue9.w;
vec4 nativeValue10=sourceSat(((r2).wwww)*((v3).yyyy));r2.w=nativeValue10.w;
vec4 nativeValue11=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue12.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue13=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue13.xyz;
vec4 nativeValue14=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue14.xyz;
vec4 nativeValue15=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue16.xyz;
vec4 nativeValue17=sourceMax((r4).yyyy,(r4).xxxx);r3.w=nativeValue17.w;
vec4 nativeValue18=sourceMax((r4).zzzz,(r3).wwww);r3.w=nativeValue18.w;
vec4 nativeValue19=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue19.w;
vec4 nativeValue20=log2((r3).wwww);r3.w=nativeValue20.w;
vec4 nativeValue21=floor((r3).wwww);r3.w=nativeValue21.w;
vec4 nativeValue22=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue22.z;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue23.w;
vec4 nativeValue24=exp2((r4).zzzz);r4.w=nativeValue24.w;
vec4 nativeValue25=((r4).wwww)*((C_cb3[6]).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=((C_cb3[0]).xyzx)/((r5).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=floor((r6).xyzx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma(-((r6).xyzx),(r5).xyzx,(r2).xyzx);r2.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue32.xy;
vec4 nativeValue33=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue34.z;
vec4 nativeValue35=((r2).xyxx)*((C_cb3[2]).xyxx);r4.xy=nativeValue35.xy;
vec4 nativeValue36=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r4.w=nativeValue36.w;
vec4 nativeValue37=((r4).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue38.xyz;
vec4 nativeValue39=(C_cb8[4]).zwzz;r4.xy=nativeValue39.xy;
vec4 nativeValue40=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue40.z;
vec4 nativeValue41=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue41.xyz;
vec4 nativeValue42=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue46.w;
vec4 nativeValue47=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue47.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue48=textureLod(C_t16_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=textureLod(C_t17_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=textureLod(C_t18_s3,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue56.xyzw;
}
vec4 nativeValue57=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue57.w;
vec4 nativeValue58=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue58.x;
vec4 nativeValue59=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue59.y;
vec4 nativeValue60=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue60.z;
vec4 nativeValue61=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r3.w=nativeValue62.w;
vec4 nativeValue63=inversesqrt((r3).wwww);r3.w=nativeValue63.w;
vec4 nativeValue64=((r3).wwww)*((r5).xyzx);r8.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue65.w;
vec4 nativeValue66=inversesqrt((r3).wwww);r3.w=nativeValue66.w;
vec4 nativeValue67=((r3).wwww)*((r6).xyzx);r9.xyz=nativeValue67.xyz;
vec4 nativeValue68=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r3.w=nativeValue68.w;
vec4 nativeValue69=inversesqrt((r3).wwww);r3.w=nativeValue69.w;
vec4 nativeValue70=((r3).wwww)*((r7).xyzx);r10.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3f170a3du,0x3f170a3du,0x3f170a3du,0x00000000u)));r9.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r8).xyzx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)),(r9).xyzx);r8.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3de147aeu,0x3de147aeu,0x3de147aeu,0x00000000u)),(r8).xyzx);r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r3.w=nativeValue74.w;
vec4 nativeValue75=inversesqrt((r3).wwww);r3.w=nativeValue75.w;
vec4 nativeValue76=((r3).wwww)*((r8).xyzx);r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r8.w=nativeValue77.w;
vec4 nativeValue78=vec4(dot(((r5).xyzw).xyzw,((r8).xyzw).xyzw));r9.x=nativeValue78.x;
vec4 nativeValue79=vec4(dot(((r6).xyzw).xyzw,((r8).xyzw).xyzw));r9.y=nativeValue79.y;
vec4 nativeValue80=vec4(dot(((r7).xyzw).xyzw,((r8).xyzw).xyzw));r9.z=nativeValue80.z;
vec4 nativeValue81=sourceMax((r9).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r9.xyz=nativeValue81.xyz;
vec4 nativeValue82=sourceSat(vec4(dot(((r8).xyzx).xyz,(-((r3).xyzx)).xyz)));r3.w=nativeValue82.w;
vec4 nativeValue83=((r1).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r8.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=vec4(dot(((r5).xyzw).xyzw,((r8).xyzw).xyzw));r5.x=nativeValue84.x;
vec4 nativeValue85=vec4(dot(((r6).xyzw).xyzw,((r8).xyzw).xyzw));r5.y=nativeValue85.y;
vec4 nativeValue86=vec4(dot(((r7).xyzw).xyzw,((r8).xyzw).xyzw));r5.z=nativeValue86.z;
vec4 nativeValue87=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue87.xyz;
vec4 nativeValue88=((r5).xyzx)*((C_cb13[4]).xxxx);r5.xyz=nativeValue88.xyz;
vec4 nativeValue89=log2((r3).wwww);r1.w=nativeValue89.w;
vec4 nativeValue90=((r1).wwww)*((C_cb13[4]).yyyy);r1.w=nativeValue90.w;
vec4 nativeValue91=exp2((r1).wwww);r1.w=nativeValue91.w;
vec4 nativeValue92=fma((r1).wwww,(r9).xyzx,(r5).xyzx);r5.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r5).xyzx,(C_cb0[97]).xxxx,(r4).xyzx);r4.xyz=nativeValue93.xyz;
vec4 nativeValue94=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue94.w;
vec4 nativeValue95=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue95.w;
vec4 nativeValue96=log2((r1).wwww);r1.w=nativeValue96.w;
vec4 nativeValue97=((r1).wwww)*((C_cb0[123]).xxxx);r1.w=nativeValue97.w;
vec4 nativeValue98=exp2((r1).wwww);r1.w=nativeValue98.w;
vec4 nativeValue99=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue99.x;
vec4 nativeValue100=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue100.x;
vec4 nativeValue101=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue101.w;
vec4 nativeValue102=sourceSat(vec4(dot(((C_cb0[121]).xyzx).xyz,((r1).xyzx).xyz)));r2.x=nativeValue102.x;
vec4 nativeValue103=sourceMin(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(C_cb0[97]).xxxx);r2.y=nativeValue103.y;
vec4 nativeValue104=sourceSat(((r2).yyyy)+((r2).xxxx));r2.x=nativeValue104.x;
vec4 nativeValue105=sourceSat(vec4(dot(((C_cb0[121]).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue105.x;
vec4 nativeValue106=sourceSat(vec4(dot(((C_cb0[121]).xyzx).xyz,(-((r3).xyzx)).xyz)));r1.y=nativeValue106.y;
vec4 nativeValue107=log2((r1).yyyy);r1.y=nativeValue107.y;
vec4 nativeValue108=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue108.y;
vec4 nativeValue109=exp2((r1).yyyy);r1.y=nativeValue109.y;
vec4 nativeValue110=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue110.x;
vec4 nativeValue111=((r1).xxxx)*((C_cb0[97]).xxxx);r1.x=nativeValue111.x;
vec4 nativeValue112=((r1).wwww)*((C_cb0[120]).xxyz);r1.yzw=nativeValue112.yzw;
vec4 nativeValue113=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue113.yzw;
vec4 nativeValue114=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.yzw=nativeValue114.yzw;
vec4 nativeValue115=((r2).xxxx)*((r1).yzwy);r2.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r1).yzwy,(r1).xxxx,(r2).xyzx);r1.xyz=nativeValue116.xyz;
vec4 nativeValue117=((r1).xyzx)+((r4).xyzx);r1.xyz=nativeValue117.xyz;
vec4 nativeValue118=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue118.w;
vec4 nativeValue119=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue119.xyz;
vec4 nativeValue120=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue120.w;
vec4 nativeValue121=sqrt((r1).wwww);r1.w=nativeValue121.w;
vec4 nativeValue122=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue122.x;
vec4 nativeValue123=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue123.x;
vec4 nativeValue124=sqrt((r2).xxxx);r0.z=nativeValue124.z;
vec4 nativeValue125=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue125.z;
vec4 nativeValue126=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=sourceSat(fma((r1).wwww,(C_cb0[127]).xxxx,(C_cb0[127]).yyyy));r0.z=nativeValue129.z;
vec4 nativeValue130=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue133.xyzw;
vec4 nativeValue134=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue135.xyz;
vec4 nativeValue136=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue136.xyz;
vec4 nativeValue137=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue139.xyz;
vec4 nativeValue140=(r0).wwww;o0.w=nativeValue140.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xy=(Native_TEXCOORD3).xy;v4.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
