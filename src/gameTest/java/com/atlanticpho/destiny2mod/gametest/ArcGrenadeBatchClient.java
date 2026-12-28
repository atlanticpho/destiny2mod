package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.client.GuardianSkillClient;
import com.atlanticpho.destiny2mod.ability.*;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.client.AbilityClient;
import com.atlanticpho.destiny2mod.client.render.NativeSolarGrenadeAudio;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.network.*;
import com.google.gson.GsonBuilder;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import net.minecraft.client.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/** One ordered batch. Only production loadout selection and the normal grenade key initiate throws. */
public final class ArcGrenadeBatchClient {
    interface Host { void setupCase(GuardianClass kind,long inventory,java.util.function.BiConsumer<UUID,Set<UUID>> ready); void captureFrame(String label); }
    private record Read(int playback,int sequence,int work){}
    private record Event(long paid,int playback,int sequence,int work,String phase,long tick){}
    private record ThrowSound(int sequence,int work){}
    private static final Map<Long,ThrowSound> ORDINARY_THROW_SOUNDS=Map.of(
            146194908L,new ThrowSound(0x80C38A11,0),1582574009L,new ThrowSound(0x80C349A0,0),
            1713935764L,new ThrowSound(0x80C388E9,0),2909720723L,new ThrowSound(0x80C3DC07,1),
            2994412667L,new ThrowSound(0x80C3D9CA,1),4198689901L,new ThrowSound(0x80C3AD31,1));
    private record Fact(int cooldown,long selected,Set<Long> casts,boolean primary,boolean child,float health){}
    private static ArcGrenadeBatchClient active;
    private final Host host;
    private final Path output;
    private final List<GuardianSkillDefinitions.Entry> options=NativeGrenadeAnimations.options(GuardianClass.TITAN,GuardianElement.ARC);
    private final List<Map<String,Object>> results=new ArrayList<>();
    private final Map<Read,Long> signal=new ConcurrentHashMap<>();
    private final List<Event> events=new ArrayList<>();
    private final List<ArcGrenadeContactPacket> hits=new ArrayList<>();
    private final Consumer<NativeSolarGrenadeAudio.SourceEvent> prior=NativeSolarGrenadeAudio.sourceEventProbe;
    private volatile UUID expectedOwner;
    private volatile Set<UUID> targets=Set.of();
    private volatile boolean ready;
    private volatile Fact fact;
    private int index,age,elapsed,payments,previousCooldown,selectionAge;
    private long inventory;
    private boolean input,primary,derived;
    private float initialHealth=Float.NaN,minHealth;
    private final Map<Long,Map<String,Integer>> submitted=new HashMap<>();
    private final Map<Long,Map<String,Integer>> transparent=new HashMap<>();
    private final Map<Long,Map<String,Set<String>>> flightMaterials=new HashMap<>();
    private long drawingCast;
    private String drawingSequence;
    private boolean drewPart;
    private final Map<UUID,Long> seekerBirths=new ConcurrentHashMap<>();
    public static void collected(long paid,int sequence){
        if(active==null)return;
        active.submitted.computeIfAbsent(paid,k->new TreeMap<>()).merge(Integer.toHexString(sequence),1,Integer::sum);
    }
    public static void beginFlightDraw(int owner,long paid,int sequence){
        if(active==null)return;
        var player=Minecraft.getInstance().player;
        active.drawingCast=player!=null&&player.getId()==owner?paid:0;
        active.drawingSequence=Integer.toHexString(sequence);
        active.drewPart=false;
    }
    public static void flightMaterialDrawn(String material){
        if(active==null||active.drawingCast==0)return;
        active.drewPart=true;
        active.flightMaterials.computeIfAbsent(active.drawingCast,k->new TreeMap<>())
                .computeIfAbsent(active.drawingSequence,k->new TreeSet<>()).add(material);
    }
    public static void endFlightDraw(){
        if(active==null)return;
        if(active.drewPart)active.transparent.computeIfAbsent(active.drawingCast,k->new TreeMap<>())
                .merge(active.drawingSequence,1,Integer::sum);
        active.drawingCast=0;
    }
    @SubscribeEvent public void projectileJoined(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event){
        if(event.getLevel().isClientSide()||!ready)return;
        if(event.getEntity() instanceof GuardianSkillProjectileEntity g&&g.isDerivedProjectile()&&g.inventoryHash()==inventory&&g.getOwner()!=null&&g.getOwner().getUUID().equals(expectedOwner))
            seekerBirths.put(g.getUUID(),g.castIdentity());
        if(event.getEntity() instanceof PulseGrenadeEntity g&&g.isDerivedProjectile()&&g.inventoryHash()==inventory)
            seekerBirths.put(g.getUUID(),g.paidCast());
    }
    private final Set<Long> casts=new LinkedHashSet<>();
    ArcGrenadeBatchClient(Host host,Path output,Set<String> features){
        this.host=host;this.output=output;
        var names=new HashSet<String>();for(var e:options)names.add("arc_grenade_"+e.inventoryHash());
        if(options.size()!=7||!names.equals(features))throw new IllegalStateException("Batch must exercise all seven installed Arc grenade definitions: "+names);
        active=this;NeoForge.EVENT_BUS.register(this);
        NativeSolarGrenadeAudio.sourceEventProbe=e->{
            if(prior!=null)prior.accept(e);
            if(e.inventory()==inventory)events.add(new Event(e.parent(),e.playbackIdentity(),e.sequence(),e.work(),e.phase(),Minecraft.getInstance().level.getGameTime()));
        };
        prepare();
    }
    public static void contact(ArcGrenadeContactPacket hit){
        if(active!=null&&active.inventory==hit.inventory())active.hits.add(hit);
    }
    void actionSound(long item,long paid,int playback,int sequence,int work,String phase){
        if(inventory==item)events.add(new Event(paid,playback,sequence,work,phase,Minecraft.getInstance().level.getGameTime()));
    }
    void pcm(int playback,int sequence,int work,int nonzero){
        if(nonzero>0)signal.merge(new Read(playback,sequence,work),(long)nonzero,Long::sum);
    }
    private void prepare(){
        inventory=options.get(index).inventoryHash();age=elapsed=payments=previousCooldown=0;input=primary=derived=false;
        initialHealth=Float.NaN;minHealth=Float.MAX_VALUE;casts.clear();events.clear();hits.clear();ready=false;fact=null;
        host.setupCase(GuardianClass.TITAN,inventory,(id,ids)->{expectedOwner=id;targets=ids;ready=true;});
    }
    @SubscribeEvent public void serverTick(PlayerTickEvent.Post event){
        if(!ready||!(event.getEntity() instanceof ServerPlayer p)||!p.getUUID().equals(expectedOwner))return;
        var chosen=NativeGrenadeAnimations.selected(p);Set<Long> identities=new LinkedHashSet<>();
        boolean root=false,child=false;float health=0;
        for(var e:p.serverLevel().getAllEntities()){
            if(e instanceof LivingEntity l&&targets.contains(l.getUUID()))health+=l.getHealth();
            if(e instanceof PulseGrenadeEntity g&&g.inventoryHash()==inventory&&g.ownerId()==p.getId()){
                identities.add(g.paidCast());if(g.isDerivedProjectile())child=true;else root=true;
            }else if(e instanceof GuardianSkillProjectileEntity g&&g.inventoryHash()==inventory&&g.getOwner()==p){
                identities.add(g.castIdentity());if(g.isDerivedProjectile())child=true;else root=true;
            }
        }
        fact=new Fact(p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get()),chosen==null?0:chosen.inventoryHash(),identities,root,child,health);
    }
    void tick()throws Exception{
        var f=fact;
        if(++age>340){finishCase("timed out waiting for paid throw or fixture");return;}
        if(!ready||f==null)return;
        if(Float.isNaN(initialHealth)){
            initialHealth=f.health();selectionAge=age;NetworkHandler.sendToServer(new SkillSelectionPacket(GuardianSkillClient.elementalLoadout,4,index));return;
        }
        if(!input){
            var loadout=com.atlanticpho.destiny2mod.client.GuardianSkillClient.loadout;
            if(age-selectionAge<6||f.selected()!=inventory||f.cooldown()!=0||loadout==null||loadout.grenade()!=index||AbilityClient.arcBusy())return;
            KeyMapping.click(AbilityClient.GRENADE.getKey());input=true;
            return;
        }
        if(f.cooldown()>previousCooldown)payments++;previousCooldown=f.cooldown();
        casts.addAll(f.casts());primary|=f.primary();derived|=f.child();minHealth=Math.min(minHealth,f.health());
        if(payments==0)return;
        ++elapsed;
        if(elapsed==7||elapsed==18||elapsed==32||elapsed==66)host.captureFrame("arc_grenade_"+inventory+"_"+elapsed);
        if(elapsed>=170)finishCase(null);
    }
    private void finishCase(String error)throws Exception{
        var accepted=events.stream().filter(e->casts.contains(e.paid())&&e.phase().equals("start")).toList();
        var reads=new ArrayList<Map<String,Object>>();
        var reported=new HashSet<Read>();
        for(var e:accepted){
            var read=new Read(e.playback(),e.sequence(),e.work());
            if(!reported.add(read))continue;
            var samples=signal.get(read);
            if(samples!=null)reads.add(Map.of("paid",e.paid(),"sequence",String.format("%08X",e.sequence()),"work",e.work(),"playback",e.playback(),"nonzero_samples",samples));
        }
        var row=new LinkedHashMap<String,Object>();row.put("case","arc_grenade_"+inventory);row.put("name",options.get(index).name());
        row.put("normal_input",input);row.put("payments",payments);row.put("paid_identities",List.copyOf(casts));row.put("primary_seen",primary);row.put("child_seen",derived);
        row.put("fixture_health_before",Float.isFinite(initialHealth)?initialHealth:0);row.put("fixture_health_min",minHealth);
        long paid=casts.size()==1?casts.iterator().next():0;
        var childIds=seekerBirths.entrySet().stream().filter(e->e.getValue()==paid).map(Map.Entry::getKey).collect(java.util.stream.Collectors.toSet());
        row.put("seeker_birth_uuids",childIds);row.put("submitted_frames",submitted.getOrDefault(paid,Map.of()));
        row.put("transparent_model_submissions",transparent.getOrDefault(paid,Map.of()));
        var materials=flightMaterials.getOrDefault(paid,Map.of());
        row.put("flight_materials_after_draw",materials);
        row.put("source_audio",List.copyOf(events));row.put("matching_pcm",reads);
        row.put("contacts",hits.stream().map(hit->{
            var contact=new LinkedHashMap<String,Object>();
            contact.put("kind",hit.kind().name());contact.put("paid",hit.paid());
            if(hit.subject()!=null)contact.put("subject",hit.subject().toString());
            contact.put("wave_age",hit.fieldAge());contact.put("target",hit.targetId());
            return contact;
        }).toList());
        var problems=new ArrayList<String>();if(error!=null)problems.add(error);
        if(payments!=1||!primary||casts.size()!=1)problems.add("expected one paid primary");
        if(minHealth>=initialHealth)problems.add("no fixture lost health");
        if(reads.isEmpty())problems.add("no paid Work6 matched a nonzero client stream");
        var throwSound=ORDINARY_THROW_SOUNDS.get(inventory);
        if(throwSound!=null){
            var starts=accepted.stream().filter(e->e.sequence()==throwSound.sequence()&&e.work()==throwSound.work()).toList();
            long samples=starts.stream().map(e->new Read(e.playback(),e.sequence(),e.work())).distinct()
                    .mapToLong(stream->signal.getOrDefault(stream,0L)).sum();
            row.put("paid_throw_sound",Map.of("sequence",Integer.toHexString(throwSound.sequence()),"work",throwSound.work(),
                    "starts",starts.size(),"nonzero_samples",samples));
            if(starts.size()!=1||samples==0)problems.add("expected one paid throw sound with nonzero PCM");
        }else if(inventory==2481624867L){
            long starts=accepted.stream().filter(e->e.sequence()==0x80C36C31&&e.work()==1).count();
            row.put("storm_throw_sound",Map.of("sequence","80C36C31","work",1,"starts",starts,
                    "status","ordinary_parent_unverified"));
            if(starts!=0)problems.add("ordinary Storm throw started W1 without its parent input");
        }
        if(inventory==146194908L){
            var ends=hits.stream().filter(h->h.kind()==ArcGrenadeContactPacket.Kind.CHILD_TERMINAL&&h.paid()==paid)
                    .map(ArcGrenadeContactPacket::subject).collect(java.util.stream.Collectors.toSet());
            if(childIds.isEmpty()||!ends.equals(childIds))problems.add("seeker spawn and terminal identities differ");
            if(!materials.getOrDefault("80c38a8d",Set.of()).contains("80C3671A"))problems.add("no seeker flight material draw");
        }
        if(inventory==2994412667L&&!materials.getOrDefault("80c3d9e8",Set.of()).contains("80C3722D"))
            problems.add("lightning grenade flight Work 6 did not draw its additional stage 7 material");
        if((inventory==1713935764L||inventory==2481624867L)&&hits.stream().filter(h->h.kind()==ArcGrenadeContactPacket.Kind.RECIPIENT&&h.fieldAge()>=0).map(ArcGrenadeContactPacket::fieldAge).distinct().count()<2)problems.add("fewer than two actual recipient waves");
        row.put("all_logic_passed",problems.isEmpty());row.put("failure",String.join(", ",problems));results.add(row);
        Files.writeString(output.resolve("grenade-cases.json"),new GsonBuilder().setPrettyPrinting().create().toJson(results));
        if(++index<options.size())prepare();
    }
    boolean done(){return index==options.size();}
    List<Map<String,Object>> results(){return List.copyOf(results);}
    void close(){ready=false;active=null;NativeSolarGrenadeAudio.sourceEventProbe=prior;NeoForge.EVENT_BUS.unregister(this);}
}
