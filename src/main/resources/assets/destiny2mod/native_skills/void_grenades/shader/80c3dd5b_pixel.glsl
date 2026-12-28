#version 430
uniform vec4 C_cb0[133];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[15];
uniform vec4 C_cb2[6];
uniform vec4 C_cb3[16];
uniform vec4 C_cb8[8];
uniform sampler2D C_t0_s5;
uniform sampler2D C_t2_s5;
uniform sampler2D C_t10_s1;
uniform sampler2D C_t1_s6;
uniform sampler3D C_t17_s3;
uniform sampler3D C_t19_s2;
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

void d2SourcePixel(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=((v6).xyxx)*((C_cb12[12]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.z=nativeValue1.z;
vec4 nativeValue2=inversesqrt((r0).zzzz);r0.z=nativeValue2.z;
vec4 nativeValue3=((r0).zzzz)*((v1).xyzx);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((v2).xyzx))+((C_cb12[14]).xyzx);r2.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.z=nativeValue5.z;
vec4 nativeValue6=((v0).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue6.xy;
vec4 nativeValue7=vec4(dot(((r3).xyxx).xy,((r3).xyxx).xy));r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)*((r0).wwww);r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)*(uintBitsToFloat(uvec4(0x41200000u,0x41200000u,0x41200000u,0x41200000u)));r0.w=nativeValue9.w;
vec4 nativeValue10=fma((r3).xyxx,(r0).wwww,(v0).xyxx);r3.xy=nativeValue10.xy;
vec4 nativeValue11=((v3).yyyy)*(uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)));r0.w=nativeValue11.w;
vec4 nativeAngle12=(r0).wwww;
vec4 nativeValue12=sin(nativeAngle12);r4.x=nativeValue12.x;
vec4 nativeValue13=cos(nativeAngle12);r5.x=nativeValue13.x;
vec4 nativeAngle14=-((r0).wwww);
vec4 nativeValue14=sin(nativeAngle14);r5.z=nativeValue14.z;

vec4 nativeValue16=(r4).xxxx;r5.y=nativeValue16.y;
vec4 nativeValue17=((r5).xyzx)*((v3).zzzz);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r3).xyxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0x00000000u,0x00000000u)));r3.xy=nativeValue18.xy;
vec4 nativeValue19=vec4(dot(((r4).xyxx).xy,((r3).xyxx).xy));r0.w=nativeValue19.w;
vec4 nativeValue20=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.x=nativeValue20.x;
vec4 nativeValue21=vec4(dot(((r4).zxzz).xy,((r3).xyxx).xy));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.y=nativeValue22.y;
vec4 nativeValue23=texture(C_t0_s5,((r5).xyxx).xy).yzwx;r0.w=nativeValue23.w;
vec4 nativeValue24=log2((r0).wwww);r0.w=nativeValue24.w;
vec4 nativeValue25=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue25.w;
vec4 nativeValue26=exp2((r0).wwww);r3.x=nativeValue26.x;
vec4 nativeValue27=(v4).xxxx;r4.y=nativeValue27.y;
vec4 nativeValue28=(v3).wwww;r4.x=nativeValue28.x;
vec4 nativeValue29=((r4).xxxy)+((v0).yyyx);r3.zw=nativeValue29.zw;
vec4 nativeValue30=roundEven((r3).zwzz);r4.xy=nativeValue30.xy;
vec4 nativeValue31=((r3).zzzw)+(-((r4).xxxy));r3.zw=nativeValue31.zw;
vec4 nativeValue32=fma(abs((r3).zwzz),uintBitsToFloat(uvec4(0xc1800000u,0xc1800000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x41000000u,0x41000000u,0x00000000u,0x00000000u)));r4.xy=nativeValue32.xy;
vec4 nativeValue33=((r3).zzzw)*((r4).xxxy);r3.zw=nativeValue33.zw;
vec4 nativeValue34=fma(abs((r3).zwzz),uintBitsToFloat(uvec4(0x3e666666u,0x3e666666u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f466666u,0x3f466666u,0x00000000u,0x00000000u)));r4.xy=nativeValue34.xy;
vec4 nativeValue35=((r3).zzzw)*((r4).xxxy);r3.zw=nativeValue35.zw;
vec4 nativeValue36=fma((r3).zzzw,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3cf5c28fu,0x3cf5c28fu)),(v0).xxxy);r3.zw=nativeValue36.zw;
vec4 nativeValue37=((v4).zzzz)*((C_cb0[132]).xxxx);r0.w=nativeValue37.w;
vec4 nativeValue38=floor((r0).wwww);r0.w=nativeValue38.w;
vec4 nativeValue39=((r0).wwww)*((C_cb0[129]).xyxx);r4.xy=nativeValue39.xy;
vec4 nativeValue40=fma((r3).zzzw,(C_cb0[128]).xxxy,(r4).xxxy);r3.zw=nativeValue40.zw;
vec4 nativeValue41=texture(C_t2_s5,((r3).zwzz).xy).yzwx;r0.w=nativeValue41.w;
vec4 nativeValue42=log2((r0).wwww);r0.w=nativeValue42.w;
vec4 nativeValue43=((r0).wwww)*(uintBitsToFloat(uvec4(0x400ccccdu,0x400ccccdu,0x400ccccdu,0x400ccccdu)));r0.w=nativeValue43.w;
vec4 nativeValue44=exp2((r0).wwww);r0.w=nativeValue44.w;
vec4 nativeValue45=((r0).wwww)*((C_cb0[97]).xxxx);r0.w=nativeValue45.w;
vec4 nativeValue46=sourceSat(((r0).wwww)*((v5).xxxx));r0.w=nativeValue46.w;
vec4 nativeValue47=((r0).wwww)+(uintBitsToFloat(uvec4(0xb58637bdu,0xb58637bdu,0xb58637bdu,0xb58637bdu)));r2.w=nativeValue47.w;
vec4 nativeValue48=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue48.w;
if(floatBitsToUint((r2).wwww).x!=0u)discard;
vec4 nativeValue49=texture(C_t10_s1,((r0).xyxx).xy).xywz;r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r4).xxxy)+(-((v0).wwww));r3.zw=nativeValue50.zw;
vec4 nativeValue51=sourceSat(((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u))));r3.zw=nativeValue51.zw;
vec4 nativeValue52=(-((r3).zzzw))+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r3.zw=nativeValue52.zw;
vec4 nativeValue53=((r4).zzzz)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.w=nativeValue53.w;
vec4 nativeValue54=fma((C_cb2[5]).xxxx,(r2).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.w=nativeValue54.w;
vec4 nativeValue55=(-((r3).wwww))+((r3).zzzz);r3.z=nativeValue55.z;
vec4 nativeValue56=fma((r2).wwww,(r3).zzzz,(r3).wwww);r3.y=nativeValue56.y;
vec4 nativeValue57=texture(C_t1_s6,((r3).xyxx).xy).xyzw;r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=((r4).xyzx)+(uintBitsToFloat(uvec4(0xbc28e5a3u,0xbc28e5a3u,0xbc28e5a3u,0x00000000u)));r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f815550u,0x3f815550u,0x3f815550u,0x00000000u)));r4.xyz=nativeValue59.xyz;
vec4 nativeValue60=sourceMax((r4).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r4).xyzx)*((v5).yyyy);r4.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).xyzx)+(-((C_cb3[0]).xyzx));r5.xyz=nativeValue62.xyz;
vec4 nativeValue63=(abs((r5).xyzx))/((C_cb3[6]).xyzx);r5.xyz=nativeValue63.xyz;
vec4 nativeValue64=(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0x00000000u)))+((C_cb3[3]).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r5).xyzx)/((r6).xyzx);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=sourceMax((r5).yyyy,(r5).xxxx);r2.w=nativeValue66.w;
vec4 nativeValue67=sourceMax((r5).zzzz,(r2).wwww);r2.w=nativeValue67.w;
vec4 nativeValue68=sourceMax((r2).wwww,uintBitsToFloat(uvec4(0x3f028f5cu,0x3f028f5cu,0x3f028f5cu,0x3f028f5cu)));r2.w=nativeValue68.w;
vec4 nativeValue69=log2((r2).wwww);r2.w=nativeValue69.w;
vec4 nativeValue70=floor((r2).wwww);r2.w=nativeValue70.w;
vec4 nativeValue71=((r2).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue71.z;
vec4 nativeValue72=uintBitsToFloat(uvec4(lessThan((r5).zzzz,(C_cb3[8]).xxxx))*0xffffffffu);r2.w=nativeValue72.w;
vec4 nativeValue73=exp2((r5).zzzz);r3.x=nativeValue73.x;
vec4 nativeValue74=((r3).xxxx)*((C_cb3[6]).xyzx);r6.xyz=nativeValue74.xyz;
vec4 nativeValue75=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue75.xyz;
vec4 nativeValue76=floor((r7).xyzx);r7.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma(-((r7).xyzx),(r6).xyzx,(r2).xyzx);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r2).xyzx)/((C_cb3[6]).xyzx);r2.xyz=nativeValue78.xyz;
vec4 nativeValue79=((r2).xyzx)/((C_cb3[3]).xyzx);r2.xyz=nativeValue79.xyz;
vec4 nativeValue80=((r2).xyzx)/((r3).xxxx);r2.xyz=nativeValue80.xyz;
vec4 nativeValue81=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue81.xy;
vec4 nativeValue82=fma((r2).xyzx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)),(r5).xyzx);r2.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r2).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.z=nativeValue83.z;
vec4 nativeValue84=((r2).xyxx)*((C_cb3[2]).xyxx);r5.xy=nativeValue84.xy;
vec4 nativeValue85=fma((r2).zzzz,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.w=nativeValue85.w;
vec4 nativeValue86=((r5).xywx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r2.xyz=nativeValue86.xyz;
vec4 nativeValue87=((r2).xyzx)/((C_cb3[4]).xyzx);r2.xyz=nativeValue87.xyz;
vec4 nativeValue88=(C_cb8[4]).zwzz;r5.xy=nativeValue88.xy;
vec4 nativeValue89=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.z=nativeValue89.z;
vec4 nativeValue90=mix((r5).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.xyz=nativeValue90.xyz;
vec4 nativeValue91=textureLod(C_t17_s3,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r6.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r0).zzzz)*((C_cb3[15]).xxxx);r0.z=nativeValue92.z;
vec4 nativeValue93=sourceSat(fma((r0).zzzz,uintBitsToFloat(uvec4(0x3fc00000u,0x3fc00000u,0x3fc00000u,0x3fc00000u)),(C_cb3[15]).yyyy));r0.z=nativeValue93.z;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r2.w=nativeValue94.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue95=textureLod(C_t17_s3,((r5).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=(-((r5).xyzw))+((r6).xyzw);r7.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=fma((r0).zzzz,(r7).xyzw,(r5).xyzw);r6.xyzw=nativeValue97.xyzw;
vec4 nativeValue98=(r6).xyzw;r5.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=(r6).xyzw;r7.xyzw=nativeValue99.xyzw;
}else{
vec4 nativeValue100=(r6).xyzw;r5.xyzw=nativeValue100.xyzw;
vec4 nativeValue101=(r6).xyzw;r7.xyzw=nativeValue101.xyzw;
}
vec4 nativeValue102=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue102.w;
vec4 nativeValue103=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r5.x=nativeValue103.x;
vec4 nativeValue104=vec4(dot(((r7).xyzw).xyzw,((r1).xyzw).xyzw));r5.y=nativeValue104.y;
vec4 nativeValue105=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r5.z=nativeValue105.z;
vec4 nativeValue106=sourceMax((r5).xyzx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=((C_cb8[6]).wwww)*((C_cb8[6]).wwww);r1.w=nativeValue107.w;
vec4 nativeValue108=sourceMax((r1).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r1.w=nativeValue108.w;
vec4 nativeValue109=log2((r1).wwww);r1.w=nativeValue109.w;
vec4 nativeValue110=((r1).wwww)*((C_cb0[122]).xxxx);r1.w=nativeValue110.w;
vec4 nativeValue111=exp2((r1).wwww);r1.w=nativeValue111.w;
vec4 nativeValue112=textureLod(C_t19_s2,((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r2.x=nativeValue112.x;
vec4 nativeValue113=((r2).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r2.x=nativeValue113.x;
vec4 nativeValue114=fma((r0).zzzz,(r2).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue114.z;
vec4 nativeValue115=sourceSat(vec4(dot(((C_cb0[120]).xyzx).xyz,((r1).xyzx).xyz)));r1.x=nativeValue115.x;
vec4 nativeValue116=((r1).wwww)*((C_cb0[119]).xxyz);r1.yzw=nativeValue116.yzw;
vec4 nativeValue117=((r0).zzzz)*((r1).yyzw);r1.yzw=nativeValue117.yzw;
vec4 nativeValue118=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue118.xyz;
vec4 nativeValue119=fma((r1).xyzx,uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x00000000u)),(r5).xyzx);r1.xyz=nativeValue119.xyz;
vec4 nativeValue120=((r1).xyzx)*((r4).xyzx);r1.xyz=nativeValue120.xyz;
vec4 nativeValue121=sourceSat(((r0).wwww)*((v0).zzzz));r0.z=nativeValue121.z;
vec4 nativeValue122=((r1).xyzx)*((C_cb13[1]).xxxx);r1.xyz=nativeValue122.xyz;
vec4 nativeValue123=vec4(dot((-((v2).xyzx)).xyz,(-((v2).xyzx)).xyz));r0.w=nativeValue123.w;
vec4 nativeValue124=sqrt((r0).wwww);r0.w=nativeValue124.w;
vec4 nativeValue125=sourceSat(fma((r0).wwww,(C_cb0[126]).xxxx,(C_cb0[126]).yyyy));r0.w=nativeValue125.w;
vec4 nativeValue126=texture(C_t11_s4,((r0).xyxx).xy).xyzw;r2.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=texture(C_t13_s4,((r0).xyxx).xy).xyzw;r4.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=((r2).xyzw)+(-((r4).xyzw));r2.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=fma((r0).wwww,(r2).xyzw,(r4).xyzw);r2.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=((r2).xyxz)*((C_cb8[5]).xyxz);r0.xyw=nativeValue130.xyw;
vec4 nativeValue131=fma((r2).wwww,(C_cb8[6]).xyxz,(r0).xyxw);r0.xyw=nativeValue131.xyw;
vec4 nativeValue132=((r0).xyxw)*((C_cb13[1]).xxxx);r0.xyw=nativeValue132.xyw;
vec4 nativeValue133=fma((r1).xyxz,(C_cb8[7]).xyxz,(r0).xyxw);r0.xyw=nativeValue133.xyw;
vec4 nativeValue134=(-((r3).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue134.x;
vec4 nativeValue135=((r0).zzzz)*((r1).xxxx);r1.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=(-((r3).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r2.x=nativeValue136.x;
vec4 nativeValue137=((r0).zzzz)*((r2).xxxx);r2.xyzw=nativeValue137.xyzw;
vec4 nativeValue138=((r0).xywx)*((r1).wwww);o0.xyz=nativeValue138.xyz;
vec4 nativeValue139=((r0).xywx)*((r2).xyzx);o1.xyz=nativeValue139.xyz;
vec4 nativeValue140=(r1).wwww;o0.w=nativeValue140.w;
vec4 nativeValue141=(r2).wwww;o1.w=nativeValue141.w;
vec4 nativeValue142=(r1).xyzw;o2.xyzw=nativeValue142.xyzw;
vec4 nativeValue143=(r2).xyzw;o3.xyzw=nativeValue143.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;v0.xyzw=(Native_TEXCOORD0).xyzw;v1.xyz=(Native_TEXCOORD1).xyz;v2.xyz=(Native_TEXCOORD2).xyz;v3.xyzw=(Native_TEXCOORD3).xyzw;v4.xyzw=(Native_TEXCOORD4).xyzw;v5.xy=(Native_TEXCOORD5).xy;v6.xyzw=(gl_FragCoord).xyzw;d2SourcePixel(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3);Native_SV_TARGET0.xyzw=o0.xyzw;Native_SV_TARGET1.xyzw=o1.xyzw;Native_SV_TARGET2.xyzw=o2.xyzw;Native_SV_TARGET3.xyzw=o3.xyzw;}
