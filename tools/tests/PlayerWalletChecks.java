package com.atlanticpho.destiny2mod.light;

/** Currency arithmetic uses the same overflow-safe path as actual credits. */
public final class PlayerWalletChecks {
    private static int checks;
    private static void check(boolean condition,String message){checks++;if(!condition)throw new AssertionError(message);}
    public static void main(String[] args){
        check(PlayerWallet.credited(20,7)==27,"An accepted credit must preserve the amount");
        check(PlayerWallet.credited(20,0)==20&&PlayerWallet.credited(20,-7)==20,"Nonpositive credits must not debit a wallet");
        check(PlayerWallet.credited(Integer.MAX_VALUE-3,10)==Integer.MAX_VALUE,"Credits must saturate rather than overflow");
        check(PlayerWallet.credited(Integer.MAX_VALUE,Integer.MAX_VALUE)==Integer.MAX_VALUE,"Maximum balances must remain valid");
        check(PlayerWallet.credited(-10,5)==5,"Existing negative storage must retain the clamped-balance contract");
        System.out.println("PASS: Player wallet credit arithmetic "+checks+" checks; world=false network=false");
    }
}
