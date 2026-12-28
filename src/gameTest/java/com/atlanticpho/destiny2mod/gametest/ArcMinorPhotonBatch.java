package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.GuardianElement;
import com.atlanticpho.destiny2mod.ability.GuardianMobility;
import com.atlanticpho.destiny2mod.ability.GuardianSkillDefinitions;
import com.atlanticpho.destiny2mod.ability.NativeClassAnimations;
import com.atlanticpho.destiny2mod.ability.NativeMeleeAnimations;
import com.atlanticpho.destiny2mod.ability.NativeMeleeGameplay;
import com.atlanticpho.destiny2mod.armor.GuardianClass;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.GuardianActionClient;
import com.atlanticpho.destiny2mod.client.animation.GuardianMotionClips;
import net.minecraft.world.entity.player.Player;
import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.client.render.MeshShaders;
import com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

/** Test-only accepted-input, body, cast-owned draw and real PCM witnesses. */
public final class ArcMinorPhotonBatch {
    private record Case(long inventory,GuardianClass guardian,String name,int slot,int choice,Set<String> sequences,Set<String> drawSequences,Set<String> audioSequences,Set<String> surfaceSequences,Map<String,Integer> audioWorks,Set<String> drawWorks){}
    private record Audio(long cast,int playback,int sequence,int work){}
    private record Stream(int playback,int sequence,int work){}
    private final List<Case> cases=new ArrayList<>();
    private final List<Map<String,Object>> results=new ArrayList<>();
    interface Host {
        void setupCase(GuardianClass kind,long item,boolean amplified,boolean longSlam,java.util.function.BiConsumer<UUID,Set<UUID>> ready);
        void captureFrame(String label);
    }
    private final Host host;
    private Map<String,Object> normalBallTrial,shortSlamTrial;
    private final Map<Long,Long> slamStarts=new TreeMap<>(),slamEnds=new TreeMap<>();
    private final Map<Long,Float> slamScreenWeight=new TreeMap<>(),slamScreenSpeed=new TreeMap<>();
    private static final String DIVE_LAYER="body/80C32D80/16/80C37E8F";
    private static final String SLAM_SCREEN="screen/80C32D80/25/80C37E9E/80C3C1B7";
    private final Map<UUID,List<BallLightningWavePacket>> ballWaves=new LinkedHashMap<>();
    private final Path output;
    private final String pack;
    private final Map<Long,Set<String>> clips=new TreeMap<>(),phases=new TreeMap<>(),materials=new TreeMap<>();
    record BeamPositions(int branch,net.minecraft.world.phys.Vec3 projectile,net.minecraft.world.phys.Vec3 marker){}
    private record Layer(int sequence,int work,String particle,BeamPositions beam){}
    private final Map<Long,Set<String>> exactDraws=new TreeMap<>();
    private final Map<Long,Map<String,Object>> combinationAuxiliary=new TreeMap<>();
    private final Map<Integer,BeamPositions> lastDrawnEndpoints=new TreeMap<>();
    private final Map<String,Object> primarySurface=new LinkedHashMap<>();
    private final IdentityHashMap<Object,Layer> geometry=new IdentityHashMap<>();
    private final Map<Long,Set<String>> drawnSources=new TreeMap<>();
    private static Audio placed;
    private final Set<Long> accepted=new LinkedHashSet<>();
    private final Set<String> events=new LinkedHashSet<>();
    private final List<Audio> sounds=new ArrayList<>();
    private final Set<Audio> placedSounds=new LinkedHashSet<>();
    private final Map<Stream,Long> samples=new ConcurrentHashMap<>();
    private final Consumer<NativeSolarGrenadeAudio.SourceEvent> previous=NativeSolarGrenadeAudio.sourceEventProbe;
    private static ArcMinorPhotonBatch active;
    private volatile boolean ready;
    private boolean selected;
    private volatile boolean input;
    private volatile UUID playerId;
    private volatile float minimumHealth=Float.POSITIVE_INFINITY, startingHealth=Float.NaN;
    private int index,ticks,elapsed;
    private long wallDeadline=Long.MIN_VALUE;
    private volatile int payments,chargesBefore=-1,minimumCharges=-1;
    private final List<ChainLightningHitPacket> chainHits=new ArrayList<>();
    private long firstInput;
    private Set<UUID> targets=Set.of();
    private static String hex(int value){return String.format(Locale.ROOT,"%08X",value);}
    private Case current(){return cases.get(index);}
    private boolean owner(int id){var player=Minecraft.getInstance().player;return input&&player!=null&&player.getId()==id;}
    ArcMinorPhotonBatch(Host host,Path output,Set<String> required)throws Exception{
        this.host=host;this.output=output;
        var plan=JsonParser.parseString(Files.readString(Path.of(System.getProperty("destiny2mod.guardianFeedbackPlan")))).getAsJsonObject();
        var bytes=Files.readAllBytes(Path.of(System.getProperty("destiny2mod.guardianFeedbackPlan")));
        String digest=HexFormat.of().formatHex(java.security.MessageDigest.getInstance("SHA-256").digest(bytes));
        if(!digest.equalsIgnoreCase(System.getProperty("destiny2mod.guardianFeedbackPlanSha256","")))throw new IllegalArgumentException("Frozen Arc plan mismatch");
        pack=String.valueOf(Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName").invoke(null));
        if(!MeshShaders.isIrisShaderPackInUse()||!pack.toLowerCase(Locale.ROOT).contains("photon"))throw new IllegalStateException("Requested Photon, current pack="+pack);
        var names=new HashSet<String>();
        for(var value:plan.getAsJsonArray("arc_minor_cases")){
            var row=value.getAsJsonObject();long item=row.get("inventory").getAsLong();int slot=row.get("slot").getAsInt();
            var kind=GuardianClass.valueOf(row.get("guardian").getAsString());var entry=GuardianSkillDefinitions.entry(kind,GuardianElement.ARC,item).orElseThrow();
            int choice=choose(kind,slot,item,entry.nameZh(),row.get("legacy_choice").getAsInt());
            var workKeys=new TreeMap<String,Integer>();
            if(row.has("required_audio_works"))for(var work:row.getAsJsonArray("required_audio_works")){
                var w=work.getAsJsonObject();
                workKeys.put(w.get("sequence").getAsString()+"/"+w.get("work").getAsInt(),
                        w.has("paid_phase")?w.get("paid_phase").getAsInt():-1);
            }
            cases.add(new Case(item,kind,entry.nameZh(),slot,choice,strings(row,"required_sequences"),strings(row,"required_draw_sequences"),
                    strings(row,"required_audio_sequences"),strings(row,"surface_visual_alternatives"),workKeys,
                    row.has("required_draw_works")?strings(row,"required_draw_works"):Set.of()));names.add("arc_minor_"+item);
        }
        if(cases.size()!=24||names.size()!=24||!required.equals(names))throw new IllegalStateException("Expected the entire 24-item Arc roster");
        active=this;NativeSolarGrenadeAudio.sourceEventProbe=e->{
            if(previous!=null)previous.accept(e);
            if(e.owner()==null||!owner(e.owner().getId())||e.inventory()!=current().inventory())return;
            if(e.phase().equals("start"))audio(e.parent(),e.playbackIdentity(),e.sequence(),e.work());
            if(current().inventory()==1232050830L){
                events.add("audio/"+e.phase()+"/"+e.parent()+"/"+hex(e.sequence())+"/"+e.work()
                        +"/"+e.playbackIdentity()+"/"+e.owner().level().getGameTime());
            }
        };
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(this);
        prepare();
    }
    private static Set<String> strings(JsonObject row,String key){
        var out=new LinkedHashSet<String>();for(var s:row.getAsJsonArray(key))out.add(s.getAsString());return out;
    }
    private static int choose(GuardianClass kind,int slot,long item,String name,int legacy){
        if(slot==2){var opts=GuardianMobility.options(kind,GuardianElement.ARC);
            for(int i=0;i<opts.size();i++)if(opts.get(i).inventoryHash()==item)return i;
            throw new IllegalArgumentException("Missing movement option "+item);}
        if(slot==3){var opts=NativeMeleeAnimations.options(kind,GuardianElement.ARC);
            for(int i=0;i<opts.size();i++)if(opts.get(i).inventoryHash()==item)return i;
            if(!opts.isEmpty())throw new IllegalArgumentException("Missing imported melee option "+item);}
        if(slot==1){var opts=NativeClassAnimations.options(kind,GuardianElement.ARC);
            for(int i=0;i<opts.size();i++)if(opts.get(i).entry()!=null&&opts.get(i).entry().inventoryHash()==item||opts.get(i).title().equals(name))return i;
            if(!opts.isEmpty())throw new IllegalArgumentException("Missing class option "+item);}
        return legacy;
    }
    private void prepare(){
        ready=selected=input=false;ticks=elapsed=payments=0;minimumHealth=Float.POSITIVE_INFINITY;startingHealth=Float.NaN;
        wallDeadline=Long.MIN_VALUE;placedSounds.clear();chainHits.clear();lastDrawnEndpoints.clear();primarySurface.clear();chargesBefore=minimumCharges=-1;
        upperPose=null;upperCast=0;upperClip=null;
        combinationAuxiliary.clear();
        ballWaves.clear();geometry.clear();drawnSources.clear();exactDraws.clear();accepted.clear();clips.clear();phases.clear();materials.clear();events.clear();sounds.clear();samples.clear();
        slamStarts.clear();slamEnds.clear();slamScreenWeight.clear();slamScreenSpeed.clear();
        host.setupCase(current().guardian(),current().inventory(),normalBallTrial!=null,shortSlamTrial!=null,(id,set)->{playerId=id;targets=Set.copyOf(set);ready=true;});
    }
    /** The server setup is separate from input. A cooldown increase witnesses a charged action. */
    @net.neoforged.bus.api.SubscribeEvent
    public void serverTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!ready||!(event.getEntity() instanceof net.minecraft.server.level.ServerPlayer p)||!p.getUUID().equals(playerId))return;
        float health=0;
        for(UUID target:targets)if(p.serverLevel().getEntity(target) instanceof net.minecraft.world.entity.LivingEntity live)health+=live.getHealth();
        var profile=current().slot()==3?NativeMeleeGameplay.profile(current().inventory()):null;
        if(profile!=null&&profile.mechanics().maxCharges()>1){
            int available=NativeMeleeGameplay.charges(p,profile);
            if(!input)chargesBefore=minimumCharges=available;
            else if(minimumCharges>=0)minimumCharges=Math.min(minimumCharges,available);
        }
        if(!input){startingHealth=health;return;}
        minimumHealth=Math.min(health,minimumHealth);
        if(current().slot()!=2){int value=p.getData(isClassCase()?com.atlanticpho.destiny2mod.light.ModAttachmentTypes.ABILITY_COOLDOWN.get():
                com.atlanticpho.destiny2mod.light.ModAttachmentTypes.MELEE_COOLDOWN.get());payments=Math.max(payments,value);}
    }
    public static void action(GuardianActionPacket p){
        var b=active;if(b!=null&&b.owner(p.entityId())&&p.action()>0&&p.start()>=b.firstInput&&p.instance()>0){
            b.accepted.add(p.instance());b.events.add("action/"+p.action()+"/"+p.instance());
        }
    }
    public static void paid(int owner,long cast,long inventory,int phase,long publishedTick){
        var b=active;if(b!=null&&b.owner(owner)&&inventory==b.current().inventory()){
            b.accepted.add(cast);b.events.add("paid/"+phase+"/"+cast);
            if(inventory==2708585276L){
                if(phase==NativeArcAbilityAudioPacket.START)b.slamStarts.putIfAbsent(cast,publishedTick);
                if(phase==NativeArcAbilityAudioPacket.END)b.slamEnds.putIfAbsent(cast,publishedTick);
            }
        }
    }
    public static void started(net.minecraft.world.entity.Entity owner,long cast,long inventory,Object phase){
        var b=active;if(b==null||!b.owner(owner.getId())||b.current().inventory()!=inventory)return;
        try{var f=phase.getClass().getDeclaredField("definition");f.setAccessible(true);var d=f.get(phase);var m=d.getClass().getDeclaredMethod("sequence");m.setAccessible(true);phase(owner.getId(),cast,inventory,(int)m.invoke(d));}
        catch(ReflectiveOperationException ex){throw new IllegalStateException(ex);}
    }
    public static void phase(int owner,long cast,long inventory,int sequence){
        var b=active;if(b!=null&&b.owner(owner)&&inventory==b.current().inventory())
            b.phases.computeIfAbsent(cast,k->new LinkedHashSet<>()).add(hex(sequence));
    }
    public static void contact(ArcGrenadeContactPacket p){
        var b=active;if(b!=null&&b.owner(p.owner())&&p.inventory()==b.current().inventory())
            b.events.add("contact/"+p.kind()+"/"+p.paid());
    }
    public static void wave(BallLightningWavePacket p){
        var b=active;if(b!=null&&b.owner(p.owner())&&b.current().inventory()==1232050830L){
            b.events.add("wave/"+p.wave()+"/"+p.last()+"/"+p.cast());
            b.ballWaves.computeIfAbsent(p.projectile(),ignored->new ArrayList<>()).add(p);
        }
    }
    public static void chain(ChainLightningHitPacket p){
        var b=active;if(b!=null&&b.owner(p.owner())&&b.current().inventory()==1232050831L&&b.targets.contains(p.targetUuid())){
            b.events.add("chain/"+p.primary()+"/"+p.cast());
            b.chainHits.add(p);
        }
    }
    public static void movementSkin(long cast,String clip,String bone){
        var batch=active;if(batch!=null&&batch.input&&batch.current().slot()==2
                &&Set.of("torso","head","leftArm","rightArm","leftLeg","rightLeg").contains(bone))batch.body(cast,clip);
    }
    void body(long cast,String clip){if(input&&cast>0)clips.computeIfAbsent(cast,k->new LinkedHashSet<>()).add(clip);}
    public static void placing(long inventory,int sequence,int work,net.minecraft.world.entity.Entity owner,long cast){
        var b=active;placed=b!=null&&owner!=null&&b.owner(owner.getId())&&b.current().inventory()==inventory?new Audio(cast,0,sequence,work):null;
    }
    public static void placedPlayback(Object playback){
        var b=active;var s=placed;
        if(b!=null&&s!=null){
            var voice=new Audio(s.cast(),System.identityHashCode(playback),s.sequence(),s.work());
            b.sounds.add(voice);b.placedSounds.add(voice);
        }
    }
    static void observedSlamScreen(int owner,long cast,float weight,float sourceSpeed){
        var b=active;
        if(b==null||!b.owner(owner)||b.current().inventory()!=2708585276L||!(weight>0&&sourceSpeed>0))return;
        b.slamScreenWeight.merge(cast,weight,Math::max);b.slamScreenSpeed.merge(cast,sourceSpeed,Math::max);
    }
    public static void endPlacement(){placed=null;}
    void audio(long cast,int playback,int seq,int work){if(input&&playback!=0)sounds.add(new Audio(cast,playback,seq,work));}
    void pcm(int playback,int seq,int work,int nonzero){if(nonzero>0)samples.merge(new Stream(playback,seq,work),(long)nonzero,Long::sum);}
    public static boolean observing(){var b=active;return b!=null&&b.input;}
    public static void geometry(Object geo,int sequence,int work,String particle,BeamPositions beam){
        if(observing())active.geometry.put(geo,new Layer(sequence,work,particle,beam));
    }
    static boolean requiresDraw(String key){return observing()&&active.current().drawWorks().contains(key);}
    static boolean requiresDrawKind(String kind){return observing()&&active.current().drawWorks().stream().anyMatch(key->key.startsWith(kind+"/"));}
    static void exactDraw(long cast,int owner,String key){
        if(requiresDraw(key)&&active.owner(owner))active.exactDraws.computeIfAbsent(cast,k->new LinkedHashSet<>()).add(key);
    }
    static boolean observingChain(){return observing()&&active.current().inventory()==1232050831L;}
    static boolean observingCombination(){return observing()&&active.current().inventory()==2716335211L;}
    static void combinationAuxiliary(int owner,long cast,String stage,Map<String,?> values){
        if(observingCombination()&&active.owner(owner))
            active.combinationAuxiliary.computeIfAbsent(cast,k->new LinkedHashMap<>()).putIfAbsent(stage,values);
    }
    static void primarySurface(long cast,UUID target,String material,int vertices){
        var b=active;
        if(b.chainHits.stream().noneMatch(hit->hit.primary()&&hit.cast()==cast&&target.equals(hit.targetUuid())))return;
        b.primarySurface.put("cast",cast);b.primarySurface.put("target",target);b.primarySurface.put("material",material);
        b.primarySurface.put("sequence","80C311F6");b.primarySurface.put("work",15);b.primarySurface.put("vertices",vertices);
    }
    public static void drawn(int owner,long cast,String material,Object geometry){
        var b=active;if(b==null||!b.owner(owner))return;
        b.raster(owner,cast,List.of(material));
        var layer=b.geometry.get(geometry);
        if(layer!=null&&layer.beam()!=null&&b.accepted.contains(cast))
            b.lastDrawnEndpoints.put(layer.beam().branch(),layer.beam());
        if(layer!=null)b.drawnSources.computeIfAbsent(cast,k->new LinkedHashSet<>()).add(hex(layer.sequence())+"/"+layer.particle()+"/"+material);
        if(layer!=null&&layer.work()>=0)exactDraw(cast,owner,"particle/"+hex(layer.sequence())+"/"+layer.work()+"/"+layer.particle());
    }
    public static void placedBarricade(com.atlanticpho.destiny2mod.client.render.NativeBarricadePresentation.Event wall){
        var b=active;if(b==null||!b.owner(wall.ownerId())||b.current().inventory()!=wall.inventoryHash())return;
        if(wall.kind()==BarricadeLifecyclePacket.PLACED){
            b.accepted.add(wall.castIdentity());b.events.add("barricade_placed/"+wall.castIdentity());
            b.wallDeadline=wall.deadline();
        }else if(wall.kind()==BarricadeLifecyclePacket.TERMINAL&&b.accepted.contains(wall.castIdentity())){
            b.events.add("barricade_terminal/"+wall.castIdentity());
        }
    }
    private boolean terminalWallPcm(){
        for(var voice:placedSounds)if(events.contains("barricade_terminal/"+voice.cast())
                &&samples.getOrDefault(new Stream(voice.playback(),voice.sequence(),voice.work()),0L)>0)return true;
        return false;
    }
    void endFrame(){geometry.clear();}
    void raster(int owner,long cast,List<String> tags){if(owner(owner)&&!tags.isEmpty())materials.computeIfAbsent(cast,k->new LinkedHashSet<>()).addAll(tags);}
    void tick()throws Exception{
        var mc=Minecraft.getInstance();var c=current();
        ++ticks;
        if(wallDeadline==Long.MIN_VALUE&&ticks>380||wallDeadline!=Long.MIN_VALUE&&mc.level.getGameTime()>wallDeadline+135){
            finish("case timed out");return;
        }
        var l=GuardianSkillClient.loadout;if(!ready||mc.player==null||l==null||l.guardianClass()!=c.guardian().ordinal())return;
        if(!selected){if(!mc.player.onGround())return;NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,c.slot(),c.choice()));selected=true;elapsed=0;return;}
        int actual=switch(c.slot()){case 1->l.classAbility();case 2->l.jump();case 3->l.melee();default->-1;};
        if(actual!=c.choice()||!input&&AbilityClient.arcBusy())return;
        if(!input&&!Float.isFinite(startingHealth))return;
        if(++elapsed<10&&!input)return;
        if(!input){input=true;firstInput=mc.level.getGameTime();elapsed=0;}
        long item=c.inventory();boolean dash=item==2708585276L||item==2708585277L;
        if(elapsed==0){
            if(dash){mc.options.keyUp.setDown(true);mc.options.keySprint.setDown(true);}
            else if(c.slot()==1){KeyMapping.click(AbilityClient.KEY.getKey());}
            else if(c.slot()==2){mc.options.keyJump.setDown(true);}
            else AbilityClient.MELEE.setDown(true);
        }
        if(c.slot()==2){if(elapsed==2||elapsed==10)mc.options.keyJump.setDown(false);if(elapsed==5)mc.options.keyJump.setDown(true);}
        if(dash){
            if(item==2708585276L){if(elapsed==23)mc.options.keyJump.setDown(true);if(elapsed==25)mc.options.keyJump.setDown(false);}
            if(elapsed==(item==2708585276L?23:34))AbilityClient.MELEE.setDown(true);
            if(elapsed==(item==2708585276L?32:43)){AbilityClient.MELEE.setDown(false);mc.options.keyUp.setDown(false);mc.options.keySprint.setDown(false);}
        }else if(c.slot()==3&&elapsed==(item==2708585279L?30:9))AbilityClient.MELEE.setDown(false);
        if(elapsed==15||elapsed==40)host.captureFrame("arc_minor_"+item+(item==1232050830L?(normalBallTrial==null?"_normal":"_amplified"):item==2708585276L?(shortSlamTrial==null?"_short":"_long"):"")+"_"+elapsed);
        if(elapsed>=135&&(wallDeadline==Long.MIN_VALUE||terminalWallPcm()))finish(null);
    }
    private static void releaseKeys(){
        var opts=Minecraft.getInstance().options;opts.keyUp.setDown(false);opts.keySprint.setDown(false);opts.keyJump.setDown(false);AbilityClient.MELEE.setDown(false);
    }
    private void finish(String err)throws Exception{
        releaseKeys();var c=current();var failures=new ArrayList<String>();if(err!=null)failures.add(err);
        var read=new ArrayList<Map<String,Object>>();var seqs=new HashSet<String>();var mats=new HashSet<String>();var body=new HashSet<String>();
        for(long cast:accepted){seqs.addAll(phases.getOrDefault(cast,Set.of()));mats.addAll(materials.getOrDefault(cast,Set.of()));body.addAll(clips.getOrDefault(cast,Set.of()));}
        var startedVoices=new ArrayList<Map<String,Object>>();
        for(var s:new LinkedHashSet<>(sounds)){
            if(!accepted.contains(s.cast()))continue;
            long n=samples.getOrDefault(new Stream(s.playback(),s.sequence(),s.work()),0L);
            var voice=Map.<String,Object>of("cast",s.cast(),"sequence",hex(s.sequence()),"work",s.work(),"playback",s.playback(),"nonzero_samples",n);
            startedVoices.add(voice);if(n>0)read.add(voice);
        }
        if(accepted.isEmpty()||!input)failures.add("no server accepted action");
        if(chargesBefore>=0){
            if(chargesBefore-minimumCharges!=1)failures.add("expected exactly one spent melee charge");
        }else if(c.slot()!=2&&payments==0)failures.add("no cooldown charge");
        if(body.isEmpty())failures.add("no composed client body clip for accepted identity");
        boolean barrier=c.inventory()==489583096L||c.inventory()==489583097L;
        boolean wallPlaced=accepted.stream().anyMatch(id->events.contains("barricade_placed/"+id));
        if(barrier&&!wallPlaced)failures.add("missing server-placed shield");
        if(barrier&&!terminalWallPcm())failures.add("no actual terminal shield Work with matching nonzero PCM");
        if(mats.isEmpty())failures.add("no cast-owned drawn material");if(read.isEmpty())failures.add("no original Work with matching nonzero PCM");
        var missing=new TreeSet<>(c.sequences());missing.removeAll(seqs);if(!missing.isEmpty())failures.add("missing source phases "+missing);
        Set<String> particles=new HashSet<>();for(long id:accepted)for(var layer:drawnSources.getOrDefault(id,Set.of()))particles.add(layer.substring(0,8));
        var missingDraw=new TreeSet<>(c.drawSequences());missingDraw.removeAll(particles);if(!missingDraw.isEmpty())failures.add("source phases without a positive-count returned particle draw "+missingDraw);
        boolean slam=c.inventory()==2708585276L,shortSlam=slam&&shortSlamTrial==null;
        var missingExact=new TreeSet<>(c.drawWorks());
        if(shortSlam){missingExact.remove(DIVE_LAYER);missingExact.remove(SLAM_SCREEN);}
        for(long id:accepted)missingExact.removeAll(exactDraws.getOrDefault(id,Set.of()));
        if(!missingExact.isEmpty())failures.add("missing completed source draws for accepted cast "+missingExact);
        if(slam){
            if(slamStarts.size()!=1||!slamStarts.keySet().equals(slamEnds.keySet()))failures.add("slam requires its own paid start and landing end");
            for(long id:slamStarts.keySet()){
                long duration=slamEnds.getOrDefault(id,slamStarts.get(id))-slamStarts.get(id);
                if(shortSlam&&(duration>=12||exactDraws.getOrDefault(id,Set.of()).contains(DIVE_LAYER)))
                    failures.add("short landing did not precede the source 0.594s gate");
                if(!shortSlam&&(duration<12||!exactDraws.getOrDefault(id,Set.of()).containsAll(c.drawWorks())
                        ||!slamScreenWeight.containsKey(id)||!slamScreenSpeed.containsKey(id)))
                    failures.add("long airborne action did not return its authored delayed body and velocity-weighted screen");
                if(!events.contains("contact/RECIPIENT/"+id)||!events.contains("contact/CONTACT/"+id))
                    failures.add("missing paid recipient or landing contact for slam "+id);
            }
        }
        if(!c.surfaceSequences().isEmpty()&&Collections.disjoint(particles,c.surfaceSequences()))failures.add("no actual surface child drew after slam");
        var missingAudio=new TreeSet<>(c.audioSequences());for(var s:read)missingAudio.remove(s.get("sequence"));if(!missingAudio.isEmpty())failures.add("no PCM for original sound sequence "+missingAudio);
        var missingWorks=new TreeSet<>(c.audioWorks().keySet());
        for(var s:read){
            var key=s.get("sequence")+"/"+s.get("work");var phase=c.audioWorks().get(key);
            if(phase!=null&&(phase<0||events.contains("paid/"+phase+"/"+s.get("cast"))))missingWorks.remove(key);
        }
        if(!missingWorks.isEmpty())failures.add("no PCM for original sound Work on its accepted phase "+missingWorks);
        if(c.inventory()==1232050830L){
            var waves=ballWaves.values().stream().flatMap(List::stream).filter(w->w.wave()>0).toList();
            int expected=normalBallTrial==null?1:3;
            boolean complete=waves.size()==expected;
            for(int i=0;complete&&i<expected;i++){
                var w=waves.get(i);
                complete=w.wave()==i+1&&w.last()==(i+1==expected)&&w.cast()==waves.getFirst().cast()
                        &&accepted.contains(w.cast())&&w.projectile().equals(waves.getFirst().projectile());
            }
            if(!complete)failures.add("expected "+expected+" ordered discharges and final from one paid carrier");
        }
        if(c.inventory()==1232050831L){
            if(accepted.stream().noneMatch(id->events.contains("chain/true/"+id)&&events.contains("chain/false/"+id)))
                failures.add("missing first hit and chained recipient");
            if(!lastDrawnEndpoints.keySet().equals(Set.of(0,1)))failures.add("missing rendered endpoints for one or both original beam branches");
            if(primarySurface.isEmpty())failures.add("missing first recipient's material Work on its drawn model");
            if(startedVoices.stream().anyMatch(voice->"80A5B634".equals(voice.get("sequence"))))
                failures.add("local-recipient Work played on a remote golem");
        }
        if(c.inventory()==2708585279L&&accepted.stream().noneMatch(id->events.contains("paid/"+NativeArcAbilityAudioPacket.COMMIT+"/"+id)
                &&events.contains("paid/"+NativeArcAbilityAudioPacket.RELEASE_ATTACK+"/"+id)))failures.add("missing committed release and attack for the same cast");
        var row=new LinkedHashMap<String,Object>();row.put("case","arc_minor_"+c.inventory());row.put("name",c.name());row.put("normal_input",input);row.put("shaderpack",pack);
        row.put("fixture_health_before",Float.isFinite(startingHealth)?startingHealth:null);row.put("fixture_health_min",Float.isFinite(minimumHealth)?minimumHealth:null);
        if(c.slot()==3&&!(minimumHealth<startingHealth))failures.add("no damage to a placed living recipient");
        if(chargesBefore>=0){row.put("melee_charges_before",chargesBefore);row.put("melee_charges_min",minimumCharges);}
        if(c.inventory()==1232050831L){
            row.put("rendered_beam_endpoints",new TreeMap<>(lastDrawnEndpoints));
            row.put("drawn_primary_body_surface",Map.copyOf(primarySurface));
        }
        if(!chainHits.isEmpty())row.put("chain_edges",chainHits.stream().map(hit->Map.of(
                "cast",hit.cast(),"primary",hit.primary(),"target",hit.targetUuid(),
                "start",List.of(hit.start().x,hit.start().y,hit.start().z),
                "end",List.of(hit.end().x,hit.end().y,hit.end().z),
                "distance_blocks",hit.start().distanceTo(hit.end()))).toList());
        row.put("paid_cooldown_max",payments);row.put("accepted_ids",List.copyOf(accepted));row.put("actual_events",Set.copyOf(events));
        row.put("actual_source_work_draws",new TreeMap<>(exactDraws));
        if(c.inventory()==2716335211L)row.put("combination_auxiliary",new TreeMap<>(combinationAuxiliary));
        row.put("body_clips",new TreeMap<>(clips));row.put("source_phases",new TreeMap<>(phases));row.put("raster_materials",new TreeMap<>(materials));
        row.put("drawn_source_particles",new TreeMap<>(drawnSources));row.put("actual_source_audio_starts",startedVoices);row.put("matching_pcm",read);row.put("visual_acceptance",false);row.put("audible_acceptance",false);
        row.put("all_logic_passed",failures.isEmpty());row.put("failure",String.join("; ",failures));
        if(slam){
            row.put("long_drop",!shortSlam);row.put("paid_start_ticks",new TreeMap<>(slamStarts));row.put("paid_end_ticks",new TreeMap<>(slamEnds));
            row.put("screen_max_positive_weight",new TreeMap<>(slamScreenWeight));row.put("screen_max_source_speed",new TreeMap<>(slamScreenSpeed));
            if(shortSlam){shortSlamTrial=row;prepare();return;}
            var combined=new LinkedHashMap<>(row);combined.put("short_trial",shortSlamTrial);
            if(!Boolean.TRUE.equals(shortSlamTrial.get("all_logic_passed")))failures.add("short trial: "+shortSlamTrial.get("failure"));
            combined.put("all_logic_passed",failures.isEmpty());combined.put("failure",String.join("; ",failures));row=combined;shortSlamTrial=null;
        }
        if(c.inventory()==1232050830L){
            row.put("amplified",normalBallTrial!=null);
            row.put("wave_packets",ballWaves.values().stream().flatMap(List::stream)
                    .map(w->Map.of("cast",w.cast(),"projectile",w.projectile().toString(),"wave",w.wave(),"final",w.last())).toList());
            if(normalBallTrial==null){normalBallTrial=row;prepare();return;}
            var combined=new LinkedHashMap<>(row);
            combined.put("normal_trial",normalBallTrial);
            if(!Boolean.TRUE.equals(normalBallTrial.get("all_logic_passed"))){
                failures.add("normal trial: "+normalBallTrial.get("failure"));combined.put("all_logic_passed",false);
            }
            combined.put("failure",String.join("; ",failures));row=combined;normalBallTrial=null;
        }
        results.add(row);
        Files.writeString(output.resolve("arc-minor-cases.json"),new GsonBuilder().setPrettyPrinting().create().toJson(results));
        ready=input=false;if(++index<cases.size())prepare();
    }
    long inventory(){return current().inventory();}
    boolean isClassCase(){return current().slot()==1;}
    boolean done(){return index==cases.size();}
    // The upper action is baked into a new ground pose before the skin asks for bones.
    private GuardianMotionClips.Clip upperPose;
    private long upperCast;
    private String upperClip;
    public static void upperComposed(Player owner,GuardianMotionClips.Clip source,GuardianMotionClips.Clip result){
        var batch=active;
        if(batch==null||!batch.owner(owner.getId())||owner!=Minecraft.getInstance().player)return;
        var motion=GuardianActionClient.motion(owner);
        if(motion!=null&&motion.clip()==source&&motion.definition().upperBodyOnly()){
            batch.upperPose=result;
            batch.upperCast=GuardianActionClient.actionInstance(owner);
            batch.upperClip=motion.definition().clip();
        }
    }
    public static void upperSkin(Player owner,GuardianMotionClips.Clip pose,String bone){
        var batch=active;
        if(batch==null||batch.upperPose!=pose||!batch.owner(owner.getId())||owner!=Minecraft.getInstance().player
                ||(!bone.equals("rightArm")&&!bone.equals("leftArm"))
                ||batch.upperCast!=GuardianActionClient.actionInstance(owner))return;
        batch.body(batch.upperCast,batch.upperClip);
    }
    List<Map<String,Object>> results(){return List.copyOf(results);}
    void close(){ready=input=false;active=null;net.neoforged.neoforge.common.NeoForge.EVENT_BUS.unregister(this);NativeSolarGrenadeAudio.sourceEventProbe=previous;releaseKeys();}
}
