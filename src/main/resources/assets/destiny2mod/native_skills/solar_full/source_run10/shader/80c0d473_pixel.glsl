#version 430
uniform vec4 C_cb0[9];
uniform vec4 C_cb13[6];
uniform sampler2D C_t1_s1;
uniform sampler2D C_t2_s2;
uniform usampler2D C_t0_load;uniform int C_t0_mipCount;uniform uvec4 C_t0_outOfBounds;
uvec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

float sourceMin(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a<b?a:b;}
float sourceMax(float a,float b){if(isnan(a))return b;if(isnan(b))return a;return a>=b?a:b;}
vec4 sourceMin(vec4 a,vec4 b){return vec4(sourceMin(a.x,b.x),sourceMin(a.y,b.y),sourceMin(a.z,b.z),sourceMin(a.w,b.w));}
vec4 sourceMax(vec4 a,vec4 b){return vec4(sourceMax(a.x,b.x),sourceMax(a.y,b.y),sourceMax(a.z,b.z),sourceMax(a.w,b.w));}
vec4 sourceSat(vec4 a){return sourceMin(vec4(1.0),sourceMax(vec4(0.0),a));}
int sourceFtoi(float a){if(isnan(a))return 0;if(a>=2147483648.0)return 2147483647;if(a<=-2147483648.0)return (-2147483647-1);return int(a);}
ivec4 sourceFtoi(vec4 a){return ivec4(sourceFtoi(a.x),sourceFtoi(a.y),sourceFtoi(a.z),sourceFtoi(a.w));}

void d2SourcePixel(vec4 v0,vec4 v1,out vec4 o0,out vec4 o1){
vec4 r0,r1,r2,r3,r4;
vec4 nativeValue0=((v0).xyxx)*((C_cb0[6]).zwzz);r0.xy=nativeValue0.xy;
vec4 nativeValue1=texture(C_t1_s1,((r0).xyxx).xy).xyzw;r1.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=(-((r1).zzzw))+((r1).xxxy);r0.zw=nativeValue2.zw;
vec4 nativeValue3=fma((r0).zwzz,(C_cb0[4]).xyxx,(r0).xyxx);r0.xy=nativeValue3.xy;
vec4 nativeValue4=fma((C_cb0[7]).zwzw,uintBitsToFloat(uvec4(0xbf2aaaabu,0xbf2aaaabu,0xbf2aaaabu,0x3f2aaaabu)),(r0).xyxy);r1.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=texture(C_t2_s2,((r1).xyxx).xy).xyzw;r2.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=texture(C_t2_s2,((r1).zwzz).xy).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r2).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r3.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r3).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue9.z;
vec4 nativeValue10=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue11.z;
vec4 nativeValue12=mix((C_cb0[5]).xyzw,(r2).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceMin((r2).xyzw,(C_cb13[5]).zzzz);r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((r1).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r3).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue18.z;
vec4 nativeValue19=mix((C_cb0[5]).xyzw,(r1).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r1.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceMin((r1).xyzw,(C_cb13[5]).zzzz);r1.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r1).xyzw)+((r2).xyzw);r1.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=fma((C_cb0[7]).zwzw,uintBitsToFloat(uvec4(0x3f2aaaabu,0xbf2aaaabu,0x3f2aaaabu,0x3f2aaaabu)),(r0).xyxy);r2.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=texture(C_t2_s2,((r2).xyxx).xy).xyzw;r3.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=texture(C_t2_s2,((r2).zwzz).xy).xyzw;r2.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r3).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r4.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r4).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r4.xyzw=nativeValue26.xyzw;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r4).yyyy))&(floatBitsToUint((r4).xxxx)));r0.z=nativeValue27.z;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r4).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue28.z;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r4).wwww))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue29.z;
vec4 nativeValue30=mix((C_cb0[5]).xyzw,(r3).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r3.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=sourceMin((r3).xyzw,(C_cb13[5]).zzzz);r3.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r1).xyzw)+((r3).xyzw);r1.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r2).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r3.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r3).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r3.xyzw=nativeValue34.xyzw;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r3).yyyy))&(floatBitsToUint((r3).xxxx)));r0.z=nativeValue35.z;
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r3).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue36.z;
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r3).wwww))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue37.z;
vec4 nativeValue38=mix((C_cb0[5]).xyzw,(r2).xyzw,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r2.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=sourceMin((r2).xyzw,(C_cb13[5]).zzzz);r2.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r1).xyzw)+((r2).xyzw);r1.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=((r1).xyzw)*(uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r1.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=uintBitsToFloat((floatBitsToUint((r1).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))));r2.xyzw=nativeValue42.xyzw;
vec4 nativeValue43=uintBitsToFloat(uvec4(notEqual(floatBitsToUint((r2).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x7f800000u,0x7f800000u,0x7f800000u,0x7f800000u)))))*0xffffffffu);r2.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint((r2).xxxx)));r0.z=nativeValue44.z;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r2).zzzz))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue45.z;
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r2).wwww))&(floatBitsToUint((r0).zzzz)));r0.z=nativeValue46.z;
vec4 nativeValue47=mix((C_cb0[5]).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r2).xyzx).xyz,(uintBitsToFloat(uvec4(0x3e99999au,0x3f170a3du,0x3de147aeu,0x00000000u))).xyz));r0.z=nativeValue48.z;
vec4 nativeValue49=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue49.w;
vec4 nativeValue50=((r0).zzzz)*((C_cb0[8]).yyyy);r1.w=nativeValue50.w;
vec4 nativeValue51=(r0).zzzz;o0.w=nativeValue51.w;
vec4 nativeValue52=fma((r0).wwww,(C_cb0[8]).xxxx,(r1).wwww);r0.z=nativeValue52.z;
vec4 nativeValue53=((r0).zzzz)+((C_cb0[8]).zzzz);r0.z=nativeValue53.z;
vec4 nativeValue54=((r0).zzzz)*((r2).xyzx);o0.xyz=nativeValue54.xyz;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue55.zw;
vec4 nativeValue56=fma((r0).xyxy,(C_cb0[1]).xyxy,uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x3f800000u,0x3f800000u)));r3.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=intBitsToFloat(sourceFtoi((r3).xwxy));r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=intBitsToFloat(sourceFtoi((r3).zwzy));r3.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=(r4).zwzz;r2.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r2).xyzw)).xzyw);r0.z=nativeValue60.z;
vec4 nativeValue61=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue61.z;
vec4 nativeValue62=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).zzzz))*0xffffffffu);r0.z=nativeValue63.z;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue64.zw;
vec4 nativeValue65=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r4).xyzw)).xzwy);r0.w=nativeValue65.w;
vec4 nativeValue66=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue66.w;
vec4 nativeValue67=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).wwww))|(floatBitsToUint((r0).zzzz)));r0.z=nativeValue69.z;
vec4 nativeValue70=(r3).zwzz;r2.xy=nativeValue70.xy;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue71.zw;
vec4 nativeValue72=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r2).xyzw)).xzwy);r0.w=nativeValue72.w;
vec4 nativeValue73=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue73.w;
vec4 nativeValue74=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue74.w;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue75.w;
vec4 nativeValue76=uintBitsToFloat((floatBitsToUint((r0).wwww))|(floatBitsToUint((r0).zzzz)));r0.z=nativeValue76.z;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue77.zw;
vec4 nativeValue78=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r3).xyzw)).xzwy);r0.w=nativeValue78.w;
vec4 nativeValue79=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue79.w;
vec4 nativeValue80=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).wwww))|(floatBitsToUint((r0).zzzz)));r0.z=nativeValue82.z;
vec4 nativeValue83=fma((r0).xyxy,(C_cb0[1]).xyxy,uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0x00000000u,0x3f800000u)));r2.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=intBitsToFloat(sourceFtoi((r2).zwxy));r2.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=(r2).zwzz;r3.xy=nativeValue85.xy;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue86.zw;
vec4 nativeValue87=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r3).xyzw)).xzwy);r0.w=nativeValue87.w;
vec4 nativeValue88=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue88.w;
vec4 nativeValue89=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue90.w;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).wwww))|(floatBitsToUint((r0).zzzz)));r0.z=nativeValue91.z;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue92.zw;
vec4 nativeValue93=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r2).xyzw)).xzwy);r0.w=nativeValue93.w;
vec4 nativeValue94=vec4(floatBitsToUint((r0).wwww));r0.w=nativeValue94.w;
vec4 nativeValue95=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).wwww))*0xffffffffu);r0.w=nativeValue96.w;
vec4 nativeValue97=uintBitsToFloat((floatBitsToUint((r0).wwww))|(floatBitsToUint((r0).zzzz)));r0.z=nativeValue97.z;
vec4 nativeValue98=fma((r0).xyxy,(C_cb0[1]).xyxy,uintBitsToFloat(uvec4(0xbf800000u,0x00000000u,0x3f800000u,0x00000000u)));r2.xyzw=nativeValue98.xyzw;
vec4 nativeValue99=((r0).xyxx)*((C_cb0[1]).xyxx);r0.xy=nativeValue99.xy;
vec4 nativeValue100=intBitsToFloat(sourceFtoi((r0).xyxx));r3.xy=nativeValue100.xy;
vec4 nativeValue101=intBitsToFloat(sourceFtoi((r2).zwxy));r2.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=(r2).zwzz;r4.xy=nativeValue102.xy;
vec4 nativeValue103=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.zw=nativeValue103.zw;
vec4 nativeValue104=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r4).xyzw)).yxzw);r0.x=nativeValue104.x;
vec4 nativeValue105=vec4(floatBitsToUint((r0).xxxx));r0.x=nativeValue105.x;
vec4 nativeValue106=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue106.x;
vec4 nativeValue107=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue107.x;
vec4 nativeValue108=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).zzzz)));r0.x=nativeValue108.x;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue109.zw;
vec4 nativeValue110=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r2).xyzw)).xyzw);r0.y=nativeValue110.y;
vec4 nativeValue111=vec4(floatBitsToUint((r0).yyyy));r0.y=nativeValue111.y;
vec4 nativeValue112=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue112.y;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue114.x;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.zw=nativeValue115.zw;
vec4 nativeValue116=uintBitsToFloat(sourceLoad_t0(floatBitsToUint((r3).xyzw)).xyzw);r0.y=nativeValue116.y;
vec4 nativeValue117=vec4(floatBitsToUint((r0).yyyy));r0.y=nativeValue117.y;
vec4 nativeValue118=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.y=nativeValue118.y;
vec4 nativeValue119=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x43000000u,0x43000000u,0x43000000u,0x43000000u)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue119.y;
vec4 nativeValue120=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue120.x;
vec4 nativeValue121=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o1.w=nativeValue121.w;
vec4 nativeValue122=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[3]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.x=nativeValue122.x;
vec4 nativeValue123=((r0).xxxx)*((r1).xyzx);o1.xyz=nativeValue123.xyz;
return;
}

in vec4 Native_TEXCOORD0;
layout(location=0) out vec4 Native_SV_TARGET0;
layout(location=1) out vec4 Native_SV_TARGET1;
void main(){vec4 o0;vec4 o1;d2SourcePixel(gl_FragCoord,Native_TEXCOORD0,o0,o1);Native_SV_TARGET0=o0;Native_SV_TARGET1=o1;}
