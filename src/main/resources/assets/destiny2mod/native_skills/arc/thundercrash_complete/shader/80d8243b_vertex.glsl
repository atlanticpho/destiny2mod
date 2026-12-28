#version 430
uniform vec4 C_cb0[114];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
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
vec4 nativeValue8=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v7).xxxx))));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue9.x;
vec4 nativeValue10=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue10.x;
vec4 nativeValue11=roundEven((r0).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue12.x;
vec4 nativeValue13=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue13.x;
vec4 nativeValue14=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v7).xxxx)));r0.x=nativeValue14.x;
vec4 nativeValue15=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue15.xy;
vec4 nativeValue16=(x0[int(floatBitsToInt(r0).x) + 0]).xyxx;r0.xy=nativeValue16.xy;
vec4 nativeAngle17=(v2).wwww;
vec4 nativeValue17=sin(nativeAngle17);r1.x=nativeValue17.x;
vec4 nativeValue18=cos(nativeAngle17);r2.x=nativeValue18.x;
vec4 nativeValue19=((r0).yyyx)*((r1).xxxx);r0.zw=nativeValue19.zw;
vec4 nativeValue20=fma((r0).yyyy,(r2).xxxx,(r0).wwww);r0.y=nativeValue20.y;
vec4 nativeValue21=fma((r0).xxxx,(r2).xxxx,-((r0).zzzz));r0.x=nativeValue21.x;
vec4 nativeValue22=((v2).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((C_cb1[0]).xyzx,(v2).xxxx,(r1).xyzx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=fma((C_cb1[2]).xyzx,(v2).zzzz,(r1).xyzx);r1.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue25.xyz;
vec4 nativeValue26=((v1).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((C_cb1[0]).xyzx,(v1).xxxx,(r2).xyzx);r2.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((C_cb1[2]).xyzx,(v1).zzzz,(r2).xyzx);r2.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue29.z;
vec4 nativeValue30=inversesqrt((r0).zzzz);r0.z=nativeValue30.z;
vec4 nativeValue31=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r2).yzxy)*((C_cb12[5]).zxyz);r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=fma((C_cb12[5]).yzxy,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue33.xyz;
vec4 nativeValue34=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.z=nativeValue34.z;
vec4 nativeValue35=inversesqrt((r0).zzzz);r0.z=nativeValue35.z;
vec4 nativeValue36=((r0).zzzz)*((r3).xyzx);r3.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r3).xyzx)*((v5).zzzz);r4.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r4).xxyz,(r0).xxxx,(r1).xxyz);r0.xzw=nativeValue38.xzw;
vec4 nativeValue39=(-((r1).zxyz))+((C_cb12[7]).zxyz);r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=((r2).zxyz)*((r3).yzxy);r4.xyz=nativeValue40.xyz;
vec4 nativeValue41=fma((r2).yzxy,(r3).zxyz,-((r4).xyzx));r3.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r3).xyzx)*((v5).zzzz);r3.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((r3).xyzx,(r0).yyyy,(r0).xzwx);r0.xyz=nativeValue43.xyz;
vec4 nativeValue44=((r0).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=fma((C_cb12[0]).xyzw,(r0).xxxx,(r3).xyzw);r3.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((C_cb12[2]).xyzw,(r0).zzzz,(r3).xyzw);r3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r3).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=(r0).wwww;o0.w=nativeValue49.w;
vec4 nativeValue50=vec4(dot(((r1).xyzx).xyz,((r1).xyzx).xyz));r1.w=nativeValue50.w;
vec4 nativeValue51=inversesqrt((r1).wwww);r2.w=nativeValue51.w;
vec4 nativeValue52=((r1).xyzx)*((r2).wwww);r3.xyz=nativeValue52.xyz;
vec4 nativeValue53=vec4(dot(((r1).yzxy).xyz,((r2).xyzx).xyz));r1.x=nativeValue53.x;
vec4 nativeValue54=((r2).yzxy)*((r3).xyzx);r4.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r3).zxyz,(r2).zxyz,-((r4).xyzx));r3.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r1.y=nativeValue56.y;
vec4 nativeValue57=sqrt((r1).yyyw);r1.yw=nativeValue57.yw;
vec4 nativeValue58=((r1).yyyy)+(uintBitsToFloat(uvec4(0xbf7746eau,0xbf7746eau,0xbf7746eau,0xbf7746eau)));r1.y=nativeValue58.y;
vec4 nativeValue59=sourceSat(((r1).yyyy)*(uintBitsToFloat(uvec4(0xc1863002u,0xc1863002u,0xc1863002u,0xc1863002u))));r1.y=nativeValue59.y;
vec4 nativeValue60=fma((r1).wwww,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r1.z=nativeValue60.z;
vec4 nativeValue61=(-((r1).wwww))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r1.w=nativeValue61.w;
vec4 nativeValue62=sourceSat(sourceMin((r1).wwww,(r1).zzzz));r1.z=nativeValue62.z;
vec4 nativeValue63=((r1).yyyy)*((r1).zzzz);r1.y=nativeValue63.y;
vec4 nativeValue64=((r1).yyyy)*((C_cb0[9]).yyyy);r1.y=nativeValue64.y;
vec4 nativeValue65=((r1).yyyy)*((C_cb0[113]).xxxx);r1.y=nativeValue65.y;
vec4 nativeValue66=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v1).wwww))*0xffffffffu);r1.z=nativeValue66.z;
vec4 nativeValue67=mix((r1).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).zzzz),uvec4(0u)));r1.y=nativeValue67.y;
vec4 nativeValue68=(r1).yyyy;o0.z=nativeValue68.z;
vec4 nativeValue69=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),(r1).xxxx))*0xffffffffu);r1.z=nativeValue69.z;
vec4 nativeValue70=uintBitsToFloat(uvec4(lessThan((r1).xyxx,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r1.xy=nativeValue70.xy;
vec4 nativeValue71=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r1).zzzz)))+(floatBitsToUint((r1).xxxx)));r1.x=nativeValue71.x;
vec4 nativeValue72=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((r1).xxxx))));r1.x=nativeValue72.x;
vec4 nativeValue73=((r1).xxxx)*((r2).xyzx);o1.xyz=nativeValue73.xyz;
vec4 nativeValue74=(v6).yyyy;o1.w=nativeValue74.w;
vec4 nativeValue75=(v0).xyzw;o3.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(v3).xyzw;o4.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=(v4).yzwy;o5.xyz=nativeValue77.xyz;
vec4 nativeValue78=(v5).xxxx;o5.w=nativeValue78.w;
vec4 nativeValue79=(v5).yzwy;o6.xyz=nativeValue79.xyz;
vec4 nativeValue80=(v6).xxxx;o6.w=nativeValue80.w;
vec4 nativeValue81=((v5).wwww)+((v6).xxxx);r1.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue82.x;
vec4 nativeValue83=uintBitsToFloat((floatBitsToUint((r1).xxxx))|(floatBitsToUint((r1).yyyy)));r1.x=nativeValue83.x;
vec4 nativeValue84=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o7.xyzw=nativeValue84.xyzw;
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
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD7.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
