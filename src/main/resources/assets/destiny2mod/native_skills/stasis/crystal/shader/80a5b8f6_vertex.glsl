#version 430
uniform vec4 C_cb0[109];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=((v1).yyyy)*((C_cb1[1]).xyzx);r0.xyz=nativeValue0.xyz;
vec4 nativeValue1=fma((C_cb1[0]).xyzx,(v1).xxxx,(r0).xyzx);r0.xyz=nativeValue1.xyz;
vec4 nativeValue2=fma((C_cb1[2]).xyzx,(v1).zzzz,(r0).xyzx);r0.xyz=nativeValue2.xyz;
vec4 nativeValue3=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue3.xyz;
vec4 nativeValue4=((r0).xyzx)+(-((C_cb12[7]).xyzx));r0.xyz=nativeValue4.xyz;
vec4 nativeValue5=vec4(dot((-((C_cb12[6]).xyzx)).xyz,((r0).xyzx).xyz));r0.x=nativeValue5.x;
vec4 nativeValue6=((v4).wwww)*(uintBitsToFloat(uvec4(0x44dc0000u,0x44dc0000u,0x44dc0000u,0x44dc0000u)));r0.y=nativeValue6.y;
vec4 nativeValue7=((r0).xxxx)/((r0).yyyy);r0.x=nativeValue7.x;
vec4 nativeValue8=sourceMax((r0).xxxx,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)));r0.x=nativeValue8.x;
vec4 nativeValue9=((r0).xxxx)*((r0).xxxx);r0.y=nativeValue9.y;
vec4 nativeValue10=((r0).xxxx)*((v4).wwww);r0.x=nativeValue10.x;
vec4 nativeValue11=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((r0).yyyy);r0.y=nativeValue11.y;
vec4 nativeValue12=((r0).yyyy)*((C_cb0[1]).zzzz);r0.y=nativeValue12.y;
vec4 nativeValue13=((r0).yyyy)*((C_cb0[108]).xxxx);r0.y=nativeValue13.y;
vec4 nativeValue14=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v2).wwww))*0xffffffffu);r0.z=nativeValue14.z;
vec4 nativeValue15=mix((r0).yyyy,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r0).zzzz),uvec4(0u)));r0.y=nativeValue15.y;
vec4 nativeValue16=(r0).yyyy;o0.z=nativeValue16.z;
vec4 nativeValue17=uintBitsToFloat(uvec4(lessThan((r0).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.y=nativeValue17.y;
vec4 nativeValue18=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r1.w=nativeValue18.w;
vec4 nativeValue19=(uintBitsToFloat(uvec4(0x40490625u,0x40490625u,0x40490625u,0x40490625u)))*((C_cb0[101]).xxxx);r0.z=nativeValue19.z;
vec4 nativeAngle20=(r0).zzzz;
vec4 nativeValue20=sin(nativeAngle20);r2.x=nativeValue20.x;
vec4 nativeValue21=cos(nativeAngle20);r3.x=nativeValue21.x;
vec4 nativeValue22=fma((v9).xxyz,(C_cb1[4]).xxyz,(C_cb1[5]).xxyz);r2.yzw=nativeValue22.yzw;
vec4 nativeValue23=((r2).yzwy)*((r3).xxxx);r1.xyz=nativeValue23.xyz;
vec4 nativeValue24=vec4(dot(((C_cb0[102]).xyzx).xyz,((C_cb0[102]).xyzx).xyz));r0.z=nativeValue24.z;
vec4 nativeValue25=inversesqrt((r0).zzzz);r0.z=nativeValue25.z;
vec4 nativeValue26=((r0).zzzz)*((C_cb0[102]).xxyz);r3.yzw=nativeValue26.yzw;
vec4 nativeValue27=((r2).xxxx)*((r3).yyzw);r3.yzw=nativeValue27.yzw;
vec4 nativeValue28=((r2).wyzw)*(-((r3).zwyz));r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=fma((r2).zwyz,-((r3).wyzw),-((r4).xyzx));r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=vec4(dot(((r2).yzwy).xyz,(-((r3).yzwy)).xyz));r0.z=nativeValue30.z;
vec4 nativeValue31=-((r0).zzzz);r4.w=nativeValue31.w;
vec4 nativeValue32=((r1).xyzw)+((r4).xyzw);r1.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r1).yzxy)*((r3).wyzw);r2.xyz=nativeValue33.xyz;
vec4 nativeValue34=fma((r3).zwyz,(r1).zxyz,-((r2).xyzx));r2.xyz=nativeValue34.xyz;
vec4 nativeValue35=fma((r3).xxxx,(r1).xyzx,(r2).xyzx);r1.xyz=nativeValue35.xyz;
vec4 nativeValue36=fma((r1).wwww,(r3).yzwy,(r1).xyzx);r1.xyz=nativeValue36.xyz;
vec4 nativeValue37=((r0).xxxx)*((r1).xxyz);r0.xzw=nativeValue37.xzw;
vec4 nativeValue38=((r0).xxzw)*((v3).xxyz);r0.xzw=nativeValue38.xzw;
vec4 nativeValue39=fma((v5).wwww,uintBitsToFloat(uvec4(0x40c90625u,0x40c90625u,0x40c90625u,0x40c90625u)),(v4).xxxx);r1.x=nativeValue39.x;
vec4 nativeValue40=((r1).xxxx)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.x=nativeValue40.x;
vec4 nativeAngle41=(r1).xxxx;
vec4 nativeValue41=sin(nativeAngle41);r1.x=nativeValue41.x;
vec4 nativeValue42=cos(nativeAngle41);r2.x=nativeValue42.x;
vec4 nativeValue43=((r0).xzwx)*((r2).xxxx);r4.xyz=nativeValue43.xyz;
vec4 nativeValue44=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue44.w;
vec4 nativeValue45=vec4(dot(((v2).xyzx).xyz,((v2).xyzx).xyz));r1.y=nativeValue45.y;
vec4 nativeValue46=inversesqrt((r1).yyyy);r1.y=nativeValue46.y;
vec4 nativeValue47=((r1).yyyy)*((v2).xxyz);r1.yzw=nativeValue47.yzw;
vec4 nativeValue48=((r1).yzwy)*((r1).xxxx);r1.xyz=nativeValue48.xyz;
vec4 nativeValue49=((r0).wwxz)*(-((r1).yyzx));r2.yzw=nativeValue49.yzw;
vec4 nativeValue50=fma((r0).zwxz,-((r1).zxyz),-((r2).yzwy));r5.xyz=nativeValue50.xyz;
vec4 nativeValue51=vec4(dot(((r0).xzwx).xyz,(-((r1).xyzx)).xyz));r0.x=nativeValue51.x;
vec4 nativeValue52=-((r0).xxxx);r5.w=nativeValue52.w;
vec4 nativeValue53=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue53.xyzw;
vec4 nativeValue54=((r1).zzxy)*((r4).yyzx);r0.xzw=nativeValue54.xzw;
vec4 nativeValue55=fma((r1).yyzx,(r4).zzxy,-((r0).xxzw));r0.xzw=nativeValue55.xzw;
vec4 nativeValue56=fma((r2).xxxx,(r4).xxyz,(r0).xxzw);r0.xzw=nativeValue56.xzw;
vec4 nativeValue57=fma((r4).wwww,(r1).xxyz,(r0).xxzw);r0.xzw=nativeValue57.xzw;
vec4 nativeValue58=((r0).xxzw)+((v1).xxyz);r0.xzw=nativeValue58.xzw;
vec4 nativeValue59=((r0).zzzz)*((C_cb1[1]).xxyz);r2.yzw=nativeValue59.yzw;
vec4 nativeValue60=fma((C_cb1[0]).xxyz,(r0).xxxx,(r2).yyzw);r2.yzw=nativeValue60.yzw;
vec4 nativeValue61=fma((C_cb1[2]).xxyz,(r0).wwww,(r2).yyzw);r0.xzw=nativeValue61.xzw;
vec4 nativeValue62=((r0).xxzw)+((C_cb1[3]).xxyz);r0.xzw=nativeValue62.xzw;
vec4 nativeValue63=((r0).zzzz)*((C_cb12[1]).xyzw);r4.xyzw=nativeValue63.xyzw;
vec4 nativeValue64=fma((C_cb12[0]).xyzw,(r0).xxxx,(r4).xyzw);r4.xyzw=nativeValue64.xyzw;
vec4 nativeValue65=fma((C_cb12[2]).xyzw,(r0).wwww,(r4).xyzw);r4.xyzw=nativeValue65.xyzw;
vec4 nativeValue66=(-((r0).xzwx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue66.xyz;
vec4 nativeValue67=((r4).xyzw)+((C_cb12[3]).xyzw);r4.xyzw=nativeValue67.xyzw;
vec4 nativeValue68=(r4).wwww;o0.w=nativeValue68.w;
vec4 nativeValue69=fma((v10).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue69.xy;
vec4 nativeValue70=(v11).xyzx;r5.xyz=nativeValue70.xyz;
vec4 nativeValue71=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r5.w=nativeValue71.w;
vec4 nativeValue72=(-((r3).zzwy))*((v11).zzxy);r0.xzw=nativeValue72.xzw;
vec4 nativeValue73=fma((v11).yzxy,-((r3).wyzw),-((r0).xzwx));r6.xyz=nativeValue73.xyz;
vec4 nativeValue74=vec4(dot(((v11).xyzx).xyz,(-((r3).yzwy)).xyz));r0.x=nativeValue74.x;
vec4 nativeValue75=-((r0).xxxx);r6.w=nativeValue75.w;
vec4 nativeValue76=fma((r3).xxxx,(r5).xyzw,(r6).xyzw);r5.xyzw=nativeValue76.xyzw;
vec4 nativeValue77=((r3).wwyz)*((r5).yyzx);r0.xzw=nativeValue77.xzw;
vec4 nativeValue78=fma((r3).zzwy,(r5).zzxy,-((r0).xxzw));r0.xzw=nativeValue78.xzw;
vec4 nativeValue79=fma((r3).xxxx,(r5).xxyz,(r0).xxzw);r0.xzw=nativeValue79.xzw;
vec4 nativeValue80=fma((r5).wwww,(r3).yyzw,(r0).xxzw);r0.xzw=nativeValue80.xzw;
vec4 nativeValue81=((r0).xzwx)*((r2).xxxx);r3.xyz=nativeValue81.xyz;
vec4 nativeValue82=(-((r1).yyzx))*((r0).wwxz);r2.yzw=nativeValue82.yzw;
vec4 nativeValue83=fma((r0).zwxz,-((r1).zxyz),-((r2).yzwy));r5.xyz=nativeValue83.xyz;
vec4 nativeValue84=vec4(dot(((r0).xzwx).xyz,(-((r1).xyzx)).xyz));r0.x=nativeValue84.x;
vec4 nativeValue85=-((r0).xxxx);r5.w=nativeValue85.w;
vec4 nativeValue86=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r3.w=nativeValue86.w;
vec4 nativeValue87=((r3).xyzw)+((r5).xyzw);r3.xyzw=nativeValue87.xyzw;
vec4 nativeValue88=((r1).zzxy)*((r3).yyzx);r0.xzw=nativeValue88.xzw;
vec4 nativeValue89=fma((r1).yyzx,(r3).zzxy,-((r0).xxzw));r0.xzw=nativeValue89.xzw;
vec4 nativeValue90=fma((r2).xxxx,(r3).xxyz,(r0).xxzw);r0.xzw=nativeValue90.xzw;
vec4 nativeValue91=fma((r3).wwww,(r1).xxyz,(r0).xxzw);r0.xzw=nativeValue91.xzw;
vec4 nativeValue92=((r0).zzzz)*((C_cb1[1]).xyzx);r1.xyz=nativeValue92.xyz;
vec4 nativeValue93=fma((C_cb1[0]).xyzx,(r0).xxxx,(r1).xyzx);r1.xyz=nativeValue93.xyz;
vec4 nativeValue94=fma((C_cb1[2]).xyzx,(r0).wwww,(r1).xyzx);o1.xyz=nativeValue94.xyz;
vec4 nativeValue95=(v5).yyyy;o1.w=nativeValue95.w;
vec4 nativeValue96=(v0).wwww;o3.x=nativeValue96.x;
vec4 nativeValue97=(v4).zzwz;o3.yz=nativeValue97.yz;
vec4 nativeValue98=(v5).xxxx;o3.w=nativeValue98.w;
vec4 nativeValue99=uintBitsToFloat(uvec4(lessThan((v5).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue99.x;
vec4 nativeValue100=uintBitsToFloat((floatBitsToUint((r0).xxxx))|(floatBitsToUint((r0).yyyy)));r0.x=nativeValue100.x;
vec4 nativeValue101=mix((r4).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r0).xxxx),uvec4(0u)));o4.xyzw=nativeValue101.xyzw;
return;
}

in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
in vec4 Attribute_TEXCOORD3;
in vec4 Attribute_TEXCOORD4;
in vec4 Attribute_TEXCOORD5;
in vec4 Attribute_POSITION0;
in vec4 Attribute_POSITION1;
in vec4 Attribute_POSITION2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v9.xyz=(Attribute_POSITION0).xyz;v10.xy=(Attribute_POSITION1).xy;v11.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,o0,o1,o2,o3,o4);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD4.w=o1.w;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;gl_Position=vec4(o4.x,-o4.y,2.0*o4.z-o4.w,o4.w);}
