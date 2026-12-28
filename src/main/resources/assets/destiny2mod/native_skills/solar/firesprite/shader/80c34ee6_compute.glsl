#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[159];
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
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).yyyy);r0.w=nativeValue13.w;
vec4 nativeValue14=fma((r0).wwww,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)));r0.w=nativeValue14.w;
vec4 nativeValue15=((r0).yyyy)+((r1).wwww);r5.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*((C_cb0[157]).xyzx);r6.xyz=nativeValue16.xyz;
vec4 nativeValue17=fma((r6).xyzx,(C_cb0[156]).xxxx,(r1).xyzx);r6.xyz=nativeValue17.xyz;
vec4 nativeValue18=sourceSat((C_cb0[158]).xxxx);r0.y=nativeValue18.y;
vec4 nativeValue19=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue19.y;
vec4 nativeValue20=((r0).yyyy)*((r6).xyzx);r6.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r6).xyzx)*((C_cb0[143]).xxxx);r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((r6).xyzx,(C_cb0[143]).xxxx,(r3).xyzx);r8.xyz=nativeValue22.xyz;
vec4 nativeValue23=((r3).wwww)*((C_cb0[158]).xxxx);r0.y=nativeValue23.y;
vec4 nativeValue24=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue24.x;
vec4 nativeValue25=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue25.y;
vec4 nativeValue26=sqrt((r0).yyyy);r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue27.w;
vec4 nativeValue28=((r1).xyzx)/((r0).wwww);r9.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue29.xyz;
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue30.y;
vec4 nativeValue31=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue31.xyz;
vec4 nativeValue32=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue32.y;
vec4 nativeValue33=sqrt((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r6).xyzx)/((r0).wwww);r10.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue37.y;
vec4 nativeValue38=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue40.xyw;
vec4 nativeValue41=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue44.xyw;
vec4 nativeValue45=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r9).xxxy)/((r9).zzzz);r0.yw=nativeValue47.yw;
vec4 nativeValue48=fma((r0).yyyw,uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0xbf000000u)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x00000000u,0x3f000000u)));r0.yw=nativeValue48.yw;
vec4 nativeValue49=((r10).xyxx)/((r10).zzzz);r9.xy=nativeValue49.xy;
vec4 nativeValue50=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue50.xy;
vec4 nativeValue51=((r0).yyyw)*((C_cb12[12]).xxxy);r0.yw=nativeValue51.yw;
vec4 nativeValue52=intBitsToFloat(sourceFtoi((r0).ywyy));r11.xy=nativeValue52.xy;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue53.zw;
vec4 nativeValue54=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r0.y=nativeValue54.y;
vec4 nativeValue55=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue55.y;
vec4 nativeValue56=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue56.y;
vec4 nativeValue57=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue57.xy;
vec4 nativeValue58=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue58.xy;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue59.zw;
vec4 nativeValue60=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r0.w=nativeValue60.w;
vec4 nativeValue61=fma((r0).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.w=nativeValue61.w;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).wwww);r0.w=nativeValue62.w;
vec4 nativeValue63=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue63.xyw;
vec4 nativeValue64=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue64.xyw;
vec4 nativeValue65=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r1.w=nativeValue65.w;
vec4 nativeValue66=inversesqrt((r1).wwww);r1.w=nativeValue66.w;
vec4 nativeValue67=((r1).wwww)*((r9).xyxw);r9.xyw=nativeValue67.xyw;
vec4 nativeValue68=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue68.xyw;
vec4 nativeValue69=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue69.xyw;
vec4 nativeValue70=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r1.w=nativeValue70.w;
vec4 nativeValue71=inversesqrt((r1).wwww);r1.w=nativeValue71.w;
vec4 nativeValue72=((r1).wwww)*((r10).xyxw);r10.xyw=nativeValue72.xyw;
vec4 nativeValue73=(-((r0).wwww))+((r0).yyyy);r1.w=nativeValue73.w;
vec4 nativeValue74=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r6.w=nativeValue74.w;
vec4 nativeValue75=(-((r6).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r6.w=nativeValue75.w;
vec4 nativeValue76=(-((r9).zzzz))+((r0).yyyy);r0.y=nativeValue76.y;
vec4 nativeValue77=(-((r10).zzzz))+((r0).wwww);r0.w=nativeValue77.w;
vec4 nativeValue78=((r0).wwww)*((r0).yyyy);r7.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(uvec4(lessThan((r7).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r7.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r1.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r7).wwww)));r1.w=nativeValue81.w;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((r6).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r6.w=nativeValue82.w;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r6).wwww)));r1.w=nativeValue83.w;
vec4 nativeValue84=(abs((r0).wwww))+(abs((r0).yyyy));r6.w=nativeValue84.w;
vec4 nativeValue85=(abs((r0).yyyy))/((r6).wwww);r0.y=nativeValue85.y;
vec4 nativeValue86=vec4(dot(((r10).xywx).xyz,((r6).xyzx).xyz));r6.w=nativeValue86.w;
vec4 nativeValue87=((r6).wwww)+((r6).wwww);r7.w=nativeValue87.w;
vec4 nativeValue88=fma(-((r7).wwww),(r10).xywx,(r6).xyzx);r9.xyz=nativeValue88.xyz;
vec4 nativeValue89=((r9).xyzx)*(uintBitsToFloat(uvec4(0x3df5c28fu,0x3df5c28fu,0x3df5c28fu,0x00000000u)));r9.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r0).yyyy,(r7).xyzx,(r3).xyzx);r7.xyz=nativeValue90.xyz;
vec4 nativeValue91=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue91.y;
vec4 nativeValue92=((r0).yyyy)*((r9).xyzx);r11.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((r11).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue93.xyz;
vec4 nativeValue94=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue94.xyz;
vec4 nativeValue95=mix((r6).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r8.xyz=nativeValue95.xyz;
vec4 nativeValue96=uintBitsToFloat(uvec4(lessThan(abs((r0).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue96.y;
vec4 nativeValue97=fma(-((r6).wwww),(r10).xywx,(r6).xyzx);r9.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r1.w=nativeValue98.w;
vec4 nativeValue99=inversesqrt((r1).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=((r1).wwww)*((r9).xyzx);r9.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r9).xyzx).xyz,((r6).xyzx).xyz));r1.w=nativeValue101.w;
vec4 nativeValue102=((r1).wwww)*(uintBitsToFloat(uvec4(0x3f7eb852u,0x3f7eb852u,0x3f7eb852u,0x3f7eb852u)));r6.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(uvec4(lessThan(abs((r6).wwww),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r6.y=nativeValue103.y;
vec4 nativeValue104=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r6).yyyy)));r6.y=nativeValue104.y;
vec4 nativeValue105=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3d4dd443u,0x3d4dd443u,0x3d4dd443u,0x3d4dd443u))))*0xffffffffu);r1.w=nativeValue105.w;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r1).wwww)));r0.y=nativeValue106.y;
vec4 nativeValue107=mix((r6).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r1.w=nativeValue107.w;
vec4 nativeValue108=((r1).wwww)*((r9).xxyz);r6.xzw=nativeValue108.xzw;
vec4 nativeValue109=mix((r8).xxyz,(r6).xxzw,notEqual(floatBitsToUint((r6).yyyy),uvec4(0u)));r6.xzw=nativeValue109.xzw;
vec4 nativeValue110=(-((r7).xyzx))+((C_cb12[7]).xyzx);r8.xyz=nativeValue110.xyz;
vec4 nativeValue111=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r1.w=nativeValue111.w;
vec4 nativeValue112=inversesqrt((r1).wwww);r1.w=nativeValue112.w;
vec4 nativeValue113=((r1).wwww)*((r8).xyzx);r8.xyz=nativeValue113.xyz;
vec4 nativeValue114=(-((r0).wwww))+(uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu)));r0.w=nativeValue114.w;
vec4 nativeValue115=fma((r8).xyzx,(r0).wwww,(r3).xyzx);r8.xyz=nativeValue115.xyz;
vec4 nativeValue116=fma((r6).xzwx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=mix((r7).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r6).yyyy),uvec4(0u)));r7.xyz=nativeValue117.xyz;
vec4 nativeValue118=uintBitsToFloat((floatBitsToUint((r6).yyyy))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue118.y;
vec4 nativeValue119=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.xyz=nativeValue119.xyz;
vec4 nativeValue120=mix((r6).xzwx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue121.x;
uint nativeUavAddress122=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress122<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress122]=(r5).xyzw;
vec4 nativeValue123=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue123.yzw;
uint nativeUavAddress124=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress124<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress124]=(r3).xyzw;
uint nativeUavAddress125=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress125<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress125]=(r4).xyzw;
vec4 nativeValue126=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue126.zw;
uint nativeUavAddress127=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress127<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress127]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
