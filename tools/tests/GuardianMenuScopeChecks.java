package com.atlanticpho.destiny2mod.menu;

import net.minecraft.nbt.CompoundTag;

/** Scope/capability transactions over actual NBT, without a world or renderer. */
public final class GuardianMenuScopeChecks {
    private static int checks;
    private static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    private static CompoundTag item(String id,int count){
        var tag=new CompoundTag();tag.putString("id",id);tag.putInt("count",count);
        var component=new CompoundTag();component.putString("owner","actual-source");tag.put("components",component);return tag;
    }
    public static void main(String[] args){
        var clocks=new GuardianMenuData.QueryScopes();
        check(clocks.visibleScope()==-1,"A player without an open menu must not subscribe to storage snapshots");
        check(clocks.accept(0,0),"Initial summary request at tick zero must be admitted");
        check(!clocks.accept(0,1),"Repeated summary must retain its ten-tick limit");
        check(clocks.accept(1,1),"Explicit vault opening must not be swallowed by the summary clock");
        check(clocks.visibleScope()==1,"Explicit vault opening must select its actual visible scope");
        check(!clocks.accept(1,2),"The same active vault view must retain its duplicate-query limit");
        check(clocks.accept(0,2)&&!clocks.accept(0,2),"A real scope switch must receive one summary snapshot, without admitting its duplicate");
        check(!clocks.accept(0,11)&&clocks.accept(0,12),"Repeated requests in the same active view must retain the exact ten-tick boundary");
        check(clocks.accept(1,12)&&!clocks.accept(1,12),"Switching to the vault must initialize once even in the same tick");
        check(!clocks.accept(-1,12)&&!clocks.accept(2,12),"Closing and unknown views must not send a query response");
        check(clocks.visibleScope()==-1,"Closing the menu must release its storage subscription immediately");
        check(clocks.accept(1,12)&&clocks.visibleScope()==1,"Closing then reopening in the same tick must initialize the newly visible view");
        check(!clocks.accept(1,12),"The reopened view must still reject its same-active-view duplicate");
        check(!clocks.accept(-1,12)&&clocks.visibleScope()==-1,"A repeated close must remain inactive without a new query");
        check(new GuardianMenuData.QueryScopes().accept(0,0),"A second player must have independent query clocks");

        var overview=new CompoundTag();overview.putInt("Light",1800);overview.putInt("Cap",2000);
        var discovered=new net.minecraft.nbt.ListTag();discovered.add(net.minecraft.nbt.StringTag.valueOf("destiny2mod:owned"));overview.put("Discovered",discovered);
        var wallet=GuardianMenuData.walletSnapshot(12000,75);
        check(wallet.getAllKeys().equals(java.util.Set.of("Glimmer","Dust")),"A wallet change must not copy armory or discovery NBT");
        var merged=GuardianMenuPacket.mergeOverview(overview,wallet);
        check(merged.getInt("Glimmer")==12000&&merged.getInt("Dust")==75&&merged.getInt("Light")==1800,"A wallet delta must update only its actual fields");
        check(merged.getList("Discovered",net.minecraft.nbt.Tag.TAG_STRING).equals(discovered),"A wallet delta must preserve the discovery list");
        merged.getList("Discovered",net.minecraft.nbt.Tag.TAG_STRING).clear();
        check(overview.getList("Discovered",net.minecraft.nbt.Tag.TAG_STRING).size()==1,"Merging a delta must not alias earlier overview data");
        wallet.putInt("Glimmer",1);wallet.putString("Token","not-an-overview-field");
        var firstDelta=GuardianMenuPacket.mergeOverview(null,wallet);
        check(firstDelta.getInt("Glimmer")==1&&!firstDelta.contains("Token"),"An early wallet delta must support an empty client overview without adopting storage capabilities");

        var stored=new CompoundTag();stored.put("r0",item("destiny2mod:first",1));stored.put("r80",item("destiny2mod:last",1));
        var vault=item("destiny2mod:vault",1);vault.putByteArray("large_payload",new byte[65536]);stored.put("v0",vault);
        stored.put("i0",item("destiny2mod:stale_inventory",1));stored.put("r81",item("destiny2mod:invalid_slot",1));
        var summary=ArmoryService.storageSnapshot(stored,0);
        check(summary.getAllKeys().equals(java.util.Set.of("r0","r80")),"Summary must contain all reserve rows and no vault/stale inventory rows");
        check(summary.getCompound("r0").equals(stored.getCompound("r0")),"Reserve content changed during scope selection");
        summary.getCompound("r0").getCompound("components").putString("owner","snapshot-only");
        check(stored.getCompound("r0").getCompound("components").getString("owner").equals("actual-source"),"Summary must not alias stored item components");
        var full=ArmoryService.storageSnapshot(stored,1);
        check(full.getAllKeys().equals(java.util.Set.of("r0","r80","v0")),"Only an explicit vault view may contain vault rows");
        check(full.getCompound("v0").getByteArray("large_payload").length==65536,"Explicit vault snapshot lost actual item payload");
        full.getCompound("v0").putInt("count",2);
        check(stored.getCompound("v0").getInt("count")==1,"Vault response must not mutate server storage");

        var previousVault=new CompoundTag();previousVault.putInt("Scope",1);previousVault.putString("Token","vault-old");previousVault.put("v0",vault);
        summary.putInt("Scope",0);summary.putString("Token","summary-new");
        var summaryView=ArmoryService.serverView(summary,previousVault);
        check(!summaryView.contains("Previous")&&!summaryView.contains("v0"),"Summary must not retain an earlier vault capability or its NBT");
        var previousSummary=summary.copy();previousSummary.putString("Token","summary-old");previousSummary.put("Previous",previousVault);
        var replacement=ArmoryService.serverView(summary,previousSummary);
        check(replacement.getCompound("Previous").getString("Token").equals("summary-old"),"The existing one-predecessor same-view capability was removed");
        check(!replacement.getCompound("Previous").contains("Previous"),"Capabilities must not retain a recursively copied snapshot history");
        check(previousSummary.getCompound("Previous").getString("Token").equals("vault-old"),"Preparing a new view must not mutate the old view");
        full.putInt("Scope",1);full.putString("Token","vault-new");
        var vaultView=ArmoryService.serverView(full,previousVault);
        check(vaultView.getCompound("Previous").getString("Token").equals("vault-old"),"Same-view vault actions still need the existing predecessor support");
        var consumed=ArmoryService.consumedView(vaultView);
        check(consumed.getInt("Scope")==1&&consumed.getAllKeys().equals(java.util.Set.of("Scope")),"Consuming the request must revoke both tokens while preserving response scope");
        System.out.println("PASS: Guardian menu scoped snapshots/query clocks "+checks+" checks; world=false client=false");
    }
}
