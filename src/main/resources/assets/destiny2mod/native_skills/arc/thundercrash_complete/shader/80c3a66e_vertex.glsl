#version 430
uniform vec4 C_cb0[4];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[23];
uniform usamplerBuffer C_t1_load;uniform uvec4 C_t1_outOfBounds;
uvec4 sourceLoad_t1(uvec4 address){if(address.x>=uint(textureSize(C_t1_load)))return C_t1_outOfBounds;return texelFetch(C_t1_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9,r10,r11;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[3]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o0.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue4.xyzw;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyz=nativeValue5.xyz;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o4.xyz=nativeValue6.xyz;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.xyz=nativeValue7.xyz;
}else{
vec4 nativeValue8=((v0).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r0.x=nativeValue8.x;
vec4 nativeValue9=((v1).wwww)*(uintBitsToFloat(uvec4(0x46fffe33u,0x46fffe33u,0x46fffe33u,0x46fffe33u)));r0.y=nativeValue9.y;
vec4 nativeValue10=intBitsToFloat(sourceFtoi((r0).xyxx));r0.xy=nativeValue10.xy;
vec4 nativeValue11=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat((uvec4(0u)-floatBitsToUint((r0).xxxx)))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx)))));r0.z=nativeValue11.z;
vec4 nativeValue12=uintBitsToFloat(uvec4(greaterThanEqual(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000800u,0x00000800u,0x00000800u,0x00000800u)))))))*0xffffffffu);r0.w=nativeValue12.w;
vec4 nativeValue13=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat((floatBitsToUint((v4).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r1.y=nativeValue14.y;
vec4 nativeValue15=mix((v4).xxxx,(r1).yyyy,notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r1.y=nativeValue15.y;
vec4 nativeValue16=uintBitsToFloat((floatBitsToUint((r0).zzzz))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u)))&uvec4(31u)));r0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffc000u,0xffffc000u,0xffffc000u,0xffffc000u)))));r0.z=nativeValue17.z;
vec4 nativeValue18=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000003u,0x00000003u,0x00000003u,0x00000003u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))),floatBitsToUint((r1).yyyy),floatBitsToUint((r0).zzzz)));r0.z=nativeValue18.z;
vec4 nativeValue19=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).zzzz)).xyzw);r2.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=intBitsToFloat(max(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))));r0.y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u)))&uvec4(31u)));r1.y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat((floatBitsToUint((r1).yyyy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r1.y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r2).xxxx)));r1.y=nativeValue23.y;
vec4 nativeValue24=mix((r0).xxxx,(r1).yyyy,notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r1.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u))),floatBitsToUint((r0).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u)))));r1.zw=nativeValue26.zw;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r0).xxxx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r0.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r2).yyyy)));r0.x=nativeValue29.x;
vec4 nativeValue30=vec4(floatBitsToUint((r2).zwzz));r2.xy=nativeValue30.xy;
vec4 nativeValue31=((r2).xyxx)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x00000000u,0x00000000u)));r2.xy=nativeValue31.xy;
vec4 nativeValue32=(C_cb1[int(floatBitsToInt(r1).y)+8]).wwww;r3.x=nativeValue32.x;
vec4 nativeValue33=(C_cb1[int(floatBitsToInt(r1).z)+8]).wwww;r3.y=nativeValue33.y;
vec4 nativeValue34=(C_cb1[int(floatBitsToInt(r1).w)+8]).wwww;r3.z=nativeValue34.z;
vec4 nativeValue35=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u))),floatBitsToUint((r0).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000002u)))));r2.zw=nativeValue36.zw;
vec4 nativeValue37=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r0).w)+8]).xyzx);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r0).w)+8]).wwww);r5.x=nativeValue38.x;
vec4 nativeValue39=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r5.y=nativeValue39.y;
vec4 nativeValue40=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r2).w)+8]).wwww);r5.z=nativeValue40.z;
vec4 nativeValue41=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx);r6.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r2).yyyy)*((C_cb1[int(floatBitsToInt(r2).w)+8]).xxyz);r2.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx,(r2).xxxx,(r4).xyzx);r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r3).xyzx,(r2).xxxx,(r5).xyzx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx,(r2).xxxx,(r6).xyzx);r5.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx,(r2).xxxx,(r2).yzwy);r2.xyz=nativeValue46.xyz;
if(floatBitsToUint((r1).xxxx).x!=0u){
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).xxxx)).xyzw);r6.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=intBitsToFloat((floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000004u,0x00000004u)))&uvec4(31u)));r0.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r0).xyzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r0.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).xyzw))|(floatBitsToUint((r6).xxyy)));r0.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=vec4(floatBitsToUint((r6).zwzz));r6.xy=nativeValue52.xy;
vec4 nativeValue53=((r6).xyxx)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x00000000u,0x00000000u)));r6.xy=nativeValue53.xy;
vec4 nativeValue54=uintBitsToFloat((floatBitsToUint((r0).yyyw))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000002u,0x00000002u)))&uvec4(31u)));r6.zw=nativeValue54.zw;
vec4 nativeValue55=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001eu,0x0000001eu,0x0000001eu,0x0000001eu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u))),floatBitsToUint((r0).xyzw),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000002u,0x00000001u,0x00000002u)))));r0.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=((r6).xxxx)*((C_cb1[int(floatBitsToInt(r6).z)+8]).wwww);r7.x=nativeValue56.x;
vec4 nativeValue57=((r6).xxxx)*((C_cb1[int(floatBitsToInt(r0).x)+8]).wwww);r7.y=nativeValue57.y;
vec4 nativeValue58=((r6).xxxx)*((C_cb1[int(floatBitsToInt(r0).y)+8]).wwww);r7.z=nativeValue58.z;
vec4 nativeValue59=fma((r6).xxxx,(C_cb1[int(floatBitsToInt(r6).z)+8]).xyzx,(r4).xyzx);r8.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r3).xyzx)+((r7).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r6).xxxx,(C_cb1[int(floatBitsToInt(r0).x)+8]).xyzx,(r5).xyzx);r9.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r6).xxxx,(C_cb1[int(floatBitsToInt(r0).y)+8]).xyzx,(r2).xyzx);r10.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r6).yyyy)*((C_cb1[int(floatBitsToInt(r6).w)+8]).wwww);r11.x=nativeValue63.x;
vec4 nativeValue64=((r6).yyyy)*((C_cb1[int(floatBitsToInt(r0).z)+8]).wwww);r11.y=nativeValue64.y;
vec4 nativeValue65=((r6).yyyy)*((C_cb1[int(floatBitsToInt(r0).w)+8]).wwww);r11.z=nativeValue65.z;
vec4 nativeValue66=fma((r6).yyyy,(C_cb1[int(floatBitsToInt(r6).w)+8]).xyzx,(r8).xyzx);r4.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r7).xyzx)+((r11).xyzx);r3.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((r6).yyyy,(C_cb1[int(floatBitsToInt(r0).z)+8]).xyzx,(r9).xyzx);r5.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((r6).yyyy,(C_cb1[int(floatBitsToInt(r0).w)+8]).xyzx,(r10).xyzx);r2.xyz=nativeValue69.xyz;
}
}else{
vec4 nativeValue70=(C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx;r4.xyz=nativeValue70.xyz;
vec4 nativeValue71=(C_cb1[int(floatBitsToInt(r1).y)+8]).wwww;r3.x=nativeValue71.x;
vec4 nativeValue72=(C_cb1[int(floatBitsToInt(r1).z)+8]).wwww;r3.y=nativeValue72.y;
vec4 nativeValue73=(C_cb1[int(floatBitsToInt(r1).w)+8]).wwww;r3.z=nativeValue73.z;
vec4 nativeValue74=(C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx;r5.xyz=nativeValue74.xyz;
vec4 nativeValue75=(C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx;r2.xyz=nativeValue75.xyz;
}
vec4 nativeValue76=fma((v0).xyzx,(C_cb1[5]).wwww,(C_cb1[5]).xyzx);r0.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r3).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=(r1).xxxx;r4.w=nativeValue78.w;
vec4 nativeValue79=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));r0.w=nativeValue79.w;
vec4 nativeValue80=vec4(dot(((r4).xyzw).xyzw,((r0).xyzw).xyzw));r3.x=nativeValue80.x;
vec4 nativeValue81=(r1).yyyy;r5.w=nativeValue81.w;
vec4 nativeValue82=vec4(dot(((r5).xyzw).xyzw,((r0).xyzw).xyzw));r3.y=nativeValue82.y;
vec4 nativeValue83=(r1).zzzz;r2.w=nativeValue83.w;
vec4 nativeValue84=vec4(dot(((r2).xyzw).xyzw,((r0).xyzw).xyzw));r3.z=nativeValue84.z;
vec4 nativeValue85=((r3).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((C_cb12[0]).xyzw,(r3).xxxx,(r0).xyzw);r0.xyzw=nativeValue86.xyzw;
vec4 nativeValue87=fma((C_cb12[2]).xyzw,(r3).zzzz,(r0).xyzw);r0.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r0).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.x=nativeValue89.x;
vec4 nativeValue90=inversesqrt((r1).xxxx);r1.x=nativeValue90.x;
vec4 nativeValue91=((r1).xxxx)*((v1).xyzx);r1.xyz=nativeValue91.xyz;
vec4 nativeValue92=vec4(dot(((r4).xyzx).xyz,((r1).xyzx).xyz));r6.x=nativeValue92.x;
vec4 nativeValue93=vec4(dot(((r5).xyzx).xyz,((r1).xyzx).xyz));r6.y=nativeValue93.y;
vec4 nativeValue94=vec4(dot(((r2).xyzx).xyz,((r1).xyzx).xyz));r6.z=nativeValue94.z;
vec4 nativeValue95=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r1.x=nativeValue95.x;
vec4 nativeValue96=inversesqrt((r1).xxxx);r1.x=nativeValue96.x;
vec4 nativeValue97=((r1).xxxx)*((r6).xyzx);r1.xyz=nativeValue97.xyz;
vec4 nativeValue98=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue98.w;
vec4 nativeValue99=inversesqrt((r1).wwww);r1.w=nativeValue99.w;
vec4 nativeValue100=((r1).wwww)*((v2).xyzx);r6.xyz=nativeValue100.xyz;
vec4 nativeValue101=vec4(dot(((r4).xyzx).xyz,((r6).xyzx).xyz));r4.x=nativeValue101.x;
vec4 nativeValue102=vec4(dot(((r5).xyzx).xyz,((r6).xyzx).xyz));r4.y=nativeValue102.y;
vec4 nativeValue103=vec4(dot(((r2).xyzx).xyz,((r6).xyzx).xyz));r4.z=nativeValue103.z;
vec4 nativeValue104=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r1.w=nativeValue104.w;
vec4 nativeValue105=inversesqrt((r1).wwww);r1.w=nativeValue105.w;
vec4 nativeValue106=((r1).wwww)*((r4).xyzz);r2.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r1).zxyz)*((r2).ywxy);r4.xyz=nativeValue107.xyz;
vec4 nativeValue108=fma((r1).yzxy,(r2).wxyw,-((r4).xyzx));r4.xyz=nativeValue108.xyz;
vec4 nativeValue109=((r4).xyzx)*((v2).wwww);o2.xyz=nativeValue109.xyz;
vec4 nativeValue110=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=((r3).xyzx)+((C_cb12[7]).xyzx);r3.xyz=nativeValue111.xyz;
vec4 nativeValue112=((r1).xyzx)*((C_cb0[1]).xxxx);r4.xyz=nativeValue112.xyz;
vec4 nativeValue113=fma((r1).xyzx,(C_cb0[1]).xxxx,(r3).xyzx);o4.xyz=nativeValue113.xyz;
vec4 nativeValue114=((r4).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue114.xyzw;
vec4 nativeValue115=fma((C_cb12[0]).xyzw,(r4).xxxx,(r3).xyzw);r3.xyzw=nativeValue115.xyzw;
vec4 nativeValue116=fma((C_cb12[2]).xyzw,(r4).zzzz,(r3).xyzw);r3.xyzw=nativeValue116.xyzw;
vec4 nativeValue117=((r0).xyzw)+((r3).xyzw);o6.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=(r1).xyzx;o0.xyz=nativeValue118.xyz;
vec4 nativeValue119=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue119.w;
vec4 nativeValue120=(r2).xyzw;o1.xyzw=nativeValue120.xyzw;
vec4 nativeValue121=(v0).xyzx;o5.xyz=nativeValue121.xyz;
}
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
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_POSITION0).xyzw;v1.xyzw=(Attribute_NORMAL0).xyzw;v2.xyzw=(Attribute_TANGENT0).xyzw;v3.xy=(Attribute_TEXCOORD0).xy;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyzw=o1.xyzw;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;Native_TEXCOORD5.xyz=o5.xyz;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
