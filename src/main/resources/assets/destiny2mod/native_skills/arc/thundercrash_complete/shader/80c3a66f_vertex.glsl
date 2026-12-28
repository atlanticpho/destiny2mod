#version 430
uniform vec4 C_cb0[4];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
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
vec4 nativeValue25=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r1.y=nativeValue25.y;
vec4 nativeValue26=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001fu,0x0000001fu,0x0000001fu,0x0000001fu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u))),floatBitsToUint((r0).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue26.x;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r0).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r0).wwww))|(floatBitsToUint((r2).yyyy)));r0.w=nativeValue29.w;
vec4 nativeValue30=vec4(floatBitsToUint((r2).zzzw));r1.zw=nativeValue30.zw;
vec4 nativeValue31=((r1).zzzz)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)));r1.z=nativeValue31.z;
vec4 nativeValue32=(C_cb1[int(floatBitsToInt(r1).y)+8]).wwww;r2.x=nativeValue32.x;
vec4 nativeValue33=(C_cb1[int(floatBitsToInt(r0).x)+8]).wwww;r2.y=nativeValue33.y;
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r0).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r2.z=nativeValue34.z;
vec4 nativeValue35=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001fu,0x0000001fu,0x0000001fu,0x0000001fu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u))),floatBitsToUint((r0).wwww),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.w=nativeValue35.w;
vec4 nativeValue36=vec4(dot(((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r1).y)+8]).xyzw).xyzw));r2.w=nativeValue36.w;
vec4 nativeValue37=uintBitsToFloat(uvec4(greaterThanEqual((r2).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.w=nativeValue37.w;
vec4 nativeValue38=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r2.w=nativeValue38.w;
vec4 nativeValue39=((r1).wwww)*((r2).wwww);r1.w=nativeValue39.w;
vec4 nativeValue40=((r1).wwww)*((C_cb1[int(floatBitsToInt(r2).z)+8]).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r1).wwww)*((C_cb1[int(floatBitsToInt(r0).w)+8]).xyzx);r4.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r1).wwww)*((C_cb1[int(floatBitsToInt(r2).z)+8]).wwww);r5.x=nativeValue42.x;
vec4 nativeValue43=((r1).wwww)*((C_cb1[int(floatBitsToInt(r0).w)+8]).wwww);r5.y=nativeValue43.y;
vec4 nativeValue44=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx,(r3).xyzx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r1).zzzz,(C_cb1[int(floatBitsToInt(r0).x)+8]).xyzx,(r4).xyzx);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r1).zzzz,(r2).yyyx,(r5).yyyx);r1.zw=nativeValue46.zw;
if(floatBitsToUint((r1).xxxx).x!=0u){
vec4 nativeValue47=uintBitsToFloat((floatBitsToUint((r0).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.z=nativeValue47.z;
vec4 nativeValue48=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r0).zzzz)).xyzw);r2.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=intBitsToFloat((floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000004u,0x00000000u)))&uvec4(31u)));r0.yz=nativeValue49.yz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r0).yyzy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000700u,0x00000700u,0x00000000u)))));r0.yz=nativeValue50.yz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r0).yyzy))|(floatBitsToUint((r2).xxyx)));r0.yz=nativeValue51.yz;
vec4 nativeValue52=uintBitsToFloat((floatBitsToUint((r0).yzyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000000u,0x00000000u)))&uvec4(31u)));r2.xy=nativeValue52.xy;
vec4 nativeValue53=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x0000001fu,0x0000001fu,0x00000000u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000001u,0x00000000u))),floatBitsToUint((r0).yyzy),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000001u,0x00000000u)))));r0.yz=nativeValue53.yz;
vec4 nativeValue54=vec4(dot(((C_cb1[int(floatBitsToInt(r2).x)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r1).y)+8]).xyzw).xyzw));r0.w=nativeValue54.w;
vec4 nativeValue55=vec4(floatBitsToUint((r2).zzzw));r2.zw=nativeValue55.zw;
vec4 nativeValue56=uintBitsToFloat(uvec4(greaterThanEqual((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue56.w;
vec4 nativeValue57=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r0).wwww),uvec4(0u)));r0.w=nativeValue57.w;
vec4 nativeValue58=((r0).wwww)*((r2).zzzz);r0.w=nativeValue58.w;
vec4 nativeValue59=((r0).wwww)*((C_cb1[int(floatBitsToInt(r2).x)+8]).wwww);r5.x=nativeValue59.x;
vec4 nativeValue60=((r0).wwww)*((C_cb1[int(floatBitsToInt(r0).y)+8]).wwww);r5.y=nativeValue60.y;
vec4 nativeValue61=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r2).x)+8]).xyzx,(r3).xyzx);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r0).wwww,(C_cb1[int(floatBitsToInt(r0).y)+8]).xyzx,(r4).xyzx);r7.xyz=nativeValue62.xyz;
vec4 nativeValue63=((r1).wwwz)+((r5).xxxy);r0.yw=nativeValue63.yw;
vec4 nativeValue64=vec4(dot(((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r1).y)+8]).xyzw).xyzw));r1.x=nativeValue64.x;
vec4 nativeValue65=uintBitsToFloat(uvec4(greaterThanEqual((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.x=nativeValue65.x;
vec4 nativeValue66=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));r1.x=nativeValue66.x;
vec4 nativeValue67=((r1).xxxx)*((r2).wwww);r1.x=nativeValue67.x;
vec4 nativeValue68=((r1).xxxx)*((C_cb1[int(floatBitsToInt(r2).y)+8]).wwww);r5.x=nativeValue68.x;
vec4 nativeValue69=((r1).xxxx)*((C_cb1[int(floatBitsToInt(r0).z)+8]).wwww);r5.y=nativeValue69.y;
vec4 nativeValue70=fma((r1).xxxx,(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r6).xyzx);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=fma((r1).xxxx,(C_cb1[int(floatBitsToInt(r0).z)+8]).xyzx,(r7).xyzx);r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r0).wwwy)+((r5).yyyx);r1.zw=nativeValue72.zw;
vec4 nativeValue73=(r1).wwww;r3.w=nativeValue73.w;
}else{
vec4 nativeValue74=(r1).wwww;r3.w=nativeValue74.w;
}
vec4 nativeValue75=vec4(dot(((r3).xyzw).xyzw,((r3).xyzw).xyzw));r0.y=nativeValue75.y;
vec4 nativeValue76=sqrt((r0).yyyy);r0.y=nativeValue76.y;
vec4 nativeValue77=((r3).xyzx)/((r0).yyyy);r2.xyz=nativeValue77.xyz;
vec4 nativeValue78=((r4).xyzx)/((r0).yyyy);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=(r3).wwww;r1.w=nativeValue79.w;
vec4 nativeValue80=((r1).zzwz)/((r0).yyyy);r0.yz=nativeValue80.yz;
vec4 nativeValue81=(r0).zzzz;r2.w=nativeValue81.w;
}else{
vec4 nativeValue82=(C_cb1[int(floatBitsToInt(r0).x)+8]).xyzx;r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=(C_cb1[int(floatBitsToInt(r1).y)+8]).xyzw;r2.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=(C_cb1[int(floatBitsToInt(r0).x)+8]).wwww;r0.y=nativeValue84.y;
}
vec4 nativeValue85=((r2).xyzw)+((r2).xyzw);r1.xyzw=nativeValue85.xyzw;
vec4 nativeValue86=fma((v0).xxyz,(C_cb1[5]).wwww,(C_cb1[5]).xxyz);r0.xzw=nativeValue86.xzw;
vec4 nativeValue87=vec4(dot(((C_cb1[0]).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r3.w=nativeValue87.w;
vec4 nativeValue88=sqrt((r3).wwww);r3.w=nativeValue88.w;
vec4 nativeValue89=vec4(dot(((C_cb1[1]).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r4.x=nativeValue89.x;
vec4 nativeValue90=vec4(dot(((C_cb1[2]).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r4.y=nativeValue90.y;
vec4 nativeValue91=sqrt((r4).xyxx);r4.xy=nativeValue91.xy;
vec4 nativeValue92=((r0).xxxx)*((r3).wwww);r5.x=nativeValue92.x;
vec4 nativeValue93=((r0).zzwz)*((r4).xxyx);r5.yz=nativeValue93.yz;
vec4 nativeValue94=((r2).yyzx)*((r5).xxyz);r0.xzw=nativeValue94.xzw;
vec4 nativeValue95=fma((r2).xxyz,(r5).yyzx,-((r0).xxzw));r0.xzw=nativeValue95.xzw;
vec4 nativeValue96=fma((r2).wwww,(r5).zzxy,(r0).xxzw);r0.xzw=nativeValue96.xzw;
vec4 nativeValue97=fma(-((r1).zxyz),(r0).wxzw,(r5).xyzx);r5.xyz=nativeValue97.xyz;
vec4 nativeValue98=fma((r1).yyzx,(r0).xxzw,(r5).xxyz);r0.xzw=nativeValue98.xzw;
vec4 nativeValue99=fma(-((r1).zzxy),(r3).yyzx,(r0).xxzw);r0.xzw=nativeValue99.xzw;
vec4 nativeValue100=fma((r1).yyzx,(r3).zzxy,(r0).xxzw);r0.xzw=nativeValue100.xzw;
vec4 nativeValue101=fma((r1).wwww,(r3).xxyz,(r0).xxzw);r0.xzw=nativeValue101.xzw;
vec4 nativeValue102=fma(-((r0).yyyy),(r1).xyzx,(r0).xzwx);r0.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r0).xyzx)+((C_cb12[15]).xyzx);r0.xyz=nativeValue103.xyz;
vec4 nativeValue104=((r0).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((C_cb12[0]).xyzw,(r0).xxxx,(r5).xyzw);r5.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=fma((C_cb12[2]).xyzw,(r0).zzzz,(r5).xyzw);r5.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=((r5).xyzw)+((C_cb12[14]).xyzw);r5.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r0.w=nativeValue108.w;
vec4 nativeValue109=inversesqrt((r0).wwww);r0.w=nativeValue109.w;
vec4 nativeValue110=((r0).wwww)*((v1).xyzx);r3.xyz=nativeValue110.xyz;
vec4 nativeValue111=((r4).xxxx)*((r4).yyyy);r0.w=nativeValue111.w;
vec4 nativeValue112=((r3).wwww)*((r4).yyyy);r1.w=nativeValue112.w;
vec4 nativeValue113=((r3).wwww)*((r4).xxxx);r3.w=nativeValue113.w;
vec4 nativeValue114=((r3).xxxx)*((r0).wwww);r4.x=nativeValue114.x;
vec4 nativeValue115=((r3).yyyy)*((r1).wwww);r4.y=nativeValue115.y;
vec4 nativeValue116=((r3).zzzz)*((r3).wwww);r4.z=nativeValue116.z;
vec4 nativeValue117=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.w=nativeValue117.w;
vec4 nativeValue118=inversesqrt((r0).wwww);r0.w=nativeValue118.w;
vec4 nativeValue119=((r0).wwww)*((r4).xyzx);r3.xyz=nativeValue119.xyz;
vec4 nativeValue120=((r2).yzxy)*((r3).xyzx);r4.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r2).xyzx,(r3).yzxy,-((r4).xyzx));r4.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma((r2).wwww,(r3).zxyz,(r4).xyzx);r4.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma(-((r1).zxyz),(r4).zxyz,(r3).xyzx);r3.xyz=nativeValue123.xyz;
vec4 nativeValue124=fma((r1).yzxy,(r4).xyzx,(r3).xyzx);r3.xyz=nativeValue124.xyz;
vec4 nativeValue125=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r0.w=nativeValue125.w;
vec4 nativeValue126=inversesqrt((r0).wwww);r0.w=nativeValue126.w;
vec4 nativeValue127=((r0).wwww)*((v2).xyzz);r4.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=((r2).yzxx)*((r4).xyww);r6.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=fma((r2).xyzz,(r4).ywxx,-((r6).xyzw));r6.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma((r2).wwww,(r4).wxyy,(r6).xyzw);r2.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma(-((r1).zxyy),(r2).wxyy,(r4).xyzw);r4.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=fma((r1).yzxx,(r2).xyzw,(r4).xyzw);r1.xyzw=nativeValue132.xyzw;
vec4 nativeValue133=((r1).ywxy)*((r3).zxyz);r2.xyz=nativeValue133.xyz;
vec4 nativeValue134=fma((r3).yzxy,(r1).wxyw,-((r2).xyzx));r2.xyz=nativeValue134.xyz;
vec4 nativeValue135=((r2).xyzx)*((v2).wwww);o2.xyz=nativeValue135.xyz;
vec4 nativeValue136=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue136.xyzw;
vec4 nativeValue137=((r0).xyzx)+((C_cb12[7]).xyzx);r0.xyz=nativeValue137.xyz;
vec4 nativeValue138=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.w=nativeValue138.w;
vec4 nativeValue139=inversesqrt((r0).wwww);r0.w=nativeValue139.w;
vec4 nativeValue140=((r0).wwww)*((r3).xyzx);r2.xyz=nativeValue140.xyz;
vec4 nativeValue141=((r2).xyzx)*((C_cb0[1]).xxxx);r4.xyz=nativeValue141.xyz;
vec4 nativeValue142=fma((r2).xyzx,(C_cb0[1]).xxxx,(r0).xyzx);o4.xyz=nativeValue142.xyz;
vec4 nativeValue143=((r4).yyyy)*((C_cb12[1]).xyzw);r0.xyzw=nativeValue143.xyzw;
vec4 nativeValue144=fma((C_cb12[0]).xyzw,(r4).xxxx,(r0).xyzw);r0.xyzw=nativeValue144.xyzw;
vec4 nativeValue145=fma((C_cb12[2]).xyzw,(r4).zzzz,(r0).xyzw);r0.xyzw=nativeValue145.xyzw;
vec4 nativeValue146=((r0).xyzw)+((r5).xyzw);o6.xyzw=nativeValue146.xyzw;
vec4 nativeValue147=(r3).xyzx;o0.xyz=nativeValue147.xyz;
vec4 nativeValue148=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue148.w;
vec4 nativeValue149=(r1).xyzw;o1.xyzw=nativeValue149.xyzw;
vec4 nativeValue150=(v0).xyzx;o5.xyz=nativeValue150.xyz;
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
