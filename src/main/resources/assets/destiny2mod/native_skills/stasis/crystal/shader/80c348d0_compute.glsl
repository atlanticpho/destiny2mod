#version 430
layout(local_size_x=8,local_size_y=8,local_size_z=1)in;
const uvec4 OriginalImmediateBits[6]=uvec4[6](uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0x3f800000u,0x00000000u),uvec4(0xbf800000u,0x00000000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0xbf800000u,0x00000000u,0x00000000u),uvec4(0x00000000u,0x00000000u,0xbf800000u,0x00000000u));
vec4 C_icb[6];
uniform vec4 C_cb0[59];
uniform vec4 C_cb13[2];
uniform vec4 C_cb12[13];
uniform vec4 C_cb3[10];
layout(r32ui,binding=0)uniform uimage3D OriginalUav_u0;
layout(r32ui,binding=1)uniform uimage3D OriginalUav_u1;
layout(r32ui,binding=2)uniform uimage3D OriginalUav_u2;
uniform sampler2D C_t2_s2;
uniform sampler3D C_t1_s1;
uniform sampler3D C_t0_s1;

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
vec4 nativeValue0=uintBitsToFloat(sourceFtou((C_cb0[58]).xyzx));r0.xyz=nativeValue0.xyz;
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
vec4 nativeValue10=textureLod(C_t2_s2,((r1).xyxx).xy,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r1.xyzw=nativeValue10.xyzw;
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
vec4 nativeValue45=fma((C_cb0[40]).xxyz,(C_cb0[46]).xxxx,-((C_cb0[47]).xxyz));r2.yzw=nativeValue45.yzw;
vec4 nativeValue46=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r4.w=nativeValue46.w;
vec4 nativeValue47=(C_cb0[8]).xyzx;r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=(r1).xyzx;r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.x=nativeValue49.x;
for(;;){
vec4 nativeValue50=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r5).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))))))*0xffffffffu);r5.y=nativeValue50.y;
if(floatBitsToUint((r5).yyyy).x!=0u)break;
vec4 nativeValue51=((r2).xxxx)*((C_icb[int(floatBitsToInt(r5).x) + 0]).xxyz);r5.yzw=nativeValue51.yzw;
vec4 nativeValue52=mix(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).yyzw,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r5.yzw=nativeValue52.yzw;
vec4 nativeValue53=((r4).xyzx)+((r5).yzwy);r4.xyz=nativeValue53.xyz;
vec4 nativeValue54=vec4(dot(((r4).xyzw).xyzw,((r3).xyzw).xyzw));r5.y=nativeValue54.y;
vec4 nativeValue55=sourceMax((r5).yyyy,-((C_cb0[9]).xxxx));r5.y=nativeValue55.y;
vec4 nativeValue56=sourceMin((r5).yyyy,(C_cb0[9]).xxxx);r5.y=nativeValue56.y;
vec4 nativeValue57=fma((C_cb0[8]).xxyz,(r5).yyyy,(C_cb0[7]).xxyz);r5.yzw=nativeValue57.yzw;
vec4 nativeValue58=(-((r4).xxyz))+((r5).yyzw);r5.yzw=nativeValue58.yzw;
vec4 nativeValue59=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r6.x=nativeValue59.x;
vec4 nativeValue60=sqrt((r6).xxxx);r6.x=nativeValue60.x;
vec4 nativeValue61=((r4).yyyy)*((C_cb0[36]).xxyz);r6.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((C_cb0[35]).xxyz,(r4).xxxx,(r6).yyzw);r6.yzw=nativeValue62.yzw;
vec4 nativeValue63=fma((C_cb0[37]).xxyz,(r4).zzzz,(r6).yyzw);r6.yzw=nativeValue63.yzw;
vec4 nativeValue64=((r6).yyzw)+((C_cb0[38]).xxyz);r6.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((r6).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r6.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((r6).yzwy,(C_cb0[22]).xyzx,(C_cb0[23]).xyzx);r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=textureLod(C_t1_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r7).xyzx)+(-((C_cb0[24]).xyzx));r7.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r7).xyzx,(C_cb0[21]).xxxx,(r6).yzwy);r7.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r7).xyzx,(C_cb0[25]).xyzx,(C_cb0[26]).xyzx);r7.xyz=nativeValue70.xyz;
vec4 nativeValue71=textureLod(C_t0_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.x=nativeValue71.x;
vec4 nativeValue72=(-((r7).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.x=nativeValue72.x;
vec4 nativeValue73=sourceSat(fma((r7).xxxx,(C_cb0[27]).xxxx,(C_cb0[27]).yyyy));r7.x=nativeValue73.x;
vec4 nativeValue74=((r7).xxxx)+((C_cb0[20]).xyzx);r7.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((r6).yzwy,(C_cb0[28]).xyzx,(C_cb0[29]).xyzx);r8.xyz=nativeValue75.xyz;
vec4 nativeValue76=textureLod(C_t1_s1,((r8).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r8.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r8).xyzx)+(-((C_cb0[30]).xyzx));r8.xyz=nativeValue77.xyz;
vec4 nativeValue78=fma((r8).xxyz,(C_cb0[21]).xxxx,(r6).yyzw);r6.yzw=nativeValue78.yzw;
vec4 nativeValue79=fma((r6).yyzw,(C_cb0[31]).xxyz,(C_cb0[32]).xxyz);r6.yzw=nativeValue79.yzw;
vec4 nativeValue80=textureLod(C_t0_s1,((r6).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).yxzw;r6.y=nativeValue80.y;
vec4 nativeValue81=(-((r6).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.y=nativeValue81.y;
vec4 nativeValue82=sourceSat(fma((r6).yyyy,(C_cb0[33]).xxxx,(C_cb0[33]).yyyy));r6.y=nativeValue82.y;
vec4 nativeValue83=((r6).yyyy)+((C_cb0[20]).xxyz);r6.yzw=nativeValue83.yzw;
vec4 nativeValue84=(-((r7).xxyz))+((r6).yyzw);r6.yzw=nativeValue84.yzw;
vec4 nativeValue85=fma((C_cb0[34]).xxxx,(r6).yyzw,(r7).xxyz);r6.yzw=nativeValue85.yzw;
vec4 nativeValue86=sourceSat(fma((r6).xxxx,(C_cb0[48]).xxxx,(C_cb0[48]).yyyy));r7.x=nativeValue86.x;
vec4 nativeValue87=((r7).xxxx)*((r7).xxxx);r7.x=nativeValue87.x;
vec4 nativeValue88=mix((r7).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.x=nativeValue88.x;
vec4 nativeValue89=((r6).yyzw)*((r7).xxxx);r6.yzw=nativeValue89.yzw;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r6).yyzw))*0xffffffffu);r7.yzw=nativeValue90.yzw;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r7).zzzz))|(floatBitsToUint((r7).yyyy)));r7.y=nativeValue91.y;
vec4 nativeValue92=uintBitsToFloat((floatBitsToUint((r7).wwww))|(floatBitsToUint((r7).yyyy)));r7.y=nativeValue92.y;
if(floatBitsToUint((r7).yyyy).x!=0u){
vec4 nativeValue93=((r5).yyzw)/((r6).xxxx);r5.yzw=nativeValue93.yzw;
vec4 nativeValue94=sourceSat(fma((C_cb0[39]).yyyy,(r7).xxxx,(C_cb0[39]).xxxx));r6.x=nativeValue94.x;
vec4 nativeValue95=fma((r6).xxxx,(r2).yzwy,(C_cb0[47]).xyzx);r7.xyz=nativeValue95.xyz;
vec4 nativeValue96=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r6.x=nativeValue96.x;
vec4 nativeValue97=inversesqrt((r6).xxxx);r6.x=nativeValue97.x;
vec4 nativeValue98=((r4).xyzx)*((r6).xxxx);r8.xyz=nativeValue98.xyz;
vec4 nativeValue99=sourceSat(vec4(dot(((C_icb[int(floatBitsToInt(r5).x) + 0]).xyzx).xyz,((r5).yzwy).xyz)));r7.w=nativeValue99.w;
vec4 nativeValue100=fma(-((r4).xyzx),(r6).xxxx,(r5).yzwy);r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r6.x=nativeValue101.x;
vec4 nativeValue102=inversesqrt((r6).xxxx);r6.x=nativeValue102.x;
vec4 nativeValue103=((r6).xxxx)*((r9).xyzx);r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((C_icb[int(floatBitsToInt(r5).x) + 0]).xyzx).xyz,(-((r8).xyzx)).xyz));r6.x=nativeValue104.x;
vec4 nativeValue105=(abs((r6).xxxx))+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r6.x=nativeValue105.x;
vec4 nativeValue106=sourceSat(vec4(dot(((r5).yzwy).xyz,((r9).xyzx).xyz)));r5.y=nativeValue106.y;
vec4 nativeValue107=vec4(dot(((r5).yyyy).xy,((r5).yyyy).xy));r5.y=nativeValue107.y;
vec4 nativeValue108=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue108.z;
vec4 nativeValue109=((r5).yyyy)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r5.y=nativeValue109.y;
vec4 nativeValue110=((r5).zzzz)*((r5).zzzz);r5.w=nativeValue110.w;
vec4 nativeValue111=((r5).wwww)*((r5).wwww);r5.w=nativeValue111.w;
vec4 nativeValue112=((r5).wwww)*((r5).zzzz);r5.z=nativeValue112.z;
vec4 nativeValue113=fma((r5).yyyy,(r5).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.z=nativeValue113.z;
vec4 nativeValue114=(-((r6).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.w=nativeValue114.w;
vec4 nativeValue115=((r5).wwww)*((r5).wwww);r6.x=nativeValue115.x;
vec4 nativeValue116=((r6).xxxx)*((r6).xxxx);r6.x=nativeValue116.x;
vec4 nativeValue117=((r5).wwww)*((r6).xxxx);r5.w=nativeValue117.w;
vec4 nativeValue118=fma((r5).yyyy,(r5).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.y=nativeValue118.y;
vec4 nativeValue119=((r5).yyyy)*((r5).zzzz);r5.y=nativeValue119.y;
vec4 nativeValue120=((r7).wwww)*((r5).yyyy);r5.y=nativeValue120.y;
vec4 nativeValue121=((r5).yyyy)*(uintBitsToFloat(uvec4(0x3ea2f983u,0x3ea2f983u,0x3ea2f983u,0x3ea2f983u)));r5.y=nativeValue121.y;
vec4 nativeValue122=fma((r5).yyyy,(r7).xxyz,(C_cb0[19]).xxyz);r5.yzw=nativeValue122.yzw;
vec4 nativeValue123=((r6).yyzw)*((r5).yyzw);r5.yzw=nativeValue123.yzw;
vec4 nativeValue124=((r5).yyzw)*((C_cb0[50]).xxxx);r5.yzw=nativeValue124.yzw;
vec4 nativeValue125=((r5).yyzw)/((C_cb13[1]).xxxx);r5.yzw=nativeValue125.yzw;
vec4 nativeValue126=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r6.x=nativeValue126.x;
vec4 nativeValue127=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),(r6).xxxx))*0xffffffffu);r6.x=nativeValue127.x;
if(floatBitsToUint((r6).xxxx).x!=0u){
vec4 nativeValue128=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u)))+floatBitsToUint((r5).xxxx));r0.x=nativeValue128.x;
vec4 nativeValue129=((r5).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x4b000000u,0x4b000000u,0x4b000000u)));r5.yzw=nativeValue129.yzw;
vec4 nativeValue130=uintBitsToFloat(sourceFtou((r5).yyzw));r5.yzw=nativeValue130.yzw;
uvec3 nativeAtomicAddress131=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress131,uvec3(imageSize(OriginalUav_u0)))))imageAtomicAdd(OriginalUav_u0,ivec3(nativeAtomicAddress131),(floatBitsToUint((r5).yyyy)).x);
uvec3 nativeAtomicAddress132=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress132,uvec3(imageSize(OriginalUav_u1)))))imageAtomicAdd(OriginalUav_u1,ivec3(nativeAtomicAddress132),(floatBitsToUint((r5).zzzz)).x);
uvec3 nativeAtomicAddress133=(floatBitsToUint((r0).xzwx)).xyz;
if(all(lessThan(nativeAtomicAddress133,uvec3(imageSize(OriginalUav_u2)))))imageAtomicAdd(OriginalUav_u2,ivec3(nativeAtomicAddress133),(floatBitsToUint((r5).wwww)).x);
}
}
vec4 nativeValue134=uintBitsToFloat((floatBitsToUint((r5).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r5.x=nativeValue134.x;
}
}
}
return;
}

void main(){d2SourceCompute();}
