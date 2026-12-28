#version 430
uniform vec4 C_cb0[124];
uniform vec4 C_cb12[8];
uniform vec4 C_cb1[7];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=((v2).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v2).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v2).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[123]).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v1).wwww))*0xffffffffu);r0.y=nativeValue12.y;
vec4 nativeValue13=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(r0).xxxx;o0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue15.w;
vec4 nativeValue16=fma((v7).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue16.yzw;
vec4 nativeValue17=((r0).yyzw)*((v3).xxyz);r0.yzw=nativeValue17.yzw;
vec4 nativeValue18=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3f0ccccdu,0x3f0ccccdu,0x3f0ccccdu)));r0.yzw=nativeValue18.yzw;
vec4 nativeValue19=fma((v6).zzzz,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v2).wwww);r2.x=nativeValue19.x;
vec4 nativeValue20=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue20.x;
vec4 nativeAngle21=(r2).xxxx;
vec4 nativeValue21=sin(nativeAngle21);r2.x=nativeValue21.x;
vec4 nativeValue22=cos(nativeAngle21);r3.x=nativeValue22.x;
vec4 nativeValue23=((r0).yzwy)*((r3).xxxx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f3504f3u,0x3f3504f3u,0x00000000u,0x00000000u)));r2.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r0).wwyz)*(-((r2).yyzy));r3.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((r0).zwyz,-((r2).zyyz),-((r3).yzwy));r4.xyz=nativeValue26.xyz;
vec4 nativeValue27=vec4(dot(((r0).yzyy).xy,(-((r2).yyyy)).xy));r0.y=nativeValue27.y;
vec4 nativeValue28=-((r0).yyyy);r4.w=nativeValue28.w;
vec4 nativeValue29=((r1).xyzw)+((r4).xyzw);r1.xyzw=nativeValue29.xyzw;
vec4 nativeValue30=((r1).yyzx)*((r2).zzyy);r0.yzw=nativeValue30.yzw;
vec4 nativeValue31=fma((r2).yyzy,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue31.yzw;
vec4 nativeValue32=fma((r3).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r1).wwww,(r2).yyyz,(r0).yyzw);r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r0).yyzw)+((v2).xxyz);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue41.xyzw;
vec4 nativeValue42=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=(r1).wwww;o0.w=nativeValue44.w;
vec4 nativeValue45=fma((v8).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue45.xy;
vec4 nativeValue46=(v9).xyzx;r4.xyz=nativeValue46.xyz;
vec4 nativeValue47=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue47.w;
vec4 nativeValue48=(-((r2).yyzy))*((v9).zzxy);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((v9).yzxy,-((r2).zyyz),-((r0).yzwy));r5.xyz=nativeValue49.xyz;
vec4 nativeValue50=vec4(dot(((v9).xyxx).xy,(-((r2).yyyy)).xy));r0.y=nativeValue50.y;
vec4 nativeValue51=-((r0).yyyy);r5.w=nativeValue51.w;
vec4 nativeValue52=fma((r3).xxxx,(r4).xyzw,(r5).xyzw);r4.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r2).zzyy)*((r4).yyzx);r0.yzw=nativeValue53.yzw;
vec4 nativeValue54=fma((r2).yyzy,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue57.xyz;
vec4 nativeValue58=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue58.xyz;
vec4 nativeValue59=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue59.xyz;
vec4 nativeValue60=(v0).xyzw;o3.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=(v4).xyzw;o4.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=(v5).xyzw;o5.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=(v6).xyxx;o6.xy=nativeValue63.xy;
vec4 nativeValue64=((v5).wwww)+((v6).xxxx);r0.y=nativeValue64.y;
vec4 nativeValue65=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue65.xy;
vec4 nativeValue66=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue66.x;
vec4 nativeValue67=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o7.xyzw=nativeValue67.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_TEXCOORD6;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyz=(Attribute_POSITION0).xyz;v8.xy=(Attribute_POSITION1).xy;v9.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xy=o6.xy;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
