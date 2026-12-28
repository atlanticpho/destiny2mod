#version 430
uniform vec4 C_cb0[3];
uniform vec4 C_cb12[16];
uniform vec4 C_cb1[24];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue24=uintBitsToFloat((floatBitsToUint((r1).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r2.y=nativeValue24.y;
vec4 nativeValue25=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001fu,0x0000001fu,0x0000001fu,0x0000001fu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u))),floatBitsToUint((r1).xxxx),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.x=nativeValue25.x;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue26=uintBitsToFloat((floatBitsToUint((r1).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r1.w=nativeValue26.w;
vec4 nativeValue27=uintBitsToFloat((floatBitsToUint((r1).wwww))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000700u,0x00000700u,0x00000700u,0x00000700u)))));r1.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat((floatBitsToUint((r1).wwww))|(floatBitsToUint((r3).yyyy)));r1.w=nativeValue28.w;
vec4 nativeValue29=vec4(floatBitsToUint((r3).zzzw));r2.zw=nativeValue29.zw;
vec4 nativeValue30=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)));r2.z=nativeValue30.z;
vec4 nativeValue31=(C_cb1[int(floatBitsToInt(r2).y)+8]).wwww;r3.x=nativeValue31.x;
vec4 nativeValue32=(C_cb1[int(floatBitsToInt(r1).x)+8]).wwww;r3.y=nativeValue32.y;
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r1).wwww))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r3.z=nativeValue33.z;
vec4 nativeValue34=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x0000001fu,0x0000001fu,0x0000001fu,0x0000001fu))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u))),floatBitsToUint((r1).wwww),floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.w=nativeValue34.w;
vec4 nativeValue35=vec4(dot(((C_cb1[int(floatBitsToInt(r3).z)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzw).xyzw));r3.w=nativeValue35.w;
vec4 nativeValue36=uintBitsToFloat(uvec4(greaterThanEqual((r3).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r3.w=nativeValue36.w;
vec4 nativeValue37=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r3).wwww),uvec4(0u)));r3.w=nativeValue37.w;
vec4 nativeValue38=((r2).wwww)*((r3).wwww);r2.w=nativeValue38.w;
vec4 nativeValue39=((r2).wwww)*((C_cb1[int(floatBitsToInt(r3).z)+8]).xyzx);r4.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r2).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).xyzx);r5.xyz=nativeValue40.xyz;
vec4 nativeValue41=((r2).wwww)*((C_cb1[int(floatBitsToInt(r3).z)+8]).wwww);r6.x=nativeValue41.x;
vec4 nativeValue42=((r2).wwww)*((C_cb1[int(floatBitsToInt(r1).w)+8]).wwww);r6.y=nativeValue42.y;
vec4 nativeValue43=fma((r2).zzzz,(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzx,(r4).xyzx);r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r2).zzzz,(C_cb1[int(floatBitsToInt(r1).x)+8]).xyzx,(r5).xyzx);r5.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((r2).zzzz,(r3).yyyx,(r6).yyyx);r2.zw=nativeValue45.zw;
if(floatBitsToUint((r2).xxxx).x!=0u){
vec4 nativeValue46=uintBitsToFloat((floatBitsToUint((r1).zzzz))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r1.z=nativeValue46.z;
vec4 nativeValue47=uintBitsToFloat(sourceLoad_t1(floatBitsToUint((r1).zzzz)).xyzw);r3.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=intBitsToFloat((floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).yyyy))))>>(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000004u,0x00000000u)))&uvec4(31u)));r1.yz=nativeValue48.yz;
vec4 nativeValue49=uintBitsToFloat((floatBitsToUint((r1).yyzy))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000700u,0x00000700u,0x00000000u)))));r1.yz=nativeValue49.yz;
vec4 nativeValue50=uintBitsToFloat((floatBitsToUint((r1).yyzy))|(floatBitsToUint((r3).xxyx)));r1.yz=nativeValue50.yz;
vec4 nativeValue51=uintBitsToFloat((floatBitsToUint((r1).yzyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000000u,0x00000000u)))&uvec4(31u)));r3.xy=nativeValue51.xy;
vec4 nativeValue52=uintBitsToFloat(sourceBfi(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x0000001fu,0x0000001fu,0x00000000u))),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000001u,0x00000000u))),floatBitsToUint((r1).yyzy),floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000001u,0x00000001u,0x00000000u)))));r1.yz=nativeValue52.yz;
vec4 nativeValue53=vec4(dot(((C_cb1[int(floatBitsToInt(r3).x)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzw).xyzw));r1.w=nativeValue53.w;
vec4 nativeValue54=vec4(floatBitsToUint((r3).zzzw));r3.zw=nativeValue54.zw;
vec4 nativeValue55=uintBitsToFloat(uvec4(greaterThanEqual((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r1.w=nativeValue55.w;
vec4 nativeValue56=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.w=nativeValue56.w;
vec4 nativeValue57=((r1).wwww)*((r3).zzzz);r1.w=nativeValue57.w;
vec4 nativeValue58=((r1).wwww)*((C_cb1[int(floatBitsToInt(r3).x)+8]).wwww);r6.x=nativeValue58.x;
vec4 nativeValue59=((r1).wwww)*((C_cb1[int(floatBitsToInt(r1).y)+8]).wwww);r6.y=nativeValue59.y;
vec4 nativeValue60=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r3).x)+8]).xyzx,(r4).xyzx);r7.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r1).wwww,(C_cb1[int(floatBitsToInt(r1).y)+8]).xyzx,(r5).xyzx);r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).wwwz)+((r6).xxxy);r1.yw=nativeValue62.yw;
vec4 nativeValue63=vec4(dot(((C_cb1[int(floatBitsToInt(r3).y)+8]).xyzw).xyzw,((C_cb1[int(floatBitsToInt(r2).y)+8]).xyzw).xyzw));r2.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(uvec4(greaterThanEqual((r2).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r2.x=nativeValue64.x;
vec4 nativeValue65=mix(uintBitsToFloat(uvec4(0xbb808081u,0xbb808081u,0xbb808081u,0xbb808081u)),uintBitsToFloat(uvec4(0x3b808081u,0x3b808081u,0x3b808081u,0x3b808081u)),notEqual(floatBitsToUint((r2).xxxx),uvec4(0u)));r2.x=nativeValue65.x;
vec4 nativeValue66=((r2).xxxx)*((r3).wwww);r2.x=nativeValue66.x;
vec4 nativeValue67=((r2).xxxx)*((C_cb1[int(floatBitsToInt(r3).y)+8]).wwww);r6.x=nativeValue67.x;
vec4 nativeValue68=((r2).xxxx)*((C_cb1[int(floatBitsToInt(r1).z)+8]).wwww);r6.y=nativeValue68.y;
vec4 nativeValue69=fma((r2).xxxx,(C_cb1[int(floatBitsToInt(r3).y)+8]).xyzx,(r7).xyzx);r4.xyz=nativeValue69.xyz;
vec4 nativeValue70=fma((r2).xxxx,(C_cb1[int(floatBitsToInt(r1).z)+8]).xyzx,(r8).xyzx);r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r1).wwwy)+((r6).yyyx);r2.zw=nativeValue71.zw;
vec4 nativeValue72=(r2).wwww;r4.w=nativeValue72.w;
}else{
vec4 nativeValue73=(r2).wwww;r4.w=nativeValue73.w;
}
vec4 nativeValue74=vec4(dot(((r4).xyzw).xyzw,((r4).xyzw).xyzw));r1.y=nativeValue74.y;
vec4 nativeValue75=sqrt((r1).yyyy);r1.y=nativeValue75.y;
vec4 nativeValue76=((r4).xyzx)/((r1).yyyy);r3.xyz=nativeValue76.xyz;
vec4 nativeValue77=((r5).xyzx)/((r1).yyyy);r4.xyz=nativeValue77.xyz;
vec4 nativeValue78=(r4).wwww;r2.w=nativeValue78.w;
vec4 nativeValue79=((r2).zzwz)/((r1).yyyy);r1.yz=nativeValue79.yz;
vec4 nativeValue80=(r1).zzzz;r3.w=nativeValue80.w;
}else{
vec4 nativeValue81=(C_cb1[int(floatBitsToInt(r1).x)+8]).xyzx;r4.xyz=nativeValue81.xyz;
vec4 nativeValue82=(C_cb1[int(floatBitsToInt(r2).y)+8]).xyzw;r3.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=(C_cb1[int(floatBitsToInt(r1).x)+8]).wwww;r1.y=nativeValue83.y;
}
vec4 nativeValue84=((r3).xyzw)+((r3).xyzw);r2.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=fma((v0).xxyz,(C_cb1[5]).wwww,(C_cb1[5]).xxyz);r1.xzw=nativeValue85.xzw;
vec4 nativeValue86=vec4(dot(((C_cb1[0]).xyzx).xyz,((C_cb1[0]).xyzx).xyz));r4.w=nativeValue86.w;
vec4 nativeValue87=sqrt((r4).wwww);r4.w=nativeValue87.w;
vec4 nativeValue88=vec4(dot(((C_cb1[1]).xyzx).xyz,((C_cb1[1]).xyzx).xyz));r5.x=nativeValue88.x;
vec4 nativeValue89=vec4(dot(((C_cb1[2]).xyzx).xyz,((C_cb1[2]).xyzx).xyz));r5.y=nativeValue89.y;
vec4 nativeValue90=sqrt((r5).xyxx);r5.xy=nativeValue90.xy;
vec4 nativeValue91=((r1).xxxx)*((r4).wwww);r6.x=nativeValue91.x;
vec4 nativeValue92=((r1).zzwz)*((r5).xxyx);r6.yz=nativeValue92.yz;
vec4 nativeValue93=((r3).yyzx)*((r6).xxyz);r1.xzw=nativeValue93.xzw;
vec4 nativeValue94=fma((r3).xxyz,(r6).yyzx,-((r1).xxzw));r1.xzw=nativeValue94.xzw;
vec4 nativeValue95=fma((r3).wwww,(r6).zzxy,(r1).xxzw);r1.xzw=nativeValue95.xzw;
vec4 nativeValue96=fma(-((r2).zxyz),(r1).wxzw,(r6).xyzx);r6.xyz=nativeValue96.xyz;
vec4 nativeValue97=fma((r2).yyzx,(r1).xxzw,(r6).xxyz);r1.xzw=nativeValue97.xzw;
vec4 nativeValue98=fma(-((r2).zzxy),(r4).yyzx,(r1).xxzw);r1.xzw=nativeValue98.xzw;
vec4 nativeValue99=fma((r2).yyzx,(r4).zzxy,(r1).xxzw);r1.xzw=nativeValue99.xzw;
vec4 nativeValue100=fma((r2).wwww,(r4).xxyz,(r1).xxzw);r1.xzw=nativeValue100.xzw;
vec4 nativeValue101=fma(-((r1).yyyy),(r2).xyzx,(r1).xzwx);r1.xyz=nativeValue101.xyz;
vec4 nativeValue102=((r1).xyzx)+((C_cb12[15]).xyzx);r1.xyz=nativeValue102.xyz;
vec4 nativeValue103=((r1).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue103.xyzw;
vec4 nativeValue104=fma((C_cb12[0]).xyzw,(r1).xxxx,(r6).xyzw);r6.xyzw=nativeValue104.xyzw;
vec4 nativeValue105=fma((C_cb12[2]).xyzw,(r1).zzzz,(r6).xyzw);r6.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=((r6).xyzw)+((C_cb12[14]).xyzw);r0.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=vec4(dot(((v1).xyzx).xyz,((v1).xyzx).xyz));r1.w=nativeValue107.w;
vec4 nativeValue108=inversesqrt((r1).wwww);r1.w=nativeValue108.w;
vec4 nativeValue109=((r1).wwww)*((v1).xyzx);r4.xyz=nativeValue109.xyz;
vec4 nativeValue110=((r5).xxxx)*((r5).yyyy);r1.w=nativeValue110.w;
vec4 nativeValue111=((r4).wwww)*((r5).yyyy);r2.w=nativeValue111.w;
vec4 nativeValue112=((r4).wwww)*((r5).xxxx);r4.w=nativeValue112.w;
vec4 nativeValue113=((r4).xxxx)*((r1).wwww);r5.x=nativeValue113.x;
vec4 nativeValue114=((r4).yyyy)*((r2).wwww);r5.y=nativeValue114.y;
vec4 nativeValue115=((r4).zzzz)*((r4).wwww);r5.z=nativeValue115.z;
vec4 nativeValue116=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r1.w=nativeValue116.w;
vec4 nativeValue117=inversesqrt((r1).wwww);r1.w=nativeValue117.w;
vec4 nativeValue118=((r1).wwww)*((r5).xyzx);r4.xyz=nativeValue118.xyz;
vec4 nativeValue119=((r3).yzxy)*((r4).xyzx);r5.xyz=nativeValue119.xyz;
vec4 nativeValue120=fma((r3).xyzx,(r4).yzxy,-((r5).xyzx));r5.xyz=nativeValue120.xyz;
vec4 nativeValue121=fma((r3).wwww,(r4).zxyz,(r5).xyzx);r5.xyz=nativeValue121.xyz;
vec4 nativeValue122=fma(-((r2).zxyz),(r5).zxyz,(r4).xyzx);r4.xyz=nativeValue122.xyz;
vec4 nativeValue123=fma((r2).yzxy,(r5).xyzx,(r4).xyzx);r4.xyz=nativeValue123.xyz;
vec4 nativeValue124=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.w=nativeValue124.w;
vec4 nativeValue125=inversesqrt((r1).wwww);r1.w=nativeValue125.w;
vec4 nativeValue126=((r1).wwww)*((v2).xyzz);r5.xyzw=nativeValue126.xyzw;
vec4 nativeValue127=((r3).yzxx)*((r5).xyww);r6.xyzw=nativeValue127.xyzw;
vec4 nativeValue128=fma((r3).xyzz,(r5).ywxx,-((r6).xyzw));r6.xyzw=nativeValue128.xyzw;
vec4 nativeValue129=fma((r3).wwww,(r5).wxyy,(r6).xyzw);r3.xyzw=nativeValue129.xyzw;
vec4 nativeValue130=fma(-((r2).zxyy),(r3).wxyy,(r5).xyzw);r5.xyzw=nativeValue130.xyzw;
vec4 nativeValue131=fma((r2).yzxx,(r3).xyzw,(r5).xyzw);r2.xyzw=nativeValue131.xyzw;
vec4 nativeValue132=((r2).ywxy)*((r4).zxyz);r3.xyz=nativeValue132.xyz;
vec4 nativeValue133=fma((r4).yzxy,(r2).wxyw,-((r3).xyzx));r3.xyz=nativeValue133.xyz;
vec4 nativeValue134=((r3).xyzx)*((v2).wwww);o2.xyz=nativeValue134.xyz;
vec4 nativeValue135=fma((v3).xyxy,(C_cb1[6]).xyxy,(C_cb1[6]).zwzw);o3.xyzw=nativeValue135.xyzw;
vec4 nativeValue136=((r1).xyzx)+((C_cb12[7]).xyzx);o4.xyz=nativeValue136.xyz;
vec4 nativeValue137=(r4).xyzx;o0.xyz=nativeValue137.xyz;
vec4 nativeValue138=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));o0.w=nativeValue138.w;
vec4 nativeValue139=(r2).xyzw;o1.xyzw=nativeValue139.xyzw;
}
vec4 nativeValue140=sourceLoad_t2(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))).xyzw;r1.xyzw=nativeValue140.xyzw;
vec4 nativeValue141=((r0).xyxx)/((r0).wwww);r2.xy=nativeValue141.xy;
vec4 nativeValue142=fma((r1).xyxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x00000000u,0x00000000u)),(r1).zwzz);r1.xy=nativeValue142.xy;
vec4 nativeValue143=fma((r2).xxxx,(r1).zzzz,(r1).xxxx);r1.x=nativeValue143.x;
vec4 nativeValue144=((r1).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r3.x=nativeValue144.x;
vec4 nativeValue145=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.x=nativeValue145.x;
vec4 nativeValue146=fma((r2).yyyy,(r1).wwww,-((r1).xxxx));r3.y=nativeValue146.y;
vec4 nativeValue147=((r0).wwww)*((r3).xyxx);r0.xy=nativeValue147.xy;
vec4 nativeValue148=(r0).xyzw;o5.xyzw=nativeValue148.xyzw;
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
