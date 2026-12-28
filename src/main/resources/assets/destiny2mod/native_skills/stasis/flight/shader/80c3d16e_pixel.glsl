#version 430
uniform vec4 C_cb0[136];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[6];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t2_s1;
uniform sampler2D C_t1_s1;
uniform sampler2D C_t10_s2;
uniform sampler2D C_t0_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=((v8).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=fma((v0).xyxx,(v3).xyxx,(v3).zwzz);r3.xy=nativeValue6.xy;
vec4 nativeValue7=texture(C_t2_s1,((r3).xyxx).xy).xyzw;r3.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r3).xyxx,(v6).wwww,(v0).xyxx);r3.xy=nativeValue8.xy;
vec4 nativeValue9=fma((v6).wwww,uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)),(r3).xyxx);r3.xy=nativeValue9.xy;
vec4 nativeValue10=((v7).yyyy)*((C_cb0[135]).xxxx);r1.w=nativeValue10.w;
vec4 nativeValue11=floor((r1).wwww);r1.w=nativeValue11.w;
vec4 nativeValue12=((r1).wwww)*((C_cb0[132]).xxxy);r3.zw=nativeValue12.zw;
vec4 nativeValue13=fma((r3).xyxx,(C_cb0[131]).xyxx,(r3).zwzz);r3.xy=nativeValue13.xy;
vec4 nativeValue14=texture(C_t1_s1,((r3).xyxx).xy).yzwx;r1.w=nativeValue14.w;
vec4 nativeValue15=log2((r1).wwww);r1.w=nativeValue15.w;
vec4 nativeValue16=((r1).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r1.w=nativeValue16.w;
vec4 nativeValue17=exp2((r1).wwww);r1.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(((r1).wwww)*((v1).wwww));r1.w=nativeValue18.w;
vec4 nativeValue19=((r1).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r2.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue20.w;
if(floatBitsToUint((r2).wwww).x!=0u)discard;
vec4 nativeValue21=texture(C_t10_s2,((r0).xyxx).xy).xywz;r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r3).xyxx)+(-((v0).wwww));r3.xy=nativeValue22.xy;
vec4 nativeValue23=sourceSat(((r3).xyxx)*(uintBitsToFloat(uvec4(0x3eaaaaabu,0x3eaaaaabu,0x00000000u,0x00000000u))));r3.xy=nativeValue23.xy;
vec4 nativeValue24=(-((r3).xyxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r3.xy=nativeValue24.xy;
vec4 nativeValue25=((r3).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.w=nativeValue25.w;
vec4 nativeValue26=fma((C_cb2[5]).xxxx,(r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue26.w;
vec4 nativeValue27=(-((r3).yyyy))+((r3).xxxx);r3.x=nativeValue27.x;
vec4 nativeValue28=fma((r2).wwww,(r3).xxxx,(r3).yyyy);r2.w=nativeValue28.w;
vec4 nativeValue29=fma((v0).xxyx,(v4).xxyx,(v4).zzwz);r3.xz=nativeValue29.xz;
vec4 nativeValue30=texture(C_t0_s1,((r3).xzxx).xy).xwyz;r3.xzw=nativeValue30.xzw;
vec4 nativeValue31=sourceSat(fma((r3).xxzw,uintBitsToFloat(uvec4(0x3f000000u,0x00000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x3e800000u,0x00000000u,0x3e800000u,0x3e800000u))));r3.xzw=nativeValue31.xzw;
vec4 nativeValue32=((r3).xxzw)+(uintBitsToFloat(uvec4(0xb486db1bu,0x00000000u,0xb486db1bu,0xb486db1bu)));r3.xzw=nativeValue32.xzw;
vec4 nativeValue33=((r3).xxzw)*(uintBitsToFloat(uvec4(0x3f800002u,0x00000000u,0x3f800002u,0x3f800002u)));r3.xzw=nativeValue33.xzw;
vec4 nativeValue34=sourceMax((r3).xxzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.xzw=nativeValue34.xzw;
vec4 nativeValue35=((r3).xxzw)*(uintBitsToFloat(uvec4(0x3f91b529u,0x00000000u,0x3fb06aecu,0x40400000u)));r3.xzw=nativeValue35.xzw;
vec4 nativeValue36=((r2).xyzx)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=(abs((r4).xyzx))/((C_cb3[6]).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r4).xyzx)/((r5).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=sourceMax((r4).yyyy,(r4).xxxx);r4.x=nativeValue40.x;
vec4 nativeValue41=sourceMax((r4).zzzz,(r4).xxxx);r4.x=nativeValue41.x;
vec4 nativeValue42=sourceMax((r4).xxxx,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r4.x=nativeValue42.x;
vec4 nativeValue43=log2((r4).xxxx);r4.x=nativeValue43.x;
vec4 nativeValue44=floor((r4).xxxx);r4.x=nativeValue44.x;
vec4 nativeValue45=((r4).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.z=nativeValue45.z;
vec4 nativeValue46=uintBitsToFloat(uvec4(lessThan((r4).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r4.w=nativeValue46.w;
vec4 nativeValue47=exp2((r4).zzzz);r5.x=nativeValue47.x;
vec4 nativeValue48=((r5).xxxx)*((C_cb3[6]).xxyz);r5.yzw=nativeValue48.yzw;
vec4 nativeValue49=((C_cb3[0]).xyzx)/((r5).yzwy);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=floor((r6).xyzx);r6.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma(-((r6).xyzx),(r5).yzwy,(r2).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r2).xyzx)/((r5).xxxx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r4.xy=nativeValue55.xy;
vec4 nativeValue56=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r4).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue57.z;
vec4 nativeValue58=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue58.xy;
vec4 nativeValue59=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue59.w;
vec4 nativeValue60=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=(C_cb8[4]).zwzz;r4.xy=nativeValue62.xy;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.z=nativeValue63.z;
vec4 nativeValue64=mix((r4).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r4).wwww),uvec4(0u)));r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=textureLod(C_t16_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=textureLod(C_t17_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=textureLod(C_t18_s4,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue68.w;
vec4 nativeValue69=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue69.w;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r4.w=nativeValue70.w;
if(floatBitsToUint((r4).wwww).x!=0u){
vec4 nativeValue71=textureLod(C_t16_s4,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=textureLod(C_t17_s4,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=textureLod(C_t18_s4,((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=((r5).xyzw)+(-((r8).xyzw));r10.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=fma((r0).wwww,(r10).xyzw,(r8).xyzw);r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r6).xyzw)+(-((r9).xyzw));r8.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((r0).wwww,(r8).xyzw,(r9).xyzw);r6.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=(-((r4).xyzw))+((r7).xyzw);r8.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((r0).wwww,(r8).xyzw,(r4).xyzw);r7.xyzw=nativeValue79.xyzw;
}
vec4 nativeValue80=sourceMax(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(C_cb0[125]).xxxx);r4.x=nativeValue80.x;
vec4 nativeValue81=log2((r1).wwww);r4.y=nativeValue81.y;
vec4 nativeValue82=((r4).yyyy)*((r4).xxxx);r4.x=nativeValue82.x;
vec4 nativeValue83=exp2((r4).xxxx);r4.x=nativeValue83.x;
vec4 nativeValue84=sourceSat((C_cb0[124]).xxxx);r4.y=nativeValue84.y;
vec4 nativeValue85=((r4).xxxx)*((r4).yyyy);r4.x=nativeValue85.x;
vec4 nativeValue86=((r1).xyzx)*((r4).xxxx);r8.xyz=nativeValue86.xyz;
vec4 nativeValue87=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r8.w=nativeValue87.w;
vec4 nativeValue88=vec4(dot(((r5).xyzw).xyzw,((r8).xyzw).xyzw));r5.x=nativeValue88.x;
vec4 nativeValue89=vec4(dot(((r6).xyzw).xyzw,((r8).xyzw).xyzw));r5.y=nativeValue89.y;
vec4 nativeValue90=vec4(dot(((r7).xyzw).xyzw,((r8).xyzw).xyzw));r5.z=nativeValue90.z;
vec4 nativeValue91=sourceMax((r5).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.yzw=nativeValue91.yzw;
vec4 nativeValue92=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r5.x=nativeValue92.x;
vec4 nativeValue93=sourceMax((r5).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r5.x=nativeValue93.x;
vec4 nativeValue94=log2((r5).xxxx);r5.x=nativeValue94.x;
vec4 nativeValue95=((r5).xxxx)*((C_cb0[123]).xxxx);r5.x=nativeValue95.x;
vec4 nativeValue96=exp2((r5).xxxx);r5.x=nativeValue96.x;
vec4 nativeValue97=textureLod(C_t19_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue97.x;
vec4 nativeValue98=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue98.x;
vec4 nativeValue99=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue99.w;
vec4 nativeValue100=sourceSat(vec4(dot(((C_cb0[121]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue100.x;
vec4 nativeValue101=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbeaaaaabu,0xbeaaaaabu,0xbeaaaaabu,0xbeaaaaabu)));r1.x=nativeValue101.x;
vec4 nativeValue102=fma((r4).xxxx,(r1).xxxx,uintBitsToFloat(uvec4(0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu)));r1.x=nativeValue102.x;
vec4 nativeValue103=((r5).xxxx)*((C_cb0[120]).xyzx);r2.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue104.xyz;
vec4 nativeValue105=((r1).xxxx)*((r2).xyzx);r1.xyz=nativeValue105.xyz;
vec4 nativeValue106=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r4).yzwy);r1.xyz=nativeValue106.xyz;
vec4 nativeValue107=((r1).xyzx)*((r3).xzwx);r1.xyz=nativeValue107.xyz;
vec4 nativeValue108=sourceSat(((r1).wwww)*((v0).zzzz));r0.w=nativeValue108.w;
vec4 nativeValue109=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue109.xyz;
vec4 nativeValue110=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue110.w;
vec4 nativeValue111=sqrt((r1).wwww);r1.w=nativeValue111.w;
vec4 nativeValue112=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue112.x;
vec4 nativeValue113=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue113.x;
vec4 nativeValue114=sqrt((r2).xxxx);r0.z=nativeValue114.z;
vec4 nativeValue115=textureLod(C_t21_s6,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue115.z;
vec4 nativeValue116=textureLod(C_t20_s6,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r4.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r4).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r4.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=fma((r0).zzzz,(r4).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r4.xyzw=nativeValue118.xyzw;
vec4 nativeValue119=sourceSat(fma((r1).wwww,(C_cb0[129]).xxxx,(C_cb0[129]).yyyy));r0.z=nativeValue119.z;
vec4 nativeValue120=texture(C_t11_s5,((r0).xyxx).xy).xyzw;r5.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=texture(C_t13_s5,((r0).xyxx).xy).xyzw;r6.xyzw=nativeValue121.xyzw;
vec4 nativeValue122=((r5).xyzw)+(-((r6).xyzw));r5.xyzw=nativeValue122.xyzw;
vec4 nativeValue123=fma((r0).zzzz,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue123.xyzw;
vec4 nativeValue124=((r5).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue124.xyz;
vec4 nativeValue125=fma((r5).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue125.xyz;
vec4 nativeValue126=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue126.xyz;
vec4 nativeValue127=fma((r1).xyzx,(r4).wwww,(r4).xyzx);r1.xyz=nativeValue127.xyz;
vec4 nativeValue128=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue128.xyz;
vec4 nativeValue129=(-((r2).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue129.x;
vec4 nativeValue130=((r0).wwww)*((r1).xxxx);r1.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=(-((r3).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue131.x;
vec4 nativeValue132=((r0).wwww)*((r2).xxxx);r2.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r0).xyzx)*((r1).wwww);o0.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r0).xyzx)*((r2).xyzx);o1.xyz=nativeValue134.xyz;
vec4 nativeValue135=(r1).wwww;o0.w=nativeValue135.w;
vec4 nativeValue136=(r2).wwww;o1.w=nativeValue136.w;
vec4 nativeValue137=(r1).xyzw;o2.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=(r2).xyzw;o3.xyzw=nativeValue138.xyzw;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD8;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD6;
in vec4 Native_TEXCOORD7;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
layout(location=2) out vec4 Native_SV_TARGET2;
layout(location=3) out vec4 Native_SV_TARGET3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v1.w=(Native_TEXCOORD8).w;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v6.xyzw=(Native_TEXCOORD6).xyzw;v7.xyzw=(Native_TEXCOORD7).xyzw;v8.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
