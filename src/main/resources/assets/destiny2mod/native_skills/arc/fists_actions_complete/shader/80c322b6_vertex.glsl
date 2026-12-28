#version 430
uniform vec4 C_cb0[124];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5;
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v5).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v5).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeAngle17=(v2).wwww;
vec4 nativeValue17=sin(nativeAngle17);r1.x=nativeValue17.x;
vec4 nativeValue18=cos(nativeAngle17);r2.x=nativeValue18.x;
vec4 nativeValue19=((r0).yyyx)*((r1).xxxx);r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r0).yyyy,(r2).xxxx,(r0).wwww);r0.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).xxxx,(r2).xxxx,-((r0).zzzz));r0.x=nativeValue21.x;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).xxxx))*0xffffffffu);r0.z=nativeValue22.z;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue23.w;
vec4 nativeValue24=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).wwww)));r0.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz)))))*0xffffffffu);r0.z=nativeValue25.z;
vec4 nativeValue26=((v0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(v0).xxxx,(r1).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(v0).zzzz,(r1).xyzx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue29.w;
vec4 nativeValue30=sqrt((r0).wwww);r1.w=nativeValue30.w;
vec4 nativeValue31=inversesqrt((r0).wwww);r0.w=nativeValue31.w;
vec4 nativeValue32=((r0).wwww)*((r1).zxyz);r2.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r1).wwww)+(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).wwww)*((v3).yyyy);r1.w=nativeValue34.w;
vec4 nativeValue35=((r1).xyzx)/((r0).wwww);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=((r1).wwww)*(uintBitsToFloat(uvec4(0x3d088889u,0x3d088889u,0x3d088889u,0x3d088889u)));r0.w=nativeValue36.w;
vec4 nativeValue37=sourceMin((r0).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.z=nativeValue38.z;
vec4 nativeValue39=((v1).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((C_cb1[0]).xyzx,(v1).xxxx,(r3).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((C_cb1[2]).xyzx,(v1).zzzz,(r3).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma(-((r0).zzzz),(r1).xyzx,(r3).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r3).xyzx)+(-((C_cb12[7]).xyzx));r4.xyz=nativeValue44.xyz;
vec4 nativeValue45=(-((r3).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((r4).xyzx).xyz));r0.z=nativeValue46.z;
vec4 nativeValue47=((v3).zxzz)*(uintBitsToFloat(uvec4(0x44a50000u,0x3e8f5c29u,0x00000000u,0x00000000u)));r4.xy=nativeValue47.xy;
vec4 nativeValue48=((r0).zzzz)/((r4).xxxx);r0.z=nativeValue48.z;
vec4 nativeValue49=fract((r4).yyyy);r1.w=nativeValue49.w;
vec4 nativeValue50=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((v3).zzzz);r2.w=nativeValue51.w;
vec4 nativeValue52=((r0).zzzz)*((r0).zzzz);r0.z=nativeValue52.z;
vec4 nativeValue53=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue53.z;
vec4 nativeValue54=((r2).wwww)*((r2).yzxy);r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r4).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=((r2).xyzx)*((r3).xyzx);r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=fma((r3).zxyz,(r2).yzxy,-((r4).xyzx));r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.x=nativeValue58.x;
vec4 nativeValue59=inversesqrt((r0).xxxx);r0.x=nativeValue59.x;
vec4 nativeValue60=((r0).xxxx)*((r4).xyzx);r4.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r2).wwww)*((r4).zxyz);r5.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r2).wwww)+((r2).wwww);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).wwww)/((r0).xxxx);r0.x=nativeValue63.x;
vec4 nativeValue64=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue64.x;
vec4 nativeValue65=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue65.x;
vec4 nativeValue66=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue66.x;
vec4 nativeValue67=fma((r5).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue67.xyz;
vec4 nativeValue68=((r1).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=fma((C_cb12[0]).xyzw,(r1).xxxx,(r5).xyzw);r5.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=fma((C_cb12[2]).xyzw,(r1).zzzz,(r5).xyzw);r5.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue71.xyz;
vec4 nativeValue72=((r5).xyzw)+((C_cb12[3]).xyzw);r5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=(r5).wwww;o0.w=nativeValue73.w;
vec4 nativeValue74=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue74.y;
vec4 nativeValue75=inversesqrt((r0).yyyy);r0.w=nativeValue75.w;
vec4 nativeValue76=sqrt((r0).yyyy);r0.y=nativeValue76.y;
vec4 nativeValue77=((r0).wwww)*((r3).xyzx);r1.xyz=nativeValue77.xyz;
vec4 nativeValue78=vec4(dot(((r1).zxyz).xyz,((r2).xyzx).xyz));r0.w=nativeValue78.w;
vec4 nativeValue79=(abs((r0).wwww))+(uintBitsToFloat(uvec4(0xbf7746eau,0xbf7746eau,0xbf7746eau,0xbf7746eau)));r0.w=nativeValue79.w;
vec4 nativeValue80=sourceSat(((r0).wwww)*(uintBitsToFloat(uvec4(0xc1863002u,0xc1863002u,0xc1863002u,0xc1863002u))));r0.w=nativeValue80.w;
vec4 nativeValue81=((r0).xxxx)*((r0).wwww);r0.x=nativeValue81.x;
vec4 nativeValue82=vec4(dot(((r1).wwww).xy,((C_cb0[97]).xxxx).xy));r0.w=nativeValue82.w;
vec4 nativeValue83=(-((r1).wwww))+((C_cb0[103]).xxxx);r1.x=nativeValue83.x;
vec4 nativeValue84=((r1).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r1.x=nativeValue84.x;
vec4 nativeValue85=sourceSat(((r1).xxxx)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r1.x=nativeValue85.x;
vec4 nativeValue86=(-((r0).wwww))+(uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r0.w=nativeValue86.w;
vec4 nativeValue87=fma((r0).yyyy,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.w=nativeValue87.w;
vec4 nativeValue88=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue88.y;
vec4 nativeValue89=sourceSat(sourceMin((r0).yyyy,(r0).wwww));r0.y=nativeValue89.y;
vec4 nativeValue90=((r1).xxxx)*((r0).yyyy);r0.y=nativeValue90.y;
vec4 nativeValue91=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue91.x;
vec4 nativeValue92=((r0).xxxx)*((C_cb0[6]).yyyy);r0.x=nativeValue92.x;
vec4 nativeValue93=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue93.x;
vec4 nativeValue94=((r0).xxxx)*((C_cb0[120]).xxxx);r0.x=nativeValue94.x;
vec4 nativeValue95=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue95.y;
vec4 nativeValue96=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue96.y;
vec4 nativeValue97=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue97.x;
vec4 nativeValue98=(r0).xxxx;o0.z=nativeValue98.z;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue99.x;
vec4 nativeValue100=((r2).xxyz)*((r4).xxyz);r0.yzw=nativeValue100.yzw;
vec4 nativeValue101=fma((r2).zxyz,(r4).yzxy,-((r0).yzwy));o1.xyz=nativeValue101.xyz;
vec4 nativeValue102=(v3).wwww;o1.w=nativeValue102.w;
vec4 nativeValue103=(v2).xyzx;o3.xyz=nativeValue103.xyz;
vec4 nativeValue104=(v3).zzzz;o3.w=nativeValue104.w;
vec4 nativeValue105=uintBitsToFloat(uvec4(lessThan((C_cb0[123]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue105.y;
vec4 nativeValue106=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue106.x;
vec4 nativeValue107=mix((r5).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue107.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v5.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD4.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
