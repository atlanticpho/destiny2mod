package com.atlanticpho.destiny2mod.gametest;

import java.util.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.item.*;
import com.atlanticpho.destiny2mod.perk.*;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.item.ItemStack;
import static com.atlanticpho.destiny2mod.perk.RollTrait.*;

/** Independent of the export list. Exercise both live columns on every registered weapon. */
final class RollCoverageProbe {
    private static void check(boolean ok,String why){if(!ok)throw new AssertionError(why);}
    private static long time(ServerPlayer p){return p.level().getGameTime();}
    private static ShotContext fire(ServerPlayer p,ItemStack g){
        SharedPerkEffects.fired(p,g);return ShotContext.capture(p,g);
    }
    private static boolean active(ItemStack g,String key,long now){
        return SharedPerkEffects.state(g).getLong("batch_r_"+key)>now;
    }
    // Live registry and curve evaluation for every legal column choice.
    // No proc is inferred from selection or a finite value.
    private static void measure(StringBuilder out,String name,String slot,ResourceLocation id,ItemStack gun){
        var data=GunDataAccess.gunData(gun).orElseThrow();
        var charge=data.getChargeTrigger();
        var shots=data.getTimedVolley();
        var stats=data.getNativePerkStats();
        out.append(name).append(',').append(slot).append(',').append(id.getPath())
                .append(',').append(SourceExpandedPerks.batteryDamage(gun))
                .append(',').append(SourceExpandedPerks.chargeOffsetMillis(gun))
                .append(',').append(charge==null?0:charge.duration(gun))
                .append(',').append(shots==null?1:shots.projectileCount)
                .append(',').append(SourceExpandedPerks.ammoGeneration(gun)).append(',');
        if(stats!=null&&stats.curves!=null)for(String key:new TreeSet<>(stats.curves.keySet()))
            out.append(key).append('=').append(stats.valueFor(gun,key,false)).append('|');
        out.append('\n');
    }
    // Counterfactual inputs are owned by this test. Never edit the resource generation.
    private static void fixed(StringBuilder out,String name,ResourceLocation id,ItemStack gun){
        var d=GunDataAccess.gunData(gun).orElseThrow();
        var source=d.getNativePerkStats();
        var accuracy=d.getSourceAccuracy();
        var inputs=accuracy==null?source:accuracy.inputs();
        String hash=id.getPath().substring("source_".length());
        var plain=new NativePerkStats();plain.base=inputs.base;plain.curves=source.curves;
        plain.slots=inputs.slots.stream().filter(slot->!hash.equals(slot.initial)).toList();
        var changes=new TreeMap<String,String>();
        for(var entry:source.curves.entrySet()){
            double before=plain.valueFor(gun,entry.getKey(),true);
            double after=source.valueFor(gun,entry.getKey(),true);
            check(Double.isFinite(before+after),"fixed input "+id);
            if(Math.abs(before-after)>1e-9)changes.put(entry.getKey(),before+">"+after);
        }
        if(accuracy!=null){
            for(int i=0;i<=1;i++){
                float a=accuracy.hipAngle(i,gun,plain),b=accuracy.hipAngle(i,gun,inputs);
                if(a!=b)changes.put("hip"+i,a+">"+b);
            }
        }
        long ms=d.getChargeTrigger()==null?0:d.getChargeTrigger().duration(gun);
        if(d.getSourceBow()!=null)check(ms==d.getSourceBow().drawTimeMillis,"double applied bow time "+name);
        if(hash.equals("689005463"))check(SourceExpandedPerks.chargeOffsetMillis(gun)==-40
            &&Math.abs(SourceExpandedPerks.batteryDamage(gun)-.98f)<1e-5,"missing fixed battery");
        else check(plain.slots.size()<inputs.slots.size(),"missing extra "+name+" "+id);
        out.append(name).append(',').append(hash).append(',').append(ms).append(',')
            .append(SourceExpandedPerks.batteryDamage(gun)).append(',').append(changes.size()).append(',');
        changes.forEach((key,value)->out.append(key).append('=').append(value).append('|'));
        out.append('\n');
    }
    private static String allSlots(ServerPlayer player){
        var fixedInputs=new StringBuilder("weapon,plug,ms,power,count,changed\n");
        var effects=new StringBuilder("weapon,slot,perk,power,offset,ms,shots,ammo,curves\n");
        int profiles=0,angles=0,reactive=0;
        var receipt=new StringBuilder("weapon,slot,perk,hip_start,hip_full,air_add,first_growth,scaled_growth\n");
        String[] slots={"archetypes","barrels","magazines","trait1","trait2","origin"};
        int choices=0,extras=0,curves=0,pools=0,parameters=0,rangeChanges=0,magazineChanges=0;
        var identities=new HashSet<ResourceLocation>();
        for(var e:WeaponPerkRegistry.getPools().entrySet()){
            var name=e.getKey().getPath();var pool=e.getValue();
            var item=name.equals("mindbendersambition")?ModRegistry.MINDBENDERS_GUN.get():
                    name.equals("mountaintop")?ModRegistry.MOUNTAINTOP_GUN.get():ModRegistry.GENERATED_GUNS.get(name).value();
            var gun=new ItemStack(item);
            ((GunItem)gun.getItem()).initializeStoredComponents(gun);
            var stats=GunDataAccess.gunData(gun).orElseThrow().getNativePerkStats();pools++;
            var profile=GunDataAccess.gunData(gun).orElseThrow().getSourceAccuracy();
            if(profile!=null)profiles++;
            var firstSlots=gun.copy();
            var columns=List.of(pool.archetypes(),pool.barrels(),pool.magazines(),pool.trait1(),pool.trait2(),pool.origin());
            for(int i=0;i<columns.size();i++)for(String key:new LinkedHashSet<>(columns.get(i))){
                var id=key.contains(":")?ResourceLocation.parse(key):ResourceLocation.fromNamespaceAndPath("destiny2mod",key);
                var def=WeaponPerkRegistry.getPerk(id.getPath());
                check(def!=null,"missing "+name+" "+id);
                var data=new WeaponPerkData(i==0?id:null,i==1?id:null,i==2?id:null,i==3?List.of(id):List.of(),0,
                        i==4?List.of(id):List.of(),0,i==5?List.of(id):List.of(),0,0,0,0,
                        WeaponPerkData.MasterworkStat.STABILITY,List.of());
                gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),data);
                check(TraitEffects.selected(data).equals(List.of(id)),"wrong selected slot "+name+" "+id);
                if(def.inventory_hash()!=null)check(SharedPerkEffects.has(gun,"",def.inventory_hash()),"identity "+id);
                if(!id.getPath().startsWith("source_")&&def.params()!=null
                        &&List.of("FRAME","RECOIL","RELOAD","MAGAZINE","UTILITY").contains(def.type())){
                    for(var param:def.params().entrySet()){
                        check(Math.abs(WeaponStats.sum(gun,param.getKey())-param.getValue())<1.e-5,
                                "legacy parameter "+name+" "+id+" "+param);
                        parameters++;
                    }
                }
                if(stats!=null&&stats.curves!=null)for(String curve:stats.curves.keySet()){
                    check(Double.isFinite(stats.valueFor(gun,curve,false)),"nonfinite "+curve+" "+name+" "+id);
                    if(curve.equals("range")||curve.equals("magazine")){
                        double initial=stats.valueFor(gun,curve,true);
                        double selected=stats.valueFor(gun,curve,false);
                        if(initial>0&&selected>0&&Math.abs(selected-initial)>1.e-5){
                            double ratio=Math.clamp(selected/initial,.05,20);
                            check(Math.abs(stats.ratioFor(gun,curve)-ratio)<1.e-5,"ratio "+curve+" "+name+" "+id);
                            if(curve.equals("range")){
                                rangeChanges++;
                                check(GunDataAccess.range(gun)>0&&GunDataAccess.effectiveRange(gun)>0
                                        &&Math.abs(GunDataAccess.falloffDistance(gun,WeaponStats.multiplier(gun,"range")*10)-10)<1.e-4,
                                        "range consumer "+name+" "+id);
                            }else magazineChanges++;
                        }
                    }
                    curves++;
                }
                check(GunDataAccess.magazineSize(gun)>0,"invalid magazine "+name+" "+id);
                receipt.append(name).append(",").append(slots[i]).append(",").append(id.getPath());
                if(profile!=null){
                    var inputs=profile.inputs();
                    float low=profile.hipAngle(0,gun,inputs),high=profile.hipAngle(1,gun,inputs);
                    float add=profile.airborneAdditive(true,gun,inputs);
                    float first=profile.shot(0,0,.1f,gun,inputs);
                    float scaled=profile.shot(0,0,.1f,gun,inputs,.5f);
                    for(int branch=0;branch<4;branch++){
                        float value=profile.shot(.25f,branch,.1f,gun,inputs);
                        check(Float.isFinite(value)&&value>=profile.fraction_bounds[0]&&value<=profile.fraction_bounds[1],"growth "+name+id);
                    }
                    check(Float.isFinite(low+high+add+first+scaled)&&profile.recover(first,.1f,gun,inputs)<=first,"angle "+name+id);
                    if(first!=scaled)reactive++;
                    receipt.append(",").append(low).append(",").append(high).append(",").append(add).append(",").append(first).append(",").append(scaled);
                    angles++;
                }else receipt.append(",,,,,");
                receipt.append("\n");
                measure(effects,name,slots[i],id,gun);
                choices++;identities.add(id);
            }
            for(var id:WeaponPerkRegistry.extraSourcePlugs(e.getKey())){
                check(WeaponPerkRegistry.getPerk(id.getPath())!=null,"unregistered extra "+name+" "+id);extras++;
                measure(effects,name,"extra",id,firstSlots);
                fixed(fixedInputs,name,id,firstSlots);
            }
        }
        try{
            java.nio.file.Files.writeString(java.nio.file.Path.of("perk-fixed-results.csv"),fixedInputs);
            java.nio.file.Files.writeString(java.nio.file.Path.of("perk-slot-effects.csv"),effects);
            java.nio.file.Files.writeString(java.nio.file.Path.of("perk-slot-angles.csv"),receipt);
        }catch(java.io.IOException ex){throw new AssertionError(ex);}
        check(profiles>=65&&reactive>0,"missing ballistic profiles "+profiles+"/"+reactive);
        String summary="profiles="+profiles+" measured selections="+angles+" responsive growth="+reactive+" pools="+pools+" choices="+choices+" identities="+identities.size()+" extra="+extras+" curve evaluations="+curves
                +" legacy parameters="+parameters+" range changes="+rangeChanges+" magazine changes="+magazineChanges;
        check(parameters>0&&rangeChanges>0&&magazineChanges>0,summary);
        // Count distinct column keys, including shared plugs only once across weapons.
        check(pools==115&&choices==3700&&identities.size()==651,summary);
        com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("[PerkSlots] {}",summary);
        return summary;
    }
    private static void triggers(ServerPlayer p,boolean enhanced, Zombie target,long now){
        var mega=CollectionPerkProbe.gun(p,0,1346714574L,0,enhanced?2260261934L:2305480722L,0);
        var shot=ShotContext.capture(p,mega);
        SourceExpandedPerks.kill(p,shot,target,false);
        SourceExpandedPerks.reloaded(p,mega);
        check(SharedPerkEffects.state(mega).getLong("batch_r_multi")==now+(enhanced?120:100),"one Mega Kill Clip");
        SourceExpandedPerks.kill(p,shot,target,false);
        SourceExpandedPerks.kill(p,shot,target,false);
        SourceExpandedPerks.reloaded(p,mega);
        check(SharedPerkEffects.state(mega).getLong("batch_r_multi")==now+(enhanced?280:240),"additive Mega Kill Clip");
        for(int i=0;i<12;i++)SourceExpandedPerks.kill(p,shot,target,false);
        SourceExpandedPerks.reloaded(p,mega);
        check(SharedPerkEffects.state(mega).getLong("batch_r_multi")==now+400,"Mega Kill Clip cap");
        check(Math.abs(SourceExpandedPerks.damage(ShotContext.capture(p,mega),target,false,now)-1.4f)<.0001,"fixed Mega Kill Clip damage");
        var gun=CollectionPerkProbe.gun(p,0,52683113L,enhanced?3914874605L:2289534249L,enhanced?624891305L:3047969693L,0);
        shot=ShotContext.capture(p,gun);
        for(int i=0;i<2;i++)SourceExpandedPerks.kill(p,shot,target,false);
        SourceExpandedPerks.reloaded(p,gun);
        check(!active(gun,"desperado",now),"two non-precision kills");
        check(SharedPerkEffects.state(gun).getLong("batch_r_blind")==now+(enhanced?140:120),"burst arm");
        var ready=SharedPerkEffects.state(gun);
        check(ready.getLong("batch_r_desperado_chain")==now+60,"Desperado chain deadline");
        ready.putLong("batch_r_desperado_chain",now);
        gun.set(ModDataComponents.PERK_ACTIVE.get(),ready);
        SourceExpandedPerks.kill(p,shot,target,false);
        SourceExpandedPerks.kill(p,shot,target,false);
        check(!active(gun,"desperado_ready",now),"expired kills credited");
        SourceExpandedPerks.kill(p,shot,target,false);
        ready=SharedPerkEffects.state(gun);
        check(ready.getLong("batch_r_desperado_ready")==now+104,"Desperado reload deadline");
        ready.remove("batch_r_rapid");
        ready.remove("batch_r_desperado_chain");
        gun.set(ModDataComponents.PERK_ACTIVE.get(),ready);
        SourceExpandedPerks.reloaded(p,gun);
        check(Math.abs(SourceExpandedPerks.fireInterval(gun)-.7f)<.0001&&SharedPerkEffects.state(gun).getLong("batch_r_desperado")==now+(enhanced?140:120),"three non-precision kills");
        ready=SharedPerkEffects.state(gun);
        SourceExpandedPerks.tick(p,gun,ready,now,true);
        SourceExpandedPerks.tick(p,gun,ready,now+1,false);
        check(ready.getLong("batch_r_desperado")==0&&ready.getLong("batch_r_blind")==now+(enhanced?140:120),"opposite stow rules");
        gun.set(ModDataComponents.PERK_ACTIVE.get(),ready);
        SourceExpandedPerks.kill(p,shot,target,true);
        ready=SharedPerkEffects.state(gun);
        check(ready.getLong("batch_r_desperado_ready")==now+104,"precision reload deadline");
        ready.putLong("batch_r_desperado_ready",now);
        gun.set(ModDataComponents.PERK_ACTIVE.get(),ready);
        SourceExpandedPerks.reloaded(p,gun);
        check(!active(gun,"desperado",now),"expired precision ready");
        if(enhanced){
            var chain=CollectionPerkProbe.gun(p,0,3366545721L,0,598607952L,0);
            var baseline=CollectionPerkProbe.gun(p,1,3366545721L,0,0,0);
            var curve=GunDataAccess.gunData(chain).orElseThrow().getNativePerkStats();
            check(curve.valueFor(chain,"sword_decay",false)<curve.valueFor(baseline,"sword_decay",false),
                    "Enhanced Chain Reaction endurance");
            var vorpal=CollectionPerkProbe.gun(p,0,3366545721L,0,3418165135L,0);
            check(curve.valueFor(vorpal,"sword_block",false)>curve.valueFor(baseline,"sword_block",false),
                    "Enhanced Vorpal guard resistance");
            p.getInventory().selected=0;
        }
        var encore=CollectionPerkProbe.gun(p,0,2558925366L,enhanced?838873202L:1195158366L,0,0);
        shot=fire(p,encore);
        SourceExpandedPerks.kill(p,shot,target,true);
        SourceExpandedPerks.kill(p,shot,target,false);
        var stack=SharedPerkEffects.state(encore);
        check(stack.getInt("batch_n_recursion")==3&&stack.getLong("batch_r_recursion")==now+(enhanced?150:140),"Encore precision + body");
        SourceExpandedPerks.kill(p,shot,target,true);
        check(SharedPerkEffects.state(encore).getInt("batch_n_recursion")==4,"Encore stack cap");
        var controlled=CollectionPerkProbe.gun(p,0,3591141932L,0,enhanced?2037312142L:2594592626L,0);
        SourceExpandedPerks.kill(p,fire(p,controlled),target,false);
        check(SharedPerkEffects.state(controlled).getLong("batch_r_control")==now+(enhanced?50:40),"Controlled Burst kill");
        var gambit=CollectionPerkProbe.gun(p,0,1094998581L,0,enhanced?2662236651L:3414324643L,0);
        shot=fire(p,gambit);
        var shotTag=SharedPerkEffects.state(shot.weaponSnapshot());
        shotTag.putBoolean("aim",true);shot.weaponSnapshot().set(ModDataComponents.PERK_ACTIVE.get(),shotTag);
        SourceExpandedPerks.hit(p,shot,target,true);
        check(!active(gambit,"gambit",now),"ADS started Gambit");
        shot=fire(p,gambit);
        SourceExpandedPerks.hit(p,shot,target,true);
        SourceExpandedPerks.hit(p,shot,target,true);
        check(SharedPerkEffects.state(gambit).getLong("batch_r_gambit")==now+(enhanced?100:80),"Gambit first or duplicate");
        SourceExpandedPerks.hit(p,fire(p,gambit),target,true);
        check(SharedPerkEffects.state(gambit).getLong("batch_r_gambit")==now+160,"Gambit extension cap");
        var eager=CollectionPerkProbe.gun(p,0,1085743380L,enhanced?1618208178L:2077819806L,0,0);
        var drawn=SourcePerkEffects.selected(eager);
        SourceExpandedPerks.tick(p,eager,drawn,now,true);
        eager.set(ModDataComponents.PERK_ACTIVE.get(),drawn);
        check(active(eager,"eager",now),"missing Eager ready");
        fire(p,eager);
        check(!active(eager,"eager",now)&&SharedPerkEffects.state(eager).getLong("batch_r_eager_cd")==now+60,"Eager not consumed");
        fire(p,eager);
        check(!SharedPerkEffects.state(eager).contains("batch_eager_lunge"),"Eager applied twice");
        var lucky=CollectionPerkProbe.gun(p,0,2884596447L,enhanced?4170193963L:2054520291L,0,0);
        SourceExpandedPerks.kill(p,ShotContext.capture(p,lucky),target,true);
        SourceExpandedPerks.reloaded(p,lucky);
        check(!active(lucky,"luck",now),"Lucky Shot started before precision");
        lucky.set(ModDataComponents.GUN_AMMO.get(),0);
        lucky.set(ModDataComponents.GUN_RESERVE.get(),4);
        shot=fire(p,lucky);
        SourceExpandedPerks.hit(p,shot,target,false);
        check(!active(lucky,"luck",now),"body hit started Lucky Shot");
        SourceExpandedPerks.hit(p,shot,target,true);
        SourceExpandedPerks.hit(p,shot,target,true);
        check(SharedPerkEffects.state(lucky).getLong("batch_r_luck")==now+140&&AmmoEconomy.count(lucky)==3,"Lucky Shot timer or duplicate refund");
        var ambitious=CollectionPerkProbe.gun(p,0,412265080L,enhanced?3797647183L:2010801679L,0,0);
        int cap=GunDataAccess.magazineSize(ambitious);
        ambitious.set(ModDataComponents.GUN_AMMO.get(),cap);
        ambitious.set(ModDataComponents.GUN_RESERVE.get(),200);
        for(int i=0;i<3;i++)SourceExpandedPerks.kill(p,ShotContext.capture(p,ambitious),target,false);
        SourceExpandedPerks.reloaded(p,ambitious);
        int bonus=(cap*(GunDataAccess.ammoType(ambitious)==AmmoType.PRIMARY?60:30)+99)/100;
        check(ambitious.get(ModDataComponents.GUN_AMMO.get())==cap+bonus,"overflow per ammo class");
        SourceExpandedPerks.reloaded(p,ambitious);
        check(ambitious.get(ModDataComponents.GUN_AMMO.get())==cap+bonus,"reused overflow credit");
        p.getInventory().setItem(0,ItemStack.EMPTY);
    }
    static List<String> run(ServerPlayer p){
        var passed=new ArrayList<String>();passed.add(allSlots(p));
        var samples=new EnumMap<RollTrait,ItemStack>(RollTrait.class);
        var ids=new HashSet<ResourceLocation>();
        int total=0;
        var paths=new TreeSet<>(ModRegistry.GENERATED_GUNS.keySet());paths.add("mindbendersambition");
        for(String name:paths){
            var path=ResourceLocation.fromNamespaceAndPath("destiny2_gunpack",name);
            for(int column=1;column<=2;column++)for(var id:WeaponPerkRegistry.traitCandidates(path,column)){
                var trait=RollTrait.lookup(id);if(trait==null)continue;
                var g=name.equals("mindbendersambition")?new ItemStack(ModRegistry.MINDBENDERS_GUN.get()):new ItemStack(ModRegistry.GENERATED_GUNS.get(name));
                ((GunItem)g.getItem()).initializeStoredComponents(g);
                var data=new WeaponPerkData(null,null,null,column==1?List.of(id):List.of(),0,column==2?List.of(id):List.of(),0,List.of(),0,0,0,0,
                        WeaponPerkData.MasterworkStat.STABILITY,List.of());
                g.set(ModDataComponents.WEAPON_PERK_DATA.get(),data);
                check(trait.on(g)&&Arrays.stream(RollTrait.values()).filter(x->x.on(g)).count()==1,"multiple handlers "+path+" "+id);
                check(trait!=PIERCING && trait!=TACTICAL,"legacy-only trait in live pool "+path+" "+id);
                if(trait==CLUSTER||trait==TRACKING||trait==BLIGHT)check(RollWorld.explosiveLauncher(g),"launcher "+path);
                if(trait==IMPULSE)check(RollEffects.projectileSpeed(g)>1,"velocity");
                ids.add(id);total++;
                samples.putIfAbsent(trait,g);
            }
        }
        String summary="roll selections="+total+" ids="+ids.size()+" families="+samples.size();
        // Replacing the two project-only traits adds six shared plug selections, no new handler.
        check(total==277&&ids.size()==135&&samples.size()==76,summary);
        passed.add(summary);p.getInventory().selected=0;
        long now=time(p);var target=new Zombie(p.serverLevel());
        try{
            for(boolean enhanced:new boolean[]{false,true})triggers(p,enhanced,target,now);
            passed.add("Mega Kill Clip 40% additive 20s cap, Desperado 2/3 + 60/104t, Burst vs Desperado stow, Lucky Shot first precision, Ambitious Assassin overflow, both ranks");
            for(var entry:samples.entrySet()){
                var trait=entry.getKey();var g=entry.getValue();
                p.getInventory().setItem(0,g);
                var state=SourcePerkEffects.selected(g);
                SourceExpandedPerks.tick(p,g,state,now,true);
                g.set(ModDataComponents.PERK_ACTIVE.get(),state);
                if(trait==BACKUP)check(SourceExpandedPerks.chargeScale(g)<1,"backup");
                if(trait==EAGER)check(SourceExpandedPerks.lunge(g)>1,"eager");
                if(trait==QUICKDRAW)check(SourceExpandedPerks.stat(g,state,now,"943549884")>0,"quickdraw");
                if(trait==FIELD)check(RollEffects.reserveScale(g)>1,"field");
                if(trait==SLICE)SourceExpandedPerks.abilityUsed(p,"class",WeaponElement.ARC);
                if(trait==BARREL||trait==GRAVE){
                    g.set(ModDataComponents.GUN_AMMO.get(),0);g.set(ModDataComponents.GUN_RESERVE.get(),10);
                    SourceExpandedPerks.meleeHit(p,WeaponElement.ARC,false);
                    if(trait==GRAVE)check(g.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)>0,"grave");
                }
                if(trait==BREACH)RollEffects.breach(p);
                if(trait==ALL_STAR||trait==STICKY)RollEffects.collected(p,AmmoType.HEAVY);
                var shot=fire(p,g);
                switch(trait){
                    case ALL_STAR->check(active(g,"star",now+190)&&!active(g,"star",now+230),"heavy pickup");
                    case STICKY->{
                        check(SharedPerkEffects.state(g).getBoolean("batch_sticky_shot"),"sticky");
                        fire(p,g);check(!SharedPerkEffects.state(g).getBoolean("batch_sticky_shot"),"sticky double");
                    }
                    case BARREL->{
                        for(int n=0;n<3;n++){
                            if(n>0)shot=fire(p,g);
                            check(SourceExpandedPerks.damage(shot,target,false,now)>1,"barrel "+n);
                        }
                        check(SourceExpandedPerks.damage(fire(p,g),target,false,now)==1,"fourth round");
                    }
                    case SLICE,STATS_FOR_ALL,HEADSEEKER,TEMPO,GAMBIT,WHIRLWIND,PARASITISM->{
                        WeaponPerkEvents.onHit(p,shot,target,trait!=HEADSEEKER);
                        switch(trait){
                            case SLICE->check(target.getPersistentData().getLong("batch_r_sever")>now,"slice");
                            case STATS_FOR_ALL->{
                                WeaponPerkEvents.onHit(p,shot,target,false);
                                WeaponPerkEvents.onHit(p,shot,new Zombie(p.serverLevel()),false);
                                check(!active(g,"stats",now),"duplicate target");
                                WeaponPerkEvents.onHit(p,shot,new Zombie(p.serverLevel()),false);
                                check(active(g,"stats",now),"three targets");
                            }
                            case TEMPO,GAMBIT->check(SourceExpandedPerks.chargeScale(g)<1,"draw speed "+trait);
                            case HEADSEEKER->{
                                var next=fire(p,g);check(SourceExpandedPerks.damage(next,target,true,now)>SourceExpandedPerks.damage(next,target,false,now),"headseeker");
                            }
                            case WHIRLWIND->check(active(g,"whirl",now),"whirl");
                            case PARASITISM->{
                                for(int i=1;i<11;i++)WeaponPerkEvents.onHit(p,fire(p,g),target,false);
                                check(SourceExpandedPerks.damage(fire(p,g),target,false,now)==1,"nanites too early");
                                WeaponPerkEvents.onHit(p,fire(p,g),target,false);
                                check(SourceExpandedPerks.damage(fire(p,g),target,false,now)>1,"nanites");
                            }
                        }
                    }
                    case BLADE_LOGIC,ADAGIO,ONSLAUGHT,MULTIKILL,DISORIENT,DESPERADO,LUCKY,HOWL,STEADY,RECURSION,DEVOURER,AMBITIOUS,CLOWN->{
                        if(trait!=CLOWN)SourceExpandedPerks.kill(p,shot,target,true);
                        g.set(ModDataComponents.GUN_RESERVE.get(),20);
                        g.set(ModDataComponents.GUN_AMMO.get(),GunDataAccess.magazineSize(g));
                        SourceExpandedPerks.reloaded(p,g);
                        String key=switch(trait){
                            case BLADE_LOGIC->"blade";case LUCKY->"luck";case MULTIKILL->"multi";
                            case DISORIENT->"blind";case DEVOURER->"remnant";default->trait.name().toLowerCase(Locale.ROOT);
                        };
                        if(trait==HOWL)check(SharedPerkEffects.state(g).getInt("batch_howl")==1,"howl");
                        else if(trait==LUCKY)check(SharedPerkEffects.state(g).getBoolean("batch_lucky_ready")&&!active(g,key,now),"Lucky Shot waits for precision");
                        else if(trait==CLOWN||trait==AMBITIOUS)check(g.getOrDefault(ModDataComponents.GUN_AMMO.get(),0)>GunDataAccess.magazineSize(g),"overflow "+trait);
                        else check(active(g,key,now)&&!active(g,key,now+500),"timer "+trait);
                        if(trait==ADAGIO)check(SourceExpandedPerks.fireInterval(g)>1,"slow");
                        if(trait==ONSLAUGHT||trait==DESPERADO)check(SourceExpandedPerks.fireInterval(g)<1,"fast");
                    }
                }
            }
            passed.add("roll actions: draw, ADS, melee, class, ammo, overflow, expiry, 3 targets, precision, reload, rate, nanites");
            var bait=samples.get(BAIT);
            p.getInventory().setItem(0,bait);SourceExpandedPerks.clear(p);
            for(int i=0;i<3;i++){
                var g=i==0?bait:i==1?samples.get(TEMPO):samples.get(ADAGIO);
                p.getInventory().setItem(i,g);p.getInventory().selected=i;WeaponPerkEvents.weaponChanged(p);
                var shot=fire(p,g);WeaponPerkEvents.onHit(p,shot,target,false);
                check(active(bait,"bait",now)==(i==2),"bait weapon "+i);
                if(i==1){
                    var replacement=samples.get(QUICKDRAW);
                    p.getInventory().setItem(1,replacement);p.getInventory().setItem(2,samples.get(ADAGIO));
                    p.getInventory().selected=2;WeaponPerkEvents.weaponChanged(p);
                    WeaponPerkEvents.onHit(p,fire(p,samples.get(ADAGIO)),target,false);
                    check(!active(bait,"bait",now),"retired weapon must not supply third hit");
                    p.getInventory().setItem(1,g);p.getInventory().selected=1;WeaponPerkEvents.weaponChanged(p);
                    WeaponPerkEvents.onHit(p,fire(p,g),target,false);
                    check(active(bait,"bait",now),"replacement hit completes active trio");
                }
            }
            passed.add("three distinct inventory weapons activate bait once");
            return passed;
        }finally{p.getInventory().selected=0;p.getInventory().clearContent();WeaponPerkEvents.clear(p);}
    }
}

