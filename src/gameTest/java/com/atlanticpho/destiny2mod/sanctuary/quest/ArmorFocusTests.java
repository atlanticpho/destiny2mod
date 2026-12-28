package com.atlanticpho.destiny2mod.sanctuary.quest;

import com.atlanticpho.destiny2mod.armor.*;
import com.atlanticpho.destiny2mod.component.ModDataComponents;
import com.atlanticpho.destiny2mod.light.*;
import com.atlanticpho.destiny2mod.menu.GuardianMenuData;
import com.atlanticpho.destiny2mod.patrol.PatrolData;
import com.atlanticpho.destiny2mod.registry.ModRegistry;
import com.google.gson.JsonParser;
import com.mojang.authlib.GameProfile;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import net.minecraft.gametest.framework.*;
import net.minecraft.nbt.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.*;
import net.minecraft.world.level.GameType;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.gametest.*;

@GameTestHolder("destiny2mod_quests")
@PrefixGameTestTemplate(false)
public final class ArmorFocusTests {
    private static void check(boolean condition,String message){if(!condition)throw new AssertionError(message);}
    private static ServerPlayer player(GameTestHelper h){
        var p=new FakePlayer(h.getLevel(),new GameProfile(UUID.randomUUID(),"FocusTest"));
        p.setGameMode(GameType.SURVIVAL);
        p.setData(ModAttachmentTypes.GUARDIAN_CLASS.get(),GuardianClass.TITAN);
        QuestService.meet(p,"zavala");
        return p;
    }
    private static CompoundTag page(ArmorFocus focus,ServerPlayer p){
        var data=QuestService.snapshot(p,"zavala");focus.append(p,"zavala",data);return data;
    }
    private static String row(CompoundTag page,String suffix){
        for(var raw:page.getList("Entries",Tag.TAG_COMPOUND)){
            var kind=((CompoundTag)raw).getString("Kind");
            check(!kind.equals("focus")&&!kind.equals("decode"),"Armor offers leaked into the quest catalogue");
        }
        for(var raw:page.getList("ArmorOffers",Tag.TAG_COMPOUND)){
            var n=(CompoundTag)raw;
            check(!n.contains("Description"),"Focus offers must not supply custom tooltip text");
            if(n.getString("Id").endsWith("/"+suffix))return n.getString("Id");
        }
        throw new AssertionError("Missing "+suffix+" in "+ArmorFocusCatalog.current().sources().keySet());
    }

    @GameTest(template="empty",timeoutTicks=60)
    public static void focusFullBagAndReplay(GameTestHelper h){
        var p=player(h);var data=QuestSavedData.get(h.getLevel());var account=data.account(p.getUUID());
        try{
            var f=new ArmorFocus();
            var id=ResourceLocation.parse("destiny2mod:armor_techsec_helmet");
            var token=row(page(f,p),id.toString());
            check(!account.armor.collected(id)&&account.focusOrders.isEmpty(),"Preview granted an item");
            PlayerWallet.setGlimmer(p,5000);
            account.rankRewards.put("shaxx",new ArrayList<>(List.of(new ItemStack(Items.EMERALD))));
            f.confirm(p,"zavala",token);
            check(PlayerWallet.glimmer(p)==5000&&account.engrams("shaxx")==1&&account.focusOrders.isEmpty(),"Cannot spend another vendor's engram");
            account.reputation.put("zavala",QuestService.RANKS[1]-1);
            QuestService.activityCompleted(p,"patrol",UUID.randomUUID());
            check(account.engrams("zavala")==1,"Earn one Vanguard engram");
            PlayerWallet.setGlimmer(p,999);f.confirm(p,"zavala",token);
            check(PlayerWallet.glimmer(p)==999&&account.engrams("zavala")==1&&account.focusOrders.isEmpty(),"Insufficient balance");
            PlayerWallet.setGlimmer(p,5000);
            f.confirm(p,"zavala",token.replace("_helmet","_hunter_helmet"));
            check(PlayerWallet.glimmer(p)==5000,"Cross-class substitution");
            for(int i=0;i<36;i++)p.getInventory().setItem(i,new ItemStack(Items.STONE,64));
            f.confirm(p,"zavala",token);f.confirm(p,"zavala",token);
            check(PlayerWallet.glimmer(p)==4000&&account.engrams("zavala")==0&&!account.armor.acquired(id),"Full inventory charges once, no premature collection");
            var order=account.focusOrders.get("zavala").copy();
            var stack=ItemStack.parse(p.registryAccess(),order.getCompound("Item")).orElseThrow();
            check(!ArmorWorkshop.identity(stack).isEmpty()&&ArmorProgress.identity(stack).orElseThrow().equals(id),"Sealed instance");
            var restored=QuestSavedData.load(data.save(new CompoundTag(),p.registryAccess()),p.registryAccess());
            account=restored.account(p.getUUID());data.accounts.put(p.getUUID(),account);
            check(order.equals(account.focusOrders.get("zavala")),"Serialized order changed");
            f=new ArmorFocus();var claim=row(page(f,p),"claim");
            p.getInventory().setItem(7,ItemStack.EMPTY);
            f.confirm(p,"zavala",claim);f.confirm(p,"zavala",claim);f.confirm(p,"zavala",token);
            check(ItemStack.matches(stack,p.getInventory().getItem(7))&&account.focusOrders.isEmpty(),"Changed roll");
            check(PlayerWallet.glimmer(p)==4000&&account.armor.acquired(id)&&!account.armor.permanent(id),"Claim or replay");
            p.getInventory().setItem(7,ItemStack.EMPTY);
            var random=row(page(f,p),"random");
            f.confirm(p,"zavala",random);f.confirm(p,"zavala",random);
            check(PlayerWallet.glimmer(p)==3500&&!p.getInventory().getItem(7).isEmpty(),"Random award replay");
        }finally{data.accounts.remove(p.getUUID());}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=60)
    public static void oldTechsecAndIndependentUnlocks(GameTestHelper h){
        var p=player(h);var data=QuestSavedData.get(h.getLevel());
        try{
            var account=data.account(p.getUUID());
            var source=ResourceLocation.parse("destiny2mod:trials");
            var glow=ResourceLocation.parse("destiny2mod:exile_glow");
            for(var guardian:GuardianClass.values())for(var slot:ArmorSlot.values()){
                var legacy=new ItemStack(ModRegistry.TECHSEC_ARMOR.get(slot).get());
                ArmorItems.write(legacy,D2ArmorData.roll(2,guardian,ArmorArchetype.GUNNER,"techsec",false,"destiny2mod:test",new Random(1)));
                var stack=ItemStack.parse(p.registryAccess(),legacy.save(p.registryAccess())).orElseThrow();
                var id=ResourceLocation.parse("destiny2mod:armor_"+ArmorCatalog.techsecStyle(guardian)+"_"+slot.suffix);
                check(ArmorProgress.identity(stack).orElseThrow().equals(id),"Legacy style "+id);
                check(!account.armor.qualify(source,id)&&!account.armor.collected(id),"Class/slot leaked");
                GuardianMenuData.discover(p,stack);
                check(account.armor.collected(id)&&!account.armor.permanent(id)&&!account.armor.canFocus(source,id),"Discovery confused with authorization");
                if(slot==ArmorSlot.HEAD&&guardian==GuardianClass.HUNTER){
                    AtomicInteger spent=new AtomicInteger();
                    check(account.armor.unlock(id,()->spent.incrementAndGet()>0),"First unlock");
                    check(!account.armor.unlock(id,()->spent.incrementAndGet()>0)&&spent.get()==1,"Duplicate debit");
                    check(account.armor.qualify(source,id)&&!account.armor.achievement(glow),"Source eligibility");
                }
            }
            var scratch=new QuestSavedData();
            var scratchAccount=scratch.account(p.getUUID());
            scratch.setDirty(false);
            scratchAccount.armor.award(glow);
            check(scratch.isDirty(),"Unlock must dirty its owning save");
            account.armor.award(glow);
            var restored=QuestSavedData.load(data.save(new CompoundTag(),p.registryAccess()),p.registryAccess());
            var progress=restored.account(p.getUUID()).armor;
            check(progress.achievement(glow)&&!restored.account(UUID.randomUUID()).armor.achievement(glow),"Achievement isolation");
            var id=ResourceLocation.parse("destiny2mod:armor_techsec_hunter_helmet");
            check(progress.permanent(id)&&progress.canFocus(source,id)&&!progress.permanent(ResourceLocation.parse("destiny2mod:armor_techsec_helmet")),"Class persistence");
            check(!new QuestSavedData().account(p.getUUID()).armor.collected(id),"World isolation");
        }finally{data.accounts.remove(p.getUUID());}
        h.succeed();
    }

    @GameTest(template="empty",timeoutTicks=60)
    public static void tableChangesAndStaleQuotes(GameTestHelper h){
        var p=player(h);var data=QuestSavedData.get(h.getLevel());
        try{
            var f=new ArmorFocus();PlayerWallet.setGlimmer(p,5000);
            var stale=row(page(f,p),"random");
            ArmorFocusCatalog.reload(h.getLevel().getServer());
            f.confirm(p,"zavala",stale);
            check(PlayerWallet.glimmer(p)==5000,"Stale catalogue charged");
            for(var g:GuardianClass.values())
                check(ArmorFocusCatalog.current().regular("zavala",g).stream().filter(x->x.slot()!=null).count()==5,"Five class slots "+g);
            check(ArmorFocusCatalog.current().regular("saladin",GuardianClass.TITAN).isEmpty(),"Vendor isolation");
            var template=JsonParser.parseString("""
                {"pools":[{"rolls":1,"entries":[{"type":"minecraft:tag","name":"destiny2mod:rewards/npc/zavala/regular","expand":true}]}]}
                """).getAsJsonObject();
            var test=ArmorFocusCatalog.compile(template,tag->List.of(Items.LEATHER_HELMET,Items.LEATHER_HELMET,Items.AIR));
            var offers=test.regular("zavala",GuardianClass.HUNTER);
            check(offers.size()==1&&ItemStack.matches(offers.getFirst().roll(p,3,500,new Random()),new ItemStack(Items.LEATHER_HELMET)),"External plain item and deduplication");
            check(ArmorFocusCatalog.compile(template,tag->List.of()).regular("zavala",GuardianClass.HUNTER).isEmpty(),"Removed tag item remained");
            check(ArmorFocus.tier(499)==1&&ArmorFocus.tier(500)==2&&ArmorFocus.tier(1000)==3&&ArmorFocus.tier(1500)==3&&ArmorFocus.tier(1580)==3,"Trial tier curve");
        }finally{data.accounts.remove(p.getUUID());}
        h.succeed();
    }
    @GameTest(template="empty",timeoutTicks=100)
    public static void patrolAndQuestRoundTrip(GameTestHelper h) throws Exception {
        var lookup=h.getLevel().registryAccess();
        var patrol=new PatrolData();
        var t=new PatrolData.Task(UUID.randomUUID(),UUID.randomUUID(),1);
        t.members.add(UUID.randomUUID());t.counted.add(UUID.randomUUID());t.progress=2;
        t.rewards.add(new ItemStack(Items.EMERALD,3));patrol.tasks.put(t.owner,t);
        var copy=PatrolData.load(patrol.save(new CompoundTag(),lookup),lookup).tasks.get(t.owner);
        check(copy.id.equals(t.id)&&copy.site.equals(t.site)&&copy.members.equals(t.members)&&copy.counted.equals(t.counted)
                &&copy.progress==2&&ItemStack.matches(copy.rewards.getFirst(),t.rewards.getFirst()),"Active patrol continuity");
        String root=System.getProperty("destiny2mod.p00Samples","");
        if(!root.isBlank()){
            int quests=0,ranks=0,sites=0,files=0;
            try(var paths=Files.walk(Path.of(root))){
                for(var file:paths.filter(p->p.getFileName().toString().startsWith("destiny2_")&&p.toString().endsWith(".dat")).toList()){
                    var tag=NbtIo.readCompressed(file,NbtAccounter.create(67108864)).getCompound("data");files++;
                    if(file.getFileName().toString().contains("patrols")){
                        var old=PatrolData.load(tag,lookup);
                        var back=PatrolData.load(old.save(new CompoundTag(),lookup),lookup);
                        check(old.sites.equals(back.sites),"Old sites");sites+=back.sites.size();
                    }else{
                        var old=QuestSavedData.load(tag,lookup);
                        var back=QuestSavedData.load(old.save(new CompoundTag(),lookup),lookup);
                        for(var e:old.accounts.entrySet()){
                            var a=back.account(e.getKey());
                            check(a.tasks.keySet().equals(e.getValue().tasks.keySet()),"Old task UUIDs");
                            for(var task:a.tasks.values()){
                                var original=e.getValue().tasks.get(task.id);
                                check(original.definition.equals(task.definition),"Changed definition "+task.definition.id());
                                var before=original.save(lookup);var after=task.save(lookup);
                                check(before.equals(after),"Changed task "+task.definition.id()+" "+before.getAllKeys().stream()
                                        .filter(key->!Objects.equals(before.get(key),after.get(key))).toList());quests++;
                            }
                            for(var stack:a.rankRewards.getOrDefault("zavala",List.of())){
                                var id=ArmorProgress.identity(stack).orElseThrow();
                                check(id.toString().equals("destiny2mod:armor_brave_titan_legs")&&stack.get(ModDataComponents.ARMOR_DATA.get()).tier()==3&&!a.armor.collected(id),"Pending rank equipment");
                                ranks++;
                            }
                        }
                    }
                }
            }
            check(files==7&&quests==12&&ranks==1&&sites==19,"P00 snapshot totals");
            com.atlanticpho.destiny2mod.Destiny2Mod.LOGGER.info("P01 verified P00: {} files, {} tasks, {} ranks, {} sites",files,quests,ranks,sites);
        }
        h.succeed();
    }
}
