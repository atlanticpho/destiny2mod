#version 430
layout(local_size_x=8,local_size_y=8,local_size_z=1)in;
const uvec4 OriginalImmediateBits[6]=uvec4[6](uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u),uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0xbf800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0xbf800000u,0x00000000u));
vec4 C_icb[6];
uniform vec4 C_cb0[37];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb3[10];
layout(r32ui,binding=0)uniform uimage3D OriginalUav_u0;
layout(r32ui,binding=1)uniform uimage3D OriginalUav_u1;
layout(r32ui,binding=2)uniform uimage3D OriginalUav_u2;
uniform sampler2D C_t0_s1;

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
for(int nativeImmediateIndex=0;nativeImmediateIndex<6;nativeImmediateIndex++)C_icb[nativeImmediateIndex]=uintBitsToFloat(OriginalImmediateBits[nativeImmediateIndex]);
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10;
vec4 nativeValue0=uintBitsToFloat(sourceFtou((C_cb0[36]).xyzx));r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=uintBitsToFloat((floatBitsToUint((r0).xxyz))+(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxyz)));r0.yzw=nativeValue1.yzw;
vec4 nativeValue2=uintBitsToFloat(sourceFtou((C_cb3[5]).xyzx));r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((r0).yzwy),floatBitsToUint((r1).xyzx)))*0xffffffffu);r1.xyz=nativeValue3.xyz;
vec4 nativeValue4=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r1).zzzz))&(floatBitsToUint((r1).xxxx)));r1.x=nativeValue5.x;
if(floatBitsToUint((r1).xxxx).x!=0u){
if(floatBitsToUint((r0).wwww).x==0u){
vec4 nativeValue6=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yzyy))));r1.xy=nativeValue6.xy;
vec4 nativeValue7=((r1).xyxx)/((C_cb3[4]).xyxx);r1.xy=nativeValue7.xy;
vec4 nativeValue8=((r1).xyxx)*((C_cb12[12]).xyxx);r1.xy=nativeValue8.xy;
vec4 nativeValue9=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3d000000u,0x3d000000u,0x00000000u,0x00000000u)));r1.xy=nativeValue9.xy;
vec4 nativeValue10=textureLod(C_t0_s1,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=floor(abs((r1).wwww));r2.x=nativeValue11.x;
vec4 nativeValue12=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r2.y=nativeValue12.y;
vec4 nativeValue13=uintBitsToFloat(uvec4(greaterThanEqual(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).xxxx))*0xffffffffu);r2.x=nativeValue13.x;
vec4 nativeValue14=mix((r2).yyyy,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r2.x=nativeValue14.x;
vec4 nativeValue15=uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu));r2.y=nativeValue15.y;
}else{
vec4 nativeValue16=uintBitsToFloat(sourceFtou((C_cb3[9]).xxxx));r2.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.xy=nativeValue17.xy;
vec4 nativeValue18=uintBitsToFloat(uvec4(0u)-floatBitsToUint((r2).zzzz));r3.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat((floatBitsToUint((r0).yzwy))+(floatBitsToUint((r3).xyzx)));r3.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(floatBitsToUint((r3).xyzx));r3.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r3).xyzx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0x00000000u)));r3.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r3).xyzx)/((C_cb3[2]).xyzx);r3.xyz=nativeValue22.xyz;
vec4 nativeValue23=floor((r3).zzzz);r2.z=nativeValue23.z;
vec4 nativeValue24=fract((r3).zzzz);r3.w=nativeValue24.w;
vec4 nativeValue25=fma((r3).xywx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r3.xyz=nativeValue25.xyz;
vec4 nativeValue26=((r3).xyzx)*((C_cb3[3]).xyzx);r3.xyz=nativeValue26.xyz;
vec4 nativeValue27=exp2((r2).zzzz);r2.z=nativeValue27.z;
vec4 nativeValue28=((r2).zzzz)*((C_cb3[6]).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r2).zzzz)*((C_cb3[7]).xxxx);r2.z=nativeValue29.z;
vec4 nativeValue30=((C_cb3[0]).xyzx)/((r4).xyzx);r5.xyz=nativeValue30.xyz;
vec4 nativeValue31=floor((r5).xyzx);r5.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r4).xyzx)*((r5).xyzx);r5.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((r3).xyzx,(r4).xyzx,(r5).xyzx);r1.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue34.x;
vec4 nativeValue35=((r2).xxxx)*(-((C_cb12[6]).xyzx));r3.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma(-((r3).xyzx),uintBitsToFloat(uvec4(0x40a64817u,0x40a64817u,0x40a64817u,0x00000000u)),(C_cb12[7]).xyzx);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r1).xyzx)+(-((r3).xyzx));r3.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r3).xyzx).xyz,(-((C_cb12[6]).xyzx)).xyz));r2.z=nativeValue38.z;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r2).zzzz))*0xffffffffu);r2.y=nativeValue39.y;
vec4 nativeValue40=(r2).xxxx;r1.w=nativeValue40.w;
}
if(floatBitsToUint((r2).yyyy).x!=0u){
vec4 nativeValue41=((r1).xyzx)+(-((C_cb12[7]).xyzx));r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=vec4(dot(((C_cb0[7]).xyzw).xyzw,((C_cb0[8]).xyzw).xyzw));r2.y=nativeValue42.y;
vec4 nativeValue43=-((r2).yyyy);r3.w=nativeValue43.w;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue44.w;
vec4 nativeValue45=fma((C_cb0[19]).xxyz,(C_cb0[20]).xxxx,-((C_cb0[21]).xxyz));r2.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((C_cb0[23]).xyzx,(C_cb0[24]).xxxx,-((C_cb0[25]).xyzx));r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r5.w=nativeValue47.w;
vec4 nativeValue48=(C_cb0[8]).xyzx;r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=(r1).xyzx;r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue50.w;
for(;;){
vec4 nativeValue51=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r4).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))))))*0xffffffffu);r6.x=nativeValue51.x;
if(floatBitsToUint((r6).xxxx).x!=0u)break;
vec4 nativeValue52=((r2).xxxx)*((C_icb[int(floatBitsToInt(r4).w) + 0]).xyzx);r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=mix(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r6).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r6.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r5).xyzx)+((r6).xyzx);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=vec4(dot(((r5).xyzw).xyzw,((r3).xyzw).xyzw));r6.x=nativeValue55.x;
vec4 nativeValue56=sourceMax((r6).xxxx,-((C_cb0[9]).xxxx));r6.x=nativeValue56.x;
vec4 nativeValue57=sourceMin((r6).xxxx,(C_cb0[9]).xxxx);r6.x=nativeValue57.x;
vec4 nativeValue58=fma((C_cb0[8]).xyzx,(r6).xxxx,(C_cb0[7]).xyzx);r6.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r5).xyzx))+((r6).xyzx);r6.xyz=nativeValue59.xyz;
vec4 nativeValue60=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r6.w=nativeValue60.w;
vec4 nativeValue61=sqrt((r6).wwww);r6.w=nativeValue61.w;
vec4 nativeValue62=sourceSat(fma((r6).wwww,(C_cb0[26]).xxxx,(C_cb0[26]).yyyy));r7.x=nativeValue62.x;
vec4 nativeValue63=((r7).xxxx)*((r7).xxxx);r7.x=nativeValue63.x;
vec4 nativeValue64=mix((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.x=nativeValue64.x;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r7).xxxx))*0xffffffffu);r7.y=nativeValue65.y;
if(floatBitsToUint((r7).yyyy).x!=0u){
vec4 nativeValue66=((r6).xyzx)/((r6).wwww);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=sourceSat(fma((C_cb0[18]).yyyy,(r7).xxxx,(C_cb0[18]).xxxx));r6.w=nativeValue67.w;
vec4 nativeValue68=fma((r6).wwww,(r2).yyzw,(C_cb0[21]).xxyz);r7.yzw=nativeValue68.yzw;
vec4 nativeValue69=sourceSat(fma((C_cb0[22]).yyyy,(r7).xxxx,(C_cb0[22]).xxxx));r6.w=nativeValue69.w;
vec4 nativeValue70=fma((r6).wwww,(r4).xyzx,(C_cb0[25]).xyzx);r8.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r6.w=nativeValue71.w;
vec4 nativeValue72=inversesqrt((r6).wwww);r6.w=nativeValue72.w;
vec4 nativeValue73=((r5).xyzx)*((r6).wwww);r9.xyz=nativeValue73.xyz;
vec4 nativeValue74=sourceSat(vec4(dot(((C_icb[int(floatBitsToInt(r4).w) + 0]).xyzx).xyz,((r6).xyzx).xyz)));r8.w=nativeValue74.w;
vec4 nativeValue75=fma(-((r5).xyzx),(r6).wwww,(r6).xyzx);r10.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r6.w=nativeValue76.w;
vec4 nativeValue77=inversesqrt((r6).wwww);r6.w=nativeValue77.w;
vec4 nativeValue78=((r6).wwww)*((r10).xyzx);r10.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((C_icb[int(floatBitsToInt(r4).w) + 0]).xyzx).xyz,(-((r9).xyzx)).xyz));r6.w=nativeValue79.w;
vec4 nativeValue80=(abs((r6).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.w=nativeValue80.w;
vec4 nativeValue81=sourceSat(vec4(dot(((r6).xyzx).xyz,((r10).xyzx).xyz)));r6.x=nativeValue81.x;
vec4 nativeValue82=vec4(dot(((r6).xxxx).xy,((r6).xxxx).xy));r6.x=nativeValue82.x;
vec4 nativeValue83=(-((r8).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue83.y;
vec4 nativeValue84=((r6).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r6.x=nativeValue84.x;
vec4 nativeValue85=((r6).yyyy)*((r6).yyyy);r6.z=nativeValue85.z;
vec4 nativeValue86=((r6).zzzz)*((r6).zzzz);r6.z=nativeValue86.z;
vec4 nativeValue87=((r6).zzzz)*((r6).yyyy);r6.y=nativeValue87.y;
vec4 nativeValue88=fma((r6).xxxx,(r6).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue88.y;
vec4 nativeValue89=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.z=nativeValue89.z;
vec4 nativeValue90=((r6).zzzz)*((r6).zzzz);r6.w=nativeValue90.w;
vec4 nativeValue91=((r6).wwww)*((r6).wwww);r6.w=nativeValue91.w;
vec4 nativeValue92=((r6).wwww)*((r6).zzzz);r6.z=nativeValue92.z;
vec4 nativeValue93=fma((r6).xxxx,(r6).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.x=nativeValue93.x;
vec4 nativeValue94=((r6).xxxx)*((r6).yyyy);r6.x=nativeValue94.x;
vec4 nativeValue95=((r8).wwww)*((r6).xxxx);r6.x=nativeValue95.x;
vec4 nativeValue96=((r6).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r6.x=nativeValue96.x;
vec4 nativeValue97=fma((r6).xxxx,(r8).xyzx,(r7).yzwy);r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=((r7).xxxx)*((r6).xyzx);r6.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r6).xyzx)*((C_cb0[28]).xxxx);r6.xyz=nativeValue99.xyz;
vec4 nativeValue100=((r6).xyzx)/((C_cb13[1]).xxxx);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r6.w=nativeValue101.w;
vec4 nativeValue102=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r6).wwww))*0xffffffffu);r6.w=nativeValue102.w;
if(floatBitsToUint((r6).wwww).x!=0u){
vec4 nativeValue103=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r4).wwww));r0.x=nativeValue103.x;
vec4 nativeValue104=((r6).xyzx)*(uintBitsToFloat(uvec4(0x4b000000u,0x4b000000u,0x4b000000u,0x00000000u)));r6.xyz=nativeValue104.xyz;
vec4 nativeValue105=uintBitsToFloat(sourceFtou((r6).xyzx));r6.xyz=nativeValue105.xyz;
uvec3 nativeAtomicAddress106=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress106,uvec3(imageSize(OriginalUav_u0)))))imageAtomicAdd(OriginalUav_u0,ivec3(nativeAtomicAddress106),(floatBitsToUint((r6).xxxx)).x);
uvec3 nativeAtomicAddress107=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress107,uvec3(imageSize(OriginalUav_u1)))))imageAtomicAdd(OriginalUav_u1,ivec3(nativeAtomicAddress107),(floatBitsToUint((r6).yyyy)).x);
uvec3 nativeAtomicAddress108=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress108,uvec3(imageSize(OriginalUav_u2)))))imageAtomicAdd(OriginalUav_u2,ivec3(nativeAtomicAddress108),(floatBitsToUint((r6).zzzz)).x);
}
}
vec4 nativeValue109=uintBitsToFloat((floatBitsToUint((r4).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r4.w=nativeValue109.w;
}
}
}
return;
}

void main(){d2SourceCompute();}
