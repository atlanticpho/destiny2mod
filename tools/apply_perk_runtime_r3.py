"""One-time wiring of the shared effect evaluator; assertions protect unrelated edits."""
from pathlib import Path
root=Path(__file__).resolve().parents[1]
java=root/'src/main/java/com/atlanticpho/destiny2mod'
def edit(path,old,new):
 p=java/path;s=p.read_text(encoding='utf-8');assert old in s,(path,old);p.write_text(s.replace(old,new),encoding='utf-8')
prefix='com.atlanticpho.destiny2mod.perk.SharedPerkEffects'
edit(Path('item/GunDataAccess.java'),'mult += runtimeDamageBonus(sp, stack);',f'mult += runtimeDamageBonus(sp, stack);\n            mult *= {prefix}.damage(stack,sp.level().getGameTime());')
edit(Path('item/GunDataAccess.java'),'&& com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.hasType(data, "KILL_RELOAD"))',f'&& com.atlanticpho.destiny2mod.perk.WeaponPerkEvents.hasType(data, "KILL_RELOAD")\n                && !{prefix}.has(stack,"outlaw",1168162263L,1347741687L))')
edit(Path('item/GunDataAccess.java'),'baseTicks * (1.0f - speed) * masterwork',f'baseTicks * (1.0f - speed) * {prefix}.reloadScalar(stack) * masterwork')
for file,args in [('item/GunItem.java','player, shot, living'),('entity/DestinyBullet.java','sp, this.shotContext, living'),('combat/SunshotCombat.java','p,shot,target')]:
 edit(Path(file),f'WeaponPerkEvents.onHit({args});',f'WeaponPerkEvents.onHit({args},precision);')
edit(Path('ability/HunterSkills.java'),'p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),ArcLoadout.Grenade.SKIP.cooldown);',f'p.setData(ModAttachmentTypes.GRENADE_COOLDOWN.get(),ArcLoadout.Grenade.SKIP.cooldown);\n        {prefix}.grenadeUsed(p);')
edit(Path('item/GunItem.java'),'rangeMult += 0.25 * spinupRatio;',f'if ({prefix}.has(stack,"business_time",1853177948L)) rangeMult += 0.20 * spinupRatio;')
edit(Path('entity/DestinyBullet.java'),'rangeMult += 0.25 * Math.max(0f, Math.min(1f, this.spinupRatio));',f'if (shotContext!=null && {prefix}.has(shotContext.weaponSnapshot(),"business_time",1853177948L))\n            rangeMult += 0.20 * Math.max(0f, Math.min(1f, this.spinupRatio));')
edit(Path('item/GunItem.java'),'&& gunId.getPath().contains("sweetbusiness")) {\n            inaccuracy *= 0.3f;',f'&& {prefix}.has(stack,"payday",3755070117L)\n            && player.getData(com.atlanticpho.destiny2mod.light.ModAttachmentTypes.GUN_SPINUP_MS.get())>=1380) {{\n            inaccuracy *= 0.85f;')
edit(Path('item/GunItem.java'),'return GunDataAccess.inaccuracy(stack, inaccuracy) *',f'return GunDataAccess.inaccuracy(stack, inaccuracy) * {prefix}.accuracy(player,stack) *')
edit(Path('entity/shooter/LivingEntitySpeedModifier.java'),'return moveSpeed.getAimMultiplier();',f'return moveSpeed.getAimMultiplier() * ({prefix}.has(shooter.getMainHandItem(),"moving_target",588594999L,2717805783L)?.9:1);')
edit(Path('entity/MountaintopGrenade.java'),'entity.directDamage=bullet.getDamageAmount()*multiplier*WeaponStats.multiplier(stack,"direct_damage");',f'entity.directDamage=bullet.getDamageAmount()*multiplier*WeaponStats.multiplier(stack,"direct_damage")*{prefix}.grenadeImpact(stack);')
edit(Path('entity/MountaintopGrenade.java'),'entity.blastDamage=explosion.getDamage()*multiplier;',f'entity.blastDamage=explosion.getDamage()*multiplier*({prefix}.has(stack,"sticky_grenades",3373736292L)?1.3f:1);')
edit(Path('entity/MountaintopGrenade.java'),'entity.sticky=WeaponStats.sum(stack,"sticky_grenades")>0;',f'entity.sticky={prefix}.has(stack,"sticky_grenades",3373736292L);\n        if(entity.sticky)entity.lifetime=200;')
