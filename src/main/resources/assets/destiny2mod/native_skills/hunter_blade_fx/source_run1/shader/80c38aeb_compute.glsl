#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[173];
uniform vec4 C_cb12[13];
layout(std430,binding=0)writeonly buffer OriginalUav_u0{vec4 nativeU_u0[];};
uniform sampler3D C_t3_s1;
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
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).zxzz);r5.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r5).xxxx,uintBitsToFloat(uvec4(0x3e19999au,0x3e19999au,0x3e19999au,0x3e19999au)),uintBitsToFloat(uvec4(0x3eb33333u,0x3eb33333u,0x3eb33333u,0x3eb33333u)));r0.w=nativeValue14.w;
vec4 nativeValue15=sourceSat((r1).wwww);r5.x=nativeValue15.x;
vec4 nativeValue16=fma((r5).xxxx,uintBitsToFloat(uvec4(0xc1200000u,0xc1200000u,0xc1200000u,0xc1200000u)),uintBitsToFloat(uvec4(0x41a00000u,0x41a00000u,0x41a00000u,0x41a00000u)));r5.x=nativeValue16.x;
vec4 nativeValue17=((r5).yyyy)+(uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)));r5.y=nativeValue17.y;
vec4 nativeValue18=((r0).yyyy)+((r1).wwww);r6.w=nativeValue18.w;
vec4 nativeValue19=fma((r3).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x00000000u)));r7.xyz=nativeValue19.xyz;
vec4 nativeValue20=textureLod(C_t3_s1,((r7).xyzx).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).xyzw;r7.xyz=nativeValue20.xyz;
vec4 nativeValue21=fma((r7).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r7.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r5).xxxx)*((r7).xxyz);r5.xzw=nativeValue22.xzw;
vec4 nativeValue23=fma((r5).xxzw,(C_cb0[22]).xxxx,(r1).xxyz);r5.xzw=nativeValue23.xzw;
vec4 nativeValue24=sourceSat(((r5).yyyy)*((C_cb0[172]).xxxx));r0.y=nativeValue24.y;
vec4 nativeValue25=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue25.y;
vec4 nativeValue26=((r0).yyyy)*((r5).xzwx);r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r5).xyzx)*((C_cb0[153]).xxxx);r7.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r5).xyzx,(C_cb0[153]).xxxx,(r3).xyzx);r8.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r3).wwww)*((C_cb0[172]).xxxx);r0.y=nativeValue29.y;
vec4 nativeValue30=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue30.x;
vec4 nativeValue31=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue31.y;
vec4 nativeValue32=sqrt((r0).yyyy);r0.y=nativeValue32.y;
vec4 nativeValue33=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue33.w;
vec4 nativeValue34=((r1).xyzx)/((r1).wwww);r9.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue36.y;
vec4 nativeValue37=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue38.y;
vec4 nativeValue39=sqrt((r0).yyyy);r0.y=nativeValue39.y;
vec4 nativeValue40=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue40.w;
vec4 nativeValue41=((r5).xyzx)/((r1).wwww);r10.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue43.y;
vec4 nativeValue44=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue44.xyz;
vec4 nativeValue45=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue46.xyw;
vec4 nativeValue47=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue53.xy;
vec4 nativeValue54=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue54.xy;
vec4 nativeValue55=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue55.xy;
vec4 nativeValue56=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue56.xy;
vec4 nativeValue57=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue57.xy;
vec4 nativeValue58=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue58.xy;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue59.zw;
vec4 nativeValue60=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r0.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue61.y;
vec4 nativeValue62=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue62.y;
vec4 nativeValue63=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue63.xy;
vec4 nativeValue64=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue64.xy;
vec4 nativeValue65=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue65.zw;
vec4 nativeValue66=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r1.w=nativeValue66.w;
vec4 nativeValue67=fma((r1).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r1.w=nativeValue67.w;
vec4 nativeValue68=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue68.w;
vec4 nativeValue69=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue69.xyw;
vec4 nativeValue70=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue70.xyw;
vec4 nativeValue71=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r5.w=nativeValue71.w;
vec4 nativeValue72=inversesqrt((r5).wwww);r5.w=nativeValue72.w;
vec4 nativeValue73=((r5).wwww)*((r9).xyxw);r9.xyw=nativeValue73.xyw;
vec4 nativeValue74=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue74.xyw;
vec4 nativeValue75=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue75.xyw;
vec4 nativeValue76=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r5.w=nativeValue76.w;
vec4 nativeValue77=inversesqrt((r5).wwww);r5.w=nativeValue77.w;
vec4 nativeValue78=((r5).wwww)*((r10).xyxw);r10.xyw=nativeValue78.xyw;
vec4 nativeValue79=((r0).yyyy)+(-((r1).wwww));r5.w=nativeValue79.w;
vec4 nativeValue80=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r7.w=nativeValue80.w;
vec4 nativeValue81=(-((r7).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r7.w=nativeValue81.w;
vec4 nativeValue82=(-((r9).zzzz))+((r0).yyyy);r0.y=nativeValue82.y;
vec4 nativeValue83=(-((r10).zzzz))+((r1).wwww);r1.w=nativeValue83.w;
vec4 nativeValue84=((r0).yyyy)*((r1).wwww);r8.w=nativeValue84.w;
vec4 nativeValue85=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r8.w=nativeValue85.w;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan(abs((r5).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r5.w=nativeValue86.w;
vec4 nativeValue87=uintBitsToFloat((floatBitsToUint((r5).wwww))&(floatBitsToUint((r8).wwww)));r5.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan((r7).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r7.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r5).wwww))&(floatBitsToUint((r7).wwww)));r5.w=nativeValue89.w;
vec4 nativeValue90=(abs((r0).yyyy))+(abs((r1).wwww));r7.w=nativeValue90.w;
vec4 nativeValue91=(abs((r0).yyyy))/((r7).wwww);r0.y=nativeValue91.y;
vec4 nativeValue92=vec4(dot(((r10).xywx).xyz,((r5).xyzx).xyz));r7.w=nativeValue92.w;
vec4 nativeValue93=((r7).wwww)+((r7).wwww);r8.w=nativeValue93.w;
vec4 nativeValue94=fma(-((r8).wwww),(r10).xywx,(r5).xyzx);r9.xyz=nativeValue94.xyz;
vec4 nativeValue95=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=fma((r0).yyyy,(r7).xyzx,(r3).xyzx);r7.xyz=nativeValue96.xyz;
vec4 nativeValue97=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue97.y;
vec4 nativeValue98=((r0).yyyy)*((r9).xyzx);r11.xyz=nativeValue98.xyz;
vec4 nativeValue99=fma((r11).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue99.xyz;
vec4 nativeValue100=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=mix((r5).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r5).wwww),uvec4(0u)));r8.xyz=nativeValue101.xyz;
vec4 nativeValue102=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue102.y;
vec4 nativeValue103=fma(-((r7).wwww),(r10).xywx,(r5).xyzx);r9.xyz=nativeValue103.xyz;
vec4 nativeValue104=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue104.w;
vec4 nativeValue105=inversesqrt((r0).wwww);r0.w=nativeValue105.w;
vec4 nativeValue106=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue106.xyz;
vec4 nativeValue107=vec4(dot(((r9).xyzx).xyz,((r5).xyzx).xyz));r0.w=nativeValue107.w;
vec4 nativeValue108=((r0).wwww)*(uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r5.x=nativeValue108.x;
vec4 nativeValue109=uintBitsToFloat(uvec4(lessThan(abs((r7).wwww),uintBitsToFloat(uvec4(0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu))))*0xffffffffu);r5.y=nativeValue109.y;
vec4 nativeValue110=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).yyyy)));r5.y=nativeValue110.y;
vec4 nativeValue111=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3d888889u,0x3d888889u,0x3d888889u,0x3d888889u))))*0xffffffffu);r0.w=nativeValue111.w;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r0).wwww)));r0.y=nativeValue112.y;
vec4 nativeValue113=mix((r5).xxxx,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue113.w;
vec4 nativeValue114=((r0).wwww)*((r9).xxyz);r5.xzw=nativeValue114.xzw;
vec4 nativeValue115=mix((r8).xxyz,(r5).xxzw,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r5.xzw=nativeValue115.xzw;
vec4 nativeValue116=(-((r7).xyzx))+((C_cb12[7]).xyzx);r8.xyz=nativeValue116.xyz;
vec4 nativeValue117=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue117.w;
vec4 nativeValue118=inversesqrt((r0).wwww);r0.w=nativeValue118.w;
vec4 nativeValue119=((r0).wwww)*((r8).xyzx);r8.xyz=nativeValue119.xyz;
vec4 nativeValue120=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue120.w;
vec4 nativeValue121=fma((r8).xyzx,(r0).wwww,(r3).xyzx);r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r5).xzwx,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue122.xyz;
vec4 nativeValue123=mix((r7).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r5).yyyy),uvec4(0u)));r7.xyz=nativeValue123.xyz;
vec4 nativeValue124=uintBitsToFloat((floatBitsToUint((r5).yyyy))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue124.y;
vec4 nativeValue125=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.xyz=nativeValue125.xyz;
vec4 nativeValue126=mix((r5).xzwx,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xyz=nativeValue126.xyz;
vec4 nativeValue127=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue127.x;
uint nativeUavAddress128=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress128<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress128]=(r6).xyzw;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue129.yzw;
uint nativeUavAddress130=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r3).xyzw;
uint nativeUavAddress131=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress131<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress131]=(r4).xyzw;
vec4 nativeValue132=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue132.w;
uint nativeUavAddress133=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
