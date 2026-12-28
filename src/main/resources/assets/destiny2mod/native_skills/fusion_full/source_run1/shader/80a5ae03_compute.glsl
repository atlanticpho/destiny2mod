#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[153];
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
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r2.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r4).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=sourceSat((r2).zwzz);r5.xy=nativeValue13.xy;
vec4 nativeValue14=fma((r5).xxyx,uintBitsToFloat(uvec4(0x3f199999u,0x00000000u,0x400cccbcu,0x00000000u)),uintBitsToFloat(uvec4(0x3e99999au,0x00000000u,0xbf999978u,0x00000000u)));r5.xz=nativeValue14.xz;
vec4 nativeValue15=((r5).yyyy)*((r5).yyyy);r0.w=nativeValue15.w;
vec4 nativeValue16=((r0).wwww)*((r5).zzzz);r0.w=nativeValue16.w;
vec4 nativeValue17=sourceMax((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.w=nativeValue17.w;
vec4 nativeValue18=((r0).wwww)*(uintBitsToFloat(uvec4(0x3ca3d70au,0x3ca3d70au,0x3ca3d70au,0x3ca3d70au)));r0.w=nativeValue18.w;
vec4 nativeValue19=((r0).yyyy)+((r1).wwww);r6.w=nativeValue19.w;
vec4 nativeValue20=fma((r3).xxyz,uintBitsToFloat(uvec4(0x00000000u,0x3e4ccccdu,0x3e4ccccdu,0x3e4ccccdu)),uintBitsToFloat(uvec4(0x00000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r5.yzw=nativeValue20.yzw;
vec4 nativeValue21=textureLod(C_t3_s1,((r5).yzwy).xyz,(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))).x).wxyz;r5.yzw=nativeValue21.yzw;
vec4 nativeValue22=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x40000000u,0x40000000u,0x40000000u)),uintBitsToFloat(uvec4(0x00000000u,0xbf800000u,0xbf800000u,0xbf800000u)));r5.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r5).yyzw)*((C_cb0[22]).xxxx);r5.yzw=nativeValue23.yzw;
vec4 nativeValue24=fma((r5).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x41f00000u,0x41f00000u,0x41f00000u)),(r1).xxyz);r5.yzw=nativeValue24.yzw;
vec4 nativeValue25=sourceSat((uintBitsToFloat(uvec4(0x40400000u,0x40400000u,0x40400000u,0x40400000u)))*((C_cb0[152]).xxxx));r0.y=nativeValue25.y;
vec4 nativeValue26=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue26.y;
vec4 nativeValue27=((r0).yyyy)*((r5).yyzw);r5.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r5).yzwy)*((C_cb0[133]).xxxx);r7.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r5).yzwy,(C_cb0[133]).xxxx,(r3).xyzx);r8.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r3).wwww)*((C_cb0[152]).xxxx);r0.y=nativeValue30.y;
vec4 nativeValue31=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).xxxx);r4.x=nativeValue31.x;
vec4 nativeValue32=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.y=nativeValue32.y;
vec4 nativeValue33=sqrt((r0).yyyy);r0.y=nativeValue33.y;
vec4 nativeValue34=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue34.w;
vec4 nativeValue35=((r1).xyzx)/((r1).wwww);r9.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue36.xyz;
vec4 nativeValue37=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue37.y;
vec4 nativeValue38=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=vec4(dot(((r5).yzwy).xyz,((r5).yzwy).xyz));r0.y=nativeValue39.y;
vec4 nativeValue40=sqrt((r0).yyyy);r0.y=nativeValue40.y;
vec4 nativeValue41=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r1.w=nativeValue41.w;
vec4 nativeValue42=((r5).yzwy)/((r1).wwww);r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r0).yyyy))*0xffffffffu);r0.y=nativeValue44.y;
vec4 nativeValue45=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r10.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue47.xyw;
vec4 nativeValue48=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue50.xyz;
vec4 nativeValue51=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue51.xyw;
vec4 nativeValue52=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue54.xy;
vec4 nativeValue55=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue55.xy;
vec4 nativeValue56=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue56.xy;
vec4 nativeValue57=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue57.xy;
vec4 nativeValue58=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue58.xy;
vec4 nativeValue59=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue59.xy;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue60.zw;
vec4 nativeValue61=sourceLoad_t1(floatBitsToUint((r11).xyww)).yxzw;r0.y=nativeValue61.y;
vec4 nativeValue62=fma((r0).yyyy,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue63.y;
vec4 nativeValue64=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue64.xy;
vec4 nativeValue65=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue65.xy;
vec4 nativeValue66=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue66.zw;
vec4 nativeValue67=sourceLoad_t1(floatBitsToUint((r12).xyww)).yzwx;r1.w=nativeValue67.w;
vec4 nativeValue68=fma((r1).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r1.w=nativeValue68.w;
vec4 nativeValue69=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r1).wwww);r1.w=nativeValue69.w;
vec4 nativeValue70=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r9.xyw=nativeValue70.xyw;
vec4 nativeValue71=fma((r9).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r9.xyw=nativeValue71.xyw;
vec4 nativeValue72=vec4(dot(((r9).xywx).xyz,((r9).xywx).xyz));r7.w=nativeValue72.w;
vec4 nativeValue73=inversesqrt((r7).wwww);r7.w=nativeValue73.w;
vec4 nativeValue74=((r7).wwww)*((r9).xyxw);r9.xyw=nativeValue74.xyw;
vec4 nativeValue75=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xywz;r10.xyw=nativeValue75.xyw;
vec4 nativeValue76=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue76.xyw;
vec4 nativeValue77=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r7.w=nativeValue77.w;
vec4 nativeValue78=inversesqrt((r7).wwww);r7.w=nativeValue78.w;
vec4 nativeValue79=((r7).wwww)*((r10).xyxw);r10.xyw=nativeValue79.xyw;
vec4 nativeValue80=((r0).yyyy)+(-((r1).wwww));r7.w=nativeValue80.w;
vec4 nativeValue81=vec4(dot(((r9).xywx).xyz,((r10).xywx).xyz));r8.w=nativeValue81.w;
vec4 nativeValue82=(-((r8).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r8.w=nativeValue82.w;
vec4 nativeValue83=(-((r9).zzzz))+((r0).yyyy);r0.y=nativeValue83.y;
vec4 nativeValue84=(-((r10).zzzz))+((r1).wwww);r1.w=nativeValue84.w;
vec4 nativeValue85=((r0).yyyy)*((r1).wwww);r9.x=nativeValue85.x;
vec4 nativeValue86=uintBitsToFloat(uvec4(lessThan((r9).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.x=nativeValue86.x;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan(abs((r7).wwww),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r7.w=nativeValue87.w;
vec4 nativeValue88=uintBitsToFloat((floatBitsToUint((r7).wwww))&(floatBitsToUint((r9).xxxx)));r7.w=nativeValue88.w;
vec4 nativeValue89=uintBitsToFloat(uvec4(lessThan((r8).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r8.w=nativeValue89.w;
vec4 nativeValue90=uintBitsToFloat((floatBitsToUint((r7).wwww))&(floatBitsToUint((r8).wwww)));r7.w=nativeValue90.w;
vec4 nativeValue91=(abs((r0).yyyy))+(abs((r1).wwww));r8.w=nativeValue91.w;
vec4 nativeValue92=(abs((r0).yyyy))/((r8).wwww);r0.y=nativeValue92.y;
vec4 nativeValue93=vec4(dot(((r10).xywx).xyz,((r5).yzwy).xyz));r8.w=nativeValue93.w;
vec4 nativeValue94=((r8).wwww)+((r8).wwww);r9.x=nativeValue94.x;
vec4 nativeValue95=fma(-((r9).xxxx),(r10).xywx,(r5).yzwy);r9.xyz=nativeValue95.xyz;
vec4 nativeValue96=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r0).yyyy,(r7).xyzx,(r3).xyzx);r7.xyz=nativeValue97.xyz;
vec4 nativeValue98=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue98.y;
vec4 nativeValue99=((r0).yyyy)*((r9).xyzx);r11.xyz=nativeValue99.xyz;
vec4 nativeValue100=fma((r11).xyzx,(C_cb0[22]).xxxx,(r7).xyzx);r7.xyz=nativeValue100.xyz;
vec4 nativeValue101=mix((r8).xyzx,(r7).xyzx,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r7.xyz=nativeValue101.xyz;
vec4 nativeValue102=mix((r5).yzwy,(r9).xyzx,notEqual(floatBitsToUint((r7).wwww),uvec4(0u)));r8.xyz=nativeValue102.xyz;
vec4 nativeValue103=uintBitsToFloat(uvec4(lessThan(abs((r1).wwww),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r0.y=nativeValue103.y;
vec4 nativeValue104=fma(-((r8).wwww),(r10).xywx,(r5).yzwy);r9.xyz=nativeValue104.xyz;
vec4 nativeValue105=vec4(dot(((r9).xyzx).xyz,((r9).xyzx).xyz));r0.w=nativeValue105.w;
vec4 nativeValue106=inversesqrt((r0).wwww);r0.w=nativeValue106.w;
vec4 nativeValue107=((r0).wwww)*((r9).xyzx);r9.xyz=nativeValue107.xyz;
vec4 nativeValue108=vec4(dot(((r9).xyzx).xyz,((r5).yzwy).xyz));r0.w=nativeValue108.w;
vec4 nativeValue109=(-((r5).xxxx))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r5.x=nativeValue109.x;
vec4 nativeValue110=((r0).wwww)*((r5).xxxx);r0.w=nativeValue110.w;
vec4 nativeValue111=uintBitsToFloat(uvec4(lessThan(abs((r8).wwww),uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u))))*0xffffffffu);r5.x=nativeValue111.x;
vec4 nativeValue112=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).xxxx)));r5.x=nativeValue112.x;
vec4 nativeValue113=uintBitsToFloat(uvec4(lessThan((r0).wwww,uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au))))*0xffffffffu);r5.y=nativeValue113.y;
vec4 nativeValue114=uintBitsToFloat((floatBitsToUint((r0).yyyy))&(floatBitsToUint((r5).yyyy)));r0.y=nativeValue114.y;
vec4 nativeValue115=mix((r0).wwww,uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.w=nativeValue115.w;
vec4 nativeValue116=((r0).wwww)*((r9).xxyz);r5.yzw=nativeValue116.yzw;
vec4 nativeValue117=mix((r8).xxyz,(r5).yyzw,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r5.yzw=nativeValue117.yzw;
vec4 nativeValue118=(-((r7).xyzx))+((C_cb12[7]).xyzx);r8.xyz=nativeValue118.xyz;
vec4 nativeValue119=vec4(dot(((r8).xyzx).xyz,((r8).xyzx).xyz));r0.w=nativeValue119.w;
vec4 nativeValue120=inversesqrt((r0).wwww);r0.w=nativeValue120.w;
vec4 nativeValue121=((r0).wwww)*((r8).xyzx);r8.xyz=nativeValue121.xyz;
vec4 nativeValue122=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x3c23d70au,0x3c23d70au,0x3c23d70au,0x3c23d70au)));r0.w=nativeValue122.w;
vec4 nativeValue123=fma((r8).xyzx,(r0).wwww,(r3).xyzx);r8.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r5).yzwy,(C_cb0[22]).xxxx,(r8).xyzx);r8.xyz=nativeValue124.xyz;
vec4 nativeValue125=mix((r7).xyzx,(r8).xyzx,notEqual(floatBitsToUint((r5).xxxx),uvec4(0u)));r7.xyz=nativeValue125.xyz;
vec4 nativeValue126=uintBitsToFloat((floatBitsToUint((r5).xxxx))&(floatBitsToUint((r0).yyyy)));r0.y=nativeValue126.y;
vec4 nativeValue127=mix((r7).xyzx,(r3).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r3.xyz=nativeValue127.xyz;
vec4 nativeValue128=mix((r5).yzwy,(r1).xyzx,notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r6.xyz=nativeValue128.xyz;
vec4 nativeValue129=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint((r0).xxxx)));r0.x=nativeValue129.x;
uint nativeUavAddress130=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress130<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress130]=(r6).xyzw;
vec4 nativeValue131=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000002u,0x00000003u)))));r0.yzw=nativeValue131.yzw;
uint nativeUavAddress132=(floatBitsToUint((r0).yyyy)).x;
if(nativeUavAddress132<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress132]=(r3).xyzw;
uint nativeUavAddress133=(floatBitsToUint((r0).zzzz)).x;
if(nativeUavAddress133<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress133]=(r4).xyzw;
uint nativeUavAddress134=(floatBitsToUint((r0).wwww)).x;
if(nativeUavAddress134<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress134]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
