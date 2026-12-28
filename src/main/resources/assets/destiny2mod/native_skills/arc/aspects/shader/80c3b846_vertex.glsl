#version 430
uniform vec4 C_cb0[132];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8;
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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40800000u,0x3f800000u,0x40a00000u,0x40400000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).wwww)).wxyz;r3.x=nativeValue14.x;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r4.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).yzwx;r0.w=nativeValue16.w;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=((r4).yyyy)*((C_cb1[1]).xyzx);r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((C_cb1[0]).xyzx,(r4).xxxx,(r5).xyzx);r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=fma((C_cb1[2]).xyzx,(r4).zzzz,(r5).xyzx);r5.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r5).xyzx)+((C_cb1[3]).xyzx);r5.xyz=nativeValue21.xyz;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[116]).xxxx))*0xffffffffu);r1.w=nativeValue22.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r1.w=nativeValue23.w;
if(floatBitsToUint((r1).wwww).x!=0u){
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r1.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(sourceFtou((r1).wwww));r1.w=nativeValue25.w;
vec4 nativeValue26=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r6.xyz=nativeValue26.xyz;
}else{
vec4 nativeValue27=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[116]).xxxx);r1.w=nativeValue27.w;
vec4 nativeValue28=((r0).xxxx)+(-((r1).wwww));r0.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue29.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue30.x;
vec4 nativeValue31=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue31.x;
vec4 nativeValue32=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue34.x;
vec4 nativeValue35=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r7.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r4).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r7).xyzx));r6.xyz=nativeValue36.xyz;
}else{
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue42.xyz;
}
}
}else{
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.xyz=nativeValue43.xyz;
}
vec4 nativeValue44=((r6).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb1[0]).xyzx,(r6).xxxx,(r4).xyzx);r4.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb1[2]).xyzx,(r6).zzzz,(r4).xyzx);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue47.xyz;
vec4 nativeValue48=(-((r5).xyzx))+((r4).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r0).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue51.x;
vec4 nativeValue52=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r4).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r4.xyz=nativeValue52.xyz;
vec4 nativeAngle53=(r2).xyxx;

vec4 nativeValue54=cos(nativeAngle53);r0.xy=nativeValue54.xy;
vec4 nativeValue55=((r0).yyyy)*((r0).xxxx);r6.x=nativeValue55.x;
vec4 nativeAngle56=(r2).xxxx;
vec4 nativeValue56=sin(nativeAngle56);r0.x=nativeValue56.x;

vec4 nativeValue58=((r0).yyyy)*((r0).xxxx);r6.y=nativeValue58.y;
vec4 nativeAngle59=-((r2).yyyy);
vec4 nativeValue59=sin(nativeAngle59);r6.z=nativeValue59.z;

vec4 nativeValue61=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue62.x;
vec4 nativeValue63=fract((C_cb0[119]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=mix((r0).yyyy,(C_cb0[118]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.y=nativeValue65.y;
vec4 nativeAngle66=(r0).yyyy;
vec4 nativeValue66=sin(nativeAngle66);r2.x=nativeValue66.x;
vec4 nativeValue67=cos(nativeAngle66);r7.x=nativeValue67.x;
vec4 nativeValue68=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.y=nativeValue68.y;
vec4 nativeValue69=inversesqrt((r0).yyyy);r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)*((r4).xyzx);r4.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xxxx)*((r4).xyzx);r4.xyz=nativeValue71.xyz;
vec4 nativeValue72=(-((r4).yyzx))*((r6).zzxy);r7.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r6).yzxy,-((r4).zxyz),-((r7).yzwy));r8.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r6).xyzx).xyz,(-((r4).xyzx)).xyz));r0.y=nativeValue74.y;
vec4 nativeValue75=-((r0).yyyy);r8.w=nativeValue75.w;
vec4 nativeValue76=((r6).xyzx)*((r7).xxxx);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue77.w;
vec4 nativeValue78=((r6).xyzw)+((r8).xyzw);r6.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r4).zzxy)*((r6).yyzx);r7.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r4).yyzx,(r6).zzxy,-((r7).yyzw));r7.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r7).xxxx,(r6).xyzx,(r7).yzwy);r6.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r6).wwww,(r4).xyzx,(r6).xyzx);r4.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r4).xyzx)*(uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)));r6.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r4).xyzx,uintBitsToFloat(uvec4(0x3f333333u,0x3f333333u,0x3f333333u,0x00000000u)),(r5).xyzx);r4.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.y=nativeValue85.y;
vec4 nativeValue86=inversesqrt((r0).yyyy);r0.y=nativeValue86.y;
vec4 nativeValue87=((r0).yyyy)*((r6).xyzx);o1.xyz=nativeValue87.xyz;
vec4 nativeValue88=mix((C_cb0[119]).xxxx,(C_cb0[118]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r3.y=nativeValue88.y;
vec4 nativeValue89=((r3).xyxx)*(uintBitsToFloat(uvec4(0x3e4ccccdu,0x40000000u,0x00000000u,0x00000000u)));o0.xy=nativeValue89.xy;
vec4 nativeValue90=((r4).yyyy)*((C_cb12[1]).xyzw);r6.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((C_cb12[0]).xyzw,(r4).xxxx,(r6).xyzw);r6.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=fma((C_cb12[2]).xyzw,(r4).zzzz,(r6).xyzw);r6.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=((r6).xyzw)+((C_cb12[3]).xyzw);r6.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=(-((r5).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue94.xyz;
vec4 nativeValue95=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue95.x;
vec4 nativeValue96=sqrt((r0).xxxx);r0.x=nativeValue96.x;
vec4 nativeValue97=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)),uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue97.y;
vec4 nativeValue98=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue98.x;
vec4 nativeValue99=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue99.x;
vec4 nativeValue100=((r0).xxxx)*((C_cb0[131]).xxxx);r0.x=nativeValue100.x;
vec4 nativeValue101=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r4).wwww))*0xffffffffu);r0.y=nativeValue101.y;
vec4 nativeValue102=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue102.z;
vec4 nativeValue103=(-((r4).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue103.xyz;
vec4 nativeValue104=(r6).wwww;o0.w=nativeValue104.w;
vec4 nativeValue105=(r1).xyzx;o3.xyz=nativeValue105.xyz;
vec4 nativeValue106=(r3).xxxx;o3.w=nativeValue106.w;
vec4 nativeValue107=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xyw=nativeValue107.xyw;
vec4 nativeValue108=(r2).zzzz;o4.z=nativeValue108.z;
vec4 nativeValue109=(r6).xyzw;o6.xyzw=nativeValue109.xyzw;
vec4 nativeValue110=(r2).wwww;o5.x=nativeValue110.x;
vec4 nativeValue111=(r0).wwww;o5.y=nativeValue111.y;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v6.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xy=o5.xy;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
