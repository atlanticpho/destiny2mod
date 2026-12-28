package com.atlanticpho.destiny2mod.gametest;

import com.atlanticpho.destiny2mod.ability.ArmorModEvents;
import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.combat.ShotContext;
import com.atlanticpho.destiny2mod.component.*;
import com.atlanticpho.destiny2mod.ghost.GhostMods;
import com.atlanticpho.destiny2mod.item.GunDataAccess;
import com.atlanticpho.destiny2mod.light.ModAttachmentTypes;
import com.atlanticpho.destiny2mod.workshop.*;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import java.util.Random;

final class EquipmentPlugTests {
    private static void check(boolean value,String why){if(!value)throw new AssertionError(why);}
    private static ItemStack armor(ServerPlayer p,ArmorSlot slot){
        return ArmorItems.create(slot,5,p.getData(ModAttachmentTypes.GUARDIAN_CLASS.get()),ArmorArchetype.GUNNER,100,new Random(0));
    }
    private static void equip(ServerPlayer p,ArmorSlot slot,ArmorMod... mods){
        var piece=armor(p,slot);
        int socket=1;
        for(var mod:mods){
            var q=ArmorGrowth.quote(piece.get(ModDataComponents.ARMOR_DATA.get()),ArmorGrowth.SOCKET,(int)mod.hash,socket++,slot);
            check(q.allowed(),mod+" "+q.notice());ArmorItems.write(piece,q.next());
        }
        ArmorEquipment.set(p,slot,piece);
    }
    static void prepareHelmet(ServerPlayer p){
        ArmorEquipment.set(p,ArmorSlot.HEAD,armor(p,ArmorSlot.HEAD));
        ArmorWorkshop.execute(p,ArmorSlot.HEAD.ordinal(),"",0,ArmorGrowth.QUERY,0,0);
        p.inventoryMenu.broadcastChanges();
    }
    static ItemStack withMod(ItemStack original,long hash){
        var stack=original.copy();
        var d=stack.get(ModDataComponents.WEAPON_PERK_DATA.get());
        var mods=hash==0?java.util.List.<net.minecraft.resources.ResourceLocation>of():java.util.List.of(WeaponMods.byHash((int)hash).id());
        stack.set(ModDataComponents.WEAPON_PERK_DATA.get(),new WeaponPerkData(d.archetype(),d.barrel(),d.magazine(),
            d.trait1(),d.trait1Selected(),d.trait2(),d.trait2Selected(),d.originTrait(),d.originSelected(),
            d.masterworkTier(),d.masterworkProgress(),d.masterworkKills(),d.masterworkStat(),mods));
        return stack;
    }
    static void originAudit(ServerPlayer p) {
        var id=net.minecraft.resources.ResourceLocation.parse("destiny2_gunpack:mindbendersambition");
        var reg=com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.getPools().get(id);
        check(reg!=null && reg.archetypes().equals(java.util.List.of("destiny2mod:source_3983457027")) &&
             reg.barrels().size()==12 && reg.magazines().size()==16 && reg.trait1().size()==12 &&
             reg.trait2().size()==12 && reg.origin().size()==4,"Mindbender 951529995 pool");
        for(int seed=0;seed<100;seed++){
            var roll=com.atlanticpho.destiny2mod.perk.WeaponPerkRegistry.roll(id,Rarity.LEGENDARY,
                new com.atlanticpho.destiny2mod.perk.WeaponRollContext(1+seed%5,null,java.util.List.of(),new Random(seed)));
            check(roll.archetype().getPath().equals("source_3983457027")&&reg.barrels().contains(roll.barrel().toString())
                &&reg.magazines().contains(roll.magazine().toString())&&roll.trait1().stream().allMatch(x->reg.trait1().contains(x.toString()))
                &&roll.trait2().stream().allMatch(x->reg.trait2().contains(x.toString()))&&roll.originTrait().size()==2
                &&roll.originTrait().stream().allMatch(x->reg.origin().contains(x.toString())),"unexpected rolled plug "+seed);
        }
        int count=0;
        for(var plug:GhostMods.options(3))if(plug.focus()!=null){
            int rev=GhostMods.state(p).getFirst();
            GhostMods.apply(p,rev,3,plug.key());
            check(GhostMods.state(p).get(3)==plug.key(),"focus installed "+plug.name());
            int[] freq=new int[ArmorArchetype.values().length];
            var rng=new Random(289+count++);
            for(int i=0;i<10000;i++)freq[GhostMods.roll(p,rng).ordinal()]++;
            for(var type:ArmorArchetype.values()){
                int n=freq[type.ordinal()];
                check(type==plug.focus()?n>=4700&&n<=5300:n>0,"focus distribution "+type+" "+n);
            }
        }
        check(count==12,"all twelve focus mods");
        GhostMods.apply(p,GhostMods.state(p).getFirst(),3,0);
    }

    static void allies(ServerPlayer p){
        var level=p.serverLevel();
        var start=p.position().add(0,1,3);
        var area=new net.minecraft.world.phys.AABB(start,start).inflate(3);
        var hit=new net.minecraft.world.phys.BlockHitResult(start,net.minecraft.core.Direction.UP,
            net.minecraft.core.BlockPos.containing(start),false);
        var type=com.atlanticpho.destiny2mod.perk.MiniScreeb.class;
        var launcher=CollectionPerkProbe.gun(p,0,1851777734L,0,0,0);
        var launcherShot=ShotContext.capture(p,launcher);
        com.atlanticpho.destiny2mod.perk.MiniScreeb.impact(p,launcherShot,hit);
        var gun=withMod(launcher,2483028035L);
        var shot=ShotContext.capture(p,gun);
        com.atlanticpho.destiny2mod.perk.RollWorld.explosion(p,shot,start,null);
        check(level.getEntitiesOfClass(type,area).isEmpty(),"no ally from unmodded shot or airburst");
        com.atlanticpho.destiny2mod.perk.MiniScreeb.impact(p,shot,hit);
        var group=level.getEntitiesOfClass(type,area);
        check(group.size()==3 && group.stream().allMatch(x->x.isAlliedTo(p)),"impact allies");
        var zombie=new net.minecraft.world.entity.monster.Zombie(level);
        zombie.setPos(start.add(0,0,2.6));zombie.setNoAi(true);
        level.addFreshEntity(zombie);
        try{
            var a=group.getFirst();
            double initial=a.distanceToSqr(zombie);
            a.tick();
            check(!a.isRemoved()&&a.distanceToSqr(zombie)<initial,"independent pursuit");
            zombie.setPos(a.position().add(0,0,.65));
            float hp=zombie.getHealth();
            a.tick();
            check(a.armed()&&!a.isRemoved(),"contact arms");
            for(int i=1;i<4;i++){
                a.tick();
                check(a.armed()&&zombie.getHealth()==hp,"no premature blast at "+i);
            }
            a.tick();
            check(a.isRemoved()&&zombie.getHealth()<hp,"fourth update damage");
            check(!group.getLast().isRemoved(),"separate allies");
        }finally{zombie.discard();group.forEach(x->x.discard());}
    }

    static void siphonOrbs(ServerPlayer p){
        var level=p.serverLevel();
        p.setData(ModAttachmentTypes.CLASS_CHOSEN.get(),true);
        var gun=CollectionPerkProbe.gun(p,0,2302346155L,0,0,0);
        var data=gun.get(ModDataComponents.WEAPON_PERK_DATA.get());
        var mod=ArmorMod.valueOf(GunDataAccess.element(gun).name()+"_SIPHON");
        var area=p.getBoundingBox().inflate(6);
        for(int tier:new int[]{0,10})for(boolean installed:new boolean[]{false,true}){
            gun.set(ModDataComponents.WEAPON_PERK_DATA.get(),data.withMasterwork(tier,0,0));
            equip(p,ArmorSlot.HEAD,installed?new ArmorMod[]{mod}:new ArmorMod[0]);
            for(int i=0;i<2;i++){
                var dead=new net.minecraft.world.entity.monster.Zombie(level);
                dead.setPos(p.position().add(1,0,0));
                var src=ShotContext.capture(p,gun).damageSource(p.damageSources().playerAttack(p),false);
                OrbEvents.kill(new net.neoforged.neoforge.event.entity.living.LivingDeathEvent(dead,src));
                var orbs=level.getEntitiesOfClass(OrbOfPower.class,area,x->p.getUUID().equals(x.creator()));
                check(orbs.size()==(installed&&i==1?1:0),"siphon orb tier="+tier+" mod="+installed+" kill="+i);
                orbs.forEach(x->x.discard());
                dead.discard();
            }
        }
    }
    static void run(ServerPlayer p){
        var rocket=CollectionPerkProbe.gun(p,1,1851777734L,0,3194351027L,0);
        for(int i=0;i<6;i++){
            check(com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.canUseOrb(p),"stowed explosive light "+i);
            com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.orbPickup(p);
        }
        check(!com.atlanticpho.destiny2mod.perk.SourceExpandedPerks.canUseOrb(p),"explosive light cap");
        var gun=CollectionPerkProbe.gun(p,5,2302346155L,0,0,0);
        ShotContext.ensureWeaponId(gun);
        var id=ShotContext.weaponId(gun);
        gun.set(ModDataComponents.TIER.get(),1);
        check(!Workshop.execute(p,id,0,Workshop.INSTALL_MOD,285783873).equals("操作完成"),"enhanced tier gate");
        var result=Workshop.execute(p,id,0,Workshop.INSTALL_MOD,1588595445);
        check(result.equals("操作完成")&&WeaponMods.investment(gun,"2715839340")==15,"native mod "+result);
        check(!Workshop.execute(p,id,0,Workshop.INSTALL_MOD,1334978104).equals("操作完成"),"replay");
        check(Workshop.execute(p,id,1,Workshop.INSTALL_MOD,1334978104).equals("操作完成"),"replace");
        check(WeaponMods.investment(gun,"2715839340")==0&&WeaponMods.timing(gun,"draw")==.9f&&WeaponMods.timing(gun,"reload")==1,"single slot");
        var legacy=new ItemStack(com.atlanticpho.destiny2mod.registry.ModRegistry.MINDBENDERS_GUN);
        ((com.atlanticpho.destiny2mod.item.GunItem)legacy.getItem()).initializeStoredComponents(legacy);
        legacy.set(ModDataComponents.WEAPON_PERK_DATA.get(),gun.get(ModDataComponents.WEAPON_PERK_DATA.get()));
        legacy.set(ModDataComponents.TIER.get(),4);
        check(com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(withMod(legacy,3336648220L))>
              com.atlanticpho.destiny2mod.item.GunDataAccess.magazineSize(withMod(legacy,0)),"legacy magazine");
        check(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.aimAssistCone(withMod(legacy,3228611386L))>1,"legacy assist");
        check(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.horizontalRecoil(withMod(legacy,1588595445L))<
              com.atlanticpho.destiny2mod.perk.SharedPerkEffects.horizontalRecoil(withMod(legacy,0)),"horizontal stock");
        check(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.horizontalRecoil(withMod(gun,1588595445L))==
              com.atlanticpho.destiny2mod.perk.SharedPerkEffects.horizontalRecoil(withMod(gun,0)),"native recoil counted twice");
        var tactical=withMod(legacy,2400144052L);
        check(com.atlanticpho.destiny2mod.perk.SharedPerkEffects.time(tactical,"draw")<1&&
              com.atlanticpho.destiny2mod.perk.SharedPerkEffects.time(tactical,"reload")<1,"handling + reload");
        var saved=ItemStack.parseOptional(p.level().registryAccess(),(net.minecraft.nbt.CompoundTag)gun.save(p.level().registryAccess()));
        check(WeaponMods.active(saved,1334978104L),"persist");
        gun.set(ModDataComponents.TIER.get(),4);
        check(Workshop.execute(p,id,2,Workshop.INSTALL_MOD,285783873).equals("操作完成")&&WeaponMods.investment(gun,"2715839340")==35,"tier 4");
        for(var mod:ArmorMod.values()){
            var slot=mod.part==null?ArmorSlot.HEAD:mod.part;
            var d=armor(p,slot).get(ModDataComponents.ARMOR_DATA.get());
            int socket=mod.stat==null?1:0;
            var q=ArmorGrowth.quote(d,ArmorGrowth.SOCKET,(int)mod.hash,socket,slot);
            check(q.glimmer()+q.cores()+q.prisms()+q.alloys()==0,"no invented socket charges");
            check(q.allowed()&&ArmorMod.installed(q.next(),socket)==mod,"armor "+mod+" "+q.notice());
            check(!ArmorGrowth.quote(d,ArmorGrowth.SOCKET,(int)mod.hash,1-socket,slot).allowed(),"socket type "+mod);
        }
        prepareHelmet(p);
        var helmet=ArmorEquipment.get(p,ArmorSlot.HEAD);var token=ArmorWorkshop.identity(helmet);
        check(!ArmorGrowth.quote(helmet.get(ModDataComponents.ARMOR_DATA.get()),ArmorGrowth.MOD,1,0).allowed(),"no old socket bypass");
        ArmorWorkshop.execute(p,ArmorSlot.HEAD.ordinal(),token,0,ArmorGrowth.SOCKET,(int)ArmorMod.SOLAR_SIPHON.hash,1);
        check(ArmorMod.installed(helmet.get(ModDataComponents.ARMOR_DATA.get()),1)==ArmorMod.SOLAR_SIPHON,"server-side free armor socket");
        var timing=GunDataAccess.gunData(gun).orElseThrow().getSourceReloadTiming();
        for(boolean loaded:new boolean[]{true,false})
            check(timing.seconds(withMod(gun,2400144052L),loaded,2f)<timing.seconds(withMod(gun,0),loaded,2f),"Tactical reload "+loaded);
        var element=GunDataAccess.element(gun);
        var scav=ArmorMod.valueOf(element.name()+"_SCAVENGER");
        equip(p,ArmorSlot.LEGS,scav,scav);
        var legs=ArmorModEvents.legs(p);
        var profile=com.atlanticpho.destiny2mod.item.WeaponReserveRules.forWeapon(gun);
        gun.set(ModDataComponents.GUN_RESERVE.get(),0);
        com.atlanticpho.destiny2mod.item.AmmoEconomy.pickup(p,AmmoType.HEAVY,1);
        check(com.atlanticpho.destiny2mod.item.AmmoEconomy.count(gun)==0,"wrong ammo type");
        check(com.atlanticpho.destiny2mod.item.AmmoEconomy.pickup(p,AmmoType.SPECIAL,1)
            &&com.atlanticpho.destiny2mod.item.AmmoEconomy.count(gun)==profile.pickup()+1,"scavenger nonstacking");
        gun.set(ModDataComponents.GUN_RESERVE.get(),profile.capacity()-1);
        com.atlanticpho.destiny2mod.item.AmmoEconomy.pickup(p,AmmoType.SPECIAL,1);
        check(com.atlanticpho.destiny2mod.item.AmmoEconomy.count(gun)==profile.capacity(),"reserve cap");
        var sample=gun.copy();
        sample.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.TRACE_RIFLE);
        check(ArmorModEvents.scavenger(p,legs,sample,203)==21,"trace reserves");
        sample.set(ModDataComponents.WEAPON_TYPE.get(),WeaponType.MACHINE_GUN);
        check(ArmorModEvents.scavenger(p,legs,sample,203)==7,"machine gun");
        equip(p,ArmorSlot.LEGS,scav==ArmorMod.SOLAR_SCAVENGER?ArmorMod.ARC_SCAVENGER:ArmorMod.SOLAR_SCAVENGER);
        check(ArmorModEvents.scavenger(p,ArmorModEvents.legs(p),gun,profile.capacity())==0,"wrong element");
        for(var mod:ArmorMod.values())if(!mod.secondElement.isEmpty()){
            equip(p,ArmorSlot.HEAD,mod);
            var pair=gun.copy();
            pair.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.valueOf(mod.element.toUpperCase(java.util.Locale.ROOT)));
            var one=ShotContext.capture(p,pair).damageSource(p.damageSources().playerAttack(p),false);
            pair.set(ModDataComponents.WEAPON_ELEMENT.get(),WeaponElement.valueOf(mod.secondElement.toUpperCase(java.util.Locale.ROOT)));
            var two=ShotContext.capture(p,pair).damageSource(p.damageSources().playerAttack(p),false);
            check(ArmorModEvents.orbOnKill(p,one)==0&&ArmorModEvents.orbOnKill(p,two)==0,"independent siphons "+mod);
            check(ArmorModEvents.orbOnKill(p,one)>0&&ArmorModEvents.orbOnKill(p,two)>0,"dual siphon "+mod);
        }
        equip(p,ArmorSlot.HEAD,ArmorMod.valueOf(element.name()+"_SIPHON"));
        equip(p,ArmorSlot.LEGS,ArmorMod.valueOf(element.name()+"_WEAPON_SURGE"),ArmorMod.STACKS_ON_STACKS);
        var src=ShotContext.capture(p,gun).damageSource(p.damageSources().playerAttack(p),false);
        check(ArmorModEvents.orbOnKill(p,src)==0&&ArmorModEvents.orbOnKill(p,src)>0,"siphon two kills");
        ArmorModEvents.orbCollected(p,ArmorModEvents.legs(p));
        check(ArmorModEvents.charges(p)==2&&Math.abs(ArmorModEvents.surge(p,element.id,false)-1.1)<.001,"armor charge + surge");
        equip(p,ArmorSlot.GAUNTLET,ArmorMod.GRENADE_KICKSTART);
        equip(p,ArmorSlot.LEGS);
        ArmorModEvents.maintain(p);
        check(ArmorModEvents.charges(p)==2,"non-decaying charges");
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),0);
        ArmorModEvents.abilityPaid(p,"grenade");
        check(ArmorModEvents.charges(p)==2,"no free cast drain");
        p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),1000);
        com.atlanticpho.destiny2mod.combat.SourcePerkBridge.abilityUsed(p,"grenade");
        check(ArmorModEvents.charges(p)==0&&p.getData(ModAttachmentTypes.GRENADE_COOLDOWN.get())<1000,"kickstart on payment");
        p.getPersistentData().putString("destiny2mod.collection.ghost","collectible_1715842350");
        int rev=GhostMods.state(p).getFirst();
        GhostMods.apply(p,rev,1,1820053064);
        check(GhostMods.state(p).getFirst()==rev,"shell without native socket must reject");
        p.getPersistentData().putString("destiny2mod.collection.ghost","collectible_573576346");
        GhostMods.apply(p,rev,1,1820053064);
        GhostMods.apply(p,rev,1,0);
        GhostMods.apply(p,rev+1,2,1820053064);
        GhostMods.apply(p,rev+1,3,275904576);
        check(GhostMods.state(p).equals(java.util.List.of(rev+1,1820053064,0,0,0)),"ghost validation and energy");
        int xp=p.totalExperience;
        p.giveExperiencePoints(100);
        check(p.totalExperience==xp+112,"ghost experience gain "+(p.totalExperience-xp));
        GhostMods.apply(p,rev+1,3,(int)2261115701L);
        int n=0;var rng=new Random(28);
        for(int i=0;i<10000;i++)if(GhostMods.roll(p,rng)==ArmorArchetype.GUNNER)n++;
        check(n>4800&&n<5200,"ghost armorer "+n);
        GhostMods.apply(p,rev+2,1,0);
        GhostMods.apply(p,rev+3,3,275904576);
        check(GhostMods.glimmer(p,100)==165,"ghost glimmer");
        GhostMods.apply(p,rev+4,4,(int)3142708267L);
        check(GhostMods.state(p).get(4)==(int)3142708267L,"activity socket");
        GhostMods.apply(p,rev+5,3,(int)3142708267L);
        check(GhostMods.state(p).getFirst()==rev+5,"invalid economic socket");
        GhostMods.apply(p,rev+5,4,0);
        check(GhostMods.state(p).get(4)==0,"remove activity socket");
        originAudit(p);
    }
}
