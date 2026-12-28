#version 430
uniform vec4 C_cb0[136];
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
vec4 r0,r1,r2,r3,r4,r5,r6;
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
vec4 nativeValue12=((r0).wwww)+(uintBitsToFloat(uvec4(0x3f800000u,0x40800000u,0x40400000u,0x40a00000u)));r2.xyzw=nativeValue12.xyzw;
vec4 nativeValue13=uintBitsToFloat(sourceFtou((r2).xyzw));r2.xyzw=nativeValue13.xyzw;
vec4 nativeValue14=sourceLoad_t2(floatBitsToUint((r2).xxxx)).xyzw;r3.xyzw=nativeValue14.xyzw;
vec4 nativeValue15=sourceLoad_t2(floatBitsToUint((r2).yyyy)).xyzw;r1.yzw=nativeValue15.yzw;
vec4 nativeValue16=sourceLoad_t2(floatBitsToUint((r2).zzzz)).xyzw;o3.xyzw=nativeValue16.xyzw;
vec4 nativeValue17=sourceLoad_t2(floatBitsToUint((r2).wwww)).xyzw;r2.xy=nativeValue17.xy;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[0].y=nativeValue18.y;
vec4 nativeValue19=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[1].y=nativeValue19.y;
vec4 nativeValue20=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x0[2].y=nativeValue20.y;
vec4 nativeValue21=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u));x0[3].y=nativeValue21.y;
vec4 nativeValue22=((r3).yyyy)*((C_cb1[1]).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[0]).xyzx,(r3).xxxx,(r4).xyzx);r4.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb1[2]).xyzx,(r3).zzzz,(r4).xyzx);r4.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r4).xyzx)+((C_cb1[3]).xyzx);r4.xyz=nativeValue25.xyz;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(C_cb0[124]).xxxx))*0xffffffffu);r0.w=nativeValue26.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).yyyy))),floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)))))))*0xffffffffu);r0.w=nativeValue27.w;
if(floatBitsToUint((r0).wwww).x!=0u){
vec4 nativeValue28=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))+((C_cb0[37]).xxxx);r0.w=nativeValue28.w;
vec4 nativeValue29=uintBitsToFloat(sourceFtou((r0).wwww));r0.w=nativeValue29.w;
vec4 nativeValue30=sourceLoad_t2(floatBitsToUint((r0).wwww)).xyzw;r5.xyz=nativeValue30.xyz;
}else{
vec4 nativeValue31=(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)))+((C_cb0[124]).xxxx);r0.w=nativeValue31.w;
vec4 nativeValue32=(-((r0).wwww))+((r0).xxxx);r0.x=nativeValue32.x;
vec4 nativeValue33=uintBitsToFloat(uvec4(lessThan(abs((r0).xxxx),uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu))))*0xffffffffu);r0.x=nativeValue33.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue34=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0xffffffffu,0xffffffffu,0xffffffffu,0xffffffffu)))));r0.x=nativeValue34.x;
vec4 nativeValue35=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue35.x;
vec4 nativeValue36=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue36.x;
vec4 nativeValue37=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue37.x;
vec4 nativeValue38=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue38.x;
vec4 nativeValue39=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r3).xyzx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x00000000u)),-((r6).xyzx));r5.xyz=nativeValue40.xyz;
}else{
vec4 nativeValue41=uintBitsToFloat((floatBitsToUint((r0).yyyy))+(floatBitsToUint(uintBitsToFloat(uvec4(0x00000001u,0x00000001u,0x00000001u,0x00000001u)))));r0.x=nativeValue41.x;
vec4 nativeValue42=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).xxxx))));r0.x=nativeValue42.x;
vec4 nativeValue43=fma((r0).xxxx,(C_cb0[38]).xxxx,(C_cb0[37]).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat(sourceFtou((r0).xxxx));r0.x=nativeValue45.x;
vec4 nativeValue46=sourceLoad_t2(floatBitsToUint((r0).xxxx)).xyzw;r5.xyz=nativeValue46.xyz;
}
}
}else{
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.xyz=nativeValue47.xyz;
}
vec4 nativeValue48=((r5).yyyy)*((C_cb1[1]).zxzy);r0.xyw=nativeValue48.xyw;
vec4 nativeValue49=fma((C_cb1[0]).zxzy,(r5).xxxx,(r0).xyxw);r0.xyw=nativeValue49.xyw;
vec4 nativeValue50=fma((C_cb1[2]).zxzy,(r5).zzzz,(r0).xyxw);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=((r0).xyxw)+((C_cb1[3]).zxzy);r0.xyw=nativeValue51.xyw;
vec4 nativeValue52=(-((r4).zxzy))+((r0).xyxw);r0.xyw=nativeValue52.xyw;
vec4 nativeValue53=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.z=nativeValue53.z;
vec4 nativeValue54=sqrt((r2).zzzz);r2.z=nativeValue54.z;
vec4 nativeValue55=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3727c5acu,0x3727c5acu,0x3727c5acu,0x3727c5acu)),(r2).zzzz))*0xffffffffu);r2.z=nativeValue55.z;
vec4 nativeValue56=mix(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)),(r0).xyxw,notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r0.xyw=nativeValue56.xyw;
vec4 nativeValue57=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.z=nativeValue57.z;
vec4 nativeValue58=inversesqrt((r2).zzzz);r2.z=nativeValue58.z;
vec4 nativeValue59=((r0).ywxy)*((r2).zzzz);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=(-((r4).xyzx))+((C_cb12[7]).xyzx);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r0).xywx)*((r5).yzxy);r6.xyz=nativeValue61.xyz;
vec4 nativeValue62=fma((r0).wxwy,(r5).zxzy,-((r6).xyxz));r0.xyw=nativeValue62.xyw;
vec4 nativeValue63=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.z=nativeValue63.z;
vec4 nativeValue64=inversesqrt((r2).zzzz);r2.z=nativeValue64.z;
vec4 nativeValue65=((r0).xyxw)*((r2).zzzz);r0.xyw=nativeValue65.xyw;
vec4 nativeValue66=((r1).wwww)*((r0).xyxw);r0.xyw=nativeValue66.xyw;
vec4 nativeValue67=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz))));r2.z=nativeValue67.z;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((r2).zzzz,uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u))))*0xffffffffu);r2.z=nativeValue68.z;
vec4 nativeValue69=mix((r0).xyxw,-((r0).xyxw),notEqual(floatBitsToUint((r2).zzzz),uvec4(0u)));r0.xyw=nativeValue69.xyw;
vec4 nativeValue70=((r0).xywx)+((r4).xyzx);r4.xyz=nativeValue70.xyz;
vec4 nativeValue71=vec4(dot(((r3).xyzx).xyz,((r5).xyzx).xyz));r2.z=nativeValue71.z;
vec4 nativeValue72=fma(-((r2).zzzz),(r3).xyzx,(r5).xyzx);r6.xyz=nativeValue72.xyz;
vec4 nativeValue73=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r2.z=nativeValue73.z;
vec4 nativeValue74=inversesqrt((r2).zzzz);r2.z=nativeValue74.z;
vec4 nativeValue75=((r2).zzzz)*((r6).xyzx);r6.xyz=nativeValue75.xyz;
vec4 nativeValue76=vec4(dot(((r5).xyzx).xyz,((r5).xyzx).xyz));r2.z=nativeValue76.z;
vec4 nativeValue77=inversesqrt((r2).zzzz);r2.w=nativeValue77.w;
vec4 nativeValue78=((r2).wwww)*((r5).xyzx);r5.xyz=nativeValue78.xyz;
vec4 nativeValue79=vec4(dot(((r0).xywx).xyz,((r0).xywx).xyz));r2.w=nativeValue79.w;
vec4 nativeValue80=inversesqrt((r2).wwww);r2.w=nativeValue80.w;
vec4 nativeValue81=fma((r0).xyxw,(r2).wwww,-((r6).xyxz));r0.xyw=nativeValue81.xyw;
vec4 nativeValue82=fma((r0).xywx,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x00000000u)),(r6).xyzx);o1.xyz=nativeValue82.xyz;
vec4 nativeValue83=vec4(dot(((r5).xyzx).xyz,((r3).xyzx).xyz));r0.x=nativeValue83.x;
vec4 nativeValue84=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[116]).xxxx);r0.y=nativeValue84.y;
vec4 nativeValue85=((C_cb0[116]).xxxx)+((C_cb0[117]).xxxx);r0.w=nativeValue85.w;
vec4 nativeValue86=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r0.w=nativeValue86.w;
vec4 nativeAngle87=(r0).yyyw;

vec4 nativeValue88=cos(nativeAngle87);r0.yw=nativeValue88.yw;
vec4 nativeValue89=(-((r0).yyyy))+(abs((r0).xxxx));r0.x=nativeValue89.x;
vec4 nativeValue90=(-((r0).yyyy))+((r0).wwww);r0.y=nativeValue90.y;
vec4 nativeValue91=sourceSat(((r0).xxxx)/((r0).yyyy));r0.x=nativeValue91.x;
vec4 nativeValue92=(x0[int(floatBitsToInt(r0).z) + 0]).yyyy;o0.y=nativeValue92.y;
vec4 nativeValue93=((r4).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue93.xyzw;
vec4 nativeValue94=fma((C_cb12[0]).xyzw,(r4).xxxx,(r5).xyzw);r5.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=fma((C_cb12[2]).xyzw,(r4).zzzz,(r5).xyzw);r5.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=sqrt((r2).zzzz);r0.y=nativeValue97.y;
vec4 nativeValue98=fma((r0).yyyy,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbe800000u,0xbe800000u,0xbe800000u,0xbe800000u)));r0.z=nativeValue98.z;
vec4 nativeValue99=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue99.y;
vec4 nativeValue100=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue100.y;
vec4 nativeValue101=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue101.x;
vec4 nativeValue102=((r0).xxxx)*((C_cb0[135]).xxxx);r0.x=nativeValue102.x;
vec4 nativeValue103=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(r3).wwww))*0xffffffffu);r0.y=nativeValue103.y;
vec4 nativeValue104=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));o0.z=nativeValue104.z;
vec4 nativeValue105=(-((r4).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue105.xyz;
vec4 nativeValue106=(r5).wwww;o0.w=nativeValue106.w;
vec4 nativeValue107=(r1).xxxx;o0.x=nativeValue107.x;
vec4 nativeValue108=(r2).yyyy;o1.w=nativeValue108.w;
vec4 nativeValue109=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.yw=nativeValue109.yw;
vec4 nativeValue110=(r1).xxyx;o4.xz=nativeValue110.xz;
vec4 nativeValue111=(r1).zzwz;o5.xz=nativeValue111.xz;
vec4 nativeValue112=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.y=nativeValue112.y;
vec4 nativeValue113=(r2).xxxx;o5.w=nativeValue113.w;
vec4 nativeValue114=(r5).xyzw;o6.xyzw=nativeValue114.xyzw;
return;
}

out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v6.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD6.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
