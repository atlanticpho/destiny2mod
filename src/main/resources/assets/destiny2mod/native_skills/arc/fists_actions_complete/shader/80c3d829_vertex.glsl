#version 430
uniform vec4 C_cb0[118];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v8).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v8).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeValue17=((r0).yxyy)+(uintBitsToFloat(uvec4(0x00000000u,0x3f333333u,0x00000000u,0x00000000u)));r0.xy=nativeValue17.xy;
vec4 nativeValue18=((r0).xyxx)*((v3).yxyy);r0.xy=nativeValue18.xy;
vec4 nativeAngle19=(v2).wwww;
vec4 nativeValue19=sin(nativeAngle19);r1.x=nativeValue19.x;
vec4 nativeValue20=cos(nativeAngle19);r2.x=nativeValue20.x;
vec4 nativeValue21=((r0).xxxy)*((r1).xxxx);r0.zw=nativeValue21.zw;
vec4 nativeValue22=fma((r0).xxxx,(r2).xxxx,(r0).wwww);r0.x=nativeValue22.x;
vec4 nativeValue23=fma((r0).yyyy,(r2).xxxx,-((r0).zzzz));r0.y=nativeValue23.y;
vec4 nativeValue24=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r0).yyyy))*0xffffffffu);r0.z=nativeValue24.z;
vec4 nativeValue25=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))*0xffffffffu);r0.w=nativeValue25.w;
vec4 nativeValue26=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).zzzz)))+(floatBitsToUint((r0).wwww)));r0.z=nativeValue26.z;
vec4 nativeValue27=uintBitsToFloat(uvec4(lessThan(floatBitsToInt(uintBitsToFloat(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u))))),floatBitsToInt(uintBitsToFloat(floatBitsToUint((r0).zzzz)))))*0xffffffffu);r0.z=nativeValue27.z;
vec4 nativeValue28=((v1).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((C_cb1[0]).xyzx,(v1).xxxx,(r1).xyzx);r1.xyz=nativeValue29.xyz;
vec4 nativeValue30=fma((C_cb1[2]).xyzx,(v1).zzzz,(r1).xyzx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r0.w=nativeValue31.w;
vec4 nativeValue32=sqrt((r0).wwww);r1.w=nativeValue32.w;
vec4 nativeValue33=inversesqrt((r0).wwww);r0.w=nativeValue33.w;
vec4 nativeValue34=((r0).wwww)*((r1).zxyz);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r1).wwww)+(uintBitsToFloat(uvec4(0x38d1b717u,0x38d1b717u,0x38d1b717u,0x38d1b717u)));r0.w=nativeValue35.w;
vec4 nativeValue36=((r0).wwww)*(uintBitsToFloat(uvec4(0x3d088889u,0x3d088889u,0x3d088889u,0x3d088889u)));r1.w=nativeValue36.w;
vec4 nativeValue37=((r1).xyzx)/((r0).wwww);r1.xyz=nativeValue37.xyz;
vec4 nativeValue38=sourceMin((r1).wwww,uintBitsToFloat(uvec4(0x42c80000u,0x42c80000u,0x42c80000u,0x42c80000u)));r0.w=nativeValue38.w;
vec4 nativeValue39=mix((r0).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.z=nativeValue39.z;
vec4 nativeValue40=((v2).yyyy)*((C_cb1[1]).xyzx);r3.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((C_cb1[0]).xyzx,(v2).xxxx,(r3).xyzx);r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb1[2]).xyzx,(v2).zzzz,(r3).xyzx);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r3).xyzx)+((C_cb1[3]).xyzx);r3.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma(-((r0).zzzz),(r1).xyzx,(r3).xyzx);r1.xyz=nativeValue44.xyz;
vec4 nativeValue45=(-((r3).xyzx))+((C_cb12[7]).xyzx);r3.xyz=nativeValue45.xyz;
vec4 nativeValue46=((r2).yzxy)*((C_cb0[12]).yyyy);r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r4).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r2).xyzx)*((r3).xyzx);r4.xyz=nativeValue48.xyz;
vec4 nativeValue49=fma((r3).zxyz,(r2).yzxy,-((r4).xyzx));r4.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot(((r4).xyzx).xyz,((r4).xyzx).xyz));r0.y=nativeValue50.y;
vec4 nativeValue51=inversesqrt((r0).yyyy);r0.y=nativeValue51.y;
vec4 nativeValue52=((r0).yyyy)*((r4).xyzx);r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r4).zxyz)*((C_cb0[12]).yyyy);r5.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r5).xyzx,(r0).xxxx,(r1).xyzx);r0.xyz=nativeValue54.xyz;
vec4 nativeValue55=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r1.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue58.xyz;
vec4 nativeValue59=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=(r1).wwww;o0.w=nativeValue60.w;
vec4 nativeValue61=((C_cb0[12]).yyyy)+((C_cb0[12]).yyyy);r0.x=nativeValue61.x;
vec4 nativeValue62=((r0).wwww)/((r0).xxxx);r0.x=nativeValue62.x;
vec4 nativeValue63=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue63.x;
vec4 nativeValue64=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).xxxx);r0.x=nativeValue64.x;
vec4 nativeValue65=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)));r0.x=nativeValue65.x;
vec4 nativeValue66=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue66.y;
vec4 nativeValue67=inversesqrt((r0).yyyy);r0.z=nativeValue67.z;
vec4 nativeValue68=sqrt((r0).yyyy);r0.y=nativeValue68.y;
vec4 nativeValue69=((r0).zzzz)*((r3).xyzx);r3.xyz=nativeValue69.xyz;
vec4 nativeValue70=vec4(dot(((r3).zxyz).xyz,((r2).xyzx).xyz));r0.z=nativeValue70.z;
vec4 nativeValue71=(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)))*((C_cb0[109]).xxxx);r0.w=nativeValue71.w;
vec4 nativeAngle72=(r0).wwww;

vec4 nativeValue73=cos(nativeAngle72);r0.w=nativeValue73.w;
vec4 nativeValue74=(-((r0).wwww))+(abs((r0).zzzz));r0.z=nativeValue74.z;
vec4 nativeValue75=((C_cb0[109]).xxxx)+((C_cb0[110]).xxxx);r2.w=nativeValue75.w;
vec4 nativeValue76=((r2).wwww)*(uintBitsToFloat(uvec4(0x3c8efa36u,0x3c8efa36u,0x3c8efa36u,0x3c8efa36u)));r2.w=nativeValue76.w;
vec4 nativeAngle77=(r2).wwww;

vec4 nativeValue78=cos(nativeAngle77);r2.w=nativeValue78.w;
vec4 nativeValue79=(-((r0).wwww))+((r2).wwww);r0.w=nativeValue79.w;
vec4 nativeValue80=sourceSat(((r0).zzzz)/((r0).wwww));r0.z=nativeValue80.z;
vec4 nativeValue81=((r0).xxxx)*((r0).zzzz);r0.x=nativeValue81.x;
vec4 nativeValue82=((r0).yyyy)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.z=nativeValue82.z;
vec4 nativeValue83=(-((r0).yyyy))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue83.y;
vec4 nativeValue84=sourceSat(sourceMin((r0).yyyy,(r0).zzzz));r0.y=nativeValue84.y;
vec4 nativeValue85=((r0).xxxx)*((r0).yyyy);r0.x=nativeValue85.x;
vec4 nativeValue86=((r0).xxxx)*((C_cb0[11]).yyyy);r0.x=nativeValue86.x;
vec4 nativeValue87=((r0).xxxx)*((C_cb0[117]).xxxx);r0.x=nativeValue87.x;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v1).wwww))*0xffffffffu);r0.y=nativeValue88.y;
vec4 nativeValue89=mix(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.y=nativeValue89.y;
vec4 nativeValue90=((r0).yyyy)*((r0).xxxx);r0.x=nativeValue90.x;
vec4 nativeValue91=(r0).xxxx;o0.z=nativeValue91.z;
vec4 nativeValue92=((r2).xxyz)*((r4).xxyz);r0.yzw=nativeValue92.yzw;
vec4 nativeValue93=fma((r2).zxyz,(r4).yzxy,-((r0).yzwy));o1.xyz=nativeValue93.xyz;
vec4 nativeValue94=(v0).xyzw;o3.xyzw=nativeValue94.xyzw;
vec4 nativeValue95=(v4).xyzw;o4.xyzw=nativeValue95.xyzw;
vec4 nativeValue96=(v5).xyzw;o5.xyzw=nativeValue96.xyzw;
vec4 nativeValue97=(v6).xyzx;o6.xyz=nativeValue97.xyz;
vec4 nativeValue98=((v6).zzzz)+((C_cb0[12]).zzzz);r0.y=nativeValue98.y;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue99.xy;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue100.x;
vec4 nativeValue101=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o7.xyzw=nativeValue101.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v8.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyz=o6.xyz;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
