import com.atlanticpho.destiny2mod.ability.ArcMobilityRules;
public class ArcMobilityChecks {
    static void check(boolean b,String why){if(!b)throw new AssertionError(why);}
    public static void main(String[] args){
        check(!ArcMobilityRules.validInput(Integer.MIN_VALUE,0)&&!ArcMobilityRules.validInput(2,0),"Malformed input accepted");
        for(int yaw=0;yaw<360;yaw+=15)for(int forward=-1;forward<=1;forward++)for(int strafe=-1;strafe<=1;strafe++){
            var d=ArcMobilityRules.direction(yaw,forward,strafe);check(Math.abs(Math.hypot(d[0],d[1])-1)<1e-8,"Diagonal dash speed boost");
        }
        var back=ArcMobilityRules.direction(0,0,0);check(back[1]==-1,"Idle dash must evade backwards");
        var left=ArcMobilityRules.direction(0,0,1);check(left[0]==1,"Left/right input reversed");
        double travel=0,previous=1;for(int t=0;t<8;t++){double speed=ArcMobilityRules.thrustSpeed(t);check(speed<=previous,"Dash speeds up during recovery");previous=speed;travel+=speed;}
        check(travel>2.9&&travel<3.1&&ArcMobilityRules.thrustSpeed(8)==0,"Incorrect dash distance or lifetime");
        check(!ArcMobilityRules.ballisticPrimed(0)&&ArcMobilityRules.ballisticPrimed(1),"Ballistic Slam requires one measured sprint tick");
        check(!ArcMobilityRules.slamReady(true,0),"Standing still cannot launch slam");
        check(ArcMobilityRules.slamReady(true,1),"Measured sprint starts takeoff");
        check(ArcMobilityRules.slamReady(false,0),"Airborne casts do not require sprint");
        check(ArcMobilityRules.duration(21)==10 && ArcMobilityRules.presentationTicks(21)==18,
                "Landing recovery and the original bank-733 pose use independent clocks");
        System.out.println("PASS: validated directional input, diagonal normalization, dash decay/range and sprint or airborne activation");
    }
}
