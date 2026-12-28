#version 430
uniform vec4 C_cb0[116];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6){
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
vec4 nativeValue8=((v1).yyyy)*((C_cb1[1]).yzxy);r0.xyz=nativeValue8.xyz;
vec4 nativeValue9=fma((C_cb1[0]).yzxy,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue9.xyz;
vec4 nativeValue10=fma((C_cb1[2]).yzxy,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue10.xyz;
vec4 nativeValue11=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.w=nativeValue11.w;
vec4 nativeValue12=inversesqrt((r0).wwww);r0.w=nativeValue12.w;
vec4 nativeValue13=((r0).wwww)*((r0).xyzx);r0.xyz=nativeValue13.xyz;
vec4 nativeValue14=((v2).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((C_cb1[0]).xyzx,(v2).xxxx,(r1).xyzx);r1.xyz=nativeValue15.xyz;
vec4 nativeValue16=fma((C_cb1[2]).xyzx,(v2).zzzz,(r1).xyzx);r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)+((C_cb1[3]).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=(-((r1).xyzx))+((C_cb12[7]).xyzx);r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.w=nativeValue19.w;
vec4 nativeValue20=inversesqrt((r0).wwww);r0.w=nativeValue20.w;
vec4 nativeValue21=((r0).wwww)*((r2).xyzx);r2.xyz=nativeValue21.xyz;
vec4 nativeValue22=((r0).xyzx)*((r2).zxyz);r3.xyz=nativeValue22.xyz;
vec4 nativeValue23=fma((r2).yzxy,(r0).yzxy,-((r3).xyzx));r3.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((r0).zxyz).xyz,((r2).xyzx).xyz));r0.x=nativeValue24.x;
vec4 nativeValue25=log2(abs((r0).xxxx));r0.x=nativeValue25.x;
vec4 nativeValue26=((r0).xxxx)*(uintBitsToFloat(uvec4(0x40200000u,0x40200000u,0x40200000u,0x40200000u)));r0.x=nativeValue26.x;
vec4 nativeValue27=exp2((r0).xxxx);r0.x=nativeValue27.x;
vec4 nativeValue28=vec4(dot(((r3).xyzx).xyz,((r3).xyzx).xyz));r0.y=nativeValue28.y;
vec4 nativeValue29=inversesqrt((r0).yyyy);r0.y=nativeValue29.y;
vec4 nativeValue30=((r0).yyyy)*((r3).xxyz);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=((r2).yzxy)*((r0).wyzw);r3.xyz=nativeValue31.xyz;
vec4 nativeValue32=fma((r0).zwyz,(r2).zxyz,-((r3).xyzx));r3.xyz=nativeValue32.xyz;
vec4 nativeValue33=((r0).yyzw)*((C_cb0[11]).wwww);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=(r2).xyzx;o1.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r3).xyzx)*((C_cb0[11]).wwww);r2.xyz=nativeValue35.xyz;
vec4 nativeValue36=((v4).zzzz)+(uintBitsToFloat(uvec4(0xbf400000u,0xbf400000u,0xbf400000u,0xbf400000u)));r1.w=nativeValue36.w;
vec4 nativeValue37=fma((r0).xxxx,(r1).wwww,uintBitsToFloat(uvec4(0x3f400000u,0x3f400000u,0x3f400000u,0x3f400000u)));r3.y=nativeValue37.y;
vec4 nativeValue38=(v4).zzzz;r3.x=nativeValue38.x;
vec4 nativeValue39=((r3).xyxx)*((C_cb0[10]).yxyy);r3.xy=nativeValue39.xy;
vec4 nativeValue40=vec4(floatBitsToInt(uintBitsToFloat(floatBitsToUint((v6).xxxx))));r0.x=nativeValue40.x;
vec4 nativeValue41=((r0).xxxx)+(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r0.x=nativeValue41.x;
vec4 nativeValue42=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3e800000u,0x3e800000u,0x3e800000u,0x3e800000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.x=nativeValue42.x;
vec4 nativeValue43=roundEven((r0).xxxx);r0.x=nativeValue43.x;
vec4 nativeValue44=intBitsToFloat(sourceFtoi((r0).xxxx));r0.x=nativeValue44.x;
vec4 nativeValue45=uintBitsToFloat((floatBitsToUint((r0).xxxx))<<(floatBitsToUint(uintBitsToFloat(uvec4(0x00000002u,0x00000002u,0x00000002u,0x00000002u)))&uvec4(31u)));r0.x=nativeValue45.x;
vec4 nativeValue46=uintBitsToFloat(((uvec4(0u)-floatBitsToUint((r0).xxxx)))+(floatBitsToUint((v6).xxxx)));r0.x=nativeValue46.x;
vec4 nativeValue47=(x0[int(floatBitsToInt(r0).x) + 0]).xxxy;r3.zw=nativeValue47.zw;
vec4 nativeValue48=(x1[int(floatBitsToInt(r0).x) + 0]).xyxx;o0.xy=nativeValue48.xy;
vec4 nativeValue49=((r3).xyxx)*((r3).wzww);r3.xy=nativeValue49.xy;
vec4 nativeAngle50=(v3).zzzz;
vec4 nativeValue50=sin(nativeAngle50);r0.x=nativeValue50.x;
vec4 nativeValue51=cos(nativeAngle50);r4.x=nativeValue51.x;
vec4 nativeValue52=((r0).xxxx)*((r3).xxxy);r3.zw=nativeValue52.zw;
vec4 nativeValue53=fma((r3).yyyy,(r4).xxxx,-((r3).zzzz));r0.x=nativeValue53.x;
vec4 nativeValue54=fma((r3).xxxx,(r4).xxxx,(r3).wwww);r1.w=nativeValue54.w;
vec4 nativeValue55=fma((r2).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r0).yzwy,(r1).wwww,(r1).xyzx);r0.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r1.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue60.xyz;
vec4 nativeValue61=((r1).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=(r0).wwww;o0.w=nativeValue62.w;
vec4 nativeValue63=((C_cb0[11]).xxxx)*((C_cb0[115]).xxxx);r1.x=nativeValue63.x;
vec4 nativeValue64=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r1.y=nativeValue64.y;
vec4 nativeValue65=mix((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.x=nativeValue65.x;
vec4 nativeValue66=(r1).xxxx;o0.z=nativeValue66.z;
vec4 nativeValue67=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue67.x;
vec4 nativeValue68=(v0).xyzw;o3.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=(v3).xyxx;o4.xy=nativeValue69.xy;
vec4 nativeValue70=(v4).xxxy;o4.zw=nativeValue70.zw;
vec4 nativeValue71=(v4).wwww;o5.x=nativeValue71.x;
vec4 nativeValue72=(v5).xxxx;o5.y=nativeValue72.y;
vec4 nativeValue73=uintBitsToFloat(uvec4(lessThan((v4).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue73.y;
vec4 nativeValue74=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue74.x;
vec4 nativeValue75=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o6.xyzw=nativeValue75.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.x=(uintBitsToFloat(uvec4(uint(gl_VertexID)))).x;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,o0,o1,o2,o3,o4,o5,o6);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xy=o5.xy;gl_Position=vec4(o6.x,-o6.y,2.0*o6.z-o6.w,o6.w);}
