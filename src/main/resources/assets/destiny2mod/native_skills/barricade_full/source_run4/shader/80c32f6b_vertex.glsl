#version 430
uniform vec4 C_cb0[148];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10){
vec4 r0,r1,r2,r3,r4;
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v11).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v11).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).yxyy)*((v4).yxyy);r0.xy=nativeValue17.xy;
vec4 nativeAngle18=(v4).wwww;
vec4 nativeValue18=sin(nativeAngle18);r1.x=nativeValue18.x;
vec4 nativeValue19=cos(nativeAngle18);r2.x=nativeValue19.x;
vec4 nativeValue20=((r0).xxxy)*((r1).xxxx);r0.zw=nativeValue20.zw;
vec4 nativeValue21=fma((r0).xxxx,(r2).xxxx,(r0).wwww);r0.x=nativeValue21.x;
vec4 nativeValue22=fma((r0).yyyy,(r2).xxxx,-((r0).zzzz));r0.y=nativeValue22.y;
vec4 nativeValue23=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue23.z;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue24.w;
vec4 nativeValue25=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).wwww)));r0.z=nativeValue25.z;
vec4 nativeValue26=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz)))))*0xffffffffu);r0.z=nativeValue26.z;
vec4 nativeValue27=((v2).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[0]).xyzx,(v2).xxxx,(r1).xyzx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb1[2]).xyzx,(v2).zzzz,(r1).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue30.w;
vec4 nativeValue31=sqrt((r0).wwww);r1.w=nativeValue31.w;
vec4 nativeValue32=inversesqrt((r0).wwww);r0.w=nativeValue32.w;
vec4 nativeValue33=((r0).wwww)*((r1).xyzx);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=((r1).wwww)+(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue34.w;
vec4 nativeValue35=((r0).wwww)*(uintBitsToFloat(uvec4(0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu,0x3eaaaaabu)));r1.w=nativeValue35.w;
vec4 nativeValue36=((r1).xyzx)/((r0).wwww);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r0.w=nativeValue37.w;
vec4 nativeValue38=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.z=nativeValue38.z;
vec4 nativeValue39=((v3).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((C_cb1[0]).xyzx,(v3).xxxx,(r3).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((C_cb1[2]).xyzx,(v3).zzzz,(r3).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma(-((r0).zzzz),(r1).xyzx,(r3).xyzx);r1.xyz=nativeValue43.xyz;
vec4 nativeValue44=(-((r3).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue44.xyz;
vec4 nativeValue45=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue45.z;
vec4 nativeValue46=inversesqrt((r0).zzzz);r1.w=nativeValue46.w;
vec4 nativeValue47=sqrt((r0).zzzz);r0.z=nativeValue47.z;
vec4 nativeValue48=((r1).wwww)*((r3).xyzx);r3.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r2).yzxy)*((r3).zxyz);r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=fma((r3).yzxy,(r2).zxyz,-((r4).xyzx));r4.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r3).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue51.w;
vec4 nativeValue52=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r2.x=nativeValue52.x;
vec4 nativeValue53=inversesqrt((r2).xxxx);r2.x=nativeValue53.x;
vec4 nativeValue54=((r2).xxxx)*((r4).xyzx);r2.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r3).yzxy)*((r2).zxyz);r4.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r2).yzxy,(r3).zxyz,-((r4).xyzx));r4.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r2).xyzx)*((v9).xxxx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=(r3).xyzx;o1.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r4).xyzx)*((v9).xxxx);r3.xyz=nativeValue59.xyz;
vec4 nativeValue60=fma((r3).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue60.xyz;
vec4 nativeValue61=fma((r2).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue61.xyz;
vec4 nativeValue62=((r1).yyyy)*((C_cb12[1]).xyzw);r2.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=fma((C_cb12[0]).xyzw,(r1).xxxx,(r2).xyzw);r2.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((C_cb12[2]).xyzw,(r1).zzzz,(r2).xyzw);r2.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=(-((r1).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r2).xyzw)+((C_cb12[3]).xyzw);r2.xyzw=nativeValue66.xyzw;
vec4 nativeValue67=(r2).wwww;o0.w=nativeValue67.w;
vec4 nativeValue68=(-((r0).zzzz))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue68.x;
vec4 nativeValue69=((v5).wwww)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.y=nativeValue69.y;
vec4 nativeValue70=fract((r0).yyyy);r0.y=nativeValue70.y;
vec4 nativeValue71=((r0).yyyy)*((C_cb0[98]).xxxx);r1.x=nativeValue71.x;
vec4 nativeValue72=(-((r0).yyyy))+((C_cb0[104]).xxxx);r0.y=nativeValue72.y;
vec4 nativeValue73=((r0).yyyy)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.y=nativeValue73.y;
vec4 nativeValue74=sourceSat(((r0).yyyy)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.y=nativeValue74.y;
vec4 nativeValue75=fma(-((r1).xxxx),uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r1.x=nativeValue75.x;
vec4 nativeValue76=fma((r0).zzzz,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),(r1).xxxx);r0.z=nativeValue76.z;
vec4 nativeValue77=sourceSat(sourceMin((r0).xxxx,(r0).zzzz));r0.x=nativeValue77.x;
vec4 nativeValue78=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue78.x;
vec4 nativeValue79=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[113]).xxxx);r0.y=nativeValue79.y;
vec4 nativeAngle80=(r0).yyyy;

vec4 nativeValue81=cos(nativeAngle80);r0.y=nativeValue81.y;
vec4 nativeValue82=(-((r0).yyyy))+(abs((r1).wwww));r0.z=nativeValue82.z;
vec4 nativeValue83=((C_cb0[113]).xxxx)+((C_cb0[114]).xxxx);r1.x=nativeValue83.x;
vec4 nativeValue84=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r1.x=nativeValue84.x;
vec4 nativeAngle85=(r1).xxxx;

vec4 nativeValue86=cos(nativeAngle85);r1.x=nativeValue86.x;
vec4 nativeValue87=(-((r0).yyyy))+((r1).xxxx);r0.y=nativeValue87.y;
vec4 nativeValue88=sourceSat(((r0).zzzz)/((r0).yyyy));r0.y=nativeValue88.y;
vec4 nativeValue89=((v9).xyxx)+((v9).xzxx);r1.xy=nativeValue89.xy;
vec4 nativeValue90=((r0).wwww)/((r1).xxxx);r0.z=nativeValue90.z;
vec4 nativeValue91=uintBitsToFloat(uvec4(lessThan((r1).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.w=nativeValue91.w;
vec4 nativeValue92=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue92.z;
vec4 nativeValue93=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).zzzz);r0.z=nativeValue93.z;
vec4 nativeValue94=sourceMax((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.z=nativeValue94.z;
vec4 nativeValue95=((r0).zzzz)*((r0).yyyy);r0.y=nativeValue95.y;
vec4 nativeValue96=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue96.x;
vec4 nativeValue97=((r0).xxxx)*((C_cb0[10]).yyyy);r0.x=nativeValue97.x;
vec4 nativeValue98=((r0).xxxx)*((C_cb0[147]).xxxx);r0.x=nativeValue98.x;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v3).wwww))*0xffffffffu);r0.y=nativeValue99.y;
vec4 nativeValue100=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue100.y;
vec4 nativeValue101=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue101.x;
vec4 nativeValue102=(r0).xxxx;o0.z=nativeValue102.z;
vec4 nativeValue103=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue103.x;
vec4 nativeValue104=uintBitsToFloat((floatBitsToUint((r0).wwww))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue104.x;
vec4 nativeValue105=mix((r2).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o10.xyzw=nativeValue105.xyzw;
vec4 nativeValue106=(v0).xyzw;o3.xyzw=nativeValue106.xyzw;
vec4 nativeValue107=(v1).xyzw;o4.xyzw=nativeValue107.xyzw;
vec4 nativeValue108=(v5).xyzx;o5.xyz=nativeValue108.xyz;
vec4 nativeValue109=(v2).wwww;o5.w=nativeValue109.w;
vec4 nativeValue110=(v6).xyzw;o6.xyzw=nativeValue110.xyzw;
vec4 nativeValue111=(v7).xyzw;o7.xyzw=nativeValue111.xyzw;
vec4 nativeValue112=(v8).xyzx;o8.xyz=nativeValue112.xyz;
vec4 nativeValue113=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o8.w=nativeValue113.w;
vec4 nativeValue114=(v8).wwww;o9.x=nativeValue114.x;
vec4 nativeValue115=(v9).xxyz;o9.yzw=nativeValue115.yzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_TEXCOORD7;
in vec4 Attribute_TEXCOORD8;
in vec4 Attribute_TEXCOORD9;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v11.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;gl_Position=vec4(o10.x,-o10.y,2.0*o10.z-o10.w,o10.w);}
