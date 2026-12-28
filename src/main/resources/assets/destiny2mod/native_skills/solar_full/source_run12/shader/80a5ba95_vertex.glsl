#version 430
uniform vec4 C_cb0[137];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 x0[4];
vec4 nativeValue0=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v6).xxxx))));r0.x=nativeValue0.x;
vec4 nativeValue1=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue1.x;
vec4 nativeValue2=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue2.x;
vec4 nativeValue3=roundEven((r0).xxxx);r0.x=nativeValue3.x;
vec4 nativeValue4=intBitsToFloat(sourceFtoi((r0).xxxx));r0.y=nativeValue4.y;
vec4 nativeValue5=uintBitsToFloat((floatBitsToUint((r0).yyyy))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))&uvec4(31u)));r0.z=nativeValue5.z;
vec4 nativeValue6=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((v6).xxxx)));r0.z=nativeValue6.z;
vec4 nativeValue7=uintBitsToFloat(floatBitsToUint((r0).yyyy)*floatBitsToUint(uintBitsToFloat(uvec4(0x00000006u,0x00000006u,0x00000006u,0x00000006u))));r0.w=nativeValue7.w;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).wwww))));r0.w=nativeValue8.w;
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40800000u,0x40a00000u,0x40400000u)));r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r2).xyzw));r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r2).zzzz)).zxyw;r1.yz=nativeValue16.yz;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue21.y;
vec4 nativeValue22=((r3).yyyy)*((C_cb1[1]).xyzx);r5.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[0]).xyzx,(r3).xxxx,(r5).xyzx);r5.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb1[2]).xyzx,(r3).zzzz,(r5).xyzx);r5.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[112]).xxxx))*0xffffffffu);r0.w=nativeValue26.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue27.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r6.xyz=nativeValue30.xyz;
}else{
vec4 nativeValue31=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[112]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue33.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue34.x;
vec4 nativeValue35=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue38.x;
vec4 nativeValue39=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue40.xyz;
}else{
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue41.x;
vec4 nativeValue42=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue45.x;
vec4 nativeValue46=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue46.xyz;
}
}
}else{
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue47.xyz;
}
vec4 nativeValue48=((r6).yyyy)*((C_cb1[1]).zxzy);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb1[0]).zxzy,(r6).xxxx,(r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((C_cb1[2]).zxzy,(r6).zzzz,(r0).xyxw);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xyxw)+((C_cb1[3]).zxzy);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=(-((r5).zxzy))+((r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue53.w;
vec4 nativeValue54=sqrt((r1).wwww);r1.w=nativeValue54.w;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue55.w;
vec4 nativeValue56=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyw=nativeValue56.xyw;
vec4 nativeValue57=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue57.w;
vec4 nativeValue58=inversesqrt((r1).wwww);r1.w=nativeValue58.w;
vec4 nativeValue59=((r0).ywxy)*((r1).wwww);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=(-((r5).xyzx))+((C_cb12[7]).xyzx);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).xywx)*((r6).yzxy);r7.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r0).wxwy,(r6).zxzy,-((r7).xyxz));r0.xyw=nativeValue62.xyw;
vec4 nativeValue63=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r1.w=nativeValue63.w;
vec4 nativeValue64=inversesqrt((r1).wwww);r1.w=nativeValue64.w;
vec4 nativeValue65=((r0).xyxw)*((r1).wwww);r0.xyw=nativeValue65.xyw;
vec4 nativeValue66=((r4).zzzz)*((r0).xyxw);r0.xyw=nativeValue66.xyw;
vec4 nativeValue67=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r1.w=nativeValue67.w;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r1.w=nativeValue68.w;
vec4 nativeValue69=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r0.xyw=nativeValue69.xyw;
vec4 nativeValue70=((r0).xyxw)+((r5).xyxz);r0.xyw=nativeValue70.xyw;
vec4 nativeValue71=vec4(dot(((r3).xyzx).xyz,((r6).xyzx).xyz));r1.w=nativeValue71.w;
vec4 nativeValue72=fma(-((r1).wwww),(r3).xyzx,(r6).xyzx);r3.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.w=nativeValue73.w;
vec4 nativeValue74=inversesqrt((r1).wwww);r1.w=nativeValue74.w;
vec4 nativeValue75=((r1).wwww)*((r3).xyzx);o1.xyz=nativeValue75.xyz;
vec4 nativeValue76=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue76.y;
vec4 nativeValue77=((r0).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[0]).xyzw,(r0).xxxx,(r5).xyzw);r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=fma((C_cb12[2]).xyzw,(r0).wwww,(r5).xyzw);r5.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue80.xyzw;
vec4 nativeValue81=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue81.z;
vec4 nativeValue82=sqrt((r0).zzzz);r0.z=nativeValue82.z;
vec4 nativeValue83=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r1.w=nativeValue83.w;
vec4 nativeValue84=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue84.z;
vec4 nativeValue85=sourceSat(sourceMin((r0).zzzz,(r1).wwww));r0.z=nativeValue85.z;
vec4 nativeValue86=((r0).zzzz)*((C_cb0[136]).xxxx);r0.z=nativeValue86.z;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r1.w=nativeValue87.w;
vec4 nativeValue88=mix((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));o0.z=nativeValue88.z;
vec4 nativeValue89=(-((r0).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue89.xyz;
vec4 nativeValue90=(r5).wwww;o0.w=nativeValue90.w;
vec4 nativeValue91=(r1).xxxx;o0.x=nativeValue91.x;
vec4 nativeValue92=(r2).xyzx;o3.xyz=nativeValue92.xyz;
vec4 nativeValue93=(r1).xxxx;o3.w=nativeValue93.w;
vec4 nativeValue94=(r4).xyxz;o4.xyw=nativeValue94.xyw;
vec4 nativeValue95=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.z=nativeValue95.z;
vec4 nativeValue96=(r5).xyzw;o6.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=(r4).wwww;o5.x=nativeValue97.x;
vec4 nativeValue98=(r1).yyzy;o5.yz=nativeValue98.yz;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v6.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyz=o5.xyz;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
