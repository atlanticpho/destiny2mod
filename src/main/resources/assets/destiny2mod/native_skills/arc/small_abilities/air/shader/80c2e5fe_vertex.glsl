#version 430
uniform vec4 C_cb0[3];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[23];
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}
uniform sampler2D C_t2_load;uniform int C_t2_mipCount;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.w>=uint(C_t2_mipCount))return C_t2_outOfBounds;ivec2 extent=textureSize(C_t2_load,int(address.w));if(any(greaterThanEqual(address.xy,uvec2(extent))))return C_t2_outOfBounds;return texelFetch(C_t2_load,ivec2(address.xy),int(address.w));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11,r12;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[2]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
}else{
vec4 nativeValue7=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.x=nativeValue7.x;
vec4 nativeValue8=((v1).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r1.y=nativeValue8.y;
vec4 nativeValue9=intBitsToFloat(sourceFtoi((r1).xyxx));r1.xy=nativeValue9.xy;
vec4 nativeValue10=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r1).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx)))));r1.z=nativeValue10.z;
vec4 nativeValue11=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r1.w=nativeValue11.w;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r2.y=nativeValue13.y;
vec4 nativeValue14=mix((v4).xxxx,(r2).yyyy,notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r2.y=nativeValue14.y;
vec4 nativeValue15=uintBitsToFloat((floatBitsToUint((r1).zzzz))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r1.z=nativeValue15.z;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r1).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r1.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r2).yyyy),floatBitsToUint((r1).zzzz)));r1.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).zzzz)).xyzw);r3.xyzw=nativeValue18.xyzw;
vec4 nativeValue19=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))));r1.y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat((floatBitsToUint((r1).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))&uvec4(31u)));r2.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r2).yyyy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r2.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r2).yyyy))|(floatBitsToUint((r3).xxxx)));r2.y=nativeValue22.y;
vec4 nativeValue23=mix((r1).xxxx,(r2).yyyy,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.x=nativeValue23.x;
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r1).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u))),floatBitsToUint((r1).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u)))));r2.zw=nativeValue25.zw;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r1).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r1.x=nativeValue26.x;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r1).xxxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r1.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r1).xxxx))|(floatBitsToUint((r3).yyyy)));r1.x=nativeValue28.x;
vec4 nativeValue29=vec4(floatBitsToUint((r3).zwzz));r3.xy=nativeValue29.xy;
vec4 nativeValue30=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x00000000u,0x00000000u)));r3.xy=nativeValue30.xy;
vec4 nativeValue31=(C_cb1[int(floatBitsToInt(r2).y)+8]).wwww;r4.x=nativeValue31.x;
vec4 nativeValue32=(C_cb1[int(floatBitsToInt(r2).z)+8]).wwww;r4.y=nativeValue32.y;
vec4 nativeValue33=(C_cb1[int(floatBitsToInt(r2).w)+8]).wwww;r4.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r1).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r1.w=nativeValue34.w;
vec4 nativeValue35=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u))),floatBitsToUint((r1).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u)))));r3.zw=nativeValue35.zw;
vec4 nativeValue36=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx);r5.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r6.x=nativeValue37.x;
vec4 nativeValue38=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r3).z)+8]).wwww);r6.y=nativeValue38.y;
vec4 nativeValue39=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r3).w)+8]).wwww);r6.z=nativeValue39.z;
vec4 nativeValue40=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r3).z)+8]).xyzx);r7.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r3).yyyy)*((C_cb1[int(floatBitsToInt(r3).w)+8]).xxyz);r3.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r3).xxxx,(r5).xyzx);r5.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r4).xyzx,(r3).xxxx,(r6).xyzx);r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx,(r3).xxxx,(r7).xyzx);r6.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb1[int(floatBitsToInt(r2).w)+8]).xyzx,(r3).xxxx,(r3).yzwy);r3.xyz=nativeValue45.xyz;
if(floatBitsToUint((r2).xxxx).x!=0u){
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r1).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.x=nativeValue46.x;
vec4 nativeValue47=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).xxxx)).xyzw);r7.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=intBitsToFloat((floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).yyyy))))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000004u,0x00000004u)))&uvec4(31u)));r1.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r1).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r1).xyzw))|(floatBitsToUint((r7).xxyy)));r1.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=vec4(floatBitsToUint((r7).zwzz));r7.xy=nativeValue51.xy;
vec4 nativeValue52=((r7).xyxx)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x00000000u,0x00000000u)));r7.xy=nativeValue52.xy;
vec4 nativeValue53=uintBitsToFloat((floatBitsToUint((r1).yyyw))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u)))&uvec4(31u)));r7.zw=nativeValue53.zw;
vec4 nativeValue54=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001eu,0x0000001eu,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u))),floatBitsToUint((r1).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u)))));r1.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=((r7).xxxx)*((C_cb1[int(floatBitsToInt(r7).z)+8]).wwww);r8.x=nativeValue55.x;
vec4 nativeValue56=((r7).xxxx)*((C_cb1[int(floatBitsToInt(r1).x)+8]).wwww);r8.y=nativeValue56.y;
vec4 nativeValue57=((r7).xxxx)*((C_cb1[int(floatBitsToInt(r1).y)+8]).wwww);r8.z=nativeValue57.z;
vec4 nativeValue58=fma((r7).xxxx,(C_cb1[int(floatBitsToInt(r7).z)+8]).xyzx,(r5).xyzx);r9.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).xyzx)+((r8).xyzx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r7).xxxx,(C_cb1[int(floatBitsToInt(r1).x)+8]).xyzx,(r6).xyzx);r10.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r7).xxxx,(C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx,(r3).xyzx);r11.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r7).yyyy)*((C_cb1[int(floatBitsToInt(r7).w)+8]).wwww);r12.x=nativeValue62.x;
vec4 nativeValue63=((r7).yyyy)*((C_cb1[int(floatBitsToInt(r1).z)+8]).wwww);r12.y=nativeValue63.y;
vec4 nativeValue64=((r7).yyyy)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r12.z=nativeValue64.z;
vec4 nativeValue65=fma((r7).yyyy,(C_cb1[int(floatBitsToInt(r7).w)+8]).xyzx,(r9).xyzx);r5.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r8).xyzx)+((r12).xyzx);r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=fma((r7).yyyy,(C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx,(r10).xyzx);r6.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r7).yyyy,(C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx,(r11).xyzx);r3.xyz=nativeValue68.xyz;
}
}else{
vec4 nativeValue69=(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx;r5.xyz=nativeValue69.xyz;
vec4 nativeValue70=(C_cb1[int(floatBitsToInt(r2).y)+8]).wwww;r4.x=nativeValue70.x;
vec4 nativeValue71=(C_cb1[int(floatBitsToInt(r2).z)+8]).wwww;r4.y=nativeValue71.y;
vec4 nativeValue72=(C_cb1[int(floatBitsToInt(r2).w)+8]).wwww;r4.z=nativeValue72.z;
vec4 nativeValue73=(C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx;r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=(C_cb1[int(floatBitsToInt(r2).w)+8]).xyzx;r3.xyz=nativeValue74.xyz;
}
vec4 nativeValue75=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r1.xyz=nativeValue75.xyz;
vec4 nativeValue76=((r4).xyzx)+((C_cb12[15]).xyzx);r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=(r2).xxxx;r5.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r1.w=nativeValue78.w;
vec4 nativeValue79=vec4(dot(((r5).xyzw).xyzw,((r1).xyzw).xyzw));r4.x=nativeValue79.x;
vec4 nativeValue80=(r2).yyyy;r6.w=nativeValue80.w;
vec4 nativeValue81=vec4(dot(((r6).xyzw).xyzw,((r1).xyzw).xyzw));r4.y=nativeValue81.y;
vec4 nativeValue82=(r2).zzzz;r3.w=nativeValue82.w;
vec4 nativeValue83=vec4(dot(((r3).xyzw).xyzw,((r1).xyzw).xyzw));r4.z=nativeValue83.z;
vec4 nativeValue84=((r4).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((C_cb12[0]).xyzw,(r4).xxxx,(r1).xyzw);r1.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((C_cb12[2]).xyzw,(r4).zzzz,(r1).xyzw);r1.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=((r1).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.x=nativeValue88.x;
vec4 nativeValue89=inversesqrt((r1).xxxx);r1.x=nativeValue89.x;
vec4 nativeValue90=((r1).xxxx)*((v1).xyzx);r1.xyz=nativeValue90.xyz;
vec4 nativeValue91=vec4(dot(((r5).xyzx).xyz,((r1).xyzx).xyz));r2.x=nativeValue91.x;
vec4 nativeValue92=vec4(dot(((r6).xyzx).xyz,((r1).xyzx).xyz));r2.y=nativeValue92.y;
vec4 nativeValue93=vec4(dot(((r3).xyzx).xyz,((r1).xyzx).xyz));r2.z=nativeValue93.z;
vec4 nativeValue94=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.x=nativeValue94.x;
vec4 nativeValue95=inversesqrt((r1).xxxx);r1.x=nativeValue95.x;
vec4 nativeValue96=((r1).xxxx)*((r2).xyzx);r1.xyz=nativeValue96.xyz;
vec4 nativeValue97=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue97.w;
vec4 nativeValue98=inversesqrt((r1).wwww);r1.w=nativeValue98.w;
vec4 nativeValue99=((r1).wwww)*((v2).xyzx);r2.xyz=nativeValue99.xyz;
vec4 nativeValue100=vec4(dot(((r5).xyzx).xyz,((r2).xyzx).xyz));r5.x=nativeValue100.x;
vec4 nativeValue101=vec4(dot(((r6).xyzx).xyz,((r2).xyzx).xyz));r5.y=nativeValue101.y;
vec4 nativeValue102=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r5.z=nativeValue102.z;
vec4 nativeValue103=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.w=nativeValue103.w;
vec4 nativeValue104=inversesqrt((r1).wwww);r1.w=nativeValue104.w;
vec4 nativeValue105=((r1).wwww)*((r5).xyzz);r2.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r1).zxyz)*((r2).ywxy);r3.xyz=nativeValue106.xyz;
vec4 nativeValue107=fma((r1).yzxy,(r2).wxyw,-((r3).xyzx));r3.xyz=nativeValue107.xyz;
vec4 nativeValue108=((r3).xyzx)*((v2).wwww);o2.xyz=nativeValue108.xyz;
vec4 nativeValue109=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=((r4).xyzx)+((C_cb12[7]).xyzx);o4.xyz=nativeValue110.xyz;
vec4 nativeValue111=(r1).xyzx;o0.xyz=nativeValue111.xyz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue112.w;
vec4 nativeValue113=(r2).xyzw;o1.xyzw=nativeValue113.xyzw;
}
vec4 nativeValue114=sourceLoad_t2(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).xyzw;r1.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=((r0).xyxx)/((r0).wwww);r2.xy=nativeValue115.xy;
vec4 nativeValue116=fma((r1).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(r1).zwzz);r1.xy=nativeValue116.xy;
vec4 nativeValue117=fma((r2).xxxx,(r1).zzzz,(r1).xxxx);r1.x=nativeValue117.x;
vec4 nativeValue118=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.x=nativeValue118.x;
vec4 nativeValue119=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue119.x;
vec4 nativeValue120=fma((r2).yyyy,(r1).wwww,-((r1).xxxx));r3.y=nativeValue120.y;
vec4 nativeValue121=((r0).wwww)*((r3).xyxx);r0.xy=nativeValue121.xy;
vec4 nativeValue122=(r0).xyzw;o5.xyzw=nativeValue122.xyzw;
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TANGENT0;
in vec4 Attribute_TEXCOORD0;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
