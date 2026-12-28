#version 430
uniform vec4 C_cb0[121];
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
vec4 nativeValue10=((r0).wwww)+(uintBitsToFloat(uvec4(0x40400000u,0x3f800000u,0x40800000u,0x40a00000u)));r1.xyzw=nativeValue10.xyzw;
vec4 nativeValue11=uintBitsToFloat(sourceFtou((r1).xyzw));r1.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=sourceLoad_t2(floatBitsToUint((r1).xxxx)).xyzw;r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue13.w;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r0.w=nativeValue14.w;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r1).yyyy)).xyzw;r3.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r1).zzzz)).xyzw;r4.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r1).wwww)).xyzw;r1.x=nativeValue17.x;
vec4 nativeValue18=((r3).yyyy)*((C_cb1[1]).xxyz);r1.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((C_cb1[0]).xxyz,(r3).xxxx,(r1).yyzw);r1.yzw=nativeValue19.yzw;
vec4 nativeValue20=fma((C_cb1[2]).xxyz,(r3).zzzz,(r1).yyzw);r1.yzw=nativeValue20.yzw;
vec4 nativeValue21=((r1).yyzw)+((C_cb1[3]).xxyz);r1.yzw=nativeValue21.yzw;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[115]).xxxx))*0xffffffffu);r5.x=nativeValue22.x;
if(floatBitsToUint((r5).xxxx).x!=0u){
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r5.x=nativeValue23.x;
if(floatBitsToUint((r5).xxxx).x!=0u){
vec4 nativeValue24=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r5.x=nativeValue24.x;
vec4 nativeValue25=uintBitsToFloat(sourceFtou((r5).xxxx));r5.x=nativeValue25.x;
vec4 nativeValue26=sourceLoad_t2(floatBitsToUint((r5).xxxx)).xyzw;r5.xyz=nativeValue26.xyz;
}else{
vec4 nativeValue27=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[115]).xxxx);r5.w=nativeValue27.w;
vec4 nativeValue28=((r0).xxxx)+(-((r5).wwww));r0.x=nativeValue28.x;
vec4 nativeValue29=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue29.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue30=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue30.x;
vec4 nativeValue31=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue31.x;
vec4 nativeValue32=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue33.x;
vec4 nativeValue34=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue34.x;
vec4 nativeValue35=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue36.xyz;
}else{
vec4 nativeValue37=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue37.x;
vec4 nativeValue38=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue38.x;
vec4 nativeValue39=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue39.x;
vec4 nativeValue40=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue40.x;
vec4 nativeValue41=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue41.x;
vec4 nativeValue42=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue42.xyz;
}
}
}else{
vec4 nativeValue43=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue43.xyz;
}
vec4 nativeValue44=((r5).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb1[0]).xyzx,(r5).xxxx,(r3).xyzx);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb1[2]).xyzx,(r5).zzzz,(r3).xyzx);r3.xyz=nativeValue46.xyz;
vec4 nativeValue47=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue47.xyz;
vec4 nativeValue48=(-((r1).yzwy))+((r3).xyzx);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue49.x;
vec4 nativeValue50=sqrt((r0).xxxx);r0.x=nativeValue50.x;
vec4 nativeValue51=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r0).xxxx))*0xffffffffu);r0.x=nativeValue51.x;
vec4 nativeValue52=mix(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)),(r3).xyzx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r3.xyz=nativeValue52.xyz;
vec4 nativeAngle53=(r2).xyxx;

vec4 nativeValue54=cos(nativeAngle53);r0.xy=nativeValue54.xy;
vec4 nativeValue55=((r0).yyyy)*((r0).xxxx);r5.x=nativeValue55.x;
vec4 nativeAngle56=(r2).xxxx;
vec4 nativeValue56=sin(nativeAngle56);r0.x=nativeValue56.x;

vec4 nativeValue58=((r0).yyyy)*((r0).xxxx);r5.y=nativeValue58.y;
vec4 nativeAngle59=-((r2).yyyy);
vec4 nativeValue59=sin(nativeAngle59);r5.z=nativeValue59.z;

vec4 nativeValue61=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r0.x=nativeValue61.x;
vec4 nativeValue62=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r0.x=nativeValue62.x;
vec4 nativeValue63=fract((C_cb0[118]).xxxx);r0.y=nativeValue63.y;
vec4 nativeValue64=mix((r0).yyyy,(C_cb0[117]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));r0.y=nativeValue64.y;
vec4 nativeValue65=((r0).yyyy)*(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)));r0.y=nativeValue65.y;
vec4 nativeAngle66=(r0).yyyy;
vec4 nativeValue66=sin(nativeAngle66);r2.x=nativeValue66.x;
vec4 nativeValue67=cos(nativeAngle66);r6.x=nativeValue67.x;
vec4 nativeValue68=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue68.y;
vec4 nativeValue69=inversesqrt((r0).yyyy);r0.y=nativeValue69.y;
vec4 nativeValue70=((r0).yyyy)*((r3).xyzx);r3.xyz=nativeValue70.xyz;
vec4 nativeValue71=((r2).xxxx)*((r3).xyzx);r3.xyz=nativeValue71.xyz;
vec4 nativeValue72=(-((r3).yyzx))*((r5).zzxy);r6.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r5).yzxy,-((r3).zxyz),-((r6).yzwy));r7.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((r5).xyzx).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue74.y;
vec4 nativeValue75=-((r0).yyyy);r7.w=nativeValue75.w;
vec4 nativeValue76=((r5).xyzx)*((r6).xxxx);r5.xyz=nativeValue76.xyz;
vec4 nativeValue77=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue77.w;
vec4 nativeValue78=((r5).xyzw)+((r7).xyzw);r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=((r3).zzxy)*((r5).yyzx);r6.yzw=nativeValue79.yzw;
vec4 nativeValue80=fma((r3).yyzx,(r5).zzxy,-((r6).yyzw));r6.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r6).xxxx,(r5).xyzx,(r6).yzwy);r5.xyz=nativeValue81.xyz;
vec4 nativeValue82=fma((r5).wwww,(r3).xyzx,(r5).xyzx);r3.xyz=nativeValue82.xyz;
vec4 nativeValue83=((r4).zzzz)*((r3).xyzx);r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=fma((r3).xyzx,(r4).zzzz,(r1).yzwy);r3.xyz=nativeValue84.xyz;
vec4 nativeValue85=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r0.y=nativeValue85.y;
vec4 nativeValue86=inversesqrt((r0).yyyy);r0.y=nativeValue86.y;
vec4 nativeValue87=((r0).yyyy)*((r5).xyzx);o1.xyz=nativeValue87.xyz;
vec4 nativeValue88=mix((C_cb0[118]).xxxx,(C_cb0[117]).xxxx,notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o0.y=nativeValue88.y;
vec4 nativeValue89=((r3).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue89.xyzw;
vec4 nativeValue90=fma((C_cb12[0]).xyzw,(r3).xxxx,(r5).xyzw);r5.xyzw=nativeValue90.xyzw;
vec4 nativeValue91=fma((C_cb12[2]).xyzw,(r3).zzzz,(r5).xyzw);r5.xyzw=nativeValue91.xyzw;
vec4 nativeValue92=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue92.xyzw;
vec4 nativeValue93=(-((r1).yzwy))+((C_cb12[7]).xyzx);r0.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue94.x;
vec4 nativeValue95=sqrt((r0).xxxx);r0.x=nativeValue95.x;
vec4 nativeValue96=((r2).zzzz)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.y=nativeValue96.y;
vec4 nativeValue97=fract((r0).yyyy);r0.y=nativeValue97.y;
vec4 nativeValue98=((r0).yyyy)*((C_cb0[99]).xxxx);r0.z=nativeValue98.z;
vec4 nativeValue99=fma(-((r0).zzzz),(C_cb0[109]).xxxx,(C_cb0[109]).yyyy);r0.z=nativeValue99.z;
vec4 nativeValue100=sourceSat(fma((r0).xxxx,(C_cb0[109]).xxxx,(r0).zzzz));r0.x=nativeValue100.x;
vec4 nativeValue101=(-((r0).yyyy))+((C_cb0[105]).xxxx);r0.y=nativeValue101.y;
vec4 nativeValue102=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue102.y;
vec4 nativeValue103=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.y=nativeValue103.y;
vec4 nativeValue104=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue104.x;
vec4 nativeValue105=((r0).xxxx)*((C_cb0[13]).zzzz);r0.x=nativeValue105.x;
vec4 nativeValue106=((r0).xxxx)*((C_cb0[120]).xxxx);r0.x=nativeValue106.x;
vec4 nativeValue107=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue107.y;
vec4 nativeValue108=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue108.z;
vec4 nativeValue109=(-((r3).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue109.xyz;
vec4 nativeValue110=(r5).wwww;o0.w=nativeValue110.w;
vec4 nativeValue111=(r0).wwww;o0.x=nativeValue111.x;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xy=nativeValue112.xy;
vec4 nativeValue113=(r0).wwww;o3.z=nativeValue113.z;
vec4 nativeValue114=(r2).wwww;o3.w=nativeValue114.w;
vec4 nativeValue115=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.x=nativeValue115.x;
vec4 nativeValue116=(r4).xxyz;o4.yzw=nativeValue116.yzw;
vec4 nativeValue117=(r5).xyzw;o6.xyzw=nativeValue117.xyzw;
vec4 nativeValue118=(r4).wwww;o5.x=nativeValue118.x;
vec4 nativeValue119=(r1).xxxx;o5.y=nativeValue119.y;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v6.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xy=o5.xy;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
