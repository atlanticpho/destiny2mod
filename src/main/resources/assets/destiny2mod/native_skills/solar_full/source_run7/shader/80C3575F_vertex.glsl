#version 430
uniform vec4 C_cb0[114];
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
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=(C_cb1[0]).yyyy;r1.z=nativeValue1.z;
vec4 nativeValue2=(C_cb1[1]).yyyy;r1.x=nativeValue2.x;
vec4 nativeValue3=(C_cb1[2]).yyyy;r1.y=nativeValue3.y;
vec4 nativeValue4=(C_cb1[1]).zzzz;r2.y=nativeValue4.y;
vec4 nativeValue5=(C_cb1[2]).zzzz;r2.z=nativeValue5.z;
vec4 nativeValue6=(C_cb1[0]).zzzz;r2.x=nativeValue6.x;
vec4 nativeValue7=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[0]).xyzx).xyz));r3.y=nativeValue7.y;
vec4 nativeValue8=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[1]).xyzx).xyz));r3.z=nativeValue8.z;
vec4 nativeValue9=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((C_cb1[2]).xyzx).xyz));r3.x=nativeValue9.x;
vec4 nativeValue10=((r2).xyzx)*((r3).xyzx);r4.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((r2).zxyz,(r3).yzxy,-((r4).xyzx));r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r1.w=nativeValue12.w;
vec4 nativeValue13=inversesqrt((r1).wwww);r2.w=nativeValue13.w;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3a83126fu,0x3a83126fu,0x3a83126fu,0x3a83126fu)),(r1).wwww))*0xffffffffu);r1.w=nativeValue14.w;
vec4 nativeValue15=((r2).wwww)*((r2).xyzx);r2.xyz=nativeValue15.xyz;
vec4 nativeValue16=mix((r1).xyzx,(r2).xyzx,notEqual(floatBitsToUint((r1).wwww),uvec4(0u)));r1.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r1).xyzx)*((r3).xyzx);r2.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((r3).zxyz,(r1).yzxy,-((r2).xyzx));r2.xyz=nativeValue18.xyz;
vec4 nativeValue19=(r3).yyyy;r4.x=nativeValue19.x;
vec4 nativeValue20=(r3).zzzz;r5.x=nativeValue20.x;
vec4 nativeValue21=(r2).xxxx;r4.z=nativeValue21.z;
vec4 nativeValue22=(r1).zzzz;r4.y=nativeValue22.y;
vec4 nativeValue23=fma((v4).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r6.xyz=nativeValue23.xyz;
vec4 nativeValue24=((r6).xyzx)*((v2).wwww);r6.xyz=nativeValue24.xyz;
vec4 nativeValue25=vec4(dot(((r6).xyzx).xyz,((r4).xyzx).xyz));r7.x=nativeValue25.x;
vec4 nativeValue26=vec4(dot(((v6).xyzx).xyz,((r4).xyzx).xyz));r4.x=nativeValue26.x;
vec4 nativeValue27=(r1).xxxx;r5.y=nativeValue27.y;
vec4 nativeValue28=(r1).yyyy;r3.y=nativeValue28.y;
vec4 nativeValue29=(r2).yyyy;r5.z=nativeValue29.z;
vec4 nativeValue30=(r2).zzzz;r3.z=nativeValue30.z;
vec4 nativeValue31=vec4(dot(((r6).xyzx).xyz,((r5).xyzx).xyz));r7.y=nativeValue31.y;
vec4 nativeValue32=vec4(dot(((v6).xyzx).xyz,((r5).xyzx).xyz));r4.y=nativeValue32.y;
vec4 nativeValue33=vec4(dot(((r6).xyzx).xyz,((r3).xyzx).xyz));r7.z=nativeValue33.z;
vec4 nativeValue34=vec4(dot(((v6).xyzx).xyz,((r3).xyzx).xyz));r4.z=nativeValue34.z;
vec4 nativeValue35=((v1).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue35.x;
vec4 nativeAngle36=(r1).xxxx;
vec4 nativeValue36=sin(nativeAngle36);r1.x=nativeValue36.x;
vec4 nativeValue37=cos(nativeAngle36);r2.x=nativeValue37.x;
vec4 nativeValue38=((r7).xyzx)*((r2).xxxx);r0.xyz=nativeValue38.xyz;
vec4 nativeValue39=((r1).xxxx)*(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x00000000u)));r1.xyz=nativeValue39.xyz;
vec4 nativeValue40=(-((r1).zzyy))*((r7).yzxy);r3.xyzw=nativeValue40.xyzw;
vec4 nativeValue41=fma(-((r7).zxyz),-((r1).yzzy),(r3).xyzx);r5.xyz=nativeValue41.xyz;
vec4 nativeValue42=-((r3).wwww);r5.w=nativeValue42.w;
vec4 nativeValue43=((r0).xyzw)+((r5).xyzw);r0.xyzw=nativeValue43.xyzw;
vec4 nativeValue44=((r0).yyzx)*((r1).zzzy);r2.yzw=nativeValue44.yzw;
vec4 nativeValue45=fma((r1).yyzz,(r0).zzxy,-((r2).yyzw));r2.yzw=nativeValue45.yzw;
vec4 nativeValue46=fma((r2).xxxx,(r0).xyzx,(r2).yzwy);r0.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r0).wwww,(r1).zyzz,(r0).xyzx);r0.xyz=nativeValue47.xyz;
vec4 nativeValue48=((r0).xyzx)+((v1).xyzx);r0.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).yyyy)*((C_cb1[1]).xxyz);r2.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((C_cb1[0]).xyxz,(r0).xxxx,(r2).yzyw);r0.xyw=nativeValue50.xyw;
vec4 nativeValue51=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue51.xyz;
vec4 nativeValue52=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r0).yyyy)*((C_cb12[1]).xyzw);r3.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=fma((C_cb12[0]).xyzw,(r0).xxxx,(r3).xyzw);r3.xyzw=nativeValue54.xyzw;
vec4 nativeValue55=fma((C_cb12[2]).xyzw,(r0).zzzz,(r3).xyzw);r3.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue56.xyz;
vec4 nativeValue57=((r3).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue57.xyzw;
vec4 nativeValue58=(r0).wwww;o0.w=nativeValue58.w;
vec4 nativeValue59=((C_cb0[13]).yyyy)*((C_cb0[113]).xxxx);r1.w=nativeValue59.w;
vec4 nativeValue60=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v0).wwww))*0xffffffffu);r2.y=nativeValue60.y;
vec4 nativeValue61=mix((r1).wwww,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r2).yyyy),uvec4(0u)));r1.w=nativeValue61.w;
vec4 nativeValue62=(r1).wwww;o0.z=nativeValue62.z;
vec4 nativeValue63=uintBitsToFloat(uvec4(lessThan((r1).wwww,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.w=nativeValue63.w;
vec4 nativeValue64=fma((v5).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue64.xy;
vec4 nativeValue65=(-((r1).zzyy))*((r4).yzxy);r3.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=fma(-((r4).zxyz),-((r1).yzzy),(r3).xyzx);r5.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r4).xyzx)*((r2).xxxx);r4.xyz=nativeValue67.xyz;
vec4 nativeValue68=-((r3).wwww);r5.w=nativeValue68.w;
vec4 nativeValue69=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue69.w;
vec4 nativeValue70=((r4).xyzw)+((r5).xyzw);r3.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=((r1).zzzy)*((r3).yyzx);r2.yzw=nativeValue71.yzw;
vec4 nativeValue72=fma((r1).yyzz,(r3).zzxy,-((r2).yyzw));r2.yzw=nativeValue72.yzw;
vec4 nativeValue73=fma((r2).xxxx,(r3).xyzx,(r2).yzwy);r2.xyz=nativeValue73.xyz;
vec4 nativeValue74=fma((r3).wwww,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue74.xyz;
vec4 nativeValue75=((r1).yyyy)*((C_cb1[1]).xyzx);r2.xyz=nativeValue75.xyz;
vec4 nativeValue76=fma((C_cb1[0]).xyzx,(r1).xxxx,(r2).xyzx);r2.xyz=nativeValue76.xyz;
vec4 nativeValue77=fma((C_cb1[2]).xyzx,(r1).zzzz,(r2).xyzx);o1.xyz=nativeValue77.xyz;
vec4 nativeValue78=(v3).yyyy;o1.w=nativeValue78.w;
vec4 nativeValue79=(v2).yzwy;o3.xyz=nativeValue79.xyz;
vec4 nativeValue80=(v3).xxxx;o3.w=nativeValue80.w;
vec4 nativeValue81=uintBitsToFloat(uvec4(lessThan((v3).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue81.x;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r1).xxxx))|(floatBitsToUint((r1).wwww)));r1.x=nativeValue82.x;
vec4 nativeValue83=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o4.xyzw=nativeValue83.xyzw;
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
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyz=(Attribute_POSITION0).xyz;v5.xy=(Attribute_POSITION1).xy;v6.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD4.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
