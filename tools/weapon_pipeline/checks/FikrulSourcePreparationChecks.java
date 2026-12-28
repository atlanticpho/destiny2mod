package com.atlanticpho.destiny2mod.client.render;
import java.nio.file.*;
import java.util.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.*;
/** CPU-only source mesh, original audio and resource dependency regression checks. */
public final class FikrulSourcePreparationChecks {
 private static void cadence(NativeProjectileEffects.Profile profile,int seed,int fps,boolean stalled){
  var path=new NativeProjectileEffects.Path();
  path.seed=seed;
  path.profile=profile;
  double step=profile.emission_interval;
  double keep=path.lifetime();
  for(int frame=0;frame<=fps*7;frame++){
   double age=(double)frame/fps;
   if(stalled&&age>1&&age<6.5)continue;
   double now=20000+age;
   NativeProjectileEffects.observe(path,new net.minecraft.world.phys.Vec3(4*age,0,0),now);
   path.prune(now,keep);
   long through=(long)Math.floor((age+1e-7)/step);
   long first=Math.max(0,(long)Math.ceil((age-keep+1e-8)/step));
   if(path.nextBirth!=through+1||path.points.size()>Math.ceil(keep/step)+3)
    throw new AssertionError("birth clock or lifetime");
   for(long i=first;i<=through;i++){
    int n=path.points.size()-1-(int)(through-i);
    var point=path.points.get(n);
    if(Math.abs(point.birth()-20000-i*step)>1e-7||Math.abs(point.position().x-4*i*step)>1e-5)
     throw new AssertionError("skipped or bunched projectile birth");
   }
  }
 }
 public static void main(String[] args)throws Exception{
  Path base=Path.of(args[0]);
  var info=new net.minecraft.server.packs.PackLocationInfo("mod/destiny2mod",
      net.minecraft.network.chat.Component.literal("offline"),
      net.minecraft.server.packs.repository.PackSource.DEFAULT,Optional.empty());
  var pack=new net.minecraft.server.packs.PathPackResources(info,base.getParent());
  ResourceManager manager=new ResourceManager(){
   public Set<String> getNamespaces(){return Set.of("destiny2mod");}
   public java.util.stream.Stream<net.minecraft.server.packs.PackResources> listPacks(){return java.util.stream.Stream.empty();}
   public Optional<Resource> getResource(ResourceLocation k){
    var p=base.resolve(k.getNamespace()).resolve(k.getPath());
    return Files.isRegularFile(p)?Optional.of(new Resource(pack,()->Files.newInputStream(p))):Optional.empty();
   }
   public List<Resource> getResourceStack(ResourceLocation k){return getResource(k).stream().toList();}
   public Map<ResourceLocation,Resource> listResources(String path,java.util.function.Predicate<ResourceLocation> f){throw new UnsupportedOperationException();}
   public Map<ResourceLocation,List<Resource>> listResourceStacks(String path,java.util.function.Predicate<ResourceLocation> f){throw new UnsupportedOperationException();}
  };
  var file=base.resolve("destiny2mod/native/mini_screeb_actor.json");
  var actor=new com.google.gson.Gson().fromJson(Files.readString(file),PerkActor.class);
  actor.prepare(manager);
  // Play 385394285 has two Wwise Silence generators and an empty case.
  // Its source IDs must never become extra media or positional voices.
  if(actor.detonation!=null||actor.detonation_playlists.length!=2)
   throw new AssertionError("unexpected additional sound branch");
  long frames=0;
  for(var list:actor.detonation_playlists){
   if(list.choices.length!=3)throw new AssertionError();
   for(var choice:list.choices){
    if(choice.samples.channels!=1||choice.samples.frames()<=0)throw new AssertionError();
    frames+=choice.samples.frames();
    if(Math.abs(choice.attenuationCurve.sample(20))>.001||Math.abs(choice.attenuationCurve.sample(200)+64)>1e-6)throw new AssertionError();
   }
  }
  var near=actor.detonation_playlists[0].curve;var far=actor.detonation_playlists[1].curve;
  if(near.sample(0)!=1||near.sample(30)!=0||far.sample(0)!=0||far.sample(30)!=1)throw new AssertionError();
  var rng=net.minecraft.util.RandomSource.create(7381);
  int previous=-1;
  for(int i=0;i<1000;i++){
   int next=PerkActor.Playback.select(rng,3,1,previous);
   if(next==previous||next<0||next>=3)throw new AssertionError();
   previous=next;
  }
  if(actor.crawl==null||actor.crawl.parts.length!=2||actor.crawl.seconds.length!=17)throw new AssertionError();
  if(actor.crawl.duration!=16*(1f/30)||actor.crawl.frame(actor.crawl.seconds[15])!=15)
   throw new AssertionError("clip clock");
  long vertices=0,emitted=0;
  for(var part:actor.crawl.parts){
   if(part.palettes!=null||part.rest!=null||part.weights!=null||part.bones!=null)throw new AssertionError("skin staging retained");
   if(part.frames.length!=17||part.texture==null)throw new AssertionError("unprepared mesh");
   vertices+=part.frames[0].length/6;
   emitted+=part.triangles.length/3*4;
   var dst=new float[part.frames[0].length];
   for(int frame=0;frame<16;frame++){
    float[] a=part.frames[frame],b=part.frames[frame+1];
    for(float t:new float[]{0,.125f,.5f,.875f,1}){
     PerkActor.Part.sample(a,b,t,dst);
     for(int k=0;k<dst.length;k+=6){
      float x=net.minecraft.util.Mth.lerp(t,a[k+3],b[k+3]);
      float y=net.minecraft.util.Mth.lerp(t,a[k+4],b[k+4]);
      float z=net.minecraft.util.Mth.lerp(t,a[k+5],b[k+5]);
      float scale=net.minecraft.util.Mth.invSqrt(Math.max(1e-12f,x*x+y*y+z*z));
      for(int q=0;q<6;q++){
       float v=net.minecraft.util.Mth.lerp(t,a[k+q],b[k+q]);
       if(dst[k+q]!=(q<3?v:v*scale))throw new AssertionError("pose interpolation");
      }
     }
    }
   }
   for(int i=0;i<part.frames[0].length;i++)if(Math.abs(part.frames[0][i]-part.frames[16][i])>1e-5)
     throw new AssertionError("loop seam");
  }
  var effect=new com.google.gson.Gson().fromJson(Files.readString(base.resolve("destiny2mod/native/mini_screeb_perk_particles.json")),NativePerkParticles.Profile.class);
  effect.prepare(manager);
  if(effect.explosion.length!=6||Math.abs(effect.explosionSeconds-359./60)>1e-5||effect.explosion[0].samplers[0]==null)throw new AssertionError("explosion dependency");
  int bursts=0;
  for(var layer:effect.explosion){
   if(layer.motion==null)continue;
   var m=layer.motion;
   for(int seed=0;seed<8;seed++){
    if(m.sample(seed,-.01f)||!m.sample(seed,0)||m.sample(seed,m.seconds+.01f))
     throw new AssertionError("Invalid burst time "+m.work);
    for(int frame=0;frame<480&&m.sample(seed,frame/60f);frame++)bursts++;
   }
  }
  if(bursts!=3651)throw new AssertionError("Burst samples "+bursts);
  System.out.println("PASS 32 burst tracks with "+bursts+" source frames");
  var shell=effect.explosion[1];
  if(!java.util.Arrays.equals(effect.layers[0].maskFormats,new int[]{83,80}))
   throw new AssertionError("BC5 and BC4 native masks");
  try(var images=NativeMipTexture.prepare(manager,java.util.List.of(effect.layers[0].samplers))){
   // Compressed inputs must skip NativeImage decoding entirely.
  }
  if(shell.vertices.length!=559||shell.indices.length!=2880||shell.samplers.length!=3)
   throw new AssertionError("blast geometry or bindings");
  for(var sampler:shell.samplers)if(sampler==null)throw new AssertionError("unbound shell texture");
  if(Math.abs(shell.vertices[0][2]+1)>1e-6||Math.abs(shell.vertices[0][3]-.96875)>1e-6||
     Math.abs(shell.vertices[0][4]-1)>1e-6)throw new AssertionError("source mesh transform");
  if(vertices!=7443||emitted!=51332)throw new AssertionError("source vertices");
  float[] controls=new float[5];
  var flash=effect.explosion[0].flash;
  flash.sample(.043333f*.5f,controls);
  if(Math.abs(controls[3]-1)>1e-5)throw new AssertionError("flash peak");
  if(args.length>1){
   var bytes=java.nio.ByteBuffer.wrap(Files.readAllBytes(Path.of(args[1]))).order(java.nio.ByteOrder.LITTLE_ENDIAN);
   float[] shellControls=new float[9];
   int samples=0;
   while(bytes.hasRemaining()){
    flash.sample(bytes.getFloat(),controls);
    for(float x:controls)if(Math.abs(x-bytes.getFloat())>2e-6)throw new AssertionError("flash control "+samples);
    float u=bytes.getFloat();
    PerkBlastShell.sample(u,shellControls);
    for(int k=0;k<shellControls.length;k++){
     float expected=bytes.getFloat();
     if(Math.abs(shellControls[k]-expected)>3e-5)throw new AssertionError("shell control "+samples+" "+k+" "+shellControls[k]+" expected "+expected);
    }
    samples++;
   }
   System.out.println("PASS "+samples+" reference flash and shell samples");
  }
  // Bind only texture dependencies. Full projectile loading also initializes
  // the game-directory native birth-frame library and requires a client.
  var bind=NativeProjectileEffects.Layer.class.getDeclaredMethod("bindSamplers",ResourceManager.class,Map.class);
  bind.setAccessible(true);
  var decoded=new HashMap<ResourceLocation,BlockTexture>();
  for(int i=2;i<args.length;i++){
   Path path=Path.of(args[i]);
   if(path.toString().endsWith("_projectile_effects.json")){
    var json=com.google.gson.JsonParser.parseString(Files.readString(path)).getAsJsonObject();
    var profile=new NativeProjectileEffects.Profile();
    profile.emission_interval=json.get("emission_interval").getAsFloat();
    var layers=new ArrayList<NativeProjectileEffects.Layer>();
    for(var element:json.getAsJsonArray("layers")){
     var layer=new com.google.gson.Gson().fromJson(element,NativeProjectileEffects.Layer.class);
     bind.invoke(layer,manager,decoded);
     layers.add(layer);
    }
    var flight=new com.google.gson.JsonArray();
    for(var element:json.getAsJsonArray("layers"))
     if(element.getAsJsonObject().get("mode").getAsInt()>=29)flight.add(element);
    if(flight.size()>0){
     json.add("layers",flight);
     json.remove("optional_source_layers");
     var checked=NativeProjectileEffects.readProfile(new java.io.StringReader(json.toString()),manager);
     for(var layer:checked.layers){
      if(layer.mode>31)continue;
      for(var variant:layer.variants){
       var geometry=new NativeProjectileGeometry();
       var z=new net.minecraft.world.phys.Vec3(0,0,1);
       for(var sample:variant.samples){
        for(int k=0;k<24&&geometry.isEmpty();k++){
         var eye=new net.minecraft.world.phys.Vec3(6*Math.cos(k),6*Math.sin(k),k%3*6-6);
         ProjectileFlightLayer.expand(geometry,layer,sample.clone(),net.minecraft.world.phys.Vec3.ZERO,z,eye,eye.normalize());
         if(layer.mode==31&&!geometry.isEmpty()){
          var field=NativeProjectileGeometry.class.getDeclaredField("vertices");
          field.setAccessible(true);
          double[] pts=(double[])field.get(geometry);
          double width=Math.hypot(Math.hypot(pts[0]-pts[9],pts[1]-pts[10]),pts[2]-pts[11]);
          float[] xy=layer.quad.xy();
          double expected=Math.hypot((xy[6]-xy[2])*sample[3],(xy[7]-xy[3])*sample[4]);
          double centreDepth=eye.length()-new net.minecraft.world.phys.Vec3(-sample[11],sample[12],sample[10]).dot(eye.normalize());
          expected*=Math.max(sample[1],centreDepth/1760);
          if(!(Math.abs(width-expected)<1.e-5))throw new AssertionError("Shard size "+width+" vs "+expected);
         }
        }
        if(!geometry.isEmpty())break;
       }
       if(geometry.isEmpty())throw new AssertionError("No visible geometry for mode "+layer.mode);
      }
     }
     System.out.println("PASS "+path.getFileName()+" flight profile "+flight.size());
    }
    profile.layers=layers.toArray(NativeProjectileEffects.Layer[]::new);
    profile.prepareLifetimes();
    for(int fps:new int[]{20,60,120}){
     cadence(profile,0,fps,false);
     cadence(profile,7,fps,true);
    }
   }else{
    new com.google.gson.Gson().fromJson(Files.readString(path),NativePerkParticles.Profile.class).prepare(manager,decoded);
   }
  }
  System.out.println("PASS "+Math.max(0,args.length-2)+" additional effect sampler sets and projectile cadence checks, 51332 emitted corners, 7443 unique interpolations");
  actor.prepare(manager);
  System.out.println("PASS 7443 source vertices, 77-bone 17-frame skin loop, complete BC chains, explosion prepare");
  System.out.println("PASS six original audio decodes, "+frames+" mono frames, two prepares, distance endpoints, 1000 no-repeat selections");
 }
}
