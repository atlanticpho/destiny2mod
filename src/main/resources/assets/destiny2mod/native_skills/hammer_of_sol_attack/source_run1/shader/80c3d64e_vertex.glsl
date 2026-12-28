#version 430
uniform vec4 C_cb0[115];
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
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=((C_cb0[9]).yyyy)*((C_cb0[114]).xxxx);r0.x=nativeValue0.x;
vec4 nativeValue1=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v1).wwww))*0xffffffffu);r0.y=nativeValue1.y;
vec4 nativeValue2=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue2.x;
vec4 nativeValue3=(r0).xxxx;o0.z=nativeValue3.z;
vec4 nativeValue4=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue4.x;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue5.w;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue6.w;
vec4 nativeValue7=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[100]).xxxx);r0.y=nativeValue7.y;
vec4 nativeAngle8=(r0).yyyy;
vec4 nativeValue8=sin(nativeAngle8);r3.x=nativeValue8.x;
vec4 nativeValue9=cos(nativeAngle8);r4.x=nativeValue9.x;
vec4 nativeValue10=fma((v5).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue10.yzw;
vec4 nativeValue11=((r0).yzwy)*((r4).xxxx);r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((C_cb0[101]).xyzx).xyz,((C_cb0[101]).xyzx).xyz));r3.y=nativeValue12.y;
vec4 nativeValue13=inversesqrt((r3).yyyy);r3.y=nativeValue13.y;
vec4 nativeValue14=((r3).yyyy)*((C_cb0[101]).xxyz);r3.yzw=nativeValue14.yzw;
vec4 nativeValue15=((r3).yzwy)*((r3).xxxx);r3.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).wwyz)*(-((r3).yyzx));r4.yzw=nativeValue16.yzw;
vec4 nativeValue17=fma((r0).zwyz,-((r3).zxyz),-((r4).yzwy));r5.xyz=nativeValue17.xyz;
vec4 nativeValue18=vec4(dot(((r0).yzwy).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue18.y;
vec4 nativeValue19=-((r0).yyyy);r5.w=nativeValue19.w;
vec4 nativeValue20=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue20.xyzw;
vec4 nativeValue21=((r2).yyzx)*((r3).zzxy);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=fma((r3).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue22.yzw;
vec4 nativeValue23=fma((r4).xxxx,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=fma((r2).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=fma((r0).yyzw,uintBitsToFloat(uvec4(0x00000000u,0x3e851eb8u,0x3e851eb8u,0x3e851eb8u)),uintBitsToFloat(uvec4(0x00000000u,0xbe19999au,0x00000000u,0x00000000u)));r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r0).yyzw)*(uintBitsToFloat(uvec4(0x00000000u,0x3fc00000u,0x3fc00000u,0x3f800000u)));r0.yzw=nativeValue26.yzw;
vec4 nativeValue27=((v2).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue27.x;
vec4 nativeAngle28=(r2).xxxx;
vec4 nativeValue28=sin(nativeAngle28);r2.x=nativeValue28.x;
vec4 nativeValue29=cos(nativeAngle28);r5.x=nativeValue29.x;
vec4 nativeValue30=((r0).yzwy)*((r5).xxxx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue31.xyz;
vec4 nativeValue32=((r0).zwyy)*(-((r2).zxzx));r6.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=fma(-((r0).wyzw),-((r2).zzxz),(r6).xyzx);r7.xyz=nativeValue33.xyz;
vec4 nativeValue34=-((r6).wwww);r7.w=nativeValue34.w;
vec4 nativeValue35=((r1).xyzw)+((r7).xyzw);r1.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=((r1).yyzx)*((r2).zzxz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((r2).zzzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue37.yzw;
vec4 nativeValue38=fma((r5).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue38.yzw;
vec4 nativeValue39=fma((r1).wwww,(r2).xxzz,(r0).yyzw);r0.yzw=nativeValue39.yzw;
vec4 nativeValue40=((r0).yyzw)+((v2).xxyz);r0.yzw=nativeValue40.yzw;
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
vec4 nativeValue52=(v7).xyzx;r6.xyz=nativeValue52.xyz;
vec4 nativeValue53=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue53.w;
vec4 nativeValue54=(-((r3).yyzx))*((v7).zzxy);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=fma((v7).yzxy,-((r3).zxyz),-((r0).yzwy));r7.xyz=nativeValue55.xyz;
vec4 nativeValue56=vec4(dot(((v7).xyzx).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue56.y;
vec4 nativeValue57=-((r0).yyyy);r7.w=nativeValue57.w;
vec4 nativeValue58=fma((r4).xxxx,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=((r3).zzxy)*((r6).yyzx);r0.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((r3).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((r4).xxxx,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue61.yzw;
vec4 nativeValue62=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue62.yzw;
vec4 nativeValue63=((r0).yzwy)*((r5).xxxx);r3.xyz=nativeValue63.xyz;
vec4 nativeValue64=(-((r2).zxzx))*((r0).zwyy);r4.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma(-((r0).wyzw),-((r2).zzxz),(r4).xyzx);r6.xyz=nativeValue65.xyz;
vec4 nativeValue66=-((r4).wwww);r6.w=nativeValue66.w;
vec4 nativeValue67=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue67.w;
vec4 nativeValue68=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue68.xyzw;
vec4 nativeValue69=((r2).zzxz)*((r3).yyzx);r0.yzw=nativeValue69.yzw;
vec4 nativeValue70=fma((r2).zzzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r5).xxxx,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r3).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue74.xyz;
vec4 nativeValue75=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue75.xyz;
vec4 nativeValue76=(v4).yyyy;o1.w=nativeValue76.w;
vec4 nativeValue77=(v0).xyzw;o3.xyzw=nativeValue77.xyzw;
vec4 nativeValue78=(v3).xywx;o4.xyz=nativeValue78.xyz;
vec4 nativeValue79=(v4).xxxx;o4.w=nativeValue79.w;
vec4 nativeValue80=uintBitsToFloat(uvec4(lessThan((v4).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue80.y;
vec4 nativeValue81=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue81.x;
vec4 nativeValue82=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o5.xyzw=nativeValue82.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyz=(Attribute_POSITION0).xyz;v6.xy=(Attribute_POSITION1).xy;v7.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,o0,o1,o2,o3,o4,o5);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD5.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;gl_Position=vec4(o5.x,-o5.y,2.0*o5.z-o5.w,o5.w);}
