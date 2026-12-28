#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[153];
uniform vec4 C_cb12[13];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform samplerBuffer C_t2_load;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.x>=uint(textureSize(C_t2_load)))return C_t2_outOfBounds;return texelFetch(C_t2_load,int(address.x));}
uniform sampler2D C_t1_load;uniform int C_t1_mipCount;uniform vec4 C_t1_outOfBounds;
vec4 sourceLoad_t1(uvec4 address){if(address.w>=uint(C_t1_mipCount))return C_t1_outOfBounds;ivec2 extent=textureSize(C_t1_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t1_outOfBounds;return texelFetch(C_t1_load,ivec2(address.xy),int(address.w));}
uniform sampler2D C_t0_load;uniform int C_t0_mipCount;uniform vec4 C_t0_outOfBounds;
vec4 sourceLoad_t0(uvec4 address){if(address.w>=uint(C_t0_mipCount))return C_t0_outOfBounds;ivec2 extent=textureSize(C_t0_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t0_outOfBounds;return texelFetch(C_t0_load,ivec2(address.xy),int(address.w));}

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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)))+((C_cb0[89]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue1.x;
vec4 nativeValue2=uintBitsToFloat(uvec4(lessThan(floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx),floatBitsToUint((r0).xxxx)))*0xffffffffu);r0.x=nativeValue2.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue3=uintBitsToFloat(sourceFtou((C_cb0[91]).xxxx));r0.x=nativeValue3.x;
vec4 nativeValue4=uintBitsToFloat(sourceFtou((C_cb0[90]).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).yyyy)));r0.y=nativeValue6.y;
vec4 nativeValue7=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000000u)))));r2.xyz=nativeValue8.xyz;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r2.x=nativeValue11.x;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r4).wwww);r0.w=nativeValue13.w;
vec4 nativeValue14=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue14.x;
vec4 nativeValue15=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3f266666u,0x3f266666u,0x3f266666u,0x3f266666u)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r5.x=nativeValue15.x;
vec4 nativeValue16=fma((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x3e800000u,0x3f400000u,0x00000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f400000u,0x3e800000u,0x00000000u)));r5.yz=nativeValue16.yz;
vec4 nativeValue17=((r0).yyyy)+((r1).wwww);r0.y=nativeValue17.y;
vec4 nativeValue18=((r5).yyyy)*((C_cb0[151]).xyzx);r6.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r6).xyzx,(C_cb0[150]).xxxx,(r1).xyzx);r6.xyz=nativeValue19.xyz;
vec4 nativeValue20=sourceSat((uintBitsToFloat(uvec4(0x3fb9999au,0x3fb9999au,0x3fb9999au,0x3fb9999au)))*((C_cb0[152]).xxxx));r0.w=nativeValue20.w;
vec4 nativeValue21=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue21.w;
vec4 nativeValue22=((r0).wwww)*((r6).xyzx);r6.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r6).xyzx)*((C_cb0[137]).xxxx);r7.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((r6).xyzx,(C_cb0[137]).xxxx,(r3).xyzx);r8.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r3).wwww)*((C_cb0[152]).xxxx);r0.w=nativeValue25.w;
vec4 nativeValue26=fma((r0).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue26.x;
vec4 nativeValue27=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue27.w;
vec4 nativeValue28=sqrt((r0).wwww);r0.w=nativeValue28.w;
vec4 nativeValue29=((r0).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue29.w;
vec4 nativeValue30=((r1).xyzx)/((r1).wwww);r9.xyz=nativeValue30.xyz;
vec4 nativeValue31=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue32.w;
vec4 nativeValue33=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r9.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue34.w;
vec4 nativeValue35=sqrt((r0).wwww);r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue36.w;
vec4 nativeValue37=((r6).xyzx)/((r1).wwww);r10.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue38.xyz;
vec4 nativeValue39=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).wwww))*0xffffffffu);r0.w=nativeValue39.w;
vec4 nativeValue40=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r10.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue42.xyw;
vec4 nativeValue43=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue46.xyw;
vec4 nativeValue47=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r9).xxxy)/((r9).zzzz);r5.yw=nativeValue49.yw;
vec4 nativeValue50=fma((r5).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r5.yw=nativeValue50.yw;
vec4 nativeValue51=((r10).xyxx)/((r10).zzzz);r9.xy=nativeValue51.xy;
vec4 nativeValue52=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue52.xy;
vec4 nativeValue53=((r5).yyyw)*((C_cb12[12]).xxxy);r5.yw=nativeValue53.yw;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r5).ywyy));r11.xy=nativeValue54.xy;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue55.zw;
vec4 nativeValue56=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzwx;r0.w=nativeValue56.w;
vec4 nativeValue57=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue57.w;
vec4 nativeValue58=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue58.w;
vec4 nativeValue59=((r9).xxxy)*((C_cb12[12]).xxxy);r5.yw=nativeValue59.yw;
vec4 nativeValue60=intBitsToFloat(sourceFtoi((r5).ywyy));r12.xy=nativeValue60.xy;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue61.zw;
vec4 nativeValue62=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r1.w=nativeValue62.w;
vec4 nativeValue63=fma((r1).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r1.w=nativeValue63.w;
vec4 nativeValue64=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue64.w;
vec4 nativeValue65=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r10.xyw=nativeValue65.xyw;
vec4 nativeValue66=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue66.xyw;
vec4 nativeValue67=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r5.y=nativeValue67.y;
vec4 nativeValue68=inversesqrt((r5).yyyy);r5.y=nativeValue68.y;
vec4 nativeValue69=((r5).yyyy)*((r10).xyxw);r10.xyw=nativeValue69.xyw;
vec4 nativeValue70=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r5.y=nativeValue72.y;
vec4 nativeValue73=inversesqrt((r5).yyyy);r5.y=nativeValue73.y;
vec4 nativeValue74=((r5).yyyy)*((r11).xyzx);r11.xyz=nativeValue74.xyz;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r9).xxxy))*0xffffffffu);r5.yw=nativeValue75.yw;
vec4 nativeValue76=uintBitsToFloat(uvec4(lessThan((r9).xyxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.xy=nativeValue76.xy;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r9).xxxx)));r5.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat((floatBitsToUint((r5).wwww))&(floatBitsToUint((r5).yyyy)));r5.y=nativeValue78.y;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r9).yyyy))&(floatBitsToUint((r5).yyyy)));r5.y=nativeValue79.y;
vec4 nativeValue80=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r0.y=nativeValue80.y;
vec4 nativeValue81=(-((r9).zzzz))+((r0).wwww);r5.y=nativeValue81.y;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r5).yyyy))*0xffffffffu);r5.w=nativeValue82.w;
vec4 nativeValue83=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).yyyy,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r9.w=nativeValue83.w;
vec4 nativeValue84=((r0).wwww)+(-((r1).wwww));r0.y=nativeValue84.y;
vec4 nativeValue85=vec4(dot(((r10).xywx).xyz,((r11).xyzx).xyz));r0.w=nativeValue85.w;
vec4 nativeValue86=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue86.w;
vec4 nativeValue87=(-((r10).zzzz))+((r1).wwww);r1.w=nativeValue87.w;
vec4 nativeValue88=((r1).wwww)*((r5).yyyy);r5.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat(uvec4(lessThan((r5).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r5.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat(uvec4(lessThan(abs((r0).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r0.y=nativeValue90.y;
vec4 nativeValue91=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).wwww)));r0.y=nativeValue91.y;
vec4 nativeValue92=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r0.w=nativeValue92.w;
vec4 nativeValue93=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue93.y;
vec4 nativeValue94=(abs((r1).wwww))+(abs((r5).yyyy));r0.w=nativeValue94.w;
vec4 nativeValue95=(abs((r5).yyyy))/((r0).wwww);r0.w=nativeValue95.w;
vec4 nativeValue96=vec4(dot(((r11).xyzx).xyz,((r6).xyzx).xyz));r5.y=nativeValue96.y;
vec4 nativeValue97=((r5).yyyy)+((r5).yyyy);r5.w=nativeValue97.w;
vec4 nativeValue98=fma(-((r5).wwww),(r11).xyzx,(r6).xyzx);r10.xyz=nativeValue98.xyz;
vec4 nativeValue99=((r5).zzzz)*((r10).xyzx);r10.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r0).wwww,(r7).xyzx,(r3).xyzx);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue101.w;
vec4 nativeValue102=((r0).wwww)*((r10).xyzx);r12.xyz=nativeValue102.xyz;
vec4 nativeValue103=fma((r12).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue103.xyz;
vec4 nativeValue104=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r7.xyz=nativeValue104.xyz;
vec4 nativeValue105=mix((r6).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r8.xyz=nativeValue105.xyz;
vec4 nativeValue106=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu,0x3d4ccccdu))))*0xffffffffu);r0.y=nativeValue106.y;
vec4 nativeValue107=fma(-((r5).yyyy),(r11).xyzx,(r6).xyzx);r10.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r10).xyzx).xyz,((r10).xyzx).xyz));r0.w=nativeValue108.w;
vec4 nativeValue109=inversesqrt((r0).wwww);r0.w=nativeValue109.w;
vec4 nativeValue110=((r0).wwww)*((r10).xyzx);r10.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r10).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue111.w;
vec4 nativeValue112=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu,0x3f4ccccdu)));r5.z=nativeValue112.z;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan(abs((r5).yyyy),(r5).xxxx))*0xffffffffu);r5.x=nativeValue113.x;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).xxxx)));r5.x=nativeValue114.x;
vec4 nativeValue115=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3d800000u,0x3d800000u,0x3d800000u,0x3d800000u))))*0xffffffffu);r0.w=nativeValue115.w;
vec4 nativeValue116=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.y=nativeValue116.y;
vec4 nativeValue117=mix((r5).zzzz,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue117.w;
vec4 nativeValue118=((r0).wwww)*((r10).xxyz);r5.yzw=nativeValue118.yzw;
vec4 nativeValue119=mix((r8).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r5.yzw=nativeValue119.yzw;
vec4 nativeValue120=(-((r7).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue120.xyz;
vec4 nativeValue121=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.w=nativeValue121.w;
vec4 nativeValue122=inversesqrt((r0).wwww);r0.w=nativeValue122.w;
vec4 nativeValue123=((r0).wwww)*((r6).xyzx);r6.xyz=nativeValue123.xyz;
vec4 nativeValue124=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue124.w;
vec4 nativeValue125=fma((r6).xyzx,(r0).wwww,(r3).xyzx);r6.xyz=nativeValue125.xyz;
vec4 nativeValue126=fma((r5).yzwy,(C_cb0[22]).xxxx,(r6).xyzx);r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=mix((r7).xyzx,(r6).xyzx,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r6.xyz=nativeValue127.xyz;
vec4 nativeValue128=uintBitsToFloat((floatBitsToUint((r5).xxxx))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue128.y;
vec4 nativeValue129=mix((r6).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.xyz=nativeValue129.xyz;
vec4 nativeValue130=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue130.xyz;
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue131.x;
uint nativeUavAddress132=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r9).xyzw;
vec4 nativeValue133=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue133.yzw;
uint nativeUavAddress134=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r3).xyzw;
uint nativeUavAddress135=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress135<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress135]=(r4).xyzw;
vec4 nativeValue136=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.yzw=nativeValue136.yzw;
uint nativeUavAddress137=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress137<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress137]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
