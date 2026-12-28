package com.atlanticpho.destiny2mod.gametest;
import com.atlanticpho.destiny2mod.client.mobility.SparrowExhaust;
final class SparrowExhaustChecks {
    static void all(){
        if(SparrowExhaust.profileCount()<=0)throw new IllegalStateException("No loaded Sparrow engine profiles");
        SparrowExhaust.verifyCurves();
    }
}
