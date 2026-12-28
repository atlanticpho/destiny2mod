#version 430
uniform vec4 C_cb0[129];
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
vec4 nativeValue9=((r0).wwww)+((C_cb0[37]).xxxx);r0.w=nativeValue9.w;
vec4 nativeValue10=uintBitsToFloat(sourceFtou((r0).wwww));r1.x=nativeValue10.x;
vec4 nativeValue11=sourceLoad_t2(floatBitsToUint((r1).xxxx)).wxyz;r1.x=nativeValue11.x;
vec4 nativeValue12=((r0).wwww)+(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x40400000u,0x40800000u)));r1.yzw=nativeValue12.yzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r1).yyzw));r1.yzw=nativeValue13.yzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r2.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).wwww)).yzwx;r0.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue20.y;
vec4 nativeValue21=((r2).yyyy)*((C_cb1[1]).xxyz);r1.yzw=nativeValue21.yzw;
vec4 nativeValue22=fma((C_cb1[0]).xxyz,(r2).xxxx,(r1).yyzw);r1.yzw=nativeValue22.yzw;
vec4 nativeValue23=fma((C_cb1[2]).xxyz,(r2).zzzz,(r1).yyzw);r1.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r1).yyzw)+((C_cb1[3]).xxyz);r1.yzw=nativeValue24.yzw;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[113]).xxxx))*0xffffffffu);r4.x=nativeValue25.x;
if(floatBitsToUint((r4).xxxx).x!=0u){
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r4.x=nativeValue26.x;
if(floatBitsToUint((r4).xxxx).x!=0u){
vec4 nativeValue27=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r4.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(sourceFtou((r4).xxxx));r4.x=nativeValue28.x;
vec4 nativeValue29=sourceLoad_t2(floatBitsToUint((r4).xxxx)).xyzw;r4.xyz=nativeValue29.xyz;
}else{
vec4 nativeValue30=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[113]).xxxx);r4.w=nativeValue30.w;
vec4 nativeValue31=((r0).xxxx)+(-((r4).wwww));r0.x=nativeValue31.x;
vec4 nativeValue32=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue32.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue33=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue33.x;
vec4 nativeValue34=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue34.x;
vec4 nativeValue35=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue35.x;
vec4 nativeValue36=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue36.x;
vec4 nativeValue37=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue37.x;
vec4 nativeValue38=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r2).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r5).xyzx));r4.xyz=nativeValue39.xyz;
}else{
vec4 nativeValue40=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue40.x;
vec4 nativeValue41=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue42.x;
vec4 nativeValue43=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue43.x;
vec4 nativeValue44=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r4.xyz=nativeValue45.xyz;
}
}
}else{
vec4 nativeValue46=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xyz=nativeValue46.xyz;
}
vec4 nativeValue47=((r4).yyyy)*((C_cb1[1]).zxyz);r2.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((C_cb1[0]).zxyz,(r4).xxxx,(r2).xyzx);r2.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((C_cb1[2]).zxyz,(r4).zzzz,(r2).xyzx);r2.xyz=nativeValue49.xyz;
vec4 nativeValue50=((r2).xyzx)+((C_cb1[3]).zxyz);r2.xyz=nativeValue50.xyz;
vec4 nativeValue51=(-((r1).wyzw))+((r2).xyzx);r2.xyz=nativeValue51.xyz;
vec4 nativeValue52=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue52.x;
vec4 nativeValue53=sqrt((r0).xxxx);r0.x=nativeValue53.x;
vec4 nativeValue54=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue54.x;
vec4 nativeValue55=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r2).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue56.x;
vec4 nativeValue57=inversesqrt((r0).xxxx);r0.x=nativeValue57.x;
vec4 nativeValue58=((r0).xxxx)*((r2).yzxy);r4.xyz=nativeValue58.xyz;
vec4 nativeValue59=(-((r1).yzwy))+((C_cb12[7]).xyzx);r5.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r2).xyzx)*((r5).yzxy);r6.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r2).zxyz,(r5).zxyz,-((r6).xyzx));r2.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue62.x;
vec4 nativeValue63=inversesqrt((r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)*((r2).xyzx);r2.xyz=nativeValue64.xyz;
vec4 nativeValue65=((r3).zzzz)*((r2).xyzx);r2.xyz=nativeValue65.xyz;
vec4 nativeValue66=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue66.x;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue67.x;
vec4 nativeValue68=mix((r2).xyzx,-((r2).xyzx),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=((r1).yyzw)+((r2).xxyz);r1.yzw=nativeValue69.yzw;
vec4 nativeValue70=vec4(dot(((r4).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue70.x;
vec4 nativeValue71=fma(-((r0).xxxx),(r4).xyzx,(r5).xyzx);r2.xyz=nativeValue71.xyz;
vec4 nativeValue72=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.x=nativeValue72.x;
vec4 nativeValue73=inversesqrt((r0).xxxx);r0.x=nativeValue73.x;
vec4 nativeValue74=((r0).xxxx)*((r2).xyzx);o1.xyz=nativeValue74.xyz;
vec4 nativeValue75=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue75.y;
vec4 nativeValue76=((r1).zzzz)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb12[0]).xyzw,(r1).yyyy,(r4).xyzw);r4.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=fma((C_cb12[2]).xyzw,(r1).wwww,(r4).xyzw);r4.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.x=nativeValue80.x;
vec4 nativeValue81=sqrt((r0).xxxx);r0.x=nativeValue81.x;
vec4 nativeValue82=((r3).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.y=nativeValue82.y;
vec4 nativeValue83=fract((r0).yyyy);r0.y=nativeValue83.y;
vec4 nativeValue84=((r0).yyyy)*((C_cb0[97]).xxxx);r0.z=nativeValue84.z;
vec4 nativeValue85=fma(-((r0).zzzz),(C_cb0[107]).xxxx,(C_cb0[107]).yyyy);r0.z=nativeValue85.z;
vec4 nativeValue86=sourceSat(fma((r0).xxxx,(C_cb0[107]).xxxx,(r0).zzzz));r0.x=nativeValue86.x;
vec4 nativeValue87=(-((r0).yyyy))+((C_cb0[103]).xxxx);r0.y=nativeValue87.y;
vec4 nativeValue88=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue88.y;
vec4 nativeValue89=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.y=nativeValue89.y;
vec4 nativeValue90=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue90.x;
vec4 nativeValue91=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue91.x;
vec4 nativeValue92=((r0).xxxx)*((C_cb0[128]).xxxx);r0.x=nativeValue92.x;
vec4 nativeValue93=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r2).wwww))*0xffffffffu);r0.y=nativeValue93.y;
vec4 nativeValue94=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue94.z;
vec4 nativeValue95=(-((r1).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue95.xyz;
vec4 nativeValue96=(r4).wwww;o0.w=nativeValue96.w;
vec4 nativeValue97=(r1).xxxx;o0.x=nativeValue97.x;
vec4 nativeValue98=(r1).xxxx;o3.x=nativeValue98.x;
vec4 nativeValue99=(r3).yyyz;o3.yw=nativeValue99.yw;
vec4 nativeValue100=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.z=nativeValue100.z;
vec4 nativeValue101=(r4).xyzw;o5.xyzw=nativeValue101.xyzw;
vec4 nativeValue102=(r3).wwww;o4.x=nativeValue102.x;
vec4 nativeValue103=(r0).wwww;o4.y=nativeValue103.y;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xy=o4.xy;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
