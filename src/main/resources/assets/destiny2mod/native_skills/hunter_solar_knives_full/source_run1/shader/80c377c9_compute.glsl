#version 430
layout(local_size_x=8,local_size_y=8,local_size_z=1)in;
const uvec4 OriginalImmediateBits[6]=uvec4[6](uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u),uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0xbf800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0xbf800000u,0x00000000u));
vec4 C_icb[6];
uniform vec4 C_cb0[29];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=uintBitsToFloat(sourceFtou((C_cb0[28]).xyzx));r0.xyz=nativeValue0.xyz;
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
vec4 nativeValue42=(-((r1).xxyz))+((C_cb0[7]).xxyz);r2.yzw=nativeValue42.yzw;
vec4 nativeValue43=vec4(dot(((r2).yzwy).xyz,((r2).yzwy).xyz));r2.y=nativeValue43.y;
vec4 nativeValue44=sqrt((r2).yyyy);r2.y=nativeValue44.y;
vec4 nativeValue45=((r2).xxxx)+((r2).yyyy);r2.z=nativeValue45.z;
vec4 nativeValue46=sourceSat(((C_cb0[17]).yyyy)/((r2).xxxx));r2.w=nativeValue46.w;
vec4 nativeValue47=(-((r2).zzzz))+((r2).yyyy);r3.x=nativeValue47.x;
vec4 nativeValue48=fma((r2).wwww,(r3).xxxx,(r2).zzzz);r2.z=nativeValue48.z;
vec4 nativeValue49=mix((r2).zzzz,(r2).yyyy,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r2.y=nativeValue49.y;
vec4 nativeValue50=sourceSat(fma((r2).yyyy,(C_cb0[16]).xxxx,(C_cb0[16]).yyyy));r2.y=nativeValue50.y;
vec4 nativeValue51=((r2).yyyy)*((r2).yyyy);r2.y=nativeValue51.y;
vec4 nativeValue52=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue52.w;
vec4 nativeValue53=mix((r2).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.w=nativeValue53.w;
vec4 nativeValue54=fma((C_cb0[9]).xxyz,(C_cb0[10]).xxxx,-((C_cb0[11]).xxyz));r2.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((C_cb0[13]).xyzx,(C_cb0[14]).xxxx,-((C_cb0[15]).xyzx));r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=(r1).xyzx;r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=(r1).wwww;r3.w=nativeValue57.w;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue58.w;
for(;;){
vec4 nativeValue59=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r4).wwww))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))))))*0xffffffffu);r5.x=nativeValue59.x;
if(floatBitsToUint((r5).xxxx).x!=0u)break;
vec4 nativeValue60=((r2).xxxx)*((C_icb[int(floatBitsToInt(r4).w) + 0]).xyzx);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=mix(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r4).xyzx)+((r5).xyzx);r4.xyz=nativeValue62.xyz;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r3).wwww))*0xffffffffu);r5.x=nativeValue63.x;
if(floatBitsToUint((r5).xxxx).x!=0u){
vec4 nativeValue64=(-((r4).xyzx))+((C_cb0[7]).xyzx);r5.xyz=nativeValue64.xyz;
vec4 nativeValue65=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r5.w=nativeValue65.w;
vec4 nativeValue66=sqrt((r5).wwww);r5.w=nativeValue66.w;
vec4 nativeValue67=((r5).xyzx)/((r5).wwww);r5.xyz=nativeValue67.xyz;
vec4 nativeValue68=sourceSat(fma((C_cb0[8]).yyyy,(r3).wwww,(C_cb0[8]).xxxx));r5.w=nativeValue68.w;
vec4 nativeValue69=fma((r5).wwww,(r2).yzwy,(C_cb0[11]).xyzx);r6.xyz=nativeValue69.xyz;
vec4 nativeValue70=sourceSat(fma((C_cb0[12]).yyyy,(r3).wwww,(C_cb0[12]).xxxx));r5.w=nativeValue70.w;
vec4 nativeValue71=fma((r5).wwww,(r3).xyzx,(C_cb0[15]).xyzx);r7.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r5.w=nativeValue72.w;
vec4 nativeValue73=inversesqrt((r5).wwww);r5.w=nativeValue73.w;
vec4 nativeValue74=((r4).xyzx)*((r5).wwww);r8.xyz=nativeValue74.xyz;
vec4 nativeValue75=sourceSat(vec4(dot(((C_icb[int(floatBitsToInt(r4).w) + 0]).xyzx).xyz,((r5).xyzx).xyz)));r6.w=nativeValue75.w;
vec4 nativeValue76=fma(-((r4).xyzx),(r5).wwww,(r5).xyzx);r9.xyz=nativeValue76.xyz;
vec4 nativeValue77=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r5.w=nativeValue77.w;
vec4 nativeValue78=inversesqrt((r5).wwww);r5.w=nativeValue78.w;
vec4 nativeValue79=((r5).wwww)*((r9).xyzx);r9.xyz=nativeValue79.xyz;
vec4 nativeValue80=vec4(dot(((C_icb[int(floatBitsToInt(r4).w) + 0]).xyzx).xyz,(-((r8).xyzx)).xyz));r5.w=nativeValue80.w;
vec4 nativeValue81=(abs((r5).wwww))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r5.w=nativeValue81.w;
vec4 nativeValue82=sourceSat(vec4(dot(((r5).xyzx).xyz,((r9).xyzx).xyz)));r5.x=nativeValue82.x;
vec4 nativeValue83=vec4(dot(((r5).xxxx).xy,((r5).xxxx).xy));r5.x=nativeValue83.x;
vec4 nativeValue84=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue84.y;
vec4 nativeValue85=((r5).xxxx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r5.x=nativeValue85.x;
vec4 nativeValue86=((r5).yyyy)*((r5).yyyy);r5.z=nativeValue86.z;
vec4 nativeValue87=((r5).zzzz)*((r5).zzzz);r5.z=nativeValue87.z;
vec4 nativeValue88=((r5).zzzz)*((r5).yyyy);r5.y=nativeValue88.y;
vec4 nativeValue89=fma((r5).xxxx,(r5).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue89.y;
vec4 nativeValue90=(-((r5).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue90.z;
vec4 nativeValue91=((r5).zzzz)*((r5).zzzz);r5.w=nativeValue91.w;
vec4 nativeValue92=((r5).wwww)*((r5).wwww);r5.w=nativeValue92.w;
vec4 nativeValue93=((r5).wwww)*((r5).zzzz);r5.z=nativeValue93.z;
vec4 nativeValue94=fma((r5).xxxx,(r5).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue94.x;
vec4 nativeValue95=((r5).xxxx)*((r5).yyyy);r5.x=nativeValue95.x;
vec4 nativeValue96=((r6).wwww)*((r5).xxxx);r5.x=nativeValue96.x;
vec4 nativeValue97=((r5).xxxx)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r5.x=nativeValue97.x;
vec4 nativeValue98=fma((r5).xxxx,(r7).xyzx,(r6).xyzx);r5.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r3).wwww)*((C_cb0[19]).xxxx);r5.w=nativeValue99.w;
vec4 nativeValue100=((r5).wwww)*((r5).xyzx);r5.xyz=nativeValue100.xyz;
vec4 nativeValue101=((r5).xyzx)*((C_cb0[20]).xxxx);r5.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r5).xyzx)/((C_cb13[1]).xxxx);r5.xyz=nativeValue102.xyz;
vec4 nativeValue103=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r5.w=nativeValue103.w;
vec4 nativeValue104=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r5).wwww))*0xffffffffu);r5.w=nativeValue104.w;
if(floatBitsToUint((r5).wwww).x!=0u){
vec4 nativeValue105=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r4).wwww));r0.x=nativeValue105.x;
vec4 nativeValue106=((r5).xyzx)*(uintBitsToFloat(uvec4(0x4b000000u,0x4b000000u,0x4b000000u,0x00000000u)));r5.xyz=nativeValue106.xyz;
vec4 nativeValue107=uintBitsToFloat(sourceFtou((r5).xyzx));r5.xyz=nativeValue107.xyz;
uvec3 nativeAtomicAddress108=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress108,uvec3(imageSize(OriginalUav_u0)))))imageAtomicAdd(OriginalUav_u0,ivec3(nativeAtomicAddress108),(floatBitsToUint((r5).xxxx)).x);
uvec3 nativeAtomicAddress109=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress109,uvec3(imageSize(OriginalUav_u1)))))imageAtomicAdd(OriginalUav_u1,ivec3(nativeAtomicAddress109),(floatBitsToUint((r5).yyyy)).x);
uvec3 nativeAtomicAddress110=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress110,uvec3(imageSize(OriginalUav_u2)))))imageAtomicAdd(OriginalUav_u2,ivec3(nativeAtomicAddress110),(floatBitsToUint((r5).zzzz)).x);
}
}
vec4 nativeValue111=uintBitsToFloat((floatBitsToUint((r4).wwww))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r4.w=nativeValue111.w;
}
}
}
return;
}

void main(){d2SourceCompute();}
