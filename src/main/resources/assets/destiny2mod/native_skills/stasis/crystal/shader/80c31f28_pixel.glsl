#version 430
uniform float McSquallLayer;
uniform vec4 C_cb0[139];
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
vec4 nativeValue9=((v3).zzzz)*((C_cb0[133]).xxxx);r2.w=nativeValue9.w;
vec4 nativeValue10=floor((r2).wwww);r2.w=nativeValue10.w;
vec4 nativeValue11=((r2).wwww)*((C_cb0[130]).xyxx);r4.xy=nativeValue11.xy;
vec4 nativeValue12=fma((v0).xyxx,(C_cb0[129]).xyxx,(r4).xyxx);r4.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t0_s5,((r4).xyxx).xy).xyzw;r2.w=nativeValue13.w;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[134]).xxxx);r3.w=nativeValue14.w;
vec4 nativeValue15=log2((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)*((r3).wwww);r2.w=nativeValue16.w;
vec4 nativeValue17=exp2((r2).wwww);r2.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(((r2).wwww)*((C_cb0[138]).xxxx));r2.w=nativeValue18.w;
vec4 nativeValue19=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue20.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue21=(-((C_cb0[3]).xyzx))+((C_cb0[99]).xyzx);r4.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb0[5]).xxxx,(r4).xyzx,(C_cb0[3]).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r4).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r4).xyzx)*((v4).zzzz);r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=sourceMax((r5).yyyy,(r5).xxxx);r3.w=nativeValue31.w;
vec4 nativeValue32=sourceMax((r5).zzzz,(r3).wwww);r3.w=nativeValue32.w;
vec4 nativeValue33=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue33.w;
vec4 nativeValue34=log2((r3).wwww);r3.w=nativeValue34.w;
vec4 nativeValue35=floor((r3).wwww);r3.w=nativeValue35.w;
vec4 nativeValue36=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue37.w;
vec4 nativeValue38=exp2((r5).zzzz);r4.w=nativeValue38.w;
vec4 nativeValue39=((r4).wwww)*((C_cb3[6]).xyzx);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=floor((r7).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue45.xyz;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue46.xy;
vec4 nativeValue47=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue48.z;
vec4 nativeValue49=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue49.xy;
vec4 nativeValue50=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue50.w;
vec4 nativeValue51=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue52.xyz;
vec4 nativeValue53=(C_cb8[4]).zwzz;r5.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue54.z;
vec4 nativeValue55=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=textureLod(C_t16_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=textureLod(C_t17_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=textureLod(C_t18_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue59.w;
vec4 nativeValue60=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue60.w;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue61.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue62=textureLod(C_t16_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=textureLod(C_t17_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=textureLod(C_t18_s2,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=((r6).xyzw)+(-((r9).xyzw));r11.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma((r0).wwww,(r11).xyzw,(r9).xyzw);r6.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=((r7).xyzw)+(-((r10).xyzw));r9.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=fma((r0).wwww,(r9).xyzw,(r10).xyzw);r7.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(-((r5).xyzw))+((r8).xyzw);r9.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((r0).wwww,(r9).xyzw,(r5).xyzw);r8.xyzw=nativeValue70.xyzw;
}
vec4 nativeValue71=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue71.w;
vec4 nativeValue72=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue72.x;
vec4 nativeValue73=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue73.y;
vec4 nativeValue74=vec4(dot(((r8).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue74.z;
vec4 nativeValue75=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue76.w;
vec4 nativeValue77=inversesqrt((r3).wwww);r3.w=nativeValue77.w;
vec4 nativeValue78=((r3).wwww)*((r6).xyzx);r9.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r3.w=nativeValue79.w;
vec4 nativeValue80=inversesqrt((r3).wwww);r3.w=nativeValue80.w;
vec4 nativeValue81=((r3).wwww)*((r7).xyzx);r10.xyz=nativeValue81.xyz;
vec4 nativeValue82=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r3.w=nativeValue82.w;
vec4 nativeValue83=inversesqrt((r3).wwww);r3.w=nativeValue83.w;
vec4 nativeValue84=((r3).wwww)*((r8).xyzx);r11.xyz=nativeValue84.xyz;
vec4 nativeValue85=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f170a3du,0x3f170a3du,0x3f170a3du,0x00000000u)));r10.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue86.xyz;
vec4 nativeValue87=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3de147aeu,0x3de147aeu,0x3de147aeu,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue87.xyz;
vec4 nativeValue88=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r3.w=nativeValue88.w;
vec4 nativeValue89=inversesqrt((r3).wwww);r3.w=nativeValue89.w;
vec4 nativeValue90=((r3).wwww)*((r9).xyzx);r9.xyz=nativeValue90.xyz;
vec4 nativeValue91=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r9.w=nativeValue91.w;
vec4 nativeValue92=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r10.x=nativeValue92.x;
vec4 nativeValue93=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r10.y=nativeValue93.y;
vec4 nativeValue94=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r10.z=nativeValue94.z;
vec4 nativeValue95=sourceMax((r10).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue95.xyz;
vec4 nativeValue96=sourceSat(vec4(dot(((r9).xyzx).xyz,(-((r3).xyzx)).xyz)));r3.w=nativeValue96.w;
vec4 nativeValue97=((r1).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r9.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r6.x=nativeValue98.x;
vec4 nativeValue99=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r6.y=nativeValue99.y;
vec4 nativeValue100=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r6.z=nativeValue100.z;
vec4 nativeValue101=sourceMax((r6).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r6).xyzx)*((C_cb13[4]).xxxx);r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=log2((r3).wwww);r1.w=nativeValue103.w;
vec4 nativeValue104=((r1).wwww)*((C_cb13[4]).yyyy);r1.w=nativeValue104.w;
vec4 nativeValue105=exp2((r1).wwww);r1.w=nativeValue105.w;
vec4 nativeValue106=fma((r1).wwww,(r10).xyzx,(r6).xyzx);r6.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r6).xyzx,(C_cb0[97]).xxxx,(r5).xyzx);r5.xyz=nativeValue107.xyz;
vec4 nativeValue108=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue108.w;
vec4 nativeValue109=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue109.w;
vec4 nativeValue110=log2((r1).wwww);r1.w=nativeValue110.w;
vec4 nativeValue111=((r1).wwww)*((C_cb0[119]).xxxx);r1.w=nativeValue111.w;
vec4 nativeValue112=exp2((r1).wwww);r1.w=nativeValue112.w;
vec4 nativeValue113=textureLod(C_t19_s1,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue113.x;
vec4 nativeValue114=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue114.x;
vec4 nativeValue115=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue115.w;
vec4 nativeValue116=sourceSat(vec4(dot(((C_cb0[117]).xyzx).xyz,((r1).xyzx).xyz)));r2.x=nativeValue116.x;
vec4 nativeValue117=sourceMin(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(C_cb0[97]).xxxx);r2.y=nativeValue117.y;
vec4 nativeValue118=sourceSat(((r2).yyyy)+((r2).xxxx));r2.x=nativeValue118.x;
vec4 nativeValue119=sourceSat(vec4(dot(((C_cb0[117]).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue119.x;
vec4 nativeValue120=sourceSat(vec4(dot(((C_cb0[117]).xyzx).xyz,(-((r3).xyzx)).xyz)));r1.y=nativeValue120.y;
vec4 nativeValue121=log2((r1).yyyy);r1.y=nativeValue121.y;
vec4 nativeValue122=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue122.y;
vec4 nativeValue123=exp2((r1).yyyy);r1.y=nativeValue123.y;
vec4 nativeValue124=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue124.x;
vec4 nativeValue125=((r1).xxxx)*((C_cb0[97]).xxxx);r1.x=nativeValue125.x;
vec4 nativeValue126=((r1).wwww)*((C_cb0[116]).xxyz);r1.yzw=nativeValue126.yzw;
vec4 nativeValue127=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue127.yzw;
vec4 nativeValue128=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.yzw=nativeValue128.yzw;
vec4 nativeValue129=((r2).xxxx)*((r1).yzwy);r2.xyz=nativeValue129.xyz;
vec4 nativeValue130=fma((r1).yzwy,(r1).xxxx,(r2).xyzx);r1.xyz=nativeValue130.xyz;
vec4 nativeValue131=((r1).xyzx)+((r5).xyzx);r1.xyz=nativeValue131.xyz;
vec4 nativeValue132=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue132.xyz;
vec4 nativeValue133=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue133.w;
vec4 nativeValue134=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue134.xyz;
vec4 nativeValue135=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue135.w;
vec4 nativeValue136=sqrt((r1).wwww);r1.w=nativeValue136.w;
vec4 nativeValue137=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue137.x;
vec4 nativeValue138=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue138.x;
vec4 nativeValue139=sqrt((r2).xxxx);r0.z=nativeValue139.z;
vec4 nativeValue140=textureLod(C_t21_s4,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue140.z;
vec4 nativeValue141=textureLod(C_t20_s4,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue141.xyzw;
vec4 nativeValue142=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=sourceSat(fma((r1).wwww,(C_cb0[123]).xxxx,(C_cb0[123]).yyyy));r0.z=nativeValue144.z;
vec4 nativeValue145=texture(C_t11_s3,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=texture(C_t13_s3,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue147.xyzw;
vec4 nativeValue148=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue148.xyzw;
vec4 nativeValue149=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue149.xyz;
vec4 nativeValue150=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue150.xyz;
vec4 nativeValue151=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue151.xyz;
vec4 nativeValue152=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue152.xyz;
vec4 nativeValue153=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue153.xyz;
vec4 nativeValue154=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue154.xyz;
vec4 nativeValue155=(r0).wwww;o0.w=nativeValue155.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyz=(Native_TEXCOORD4).xyz;v5.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,o0);// MC daylight adapter for 31FBB. Keep the original premultiplied
// colour and alpha coupled as projected coverage falls at distance.
float farWeight=max(McSquallLayer,0.0)*smoothstep(3.0,10.0,1.0/max(gl_FragCoord.w,0.00001));
float density=clamp(o0.w,0.0,1.0);
float extra=9.0*farWeight;
// A second shoulder affects only the low-density outer strands lost against daylight.
extra*=1.0+1.5*(1.0-smoothstep(0.0,0.055,density));
float coverage=(1.0+extra)/(1.0+extra*density);
// Match the MC daylight backdrop. Modulate only the premultiplied
// scattered light, never the contact layers, the near field or the source hue.
o0.rgb*=1.0-0.42*farWeight;
Native_SV_TARGET0=o0*coverage;}
