#version 430
uniform vec4 C_cb0[130];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,vec4 v17,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11){
vec4 r0,r1,r2,r3,r4,r5;
vec4 nativeValue0=((v4).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v4).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v4).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=(-((r0).xyzx))+((C_cb12[7]).xyzx);r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot(((r0).xyzx).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=sqrt((r0).xxxx);r0.x=nativeValue6.x;
vec4 nativeValue7=(-((r0).xxxx))+(uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0x461c4000u,0x461c4000u)));r0.y=nativeValue7.y;
vec4 nativeValue8=((v5).wwww)*(uintBitsToFloat(uvec4(0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u,0x3e8f5c29u)));r0.z=nativeValue8.z;
vec4 nativeValue9=fract((r0).zzzz);r0.z=nativeValue9.z;
vec4 nativeValue10=fma(-((r0).zzzz),uintBitsToFloat(uvec4(0x3fffffeeu,0x3fffffeeu,0x3fffffeeu,0x3fffffeeu)),uintBitsToFloat(uvec4(0xc0000000u,0xc0000000u,0xc0000000u,0xc0000000u)));r0.w=nativeValue10.w;
vec4 nativeValue11=(-((r0).zzzz))+((C_cb0[107]).xxxx);r0.z=nativeValue11.z;
vec4 nativeValue12=((r0).zzzz)+(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.z=nativeValue12.z;
vec4 nativeValue13=sourceSat(((r0).zzzz)*(uintBitsToFloat(uvec4(0x40555554u,0x40555554u,0x40555554u,0x40555554u))));r0.z=nativeValue13.z;
vec4 nativeValue14=fma((r0).xxxx,uintBitsToFloat(uvec4(0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu,0x3eaaaa9fu)),(r0).wwww);r0.x=nativeValue14.x;
vec4 nativeValue15=sourceSat(sourceMin((r0).yyyy,(r0).xxxx));r0.x=nativeValue15.x;
vec4 nativeValue16=((r0).zzzz)*((r0).xxxx);r0.x=nativeValue16.x;
vec4 nativeValue17=((r0).xxxx)*((C_cb0[9]).yyyy);r0.x=nativeValue17.x;
vec4 nativeValue18=((r0).xxxx)*((C_cb0[129]).xxxx);r0.x=nativeValue18.x;
vec4 nativeValue19=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v3).wwww))*0xffffffffu);r0.y=nativeValue19.y;
vec4 nativeValue20=mix((r0).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).yyyy),uvec4(0u)));r0.x=nativeValue20.x;
vec4 nativeValue21=(r0).xxxx;o0.z=nativeValue21.z;
vec4 nativeValue22=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue22.w;
vec4 nativeValue23=fma((v13).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r0.yzw=nativeValue23.yzw;
vec4 nativeValue24=((r0).yyzw)*((v10).yyyy);r0.yzw=nativeValue24.yzw;
vec4 nativeValue25=((r0).yyzw)*((v6).xxyz);r0.yzw=nativeValue25.yzw;
vec4 nativeValue26=fma((v11).yyyy,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v4).wwww);r2.x=nativeValue26.x;
vec4 nativeValue27=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r2.x=nativeValue27.x;
vec4 nativeAngle28=(r2).xxxx;
vec4 nativeValue28=sin(nativeAngle28);r2.x=nativeValue28.x;
vec4 nativeValue29=cos(nativeAngle28);r3.x=nativeValue29.x;
vec4 nativeValue30=((r0).yzwy)*((r3).xxxx);r1.xyz=nativeValue30.xyz;
vec4 nativeValue31=vec4(dot(((v5).xyzx).xyz,((v5).xyzx).xyz));r2.y=nativeValue31.y;
vec4 nativeValue32=inversesqrt((r2).yyyy);r2.y=nativeValue32.y;
vec4 nativeValue33=((r2).yyyy)*((v5).xxyz);r2.yzw=nativeValue33.yzw;
vec4 nativeValue34=((r2).yzwy)*((r2).xxxx);r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r0).wwyz)*(-((r2).yyzx));r3.yzw=nativeValue35.yzw;
vec4 nativeValue36=fma((r0).zwyz,-((r2).zxyz),-((r3).yzwy));r4.xyz=nativeValue36.xyz;
vec4 nativeValue37=vec4(dot(((r0).yzwy).xyz,(-((r2).xyzx)).xyz));r0.y=nativeValue37.y;
vec4 nativeValue38=-((r0).yyyy);r4.w=nativeValue38.w;
vec4 nativeValue39=((r1).xyzw)+((r4).xyzw);r1.xyzw=nativeValue39.xyzw;
vec4 nativeValue40=((r1).yyzx)*((r2).zzxy);r0.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r2).yyzx,(r1).zzxy,-((r0).yyzw));r0.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r3).xxxx,(r1).xxyz,(r0).yyzw);r0.yzw=nativeValue42.yzw;
vec4 nativeValue43=fma((r1).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue43.yzw;
vec4 nativeValue44=((r0).yyzw)+((v4).xxyz);r0.yzw=nativeValue44.yzw;
vec4 nativeValue45=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((C_cb1[0]).xyzx,(r0).yyyy,(r1).xyzx);r1.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((C_cb1[2]).xxyz,(r0).wwww,(r1).xxyz);r0.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r0).yyzw)+((C_cb1[3]).xxyz);r0.yzw=nativeValue48.yzw;
vec4 nativeValue49=((r0).zzzz)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=fma((C_cb12[0]).xyzw,(r0).yyyy,(r1).xyzw);r1.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=fma((C_cb12[2]).xyzw,(r0).wwww,(r1).xyzw);r1.xyzw=nativeValue51.xyzw;
vec4 nativeValue52=(-((r0).yzwy))+((C_cb12[7]).xyzx);o2.xyz=nativeValue52.xyz;
vec4 nativeValue53=((r1).xyzw)+((C_cb12[3]).xyzw);r1.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=(r1).wwww;o0.w=nativeValue54.w;
vec4 nativeValue55=fma((v14).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue55.xy;
vec4 nativeValue56=(-((r2).yyzx))*((v15).zzxy);r0.yzw=nativeValue56.yzw;
vec4 nativeValue57=fma((v15).yzxy,-((r2).zxyz),-((r0).yzwy));r4.xyz=nativeValue57.xyz;
vec4 nativeValue58=(v15).xyzx;r5.xyz=nativeValue58.xyz;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue59.w;
vec4 nativeValue60=vec4(dot(((v15).xyzx).xyz,(-((r2).xyzx)).xyz));r0.y=nativeValue60.y;
vec4 nativeValue61=-((r0).yyyy);r4.w=nativeValue61.w;
vec4 nativeValue62=fma((r3).xxxx,(r5).xyzw,(r4).xyzw);r4.xyzw=nativeValue62.xyzw;
vec4 nativeValue63=((r2).zzxy)*((r4).yyzx);r0.yzw=nativeValue63.yzw;
vec4 nativeValue64=fma((r2).yyzx,(r4).zzxy,-((r0).yyzw));r0.yzw=nativeValue64.yzw;
vec4 nativeValue65=fma((r3).xxxx,(r4).xxyz,(r0).yyzw);r0.yzw=nativeValue65.yzw;
vec4 nativeValue66=fma((r4).wwww,(r2).xxyz,(r0).yyzw);r0.yzw=nativeValue66.yzw;
vec4 nativeValue67=((r0).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue67.xyz;
vec4 nativeValue68=fma((C_cb1[0]).xyzx,(r0).yyyy,(r2).xyzx);r2.xyz=nativeValue68.xyz;
vec4 nativeValue69=fma((C_cb1[2]).xyzx,(r0).wwww,(r2).xyzx);o1.xyz=nativeValue69.xyz;
vec4 nativeValue70=(v0).xyzw;o3.xyzw=nativeValue70.xyzw;
vec4 nativeValue71=(v1).xyzw;o4.xyzw=nativeValue71.xyzw;
vec4 nativeValue72=(v2).xyzw;o5.xyzw=nativeValue72.xyzw;
vec4 nativeValue73=(v7).xyzx;o6.xyz=nativeValue73.xyz;
vec4 nativeValue74=(v6).wwww;o6.w=nativeValue74.w;
vec4 nativeValue75=(v8).xyzw;o7.xyzw=nativeValue75.xyzw;
vec4 nativeValue76=(v9).xyxz;o8.xyw=nativeValue76.xyw;
vec4 nativeValue77=(v7).wwww;o8.z=nativeValue77.z;
vec4 nativeValue78=(v9).wwww;o9.x=nativeValue78.x;
vec4 nativeValue79=(v10).xxyz;o9.yzw=nativeValue79.yzw;
vec4 nativeValue80=(v10).wwww;o10.x=nativeValue80.x;
vec4 nativeValue81=(v11).xxxx;o10.y=nativeValue81.y;
vec4 nativeValue82=((v10).zzzz)+((v10).wwww);r0.y=nativeValue82.y;
vec4 nativeValue83=uintBitsToFloat(uvec4(lessThan((r0).xyxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x00000000u,0x00000000u))))*0xffffffffu);r0.xy=nativeValue83.xy;
vec4 nativeValue84=uintBitsToFloat((floatBitsToUint((r0).yyyy))|(floatBitsToUint((r0).xxxx)));r0.x=nativeValue84.x;
vec4 nativeValue85=mix((r1).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o11.xyzw=nativeValue85.xyzw;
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
in vec4 Attribute_TEXCOORD10;
in vec4 Attribute_TEXCOORD11;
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
out vec4 Native_TEXCOORD7;
out vec4 Native_TEXCOORD8;
out vec4 Native_TEXCOORD9;
out vec4 Native_TEXCOORD10;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 v17;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v10.xyzw=(Attribute_TEXCOORD10).xyzw;v11.xyzw=(Attribute_TEXCOORD11).xyzw;v13.xyz=(Attribute_POSITION0).xyz;v14.xy=(Attribute_POSITION1).xy;v15.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,v17,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xy=o10.xy;gl_Position=vec4(o11.x,-o11.y,2.0*o11.z-o11.w,o11.w);}
