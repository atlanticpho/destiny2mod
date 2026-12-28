#version 430
uniform vec4 C_cb0[130];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[4];
uniform samplerBuffer C_t2_load;uniform vec4 C_t2_outOfBounds;
vec4 sourceLoad_t2(uvec4 address){if(address.x>=uint(textureSize(C_t2_load)))return C_t2_outOfBounds;return texelFetch(C_t2_load,int(address.x));}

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v8).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000001u,0x00000003u)))&uvec4(31u)));r0.zw=nativeValue5.zw;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v8).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue7.w;
vec4 nativeValue8=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40000000u,0x40800000u,0x40a00000u)));r1.xyzw=nativeValue9.xyzw;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r2.x=nativeValue11.x;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;o5.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue15.x;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;o3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=((r0).wwww)+(uintBitsToFloat(uvec4(0x40c00000u,0x40e00000u,0x00000000u,0x00000000u)));r1.xy=nativeValue17.xy;
vec4 nativeValue18=uintBitsToFloat(sourceFtou((r1).xyxx));r1.xy=nativeValue18.xy;
vec4 nativeValue19=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r5.xyzw=nativeValue19.xyzw;
vec4 nativeValue20=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r1.xy=nativeValue20.xy;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue21.y;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue24.y;
vec4 nativeValue25=((r3).yyyy)*((C_cb1[1]).xyzx);r6.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((C_cb1[0]).xyzx,(r3).xxxx,(r6).xyzx);r6.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[2]).xyzx,(r3).zzzz,(r6).xyzx);r6.xyz=nativeValue27.xyz;
vec4 nativeValue28=((r6).xyzx)+((C_cb1[3]).xyzx);r6.xyz=nativeValue28.xyz;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[117]).xxxx))*0xffffffffu);r0.w=nativeValue29.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue30=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue30.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue31=(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue32.w;
vec4 nativeValue33=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r7.xyz=nativeValue33.xyz;
}else{
vec4 nativeValue34=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[117]).xxxx);r0.w=nativeValue34.w;
vec4 nativeValue35=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue36.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r8.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r8).xyzx));r7.xyz=nativeValue43.xyz;
}else{
vec4 nativeValue44=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue44.x;
vec4 nativeValue45=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue45.x;
vec4 nativeValue46=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue46.x;
vec4 nativeValue47=((r0).xxxx)+(uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)));r0.x=nativeValue47.x;
vec4 nativeValue48=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue48.x;
vec4 nativeValue49=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue49.xyz;
}
}
}else{
vec4 nativeValue50=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r7.xyz=nativeValue50.xyz;
}
vec4 nativeValue51=((r7).yyyy)*((C_cb1[1]).zxzy);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=fma((C_cb1[0]).zxzy,(r7).xxxx,(r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=fma((C_cb1[2]).zxzy,(r7).zzzz,(r0).xyxw);r0.xyw=nativeValue53.xyw;
vec4 nativeValue54=((r0).xyxw)+((C_cb1[3]).zxzy);r0.xyw=nativeValue54.xyw;
vec4 nativeValue55=(-((r6).zxzy))+((r0).xyxw);r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue56.z;
vec4 nativeValue57=sqrt((r1).zzzz);r1.z=nativeValue57.z;
vec4 nativeValue58=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).zzzz))*0xffffffffu);r1.z=nativeValue58.z;
vec4 nativeValue59=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue59.xyw;
vec4 nativeValue60=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue60.z;
vec4 nativeValue61=inversesqrt((r1).zzzz);r1.z=nativeValue61.z;
vec4 nativeValue62=((r0).ywxy)*((r1).zzzz);r3.xyz=nativeValue62.xyz;
vec4 nativeValue63=(-((r6).xyzx))+((C_cb12[7]).xyzx);r7.xyz=nativeValue63.xyz;
vec4 nativeValue64=((r0).xywx)*((r7).yzxy);r8.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r0).wxwy,(r7).zxzy,-((r8).xyxz));r0.xyw=nativeValue65.xyw;
vec4 nativeValue66=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.z=nativeValue66.z;
vec4 nativeValue67=inversesqrt((r1).zzzz);r1.z=nativeValue67.z;
vec4 nativeValue68=((r0).xyxw)*((r1).zzzz);r0.xyw=nativeValue68.xyw;
vec4 nativeValue69=((r5).zzzz)*((r0).xyxw);r0.xyw=nativeValue69.xyw;
vec4 nativeValue70=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.z=nativeValue70.z;
vec4 nativeValue71=uintBitsToFloat(uvec4(lessThan((r1).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.z=nativeValue71.z;
vec4 nativeValue72=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r0.xyw=nativeValue72.xyw;
vec4 nativeValue73=((r0).xyxw)+((r6).xyxz);r0.xyw=nativeValue73.xyw;
vec4 nativeValue74=vec4(dot(((r3).xyzx).xyz,((r7).xyzx).xyz));r1.z=nativeValue74.z;
vec4 nativeValue75=fma(-((r1).zzzz),(r3).xyzx,(r7).xyzx);r3.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.z=nativeValue76.z;
vec4 nativeValue77=inversesqrt((r1).zzzz);r1.z=nativeValue77.z;
vec4 nativeValue78=((r1).zzzz)*((r3).xyzx);o1.xyz=nativeValue78.xyz;
vec4 nativeValue79=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r2.y=nativeValue79.y;
vec4 nativeValue80=((r2).xyxx)*(uintBitsToFloat(uvec4(0x3f4ccccdu,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue80.xy;
vec4 nativeValue81=((r0).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue81.xyzw;
vec4 nativeValue82=fma((C_cb12[0]).xyzw,(r0).xxxx,(r6).xyzw);r6.xyzw=nativeValue82.xyzw;
vec4 nativeValue83=fma((C_cb12[2]).xyzw,(r0).wwww,(r6).xyzw);r6.xyzw=nativeValue83.xyzw;
vec4 nativeValue84=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue84.xyzw;
vec4 nativeValue85=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue85.z;
vec4 nativeValue86=sqrt((r0).zzzz);r0.z=nativeValue86.z;
vec4 nativeValue87=((r4).wwww)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r1.z=nativeValue87.z;
vec4 nativeValue88=fract((r1).zzzz);r1.z=nativeValue88.z;
vec4 nativeValue89=fma(-((r1).zzzz),uintBitsToFloat(uvec4(0x41400000u,0x41400000u,0x41400000u,0x41400000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r1.w=nativeValue89.w;
vec4 nativeValue90=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r1).wwww);r1.w=nativeValue90.w;
vec4 nativeValue91=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue91.z;
vec4 nativeValue92=(-((r1).zzzz))+((C_cb0[103]).xxxx);r1.z=nativeValue92.z;
vec4 nativeValue93=((r1).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.z=nativeValue93.z;
vec4 nativeValue94=sourceSat(((r1).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r1.z=nativeValue94.z;
vec4 nativeValue95=sourceSat(sourceMin((r0).zzzz,(r1).wwww));r0.z=nativeValue95.z;
vec4 nativeValue96=((r1).zzzz)*((r0).zzzz);r0.z=nativeValue96.z;
vec4 nativeValue97=((r0).zzzz)*((C_cb0[9]).yyyy);r0.z=nativeValue97.z;
vec4 nativeValue98=((r0).zzzz)*((C_cb0[129]).xxxx);r0.z=nativeValue98.z;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r1.z=nativeValue99.z;
vec4 nativeValue100=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));o0.z=nativeValue100.z;
vec4 nativeValue101=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue101.xyz;
vec4 nativeValue102=(r6).wwww;o0.w=nativeValue102.w;
vec4 nativeValue103=(r4).xyzx;o4.xyz=nativeValue103.xyz;
vec4 nativeValue104=(r2).xxxx;o4.w=nativeValue104.w;
vec4 nativeValue105=(r5).xxyz;o6.xzw=nativeValue105.xzw;
vec4 nativeValue106=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.y=nativeValue106.y;
vec4 nativeValue107=(r6).xyzw;o8.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=(r5).wwww;o7.x=nativeValue108.x;
vec4 nativeValue109=(r1).xxyx;o7.yz=nativeValue109.yz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;v8.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3,o4,o5,o6,o7,o8);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyz=o7.xyz;gl_Position=vec4(o8.x,-o8.y,2.0*o8.z-o8.w,o8.w);}
