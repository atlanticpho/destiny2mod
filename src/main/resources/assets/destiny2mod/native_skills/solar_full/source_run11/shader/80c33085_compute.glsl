#version 430
layout(local_size_x=64,local_size_y=1,local_size_z=1)in;
uniform vec4 C_cb0[189];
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
vec4 nativeValue5=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).yyyy));r0.y=nativeValue5.y;
vec4 nativeValue6=sourceLoad_t2(floatBitsToUint((r0).yyyy)).xyzw;r1.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r2.xyzw=nativeValue7.xyzw;
vec4 nativeValue8=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;r5.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue11.xy;
vec4 nativeValue12=((C_cb0[22]).xxxx)/((r5).yyyy);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)+((r3).wwww);r6.w=nativeValue13.w;
vec4 nativeValue14=sourceSat((C_cb0[188]).xxxx);r0.y=nativeValue14.y;
vec4 nativeValue15=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue15.y;
vec4 nativeValue16=((r0).yyyy)*((r1).xxyz);r7.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r7).yyzw)*((C_cb0[175]).xxxx);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((r7).yzwy,(C_cb0[175]).xxxx,(r3).xyzx);r8.xyz=nativeValue18.xyz;
vec4 nativeValue19=((r4).xxxx)*((C_cb0[188]).xxxx);r3.w=nativeValue19.w;
vec4 nativeValue20=fma((r3).wwww,uintBitsToFloat(uvec4(0x40c90fdbu,0x40c90fdbu,0x40c90fdbu,0x40c90fdbu)),(r4).yyyy);r4.y=nativeValue20.y;
vec4 nativeValue21=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r3.w=nativeValue21.w;
vec4 nativeValue22=sqrt((r3).wwww);r3.w=nativeValue22.w;
vec4 nativeValue23=((r3).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue23.w;
vec4 nativeValue24=((r1).xyzx)/((r8).wwww);r9.xyz=nativeValue24.xyz;
vec4 nativeValue25=fma((r9).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r3).xyzx);r9.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r3).wwww))*0xffffffffu);r3.w=nativeValue26.w;
vec4 nativeValue27=mix((r3).xyzx,(r9).xyzx,notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r9.xyz=nativeValue27.xyz;
vec4 nativeValue28=vec4(dot(((r7).yzwy).xyz,((r7).yzwy).xyz));r3.w=nativeValue28.w;
vec4 nativeValue29=sqrt((r3).wwww);r3.w=nativeValue29.w;
vec4 nativeValue30=((r3).wwww)+(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)));r8.w=nativeValue30.w;
vec4 nativeValue31=((r7).yzwy)/((r8).wwww);r10.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r10).xyzx,uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x00000000u)),(r8).xyzx);r10.xyz=nativeValue32.xyz;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r3).wwww))*0xffffffffu);r8.w=nativeValue33.w;
vec4 nativeValue34=mix((r8).xyzx,(r10).xyzx,notEqual(floatBitsToUint((r8).wwww),uvec4(0u)));r10.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r9).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((C_cb12[0]).xyxw,(r9).xxxx,(r11).xyxz);r9.xyw=nativeValue36.xyw;
vec4 nativeValue37=fma((C_cb12[2]).xywx,(r9).zzzz,(r9).xywx);r9.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r9).xyzx)+((C_cb12[3]).xywx);r9.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r10).yyyy)*((C_cb12[1]).xywx);r11.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((C_cb12[0]).xyxw,(r10).xxxx,(r11).xyxz);r10.xyw=nativeValue40.xyw;
vec4 nativeValue41=fma((C_cb12[2]).xywx,(r10).zzzz,(r10).xywx);r10.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r10).xyzx)+((C_cb12[3]).xywx);r10.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r9).xyxx)/((r9).zzzz);r9.xy=nativeValue43.xy;
vec4 nativeValue44=fma((r9).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r9.xy=nativeValue44.xy;
vec4 nativeValue45=((r10).xyxx)/((r10).zzzz);r10.xy=nativeValue45.xy;
vec4 nativeValue46=fma((r10).xyxx,uintBitsToFloat(uvec4(0x3f000000u,0xbf000000u,0x00000000u,0x00000000u)),uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x00000000u,0x00000000u)));r10.xy=nativeValue46.xy;
vec4 nativeValue47=((r9).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue47.xy;
vec4 nativeValue48=intBitsToFloat(sourceFtoi((r9).xyxx));r11.xy=nativeValue48.xy;
vec4 nativeValue49=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r11.zw=nativeValue49.zw;
vec4 nativeValue50=sourceLoad_t1(floatBitsToUint((r11).xyww)).yzwx;r8.w=nativeValue50.w;
vec4 nativeValue51=fma((r8).wwww,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r8.w=nativeValue51.w;
vec4 nativeValue52=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r8).wwww);r8.w=nativeValue52.w;
vec4 nativeValue53=((r10).xyxx)*((C_cb12[12]).xyxx);r9.xy=nativeValue53.xy;
vec4 nativeValue54=intBitsToFloat(sourceFtoi((r9).xyxx));r12.xy=nativeValue54.xy;
vec4 nativeValue55=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r12.zw=nativeValue55.zw;
vec4 nativeValue56=sourceLoad_t1(floatBitsToUint((r12).xyww)).xyzw;r9.x=nativeValue56.x;
vec4 nativeValue57=fma((r9).xxxx,(C_cb0[0]).yyyy,(C_cb0[0]).xxxx);r9.x=nativeValue57.x;
vec4 nativeValue58=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r9).xxxx);r9.x=nativeValue58.x;
vec4 nativeValue59=sourceLoad_t0(floatBitsToUint((r11).xyzw)).xywz;r10.xyw=nativeValue59.xyw;
vec4 nativeValue60=fma((r10).xyxw,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x40000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0xbf800000u)));r10.xyw=nativeValue60.xyw;
vec4 nativeValue61=vec4(dot(((r10).xywx).xyz,((r10).xywx).xyz));r9.y=nativeValue61.y;
vec4 nativeValue62=inversesqrt((r9).yyyy);r9.y=nativeValue62.y;
vec4 nativeValue63=((r9).yyyy)*((r10).xyxw);r10.xyw=nativeValue63.xyw;
vec4 nativeValue64=sourceLoad_t0(floatBitsToUint((r12).xyzw)).xyzw;r11.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r11).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0x00000000u)));r11.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(dot(((r11).xyzx).xyz,((r11).xyzx).xyz));r9.y=nativeValue66.y;
vec4 nativeValue67=inversesqrt((r9).yyyy);r9.y=nativeValue67.y;
vec4 nativeValue68=((r9).yyyy)*((r11).xyzx);r11.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r8).wwww)+(-((r9).xxxx));r9.y=nativeValue69.y;
vec4 nativeValue70=vec4(dot(((r10).xywx).xyz,((r11).xyzx).xyz));r9.w=nativeValue70.w;
vec4 nativeValue71=(-((r9).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r9.w=nativeValue71.w;
vec4 nativeValue72=(-((r9).zzzz))+((r8).wwww);r8.w=nativeValue72.w;
vec4 nativeValue73=(-((r10).zzzz))+((r9).xxxx);r9.x=nativeValue73.x;
vec4 nativeValue74=((r8).wwww)*((r9).xxxx);r9.z=nativeValue74.z;
vec4 nativeValue75=uintBitsToFloat(uvec4(lessThan((r9).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r9.z=nativeValue75.z;
vec4 nativeValue76=uintBitsToFloat(uvec4(lessThan(abs((r9).yyyy),uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u))))*0xffffffffu);r9.y=nativeValue76.y;
vec4 nativeValue77=uintBitsToFloat((floatBitsToUint((r9).yyyy))&(floatBitsToUint((r9).zzzz)));r9.y=nativeValue77.y;
vec4 nativeValue78=uintBitsToFloat(uvec4(lessThan((r9).wwww,uintBitsToFloat(uvec4(0x3f19999au,0x3f19999au,0x3f19999au,0x3f19999au))))*0xffffffffu);r9.z=nativeValue78.z;
vec4 nativeValue79=uintBitsToFloat((floatBitsToUint((r9).zzzz))&(floatBitsToUint((r9).yyyy)));r9.y=nativeValue79.y;
vec4 nativeValue80=(abs((r8).wwww))+(abs((r9).xxxx));r9.z=nativeValue80.z;
vec4 nativeValue81=(abs((r8).wwww))/((r9).zzzz);r8.w=nativeValue81.w;
vec4 nativeValue82=((r1).wwww)+((C_cb0[22]).xxxx);r7.x=nativeValue82.x;
vec4 nativeValue83=vec4(dot(((r11).xyzx).xyz,((r7).yzwy).xyz));r1.w=nativeValue83.w;
vec4 nativeValue84=((r1).wwww)+((r1).wwww);r1.w=nativeValue84.w;
vec4 nativeValue85=fma(-((r1).wwww),(r11).xyzx,(r7).yzwy);r10.xyz=nativeValue85.xyz;
vec4 nativeValue86=((r10).xxyz)*(uintBitsToFloat(uvec4(0x00000000u,0x3a83126fu,0x3a83126fu,0x3a83126fu)));r10.yzw=nativeValue86.yzw;
vec4 nativeValue87=fma((r8).wwww,(r0).yyzw,(r3).xxyz);r0.yzw=nativeValue87.yzw;
vec4 nativeValue88=(-((r8).wwww))+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.w=nativeValue88.w;
vec4 nativeValue89=((r1).wwww)*((r10).yzwy);r11.xyz=nativeValue89.xyz;
vec4 nativeValue90=fma((r11).xxyz,(C_cb0[22]).xxxx,(r0).yyzw);r0.yzw=nativeValue90.yzw;
vec4 nativeValue91=mix((r8).xxyz,(r0).yyzw,notEqual(floatBitsToUint((r9).yyyy),uvec4(0u)));r0.yzw=nativeValue91.yzw;
vec4 nativeValue92=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r10.x=nativeValue92.x;
vec4 nativeValue93=mix((r7).yzwx,(r10).yzwx,notEqual(floatBitsToUint((r9).yyyy),uvec4(0u)));r7.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(abs((r9).xxxx),uintBitsToFloat(uvec4(0x3dcccccdu,0x3dcccccdu,0x3dcccccdu,0x3dcccccdu))))*0xffffffffu);r1.w=nativeValue94.w;
vec4 nativeValue95=uintBitsToFloat(uvec4(lessThan((r3).wwww,uintBitsToFloat(uvec4(0x42dc0000u,0x42dc0000u,0x42dc0000u,0x42dc0000u))))*0xffffffffu);r3.w=nativeValue95.w;
vec4 nativeValue96=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint((r3).wwww)));r1.w=nativeValue96.w;
vec4 nativeValue97=mix((r0).yzwy,(r3).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r6.xyz=nativeValue97.xyz;
vec4 nativeValue98=mix((r7).xyzx,(r1).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r7.xyz=nativeValue98.xyz;
vec4 nativeValue99=uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))*floatBitsToUint((uintBitsToFloat(uvec4(gl_GlobalInvocationID,0u))).xxxx)+floatBitsToUint((r0).xxxx));r0.x=nativeValue99.x;
uint nativeUavAddress100=(floatBitsToUint((r0).xxxx)).x;
if(nativeUavAddress100<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress100]=(r7).xyzw;
vec4 nativeValue101=uintBitsToFloat((floatBitsToUint((r0).xxxx))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000003u,0x00000004u)))));r1.xyzw=nativeValue101.xyzw;
uint nativeUavAddress102=(floatBitsToUint((r1).xxxx)).x;
if(nativeUavAddress102<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress102]=(r6).xyzw;
uint nativeUavAddress103=(floatBitsToUint((r1).yyyy)).x;
if(nativeUavAddress103<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress103]=(r4).xyzw;
uint nativeUavAddress104=(floatBitsToUint((r1).zzzz)).x;
if(nativeUavAddress104<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress104]=(r5).xyzw;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.zw=nativeValue105.zw;
uint nativeUavAddress106=(floatBitsToUint((r1).wwww)).x;
if(nativeUavAddress106<uint(nativeU_u0.length()))nativeU_u0[nativeUavAddress106]=(r2).xyzw;
}
return;
}

void main(){d2SourceCompute();}
