package com.atlanticpho.destiny2mod.client.render;

import java.util.*;
import net.minecraft.world.item.ItemStack;

/** Original expression graph/rate math. MC supplies a 60 Hz clock and shot pulses.
 * Latest resource descriptor ABI is adapted to the audited SK2999 reference.
 */
public final class NativeObjectChannels {
    public static final class Expression {
        public String op,kind,key; public int count; public float[] value; public int[] components;
        public Expression arg; public Expression[] args; public float[][] constants;
        public float[] evaluate(Map<String,float[]> inputs){
            if(op.equals("constant"))return value;
            if(op.equals("input"))return Objects.requireNonNull(inputs.get(key),"Unbound");
            if(op.equals("spline8_chain")){
                var fallback=args[0].evaluate(inputs);var curve=args[1].evaluate(inputs);
                return curve[0]>=constants[8][0]?spline(curve,true):fallback.clone();
            }
            float[] out=new float[4];
            if(arg!=null){
                var a=arg.evaluate(inputs);
                if(op.equals("spline4")||op.equals("spline8")){
                    out=spline(a,op.equals("spline8"));
                }else if(op.equals("gradient4")){
                    float[] weights=new float[4];
                    for(int i=0;i<4;i++){float start=constants[5][i],end=i<3?constants[5][i+1]:1;weights[i]=end==start?(a[i]>=start?1:0):Math.clamp((a[i]-start)/(end-start),0f,1f);}
                    for(int i=0;i<4;i++){out[i]=constants[0][i];for(int j=0;j<4;j++)out[i]+=constants[i+1][j]*weights[j];}
                }else for(int i=0;i<4;i++)out[i]=op.equals("swizzle")?a[components[i]]:op.equals("negate")?-a[i]:op.equals("floor")?(float)Math.floor(a[i]):Math.clamp(a[i],0f,1f);
            }else{
                var a=args[0].evaluate(inputs);var b=args[1].evaluate(inputs);var c=args.length==3?args[2].evaluate(inputs):null;
                for(int i=0;i<4;i++)out[i]=switch(op){
                    case "add"->a[i]+b[i];case "subtract"->a[i]-b[i];case "multiply"->a[i]*b[i];
                    case "not_less_than"->!(a[i]<b[i])?1f:0f;
                    case "divide"->a[i]/b[i];case "mad"->a[i]*b[i]+c[i];
                    case "cubic"->((b[0]*a[i]+b[1])*a[i]+b[2])*a[i]+b[3];
                    case "lerp"->b[i]+(a[i]-b[i])*c[i];case "merge"->i<count?a[i]:b[i-count];default->throw new IllegalArgumentException(op);
                };
            }
            vector(out);return out;
        }
        private float[] spline(float[] a,boolean eight){
            int offset=eight&&a[0]>=constants[9][0]?4:0;
            float[] knots=constants[eight?(offset==0?8:9):4];int bits=0;
            // Current 245048 VM: independent x*x and XOR reduction of the
            // masked polynomial lanes (not a reassociated sum).
            for(int i=0;i<4;i++)if((a[i]>=knots[i])!=(i<3&&a[i+1]>=knots[i+1])){
                float x=a[i];float polynomial=(constants[offset][i]*x+constants[offset+1][i])*(x*x)+(constants[offset+2][i]*x+constants[offset+3][i]);
                bits^=Float.floatToRawIntBits(polynomial);
            }
            float[] out=new float[4];Arrays.fill(out,Float.intBitsToFloat(bits));vector(out);return out;
        }
    }
    public static final class Interpolation {public int mode,state_index;public String schema;public float rise,fall;public float[] initial;public com.google.gson.JsonObject spec;}
    public static final class Channel {public int index;public String hash,status;public Expression expression;public Interpolation interpolation;}
    public static final class Graph {
        public Channel[] channels;
        private transient Map<String,Channel> byHash;
        private transient Map<String,Set<String>> dependencies;
        private transient Map<String,com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.Spec> interpolators=Map.of();
        public NativeBowMaterialInputs.Profile bow_charge;
        public NativeSpinUpInput.Profile spin_input;
        public NativeActorMaterialInputs.Profile actor_direction;
        public NativeScalarMaterialInputs.Profile scalar_initialization;
        public Set<String> keys(){var keys=new HashSet<String>();for(var c:channels)keys.add(c.hash);keys.add("79FD498A");return keys;}
        public void prepare(){
            var compiled=new HashMap<String,com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.Spec>();
            byHash=new HashMap<>();dependencies=new HashMap<>();
            for(var c:channels){
                byHash.put(c.hash,c);
                if(c.expression!=null&&c.interpolation==null){
                    var inputs=new HashSet<String>();State.expressionInputs(c.expression,inputs);
                    dependencies.put(c.hash,inputs);
                }
                var t=c.interpolation;
                if(t!=null && t.spec!=null){
                        compiled.put(c.hash,new com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.Spec(t.spec));
                }
            }
            interpolators=Map.copyOf(compiled);
        }
    }
    public static final class State {
        private final Graph graph;private final Map<String,float[]> values=new HashMap<>();
        private long steps,firingSteps;
        private final Map<String,float[]> velocities=new HashMap<>();
        private final Set<String> scalarChanges=new HashSet<>();

        public State(Graph graph){this.graph=graph;for(var c:graph.channels){
            values.put(c.hash,c.interpolation==null?new float[4]:c.interpolation.initial.clone());
            if(c.interpolation!=null&&c.interpolation.spec!=null){velocities.put(c.hash,new float[4]);}
        }if(graph.scalar_initialization!=null)for(var p:graph.scalar_initialization.properties)values.put(p.hash,splat(p.initial_value));}
        /** Persistent same-instance source scalar publication. No inferred
         * gameplay caller is installed merely because the interface exists. */
        public boolean publishScalar(String key,float value){
            if(graph.scalar_initialization==null||!graph.scalar_initialization.contains(key))return false;
            values.put(key,splat(graph.scalar_initialization.writeValue(value)));scalarChanges.add(key);return true;
        }
        public Map<String,float[]> step(int rounds,boolean fired,float dt){
            return step(rounds,fired,dt,0);
        }
        public Map<String,float[]> step(int rounds,boolean fired,float dt,float charge){
            return step(rounds,fired,dt,charge,0,0);
        }
        public Map<String,float[]> step(int rounds,boolean fired,float dt,float charge,float equipped,float meleeEnergy){
            return step(rounds,fired,dt,charge,equipped,meleeEnergy,0);
        }
        public Map<String,float[]> step(int rounds,boolean fired,float dt,float charge,float equipped,float meleeEnergy,float targeting){
            return step(rounds,fired?1:0,dt,charge,equipped,meleeEnergy,targeting);
        }
        public Map<String,float[]> step(int rounds,float firingInput,float dt,float charge,float equipped,float meleeEnergy,float targeting){
            return step(rounds,firingInput,dt,charge,equipped,meleeEnergy,targeting,null);
        }
        public Map<String,float[]> step(int rounds,float firingInput,float dt,float charge,float equipped,float meleeEnergy,float targeting,NativeBowMaterialInputs.Sample bow){
            return step(rounds,firingInput,dt,charge,equipped,meleeEnergy,targeting,bow,0);
        }
        public Map<String,float[]> step(int rounds,float firingInput,float dt,float charge,float equipped,float meleeEnergy,float targeting,NativeBowMaterialInputs.Sample bow,float spin){
            return step(rounds,firingInput,dt,charge,equipped,meleeEnergy,targeting,bow,spin,0);
        }
        public Map<String,float[]> step(int rounds,float firingInput,float dt,float charge,float equipped,float meleeEnergy,float targeting,NativeBowMaterialInputs.Sample bow,float spin,int markedTargets){
            if(!Float.isFinite(dt)||dt<0)throw new IllegalArgumentException("Object delta time");
            if(!Float.isFinite(firingInput)||firingInput<0||firingInput>1)throw new IllegalArgumentException("Firing lifecycle input");
            if(!Float.isFinite(charge))throw new IllegalArgumentException("Charge fraction");
            if(!Float.isFinite(equipped)||!Float.isFinite(meleeEnergy))throw new IllegalArgumentException("Sword material input");
            values.put("32CC5402",splat(Math.max(0,rounds)));values.put("59E4FF8D",splat(firingInput));
            values.put("7AA347DD",splat(Math.clamp(charge,0f,1f)));
            if(graph.bow_charge!=null)NativeBowMaterialInputs.put(graph.bow_charge,bow,values);
            if(graph.spin_input!=null){if(!Float.isFinite(spin)||spin<0||spin>1)throw new IllegalArgumentException("MC spin fraction");values.put("BF74EA1A",splat(spin));}
            values.put("29298F83",splat(0)); // MC base trigger has no alternate Vex firing mode.
            values.put("6A1C27EE",splat(Math.clamp(equipped,0f,1f)));
            values.put("2814F006",splat(Math.clamp(meleeEnergy,0f,1f)));
            values.put("BB5A90E4",splat(0)); // Optional native blade override has no MC producer.
            if(!Float.isFinite(targeting))throw new IllegalArgumentException("Rocket targeting input");
            if(markedTargets<0)throw new IllegalArgumentException("Marked target count");
            values.put("1067404C",splat(Math.clamp(targeting,0f,1f))); // Original 0/.5/1 enum; MC dwell/LOS supplies state.
            values.put("7B8F8685",splat(markedTargets)); // Current 4D1AA4 publishes persistent target-list count to +AD4.
            // Original scheduler commits each active index immediately. Feedback
            // therefore reads the existing value, never recursively calls itself.
            for(var c:graph.channels)if(c.expression!=null){
                var target=c.expression.evaluate(values);var old=values.get(c.hash);float[] out;
                if(graph.interpolators.containsKey(c.hash)){
                    var advanced=com.atlanticpho.destiny2mod.client.animation.statemachine.NativeParameterInterpolation.step(graph.interpolators.get(c.hash),old,target,dt,velocities.get(c.hash));
                    out=advanced.value();velocities.put(c.hash,advanced.velocity());
                }else {out=target.clone();if(c.interpolation!=null)for(int i=0;i<4;i++)out[i]=old[i]+Math.clamp(target[i]-old[i],-c.interpolation.fall*dt,c.interpolation.rise*dt);}
                values.put(c.hash,out);
            }
            scalarChanges.clear();steps++;if(firingInput>0)firingSteps++;return new HashMap<>(values);
        }
        public long steps(){return steps;}
        public long firingSteps(){return firingSteps;}
        /** Refresh only stateless bow descendants at render time. Interpolators
         * and feedback remain owned by the fixed clock and never run twice. */
        public void actorDirection(float[] direction){if(graph.actor_direction!=null){vector(direction);values.put("50BC8D0A",direction.clone());}}
        public Map<String,float[]> renderBow(NativeBowMaterialInputs.Sample bow){
            if(graph.bow_charge==null&&graph.actor_direction==null&&scalarChanges.isEmpty())return new HashMap<>(values);
            if(graph.bow_charge!=null)NativeBowMaterialInputs.put(graph.bow_charge,bow,values);
            var channels=graph.byHash;
            var changed=new HashSet<String>(Set.of("7AA347DD","8C2B3422","F7B1BF03","E0DE5647"));
            if(graph.actor_direction!=null)changed.add("50BC8D0A");
            changed.addAll(scalarChanges);
            var active=new HashSet<String>();var checked=new HashSet<String>();
            for(var c:graph.channels)refresh(c.hash,channels,changed,active,checked);
            scalarChanges.clear();return new HashMap<>(values);
        }
        private boolean refresh(String key,Map<String,Channel> channels,Set<String> changed,Set<String> active,Set<String> checked){
            if(changed.contains(key))return true;if(checked.contains(key)||!active.add(key))return false;
            var c=channels.get(key);boolean live=false;
            if(c!=null&&c.expression!=null&&c.interpolation==null){
                var inputs=graph.dependencies.get(key);
                for(var input:inputs)live|=refresh(input,channels,changed,active,checked);
                // Cyclic channels are not render aliases.
                if(inputs.stream().anyMatch(active::contains))live=false;
                if(live){values.put(key,c.expression.evaluate(values));changed.add(key);}
            }
            active.remove(key);checked.add(key);return live;
        }
        private static void expressionInputs(Expression e,Set<String> inputs){
            if("input".equals(e.op))inputs.add(e.key);
            if(e.arg!=null)expressionInputs(e.arg,inputs);if(e.args!=null)for(var a:e.args)expressionInputs(a,inputs);
        }
    }
    private static ItemStack owner,pendingOwner;private static Object world,pendingWorld;
    private static Graph graph;private static State state;private static long tick;private static int pending,ownerSlot=-1,pendingSlot=-1;
    private static Map<String,float[]> snapshot=Map.of();
    private static final Map<net.minecraft.world.entity.LivingEntity,HeldState> HELD=new WeakHashMap<>();
    private static final class HeldState {
        Graph graph;ItemStack stack;Object world;State state;long tick;int pending,slot=-1;Map<String,float[]> values=Map.of();
    }
    @net.neoforged.fml.common.EventBusSubscriber(modid=com.atlanticpho.destiny2mod.Destiny2Mod.MODID,value=net.neoforged.api.distmarker.Dist.CLIENT)
    public static final class HeldShots {
        @net.neoforged.bus.api.SubscribeEvent(priority=net.neoforged.bus.api.EventPriority.LOWEST)
        public static void fire(com.atlanticpho.destiny2mod.api.event.common.GunFireEvent event){
            if(!event.getLogicalSide().isClient())return;
            if(com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(event.getGunItemStack())!=null)return;
            var held=HELD.computeIfAbsent(event.getShooter(),e->new HeldState());
            if(!NativeWeaponInstance.same(held.stack,event.getGunItemStack())||held.slot!=NativeWeaponInstance.slot(event.getShooter())||held.world!=event.getShooter().level()){held.graph=null;held.pending=0;}
            held.stack=event.getGunItemStack();held.slot=NativeWeaponInstance.slot(event.getShooter());held.world=event.getShooter().level();
            held.pending=Math.min(600,held.pending+1);
        }
    }
    /** Each held object owns its original interpolation state, including remote players. */
    public static Map<String,float[]> sampleHeld(Graph next,ItemStack stack,net.minecraft.world.entity.LivingEntity entity,double seconds,int rounds,float aim){
        long now=(long)Math.floor(seconds*60);
        var held=HELD.computeIfAbsent(entity,e->new HeldState());
        int slot=NativeWeaponInstance.slot(entity);
        if(held.graph!=next||!NativeWeaponInstance.same(held.stack,stack)||held.slot!=slot||held.world!=entity.level()||now<held.tick||now-held.tick>600){
            if(!NativeWeaponInstance.same(held.stack,stack)||held.slot!=slot||held.world!=entity.level()||(held.graph!=null&&(now<held.tick||now-held.tick>600)))held.pending=0;
            held.graph=next;held.stack=stack;held.state=new State(next);held.tick=now-1;
        }
        held.stack=stack;held.slot=slot;held.world=entity.level();
        float energy=com.atlanticpho.destiny2mod.client.input.SourceSwordInput.energyFraction(entity,stack);
        float equipped=NativeWeaponInstance.same(entity.getMainHandItem(),stack)?1:0;
        float targeting=SourceRocketVisualState.targetingState(entity,stack);
        int markedTargets=SourceRocketVisualState.targets(entity,stack).size();
        float charge=charge(entity,stack);var bow=bow(next,entity,stack);float spin=next.spin_input==null?0:NativeSpinUpInput.sample(stack,entity);
        if(next.actor_direction!=null){var direction=entity.getViewVector(net.minecraft.client.Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));held.state.actorDirection(NativeActorMaterialInputs.fromMinecraft(direction.x,direction.y,direction.z));}
        while(held.tick<now){boolean fired=held.pending>0;
            float lifecycle=NativeMaterialFiringInput.sample(stack,entity,(held.tick+1)/60.0,aim);
            held.values=held.state.step(rounds,Float.isNaN(lifecycle)?(fired?1:0):lifecycle,1f/60f,charge,equipped,energy,targeting,bow,spin,markedTargets);
            if(fired)held.pending--;held.tick++;}
        var result=next.bow_charge==null&&next.actor_direction==null?new HashMap<>(held.values):held.state.renderBow(bow);result.put("79FD498A",splat(aim));if(next.bow_charge==null)result.put("7AA347DD",splat(charge));held.values=result;return result;
    }
    public static void shot(ItemStack stack,Object level){
        if(com.atlanticpho.destiny2mod.combat.SourceRocketTrackingProfile.of(stack)!=null)return;
        queueLocalShot(stack,level);
    }
    private static void queueLocalShot(ItemStack stack,Object level){
        int slot=NativeWeaponInstance.slot(net.minecraft.client.Minecraft.getInstance().player);
        if(!NativeWeaponInstance.same(pendingOwner,stack)||pendingWorld!=level||pendingSlot!=slot)pending=0;
        pendingOwner=stack;pendingWorld=level;pendingSlot=slot;
        pending=Math.min(600,pending+1);
    }
    /** One pulse for each authoritative missile launch, not six pulses at trigger time. */
    public static void rocketShot(net.minecraft.world.entity.LivingEntity entity,ItemStack stack){
        var held=HELD.computeIfAbsent(entity,e->new HeldState());
        if(!NativeWeaponInstance.same(held.stack,stack)||held.slot!=NativeWeaponInstance.slot(entity)||held.world!=entity.level()){held.graph=null;held.pending=0;}
        held.stack=stack;held.slot=NativeWeaponInstance.slot(entity);held.world=entity.level();
        held.pending=Math.min(600,held.pending+1);
        if(entity==net.minecraft.client.Minecraft.getInstance().player)queueLocalShot(stack,entity.level());
    }
    public static void clear(){owner=null;ownerSlot=-1;world=null;graph=null;state=null;pendingOwner=null;pendingWorld=null;pendingSlot=-1;pending=0;snapshot=Map.of();HELD.clear();cancelledCharge=null;NativeMaterialFiringInput.clear();NativeSpinUpInput.clear();com.atlanticpho.destiny2mod.client.input.NativeTriggerInput.clear();}
    public static Map<String,float[]> sample(Graph next,ItemStack stack,Object level,double seconds,int rounds,float aim){
        long now=(long)Math.floor(seconds*60);
        int slot=NativeWeaponInstance.slot(net.minecraft.client.Minecraft.getInstance().player);
        if(graph!=next||!NativeWeaponInstance.same(owner,stack)||ownerSlot!=slot||world!=level||now<tick||now-tick>600){
            graph=next;owner=stack;world=level;state=new State(next);tick=now-1;
            if(!NativeWeaponInstance.same(pendingOwner,stack)||pendingWorld!=level||pendingSlot!=slot)pending=0;
        }
        owner=stack;ownerSlot=slot;
        var player=net.minecraft.client.Minecraft.getInstance().player;
        float charge=charge(player,stack);var bow=bow(next,player,stack);float spin=next.spin_input==null?0:NativeSpinUpInput.sample(stack,player);
        if(next.actor_direction!=null){float[] direction=new float[4];if(player!=null){var view=player.getViewVector(net.minecraft.client.Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true));direction=NativeActorMaterialInputs.fromMinecraft(view.x,view.y,view.z);}state.actorDirection(direction);}
        float equipped=player!=null&&NativeWeaponInstance.same(player.getMainHandItem(),stack)?1:0;
        float targeting=tick<now?SourceRocketVisualState.targetingState(player,stack):0;
        int marked=tick<now?SourceRocketVisualState.targets(player,stack).size():0;
        while(tick<now){
            boolean fired=pending>0;float lifecycle=NativeMaterialFiringInput.sample(stack,player,(tick+1)/60.0,aim);
            snapshot=state.step(rounds,Float.isNaN(lifecycle)?(fired?1:0):lifecycle,1f/60f,charge,equipped,0,
                targeting,bow,spin,marked);if(fired)pending--;tick++;
        }
        var result=next.bow_charge==null&&next.actor_direction==null?new HashMap<>(snapshot):state.renderBow(bow);result.put("79FD498A",splat(aim));if(next.bow_charge==null)result.put("7AA347DD",splat(charge));snapshot=result;return result;
    }
    public static float[] splat(float v){return new float[]{v,v,v,v};}
    private static float charge(net.minecraft.world.entity.LivingEntity entity,ItemStack stack){
        if(entity!=net.minecraft.client.Minecraft.getInstance().player)return com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.renderFraction(entity,stack);
        var input=com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.renderSnapshot(stack);
        return input==null?0:input.fraction();
    }
    private static final class CancelledCharge {
        ItemStack stack;Object level;net.minecraft.world.entity.LivingEntity entity;int slot;
        NativeBowMaterialInputs.Profile profile;float remaining,duration,recovered;long last=System.nanoTime();
    }
    private static CancelledCharge cancelledCharge;
    /** Host cancellation is explicitly mapped to native state8. Release/fire
     * must call dischargedCharge instead and may never create this state. */
    public static void cancelCharge(ItemStack stack,com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.RenderSnapshot input){
        var mc=net.minecraft.client.Minecraft.getInstance();cancelledCharge=null;
        if(input==null||mc.player==null)return;
        int slot=NativeWeaponInstance.slot(mc.player);NativeBowMaterialInputs.Profile profile=null;
        if(graph!=null&&NativeWeaponInstance.same(owner,stack)&&ownerSlot==slot&&world==mc.level)profile=graph.bow_charge;
        else {var held=HELD.get(mc.player);if(held!=null&&held.graph!=null&&held.slot==slot&&held.world==mc.level&&NativeWeaponInstance.same(held.stack,stack))profile=held.graph.bow_charge;}
        if(profile==null||!profile.cancel_enabled)return;
        var c=new CancelledCharge();c.stack=stack.copy();c.level=mc.level;c.entity=mc.player;c.slot=slot;c.profile=profile;
        c.duration=input.durationSeconds();c.remaining=Math.max(0,input.elapsedSeconds()-c.duration*c.profile.cancel_charge_penalty);cancelledCharge=c;
    }
    public static void dischargedCharge(ItemStack stack){if(cancelledCharge!=null&&NativeWeaponInstance.same(cancelledCharge.stack,stack))cancelledCharge=null;}
    private static NativeBowMaterialInputs.Sample bow(Graph graph,net.minecraft.world.entity.LivingEntity entity,ItemStack stack){
        if(graph.bow_charge==null)return null;
        var mc=net.minecraft.client.Minecraft.getInstance();
        if(entity!=mc.player){var input=com.atlanticpho.destiny2mod.client.sound.NativeChargeAudio.renderSnapshot(entity,stack);
            return input==null?null:NativeBowMaterialInputs.held(graph.bow_charge,input.elapsedSeconds(),input.durationSeconds());}
        var input=com.atlanticpho.destiny2mod.client.input.WeaponChargeInput.renderSnapshot(stack);
        if(input!=null){cancelledCharge=null;return NativeBowMaterialInputs.held(graph.bow_charge,input.elapsedSeconds(),input.durationSeconds());}
        var c=cancelledCharge;if(c==null)return null;
        if(c.entity!=entity||entity==null||!entity.isAlive()||c.level!=mc.level||c.level!=entity.level()
            ||c.slot!=NativeWeaponInstance.slot(entity)||!NativeWeaponInstance.same(c.stack,stack)
            ||!NativeWeaponInstance.same(entity.getMainHandItem(),stack)){cancelledCharge=null;return null;}
        long now=System.nanoTime();float dt=mc.isPaused()?0:Math.clamp((now-c.last)*1.0e-9f,0,.25f);c.last=now;
        var advanced=NativeBowMaterialInputs.advanceCancellation(c.profile,c.remaining,c.recovered,c.duration,dt);
        c.remaining=advanced.remainingSeconds();c.recovered=advanced.recoveredSeconds();
        if(c.remaining<=0&&c.recovered>=c.profile.cancel_recovery_seconds){cancelledCharge=null;return null;}
        return new NativeBowMaterialInputs.Sample(8,c.remaining,c.duration);
    }
    private static void vector(float[] v){if(v==null||v.length!=4)throw new IllegalArgumentException("Object float4");for(float f:v)if(!Float.isFinite(f))throw new IllegalArgumentException("Nonfinite object vector");}
    private NativeObjectChannels(){}
}
