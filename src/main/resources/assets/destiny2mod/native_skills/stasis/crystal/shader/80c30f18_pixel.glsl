#version 430
uniform vec4 C_cb0[141];
uniform vec4 C_cb13[5];
uniform vec4 C_cb12[15];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t1_s1;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=((v7).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue1.w;
vec4 nativeValue2=inversesqrt((r0).wwww);r0.w=nativeValue2.w;
vec4 nativeValue3=((r0).wwww)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue5.w;
vec4 nativeValue6=inversesqrt((r0).wwww);r0.w=nativeValue6.w;
vec4 nativeValue7=((r0).wwww)*((v2).xyzx);r3.xyz=nativeValue7.xyz;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue8.w;
vec4 nativeValue9=((v4).xxxx)*((C_cb0[135]).xxxx);r2.w=nativeValue9.w;
vec4 nativeValue10=floor((r2).wwww);r2.w=nativeValue10.w;
vec4 nativeValue11=((r2).wwww)*((C_cb0[132]).xyxx);r4.xy=nativeValue11.xy;
vec4 nativeValue12=fma((v0).xyxx,(C_cb0[131]).xyxx,(r4).xyxx);r4.xy=nativeValue12.xy;
vec4 nativeValue13=texture(C_t1_s1,((r4).xyxx).xy).xyzw;r2.w=nativeValue13.w;
vec4 nativeValue14=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((C_cb0[136]).xxxx);r3.w=nativeValue14.w;
vec4 nativeValue15=log2((r2).wwww);r2.w=nativeValue15.w;
vec4 nativeValue16=((r2).wwww)*((r3).wwww);r2.w=nativeValue16.w;
vec4 nativeValue17=exp2((r2).wwww);r2.w=nativeValue17.w;
vec4 nativeValue18=sourceSat(((r2).wwww)*((C_cb0[140]).xxxx));r2.w=nativeValue18.w;
vec4 nativeValue19=((r2).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r3.w=nativeValue19.w;
vec4 nativeValue20=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue20.w;
if(floatBitsToUint((r3).wwww).x!=0u)discard;
vec4 nativeValue21=vec4(dot(((C_cb0[6]).xyxx).xy,((v0).xyxx).xy));r3.w=nativeValue21.w;
vec4 nativeValue22=((r3).wwww)+((C_cb0[6]).zzzz);r4.x=nativeValue22.x;
vec4 nativeValue23=vec4(dot(((C_cb0[5]).xyxx).xy,((v0).xyxx).xy));r3.w=nativeValue23.w;
vec4 nativeValue24=((r3).wwww)+((C_cb0[5]).zzzz);r4.y=nativeValue24.y;
vec4 nativeValue25=texture(C_t0_s1,((r4).xyxx).xy).xyzw;r4.xy=nativeValue25.xy;
vec4 nativeValue26=fma((r4).xyxx,uintBitsToFloat(uvec4(0x3fff0004u,0x3fff0004u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u)));r4.xy=nativeValue26.xy;
vec4 nativeValue27=vec4(dot(((r4).xyxx).xy,((r4).xyxx).xy));r3.w=nativeValue27.w;
vec4 nativeValue28=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue28.w;
vec4 nativeValue29=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r3.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r3).wwww);r4.z=nativeValue30.z;
vec4 nativeValue31=vec4(dot(((r4).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r3.w=nativeValue31.w;
vec4 nativeValue32=sourceSat(fma((r3).wwww,(v3).xxxx,(v3).yyyy));r4.x=nativeValue32.x;
vec4 nativeValue33=((r4).xxxx)*((C_cb0[10]).yyyy);r4.x=nativeValue33.x;
vec4 nativeValue34=fma((r3).wwww,uintBitsToFloat(uvec4(0x3f99999au,0x3f99999au,0x3f99999au,0x3f99999au)),(r4).xxxx);r3.w=nativeValue34.w;
vec4 nativeValue35=((r3).wwww)+(uintBitsToFloat(uvec4(0xbdcccccdu,0xbdcccccdu,0xbdcccccdu,0xbdcccccdu)));r3.w=nativeValue35.w;
vec4 nativeValue36=((C_cb0[107]).xyzx)*((C_cb0[108]).xxxx);r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r3).wwww)*((r4).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceMax((r4).xyzx,(C_cb0[109]).xxxx);r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=sourceMin((r4).xyzx,(v5).xxxx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r4).xyzx)+(uintBitsToFloat(uvec4(0xb486db1bu,0xb486db1bu,0xb486db1bu,0x00000000u)));r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f800002u,0x3f800002u,0x3f800002u,0x00000000u)));r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3ea193b4u,0x3f1540ccu,0x40190236u,0x00000000u)));r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue47.xyz;
vec4 nativeValue48=sourceMax((r5).yyyy,(r5).xxxx);r3.w=nativeValue48.w;
vec4 nativeValue49=sourceMax((r5).zzzz,(r3).wwww);r3.w=nativeValue49.w;
vec4 nativeValue50=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r3.w=nativeValue50.w;
vec4 nativeValue51=log2((r3).wwww);r3.w=nativeValue51.w;
vec4 nativeValue52=floor((r3).wwww);r3.w=nativeValue52.w;
vec4 nativeValue53=((r3).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue53.z;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r3.w=nativeValue54.w;
vec4 nativeValue55=exp2((r5).zzzz);r4.w=nativeValue55.w;
vec4 nativeValue56=((r4).wwww)*((C_cb3[6]).xyzx);r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue57.xyz;
vec4 nativeValue58=floor((r7).xyzx);r7.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)/((r4).wwww);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue63.xy;
vec4 nativeValue64=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue65.z;
vec4 nativeValue66=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue66.xy;
vec4 nativeValue67=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue67.w;
vec4 nativeValue68=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue69.xyz;
vec4 nativeValue70=(C_cb8[4]).zwzz;r5.xy=nativeValue70.xy;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue71.z;
vec4 nativeValue72=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r2.xyz=nativeValue72.xyz;
vec4 nativeValue73=textureLod(C_t16_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue73.xyzw;
vec4 nativeValue74=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyzw=nativeValue74.xyzw;
vec4 nativeValue75=textureLod(C_t18_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=((r0).wwww)*((C_cb3[15]).xxxx);r0.w=nativeValue76.w;
vec4 nativeValue77=sourceSat(fma((r0).wwww,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r3.w=nativeValue78.w;
if(floatBitsToUint((r3).wwww).x!=0u){
vec4 nativeValue79=textureLod(C_t16_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r9.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=textureLod(C_t17_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r10.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=textureLod(C_t18_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue81.xyzw;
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
vec4 nativeValue93=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r3.w=nativeValue93.w;
vec4 nativeValue94=inversesqrt((r3).wwww);r3.w=nativeValue94.w;
vec4 nativeValue95=((r3).wwww)*((r6).xyzx);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r3.w=nativeValue96.w;
vec4 nativeValue97=inversesqrt((r3).wwww);r3.w=nativeValue97.w;
vec4 nativeValue98=((r3).wwww)*((r7).xyzx);r10.xyz=nativeValue98.xyz;
vec4 nativeValue99=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r3.w=nativeValue99.w;
vec4 nativeValue100=inversesqrt((r3).wwww);r3.w=nativeValue100.w;
vec4 nativeValue101=((r3).wwww)*((r8).xyzx);r11.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r10).xyzx)*(uintBitsToFloat(uvec4(0x3f170a3du,0x3f170a3du,0x3f170a3du,0x00000000u)));r10.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3e99999au,0x3e99999au,0x3e99999au,0x00000000u)),(r10).xyzx);r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=fma((r11).xyzx,uintBitsToFloat(uvec4(0x3de147aeu,0x3de147aeu,0x3de147aeu,0x00000000u)),(r9).xyzx);r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r3.w=nativeValue105.w;
vec4 nativeValue106=inversesqrt((r3).wwww);r3.w=nativeValue106.w;
vec4 nativeValue107=((r3).wwww)*((r9).xyzx);r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r9.w=nativeValue108.w;
vec4 nativeValue109=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r10.x=nativeValue109.x;
vec4 nativeValue110=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r10.y=nativeValue110.y;
vec4 nativeValue111=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r10.z=nativeValue111.z;
vec4 nativeValue112=sourceMax((r10).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r10.xyz=nativeValue112.xyz;
vec4 nativeValue113=sourceSat(vec4(dot(((r9).xyzx).xyz,(-((r3).xyzx)).xyz)));r3.w=nativeValue113.w;
vec4 nativeValue114=((r1).xyzw)*(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x3f800000u)));r9.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=vec4(dot(((r6).xyzw).xyzw,((r9).xyzw).xyzw));r6.x=nativeValue115.x;
vec4 nativeValue116=vec4(dot(((r7).xyzw).xyzw,((r9).xyzw).xyzw));r6.y=nativeValue116.y;
vec4 nativeValue117=vec4(dot(((r8).xyzw).xyzw,((r9).xyzw).xyzw));r6.z=nativeValue117.z;
vec4 nativeValue118=sourceMax((r6).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r6).xyzx)*((C_cb13[4]).xxxx);r6.xyz=nativeValue119.xyz;
vec4 nativeValue120=log2((r3).wwww);r1.w=nativeValue120.w;
vec4 nativeValue121=((r1).wwww)*((C_cb13[4]).yyyy);r1.w=nativeValue121.w;
vec4 nativeValue122=exp2((r1).wwww);r1.w=nativeValue122.w;
vec4 nativeValue123=fma((r1).wwww,(r10).xyzx,(r6).xyzx);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r6).xyzx,(C_cb0[99]).xxxx,(r5).xyzx);r5.xyz=nativeValue124.xyz;
vec4 nativeValue125=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue125.w;
vec4 nativeValue126=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue126.w;
vec4 nativeValue127=log2((r1).wwww);r1.w=nativeValue127.w;
vec4 nativeValue128=((r1).wwww)*((C_cb0[121]).xxxx);r1.w=nativeValue128.w;
vec4 nativeValue129=exp2((r1).wwww);r1.w=nativeValue129.w;
vec4 nativeValue130=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue130.x;
vec4 nativeValue131=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue131.x;
vec4 nativeValue132=fma((r0).wwww,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue132.w;
vec4 nativeValue133=sourceSat(vec4(dot(((C_cb0[119]).xyzx).xyz,((r1).xyzx).xyz)));r2.x=nativeValue133.x;
vec4 nativeValue134=sourceMin(uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),(C_cb0[99]).xxxx);r2.y=nativeValue134.y;
vec4 nativeValue135=sourceSat(((r2).yyyy)+((r2).xxxx));r2.x=nativeValue135.x;
vec4 nativeValue136=sourceSat(vec4(dot(((C_cb0[119]).xyzx).xyz,(-((r1).xyzx)).xyz)));r1.x=nativeValue136.x;
vec4 nativeValue137=sourceSat(vec4(dot(((C_cb0[119]).xyzx).xyz,(-((r3).xyzx)).xyz)));r1.y=nativeValue137.y;
vec4 nativeValue138=log2((r1).yyyy);r1.y=nativeValue138.y;
vec4 nativeValue139=((r1).yyyy)*((C_cb13[4]).yyyy);r1.y=nativeValue139.y;
vec4 nativeValue140=exp2((r1).yyyy);r1.y=nativeValue140.y;
vec4 nativeValue141=sourceSat(fma((r1).xxxx,(C_cb13[4]).xxxx,(r1).yyyy));r1.x=nativeValue141.x;
vec4 nativeValue142=((r1).xxxx)*((C_cb0[99]).xxxx);r1.x=nativeValue142.x;
vec4 nativeValue143=((r1).wwww)*((C_cb0[118]).xxyz);r1.yzw=nativeValue143.yzw;
vec4 nativeValue144=((r0).wwww)*((r1).yyzw);r1.yzw=nativeValue144.yzw;
vec4 nativeValue145=((r1).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r1.yzw=nativeValue145.yzw;
vec4 nativeValue146=((r2).xxxx)*((r1).yzwy);r2.xyz=nativeValue146.xyz;
vec4 nativeValue147=fma((r1).yzwy,(r1).xxxx,(r2).xyzx);r1.xyz=nativeValue147.xyz;
vec4 nativeValue148=((r1).xyzx)+((r5).xyzx);r1.xyz=nativeValue148.xyz;
vec4 nativeValue149=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue149.xyz;
vec4 nativeValue150=sourceSat(((r2).wwww)*((v0).zzzz));r0.w=nativeValue150.w;
vec4 nativeValue151=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue151.xyz;
vec4 nativeValue152=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r1.w=nativeValue152.w;
vec4 nativeValue153=sqrt((r1).wwww);r1.w=nativeValue153.w;
vec4 nativeValue154=((r1).wwww)*(uintBitsToFloat(uvec4(0x3c800000u,0x3c800000u,0x3c800000u,0x3c800000u)));r2.x=nativeValue154.x;
vec4 nativeValue155=sourceMin((r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue155.x;
vec4 nativeValue156=sqrt((r2).xxxx);r0.z=nativeValue156.z;
vec4 nativeValue157=textureLod(C_t21_s5,((r0).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yzxw;r0.z=nativeValue157.z;
vec4 nativeValue158=textureLod(C_t20_s5,((r0).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.xyzw=nativeValue158.xyzw;
vec4 nativeValue159=((r2).xyzw)+(uintBitsToFloat(uvec4(0x80000000u,0x80000000u,0x80000000u,0xbf800000u)));r2.xyzw=nativeValue159.xyzw;
vec4 nativeValue160=fma((r0).zzzz,(r2).xyzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue160.xyzw;
vec4 nativeValue161=sourceSat(fma((r1).wwww,(C_cb0[125]).xxxx,(C_cb0[125]).yyyy));r0.z=nativeValue161.z;
vec4 nativeValue162=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r3.xyzw=nativeValue162.xyzw;
vec4 nativeValue163=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue163.xyzw;
vec4 nativeValue164=((r3).xyzw)+(-((r4).xyzw));r3.xyzw=nativeValue164.xyzw;
vec4 nativeValue165=fma((r0).zzzz,(r3).xyzw,(r4).xyzw);r3.xyzw=nativeValue165.xyzw;
vec4 nativeValue166=((r3).xyzx)*((C_cb8[5]).xyzx);r0.xyz=nativeValue166.xyz;
vec4 nativeValue167=fma((r3).wwww,(C_cb8[6]).xyzx,(r0).xyzx);r0.xyz=nativeValue167.xyz;
vec4 nativeValue168=((r1).xyzx)*((C_cb8[7]).xyzx);r1.xyz=nativeValue168.xyz;
vec4 nativeValue169=fma((r1).xyzx,(r2).wwww,(r2).xyzx);r1.xyz=nativeValue169.xyz;
vec4 nativeValue170=fma((r0).xyzx,(C_cb13[1]).xxxx,(r1).xyzx);r0.xyz=nativeValue170.xyz;
vec4 nativeValue171=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue171.xyz;
vec4 nativeValue172=(r0).wwww;o0.w=nativeValue172.w;
return;
}

in vec4 Native_TEXCOORD0;
in vec4 Native_TEXCOORD1;
in vec4 Native_TEXCOORD2;
in vec4 Native_TEXCOORD3;
in vec4 Native_TEXCOORD4;
in vec4 Native_TEXCOORD5;
layout(location=0) out vec4 Native_SV_TARGET0;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xy=(Native_TEXCOORD5).xy;v7.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0);Native_SV_TARGET0.xyzw=o0.xyzw;}
