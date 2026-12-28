package com.atlanticpho.destiny2mod.gametest.mixin;

import com.atlanticpho.destiny2mod.ability.ArcClassAbilities;
import com.atlanticpho.destiny2mod.gametest.ArcNativeStaffClientSegment;
import java.util.LinkedHashMap;
import java.util.UUID;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Read-only entry/helper RETURN/method RETURN witnesses of the actual request. */
@Mixin(value=ArcClassAbilities.class,remap=false)
public abstract class ArcNativeStaffSupportProbe {
    @Unique private static final ThreadLocal<LinkedHashMap<String,Object>> arcNativeRequest=new ThreadLocal<>();
    @Unique private static UUID arcNativeSequenceOwner;
    @Unique private static long arcNativeSequencePaid,arcNativeSequence;

    @Inject(method="staffRequest",at=@At("HEAD"),require=1)
    private static void requestEntered(ServerPlayer player,@Coerce Object state,int slot,int active,CallbackInfo ci){
        if(!ArcNativeStaffClientSegment.observing(player))return;
        var context=new LinkedHashMap<String,Object>();
        context.put("request_slot",slot);context.put("request_state_identity",System.identityHashCode(state));
        try{
            var field=state.getClass().getDeclaredField("superCastIdentity");field.setAccessible(true);
            long paid=field.getLong(state);context.put("raw_paid_F_identity",paid);
            if(!player.getUUID().equals(arcNativeSequenceOwner)||paid!=arcNativeSequencePaid){
                arcNativeSequenceOwner=player.getUUID();arcNativeSequencePaid=paid;arcNativeSequence=0;
            }
            context.put("staff_request_sequence",++arcNativeSequence);
        }catch(ReflectiveOperationException|RuntimeException error){context.put("request_probe_error",error.toString());}
        arcNativeRequest.set(context);
    }

    @Inject(method="staffRequest",at=@At("RETURN"),require=1)
    private static void requestReturned(ServerPlayer player,@Coerce Object state,int slot,int active,CallbackInfo ci){
        var context=arcNativeRequest.get();arcNativeRequest.remove();
        if(context==null||!ArcNativeStaffClientSegment.observing(player))return;
        Object captured=context.remove("actual_helper_RETURN");
        if(!(captured instanceof LinkedHashMap<?,?> capturedRow))return;
        var row=new LinkedHashMap<String,Object>();capturedRow.forEach((key,value)->row.put((String)key,value));
        row.putAll(context);row.put("staff_request_return_observed",true);
        row.put("request_state_identity_at_return",System.identityHashCode(state));
        var actual=ArcClassAbilities.trackingAction(player);
        row.put("after_action",actual==null?0:actual.action());row.put("after_identity",actual==null?0L:actual.instance());
        row.put("after_start",actual==null?0L:actual.start());
        ArcNativeStaffClientSegment.actualStaffSupportRead(row);
    }

    @Inject(method="staffSupported",at=@At("RETURN"),require=1)
    private static void actualReturn(ServerPlayer player,CallbackInfoReturnable<Boolean> cir){
        if(!ArcNativeStaffClientSegment.observing(player))return;
        String caller="unresolved";
        for(var frame:Thread.currentThread().getStackTrace())if(frame.getClassName().equals(ArcClassAbilities.class.getName())
                &&(frame.getMethodName().equals("staffRequest")||frame.getMethodName().equals("tick"))){caller=frame.getMethodName();break;}
        var box=player.getBoundingBox();var velocity=player.getDeltaMovement();var packet=ArcClassAbilities.trackingAction(player);
        boolean floor=player.level().getBlockCollisions(player,new AABB(box.minX,box.minY-1.0E-6,box.minZ,box.maxX,box.minY,box.maxZ)).iterator().hasNext();
        var row=new LinkedHashMap<String,Object>();row.put("owner_id",player.getId());row.put("owner_uuid",player.getUUID().toString());row.put("server_tick",player.level().getGameTime());
        row.put("helper_caller",caller);row.put("support_return",cir.getReturnValue());row.put("on_ground",player.onGround());
        row.put("vertical_collision_below",player.verticalCollisionBelow);row.put("floor_block_collision",floor);
        row.put("position",java.util.List.of(player.getX(),player.getY(),player.getZ()));row.put("delta_movement",java.util.List.of(velocity.x,velocity.y,velocity.z));
        row.put("before_action",packet==null?0:packet.action());row.put("before_identity",packet==null?0L:packet.instance());row.put("before_start",packet==null?0L:packet.start());
        var context=arcNativeRequest.get();
        if("staffRequest".equals(caller)&&context!=null)context.put("actual_helper_RETURN",row);
        else ArcNativeStaffClientSegment.actualStaffSupportRead(row);
    }
}
