#version 430
uniform vec4 C_cb0[136];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[4];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 x0[4];
vec4 x1[4];
vec4 nativeValue0=uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x00000000u,0x00000000u));x0[0].xy=nativeValue0.xy;
vec4 nativeValue1=uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0x00000000u,0x00000000u));x0[1].xy=nativeValue1.xy;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));x0[2].xy=nativeValue2.xy;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0x00000000u,0x00000000u));x0[3].xy=nativeValue3.xy;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));x1[0].xy=nativeValue4.xy;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u));x1[1].xy=nativeValue5.xy;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u));x1[2].xy=nativeValue6.xy;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x00000000u,0x00000000u));x1[3].xy=nativeValue7.xy;
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v4).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v4).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=((v2).yyyy)+(uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)));r0.z=nativeValue17.z;
vec4 nativeAngle18=(r0).zzzz;
vec4 nativeValue18=sin(nativeAngle18);r1.x=nativeValue18.x;
vec4 nativeValue19=cos(nativeAngle18);r2.x=nativeValue19.x;
vec4 nativeValue20=((r0).yyyx)*((r1).xxxx);r0.zw=nativeValue20.zw;
vec4 nativeValue21=fma((r0).yyyy,(r2).xxxx,(r0).wwww);r0.y=nativeValue21.y;
vec4 nativeValue22=fma((r0).xxxx,(r2).xxxx,-((r0).zzzz));r0.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xxxx))*0xffffffffu);r0.z=nativeValue23.z;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).wwww)));r0.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz)))))*0xffffffffu);r0.z=nativeValue26.z;
vec4 nativeValue27=((v0).yyyy)*((C_cb1[1]).xxyz);r1.yzw=nativeValue27.yzw;
vec4 nativeValue28=fma((C_cb1[0]).xxyz,(v0).xxxx,(r1).yyzw);r1.yzw=nativeValue28.yzw;
vec4 nativeValue29=fma((C_cb1[2]).xxyz,(v0).zzzz,(r1).yyzw);r1.yzw=nativeValue29.yzw;
vec4 nativeValue30=vec4(dot(((r1).yzwy).xyz,((r1).yzwy).xyz));r0.w=nativeValue30.w;
vec4 nativeValue31=sqrt((r0).wwww);r2.y=nativeValue31.y;
vec4 nativeValue32=inversesqrt((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((r1).zwyz);r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r2).yyyy)+(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)*(uintBitsToFloat(uvec4(0x3c888889u,0x3c888889u,0x3c888889u,0x3c888889u)));r2.y=nativeValue35.y;
vec4 nativeValue36=((r1).yyzw)/((r0).wwww);r1.yzw=nativeValue36.yzw;
vec4 nativeValue37=sourceMin((r2).yyyy,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.z=nativeValue38.z;
vec4 nativeValue39=((v1).yyyy)*((C_cb1[1]).xxyz);r2.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((C_cb1[0]).xxyz,(v1).xxxx,(r2).yyzw);r2.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((C_cb1[2]).xxyz,(v1).zzzz,(r2).yyzw);r2.yzw=nativeValue41.yzw;
vec4 nativeValue42=((r2).yyzw)+((C_cb1[3]).xxyz);r2.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma(-((r0).zzzz),(r1).yyzw,(r2).yyzw);r1.yzw=nativeValue43.yzw;
vec4 nativeValue44=(-((r2).yzwy))+((C_cb12[7]).xyzx);r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.z=nativeValue45.z;
vec4 nativeValue46=inversesqrt((r0).zzzz);r3.w=nativeValue46.w;
vec4 nativeValue47=sqrt((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r3).wwww)*((r4).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r3).xyzx)*((r4).zxyz);r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r4).yzxy,(r3).yzxy,-((r5).xyzx));r3.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r3.w=nativeValue51.w;
vec4 nativeValue52=inversesqrt((r3).wwww);r3.w=nativeValue52.w;
vec4 nativeValue53=((r3).wwww)*((r3).xyzx);r3.xyz=nativeValue53.xyz;
vec4 nativeValue54=((r4).yzxy)*((r3).zxyz);r5.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r3).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).yzwy)+(-((C_cb12[7]).xyzx));r6.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((r6).xyzx).xyz));r3.w=nativeValue57.w;
vec4 nativeValue58=((v3).xxxx)*(uintBitsToFloat(uvec4(0x44c60000u,0x44c60000u,0x44c60000u,0x44c60000u)));r4.w=nativeValue58.w;
vec4 nativeValue59=((r3).wwww)/((r4).wwww);r3.w=nativeValue59.w;
vec4 nativeValue60=sourceMax((r3).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r3.w=nativeValue60.w;
vec4 nativeValue61=((r3).wwww)*((v3).xxxx);r4.w=nativeValue61.w;
vec4 nativeValue62=((r3).wwww)*((r3).wwww);r3.w=nativeValue62.w;
vec4 nativeValue63=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r3).wwww);r3.w=nativeValue63.w;
vec4 nativeValue64=((r4).wwww)*((r5).xyzx);r6.xyz=nativeValue64.xyz;
vec4 nativeValue65=fma((r6).xxyz,(r0).xxxx,(r1).yyzw);r1.yzw=nativeValue65.yzw;
vec4 nativeValue66=((r3).xyzx)*((r4).wwww);r6.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r4).wwww)+((r4).wwww);r0.x=nativeValue67.x;
vec4 nativeValue68=((r0).wwww)/((r0).xxxx);r0.x=nativeValue68.x;
vec4 nativeValue69=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue69.x;
vec4 nativeValue70=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue70.x;
vec4 nativeValue71=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue71.x;
vec4 nativeValue72=((r1).xxxx)*((r3).xyzx);r3.xyz=nativeValue72.xyz;
vec4 nativeValue73=fma((r5).xyzx,(r2).xxxx,(r3).xyzx);o4.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r6).xyzx,(r0).yyyy,(r1).yzwy);r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r1).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma((C_cb12[0]).xyzw,(r1).xxxx,(r5).xyzw);r5.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=fma((C_cb12[2]).xyzw,(r1).zzzz,(r5).xyzw);r5.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue78.xyzw;
vec4 nativeValue79=(r5).wwww;o0.w=nativeValue79.w;
vec4 nativeValue80=fma((r0).zzzz,uintBitsToFloat(uvec4(0x40800000u,0x40800000u,0x40800000u,0x40800000u)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r0.y=nativeValue80.y;
vec4 nativeValue81=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.z=nativeValue81.z;
vec4 nativeValue82=sourceSat(sourceMin((r0).zzzz,(r0).yyyy));r0.y=nativeValue82.y;
vec4 nativeValue83=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue83.x;
vec4 nativeValue84=((r0).xxxx)*((C_cb0[6]).zzzz);r0.x=nativeValue84.x;
vec4 nativeValue85=((r3).wwww)*((r0).xxxx);r0.x=nativeValue85.x;
vec4 nativeValue86=((r0).xxxx)*((C_cb0[132]).xxxx);r0.x=nativeValue86.x;
vec4 nativeValue87=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v1).wwww))*0xffffffffu);r0.y=nativeValue87.y;
vec4 nativeValue88=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue88.y;
vec4 nativeValue89=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue89.x;
vec4 nativeValue90=(r0).xxxx;o0.z=nativeValue90.z;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue91.x;
vec4 nativeValue92=(-((r2).yyzw))+((r1).xxyz);r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue93.xyz;
vec4 nativeValue94=vec4(dot(((r0).yzwy).xyz,((r0).yzwy).xyz));r1.x=nativeValue94.x;
vec4 nativeValue95=inversesqrt((r1).xxxx);r1.x=nativeValue95.x;
vec4 nativeValue96=fma((r0).yyzw,(r1).xxxx,-((r4).xxyz));r0.yzw=nativeValue96.yzw;
vec4 nativeValue97=fma((r0).yzwy,uintBitsToFloat(uvec4(0x3f59999au,0x3f59999au,0x3f59999au,0x00000000u)),(r4).xyzx);o1.xyz=nativeValue97.xyz;
vec4 nativeValue98=(v0).wwww;o3.x=nativeValue98.x;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.y=nativeValue99.y;
vec4 nativeValue100=(v2).wwww;o3.z=nativeValue100.z;
vec4 nativeValue101=(v3).xxxx;o3.w=nativeValue101.w;
vec4 nativeValue102=uintBitsToFloat(uvec4(lessThan((C_cb0[135]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue102.y;
vec4 nativeValue103=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue103.x;
vec4 nativeValue104=mix((r5).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o5.xyzw=nativeValue104.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD30;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD30.xyz=o4.xyz;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
