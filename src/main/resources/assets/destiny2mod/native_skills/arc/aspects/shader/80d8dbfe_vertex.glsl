#version 430
uniform vec4 C_cb0[14];
uniform vec4 C_cb12[8];
uniform vec4 C_cb9[6];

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

void d2SourceVertex(vec4 v0,vec4 v1,vec4 v2,vec4 v3,vec4 v4,out vec4 o0,out vec4 o1,out vec4 o2,out vec4 o3,out vec4 o4,out vec4 o5,out vec4 o6,out vec4 o7){
vec4 r0,r1,r2,r3,r4,r5,r6,r7,r8,r9;
vec4 nativeValue0=uintBitsToFloat(uvec4(lessThan((C_cb0[13]).xxxx,uintBitsToFloat(uvec4(0x358637bdu,0x358637bdu,0x358637bdu,0x358637bdu))))*0xffffffffu);r0.x=nativeValue0.x;
if(floatBitsToUint((r0).xxxx).x!=0u){
vec4 nativeValue1=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o2.xyzw=nativeValue1.xyzw;
vec4 nativeValue2=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o3.xyzw=nativeValue2.xyzw;
vec4 nativeValue3=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o4.xyzw=nativeValue3.xyzw;
vec4 nativeValue4=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r0.xy=nativeValue4.xy;
vec4 nativeValue5=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o6.xyzw=nativeValue5.xyzw;
vec4 nativeValue6=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o7.xyzw=nativeValue6.xyzw;
vec4 nativeValue7=uintBitsToFloat(uvec4(0x461c4000u,0x461c4000u,0xc61c4000u,0x00000000u));o0.xyz=nativeValue7.xyz;
vec4 nativeValue8=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o1.xyz=nativeValue8.xyz;
}else{
vec4 nativeValue9=((v1).xyzx)+((C_cb9[4]).xyzx);r1.xyz=nativeValue9.xyz;
vec4 nativeValue10=((v2).yzxy)*((C_cb9[5]).zxyz);r2.xyz=nativeValue10.xyz;
vec4 nativeValue11=fma((C_cb9[5]).yzxy,(v2).zxyz,-((r2).xyzx));r2.xyz=nativeValue11.xyz;
vec4 nativeValue12=vec4(dot(((C_cb9[5]).xyzx).xyz,((v2).xyzx).xyz));r0.z=nativeValue12.z;
vec4 nativeValue13=-((r0).zzzz);r3.w=nativeValue13.w;
vec4 nativeValue14=fma((C_cb9[5]).wwww,(v2).xyzx,(r2).xyzx);r3.xyz=nativeValue14.xyz;
vec4 nativeValue15=fma((v2).wwww,(C_cb9[5]).xyzw,(r3).xyzw);r2.xyzw=nativeValue15.xyzw;
vec4 nativeValue16=((v0).xyzx)+(uintBitsToFloat(uvec4(0xbf000000u,0xbf000000u,0xbf000000u,0x00000000u)));r3.xyz=nativeValue16.xyz;
vec4 nativeValue17=((r3).xyzx)*((v3).xyzx);r4.xyz=nativeValue17.xyz;
vec4 nativeValue18=(-((r2).yzxy))*((r4).zxyz);r5.xyz=nativeValue18.xyz;
vec4 nativeValue19=fma((r4).yzxy,-((r2).zxyz),-((r5).xyzx));r5.xyz=nativeValue19.xyz;
vec4 nativeValue20=vec4(dot(((r4).xyzx).xyz,(-((r2).xyzx)).xyz));r0.z=nativeValue20.z;
vec4 nativeValue21=-((r0).zzzz);r5.w=nativeValue21.w;
vec4 nativeValue22=((r2).wwww)*((r4).xyzx);r4.xyz=nativeValue22.xyz;
vec4 nativeValue23=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));r4.w=nativeValue23.w;
vec4 nativeValue24=((r4).xyzw)+((r5).xyzw);r4.xyzw=nativeValue24.xyzw;
vec4 nativeValue25=((r2).zxyz)*((r4).yzxy);r5.xyz=nativeValue25.xyz;
vec4 nativeValue26=fma((r2).yzxy,(r4).zxyz,-((r5).xyzx));r5.xyz=nativeValue26.xyz;
vec4 nativeValue27=fma((r2).wwww,(r4).xyzx,(r5).xyzx);r4.xyz=nativeValue27.xyz;
vec4 nativeValue28=fma((r4).wwww,(r2).xyzx,(r4).xyzx);r4.xyz=nativeValue28.xyz;
vec4 nativeValue29=((r1).xyzx)+((r4).xyzx);r4.xyz=nativeValue29.xyz;
vec4 nativeValue30=((r4).yyyy)*((C_cb12[1]).xyzw);r5.xyzw=nativeValue30.xyzw;
vec4 nativeValue31=fma((C_cb12[0]).xyzw,(r4).xxxx,(r5).xyzw);r5.xyzw=nativeValue31.xyzw;
vec4 nativeValue32=fma((C_cb12[2]).xyzw,(r4).zzzz,(r5).xyzw);r5.xyzw=nativeValue32.xyzw;
vec4 nativeValue33=((r5).xyzw)+((C_cb12[3]).xyzw);o7.xyzw=nativeValue33.xyzw;
vec4 nativeValue34=(-((r4).xyzx))+((C_cb12[7]).xyzx);r4.xyz=nativeValue34.xyz;
vec4 nativeValue35=((r2).wwww)*(uintBitsToFloat(uvec4(0x3f800000u,0x00000000u,0x00000000u,0xbf800000u)));r5.xyzw=nativeValue35.xyzw;
vec4 nativeValue36=fma((r2).zzyx,uintBitsToFloat(uvec4(0x80000000u,0x3f800000u,0xbf800000u,0x3f800000u)),(r5).xyyy);r6.xyzw=nativeValue36.xyzw;
vec4 nativeValue37=((r2).zxyz)*((r6).yzxy);r7.xyz=nativeValue37.xyz;
vec4 nativeValue38=fma((r2).yzxy,(r6).zxyz,-((r7).xyzx));r7.xyz=nativeValue38.xyz;
vec4 nativeValue39=fma((r2).wwww,(r6).xyzx,(r7).xyzx);r6.xyz=nativeValue39.xyz;
vec4 nativeValue40=fma((r6).wwww,(r2).xyzx,(r6).xyzx);r6.xyz=nativeValue40.xyz;
vec4 nativeValue41=vec4(dot(((r6).xyzx).xyz,((r6).xyzx).xyz));r0.z=nativeValue41.z;
vec4 nativeValue42=inversesqrt((r0).zzzz);r0.z=nativeValue42.z;
vec4 nativeValue43=((r0).zzzz)*((r6).xyzx);r6.xyz=nativeValue43.xyz;
vec4 nativeValue44=fma((r2).zxxy,uintBitsToFloat(uvec4(0x3f800000u,0x80000000u,0xbf800000u,0xbf800000u)),(r5).zwzz);r7.xyzw=nativeValue44.xyzw;
vec4 nativeValue45=((r2).zxyz)*((r7).yzxy);r8.xyz=nativeValue45.xyz;
vec4 nativeValue46=fma((r2).yzxy,(r7).zxyz,-((r8).xyzx));r8.xyz=nativeValue46.xyz;
vec4 nativeValue47=fma((r2).wwww,(r7).xyzx,(r8).xyzx);r7.xyz=nativeValue47.xyz;
vec4 nativeValue48=fma((r7).wwww,(r2).xyzx,(r7).xyzx);r7.xyz=nativeValue48.xyz;
vec4 nativeValue49=vec4(dot(((r7).xyzx).xyz,((r7).xyzx).xyz));r0.z=nativeValue49.z;
vec4 nativeValue50=inversesqrt((r0).zzzz);r0.z=nativeValue50.z;
vec4 nativeValue51=((r0).zzzz)*((r7).xyzx);r7.xyz=nativeValue51.xyz;
vec4 nativeValue52=fma((r2).yxyz,uintBitsToFloat(uvec4(0xbf800000u,0x3f800000u,0x80000000u,0xbf800000u)),(r5).zzwz);r5.xyzw=nativeValue52.xyzw;
vec4 nativeValue53=((r2).zxyz)*((r5).yzxy);r8.xyz=nativeValue53.xyz;
vec4 nativeValue54=fma((r2).yzxy,(r5).zxyz,-((r8).xyzx));r8.xyz=nativeValue54.xyz;
vec4 nativeValue55=fma((r2).wwww,(r5).xyzx,(r8).xyzx);r5.xyz=nativeValue55.xyz;
vec4 nativeValue56=fma((r5).wwww,(r2).xyzx,(r5).xyzx);r2.xyz=nativeValue56.xyz;
vec4 nativeValue57=vec4(dot(((r2).xyzx).xyz,((r2).xyzx).xyz));r0.z=nativeValue57.z;
vec4 nativeValue58=inversesqrt((r0).zzzz);r0.z=nativeValue58.z;
vec4 nativeValue59=((r0).zzzz)*((r2).xyzx);r2.xyz=nativeValue59.xyz;
vec4 nativeValue60=(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)))/((v3).xyzx);r5.xyz=nativeValue60.xyz;
vec4 nativeValue61=(-((r1).xyzx))+((C_cb12[7]).xyzx);r8.xyz=nativeValue61.xyz;
vec4 nativeValue62=vec4(dot(((r8).xyzx).xyz,((r6).xyzx).xyz));r9.x=nativeValue62.x;
vec4 nativeValue63=vec4(dot(((r8).xyzx).xyz,((r7).xyzx).xyz));r9.y=nativeValue63.y;
vec4 nativeValue64=vec4(dot(((r8).xyzx).xyz,((r2).xyzx).xyz));r9.z=nativeValue64.z;
vec4 nativeValue65=((r5).xyzx)*((r9).xyzx);o1.xyz=nativeValue65.xyz;
vec4 nativeValue66=((r3).xyzx)*(uintBitsToFloat(uvec4(0x3f800000u,0xbf800000u,0xbf800000u,0x00000000u)));o6.xyz=nativeValue66.xyz;
vec4 nativeValue67=vec4(dot(((r4).xyzx).xyz,((C_cb12[6]).xyzx).xyz));o6.w=nativeValue67.w;
vec4 nativeValue68=sourceSat(((v4).xxxx)/((v4).zzzz));r0.z=nativeValue68.z;
vec4 nativeValue69=fma((r0).zzzz,uintBitsToFloat(uvec4(0x4000f512u,0x3c751266u,0xbfd4f3b2u,0xc054b192u)),uintBitsToFloat(uvec4(0xc041ea25u,0x3f800000u,0x40ad424eu,0x3f129b4au)));r3.xyzw=nativeValue69.xyzw;
vec4 nativeValue70=((r0).zzzz)*((r0).zzzz);r0.w=nativeValue70.w;
vec4 nativeValue71=fma((r3).xzxx,(r0).wwww,(r3).ywyy);r3.xy=nativeValue71.xy;
vec4 nativeValue72=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x358637bdu,0x3f800000u,0x00000000u))))*0xffffffffu);r4.xyz=nativeValue72.xyz;
vec4 nativeValue73=uintBitsToFloat((floatBitsToUint((r4).xyzx))&(floatBitsToUint(uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x00000000u)))));r4.xyz=nativeValue73.xyz;
vec4 nativeValue74=((r4).yyyz)+((r4).xxxy);r3.zw=nativeValue74.zw;
vec4 nativeValue75=((r3).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r3.zw=nativeValue75.zw;
vec4 nativeValue76=((r3).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r3.zw=nativeValue76.zw;
vec4 nativeValue77=fract((r3).zwzz);r4.xy=nativeValue77.xy;
vec4 nativeValue78=((r3).xxxx)*((r4).yyyy);r4.z=nativeValue78.z;
vec4 nativeValue79=((r4).xxzx)+((r4).xxzx);r3.xz=nativeValue79.xz;
vec4 nativeValue80=sourceSat(((r3).zzzz)+((r3).xxxx));r0.x=nativeValue80.x;
vec4 nativeValue81=uintBitsToFloat(uvec4(greaterThanEqual((r0).zzzz,uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3ebd70a4u,0x3f800000u))))*0xffffffffu);r0.zw=nativeValue81.zw;
vec4 nativeValue82=uintBitsToFloat((floatBitsToUint((r0).zzzw))&(floatBitsToUint(uintBitsToFloat(uvec4(0x00000000u,0x3f800000u,0x00000000u,0x3f800000u)))));r4.yw=nativeValue82.yw;
vec4 nativeValue83=((r4).wwww)+((r4).yyyw);r0.zw=nativeValue83.zw;
vec4 nativeValue84=((r0).zzzw)+(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x358637bdu,0x358637bdu)));r0.zw=nativeValue84.zw;
vec4 nativeValue85=((r0).zzzw)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x3f000000u,0x3f000000u)));r0.zw=nativeValue85.zw;
vec4 nativeValue86=fract((r0).zzwz);r4.yz=nativeValue86.yz;
vec4 nativeValue87=((r3).yyyy)*((r4).yyyy);r4.x=nativeValue87.x;
vec4 nativeValue88=((r4).xxxz)*(uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x40000000u,0x40000000u)));r0.zw=nativeValue88.zw;
vec4 nativeValue89=((r0).wwww)+((r0).zzzz);r0.z=nativeValue89.z;
vec4 nativeValue90=sourceSat(fma((r4).wwww,uintBitsToFloat(uvec4(0x3f800000u,0x3f800000u,0x3f800000u,0x3f800000u)),(r0).zzzz));r0.y=nativeValue90.y;
vec4 nativeValue91=(v3).xxxx;o2.w=nativeValue91.w;
vec4 nativeValue92=(r6).xyzx;o2.xyz=nativeValue92.xyz;
vec4 nativeValue93=(v3).yyyy;o3.w=nativeValue93.w;
vec4 nativeValue94=(r7).xyzx;o3.xyz=nativeValue94.xyz;
vec4 nativeValue95=(v3).zzzz;o4.w=nativeValue95.w;
vec4 nativeValue96=(r2).xyzx;o4.xyz=nativeValue96.xyz;
vec4 nativeValue97=(r1).xyzx;o0.xyz=nativeValue97.xyz;
}
vec4 nativeValue98=(r0).xyxx;o5.xy=nativeValue98.xy;
vec4 nativeValue99=uintBitsToFloat(uvec4(0x00000000u,0x00000000u,0x00000000u,0x00000000u));o5.zw=nativeValue99.zw;
return;
}

in vec4 Attribute_POSITION0;
in vec4 Attribute_TEXCOORD0;
in vec4 Attribute_NORMAL0;
in vec4 Attribute_TEXCOORD1;
in vec4 Attribute_TEXCOORD2;
out vec4 Native_TEXCOORD0;
out vec4 Native_TEXCOORD1;
out vec4 Native_TEXCOORD2;
out vec4 Native_TEXCOORD3;
out vec4 Native_TEXCOORD4;
out vec4 Native_TEXCOORD5;
out vec4 Native_TEXCOORD6;
void main(){vec4 v0;vec4 v1;vec4 v2;vec4 v3;vec4 v4;vec4 o0;vec4 o1;vec4 o2;vec4 o3;vec4 o4;vec4 o5;vec4 o6;vec4 o7;v0.xyz=(Attribute_POSITION0).xyz;v1.xyz=(Attribute_TEXCOORD0).xyz;v2.xyzw=(Attribute_NORMAL0).xyzw;v3.xyzw=(Attribute_TEXCOORD1).xyzw;v4.xyz=(Attribute_TEXCOORD2).xyz;d2SourceVertex(v0,v1,v2,v3,v4,o0,o1,o2,o3,o4,o5,o6,o7);Native_TEXCOORD0.xyz=o0.xyz;Native_TEXCOORD1.xyz=o1.xyz;Native_TEXCOORD2.xyzw=o2.xyzw;Native_TEXCOORD3.xyzw=o3.xyzw;Native_TEXCOORD4.xyzw=o4.xyzw;Native_TEXCOORD5.xyzw=o5.xyzw;Native_TEXCOORD6.xyzw=o6.xyzw;gl_Position=vec4(o7.x,-o7.y,2.0*o7.z-o7.w,o7.w);}
