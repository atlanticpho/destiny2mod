package com.atlanticpho.destiny2mod.client;

import com.atlanticpho.destiny2mod.ability.BarricadeEntity;
import com.atlanticpho.destiny2mod.ability.PulseGrenadeEntity;
import com.atlanticpho.destiny2mod.armor.OrbOfPower;
import com.atlanticpho.destiny2mod.client.render.armor.WornArmor;
import com.atlanticpho.destiny2mod.entity.GuardianSkillProjectileEntity;
import com.atlanticpho.destiny2mod.entity.MountaintopGrenade;
import com.atlanticpho.destiny2mod.ghost.GhostEntity;
import com.atlanticpho.destiny2mod.mobility.SparrowEntity;
import it.unimi.dsi.fastutil.objects.ReferenceLinkedOpenHashSet;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

/** ClientLevel-owned views of the tracking list. Keep tracking order, including
 * the mixed Ghost/Sparrow pass. The live state of an entity stays in the pass. */
public final class RenderSubjects {
    public interface Owner { RenderSubjects destiny2mod$subjects(); }
    public static RenderSubjects of(Level level){return ((Owner)level).destiny2mod$subjects();}
    private static final class Group {
        private final ReferenceLinkedOpenHashSet<Entity> members=new ReferenceLinkedOpenHashSet<>();
        private Entity[] snapshot=EMPTY;
        private void track(Entity e,boolean add){
            if(add?members.add(e):members.remove(e))snapshot=null;
        }
        private Entity[] view(){
            if(snapshot==null)snapshot=members.isEmpty()?EMPTY:members.toArray(Entity[]::new);
            return snapshot;
        }
    }
    private static final Entity[] EMPTY=new Entity[0];
    private final Group presentation=new Group(),ghosts=new Group(),sparrows=new Group(),walls=new Group(),
            grenades=new Group(),skills=new Group(),rockets=new Group(),orbs=new Group(),
            fields=new Group(),colliders=new Group();

    public void tracking(Entity entity,boolean add){
        if(entity instanceof AbstractClientPlayer player)WornArmor.tracking(player,add);
        boolean living=entity instanceof net.minecraft.world.entity.LivingEntity;
        if(living||entity instanceof com.atlanticpho.destiny2mod.entity.DivinityCageEntity)fields.track(entity,add);
        if(living||entity instanceof net.minecraft.world.entity.projectile.Projectile)colliders.track(entity,add);
        if(entity instanceof GhostEntity){ghosts.track(entity,add);presentation.track(entity,add);}
        if(entity instanceof SparrowEntity){sparrows.track(entity,add);presentation.track(entity,add);}
        if(entity instanceof BarricadeEntity)walls.track(entity,add);
        if(entity instanceof PulseGrenadeEntity)grenades.track(entity,add);
        if(entity instanceof GuardianSkillProjectileEntity)skills.track(entity,add);
        if(entity instanceof MountaintopGrenade)rockets.track(entity,add);
        if(entity instanceof OrbOfPower)orbs.track(entity,add);
    }
    public Entity[] fields(){return fields.view();}
    public Entity[] colliders(){return colliders.view();}
    public Entity[] presentation(){return presentation.view();}
    public Entity[] ghosts(){return ghosts.view();}
    public Entity[] sparrows(){return sparrows.view();}
    public Entity[] walls(){return walls.view();}
    public Entity[] grenades(){return grenades.view();}
    public Entity[] skills(){return skills.view();}
    public Entity[] rockets(){return rockets.view();}
    public Entity[] orbs(){return orbs.view();}
}