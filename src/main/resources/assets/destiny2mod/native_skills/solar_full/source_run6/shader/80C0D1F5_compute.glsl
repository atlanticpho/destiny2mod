#version 430
layout(local_size_x=8,local_size_y=8,local_size_z=1)in;
uniform vec4 C_cb12[8];
uniform vec4 C_cb3[12];
layout(r32ui,binding=0)uniform uimage3D OriginalUav_u0;
layout(r32ui,binding=1)uniform uimage3D OriginalUav_u1;
layout(r32ui,binding=2)uniform uimage3D OriginalUav_u2;
uniform uvec4 C_u0_outOfBounds;
uvec4 sourceLoadUav_u0(uvec4 address){if(any(greaterThanEqual(address.xyz,uvec3(imageSize(OriginalUav_u0)))))return C_u0_outOfBounds;return imageLoad(OriginalUav_u0,ivec3(address.xyz));}
uniform uvec4 C_u1_outOfBounds;
uvec4 sourceLoadUav_u1(uvec4 address){if(any(greaterThanEqual(address.xyz,uvec3(imageSize(OriginalUav_u1)))))return C_u1_outOfBounds;return imageLoad(OriginalUav_u1,ivec3(address.xyz));}
uniform uvec4 C_u2_outOfBounds;
uvec4 sourceLoadUav_u2(uvec4 address){if(any(greaterThanEqual(address.xyz,uvec3(imageSize(OriginalUav_u2)))))return C_u2_outOfBounds;return imageLoad(OriginalUav_u2,ivec3(address.xyz));}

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

void d2SourceCompute(){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=((C_cb3[2]).zzzz)*((C_cb3[11]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb3[11]).xxxx))*0xffffffffu);r0.y=nativeValue1.y;
vec4 nativeValue2=fma((C_cb3[11]).xxxx,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r0.z=nativeValue2.z;
vec4 nativeValue3=mix((r0).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceUdiv(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))));r1.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(sourceUrem(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))));r2.x=nativeValue5.x;
vec4 nativeValue6=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).zzzz));r0.y=nativeValue6.y;
vec4 nativeValue7=((r0).xxxx)+((r0).yyyy);r0.x=nativeValue7.x;
vec4 nativeValue8=vec4(floatBitsToUint((r1).xxxx));r3.x=nativeValue8.x;
vec4 nativeValue9=vec4(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).yyyy));r3.y=nativeValue9.y;
vec4 nativeValue10=uintBitsToFloat(uvec4(equal(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(C_cb3[11]).xxxx))*0xffffffffu);r0.y=nativeValue10.y;
vec4 nativeValue11=((r0).xxxx)+((C_cb3[9]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=mix((r0).xxxx,(r0).zzzz,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.z=nativeValue12.z;
vec4 nativeValue13=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb3[8]).xxxx);r0.x=nativeValue13.x;
vec4 nativeValue14=((r3).zzzz)+(-((C_cb3[9]).xxxx));r0.y=nativeValue14.y;
vec4 nativeValue15=((r0).yyyy)/((C_cb3[2]).zzzz);r0.y=nativeValue15.y;
vec4 nativeValue16=floor((r0).yyyy);r0.y=nativeValue16.y;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xy=nativeValue17.xy;
vec4 nativeValue18=(C_cb3[9]).xxxx;r4.z=nativeValue18.z;
vec4 nativeValue19=((r3).xxyz)+(-((r4).xxyz));r1.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r1).yzwy)/((C_cb3[2]).xyzx);r4.xyz=nativeValue20.xyz;
vec4 nativeValue21=floor((r4).zzzz);r0.z=nativeValue21.z;
vec4 nativeValue22=fract((r4).zzzz);r4.w=nativeValue22.w;
vec4 nativeValue23=fma((r4).xxyw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r1).yyzw)*((C_cb3[3]).xxyz);r1.yzw=nativeValue24.yzw;
vec4 nativeValue25=exp2((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)*((C_cb3[6]).xyzx);r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).zzzz)*((C_cb3[7]).xxxx);r0.z=nativeValue27.z;
vec4 nativeValue28=((C_cb3[0]).xyzx)/((r4).xyzx);r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=floor((r5).xyzx);r5.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r4).xyzx)*((r5).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r1).yyzw,(r4).xxyz,(r5).xxyz);r1.yzw=nativeValue31.yzw;
vec4 nativeValue32=((r0).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.z=nativeValue32.z;
vec4 nativeValue33=uintBitsToFloat(uvec4(greaterThanEqual((r3).zzzz,(C_cb3[9]).xxxx))*0xffffffffu);r0.w=nativeValue33.w;
vec4 nativeValue34=uintBitsToFloat(uvec4(lessThan((r0).yyyy,(r0).xxxx))*0xffffffffu);r0.x=nativeValue34.x;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r0).xxxx))&(floatBitsToUint((r0).wwww)));r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).zzzz)*(-((C_cb12[6]).xyzx));r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma(-((r4).xyzx),uintBitsToFloat(uvec4(0x40a64817u,0x40a64817u,0x40a64817u,0x00000000u)),(C_cb12[7]).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r1).yzwy)+(-((r4).xyzx));r4.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r4).xyzx).xyz,(-((C_cb12[6]).xyzx)).xyz));r0.z=nativeValue39.z;
vec4 nativeValue40=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).zzzz))*0xffffffffu);r0.z=nativeValue40.z;
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r0).zzzz))&(floatBitsToUint((r0).xxxx)));r0.x=nativeValue41.x;
vec4 nativeValue42=exp2((r0).yyyy);r0.z=nativeValue42.z;
vec4 nativeValue43=((r1).yzwy)+(-((C_cb3[0]).xyzx));r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r4).xyzx)/((C_cb3[6]).xyzx);r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=(abs((r4).xyzx))/((C_cb3[3]).xyzx);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r4).xyzx)/((r0).zzzz);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue47.z;
vec4 nativeValue48=exp2((r5).zzzz);r0.y=nativeValue48.y;
vec4 nativeValue49=((r0).yyyy)*((C_cb3[6]).xyzx);r6.xyz=nativeValue49.xyz;
vec4 nativeValue50=((C_cb3[0]).xyzx)/((r6).xyzx);r7.xyz=nativeValue50.xyz;
vec4 nativeValue51=floor((r7).xyzx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma(-((r7).xxyz),(r6).xxyz,(r1).yyzw);r1.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r1).yyzw)/((C_cb3[6]).xxyz);r1.yzw=nativeValue53.yzw;
vec4 nativeValue54=((r1).yyzw)/((C_cb3[3]).xxyz);r1.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r1).yyzw)/((r0).yyyy);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u));r5.xy=nativeValue56.xy;
vec4 nativeValue57=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),(r5).xxyz);r0.yzw=nativeValue57.yzw;
vec4 nativeValue58=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).yzyy)*((C_cb3[2]).xyxx);r5.xy=nativeValue59.xy;
vec4 nativeValue60=fma((r0).wwww,(C_cb3[2]).zzzz,(C_cb3[9]).xxxx);r5.z=nativeValue60.z;
vec4 nativeValue61=(uintBitsToFloat(uvec4(0x00000000u,0x40a00000u,0x40a00000u,0x40a00000u)))/((C_cb3[3]).xxyz);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=(-((r0).yyzw))+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=(-((r0).yyzw))+(abs((r4).xxyz));r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r0).yyzw)*((C_cb3[3]).xxyz);r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.yzw=nativeValue65.yzw;
vec4 nativeValue66=sourceMax((r0).wwww,(r0).zzzz);r0.z=nativeValue66.z;
vec4 nativeValue67=sourceSat(sourceMax((r0).zzzz,(r0).yyyy));r5.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue68.w;
vec4 nativeValue69=mix((r3).xyzw,(r5).xyzw,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).wwww))*0xffffffffu);r1.y=nativeValue70.y;
if(floatBitsToUint((r1).yyyy).x!=0u){
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r0).zzzz,(C_cb3[4]).zzzz))*0xffffffffu);r1.y=nativeValue71.y;
if(floatBitsToUint((r1).yyyy).x!=0u){
vec4 nativeValue72=fract((r0).xxyz);r1.yzw=nativeValue72.yzw;
vec4 nativeValue73=sourceMin((r0).xyxz,(C_cb3[4]).xyxz);r3.xyw=nativeValue73.xyw;
vec4 nativeValue74=uintBitsToFloat(sourceFtou((r3).xxyw));r4.yzw=nativeValue74.yzw;
vec4 nativeValue75=uintBitsToFloat(floatBitsToUint((r4).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r4.x=nativeValue75.x;
vec4 nativeValue76=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r4).xzww)).xyzw);r3.x=nativeValue76.x;
vec4 nativeValue77=vec4(floatBitsToUint((r3).xxxx));r3.x=nativeValue77.x;
vec4 nativeValue78=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r4).xzww)).yxzw);r3.y=nativeValue78.y;
vec4 nativeValue79=vec4(floatBitsToUint((r3).yyyy));r3.y=nativeValue79.y;
vec4 nativeValue80=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r4).xzww)).yzwx);r3.w=nativeValue80.w;
vec4 nativeValue81=vec4(floatBitsToUint((r3).wwww));r3.w=nativeValue81.w;
vec4 nativeValue82=((r0).xyzx)+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r4.xyz=nativeValue82.xyz;
vec4 nativeValue83=sourceMin((r4).xyzx,(C_cb3[4]).xyzx);r4.xyz=nativeValue83.xyz;
vec4 nativeValue84=uintBitsToFloat(sourceFtou((r4).xxyz));r4.yzw=nativeValue84.yzw;
vec4 nativeValue85=uintBitsToFloat(floatBitsToUint((r4).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r4.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r4).xzww)).yxzw);r4.y=nativeValue86.y;
vec4 nativeValue87=vec4(floatBitsToUint((r4).yyyy));r4.y=nativeValue87.y;
vec4 nativeValue88=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r4).xzww)).xyzw);r5.x=nativeValue88.x;
vec4 nativeValue89=vec4(floatBitsToUint((r5).xxxx));r5.x=nativeValue89.x;
vec4 nativeValue90=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r4).xzww)).xyzw);r4.x=nativeValue90.x;
vec4 nativeValue91=vec4(floatBitsToUint((r4).xxxx));r4.x=nativeValue91.x;
vec4 nativeValue92=((r0).xxyz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u)));r5.yzw=nativeValue92.yzw;
vec4 nativeValue93=sourceMin((r5).yyzw,(C_cb3[4]).xxyz);r5.yzw=nativeValue93.yzw;
vec4 nativeValue94=uintBitsToFloat(sourceFtou((r5).yyzw));r6.yzw=nativeValue94.yzw;
vec4 nativeValue95=uintBitsToFloat(floatBitsToUint((r6).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r6.x=nativeValue95.x;
vec4 nativeValue96=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r6).xzww)).yzxw);r4.z=nativeValue96.z;
vec4 nativeValue97=vec4(floatBitsToUint((r4).zzzz));r4.z=nativeValue97.z;
vec4 nativeValue98=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r6).xzww)).yzwx);r4.w=nativeValue98.w;
vec4 nativeValue99=vec4(floatBitsToUint((r4).wwww));r4.w=nativeValue99.w;
vec4 nativeValue100=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r6).xzww)).yxzw);r5.y=nativeValue100.y;
vec4 nativeValue101=vec4(floatBitsToUint((r5).yyyy));r5.y=nativeValue101.y;
vec4 nativeValue102=((r0).xyzx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u)));r6.xyz=nativeValue102.xyz;
vec4 nativeValue103=sourceMin((r6).xyzx,(C_cb3[4]).xyzx);r6.xyz=nativeValue103.xyz;
vec4 nativeValue104=uintBitsToFloat(sourceFtou((r6).xxyz));r6.yzw=nativeValue104.yzw;
vec4 nativeValue105=uintBitsToFloat(floatBitsToUint((r6).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r6.x=nativeValue105.x;
vec4 nativeValue106=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r6).xzww)).yzxw);r5.z=nativeValue106.z;
vec4 nativeValue107=vec4(floatBitsToUint((r5).zzzz));r5.z=nativeValue107.z;
vec4 nativeValue108=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r6).xzww)).yzwx);r5.w=nativeValue108.w;
vec4 nativeValue109=vec4(floatBitsToUint((r5).wwww));r5.w=nativeValue109.w;
vec4 nativeValue110=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r6).xzww)).xyzw);r6.x=nativeValue110.x;
vec4 nativeValue111=vec4(floatBitsToUint((r6).xxxx));r6.x=nativeValue111.x;
vec4 nativeValue112=((r0).xxyz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x3f800000u)));r6.yzw=nativeValue112.yzw;
vec4 nativeValue113=sourceMin((r6).yyzw,(C_cb3[4]).xxyz);r6.yzw=nativeValue113.yzw;
vec4 nativeValue114=uintBitsToFloat(sourceFtou((r6).yyzw));r7.yzw=nativeValue114.yzw;
vec4 nativeValue115=uintBitsToFloat(floatBitsToUint((r7).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r7.x=nativeValue115.x;
vec4 nativeValue116=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r7).xzww)).yxzw);r6.y=nativeValue116.y;
vec4 nativeValue117=vec4(floatBitsToUint((r6).yyyy));r6.y=nativeValue117.y;
vec4 nativeValue118=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r7).xzww)).yzxw);r6.z=nativeValue118.z;
vec4 nativeValue119=vec4(floatBitsToUint((r6).zzzz));r6.z=nativeValue119.z;
vec4 nativeValue120=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r7).xzww)).yzwx);r6.w=nativeValue120.w;
vec4 nativeValue121=vec4(floatBitsToUint((r6).wwww));r6.w=nativeValue121.w;
vec4 nativeValue122=((r0).xyzx)+(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x3f800000u,0x00000000u)));r7.xyz=nativeValue122.xyz;
vec4 nativeValue123=sourceMin((r7).xyzx,(C_cb3[4]).xyzx);r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat(sourceFtou((r7).xxyz));r7.yzw=nativeValue124.yzw;
vec4 nativeValue125=uintBitsToFloat(floatBitsToUint((r7).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r7.x=nativeValue125.x;
vec4 nativeValue126=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r7).xzww)).yxzw);r7.y=nativeValue126.y;
vec4 nativeValue127=vec4(floatBitsToUint((r7).yyyy));r7.y=nativeValue127.y;
vec4 nativeValue128=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r7).xzww)).xyzw);r8.x=nativeValue128.x;
vec4 nativeValue129=vec4(floatBitsToUint((r8).xxxx));r8.x=nativeValue129.x;
vec4 nativeValue130=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r7).xzww)).xyzw);r7.x=nativeValue130.x;
vec4 nativeValue131=vec4(floatBitsToUint((r7).xxxx));r7.x=nativeValue131.x;
vec4 nativeValue132=((r0).xxyz)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f800000u,0x3f800000u)));r8.yzw=nativeValue132.yzw;
vec4 nativeValue133=sourceMin((r8).yyzw,(C_cb3[4]).xxyz);r8.yzw=nativeValue133.yzw;
vec4 nativeValue134=uintBitsToFloat(sourceFtou((r8).yyzw));r9.yzw=nativeValue134.yzw;
vec4 nativeValue135=uintBitsToFloat(floatBitsToUint((r9).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r9.x=nativeValue135.x;
vec4 nativeValue136=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r9).xzww)).yzxw);r7.z=nativeValue136.z;
vec4 nativeValue137=vec4(floatBitsToUint((r7).zzzz));r7.z=nativeValue137.z;
vec4 nativeValue138=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r9).xzww)).yzwx);r7.w=nativeValue138.w;
vec4 nativeValue139=vec4(floatBitsToUint((r7).wwww));r7.w=nativeValue139.w;
vec4 nativeValue140=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r9).xzww)).yxzw);r8.y=nativeValue140.y;
vec4 nativeValue141=vec4(floatBitsToUint((r8).yyyy));r8.y=nativeValue141.y;
vec4 nativeValue142=((r0).xyzx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)));r0.xyz=nativeValue142.xyz;
vec4 nativeValue143=sourceMin((r0).xyzx,(C_cb3[4]).xyzx);r0.xyz=nativeValue143.xyz;
vec4 nativeValue144=uintBitsToFloat(sourceFtou((r0).xxyz));r9.yzw=nativeValue144.yzw;
vec4 nativeValue145=uintBitsToFloat(floatBitsToUint((r9).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r9.x=nativeValue145.x;
vec4 nativeValue146=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r9).xzww)).xyzw);r0.x=nativeValue146.x;
vec4 nativeValue147=vec4(floatBitsToUint((r0).xxxx));r0.x=nativeValue147.x;
vec4 nativeValue148=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r9).xzww)).yxzw);r0.y=nativeValue148.y;
vec4 nativeValue149=vec4(floatBitsToUint((r0).yyyy));r0.y=nativeValue149.y;
vec4 nativeValue150=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r9).xzww)).yzxw);r0.z=nativeValue150.z;
vec4 nativeValue151=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue151.z;
vec4 nativeValue152=(-((r3).wxww))+((r4).xyxx);r4.xy=nativeValue152.xy;
vec4 nativeValue153=fma((r1).yyyy,(r4).yyyy,(r3).xxxx);r3.x=nativeValue153.x;
vec4 nativeValue154=(-((r3).yyyy))+((r5).xxxx);r4.y=nativeValue154.y;
vec4 nativeValue155=fma((r1).yyyy,(r4).yyyy,(r3).yyyy);r3.y=nativeValue155.y;
vec4 nativeValue156=fma((r1).yyyy,(r4).xxxx,(r3).wwww);r3.w=nativeValue156.w;
vec4 nativeValue157=(-((r4).zwzz))+((r5).zwzz);r4.xy=nativeValue157.xy;
vec4 nativeValue158=fma((r1).yyyy,(r4).xxxx,(r4).zzzz);r4.x=nativeValue158.x;
vec4 nativeValue159=fma((r1).yyyy,(r4).yyyy,(r4).wwww);r4.y=nativeValue159.y;
vec4 nativeValue160=(-((r5).yyyy))+((r6).xxxx);r4.z=nativeValue160.z;
vec4 nativeValue161=fma((r1).yyyy,(r4).zzzz,(r5).yyyy);r4.z=nativeValue161.z;
vec4 nativeValue162=(-((r6).yyyy))+((r7).yyyy);r4.w=nativeValue162.w;
vec4 nativeValue163=fma((r1).yyyy,(r4).wwww,(r6).yyyy);r4.w=nativeValue163.w;
vec4 nativeValue164=(-((r6).zzzz))+((r8).xxxx);r5.x=nativeValue164.x;
vec4 nativeValue165=fma((r1).yyyy,(r5).xxxx,(r6).zzzz);r5.x=nativeValue165.x;
vec4 nativeValue166=(-((r6).wwww))+((r7).xxxx);r5.y=nativeValue166.y;
vec4 nativeValue167=fma((r1).yyyy,(r5).yyyy,(r6).wwww);r5.y=nativeValue167.y;
vec4 nativeValue168=(-((r7).zwzz))+((r0).xyxx);r0.xy=nativeValue168.xy;
vec4 nativeValue169=fma((r1).yyyy,(r0).xxxx,(r7).zzzz);r0.x=nativeValue169.x;
vec4 nativeValue170=fma((r1).yyyy,(r0).yyyy,(r7).wwww);r0.y=nativeValue170.y;
vec4 nativeValue171=(-((r8).yyyy))+((r0).zzzz);r0.z=nativeValue171.z;
vec4 nativeValue172=fma((r1).yyyy,(r0).zzzz,(r8).yyyy);r0.z=nativeValue172.z;
vec4 nativeValue173=(-((r3).xxxx))+((r4).xxxx);r1.y=nativeValue173.y;
vec4 nativeValue174=fma((r1).zzzz,(r1).yyyy,(r3).xxxx);r1.y=nativeValue174.y;
vec4 nativeValue175=(-((r3).yyyy))+((r4).yyyy);r3.x=nativeValue175.x;
vec4 nativeValue176=fma((r1).zzzz,(r3).xxxx,(r3).yyyy);r3.x=nativeValue176.x;
vec4 nativeValue177=(-((r3).wwww))+((r4).zzzz);r3.y=nativeValue177.y;
vec4 nativeValue178=fma((r1).zzzz,(r3).yyyy,(r3).wwww);r3.y=nativeValue178.y;
vec4 nativeValue179=(-((r4).wwww))+((r0).xxxx);r0.x=nativeValue179.x;
vec4 nativeValue180=fma((r1).zzzz,(r0).xxxx,(r4).wwww);r0.x=nativeValue180.x;
vec4 nativeValue181=(-((r5).xxyx))+((r0).yyzy);r0.yz=nativeValue181.yz;
vec4 nativeValue182=fma((r1).zzzz,(r0).yyyy,(r5).xxxx);r0.y=nativeValue182.y;
vec4 nativeValue183=fma((r1).zzzz,(r0).zzzz,(r5).yyyy);r0.z=nativeValue183.z;
vec4 nativeValue184=(-((r1).yyyy))+((r0).xxxx);r0.x=nativeValue184.x;
vec4 nativeValue185=fma((r1).wwww,(r0).xxxx,(r1).yyyy);r4.x=nativeValue185.x;
vec4 nativeValue186=(-((r3).xxxx))+((r0).yyyy);r0.x=nativeValue186.x;
vec4 nativeValue187=fma((r1).wwww,(r0).xxxx,(r3).xxxx);r4.y=nativeValue187.y;
vec4 nativeValue188=(-((r3).yyyy))+((r0).zzzz);r0.x=nativeValue188.x;
vec4 nativeValue189=fma((r1).wwww,(r0).xxxx,(r3).yyyy);r4.z=nativeValue189.z;
}else{
vec4 nativeValue190=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue190.yzw;
vec4 nativeValue191=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r2).xwww)).xyzw);r0.x=nativeValue191.x;
vec4 nativeValue192=vec4(floatBitsToUint((r0).xxxx));r4.x=nativeValue192.x;
vec4 nativeValue193=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r2).xwww)).xyzw);r0.x=nativeValue193.x;
vec4 nativeValue194=vec4(floatBitsToUint((r0).xxxx));r4.y=nativeValue194.y;
vec4 nativeValue195=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r2).xyzw)).xyzw);r0.x=nativeValue195.x;
vec4 nativeValue196=vec4(floatBitsToUint((r0).xxxx));r4.z=nativeValue196.z;
}
}else{
vec4 nativeValue197=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xyz=nativeValue197.xyz;
}
vec4 nativeValue198=uintBitsToFloat(floatBitsToUint((r1).xxxx)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r2).xxxx));r1.x=nativeValue198.x;
vec4 nativeValue199=uintBitsToFloat(sourceFtou((r3).zzzz));r1.zw=nativeValue199.zw;
vec4 nativeValue200=(uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).yyyy;r1.y=nativeValue200.y;
vec4 nativeValue201=uintBitsToFloat(sourceLoadUav_u0(floatBitsToUint((r1).xyww)).xyzw);r0.x=nativeValue201.x;
vec4 nativeValue202=vec4(floatBitsToUint((r0).xxxx));r0.x=nativeValue202.x;
vec4 nativeValue203=(-((r0).xxxx))+((r4).xxxx);r0.y=nativeValue203.y;
vec4 nativeValue204=fma((r0).wwww,(r0).yyyy,(r0).xxxx);r0.x=nativeValue204.x;
vec4 nativeValue205=uintBitsToFloat(sourceLoadUav_u1(floatBitsToUint((r1).xyww)).yxzw);r0.y=nativeValue205.y;
vec4 nativeValue206=vec4(floatBitsToUint((r0).yyyy));r0.y=nativeValue206.y;
vec4 nativeValue207=(-((r0).yyyy))+((r4).yyyy);r0.z=nativeValue207.z;
vec4 nativeValue208=fma((r0).wwww,(r0).zzzz,(r0).yyyy);r0.y=nativeValue208.y;
vec4 nativeValue209=uintBitsToFloat(sourceLoadUav_u2(floatBitsToUint((r1).xyww)).yzxw);r0.z=nativeValue209.z;
vec4 nativeValue210=vec4(floatBitsToUint((r0).zzzz));r0.z=nativeValue210.z;
vec4 nativeValue211=(-((r0).zzzz))+((r4).zzzz);r2.x=nativeValue211.x;
vec4 nativeValue212=fma((r0).wwww,(r2).xxxx,(r0).zzzz);r0.z=nativeValue212.z;
vec4 nativeValue213=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue213.x;
uvec3 nativeUavAddress214=(floatBitsToUint((r1).xyww)).xyz;
if(all(lessThan(nativeUavAddress214,uvec3(imageSize(OriginalUav_u0)))))imageStore(OriginalUav_u0,ivec3(nativeUavAddress214),floatBitsToUint((r0).xxxx));
vec4 nativeValue215=uintBitsToFloat(sourceFtou((r0).yyyy));r0.x=nativeValue215.x;
uvec3 nativeUavAddress216=(floatBitsToUint((r1).xyww)).xyz;
if(all(lessThan(nativeUavAddress216,uvec3(imageSize(OriginalUav_u1)))))imageStore(OriginalUav_u1,ivec3(nativeUavAddress216),floatBitsToUint((r0).xxxx));
vec4 nativeValue217=uintBitsToFloat(sourceFtou((r0).zzzz));r0.x=nativeValue217.x;
uvec3 nativeUavAddress218=(floatBitsToUint((r1).xyzw)).xyz;
if(all(lessThan(nativeUavAddress218,uvec3(imageSize(OriginalUav_u2)))))imageStore(OriginalUav_u2,ivec3(nativeUavAddress218),floatBitsToUint((r0).xxxx));
return;
}

void main(){d2SourceCompute();}
