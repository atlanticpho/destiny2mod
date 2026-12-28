#version 430
uniform vec4 C_cb0[32];
uniform sampler2D C_t4_s1;
uniform sampler2D C_t5_s2;
uniform sampler2D C_t6_s3;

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

void d2SourcePixel(vec4 v0,out vec4 o0,out vec4 o1){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 nativeValue0=((C_cb0[9]).xxxx)*((C_cb0[16]).xyzw);r0.xyzw=nativeValue0.xyzw;
vec4 nativeValue1=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xyzw);r0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=((v0).xyxy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=((r1).zwzz)*((C_cb0[9]).zwzz);r2.xy=nativeValue3.xy;
vec4 nativeValue4=fma((r2).xyxy,(C_cb0[9]).xyxy,-((C_cb0[14]).xyzw));r3.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=vec4(dot(((r3).xyxx).xy,((r3).xyxx).xy));r2.z=nativeValue5.z;
vec4 nativeValue6=vec4(dot(((r3).zwzz).xy,((r3).zwzz).xy));r2.w=nativeValue6.w;
vec4 nativeValue7=sqrt((r2).zwzz);r3.xy=nativeValue7.xy;
vec4 nativeValue8=fma((r2).xyxy,(C_cb0[9]).xyxy,-((C_cb0[15]).xyzw));r4.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=vec4(dot(((r4).xyxx).xy,((r4).xyxx).xy));r2.z=nativeValue9.z;
vec4 nativeValue10=vec4(dot(((r4).zwzz).xy,((r4).zwzz).xy));r2.w=nativeValue10.w;
vec4 nativeValue11=sqrt((r2).zzzw);r3.zw=nativeValue11.zw;
vec4 nativeValue12=sourceSat(((r0).xyzw)*((r3).xyzw));r0.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=fma((r0).xyzw,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r3.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=((r0).xyzw)*((r0).xyzw);r0.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=((r0).xyzw)*((r3).xyzw);r0.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=(C_cb0[10]).wwww;r3.x=nativeValue16.x;
vec4 nativeValue17=(C_cb0[11]).wwww;r3.y=nativeValue17.y;
vec4 nativeValue18=(C_cb0[12]).wwww;r3.z=nativeValue18.z;
vec4 nativeValue19=(C_cb0[13]).wwww;r3.w=nativeValue19.w;
vec4 nativeValue20=(-((r3).xyzw))+((C_cb0[17]).xyzw);r4.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=fma((r0).xyzw,(r4).xyzw,(r3).xyzw);r0.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=texture(C_t4_s1,((r2).xyxx).xy).xywz;r2.z=nativeValue22.z;
vec4 nativeValue23=sourceMin((r0).xyzw,(r2).zzzz);r3.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=(-((r0).xyzw))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=fma((r3).xyzw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r4.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=(-((r4).xyzw))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r4.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))+(-((C_cb0[10]).xyzx));r5.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma(-((r5).xyzx),(r4).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r3).xyzw)+((r3).xyzw);r6.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan((r3).xyzw,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r3.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=((r6).xxxx)*((C_cb0[10]).xyzx);r7.xyz=nativeValue31.xyz;
vec4 nativeValue32=mix((r5).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r3).xxxx),uvec4(0u)));r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))+(-((C_cb0[11]).xyzx));r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma(-((r7).xyzx),(r4).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r6).yyyy)*((C_cb0[11]).xyzx);r8.xyz=nativeValue35.xyz;
vec4 nativeValue36=mix((r7).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r3).yyyy),uvec4(0u)));r7.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r5).xyzx)+((r7).xyzx);r5.xyz=nativeValue37.xyz;
vec4 nativeValue38=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))+(-((C_cb0[12]).xyzx));r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma(-((r7).xyzx),(r4).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r6).zzzz)*((C_cb0[12]).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r6).wwww)*((C_cb0[13]).xyzx);r7.xyz=nativeValue41.xyz;
vec4 nativeValue42=mix((r4).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r3).zzzz),uvec4(0u)));r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).xyzx)+((r5).xyzx);r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))+(-((C_cb0[13]).xyzx));r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma(-((r4).xyzx),(r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=mix((r4).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r3).xyzx)+((r4).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue48.x;
vec4 nativeValue49=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=fma(-((r0).xxxx),(r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue50.x;
vec4 nativeValue51=((r2).zzzz)*((r0).xxxx);r4.w=nativeValue51.w;
vec4 nativeValue52=fma(-((r0).xxxx),(r2).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue52.x;
vec4 nativeValue53=((r3).xyzx)*((r4).wwww);r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=texture(C_t5_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=texture(C_t6_s3,((r2).xyxx).xy).xyzw;r2.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r3).xyzw)*((C_cb0[6]).xyzw);r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=((r3).wwww)*((r3).xyzx);r3.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma(-((r2).wwww),(C_cb0[7]).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue58.y;
vec4 nativeValue59=((r2).xyzw)*((C_cb0[7]).xyzw);r2.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r3).xyzw,(r0).yyyy,(r2).xyzw);r2.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=fma((r2).xyzw,(r0).xxxx,(r4).xyzw);r0.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb0[0]).zwzw,(r1).zwzw,-((C_cb0[0]).xyxy));r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=(abs((r2).zwzz))*(abs((r2).zwzz));r3.xy=nativeValue64.xy;
vec4 nativeValue65=vec4(dot(((r3).xyxx).xy,((C_cb0[1]).xyxx).xy));r3.x=nativeValue65.x;
vec4 nativeValue66=((r3).xxxx)*((C_cb0[2]).xxxx);r3.y=nativeValue66.y;
vec4 nativeValue67=vec4(dot((abs((r2).zwzz)).xy,((C_cb0[1]).zwzz).xy));r3.z=nativeValue67.z;
vec4 nativeValue68=(abs((r2).xyzw))*((C_cb0[3]).xyzw);r2.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((r3).zzzz,(r3).zzzz,-((r3).yyyy));r3.y=nativeValue69.y;
vec4 nativeValue70=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x322bcc77u,0x322bcc77u,0x322bcc77u,0x322bcc77u)));r3.y=nativeValue70.y;
vec4 nativeValue71=sqrt((r3).yyyy);r3.y=nativeValue71.y;
vec4 nativeValue72=((r3).yyyy)+((r3).zzzz);r3.y=nativeValue72.y;
vec4 nativeValue73=((r3).xxxx)/((r3).yyyy);r3.x=nativeValue73.x;
vec4 nativeValue74=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxy,(r2).wwwz))*0xffffffffu);r2.zw=nativeValue74.zw;
vec4 nativeValue75=mix((r3).xxxx,(r2).xxxx,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r2.x=nativeValue75.x;
vec4 nativeValue76=mix((r2).xxxx,(r2).yyyy,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.x=nativeValue76.x;
vec4 nativeValue77=sourceSat(fma((r2).xxxx,(C_cb0[4]).xxxx,(C_cb0[4]).yyyy));r2.x=nativeValue77.x;
vec4 nativeValue78=fma((r2).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r2.y=nativeValue78.y;
vec4 nativeValue79=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue79.x;
vec4 nativeValue80=((r2).xxxx)*((r2).yyyy);r2.x=nativeValue80.x;
vec4 nativeValue81=fma((r2).xxxx,(C_cb0[4]).zzzz,(C_cb0[4]).wwww);r2.x=nativeValue81.x;
vec4 nativeValue82=(-((r2).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue82.x;
vec4 nativeValue83=fma(-((r2).xxxx),(C_cb0[5]).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.y=nativeValue83.y;
vec4 nativeValue84=((r2).xxxx)*((C_cb0[5]).wwww);r3.w=nativeValue84.w;
vec4 nativeValue85=((r3).wwww)*((C_cb0[5]).xyzx);r3.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((r0).xyzw,(r2).yyyy,(r3).xyzw);r0.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+(-((C_cb0[8]).wwww));r2.x=nativeValue87.x;
vec4 nativeValue88=fma((r0).xyzw,(r2).xxxx,(C_cb0[8]).xyzw);r0.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma(-((r0).wwww),(C_cb0[18]).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue89.w;
vec4 nativeValue90=((r0).xyzx)*((C_cb0[18]).xxxx);r0.xyz=nativeValue90.xyz;
vec4 nativeValue91=fma((C_cb0[19]).zwzw,(r1).xyzw,-((C_cb0[19]).xyxy));r2.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((C_cb0[26]).zwzw,(r1).zwzw,-((C_cb0[26]).xyxy));r1.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=(abs((r2).zwzz))*(abs((r2).zwzz));r3.xy=nativeValue93.xy;
vec4 nativeValue94=vec4(dot(((r3).xyxx).xy,((C_cb0[20]).xyxx).xy));r3.x=nativeValue94.x;
vec4 nativeValue95=((r3).xxxx)*((C_cb0[21]).xxxx);r3.y=nativeValue95.y;
vec4 nativeValue96=vec4(dot((abs((r2).zwzz)).xy,((C_cb0[20]).zwzz).xy));r3.z=nativeValue96.z;
vec4 nativeValue97=(abs((r2).xyzw))*((C_cb0[22]).xyzw);r2.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=fma((r3).zzzz,(r3).zzzz,-((r3).yyyy));r3.y=nativeValue98.y;
vec4 nativeValue99=sourceMax((r3).yyyy,uintBitsToFloat(uvec4(0x322bcc77u,0x322bcc77u,0x322bcc77u,0x322bcc77u)));r3.y=nativeValue99.y;
vec4 nativeValue100=sqrt((r3).yyyy);r3.y=nativeValue100.y;
vec4 nativeValue101=((r3).yyyy)+((r3).zzzz);r3.y=nativeValue101.y;
vec4 nativeValue102=((r3).xxxx)/((r3).yyyy);r3.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxy,(r2).wwwz))*0xffffffffu);r2.zw=nativeValue103.zw;
vec4 nativeValue104=mix((r3).xxxx,(r2).xxxx,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r2.x=nativeValue104.x;
vec4 nativeValue105=mix((r2).xxxx,(r2).yyyy,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.x=nativeValue105.x;
vec4 nativeValue106=sourceSat(fma((r2).xxxx,(C_cb0[23]).xxxx,(C_cb0[23]).yyyy));r2.x=nativeValue106.x;
vec4 nativeValue107=fma((r2).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r2.y=nativeValue107.y;
vec4 nativeValue108=((r2).xxxx)*((r2).xxxx);r2.x=nativeValue108.x;
vec4 nativeValue109=((r2).xxxx)*((r2).yyyy);r2.x=nativeValue109.x;
vec4 nativeValue110=fma((r2).xxxx,(C_cb0[23]).zzzz,(C_cb0[23]).wwww);r2.x=nativeValue110.x;
vec4 nativeValue111=(abs((r1).zzwz))*(abs((r1).zzwz));r2.yz=nativeValue111.yz;
vec4 nativeValue112=vec4(dot(((r2).yzyy).xy,((C_cb0[27]).xyxx).xy));r2.y=nativeValue112.y;
vec4 nativeValue113=((r2).yyyy)*((C_cb0[28]).xxxx);r2.z=nativeValue113.z;
vec4 nativeValue114=vec4(dot((abs((r1).zwzz)).xy,((C_cb0[27]).zwzz).xy));r2.w=nativeValue114.w;
vec4 nativeValue115=(abs((r1).xyzw))*((C_cb0[29]).xyzw);r1.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((r2).wwww,(r2).wwww,-((r2).zzzz));r2.z=nativeValue116.z;
vec4 nativeValue117=sourceMax((r2).zzzz,uintBitsToFloat(uvec4(0x322bcc77u,0x322bcc77u,0x322bcc77u,0x322bcc77u)));r2.z=nativeValue117.z;
vec4 nativeValue118=sqrt((r2).zzzz);r2.z=nativeValue118.z;
vec4 nativeValue119=((r2).zzzz)+((r2).wwww);r2.z=nativeValue119.z;
vec4 nativeValue120=((r2).yyyy)/((r2).zzzz);r2.y=nativeValue120.y;
vec4 nativeValue121=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxy,(r1).wwwz))*0xffffffffu);r1.zw=nativeValue121.zw;
vec4 nativeValue122=mix((r2).yyyy,(r1).xxxx,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.x=nativeValue122.x;
vec4 nativeValue123=mix((r1).xxxx,(r1).yyyy,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.x=nativeValue123.x;
vec4 nativeValue124=sourceSat(fma((r1).xxxx,(C_cb0[30]).xxxx,(C_cb0[30]).yyyy));r1.x=nativeValue124.x;
vec4 nativeValue125=fma((r1).xxxx,uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)),uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r1.y=nativeValue125.y;
vec4 nativeValue126=((r1).xxxx)*((r1).xxxx);r1.x=nativeValue126.x;
vec4 nativeValue127=((r1).xxxx)*((r1).yyyy);r1.x=nativeValue127.x;
vec4 nativeValue128=fma((r1).xxxx,(C_cb0[30]).zzzz,(C_cb0[30]).wwww);r1.x=nativeValue128.x;
vec4 nativeValue129=fma(-((C_cb0[25]).xxxx),(r1).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue129.x;
vec4 nativeValue130=((r1).xxxx)*((C_cb0[31]).wwww);r1.x=nativeValue130.x;
vec4 nativeValue131=((r1).xxxx)*((C_cb0[18]).xxxx);r1.x=nativeValue131.x;
vec4 nativeValue132=(uintBitsToFloat(uvec4(0x00000000u,0xbf000000u,0xbf000000u,0xbf000000u)))+((C_cb0[31]).xxyz);r1.yzw=nativeValue132.yzw;
vec4 nativeValue133=fma((r1).xxxx,(r1).yzwy,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r1.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r1).xxyz)+((r1).xxyz);r2.yzw=nativeValue134.yzw;
vec4 nativeValue135=sourceSat((r2).yyzw);r2.yzw=nativeValue135.yzw;
vec4 nativeValue136=sourceSat(fma(-((r1).xyzx),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u))));r3.xyz=nativeValue136.xyz;
vec4 nativeValue137=sourceSat(fma((r1).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u))));r1.xyz=nativeValue137.xyz;
vec4 nativeValue138=fma((r1).xyzx,(r0).wwww,(r0).xyzx);o1.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r3).xyzx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r0.xyz=nativeValue139.xyz;
vec4 nativeValue140=(-((r0).xyzx))+((r2).yzwy);r0.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r2).xxxx)*((r0).xyzx);r0.xyz=nativeValue141.xyz;
vec4 nativeValue142=((r0).wwww)*((r0).xyzx);o0.xyz=nativeValue142.xyz;
vec4 nativeValue143=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue143.w;
vec4 nativeValue144=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o1.w=nativeValue144.w;
return;
}

layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 v0;vec4 o0;vec4 o1;v0.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,o0,o1);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;}
