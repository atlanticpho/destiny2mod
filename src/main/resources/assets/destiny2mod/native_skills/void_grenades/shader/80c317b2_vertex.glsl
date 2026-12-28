#version 430
uniform vec4 C_cb0[118];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6,r7;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=((r0).xxxx)+(uintBitsToFloat(uvec4(0xbf800000u,0xbf800000u,0xbf800000u,0xbf800000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=sourceSat(sourceMin((r0).xxxx,(r0).yyyy));r0.x=nativeValue9.x;
vec4 nativeValue10=((r0).xxxx)*((C_cb0[12]).yyyy);r0.x=nativeValue10.x;
vec4 nativeValue11=((r0).xxxx)*((C_cb0[117]).xxxx);r0.x=nativeValue11.x;
vec4 nativeValue12=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r0.y=nativeValue12.y;
vec4 nativeValue13=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue13.x;
vec4 nativeValue14=(r0).xxxx;o0.z=nativeValue14.z;
vec4 nativeValue15=uintBitsToFloat(uvec4(lessThan((r0).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue15.x;
vec4 nativeValue16=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue16.w;
vec4 nativeValue17=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r2.w=nativeValue17.w;
vec4 nativeValue18=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[112]).xxxx);r0.y=nativeValue18.y;
vec4 nativeAngle19=(r0).yyyy;
vec4 nativeValue19=sin(nativeAngle19);r3.x=nativeValue19.x;
vec4 nativeValue20=cos(nativeAngle19);r4.x=nativeValue20.x;
vec4 nativeValue21=fma((v4).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue21.yzw;
vec4 nativeValue22=((r0).yzwy)*((r4).xxxx);r2.xyz=nativeValue22.xyz;
vec4 nativeValue23=vec4(dot(((C_cb0[113]).xyzx).xyz,((C_cb0[113]).xyzx).xyz));r3.y=nativeValue23.y;
vec4 nativeValue24=inversesqrt((r3).yyyy);r3.y=nativeValue24.y;
vec4 nativeValue25=((r3).yyyy)*((C_cb0[113]).xxyz);r3.yzw=nativeValue25.yzw;
vec4 nativeValue26=((r3).yzwy)*((r3).xxxx);r3.xyz=nativeValue26.xyz;
vec4 nativeValue27=((r0).wwyz)*(-((r3).yyzx));r4.yzw=nativeValue27.yzw;
vec4 nativeValue28=fma((r0).zwyz,-((r3).zxyz),-((r4).yzwy));r5.xyz=nativeValue28.xyz;
vec4 nativeValue29=vec4(dot(((r0).yzwy).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue29.y;
vec4 nativeValue30=-((r0).yyyy);r5.w=nativeValue30.w;
vec4 nativeValue31=((r2).xyzw)+((r5).xyzw);r2.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=((r2).yyzx)*((r3).zzxy);r0.yzw=nativeValue32.yzw;
vec4 nativeValue33=fma((r3).yyzx,(r2).zzxy,-((r0).yyzw));r0.yzw=nativeValue33.yzw;
vec4 nativeValue34=fma((r4).xxxx,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue34.yzw;
vec4 nativeValue35=fma((r2).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue35.yzw;
vec4 nativeValue36=((r0).yyzw)*((v2).zzzz);r0.yzw=nativeValue36.yzw;
vec4 nativeValue37=fma((v3).xxxx,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v1).wwww);r2.x=nativeValue37.x;
vec4 nativeValue38=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue38.x;
vec4 nativeAngle39=(r2).xxxx;
vec4 nativeValue39=sin(nativeAngle39);r2.x=nativeValue39.x;
vec4 nativeValue40=cos(nativeAngle39);r5.x=nativeValue40.x;
vec4 nativeValue41=((r0).yzwy)*((r5).xxxx);r1.xyz=nativeValue41.xyz;
vec4 nativeValue42=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue42.xyz;
vec4 nativeValue43=((r0).zwyy)*(-((r2).zxzx));r6.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=fma(-((r0).wyzw),-((r2).zzxz),(r6).xyzx);r7.xyz=nativeValue44.xyz;
vec4 nativeValue45=-((r6).wwww);r7.w=nativeValue45.w;
vec4 nativeValue46=((r1).xyzw)+((r7).xyzw);r1.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=((r1).yyzx)*((r2).zzxz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=fma((r2).zzzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=fma((r5).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((r1).wwww,(r2).xxzz,(r0).yyzw);r0.yzw=nativeValue50.yzw;
vec4 nativeValue51=((r0).yyzw)+((v1).xxyz);r0.yzw=nativeValue51.yzw;
vec4 nativeValue52=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue52.xyz;
vec4 nativeValue53=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue54.yzw;
vec4 nativeValue55=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue55.yzw;
vec4 nativeValue56=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue58.xyzw;
vec4 nativeValue59=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue59.xyz;
vec4 nativeValue60=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=(r1).wwww;o0.w=nativeValue61.w;
vec4 nativeValue62=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue62.xy;
vec4 nativeValue63=(v6).xyzx;r6.xyz=nativeValue63.xyz;
vec4 nativeValue64=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r6.w=nativeValue64.w;
vec4 nativeValue65=(-((r3).yyzx))*((v6).zzxy);r0.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((v6).yzxy,-((r3).zxyz),-((r0).yzwy));r7.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((v6).xyzx).xyz,(-((r3).xyzx)).xyz));r0.y=nativeValue67.y;
vec4 nativeValue68=-((r0).yyyy);r7.w=nativeValue68.w;
vec4 nativeValue69=fma((r4).xxxx,(r6).xyzw,(r7).xyzw);r6.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r3).zzxy)*((r6).yyzx);r0.yzw=nativeValue70.yzw;
vec4 nativeValue71=fma((r3).yyzx,(r6).zzxy,-((r0).yyzw));r0.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r4).xxxx,(r6).xxyz,(r0).yyzw);r0.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r6).wwww,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue73.yzw;
vec4 nativeValue74=((r0).yzwy)*((r5).xxxx);r3.xyz=nativeValue74.xyz;
vec4 nativeValue75=(-((r2).zxzx))*((r0).zwyy);r4.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=fma(-((r0).wyzw),-((r2).zzxz),(r4).xyzx);r6.xyz=nativeValue76.xyz;
vec4 nativeValue77=-((r4).wwww);r6.w=nativeValue77.w;
vec4 nativeValue78=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue78.w;
vec4 nativeValue79=((r3).xyzw)+((r6).xyzw);r3.xyzw=nativeValue79.xyzw;
vec4 nativeValue80=((r2).zzxz)*((r3).yyzx);r0.yzw=nativeValue80.yzw;
vec4 nativeValue81=fma((r2).zzzx,(r3).zzxy,-((r0).yyzw));r0.yzw=nativeValue81.yzw;
vec4 nativeValue82=fma((r5).xxxx,(r3).xxyz,(r0).yyzw);r0.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r3).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue83.yzw;
vec4 nativeValue84=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue84.xyz;
vec4 nativeValue85=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue85.xyz;
vec4 nativeValue86=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue86.xyz;
vec4 nativeValue87=(v2).yzwy;o3.xyz=nativeValue87.xyz;
vec4 nativeValue88=uintBitsToFloat(uvec4(lessThan((v2).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue88.y;
vec4 nativeValue89=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue89.x;
vec4 nativeValue90=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue90.xyzw;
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
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyz=o3.xyz;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
