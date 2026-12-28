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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x3f800000u,0x40800000u,0x00000000u)));r1.xyz=nativeValue10.xyz;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzx));r1.xyz=nativeValue11.xyz;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xywz;r2.xyz=nativeValue12.xyz;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r0.w=nativeValue14.w;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r1.x=nativeValue16.x;
vec4 nativeValue17=((r3).yyyy)*((C_cb1[1]).xxyz);r1.yzw=nativeValue17.yzw;
vec4 nativeValue18=fma((C_cb1[0]).xxyz,(r3).xxxx,(r1).yyzw);r1.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((C_cb1[2]).xxyz,(r3).zzzz,(r1).yyzw);r1.yzw=nativeValue19.yzw;
vec4 nativeValue20=((r1).yyzw)+((C_cb1[3]).xxyz);r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[113]).xxxx))*0xffffffffu);r2.w=nativeValue21.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r2.w=nativeValue22.w;
if(floatBitsToUint((r2).wwww).x!=0u){
vec4 nativeValue23=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[39]).xxxx);r2.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat(sourceFtou((r2).wwww));r2.w=nativeValue24.w;
vec4 nativeValue25=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r4.xyz=nativeValue25.xyz;
}else{
vec4 nativeValue26=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[113]).xxxx);r2.w=nativeValue26.w;
vec4 nativeValue27=((r0).xxxx)+(-((r2).wwww));r0.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue28.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue29=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue29.x;
vec4 nativeValue30=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue30.x;
vec4 nativeValue31=fma((r0).xxxx,(C_cb0[40]).xxxx,(C_cb0[39]).xxxx);r0.x=nativeValue31.x;
vec4 nativeValue32=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue33.x;
vec4 nativeValue34=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r5).xyzx));r4.xyz=nativeValue35.xyz;
}else{
vec4 nativeValue36=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue36.x;
vec4 nativeValue37=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue37.x;
vec4 nativeValue38=fma((r0).xxxx,(C_cb0[40]).xxxx,(C_cb0[39]).xxxx);r0.x=nativeValue38.x;
vec4 nativeValue39=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue39.x;
vec4 nativeValue40=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue40.x;
vec4 nativeValue41=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r4.xyz=nativeValue41.xyz;
}
}
}else{
vec4 nativeValue42=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.xyz=nativeValue42.xyz;
}
vec4 nativeValue43=((r4).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb1[0]).xyzx,(r4).xxxx,(r3).xyzx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb1[2]).xyzx,(r4).zzzz,(r3).xyzx);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=(-((r1).yzwy))+((r3).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue48.x;
vec4 nativeValue49=sqrt((r0).xxxx);r0.x=nativeValue49.x;
vec4 nativeValue50=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue50.x;
vec4 nativeValue51=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r3.xyz=nativeValue51.xyz;
vec4 nativeAngle52=(r2).xyxx;

vec4 nativeValue53=cos(nativeAngle52);r0.xy=nativeValue53.xy;
vec4 nativeValue54=((r0).yyyy)*((r0).xxxx);r4.x=nativeValue54.x;
vec4 nativeAngle55=(r2).xxxx;
vec4 nativeValue55=sin(nativeAngle55);r0.x=nativeValue55.x;

vec4 nativeValue57=((r0).yyyy)*((r0).xxxx);r4.y=nativeValue57.y;
vec4 nativeAngle58=-((r2).yyyy);
vec4 nativeValue58=sin(nativeAngle58);r4.z=nativeValue58.z;

vec4 nativeValue60=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue60.x;
vec4 nativeValue61=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue61.x;
vec4 nativeValue62=fract((C_cb0[116]).xxxx);r0.y=nativeValue62.y;
vec4 nativeValue63=mix((r0).yyyy,(C_cb0[115]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.y=nativeValue63.y;
vec4 nativeValue64=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.y=nativeValue64.y;
vec4 nativeAngle65=(r0).yyyy;
vec4 nativeValue65=sin(nativeAngle65);r2.x=nativeValue65.x;
vec4 nativeValue66=cos(nativeAngle65);r5.x=nativeValue66.x;
vec4 nativeValue67=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue67.y;
vec4 nativeValue68=inversesqrt((r0).yyyy);r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).yyyy)*((r3).xyzx);r3.xyz=nativeValue69.xyz;
vec4 nativeValue70=((r2).xxxx)*((r3).xyxz);r2.xyw=nativeValue70.xyw;
vec4 nativeValue71=(-((r2).ywxy))*((r4).zxyz);r3.xyz=nativeValue71.xyz;
vec4 nativeValue72=fma((r4).yzxy,-((r2).wxyw),-((r3).xyzx));r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((r4).xyzx).xyz,(-((r2).xywx)).xyz));r0.y=nativeValue73.y;
vec4 nativeValue74=-((r0).yyyy);r6.w=nativeValue74.w;
vec4 nativeValue75=((r4).xyzx)*((r5).xxxx);r4.xyz=nativeValue75.xyz;
vec4 nativeValue76=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue76.w;
vec4 nativeValue77=((r4).xyzw)+((r6).xyzw);r4.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r2).wxyw)*((r4).yzxy);r3.xyz=nativeValue78.xyz;
vec4 nativeValue79=fma((r2).ywxy,(r4).zxyz,-((r3).xyzx));r3.xyz=nativeValue79.xyz;
vec4 nativeValue80=fma((r5).xxxx,(r4).xyzx,(r3).xyzx);r3.xyz=nativeValue80.xyz;
vec4 nativeValue81=fma((r4).wwww,(r2).xyxw,(r3).xyxz);r2.xyw=nativeValue81.xyw;
vec4 nativeValue82=((r2).zzzz)*((r2).xywx);r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=fma((r2).xyxw,(r2).zzzz,(r1).yzyw);r2.xyw=nativeValue83.xyw;
vec4 nativeValue84=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue84.y;
vec4 nativeValue85=inversesqrt((r0).yyyy);r0.y=nativeValue85.y;
vec4 nativeValue86=((r0).yyyy)*((r3).xyzx);o1.xyz=nativeValue86.xyz;
vec4 nativeValue87=mix((C_cb0[116]).xxxx,(C_cb0[115]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o0.y=nativeValue87.y;
vec4 nativeValue88=((r2).yyyy)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue88.xyzw;
vec4 nativeValue89=fma((C_cb12[0]).xyzw,(r2).xxxx,(r4).xyzw);r4.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((C_cb12[2]).xyzw,(r2).wwww,(r4).xyzw);r4.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=(-((r1).yzwy))+((C_cb12[7]).xyzx);r0.xyz=nativeValue92.xyz;
vec4 nativeValue93=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue93.x;
vec4 nativeValue94=sqrt((r0).xxxx);r0.x=nativeValue94.x;
vec4 nativeValue95=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u,0x3f2aaab0u)),uintBitsToFloat(uvec4(0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u,0xbf2aaab0u)));r0.y=nativeValue95.y;
vec4 nativeValue96=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue96.x;
vec4 nativeValue97=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue97.x;
vec4 nativeValue98=((r0).xxxx)*((C_cb0[14]).yyyy);r0.x=nativeValue98.x;
vec4 nativeValue99=((r0).xxxx)*((C_cb0[126]).xxxx);r0.x=nativeValue99.x;
vec4 nativeValue100=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue100.y;
vec4 nativeValue101=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue101.z;
vec4 nativeValue102=(-((r2).xywx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue102.xyz;
vec4 nativeValue103=(r4).wwww;o0.w=nativeValue103.w;
vec4 nativeValue104=(r0).wwww;o0.x=nativeValue104.x;
vec4 nativeValue105=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyw=nativeValue105.xyw;
vec4 nativeValue106=(r0).wwww;o3.z=nativeValue106.z;
vec4 nativeValue107=(r4).xyzw;o5.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=(r2).zzzz;o4.x=nativeValue108.x;
vec4 nativeValue109=(r1).xxxx;o4.y=nativeValue109.y;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xy=o4.xy;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
