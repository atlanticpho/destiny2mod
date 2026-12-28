#version 430
uniform vec4 C_cb0[127];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v5).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v5).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000005u,0x00000005u,0x00000005u,0x00000005u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[39]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40400000u,0x40800000u,0x00000000u)));r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r2).xyzx));r2.xyz=nativeValue13.xyz;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r2).zzzz)).zwxy;r1.zw=nativeValue16.zw;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue20.y;
vec4 nativeValue21=((r3).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=fma((C_cb1[0]).xyzx,(r3).xxxx,(r2).xyzx);r2.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[2]).xyzx,(r3).zzzz,(r2).xyzx);r2.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r2).xyzx)+((C_cb1[3]).xyzx);r2.xyz=nativeValue24.xyz;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[115]).xxxx))*0xffffffffu);r0.w=nativeValue25.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue26.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[39]).xxxx);r0.w=nativeValue27.w;
vec4 nativeValue28=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue28.w;
vec4 nativeValue29=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue29.xyz;
}else{
vec4 nativeValue30=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[115]).xxxx);r0.w=nativeValue30.w;
vec4 nativeValue31=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue32.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).xxxx,(C_cb0[40]).xxxx,(C_cb0[39]).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue37.x;
vec4 nativeValue38=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,(C_cb0[40]).xxxx,(C_cb0[39]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue45.xyz;
}
}
}else{
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue46.xyz;
}
vec4 nativeValue47=((r5).yyyy)*((C_cb1[1]).zxzy);r0.xyw=nativeValue47.xyw;
vec4 nativeValue48=fma((C_cb1[0]).zxzy,(r5).xxxx,(r0).xyxw);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb1[2]).zxzy,(r5).zzzz,(r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=((r0).xyxw)+((C_cb1[3]).zxzy);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=(-((r2).zxzy))+((r0).xyxw);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.w=nativeValue52.w;
vec4 nativeValue53=sqrt((r2).wwww);r2.w=nativeValue53.w;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r2).wwww))*0xffffffffu);r2.w=nativeValue54.w;
vec4 nativeValue55=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.xyw=nativeValue55.xyw;
vec4 nativeValue56=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.w=nativeValue56.w;
vec4 nativeValue57=inversesqrt((r2).wwww);r2.w=nativeValue57.w;
vec4 nativeValue58=((r0).ywxy)*((r2).wwww);r3.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r2).xyzx))+((C_cb12[7]).xyzx);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r0).xywx)*((r5).yzxy);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r0).wxwy,(r5).zxzy,-((r6).xyxz));r0.xyw=nativeValue61.xyw;
vec4 nativeValue62=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.w=nativeValue62.w;
vec4 nativeValue63=inversesqrt((r2).wwww);r2.w=nativeValue63.w;
vec4 nativeValue64=((r0).xyxw)*((r2).wwww);r0.xyw=nativeValue64.xyw;
vec4 nativeValue65=((r4).zzzz)*((r0).xyxw);r0.xyw=nativeValue65.xyw;
vec4 nativeValue66=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r2.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r2).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.w=nativeValue67.w;
vec4 nativeValue68=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r2).wwww),uvec4(0u)));r0.xyw=nativeValue68.xyw;
vec4 nativeValue69=((r0).xyxw)+((r2).xyxz);r0.xyw=nativeValue69.xyw;
vec4 nativeValue70=vec4(dot(((r3).xyzx).xyz,((r5).xyzx).xyz));r2.x=nativeValue70.x;
vec4 nativeValue71=fma(-((r2).xxxx),(r3).xyzx,(r5).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r2.w=nativeValue72.w;
vec4 nativeValue73=inversesqrt((r2).wwww);r2.w=nativeValue73.w;
vec4 nativeValue74=((r2).wwww)*((r2).xyzx);o1.xyz=nativeValue74.xyz;
vec4 nativeValue75=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;r1.y=nativeValue75.y;
vec4 nativeValue76=((r1).xyxx)*(uintBitsToFloat(uvec4(0x3ed9999au,0x3f800000u,0x00000000u,0x00000000u)));o0.xy=nativeValue76.xy;
vec4 nativeValue77=((r0).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[0]).xyzw,(r0).xxxx,(r2).xyzw);r2.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb12[2]).xyzw,(r0).wwww,(r2).xyzw);r2.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.z=nativeValue81.z;
vec4 nativeValue82=sqrt((r0).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=((r4).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r1.y=nativeValue83.y;
vec4 nativeValue84=fract((r1).yyyy);r1.y=nativeValue84.y;
vec4 nativeValue85=((r1).yyyy)*((C_cb0[99]).xxxx);r3.x=nativeValue85.x;
vec4 nativeValue86=fma(-((r3).xxxx),(C_cb0[109]).xxxx,(C_cb0[109]).yyyy);r3.x=nativeValue86.x;
vec4 nativeValue87=sourceSat(fma((r0).zzzz,(C_cb0[109]).xxxx,(r3).xxxx));r0.z=nativeValue87.z;
vec4 nativeValue88=(-((r1).yyyy))+((C_cb0[105]).xxxx);r1.y=nativeValue88.y;
vec4 nativeValue89=((r1).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.y=nativeValue89.y;
vec4 nativeValue90=sourceSat(((r1).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r1.y=nativeValue90.y;
vec4 nativeValue91=((r0).zzzz)*((r1).yyyy);r0.z=nativeValue91.z;
vec4 nativeValue92=((r0).zzzz)*((C_cb0[11]).yyyy);r0.z=nativeValue92.z;
vec4 nativeValue93=((r0).zzzz)*((C_cb0[126]).xxxx);r0.z=nativeValue93.z;
vec4 nativeValue94=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r1.y=nativeValue94.y;
vec4 nativeValue95=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));o0.z=nativeValue95.z;
vec4 nativeValue96=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue96.xyz;
vec4 nativeValue97=(r2).wwww;o0.w=nativeValue97.w;
vec4 nativeValue98=(r1).xxxx;o3.x=nativeValue98.x;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.y=nativeValue99.y;
vec4 nativeValue100=(r4).yyyz;o3.zw=nativeValue100.zw;
vec4 nativeValue101=(r2).xyzw;o5.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=(r4).wwww;o4.x=nativeValue102.x;
vec4 nativeValue103=(r1).zzwz;o4.yz=nativeValue103.yz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyz=o4.xyz;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
