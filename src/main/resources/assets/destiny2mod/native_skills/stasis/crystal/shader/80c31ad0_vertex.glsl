#version 430
uniform vec4 C_cb0[123];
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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,vec4 v5,vec4 v6,vec4 v7,vec4 v8,vec4 v9,vec4 v10,vec4 v11,vec4 v12,vec4 v13,vec4 v14,vec4 v15,vec4 v16,vec4 v17,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7,out vec4 o8,out vec4 o9,out vec4 o10,out vec4 o11,out vec4 o12,out vec4 o13,out vec4 o14,out vec4 o15,out vec4 o16,out vec4 o17){
vec4 r0,r1,r2,r3,r4,r5,r6;
vec4 nativeValue0=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.w=nativeValue0.w;
vec4 nativeValue1=fma((v13).xyzx,(C_cb1[4]).xyzx,(C_cb1[5]).xyzx);r1.xyz=nativeValue1.xyz;
vec4 nativeValue2=((r1).xyzx)*((v12).xxxx);r1.xyz=nativeValue2.xyz;
vec4 nativeValue3=((v6).wwww)*(uintBitsToFloat(uvec4(0x3f000000u,0x3f000000u,0x3f000000u,0x3f000000u)));r1.w=nativeValue3.w;
vec4 nativeAngle4=(r1).wwww;
vec4 nativeValue4=sin(nativeAngle4);r2.x=nativeValue4.x;
vec4 nativeValue5=cos(nativeAngle4);r3.x=nativeValue5.x;
vec4 nativeValue6=((r1).xyzx)*((r3).xxxx);r0.xyz=nativeValue6.xyz;
vec4 nativeValue7=((r2).xxxx)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0x00000000u)));r2.xyz=nativeValue7.xyz;
vec4 nativeValue8=((r1).yzxx)*(-((r2).zxzx));r4.xyzw=nativeValue8.xyzw;
vec4 nativeValue9=fma(-((r1).zxyz),-((r2).zzxz),(r4).xyzx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=-((r4).wwww);r1.w=nativeValue10.w;
vec4 nativeValue11=((r0).xyzw)+((r1).xyzw);r0.xyzw=nativeValue11.xyzw;
vec4 nativeValue12=((r0).yzxy)*((r2).zxzz);r1.xyz=nativeValue12.xyz;
vec4 nativeValue13=fma((r2).zzxz,(r0).zxyz,-((r1).xyzx));r1.xyz=nativeValue13.xyz;
vec4 nativeValue14=fma((r3).xxxx,(r0).xyzx,(r1).xyzx);r0.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((r0).wwww,(r2).xzzx,(r0).xyzx);r0.xyz=nativeValue15.xyz;
vec4 nativeValue16=((r0).xyzx)+((v6).xyzx);r0.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r0).yyyy)*((C_cb1[1]).xyzx);r1.xyz=nativeValue17.xyz;
vec4 nativeValue18=fma((C_cb1[0]).xyxz,(r0).xxxx,(r1).xyxz);r0.xyw=nativeValue18.xyw;
vec4 nativeValue19=fma((C_cb1[2]).xyzx,(r0).zzzz,(r0).xywx);r0.xyz=nativeValue19.xyz;
vec4 nativeValue20=((r0).xyzx)+((C_cb1[3]).xyzx);r0.xyz=nativeValue20.xyz;
vec4 nativeValue21=((r0).yyyy)*((C_cb12[1]).xyzw);r1.xyzw=nativeValue21.xyzw;
vec4 nativeValue22=fma((C_cb12[0]).xyzw,(r0).xxxx,(r1).xyzw);r1.xyzw=nativeValue22.xyzw;
vec4 nativeValue23=fma((C_cb12[2]).xyzw,(r0).zzzz,(r1).xyzw);r1.xyzw=nativeValue23.xyzw;
vec4 nativeValue24=(-((r0).xyzx))+((C_cb12[7]).xyzx);o2.xyz=nativeValue24.xyz;
vec4 nativeValue25=((r1).xyzw)+((C_cb12[3]).xyzw);r0.xyzw=nativeValue25.xyzw;
vec4 nativeValue26=(r0).wwww;o0.w=nativeValue26.w;
vec4 nativeValue27=((C_cb0[13]).yyyy)*((C_cb0[122]).xxxx);r1.x=nativeValue27.x;
vec4 nativeValue28=uintBitsToFloat(uvec4(lessThan(uintBitsToFloat(uvec4(0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u,0x3f7fbe77u)),(v5).wwww))*0xffffffffu);r1.y=nativeValue28.y;
vec4 nativeValue29=mix((r1).xxxx,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u)),notEqual(floatBitsToUint((r1).yyyy),uvec4(0u)));r1.x=nativeValue29.x;
vec4 nativeValue30=(r1).xxxx;o0.z=nativeValue30.z;
vec4 nativeValue31=uintBitsToFloat(uvec4(lessThan((r1).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.x=nativeValue31.x;
vec4 nativeValue32=fma((v14).xyxx,(C_cb1[6]).xyxx,(C_cb1[6]).zwzz);o0.xy=nativeValue32.xy;
vec4 nativeValue33=(v15).xyzx;r4.xyz=nativeValue33.xyz;
vec4 nativeValue34=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue34.w;
vec4 nativeValue35=(-((r2).zxzx))*((v15).yzxx);r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma(-((v15).zxyz),-((r2).zzxz),(r5).xyzx);r6.xyz=nativeValue36.xyz;
vec4 nativeValue37=-((r5).wwww);r6.w=nativeValue37.w;
vec4 nativeValue38=fma((r3).xxxx,(r4).xyzw,(r6).xyzw);r4.xyzw=nativeValue38.xyzw;
vec4 nativeValue39=((r2).zzxz)*((r4).yyzx);r1.yzw=nativeValue39.yzw;
vec4 nativeValue40=fma((r2).zzzx,(r4).zzxy,-((r1).yyzw));r1.yzw=nativeValue40.yzw;
vec4 nativeValue41=fma((r3).xxxx,(r4).xxyz,(r1).yyzw);r1.yzw=nativeValue41.yzw;
vec4 nativeValue42=fma((r4).wwww,(r2).xxyz,(r1).yyzw);r1.yzw=nativeValue42.yzw;
vec4 nativeValue43=((r1).zzzz)*((C_cb1[1]).xyzx);r2.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((C_cb1[0]).xyzx,(r1).yyyy,(r2).xyzx);r2.xyz=nativeValue44.xyz;
vec4 nativeValue45=fma((C_cb1[2]).xyzx,(r1).wwww,(r2).xyzx);o1.xyz=nativeValue45.xyz;
vec4 nativeValue46=(v0).xyzw;o3.xyzw=nativeValue46.xyzw;
vec4 nativeValue47=(v1).xyzw;o4.xyzw=nativeValue47.xyzw;
vec4 nativeValue48=(v2).xyzw;o5.xyzw=nativeValue48.xyzw;
vec4 nativeValue49=(v3).xyzw;o6.xyzw=nativeValue49.xyzw;
vec4 nativeValue50=(v4).xyzw;o7.xyzw=nativeValue50.xyzw;
vec4 nativeValue51=(v7).xyzx;o8.xyz=nativeValue51.xyz;
vec4 nativeValue52=(v8).wwww;o8.w=nativeValue52.w;
vec4 nativeValue53=(v8).xyzx;o9.xyz=nativeValue53.xyz;
vec4 nativeValue54=(v11).zzzz;o9.w=nativeValue54.w;
vec4 nativeValue55=(v9).xyzw;o10.xyzw=nativeValue55.xyzw;
vec4 nativeValue56=(v10).xyzw;o11.xyzw=nativeValue56.xyzw;
vec4 nativeValue57=(v11).xywx;o12.xyz=nativeValue57.xyz;
vec4 nativeValue58=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o12.w=nativeValue58.w;
vec4 nativeValue59=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o13.xyzw=nativeValue59.xyzw;
vec4 nativeValue60=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o14.xyzw=nativeValue60.xyzw;
vec4 nativeValue61=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o15.xyzw=nativeValue61.xyzw;
vec4 nativeValue62=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o16.x=nativeValue62.x;
vec4 nativeValue63=(v12).xxyz;o16.yzw=nativeValue63.yzw;
vec4 nativeValue64=uintBitsToFloat(uvec4(lessThan((v12).yyyy,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r1.y=nativeValue64.y;
vec4 nativeValue65=uintBitsToFloat((floatBitsToUint((r1).yyyy))|(floatBitsToUint((r1).xxxx)));r1.x=nativeValue65.x;
vec4 nativeValue66=mix((r0).xyzw,uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x3f800000u)),notEqual(floatBitsToUint((r1).xxxx),uvec4(0u)));o17.xyzw=nativeValue66.xyzw;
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
in vec4 Attribute_TEXCOORD12;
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
out vec4 Native_TEXCOORD11;
out vec4 Native_TEXCOORD12;
out vec4 Native_TEXCOORD13;
out vec4 Native_TEXCOORD14;
out vec4 Native_TEXCOORD15;
out vec4 Native_TEXCOORD16;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 v5;vec4 v6;vec4 v7;vec4 v8;vec4 v9;vec4 v10;vec4 v11;vec4 v12;vec4 v13;vec4 v14;vec4 v15;vec4 v16;vec4 v17;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;vec4 o8;vec4 o9;vec4 o10;vec4 o11;vec4 o12;vec4 o13;vec4 o14;vec4 o15;vec4 o16;vec4 o17;v0.xyzw=(Attribute_TEXCOORD0).xyzw;v1.xyzw=(Attribute_TEXCOORD1).xyzw;v2.xyzw=(Attribute_TEXCOORD2).xyzw;v3.xyzw=(Attribute_TEXCOORD3).xyzw;v4.xyzw=(Attribute_TEXCOORD4).xyzw;v5.xyzw=(Attribute_TEXCOORD5).xyzw;v6.xyzw=(Attribute_TEXCOORD6).xyzw;v7.xyzw=(Attribute_TEXCOORD7).xyzw;v8.xyzw=(Attribute_TEXCOORD8).xyzw;v9.xyzw=(Attribute_TEXCOORD9).xyzw;v10.xyzw=(Attribute_TEXCOORD10).xyzw;v11.xyzw=(Attribute_TEXCOORD11).xyzw;v12.xyzw=(Attribute_TEXCOORD12).xyzw;v13.xyz=(Attribute_POSITION0).xyz;v14.xy=(Attribute_POSITION1).xy;v15.xyz=(Attribute_POSITION2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,v5,v6,v7,v8,v9,v10,v11,v12,v13,v14,v15,v16,v17,o0,o1,o2,o3,o4,o5,o6,o7,o8,o9,o10,o11,o12,o13,o14,o15,o16,o17);Native_TEXCOORD0.xyzw=o0.xyzw;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyz=o2.xyz;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;Native_TEXCOORD7.xyzw=o7.xyzw;Native_TEXCOORD8.xyzw=o8.xyzw;Native_TEXCOORD9.xyzw=o9.xyzw;Native_TEXCOORD10.xyzw=o10.xyzw;Native_TEXCOORD11.xyzw=o11.xyzw;Native_TEXCOORD12.xyzw=o12.xyzw;Native_TEXCOORD13.xyzw=o13.xyzw;Native_TEXCOORD14.xyzw=o14.xyzw;Native_TEXCOORD15.xyzw=o15.xyzw;Native_TEXCOORD16.xyzw=o16.xyzw;gl_Position=vec4(o17.x,-o17.y,2.0*o17.z-o17.w,o17.w);}
