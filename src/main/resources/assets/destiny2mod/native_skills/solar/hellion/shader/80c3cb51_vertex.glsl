#version 430
uniform vec4 C_cb0[128];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=((v2).xxxx)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue8.z;
vec4 nativeValue9=fract((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=fma(-((r0).zzzz),uintBitsToFloat(uvec4(0x41400000u,0x41400000u,0x41400000u,0x41400000u)),uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0xbf000000u)));r0.w=nativeValue10.w;
vec4 nativeValue11=(-((r0).zzzz))+((C_cb0[115]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).xxxx,uintBitsToFloat(uvec4(0x40000000u,0x40000000u,0x40000000u,0x40000000u)),(r0).wwww);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(sourceMin((r0).yyyy,(r0).xxxx));r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[18]).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((C_cb0[127]).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue19.y;
vec4 nativeValue20=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue20.x;
vec4 nativeValue21=(r0).xxxx;o0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue22.x;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue23.w;
vec4 nativeValue24=fma((v5).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r0).yyzw)*((v3).yyyy);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((v3).wwww,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r2.x=nativeValue26.x;
vec4 nativeValue27=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue27.x;
vec4 nativeAngle28=(r2).xxxx;
vec4 nativeValue28=sin(nativeAngle28);r2.x=nativeValue28.x;
vec4 nativeValue29=cos(nativeAngle28);r3.x=nativeValue29.x;
vec4 nativeValue30=((r0).yzwy)*((r3).xxxx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).zwyy)*(-((r2).zxzx));r4.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma(-((r0).wyzw),-((r2).zzxz),(r4).xyzx);r5.xyz=nativeValue33.xyz;
vec4 nativeValue34=-((r4).wwww);r5.w=nativeValue34.w;
vec4 nativeValue35=((r1).xyzw)+((r5).xyzw);r1.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r1).yyzx)*((r2).zzxz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r2).zzzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r3).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r1).wwww,(r2).xxzz,(r0).yyzw);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)+((v1).xxyz);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue42.xyz;
vec4 nativeValue43=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue45.xyzw;
vec4 nativeValue46=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=(r1).wwww;o0.w=nativeValue50.w;
vec4 nativeValue51=fma((v6).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue51.xy;
vec4 nativeValue52=(v7).xyzx;r4.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue53.w;
vec4 nativeValue54=(-((r2).zxzx))*((v7).yzxx);r5.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma(-((v7).zxyz),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue55.xyz;
vec4 nativeValue56=-((r5).wwww);r6.w=nativeValue56.w;
vec4 nativeValue57=fma((r3).xxxx,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=((r2).zzxz)*((r4).yyzx);r0.yzw=nativeValue58.yzw;
vec4 nativeValue59=fma((r2).zzzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue62.xyz;
vec4 nativeValue63=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue63.xyz;
vec4 nativeValue64=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue64.xyz;
vec4 nativeValue65=(v2).yzwy;o3.xyz=nativeValue65.xyz;
vec4 nativeValue66=(v3).xxxx;o3.w=nativeValue66.w;
vec4 nativeValue67=(v3).yzyy;o4.xy=nativeValue67.xy;
vec4 nativeValue68=uintBitsToFloat(uvec4(lessThan((v3).zzzz,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue68.y;
vec4 nativeValue69=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue69.x;
vec4 nativeValue70=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o5.xyzw=nativeValue70.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v5.xyz=(Attribute_POSITION0).xyz;v6.xy=(Attribute_POSITION1).xy;v7.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xy=o4.xy;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
